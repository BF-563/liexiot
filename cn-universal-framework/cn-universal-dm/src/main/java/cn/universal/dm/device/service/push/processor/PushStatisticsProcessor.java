package cn.universal.dm.device.service.push.processor;

import cn.universal.dm.device.entity.IoTPushResult;
import cn.universal.dm.device.service.push.UPProcessor;
import cn.universal.persistence.base.BaseUPRequest;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 鎺ㄩ€佺粺璁″鐞嗗櫒 鍩轰簬UPProcessor鏋舵瀯瀹炵幇鎺ㄩ€佺粺璁″姛鑳? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
@Slf4j
@Component
public class PushStatisticsProcessor implements UPProcessor<BaseUPRequest> {

  @Autowired private StringRedisTemplate redisTemplate;

  // 鏈湴鍘熷瓙璁℃暟鍣?- 浣跨敤ConcurrentHashMap淇濊瘉绾跨▼瀹夊叏
  private final Map<String, AtomicLong> localCounters = new ConcurrentHashMap<>();

  // 鏈湴骞冲彴缁熻缂撳瓨
  private final Map<String, Map<String, AtomicLong>> localPlatformStats = new ConcurrentHashMap<>();

  // 鏈湴浜у搧缁熻缂撳瓨
  private final Map<String, Map<String, AtomicLong>> localProductStats = new ConcurrentHashMap<>();

  // 瀹氭椂鍒锋柊闂撮殧锛堟绉掞級
  private static final long FLUSH_INTERVAL = 300000; // 5鍒嗛挓 = 300000姣

  // 涓婃鍒锋柊鏃堕棿鎴?  private volatile long lastFlushTime = System.currentTimeMillis();

  private static final String PUSH_PRODUCT_KEY_PREFIX = "push:product:";
  private static final String PUSH_PLATFORM_KEY_PREFIX = "push:platform:";
  private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

  @Override
  public String getName() {
    return "PushStatisticsProcessor";
  }

  @Override
  public String getDescription() {
    return "鎺ㄩ€佺粺璁″鐞嗗櫒";
  }

  @Override
  public int getOrder() {
    return 100; // 杈冧綆浼樺厛绾э紝鍦ㄦ帹閫佸悗鎵ц
  }

