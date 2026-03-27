package cn.universal.dm.device.service.push.processor;

import cn.universal.dm.device.entity.IoTPushResult;
import cn.universal.dm.device.service.push.UPProcessor;
import cn.universal.persistence.base.BaseUPRequest;
import jakarta.annotation.PreDestroy;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 鎺ㄩ€侀噸璇曞鐞嗗櫒 鍩轰簬UPProcessor鏋舵瀯瀹炵幇鎺ㄩ€侀噸璇曞姛鑳? *
 * @author gitee.com/LiexIoT
 * @version 2.0
 * @since 2025/1/9
 */
@Slf4j
@Component
public class PushRetryProcessor implements UPProcessor<BaseUPRequest> {

  @Autowired private StringRedisTemplate redisTemplate;

  @Autowired private PushStatisticsProcessor pushStatisticsProcessor;

  // 閰嶇疆鍙傛暟
  @Value("${push.retry.redis.timeout:5}")
  private int redisTimeoutSeconds;

  // Redis Key 鍓嶇紑
  private static final String RETRY_QUEUE_KEY_PREFIX = "push:retry:queue:";
  private static final String RETRY_COUNT_KEY_PREFIX = "push:retry:count:";
  private static final String FAILED_PUSH_KEY_PREFIX = "push:failed:";
  private static final DateTimeFormatter DATETIME_FORMATTER =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  // 榛樿閰嶇疆
  private static final int DEFAULT_MAX_RETRY_COUNT = 3;
  private static final int DEFAULT_RETRY_INTERVAL_MINUTES = 5;

