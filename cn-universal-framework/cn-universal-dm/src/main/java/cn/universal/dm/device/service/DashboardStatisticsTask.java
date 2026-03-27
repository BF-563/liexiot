package cn.universal.dm.device.service;

import cn.universal.dm.device.service.push.processor.PushStatisticsProcessor;
import cn.universal.persistence.entity.IoTDashboardStatistics;
import cn.universal.persistence.mapper.IoTDashboardStatisticsMapper;
import cn.universal.persistence.mapper.IoTDeviceMapper;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 浠〃鐩樼粺璁″畾鏃朵换鍔? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
@Slf4j
@Component
public class DashboardStatisticsTask implements ApplicationRunner {

  @Autowired private IoTDashboardStatisticsMapper dashboardStatisticsMapper;

  @Autowired private StringRedisTemplate redisTemplate;

  @Autowired private IoTDeviceMapper ioTDeviceMapper;

  @Autowired private DashboardService dashboardService;

  @Autowired private PushStatisticsProcessor pushStatisticsProcessor;

  // 鍒嗗竷寮忛攣key鍓嶇紑
  private static final String LOCK_KEY_PREFIX = "dashboard:statistics:lock:";

  // 鎵ц鐘舵€乲ey鍓嶇紑
  private static final String EXECUTION_STATUS_PREFIX = "dashboard:statistics:status:";

  // 閿佽秴鏃舵椂闂达紙绉掞級
  private static final long LOCK_TIMEOUT = 300; // 5鍒嗛挓

  // 鏈€灏忔墽琛岄棿闅旓紙绉掞級
  private static final long MIN_EXECUTION_INTERVAL = 300; // 5鍒嗛挓

  /** 鑾峰彇鎵€鏈夊钩鍙板垪琛?*/
  private List<String> getAllPlatforms() {
    try {
      // 浠嶱ushStatisticsProcessor鐨勬湰鍦扮紦瀛樹腑鑾峰彇娲昏穬鐨勫钩鍙?      List<String> platforms = pushStatisticsProcessor.getActivePlatforms();

      // 濡傛灉鏈湴缂撳瓨涓病鏈夊钩鍙版暟鎹紝浣跨敤榛樿鐨勫钩鍙板垪琛?      if (platforms.isEmpty()) {
        platforms =
            Arrays.asList("ctaiot",  "ezviz", "onenet", "imoulife", "tcp", "snitcp");
        log.warn("[浠〃鐩樼粺璁 鏈湴缂撳瓨涓棤娲昏穬骞冲彴锛屼娇鐢ㄩ粯璁ゅ钩鍙板垪琛?);
      }

      log.debug("[浠〃鐩樼粺璁 鑾峰彇鍒?{} 涓椿璺冨钩鍙? {}", platforms.size(), platforms);
      return platforms;

    } catch (Exception e) {
      log.error("[浠〃鐩樼粺璁 鑾峰彇娲昏穬骞冲彴澶辫触", e);
      // 寮傚父鏃惰繑鍥為粯璁ゅ钩鍙板垪琛?      return Arrays.asList("ctaiot",  "ezviz", "onenet", "imoulife", "tcp", "snitcp");
    }
  }