  @Override
  public void afterPush(List<BaseUPRequest> upRequests, List<IoTPushResult> pushResults) {
    if (upRequests == null || upRequests.isEmpty()) {
      return;
    }
    // 寮傛澶勭悊缁熻
    CompletableFuture.runAsync(
        () -> {
          try {
            // 缁熻鎵€鏈夋帹閫佽姹傜殑鎬绘暟锛堟棤璁烘槸鍚︽湁鎺ㄩ€佺粨鏋滐級
            // 鍖呮嫭锛氶渶瑕佹帹閫佺殑娑堟伅銆佹棤闇€鎺ㄩ€佺殑娑堟伅銆佹帹閫佸け璐ョ殑娑堟伅绛?            for (BaseUPRequest request : upRequests) {
              recordTotalMessageFromRequest(request);
            }

            // 濡傛灉鏈夋帹閫佺粨鏋滐紝缁熻瀹為檯鎺ㄩ€佹暟
            // 鍙粺璁″疄闄呮墽琛屼簡鎺ㄩ€佹搷浣滅殑娑堟伅
            if (pushResults != null && !pushResults.isEmpty()) {
              for (IoTPushResult result : pushResults) {
                if (result != null) {
                  recordPushMessage(result);
                }
              }
            }

            log.debug("[鎺ㄩ€佺粺璁 瀹屾垚 {} 鏉℃帹閫佽姹傜殑缁熻璁板綍", upRequests.size());
          } catch (Exception e) {
            log.error("[鎺ㄩ€佺粺璁 缁熻澶勭悊澶辫触", e);
          }
        });
  }

  /** 璁板綍鎺ㄩ€佺粨鏋滅粺璁?*/
  public void recordPushResult(IoTPushResult result) {
    if (result == null) {
      log.debug("[鎺ㄩ€佺粺璁 璺宠繃绌虹粨鏋滅粺璁?);
      return;
    }

    // 妫€鏌ュ繀瑕佸瓧娈垫槸鍚︿负绌?    if (result.getProductKey() == null || result.getChannel() == null) {
      log.warn(
          "[鎺ㄩ€佺粺璁 璺宠繃鏃犳晥缁撴灉缁熻: productKey={}, channel={}",
          result.getProductKey(),
          result.getChannel());
      return;
    }

    CompletableFuture.runAsync(
        () -> {
          try {
            String productKey = result.getProductKey();
            String channel = result.getChannel();
            String dateKey = LocalDate.now().format(DATE_FORMATTER);

            // 璁板綍鍒版湰鍦扮紦瀛?            recordPlatformStatsToLocal(result, dateKey);
            recordProductStatsToLocal(result, dateKey, productKey);

            // 璁板綍娑堟伅缁熻
            incrementMessageStats(
                channel,
                productKey,
                result.isOk(),
                result.getResponseTime() == null ? 0L : result.getResponseTime());

            log.debug(
                "[鎺ㄩ€佺粺璁 璁板綍鎺ㄩ€佺粨鏋? productKey={}, channel={}, success={}, responseTime={}ms",
                productKey,
                channel,
                result.isOk(),
                result.getResponseTime());

          } catch (Exception e) {
            log.error("[鎺ㄩ€佺粺璁 璁板綍鎺ㄩ€佺粨鏋滃け璐? {}", result, e);
          }
        });
  }

  /** 璁板綍娑堟伅鎬绘暟缁熻锛堟棤璁虹粨鏋滄槸鍚︿负绌猴級 */
  private void recordTotalMessage(IoTPushResult result) {
    CompletableFuture.runAsync(
        () -> {
          try {
            String productKey = result != null ? result.getProductKey() : "unknown";
            String channel = result != null ? result.getChannel() : "unknown";
            String dateKey = LocalDate.now().format(DATE_FORMATTER);

            // 璁板綍鍒版湰鍦扮紦瀛?- 鎬绘暟缁熻
            recordPlatformStatsToLocalForTotal(result, dateKey);
            recordProductStatsToLocalForTotal(result, dateKey, productKey);

            log.debug("[鎺ㄩ€佺粺璁 璁板綍娑堟伅鎬绘暟: productKey={}, channel={}", productKey, channel);

          } catch (Exception e) {
            log.error("[鎺ㄩ€佺粺璁 璁板綍娑堟伅鎬绘暟澶辫触: {}", result, e);
          }
        });
  }

  /** 璁板綍鎺ㄩ€佹秷鎭暟缁熻锛堜粎闈炵┖缁撴灉锛?*/
  private void recordPushMessage(IoTPushResult result) {
    if (result == null) {
      return;
    }

    CompletableFuture.runAsync(
        () -> {
          try {
            String productKey = result.getProductKey();
            String channel = result.getChannel();
            String dateKey = LocalDate.now().format(DATE_FORMATTER);

            // 璁板綍鍒版湰鍦扮紦瀛?- 鎺ㄩ€佹暟缁熻
            // 鍙粺璁″疄闄呮墽琛屼簡鎺ㄩ€佹搷浣滅殑娑堟伅
            recordPlatformStatsToLocalForPush(result, dateKey);
            recordProductStatsToLocalForPush(result, dateKey, productKey);

            log.debug(
                "[鎺ㄩ€佺粺璁 璁板綍鎺ㄩ€佹秷鎭暟: productKey={}, channel={}, success={}",
                productKey,
                channel,
                result.isOk());

          } catch (Exception e) {
            log.error("[鎺ㄩ€佺粺璁 璁板綍鎺ㄩ€佹秷鎭暟澶辫触: {}", result, e);
          }
        });
  }

  /** 璁板綍娑堟伅鎬绘暟缁熻锛堝熀浜庤姹傦級 */
  private void recordTotalMessageFromRequest(BaseUPRequest request) {
    CompletableFuture.runAsync(
        () -> {
          try {
            String productKey = request.getProductKey();
            String channel = getChannelFromRequest(request);
            String dateKey = LocalDate.now().format(DATE_FORMATTER);

            // 璁板綍鍒版湰鍦扮紦瀛?- 鎬绘暟缁熻
            recordPlatformStatsToLocalForTotalFromRequest(request, dateKey);
            recordProductStatsToLocalForTotalFromRequest(request, dateKey, productKey);

            log.debug("[鎺ㄩ€佺粺璁 璁板綍娑堟伅鎬绘暟: productKey={}, channel={}", productKey, channel);

          } catch (Exception e) {
            log.error("[鎺ㄩ€佺粺璁 璁板綍娑堟伅鎬绘暟澶辫触: {}", request, e);
          }
        });
  }

  /** 浠庤姹備腑鑾峰彇channel淇℃伅 */
  private String getChannelFromRequest(BaseUPRequest request) {
    // 浠庤澶嘍TO涓幏鍙杢hirdPlatform浣滀负channel
    if (request.getIoTDeviceDTO() != null && request.getIoTDeviceDTO().getThirdPlatform() != null) {
      return request.getIoTDeviceDTO().getThirdPlatform().toLowerCase();
    }
    return "unknown";
  }

  /** 浠庤姹備腑鑾峰彇platform淇℃伅 */
  private String getPlatformFromRequest(BaseUPRequest request) {
    // 浠庤澶嘍TO涓幏鍙杢hirdPlatform浣滀负platform
    if (request.getIoTDeviceDTO() != null && request.getIoTDeviceDTO().getThirdPlatform() != null) {
      return request.getIoTDeviceDTO().getThirdPlatform();
    }
    return "unknown";
  }

  /** 璁板綍骞冲彴缁熻鍒版湰鍦扮紦瀛?*/
  private void recordPlatformStatsToLocal(IoTPushResult result, String dateKey) {
    String platform = result.getPlatform();
    if (platform == null || platform.isEmpty()) {
      // 褰撳钩鍙颁俊鎭负绌烘椂锛屼娇鐢ㄩ粯璁ゅ€艰€屼笉鏄烦杩囩粺璁?      platform = "unknown";
      log.info("[鎺ㄩ€佺粺璁 鎺ㄩ€佺粨鏋滀腑缂哄皯骞冲彴淇℃伅锛屼娇鐢ㄩ粯璁ゅ€? {}", platform);
    }

    String platformKey = dateKey + ":" + platform.toLowerCase();
    Map<String, AtomicLong> platformStats =
        localPlatformStats.computeIfAbsent(platformKey, k -> new ConcurrentHashMap<>());

    // 璁板綍鎬绘暟
    platformStats.computeIfAbsent("total_count", k -> new AtomicLong(0)).incrementAndGet();

    if (result.isOk()) {
      platformStats.computeIfAbsent("success_count", k -> new AtomicLong(0)).incrementAndGet();
    } else {
      platformStats.computeIfAbsent("failed_count", k -> new AtomicLong(0)).incrementAndGet();
    }

    // 璁板綍閲嶈瘯娆℃暟
    if (result.getRetryCount() != null && result.getRetryCount() > 0) {
      platformStats
          .computeIfAbsent("retry_count", k -> new AtomicLong(0))
          .addAndGet(result.getRetryCount());
    }
  }

  /** 璁板綍浜у搧缁熻鍒版湰鍦扮紦瀛?*/
  private void recordProductStatsToLocal(IoTPushResult result, String dateKey, String productKey) {
    String productStatsKey = dateKey + ":" + productKey;
    Map<String, AtomicLong> productStats =
        localProductStats.computeIfAbsent(productStatsKey, k -> new ConcurrentHashMap<>());

    // 璁板綍鎬绘暟
    productStats.computeIfAbsent("total", k -> new AtomicLong(0)).incrementAndGet();

    if (result.isOk()) {
      productStats.computeIfAbsent("success", k -> new AtomicLong(0)).incrementAndGet();
    } else {
      productStats.computeIfAbsent("failed", k -> new AtomicLong(0)).incrementAndGet();
    }

    // 璁板綍閲嶈瘯娆℃暟
    if (result.getRetryCount() != null && result.getRetryCount() > 0) {
      productStats
          .computeIfAbsent("retry", k -> new AtomicLong(0))
          .addAndGet(result.getRetryCount());
    }
  }

  /** 璁板綍骞冲彴缁熻鍒版湰鍦扮紦瀛?- 鎬绘暟缁熻 */
  private void recordPlatformStatsToLocalForTotal(IoTPushResult result, String dateKey) {
    String platform = result != null ? result.getPlatform() : "unknown";
    if (platform == null || platform.isEmpty()) {
      platform = "unknown";
    }

    String platformKey = dateKey + ":" + platform.toLowerCase();
    Map<String, AtomicLong> platformStats =
        localPlatformStats.computeIfAbsent(platformKey, k -> new ConcurrentHashMap<>());

    // 璁板綍鎬绘暟
    platformStats.computeIfAbsent("total_count", k -> new AtomicLong(0)).incrementAndGet();
  }

  /** 璁板綍浜у搧缁熻鍒版湰鍦扮紦瀛?- 鎬绘暟缁熻 */
  private void recordProductStatsToLocalForTotal(
      IoTPushResult result, String dateKey, String productKey) {
    String productStatsKey = dateKey + ":" + productKey;
    Map<String, AtomicLong> productStats =
        localProductStats.computeIfAbsent(productStatsKey, k -> new ConcurrentHashMap<>());

    // 璁板綍鎬绘暟
    productStats.computeIfAbsent("total", k -> new AtomicLong(0)).incrementAndGet();
  }

  /** 璁板綍骞冲彴缁熻鍒版湰鍦扮紦瀛?- 鎬绘暟缁熻锛堝熀浜庤姹傦級 */
  private void recordPlatformStatsToLocalForTotalFromRequest(
      BaseUPRequest request, String dateKey) {
    String platform = getPlatformFromRequest(request);
    if (platform == null || platform.isEmpty()) {
      platform = "unknown";
    }

    String platformKey = dateKey + ":" + platform.toLowerCase();
    Map<String, AtomicLong> platformStats =
        localPlatformStats.computeIfAbsent(platformKey, k -> new ConcurrentHashMap<>());

    // 璁板綍鎬绘暟
    platformStats.computeIfAbsent("total_count", k -> new AtomicLong(0)).incrementAndGet();
  }

  /** 璁板綍浜у搧缁熻鍒版湰鍦扮紦瀛?- 鎬绘暟缁熻锛堝熀浜庤姹傦級 */
  private void recordProductStatsToLocalForTotalFromRequest(
      BaseUPRequest request, String dateKey, String productKey) {
    String productStatsKey = dateKey + ":" + productKey;
    Map<String, AtomicLong> productStats =
        localProductStats.computeIfAbsent(productStatsKey, k -> new ConcurrentHashMap<>());

    // 璁板綍鎬绘暟
    productStats.computeIfAbsent("total", k -> new AtomicLong(0)).incrementAndGet();
  }

  /** 璁板綍骞冲彴缁熻鍒版湰鍦扮紦瀛?- 鎺ㄩ€佹暟缁熻 */
  private void recordPlatformStatsToLocalForPush(IoTPushResult result, String dateKey) {
    String platform = result.getPlatform();
    if (platform == null || platform.isEmpty()) {
      // 褰撳钩鍙颁俊鎭负绌烘椂锛屼娇鐢ㄩ粯璁ゅ€艰€屼笉鏄烦杩囩粺璁?      platform = "unknown";
      log.info("[鎺ㄩ€佺粺璁 鎺ㄩ€佺粨鏋滀腑缂哄皯骞冲彴淇℃伅锛屼娇鐢ㄩ粯璁ゅ€? {}", platform);
    }

    String platformKey = dateKey + ":" + platform.toLowerCase();
    Map<String, AtomicLong> platformStats =
        localPlatformStats.computeIfAbsent(platformKey, k -> new ConcurrentHashMap<>());

    // 璁板綍鎺ㄩ€佹暟
    platformStats.computeIfAbsent("push_count", k -> new AtomicLong(0)).incrementAndGet();

    if (result.isOk()) {
      platformStats.computeIfAbsent("success_count", k -> new AtomicLong(0)).incrementAndGet();
    } else {
      platformStats.computeIfAbsent("failed_count", k -> new AtomicLong(0)).incrementAndGet();
    }

    // 璁板綍閲嶈瘯娆℃暟
    if (result.getRetryCount() != null && result.getRetryCount() > 0) {
      platformStats
          .computeIfAbsent("retry_count", k -> new AtomicLong(0))
          .addAndGet(result.getRetryCount());
    }
  }

  /** 璁板綍浜у搧缁熻鍒版湰鍦扮紦瀛?- 鎺ㄩ€佹暟缁熻 */
  private void recordProductStatsToLocalForPush(
      IoTPushResult result, String dateKey, String productKey) {
    String productStatsKey = dateKey + ":" + productKey;
    Map<String, AtomicLong> productStats =
        localProductStats.computeIfAbsent(productStatsKey, k -> new ConcurrentHashMap<>());

    // 璁板綍鎺ㄩ€佹暟
    productStats.computeIfAbsent("push", k -> new AtomicLong(0)).incrementAndGet();

    if (result.isOk()) {
      productStats.computeIfAbsent("success", k -> new AtomicLong(0)).incrementAndGet();
    } else {
      productStats.computeIfAbsent("failed", k -> new AtomicLong(0)).incrementAndGet();
    }

    // 璁板綍閲嶈瘯娆℃暟
    if (result.getRetryCount() != null && result.getRetryCount() > 0) {
      productStats
          .computeIfAbsent("retry", k -> new AtomicLong(0))
          .addAndGet(result.getRetryCount());
    }
  }

  /** 鍘熷瓙鑷娑堟伅缁熻 */
  private void incrementMessageStats(
      String channel, String productKey, boolean isSuccess, long responseTime) {
    LocalDate today = LocalDate.now();
    String dateKey = today.format(DATE_FORMATTER);

    // 娑堟伅鎬绘暟
    String totalKey =
        String.format(
            "dashboard:metric:%s:all:%s:%s:message_total",
            dateKey, channel != null ? channel : "all", productKey != null ? productKey : "all");
    incrementMetric(totalKey, 1);

    // 鎴愬姛/澶辫触娑堟伅鏁?    String successKey =
        String.format(
            "dashboard:metric:%s:all:%s:%s:message_%s",
            dateKey,
            channel != null ? channel : "all",
            productKey != null ? productKey : "all",
            isSuccess ? "success" : "failed");
    incrementMetric(successKey, 1);

    // 鍝嶅簲鏃堕棿缁熻
    if (responseTime > 0) {
      String responseTimeKey =
          String.format(
              "dashboard:metric:%s:all:%s:%s:response_time_total",
              dateKey, channel != null ? channel : "all", productKey != null ? productKey : "all");
      String responseCountKey =
          String.format(
              "dashboard:metric:%s:all:%s:%s:response_count",
              dateKey, channel != null ? channel : "all", productKey != null ? productKey : "all");

      incrementMetric(responseTimeKey, responseTime);
      incrementMetric(responseCountKey, 1);
    }
  }

  /** 鍘熷瓙鑷缁熻 */
  private void incrementMetric(String metricKey, long increment) {
    AtomicLong counter = localCounters.computeIfAbsent(metricKey, k -> new AtomicLong(0));
    counter.addAndGet(increment);

    log.debug(
        "[鎺ㄩ€佺粺璁 鏈湴璁℃暟鍣ㄨ嚜澧? key={}, increment={}, current={}", metricKey, increment, counter.get());
  }

  /** 瀹氭椂鍒锋柊鍒癛edis锛堟瘡5鍒嗛挓鎵ц涓€娆★級 */
  @Scheduled(fixedRate = FLUSH_INTERVAL)
  public void flushToRedis() {
    long currentTime = System.currentTimeMillis();
    if (currentTime - lastFlushTime < FLUSH_INTERVAL) {
      return; // 閬垮厤閲嶅鎵ц
    }

    log.debug("[鎺ㄩ€佺粺璁 寮€濮嬪畾鏃跺埛鏂板埌Redis");

    try {
      int flushedCount = 0;

      // 鍒锋柊骞冲彴缁熻
      flushedCount += flushPlatformStatsToRedis();

      // 鍒锋柊浜у搧缁熻
      flushedCount += flushProductStatsToRedis();

      // 鍒锋柊娑堟伅缁熻
      flushedCount += flushMessageStatsToRedis();

      lastFlushTime = currentTime;
      log.info("[鎺ㄩ€佺粺璁 瀹氭椂鍒锋柊瀹屾垚锛屽埛鏂颁簡 {} 涓寚鏍?, flushedCount);

    } catch (Exception e) {
      log.error("[鎺ㄩ€佺粺璁 瀹氭椂鍒锋柊鍒癛edis澶辫触", e);
    }
  }

  /** 鍒锋柊骞冲彴缁熻鍒癛edis */
  private int flushPlatformStatsToRedis() {
    int flushedCount = 0;

    for (Map.Entry<String, Map<String, AtomicLong>> entry : localPlatformStats.entrySet()) {
      String platformKey = entry.getKey();
      Map<String, AtomicLong> stats = entry.getValue();

      String[] parts = platformKey.split(":");
      if (parts.length != 2) {
        continue;
      }

      String dateKey = parts[0];
      String platform = parts[1];
      String redisKey = PUSH_PLATFORM_KEY_PREFIX + dateKey + ":" + platform;

      try {
        for (Map.Entry<String, AtomicLong> statEntry : stats.entrySet()) {
          String field = statEntry.getKey();
          AtomicLong counter = statEntry.getValue();

          long currentValue = counter.get();
          if (currentValue > 0) {
            // 浣跨敤Redis HINCRBY鍘熷瓙鎿嶄綔
            redisTemplate.opsForHash().increment(redisKey, field, currentValue);

            // 閲嶇疆鏈湴璁℃暟鍣?            counter.addAndGet(-currentValue);

            flushedCount++;
            log.debug(
                "[鎺ㄩ€佺粺璁 鍒锋柊骞冲彴缁熻鍒癛edis: key={}, field={}, value={}", redisKey, field, currentValue);
          }
        }

        // 璁剧疆杩囨湡鏃堕棿锛?0澶╋級
        redisTemplate.expire(redisKey, java.time.Duration.ofDays(30));

      } catch (Exception e) {
        log.error("[鎺ㄩ€佺粺璁 鍒锋柊骞冲彴缁熻澶辫触: {}", platformKey, e);
      }
    }

    return flushedCount;
  }

  /** 鍒锋柊浜у搧缁熻鍒癛edis */
  private int flushProductStatsToRedis() {
    int flushedCount = 0;

    for (Map.Entry<String, Map<String, AtomicLong>> entry : localProductStats.entrySet()) {
      String productStatsKey = entry.getKey();
      Map<String, AtomicLong> stats = entry.getValue();

      String[] parts = productStatsKey.split(":");
      if (parts.length != 2) {
        continue;
      }

      String dateKey = parts[0];
      String productKey = parts[1];
      String redisKey = PUSH_PRODUCT_KEY_PREFIX + dateKey + ":" + productKey;

      try {
        for (Map.Entry<String, AtomicLong> statEntry : stats.entrySet()) {
          String field = statEntry.getKey();
          AtomicLong counter = statEntry.getValue();

          long currentValue = counter.get();
          if (currentValue > 0) {
            // 浣跨敤Redis HINCRBY鍘熷瓙鎿嶄綔
            redisTemplate.opsForHash().increment(redisKey, field, currentValue);

            // 閲嶇疆鏈湴璁℃暟鍣?            counter.addAndGet(-currentValue);

            flushedCount++;
            log.debug(
                "[鎺ㄩ€佺粺璁 鍒锋柊浜у搧缁熻鍒癛edis: key={}, field={}, value={}", redisKey, field, currentValue);
          }
        }

        // 璁剧疆杩囨湡鏃堕棿锛?0澶╋級
        redisTemplate.expire(redisKey, java.time.Duration.ofDays(30));

      } catch (Exception e) {
        log.error("[鎺ㄩ€佺粺璁 鍒锋柊浜у搧缁熻澶辫触: {}", productStatsKey, e);
      }
    }

    return flushedCount;
  }

  /** 鍒锋柊娑堟伅缁熻鍒癛edis */
  private int flushMessageStatsToRedis() {
    int flushedCount = 0;

    for (Map.Entry<String, AtomicLong> entry : localCounters.entrySet()) {
      String metricKey = entry.getKey();
      AtomicLong counter = entry.getValue();

      long currentValue = counter.get();
      if (currentValue > 0) {
        // 浣跨敤Redis INCRBY鍘熷瓙鎿嶄綔
        Long newValue = redisTemplate.opsForValue().increment(metricKey, currentValue);

        // 閲嶇疆鏈湴璁℃暟鍣?        counter.addAndGet(-currentValue);

        // 璁剧疆杩囨湡鏃堕棿锛?澶╋級
        redisTemplate.expire(metricKey, java.time.Duration.ofDays(7));

        flushedCount++;
        log.debug(
            "[鎺ㄩ€佺粺璁 鍒锋柊鎸囨爣鍒癛edis: key={}, value={}, newTotal={}", metricKey, currentValue, newValue);
      }
    }

    return flushedCount;
  }

  /** 寮哄埗鍒锋柊鍒癛edis */
  public void forceFlushToRedis() {
    log.info("[鎺ㄩ€佺粺璁 寮哄埗鍒锋柊鍒癛edis");
    flushToRedis();
  }

  /** 鑾峰彇鏈湴璁℃暟鍣ㄧ姸鎬?*/
  public Map<String, Long> getLocalCounterStatus() {
    Map<String, Long> status = new ConcurrentHashMap<>();
    for (Map.Entry<String, AtomicLong> entry : localCounters.entrySet()) {
      status.put(entry.getKey(), entry.getValue().get());
    }
    return status;
  }

  /** 鑾峰彇鏈湴骞冲彴缁熻鐘舵€?*/
  public Map<String, Map<String, Long>> getLocalPlatformStatsStatus() {
    Map<String, Map<String, Long>> status = new ConcurrentHashMap<>();
    for (Map.Entry<String, Map<String, AtomicLong>> entry : localPlatformStats.entrySet()) {
      Map<String, Long> platformStatus = new ConcurrentHashMap<>();
      for (Map.Entry<String, AtomicLong> statEntry : entry.getValue().entrySet()) {
        platformStatus.put(statEntry.getKey(), statEntry.getValue().get());
      }
      status.put(entry.getKey(), platformStatus);
    }
    return status;
  }

  /** 鑾峰彇鏈湴浜у搧缁熻鐘舵€?*/
  public Map<String, Map<String, Long>> getLocalProductStatsStatus() {
    Map<String, Map<String, Long>> status = new ConcurrentHashMap<>();
    for (Map.Entry<String, Map<String, AtomicLong>> entry : localProductStats.entrySet()) {
      Map<String, Long> productStatus = new ConcurrentHashMap<>();
      for (Map.Entry<String, AtomicLong> statEntry : entry.getValue().entrySet()) {
        productStatus.put(statEntry.getKey(), statEntry.getValue().get());
      }
      status.put(entry.getKey(), productStatus);
    }
    return status;
  }

  /** 娓呯悊鏈湴璁℃暟鍣?*/
  public void clearLocalCounters() {
    localCounters.clear();
    localPlatformStats.clear();
    localProductStats.clear();
    log.info("[鎺ㄩ€佺粺璁 鏈湴璁℃暟鍣ㄥ凡娓呯悊");
  }

  /** 鑾峰彇缁熻绠＄悊鍣ㄧ姸鎬?*/
  public Map<String, Object> getManagerStatus() {
    Map<String, Object> status = new ConcurrentHashMap<>();
    status.put("localCounterSize", localCounters.size());
    status.put("localPlatformStatsSize", localPlatformStats.size());
    status.put("localProductStatsSize", localProductStats.size());
    status.put("lastFlushTime", lastFlushTime);
    status.put("flushInterval", FLUSH_INTERVAL);
    status.put("localCounters", getLocalCounterStatus());
    status.put("localPlatformStats", getLocalPlatformStatsStatus());
    status.put("localProductStats", getLocalProductStatsStatus());
    return status;
  }

  /** 鑾峰彇娲昏穬鐨勪骇鍝乲ey鍒楄〃 */
  public List<String> getActiveProductKeys() {
    List<String> productKeys = new ArrayList<>();
    String dateKey = LocalDate.now().format(DATE_FORMATTER);

    // 浠庢湰鍦颁骇鍝佺粺璁＄紦瀛樹腑鑾峰彇娲昏穬鐨勪骇鍝乲ey
    for (String key : localProductStats.keySet()) {
      // key鏍煎紡锛歞ateKey:productKey
      String[] parts = key.split(":");
      if (parts.length == 2 && parts[0].equals(dateKey)) {
        String productKey = parts[1];
        productKeys.add(productKey);
      }
    }

    log.info("[鎺ㄩ€佺粺璁 浠庢湰鍦扮紦瀛樿幏鍙栧埌 {} 涓椿璺冧骇鍝乲ey: {}", productKeys.size(), productKeys);
    return productKeys;
  }

  /** 鑾峰彇娲昏穬鐨勫钩鍙板垪琛?*/
  public List<String> getActivePlatforms() {
    List<String> platforms = new ArrayList<>();
    String dateKey = LocalDate.now().format(DATE_FORMATTER);

    // 浠庢湰鍦板钩鍙扮粺璁＄紦瀛樹腑鑾峰彇娲昏穬鐨勫钩鍙?    for (String key : localPlatformStats.keySet()) {
      // key鏍煎紡锛歞ateKey:platform
      String[] parts = key.split(":");
      if (parts.length == 2 && parts[0].equals(dateKey)) {
        String platform = parts[1];
        platforms.add(platform);
      }
    }

    log.debug("[鎺ㄩ€佺粺璁 浠庢湰鍦扮紦瀛樿幏鍙栧埌 {} 涓椿璺冨钩鍙? {}", platforms.size(), platforms);
    return platforms;
  }
}