  // 涓撶敤閲嶈瘯绾跨▼姹?- 浣跨敤鑷畾涔夌嚎绋嬫睜閬垮厤ForkJoinPool鑰楀敖
  // 鐩存帴浣跨敤榛樿鍊煎垵濮嬪寲锛岀畝鍗曞彲闈?  private final java.util.concurrent.ExecutorService retryExecutor =
      java.util.concurrent.Executors.newFixedThreadPool(
          10, // 榛樿绾跨▼姹犲ぇ灏?          r -> {
            Thread t = new Thread(r, "push-retry-" + System.currentTimeMillis());
            t.setDaemon(true);
            return t;
          });

  @Override
  public String getName() {
    return "PushRetryProcessor";
  }

  @Override
  public String getDescription() {
    return "鎺ㄩ€侀噸璇曞鐞嗗櫒";
  }

  @Override
  public int getOrder() {
    return 200; // 杈冧綆浼樺厛绾э紝鍦ㄧ粺璁″悗鎵ц
  }

  /** 鑾峰彇绾跨▼姹犵姸鎬佷俊鎭?*/
  public String getThreadPoolStatus() {
    if (retryExecutor instanceof java.util.concurrent.ThreadPoolExecutor) {
      java.util.concurrent.ThreadPoolExecutor executor =
          (java.util.concurrent.ThreadPoolExecutor) retryExecutor;
      return String.format(
          "PushRetry绾跨▼姹犵姸鎬? 鏍稿績绾跨▼鏁?%d, 鏈€澶х嚎绋嬫暟=%d, 褰撳墠绾跨▼鏁?%d, 娲昏穬绾跨▼鏁?%d, 闃熷垪澶у皬=%d, 宸插畬鎴愪换鍔℃暟=%d",
          executor.getCorePoolSize(),
          executor.getMaximumPoolSize(),
          executor.getPoolSize(),
          executor.getActiveCount(),
          executor.getQueue().size(),
          executor.getCompletedTaskCount());
    }
    return "PushRetry绾跨▼姹犵姸鎬? 鏃犳硶鑾峰彇璇︾粏淇℃伅";
  }

  /** 搴旂敤鍏抽棴鏃舵竻鐞嗚祫婧?*/
  @PreDestroy
  public void destroy() {
    log.info("[鎺ㄩ€侀噸璇昡 寮€濮嬪叧闂璓ushRetryProcessor...");
    if (retryExecutor != null && !retryExecutor.isShutdown()) {
      retryExecutor.shutdown();
      try {
        if (!retryExecutor.awaitTermination(30, TimeUnit.SECONDS)) {
          log.warn("[鎺ㄩ€侀噸璇昡 绾跨▼姹犳湭鑳藉湪30绉掑唴姝ｅ父鍏抽棴锛屽己鍒跺叧闂?);
          retryExecutor.shutdownNow();
        }
      } catch (InterruptedException e) {
        log.warn("[鎺ㄩ€侀噸璇昡 绛夊緟绾跨▼姹犲叧闂椂琚腑鏂?);
        retryExecutor.shutdownNow();
        Thread.currentThread().interrupt();
      }
    }
    log.info("[鎺ㄩ€侀噸璇昡 PushRetryProcessor宸插叧闂?);
  }

  @Override
  public void afterPush(List<BaseUPRequest> upRequests, List<IoTPushResult> pushResults) {
    if (pushResults == null || pushResults.isEmpty()) {
      return;
    }

    // 澶勭悊澶辫触鎺ㄩ€?    for (IoTPushResult result : pushResults) {
      if (!result.isOk()) {
        addToRetryQueue(result);
        recordFailedPush(result);
        log.warn(
            "[鎺ㄩ€侀噸璇昡 鍙戠幇澶辫触鎺ㄩ€侊紝宸插姞鍏ラ噸璇曢槦鍒? deviceId={}, channel={}, error={}",
            result.getDeviceId(),
            result.getChannel(),
            result.getErrorMessage());
      }
    }
  }

  /** 娣诲姞澶辫触鎺ㄩ€佸埌閲嶈瘯闃熷垪 */
  public void addToRetryQueue(IoTPushResult result) {
    if (result == null || result.isOk()) {
      return;
    }

    try {
      String retryKey = generateRetryKey(result);
      String retryData = buildRetryData(result);

      // 妫€鏌ラ噸璇曟鏁?      String countKey = RETRY_COUNT_KEY_PREFIX + result.getDeviceId() + ":" + result.getChannel();
      Integer currentRetryCount = getRetryCount(countKey);

      if (currentRetryCount >= DEFAULT_MAX_RETRY_COUNT) {
        log.warn(
            "[鎺ㄩ€侀噸璇昡 璁惧 {} 娓犻亾 {} 宸茶揪鍒版渶澶ч噸璇曟鏁?{}",
            result.getDeviceId(),
            result.getChannel(),
            DEFAULT_MAX_RETRY_COUNT);
        return;
      }

      // 浣跨敤寮傛澶勭悊锛岄伩鍏嶉樆濉濬orkJoinPool
      CompletableFuture<Void> addToQueueFuture =
          CompletableFuture.runAsync(
              () -> {
                try {
                  // 娣诲姞鍒伴噸璇曢槦鍒?                  redisTemplate.opsForList().rightPush(retryKey, retryData);
                  redisTemplate.expire(retryKey, java.time.Duration.ofDays(1));
                  log.debug(
                      "[鎺ㄩ€侀噸璇昡 Redis娣诲姞闃熷垪鎴愬姛: deviceId={}, channel={}",
                      result.getDeviceId(),
                      result.getChannel());
                } catch (Exception e) {
                  log.error(
                      "[鎺ㄩ€侀噸璇昡 Redis娣诲姞闃熷垪澶辫触: deviceId={}, channel={}",
                      result.getDeviceId(),
                      result.getChannel(),
                      e);
                }
              },
              retryExecutor);

      CompletableFuture<Void> incrementCountFuture =
          CompletableFuture.runAsync(
              () -> {
                try {
                  // 澧炲姞閲嶈瘯娆℃暟
                  redisTemplate.opsForValue().increment(countKey);
                  redisTemplate.expire(countKey, java.time.Duration.ofDays(1));
                  log.debug(
                      "[鎺ㄩ€侀噸璇昡 Redis澧炲姞璁℃暟鎴愬姛: deviceId={}, channel={}",
                      result.getDeviceId(),
                      result.getChannel());
                } catch (Exception e) {
                  log.error(
                      "[鎺ㄩ€侀噸璇昡 Redis澧炲姞璁℃暟澶辫触: deviceId={}, channel={}",
                      result.getDeviceId(),
                      result.getChannel(),
                      e);
                }
              },
              retryExecutor);

      // 寮傛澶勭悊缁撴灉锛屼笉闃诲褰撳墠绾跨▼
      CompletableFuture.allOf(addToQueueFuture, incrementCountFuture)
          .thenRun(
              () -> {
                log.info(
                    "[鎺ㄩ€侀噸璇昡 娣诲姞澶辫触鎺ㄩ€佸埌閲嶈瘯闃熷垪鎴愬姛: deviceId={}, channel={}, retryCount={}",
                    result.getDeviceId(),
                    result.getChannel(),
                    currentRetryCount + 1);
              })
          .exceptionally(
              throwable -> {
                log.error(
                    "[鎺ㄩ€侀噸璇昡 娣诲姞澶辫触鎺ㄩ€佸埌閲嶈瘯闃熷垪寮傚父: deviceId={}, channel={}",
                    result.getDeviceId(),
                    result.getChannel(),
                    throwable);
                return null;
              });
    } catch (Exception e) {
      log.error(
          "[鎺ㄩ€侀噸璇昡 娣诲姞澶辫触鎺ㄩ€佸埌閲嶈瘯闃熷垪澶辫触: deviceId={}, channel={}",
          result.getDeviceId(),
          result.getChannel(),
          e);
    }
  }

  /** 瀹氭椂閲嶈瘯浠诲姟 姣?鍒嗛挓鎵ц涓€娆?*/
  @Scheduled(fixedRate = 5, timeUnit = TimeUnit.MINUTES)
  public void retryFailedPushes() {
    log.debug("[鎺ㄩ€侀噸璇昡 寮€濮嬫墽琛岄噸璇曚换鍔?);

    try {
      // 浠庨噸璇曢槦鍒楄幏鍙栨墍鏈夊緟閲嶈瘯鐨勬帹閫?      List<IoTPushResult> retryPushes = getRetryQueuePushes();

      for (IoTPushResult retryPush : retryPushes) {
        CompletableFuture.runAsync(
            () -> {
              try {
                retryPush(retryPush);
              } catch (Exception e) {
                log.error(
                    "[鎺ㄩ€侀噸璇昡 閲嶈瘯鎺ㄩ€佸け璐? deviceId={}, channel={}",
                    retryPush.getDeviceId(),
                    retryPush.getChannel(),
                    e);
              }
            },
            retryExecutor);
      }
    } catch (Exception e) {
      log.error("[鎺ㄩ€侀噸璇昡 鎵ц閲嶈瘯浠诲姟澶辫触", e);
    }
  }

  /** 閲嶈瘯鍗曚釜鎺ㄩ€?*/
  private void retryPush(IoTPushResult failedPush) {
    String countKey =
        RETRY_COUNT_KEY_PREFIX + failedPush.getDeviceId() + ":" + failedPush.getChannel();
    Integer currentRetryCount = getRetryCount(countKey);

    if (currentRetryCount >= DEFAULT_MAX_RETRY_COUNT) {
      log.warn(
          "[鎺ㄩ€侀噸璇昡 璁惧 {} 娓犻亾 {} 宸茶揪鍒版渶澶ч噸璇曟鏁帮紝璺宠繃閲嶈瘯锛屽苟娓呯悊閲嶈瘯闃熷垪鍜岃鏁?,
          failedPush.getDeviceId(),
          failedPush.getChannel());
      // 鐩存帴鍒犻櫎閲嶈瘯璁℃暟鍜岄槦鍒?      String retryKey = generateRetryKey(failedPush);
      redisTemplate.delete(java.util.Arrays.asList(countKey, retryKey));
      return;
    }

    log.info(
        "[鎺ㄩ€侀噸璇昡 寮€濮嬮噸璇曟帹閫? deviceId={}, channel={}, retryCount={}",
        failedPush.getDeviceId(),
        failedPush.getChannel(),
        currentRetryCount + 1);

    try {
      // 鏋勫缓閲嶈瘯鐨勬帹閫佺粨鏋?      IoTPushResult retryResult =
          IoTPushResult.retry(failedPush, "Retry attempt " + (currentRetryCount + 1));
      retryResult.setMaxRetryCount(DEFAULT_MAX_RETRY_COUNT);

      // 璁板綍閲嶈瘯缁熻
      pushStatisticsProcessor.recordPushResult(retryResult);

      // 鎵ц瀹為檯鎺ㄩ€侊紙杩欓噷闇€瑕佹牴鎹綘鐨勬帹閫佺瓥鐣ョ鐞嗗櫒璋冪敤锛?      boolean pushSuccess = executeActualPush(retryResult);

      if (pushSuccess) {
        // 閲嶈瘯鎴愬姛锛屾竻鐞嗛噸璇曢槦鍒楀拰璁℃暟
        log.info(
            "[鎺ㄩ€侀噸璇昡 閲嶈瘯鎺ㄩ€佹垚鍔? deviceId={}, channel={}",
            failedPush.getDeviceId(),
            failedPush.getChannel());

        // 娓呯悊閲嶈瘯鏁版嵁
        String retryKey = generateRetryKey(failedPush);
        redisTemplate.delete(java.util.Arrays.asList(countKey, retryKey));

        // 浠庨噸璇曢槦鍒椾腑绉婚櫎
        removeFromRetryQueue(failedPush);

      } else {
        // 閲嶈瘯澶辫触锛岀户缁繚鐣欏湪闃熷垪涓?        log.warn(
            "[鎺ㄩ€侀噸璇昡 閲嶈瘯鎺ㄩ€佸け璐? deviceId={}, channel={}",
            failedPush.getDeviceId(),
            failedPush.getChannel());
      }

    } catch (Exception e) {
      log.error(
          "[鎺ㄩ€侀噸璇昡 閲嶈瘯鎺ㄩ€佸紓甯? deviceId={}, channel={}",
          failedPush.getDeviceId(),
          failedPush.getChannel(),
          e);

      // 濡傛灉閲嶈瘯澶辫触锛岀户缁坊鍔犲埌閲嶈瘯闃熷垪
      if (currentRetryCount < DEFAULT_MAX_RETRY_COUNT) {
        addToRetryQueue(failedPush);
      }
    }
  }

  /** 鎵ц瀹為檯鎺ㄩ€侊紙闇€瑕佹牴鎹綘鐨勬帹閫佺瓥鐣ョ鐞嗗櫒瀹炵幇锛?*/
  private boolean executeActualPush(IoTPushResult retryResult) {
    try {
      // TODO: 杩欓噷闇€瑕佽皟鐢ㄤ綘鐨勬帹閫佺瓥鐣ョ鐞嗗櫒
      // 渚嬪锛歱ushStrategyManager.executePush(originalRequest, config);
      // 鐢变簬鍘熷璇锋眰淇℃伅鍙兘宸茬粡涓㈠け锛岃繖閲屾彁渚涗竴涓鏋?      // 瀹為檯瀹炵幇鏃堕渶瑕佹牴鎹笟鍔￠渶姹傝皟鏁?
      log.debug(
          "[鎺ㄩ€侀噸璇昡 鎵ц瀹為檯鎺ㄩ€? deviceId={}, channel={}",
          retryResult.getDeviceId(),
          retryResult.getChannel());

      // 涓存椂杩斿洖false锛岃〃绀洪渶瑕佷綘鏍规嵁瀹為檯鎯呭喌瀹炵幇
      return false;
    } catch (Exception e) {
      log.error(
          "[鎺ㄩ€侀噸璇昡 鎵ц瀹為檯鎺ㄩ€佸け璐? deviceId={}, channel={}",
          retryResult.getDeviceId(),
          retryResult.getChannel(),
          e);
      return false;
    }
  }

  /** 浠庨噸璇曢槦鍒椾腑绉婚櫎 */
  private void removeFromRetryQueue(IoTPushResult result) {
    try {
      String retryKey = generateRetryKey(result);
      String retryData = buildRetryData(result);

      // 浠庨槦鍒椾腑绉婚櫎鎸囧畾鐨勬暟鎹?      redisTemplate.opsForList().remove(retryKey, 1, retryData);
    } catch (Exception e) {
      log.error(
          "[鎺ㄩ€侀噸璇昡 浠庨噸璇曢槦鍒楃Щ闄ゅけ璐? deviceId={}, channel={}",
          result.getDeviceId(),
          result.getChannel(),
          e);
    }
  }

  /** 鑾峰彇閲嶈瘯闃熷垪涓殑鎵€鏈夋帹閫?*/
  private List<IoTPushResult> getRetryQueuePushes() {
    List<IoTPushResult> retryPushes = new java.util.ArrayList<>();

    try {
      // 鑾峰彇鎵€鏈夐噸璇曢槦鍒楃殑key
      String retryQueuePattern = RETRY_QUEUE_KEY_PREFIX + "*";

      // 浣跨敤SCAN鍛戒护鑾峰彇鎵€鏈夐噸璇曢槦鍒?      org.springframework.data.redis.core.ScanOptions options =
          org.springframework.data.redis.core.ScanOptions.scanOptions()
              .match(retryQueuePattern)
              .count(100)
              .build();

      org.springframework.data.redis.core.Cursor<String> cursor = redisTemplate.scan(options);

      while (cursor.hasNext()) {
        String retryKey = cursor.next();

        // 浠庨槦鍒椾腑鑾峰彇鏁版嵁
        List<String> retryDataList = redisTemplate.opsForList().range(retryKey, 0, -1);

        if (retryDataList != null) {
          for (String retryData : retryDataList) {
            try {
              IoTPushResult result = parseRetryData(retryData);
              if (result != null) {
                retryPushes.add(result);
              }
            } catch (Exception e) {
              log.error("[鎺ㄩ€侀噸璇昡 瑙ｆ瀽閲嶈瘯鏁版嵁澶辫触: {}", retryData, e);
            }
          }
        }
      }
    } catch (Exception e) {
      log.error("[鎺ㄩ€侀噸璇昡 鑾峰彇閲嶈瘯闃熷垪澶辫触", e);
    }

    return retryPushes;
  }

  /** 瑙ｆ瀽閲嶈瘯鏁版嵁 */
  private IoTPushResult parseRetryData(String retryData) {
    try {
      String[] parts = retryData.split("\\|");
      if (parts.length >= 9) {
        return IoTPushResult.builder()
            .deviceId(parts[0])
            .productKey(parts[1])
            .channel(parts[2])
            .platform(parts[3].isEmpty() ? null : parts[3])
            .messageContent(parts[4])
            .errorMessage(parts[5])
            .errorCode(parts[6])
            .pushTime(LocalDateTime.parse(parts[7], DATETIME_FORMATTER))
            .retryCount(Integer.valueOf(parts[8]))
            .ok(false)
            .status(IoTPushResult.PushStatus.FAILED)
            .build();
      }
    } catch (Exception e) {
      log.error("[鎺ㄩ€侀噸璇昡 瑙ｆ瀽閲嶈瘯鏁版嵁澶辫触: {}", retryData, e);
    }
    return null;
  }

  /** 鎵嬪姩閲嶈瘯鎸囧畾璁惧鐨勬帹閫?*/
  public void manualRetry(String deviceId, String channel, String productKey) {
    String countKey = RETRY_COUNT_KEY_PREFIX + deviceId + ":" + channel;
    Integer currentRetryCount = getRetryCount(countKey);

    if (currentRetryCount >= DEFAULT_MAX_RETRY_COUNT) {
      log.warn("[鎺ㄩ€侀噸璇昡 璁惧 {} 娓犻亾 {} 宸茶揪鍒版渶澶ч噸璇曟鏁?, deviceId, channel);
      return;
    }

    // 鍒涘缓閲嶈瘯鎺ㄩ€佺粨鏋?    IoTPushResult retryResult =
        IoTPushResult.builder()
            .deviceId(deviceId)
            .productKey(productKey)
            .channel(channel)
            .pushTime(LocalDateTime.now())
            .ok(false)
            .status(IoTPushResult.PushStatus.RETRYING)
            .retryCount(currentRetryCount + 1)
            .maxRetryCount(DEFAULT_MAX_RETRY_COUNT)
            .errorMessage("Manual retry")
            .build();

    // 璁板綍閲嶈瘯缁熻
    pushStatisticsProcessor.recordPushResult(retryResult);

    log.info(
        "[鎺ㄩ€侀噸璇昡 鎵嬪姩閲嶈瘯鎺ㄩ€? deviceId={}, channel={}, retryCount={}",
        deviceId,
        channel,
        currentRetryCount + 1);
  }

  /** 鑾峰彇閲嶈瘯娆℃暟 - 鍚屾鏂规硶锛岀洿鎺ヨ皟鐢≧edis */
  private Integer getRetryCount(String countKey) {
    try {
      // 鐩存帴璋冪敤Redis锛岄伩鍏嶅紓姝ュ鏉傛€?      String count = redisTemplate.opsForValue().get(countKey);
      return count != null ? Integer.valueOf(count) : 0;
    } catch (Exception e) {
      log.error("[鎺ㄩ€侀噸璇昡 鑾峰彇閲嶈瘯娆℃暟澶辫触锛宬ey={}", countKey, e);
      return 0;
    }
  }

  /** 鐢熸垚閲嶈瘯闃熷垪Key */
  private String generateRetryKey(IoTPushResult result) {
    return RETRY_QUEUE_KEY_PREFIX + result.getDeviceId() + ":" + result.getChannel();
  }

  /** 鏋勫缓閲嶈瘯鏁版嵁 */
  private String buildRetryData(IoTPushResult result) {
    return String.format(
        "%s|%s|%s|%s|%s|%s|%s|%s|%s",
        result.getDeviceId(),
        result.getProductKey(),
        result.getChannel(),
        result.getPlatform() != null ? result.getPlatform() : "",
        result.getMessageContent(),
        result.getErrorMessage(),
        result.getErrorCode(),
        result.getPushTime().format(DATETIME_FORMATTER),
        result.getRetryCount() != null ? result.getRetryCount() : 0);
  }

  /** 鑾峰彇澶辫触鎺ㄩ€佸垪琛?*/
  public List<IoTPushResult> getFailedPushes(LocalDate date) {
    try {
      String dateKey = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
      String failedKey = FAILED_PUSH_KEY_PREFIX + dateKey;

      // 浣跨敤CompletableFuture娣诲姞瓒呮椂澶勭悊
      CompletableFuture<List<String>> future =
          CompletableFuture.supplyAsync(
              () -> {
                return redisTemplate.opsForList().range(failedKey, 0, -1);
              },
              retryExecutor);

      List<String> failedDataList = future.get(redisTimeoutSeconds, TimeUnit.SECONDS);
      List<IoTPushResult> failedPushes = new java.util.ArrayList<>();

      if (failedDataList != null) {
        for (String failedData : failedDataList) {
          try {
            String[] parts = failedData.split("\\|");
            if (parts.length >= 8) {
              IoTPushResult result =
                  IoTPushResult.builder()
                      .deviceId(parts[0])
                      .productKey(parts[1])
                      .channel(parts[2])
                      .platform(parts[3].isEmpty() ? null : parts[3])
                      .messageContent(parts[4])
                      .errorMessage(parts[5])
                      .errorCode(parts[6])
                      .pushTime(LocalDateTime.parse(parts[7], DATETIME_FORMATTER))
                      .ok(false)
                      .status(IoTPushResult.PushStatus.FAILED)
                      .build();
              failedPushes.add(result);
            }
          } catch (Exception e) {
            log.error("[鎺ㄩ€侀噸璇昡 瑙ｆ瀽澶辫触鎺ㄩ€佹暟鎹け璐? {}", failedData, e);
          }
        }
      }

      return failedPushes;
    } catch (TimeoutException e) {
      log.warn("[鎺ㄩ€侀噸璇昡 鑾峰彇澶辫触鎺ㄩ€佸垪琛ㄨ秴鏃讹紝date={}", date);
      return new java.util.ArrayList<>();
    } catch (Exception e) {
      log.error("[鎺ㄩ€侀噸璇昡 鑾峰彇澶辫触鎺ㄩ€佸垪琛ㄥけ璐ワ紝date={}", date, e);
      return new java.util.ArrayList<>();
    }
  }

  /** 璁板綍澶辫触鎺ㄩ€?*/
  public void recordFailedPush(IoTPushResult result) {
    if (result == null || result.isOk()) {
      return;
    }

    try {
      String dateKey = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
      String failedKey = FAILED_PUSH_KEY_PREFIX + dateKey;
      String failedData =
          String.format(
              "%s|%s|%s|%s|%s|%s|%s|%s",
              result.getDeviceId(),
              result.getProductKey(),
              result.getChannel(),
              result.getPlatform() != null ? result.getPlatform() : "",
              result.getMessageContent(),
              result.getErrorMessage(),
              result.getErrorCode(),
              result.getPushTime().format(DATETIME_FORMATTER));

      // 浣跨敤寮傛澶勭悊锛岄伩鍏嶉樆濉濬orkJoinPool
      CompletableFuture<Void> future =
          CompletableFuture.runAsync(
              () -> {
                try {
                  redisTemplate.opsForList().rightPush(failedKey, failedData);
                  redisTemplate.expire(failedKey, java.time.Duration.ofDays(7)); // 澶辫触璁板綍淇濈暀7澶?                  log.debug(
                      "[鎺ㄩ€侀噸璇昡 璁板綍澶辫触鎺ㄩ€佹垚鍔? deviceId={}, channel={}",
                      result.getDeviceId(),
                      result.getChannel());
                } catch (Exception e) {
                  log.error(
                      "[鎺ㄩ€侀噸璇昡 璁板綍澶辫触鎺ㄩ€丷edis鎿嶄綔澶辫触: deviceId={}, channel={}",
                      result.getDeviceId(),
                      result.getChannel(),
                      e);
                }
              },
              retryExecutor);

      // 寮傛澶勭悊缁撴灉锛屼笉闃诲褰撳墠绾跨▼
      future
          .thenRun(
              () -> {
                log.debug(
                    "[鎺ㄩ€侀噸璇昡 璁板綍澶辫触鎺ㄩ€佸畬鎴? deviceId={}, channel={}",
                    result.getDeviceId(),
                    result.getChannel());
              })
          .exceptionally(
              throwable -> {
                log.error(
                    "[鎺ㄩ€侀噸璇昡 璁板綍澶辫触鎺ㄩ€佸紓甯? deviceId={}, channel={}",
                    result.getDeviceId(),
                    result.getChannel(),
                    throwable);
                return null;
              });
    } catch (Exception e) {
      log.error(
          "[鎺ㄩ€侀噸璇昡 璁板綍澶辫触鎺ㄩ€佸け璐? deviceId={}, channel={}", result.getDeviceId(), result.getChannel(), e);
    }
  }

  /** 娓呯悊杩囨湡鐨勯噸璇曡褰?姣忓ぉ鍑屾櫒2鐐规墽琛?*/
  @Scheduled(cron = "0 0 2 * * ?")
  public void cleanupExpiredRetryRecords() {
    log.info("[鎺ㄩ€侀噸璇昡 寮€濮嬫竻鐞嗚繃鏈熺殑閲嶈瘯璁板綍");

    try {
      // 娓呯悊7澶╁墠鐨勯噸璇曡褰?      LocalDate cleanupDate = LocalDate.now().minusDays(7);
      String dateKey = cleanupDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

      // 娓呯悊澶辫触鎺ㄩ€佽褰?      String failedKey = FAILED_PUSH_KEY_PREFIX + dateKey;
      redisTemplate.delete(failedKey);

      // 娓呯悊閲嶈瘯闃熷垪
      String retryQueuePattern = RETRY_QUEUE_KEY_PREFIX + "*";
      deleteKeysByPattern(retryQueuePattern);

      // 娓呯悊閲嶈瘯璁℃暟
      String retryCountPattern = RETRY_COUNT_KEY_PREFIX + "*";
      deleteKeysByPattern(retryCountPattern);

      log.info("[鎺ㄩ€侀噸璇昡 娓呯悊杩囨湡鐨勯噸璇曡褰曞畬鎴?);
    } catch (Exception e) {
      log.error("[鎺ㄩ€侀噸璇昡 娓呯悊杩囨湡鐨勯噸璇曡褰曞け璐?, e);
    }
  }

  /** 鑾峰彇璁惧鐨勯噸璇曠粺璁?*/
  public Integer getRetryCount(String deviceId, String channel) {
    String countKey = RETRY_COUNT_KEY_PREFIX + deviceId + ":" + channel;
    return getRetryCount(countKey);
  }

  /** 閲嶇疆璁惧鐨勯噸璇曡鏁?*/
  public void resetRetryCount(String deviceId, String channel) {
    String countKey = RETRY_COUNT_KEY_PREFIX + deviceId + ":" + channel;
    redisTemplate.delete(countKey);
    log.info("[鎺ㄩ€侀噸璇昡 閲嶇疆璁惧閲嶈瘯璁℃暟: deviceId={}, channel={}", deviceId, channel);
  }

  /** 妫€鏌ユ槸鍚﹀彲浠ヨ繘琛岄噸璇?*/
  public boolean canRetry(String deviceId, String channel) {
    Integer retryCount = getRetryCount(deviceId, channel);
    return retryCount < DEFAULT_MAX_RETRY_COUNT;
  }

  /**
   * 浣跨敤SCAN鍛戒护鍒犻櫎鍖归厤妯″紡鐨勯敭
   *
   * @param pattern 閿ā寮?   */
  private void deleteKeysByPattern(String pattern) {
    try {
      long cursor = 0;
      do {
        org.springframework.data.redis.core.ScanOptions options =
            org.springframework.data.redis.core.ScanOptions.scanOptions()
                .match(pattern)
                .count(100)
                .build();

        org.springframework.data.redis.core.Cursor<String> cursorResult =
            redisTemplate.scan(options);

        while (cursorResult.hasNext()) {
          String key = cursorResult.next();
          redisTemplate.delete(key);
        }

        cursor = cursorResult.getCursorId();
      } while (cursor != 0);
    } catch (Exception e) {
      log.error("[鎺ㄩ€侀噸璇昡 鍒犻櫎鍖归厤妯″紡鐨勯敭澶辫触: pattern={}", pattern, e);
    }
  }
}