  /** 搴旂敤鍚姩鏃跺垵濮嬪寲缁熻鏁版嵁 */
  @Override
  public void run(ApplicationArguments args) throws Exception {
    log.debug("[浠〃鐩樼粺璁 搴旂敤鍚姩锛屽紑濮嬪垵濮嬪寲缁熻鏁版嵁");

    try {
      // 寤惰繜5绉掓墽琛岋紝纭繚鎵€鏈夌粍浠堕兘宸插垵濮嬪寲
      Thread.sleep(5000);

      // 鎵ц涓€娆″垵濮嬪埛鏂?      refreshDatabaseStatisticsWithLock();

      log.debug("[浠〃鐩樼粺璁 缁熻鏁版嵁鍒濆鍖栧畬鎴?);
    } catch (Exception e) {
      log.error("[浠〃鐩樼粺璁 缁熻鏁版嵁鍒濆鍖栧け璐?, e);
    }
  }

  /** 姣?0鍒嗛挓鍒锋柊鏁版嵁搴撶粺璁℃暟鎹紙甯﹀垎甯冨紡閿侊級 */
  @Scheduled(fixedRate = 600000) // 10鍒嗛挓 = 600000姣
  public void refreshDatabaseStatistics() {
    refreshDatabaseStatisticsWithLock();
  }

  /** 甯﹀垎甯冨紡閿佺殑鏁版嵁搴撶粺璁″埛鏂?*/
  private void refreshDatabaseStatisticsWithLock() {
    String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    String lockKey = LOCK_KEY_PREFIX + today;
    String statusKey = EXECUTION_STATUS_PREFIX + today;

    // 妫€鏌ユ槸鍚﹀凡缁忔墽琛岃繃
    String lastExecutionTime = redisTemplate.opsForValue().get(statusKey);
    if (lastExecutionTime != null) {
      try {
        long lastTime = Long.parseLong(lastExecutionTime);
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastTime < MIN_EXECUTION_INTERVAL * 1000) {
          log.debug("[浠〃鐩樼粺璁 璺濈涓婃鎵ц鏃堕棿涓嶈冻{}绉掞紝璺宠繃鏈鎵ц", MIN_EXECUTION_INTERVAL);
          return;
        }
      } catch (NumberFormatException e) {
        log.warn("[浠〃鐩樼粺璁 瑙ｆ瀽涓婃鎵ц鏃堕棿澶辫触", e);
      }
    }

    // 灏濊瘯鑾峰彇鍒嗗竷寮忛攣
    Boolean lockAcquired =
        redisTemplate
            .opsForValue()
            .setIfAbsent(
                lockKey,
                String.valueOf(System.currentTimeMillis()),
                LOCK_TIMEOUT,
                TimeUnit.SECONDS);

    if (Boolean.TRUE.equals(lockAcquired)) {
      try {
        log.debug("[浠〃鐩樼粺璁 鑾峰彇鍒板垎甯冨紡閿侊紝寮€濮嬫墽琛?0鍒嗛挓鏁版嵁搴撳埛鏂?);

        LocalDate todayDate = LocalDate.now();

        // 鍒锋柊骞冲彴娑堟伅缁熻鏁版嵁
        refreshPlatformMessageStatistics(todayDate);

        // 鍒锋柊浜у搧娑堟伅缁熻鏁版嵁
        refreshProductMessageStatistics(todayDate);

        // 璁板綍鎵ц鏃堕棿
        redisTemplate
            .opsForValue()
            .set(
                statusKey,
                String.valueOf(System.currentTimeMillis()),
                LOCK_TIMEOUT,
                TimeUnit.SECONDS);

        log.debug("[浠〃鐩樼粺璁 10鍒嗛挓鏁版嵁搴撳埛鏂板畬鎴?);
      } catch (Exception e) {
        log.error("[浠〃鐩樼粺璁 10鍒嗛挓鏁版嵁搴撳埛鏂板け璐?, e);
      } finally {
        // 閲婃斁閿?        redisTemplate.delete(lockKey);
        log.debug("[浠〃鐩樼粺璁 閲婃斁鍒嗗竷寮忛攣");
      }
    } else {
      log.debug("[浠〃鐩樼粺璁 鏈幏鍙栧埌鍒嗗竷寮忛攣锛岃烦杩囨湰娆℃墽琛?);
    }
  }

  /** 鍒锋柊骞冲彴娑堟伅缁熻鏁版嵁 */
  private void refreshPlatformMessageStatistics(LocalDate date) {
    try {
      List<String> platforms = getAllPlatforms();
      String dateKey = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

      for (String platform : platforms) {
        // 鏌ヨ骞冲彴娑堟伅缁熻 - 姣忎釜骞冲彴鏈夌嫭绔嬬殑key
        String platformKey = String.format("push:platform:%s:%s", dateKey, platform);

        // 浠嶳edis Hash涓幏鍙栧钩鍙扮粺璁℃暟鎹?        Object totalObj = redisTemplate.opsForHash().get(platformKey, "total_count");
        Object successObj = redisTemplate.opsForHash().get(platformKey, "success_count");
        Object failedObj = redisTemplate.opsForHash().get(platformKey, "failed_count");
        Object retryObj = redisTemplate.opsForHash().get(platformKey, "retry_count");
        Object pushObj = redisTemplate.opsForHash().get(platformKey, "push_count");

        long totalValue = totalObj != null ? Long.parseLong(totalObj.toString()) : 0L;
        long successValue = successObj != null ? Long.parseLong(successObj.toString()) : 0L;
        long failedValue = failedObj != null ? Long.parseLong(failedObj.toString()) : 0L;
        long retryValue = retryObj != null ? Long.parseLong(retryObj.toString()) : 0L;
        long pushValue = pushObj != null ? Long.parseLong(pushObj.toString()) : 0L;

        // 鏇存柊骞冲彴娑堟伅鎬绘暟
        IoTDashboardStatistics platformTotal =
            IoTDashboardStatistics.builder()
                .statDate(date)
                .productKey(null)
                .channel(platform.toUpperCase())
                .metricType(IoTDashboardStatistics.MetricType.MESSAGE_TOTAL.getCode())
                .metricValue(totalValue)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();

        log.info(
            "[浠〃鐩樼粺璁 骞冲彴缁熻 - 鏃ユ湡:{}, 浜у搧:{}, 娓犻亾:{}, 绫诲瀷:{}, 鍊?{}",
            platformTotal.getStatDate(),
            platformTotal.getProductKey(),
            platformTotal.getChannel(),
            platformTotal.getMetricType(),
            platformTotal.getMetricValue());

        // 鎵ц鍓嶈褰?        log.debug("[浠〃鐩樼粺璁 鍑嗗鎵цrecordStatistics锛屽钩鍙? {}", platform);
        dashboardService.recordStatistics(platformTotal);
        log.debug("[浠〃鐩樼粺璁 recordStatistics鎵ц瀹屾垚锛屽钩鍙? {}", platform);

        // 鏇存柊骞冲彴鎺ㄩ€佹秷鎭暟
        IoTDashboardStatistics platformPush =
            IoTDashboardStatistics.builder()
                .statDate(date)
                .productKey(null)
                .channel(platform.toUpperCase())
                .metricType(IoTDashboardStatistics.MetricType.MESSAGE_PUSH.getCode())
                .metricValue(pushValue)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        dashboardService.recordStatistics(platformPush);

        // 鏇存柊骞冲彴鎴愬姛娑堟伅鏁?        IoTDashboardStatistics platformSuccess =
            IoTDashboardStatistics.builder()
                .statDate(date)
                .productKey(null)
                .channel(platform.toUpperCase())
                .metricType(IoTDashboardStatistics.MetricType.MESSAGE_SUCCESS.getCode())
                .metricValue(successValue)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        dashboardService.recordStatistics(platformSuccess);

        // 鏇存柊骞冲彴澶辫触娑堟伅鏁?        IoTDashboardStatistics platformFailed =
            IoTDashboardStatistics.builder()
                .statDate(date)
                .productKey(null)
                .channel(platform.toUpperCase())
                .metricType(IoTDashboardStatistics.MetricType.MESSAGE_FAILED.getCode())
                .metricValue(failedValue)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        dashboardService.recordStatistics(platformFailed);

        // 鏇存柊骞冲彴閲嶈瘯娑堟伅鏁?        IoTDashboardStatistics platformRetry =
            IoTDashboardStatistics.builder()
                .statDate(date)
                .productKey(null)
                .channel(platform.toUpperCase())
                .metricType(IoTDashboardStatistics.MetricType.MESSAGE_RETRY.getCode())
                .metricValue(retryValue)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        dashboardService.recordStatistics(platformRetry);

        log.debug(
            "[浠〃鐩樼粺璁 骞冲彴{}缁熻鍒锋柊瀹屾垚: 鎬绘暟={}, 鎺ㄩ€?{}, 鎴愬姛={}, 澶辫触={}, 閲嶈瘯={}",
            platform,
            totalValue,
            pushValue,
            successValue,
            failedValue,
            retryValue);
      }
    } catch (Exception e) {
      log.error("[浠〃鐩樼粺璁 骞冲彴娑堟伅缁熻鍒锋柊澶辫触", e);
    }
  }

  /** 鍒锋柊浜у搧娑堟伅缁熻鏁版嵁 */
  private void refreshProductMessageStatistics(LocalDate date) {
    try {
      // 鑾峰彇鎵€鏈夋椿璺冪殑浜у搧key
      List<String> productKeys = getActiveProductKeys();
      String dateKey = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

      for (String productKey : productKeys) {
        // 鏌ヨ浜у搧娑堟伅缁熻
        String productStatsKey = String.format("push:product:%s:%s", dateKey, productKey);

        // 浠嶳edis Hash涓幏鍙栦骇鍝佺粺璁℃暟鎹?        Object totalObj = redisTemplate.opsForHash().get(productStatsKey, "total");
        Object successObj = redisTemplate.opsForHash().get(productStatsKey, "success");
        Object failedObj = redisTemplate.opsForHash().get(productStatsKey, "failed");
        Object retryObj = redisTemplate.opsForHash().get(productStatsKey, "retry");
        Object pushObj = redisTemplate.opsForHash().get(productStatsKey, "push");

        long totalValue = totalObj != null ? Long.parseLong(totalObj.toString()) : 0L;
        long successValue = successObj != null ? Long.parseLong(successObj.toString()) : 0L;
        long failedValue = failedObj != null ? Long.parseLong(failedObj.toString()) : 0L;
        long retryValue = retryObj != null ? Long.parseLong(retryObj.toString()) : 0L;
        long pushValue = pushObj != null ? Long.parseLong(pushObj.toString()) : 0L;

        // 鏇存柊浜у搧娑堟伅鎬绘暟
        IoTDashboardStatistics productTotal =
            IoTDashboardStatistics.builder()
                .statDate(date)
                .productKey(productKey)
                .channel(null)
                .metricType(IoTDashboardStatistics.MetricType.MESSAGE_TOTAL.getCode())
                .metricValue(totalValue)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        dashboardService.recordStatistics(productTotal);

        // 鏇存柊浜у搧鎺ㄩ€佹秷鎭暟
        IoTDashboardStatistics productPush =
            IoTDashboardStatistics.builder()
                .statDate(date)
                .productKey(productKey)
                .channel(null)
                .metricType(IoTDashboardStatistics.MetricType.MESSAGE_PUSH.getCode())
                .metricValue(pushValue)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        dashboardService.recordStatistics(productPush);

        // 鏇存柊浜у搧鎴愬姛娑堟伅鏁?        IoTDashboardStatistics productSuccess =
            IoTDashboardStatistics.builder()
                .statDate(date)
                .productKey(productKey)
                .channel(null)
                .metricType(IoTDashboardStatistics.MetricType.MESSAGE_SUCCESS.getCode())
                .metricValue(successValue)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        dashboardService.recordStatistics(productSuccess);

        // 鏇存柊浜у搧澶辫触娑堟伅鏁?        IoTDashboardStatistics productFailed =
            IoTDashboardStatistics.builder()
                .statDate(date)
                .productKey(productKey)
                .channel(null)
                .metricType(IoTDashboardStatistics.MetricType.MESSAGE_FAILED.getCode())
                .metricValue(failedValue)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        dashboardService.recordStatistics(productFailed);

        // 鏇存柊浜у搧閲嶈瘯娑堟伅鏁?        IoTDashboardStatistics productRetry =
            IoTDashboardStatistics.builder()
                .statDate(date)
                .productKey(productKey)
                .channel(null)
                .metricType(IoTDashboardStatistics.MetricType.MESSAGE_RETRY.getCode())
                .metricValue(retryValue)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        dashboardService.recordStatistics(productRetry);

        log.debug(
            "[浠〃鐩樼粺璁 浜у搧{}缁熻鍒锋柊瀹屾垚: 鎬绘暟={}, 鎺ㄩ€?{}, 鎴愬姛={}, 澶辫触={}, 閲嶈瘯={}",
            productKey,
            totalValue,
            pushValue,
            successValue,
            failedValue,
            retryValue);
      }
    } catch (Exception e) {
      log.error("[浠〃鐩樼粺璁 浜у搧娑堟伅缁熻鍒锋柊澶辫触", e);
    }
  }

  /** 鑾峰彇娲昏穬鐨勪骇鍝乲ey鍒楄〃 */
  private List<String> getActiveProductKeys() {
    try {
      // 浠嶱ushStatisticsProcessor鐨勬湰鍦扮紦瀛樹腑鑾峰彇娲昏穬鐨勪骇鍝乲ey
      List<String> productKeys = pushStatisticsProcessor.getActiveProductKeys();
      log.info(
          "[浠〃鐩樼粺璁 浠嶱ushStatisticsProcessor鑾峰彇鍒?{} 涓椿璺冧骇鍝乲ey: {}", productKeys.size(), productKeys);
      return productKeys;

    } catch (Exception e) {
      log.error("[浠〃鐩樼粺璁 鑾峰彇娲昏穬浜у搧key澶辫触", e);
      // 寮傚父鏃惰繑鍥炵┖鍒楄〃锛屼笉杩涜浠讳綍缁熻
      return new ArrayList<>();
    }
  }

  /** 鎵嬪姩鍒锋柊缁熻鏁版嵁 */
  public void manualRefreshStatistics() {
    log.debug("[浠〃鐩樼粺璁 鎵嬪姩瑙﹀彂缁熻鏁版嵁鍒锋柊");
    refreshDatabaseStatisticsWithLock();
  }

  /** 妫€鏌ユ寚瀹氭棩鏈熺殑缁熻鏁版嵁鏄惁瀛樺湪 */
  public boolean checkStatisticsExists(LocalDate date) {
    try {
      // 妫€鏌ユ槸鍚﹀瓨鍦ㄥ綋澶╃殑MESSAGE_TOTAL璁板綍
      IoTDashboardStatistics query =
          IoTDashboardStatistics.builder()
              .statDate(date)
              .productKey(null)
              .channel(null)
              .metricType(IoTDashboardStatistics.MetricType.MESSAGE_TOTAL.getCode())
              .build();

      List<IoTDashboardStatistics> existingStats = dashboardStatisticsMapper.select(query);
      return !existingStats.isEmpty();
    } catch (Exception e) {
      log.error("[浠〃鐩樼粺璁 妫€鏌ョ粺璁℃暟鎹瓨鍦ㄦ€уけ璐?, e);
      return false;
    }
  }

  /** 娓呯悊閲嶅鐨勭粺璁℃暟鎹?*/
  public void cleanupDuplicateStatistics(LocalDate date) {
    try {
      log.debug("[浠〃鐩樼粺璁 寮€濮嬫竻鐞唟}鐨勯噸澶嶇粺璁℃暟鎹?, date);

      // 鍒犻櫎鎸囧畾鏃ユ湡鐨勬墍鏈夌粺璁℃暟鎹?      int deletedCount = dashboardStatisticsMapper.deleteByDate(date);

      log.debug("[浠〃鐩樼粺璁 娓呯悊瀹屾垚锛屽垹闄や簡{}鏉￠噸澶嶈褰?, deletedCount);
    } catch (Exception e) {
      log.error("[浠〃鐩樼粺璁 娓呯悊閲嶅缁熻鏁版嵁澶辫触", e);
    }
  }
}

