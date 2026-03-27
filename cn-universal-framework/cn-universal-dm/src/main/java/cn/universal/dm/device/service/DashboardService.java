package cn.universal.dm.device.service;

import cn.universal.dm.device.service.push.processor.PushStatisticsProcessor;
import cn.universal.persistence.entity.IoTDashboardStatistics;
import cn.universal.persistence.mapper.IoTDashboardStatisticsMapper;
import cn.universal.persistence.mapper.IoTDeviceMapper;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/**
 * 浠〃鐩樻湇鍔? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
@Slf4j
@Service
public class DashboardService {

  @Autowired private IoTDashboardStatisticsMapper dashboardStatisticsMapper;

  @Autowired private StringRedisTemplate redisTemplate;

  @Autowired private SystemMonitorService systemMonitorService;

  @Autowired private PushStatisticsProcessor pushStatisticsProcessor;

  @Autowired private IoTDeviceMapper ioTDeviceMapper;

  private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

  /**
   * 璁板綍缁熻鏁版嵁
   *
   * @param statistics 缁熻鏁版嵁
   */
  public void recordStatistics(IoTDashboardStatistics statistics) {
    try {
      // 鍏堟煡鎵炬槸鍚﹀瓨鍦ㄨ褰?      IoTDashboardStatistics existing =
          dashboardStatisticsMapper.selectByUniqueKey(
              statistics.getStatDate(),
              statistics.getProductKey(),
              statistics.getChannel(),
              statistics.getMetricType());

      if (existing == null) {
        // 涓嶅瓨鍦ㄥ垯鎻掑叆鏂拌褰?        statistics.setCreateTime(LocalDateTime.now());
        statistics.setUpdateTime(LocalDateTime.now());
        dashboardStatisticsMapper.insert(statistics);
        log.debug("[浠〃鐩樼粺璁 鎻掑叆鏂拌褰? {}", statistics);
      } else {
        // 瀛樺湪鍒欐洿鏂拌褰?        dashboardStatisticsMapper.updateByUniqueKey(
            statistics.getStatDate(),
            statistics.getProductKey(),
            statistics.getChannel(),
            statistics.getMetricType(),
            statistics.getMetricValue(),
            LocalDateTime.now());
        log.debug("[浠〃鐩樼粺璁 鏇存柊鐜版湁璁板綍: {}", statistics);
      }
    } catch (Exception e) {
      log.error("[浠〃鐩樼粺璁 璁板綍缁熻鏁版嵁澶辫触: {}", statistics, e);
    }
  }

  /**
   * 鎵归噺璁板綍缁熻鏁版嵁
   *
   * @param statisticsList 缁熻鏁版嵁鍒楄〃
   */
  public void batchRecordStatistics(List<IoTDashboardStatistics> statisticsList) {
    if (statisticsList == null || statisticsList.isEmpty()) {
      return;
    }

    for (IoTDashboardStatistics statistics : statisticsList) {
      recordStatistics(statistics);
    }
  }

  /** 璋冭瘯鏂规硶锛氭煡鐪嬫暟鎹簱涓殑缁熻璁板綍 */
  public List<IoTDashboardStatistics> debugStatistics(LocalDate date) {
    log.info("[浠〃鐩樿皟璇昡 鏌ヨ鏃ユ湡: {}", date);

    // 鏌ヨ鎵€鏈夎褰?    List<IoTDashboardStatistics> allRecords =
        dashboardStatisticsMapper.selectByDateAndMetric(date, null, null, null);

    log.info("[浠〃鐩樿皟璇昡 鎵惧埌 {} 鏉¤褰?, allRecords.size());

    for (IoTDashboardStatistics record : allRecords) {
      log.info(
          "[浠〃鐩樿皟璇昡 璁板綍: date={}, product={}, channel={}, type={}, value={}",
          record.getStatDate(),
          record.getProductKey(),
          record.getChannel(),
          record.getMetricType(),
          record.getMetricValue());
    }

    return allRecords;
  }

  /** 鑾峰彇瀹炴椂鏁版嵁 */
  public Map<String, Object> getRealtimeData() {
    return getTodayOverview(); // 瀹炴椂鏁版嵁灏辨槸浠婃棩姒傝
  }

  /** 鑾峰彇鍥捐〃鏁版嵁 */
  public Map<String, Object> getChartData(LocalDate date, String type, String channel) {
    Map<String, Object> chartData = new HashMap<>();

    try {
      String dateKey = date.format(DATE_FORMATTER);

      switch (type) {
        case "device_trend":
          chartData = getDeviceTrendData(dateKey);
          break;
        case "message_trend":
          chartData = getMessageTrendData(dateKey, channel);
          break;
        case "channel_distribution":
          chartData = getChannelDistributionData(dateKey);
          break;
        case "performance_metrics":
          chartData = getPerformanceMetricsData(dateKey);
          break;
        default:
          chartData.put("error", "涓嶆敮鎸佺殑鍥捐〃绫诲瀷: " + type);
      }
    } catch (Exception e) {
      log.error("[浠〃鐩榏 鑾峰彇鍥捐〃鏁版嵁澶辫触锛岀被鍨? {}", type, e);
      chartData.put("error", "鑾峰彇鍥捐〃鏁版嵁澶辫触");
    }

    return chartData;
  }

  /** 鑾峰彇绯荤粺鐩戞帶鏁版嵁 */
  public Map<String, Object> getSystemMonitorData() {
    Map<String, Object> monitorData = new HashMap<>();

    try {
      // 鑾峰彇绯荤粺鐩戞帶鏁版嵁
      Map<String, Object> systemMetrics = systemMonitorService.getSystemMetrics();

      // 鑾峰彇绯荤粺淇℃伅
      Map<String, Object> systemInfo = systemMonitorService.getSystemInfo();

      monitorData.put("systemMetrics", systemMetrics);
      monitorData.put("systemInfo", systemInfo);
      monitorData.put("isLinuxSystem", systemMonitorService.isLinuxSystem());
      monitorData.put("timestamp", System.currentTimeMillis());

    } catch (Exception e) {
      log.error("[浠〃鐩榏 鑾峰彇绯荤粺鐩戞帶鏁版嵁澶辫触", e);
      monitorData.put("error", "鑾峰彇绯荤粺鐩戞帶鏁版嵁澶辫触");
    }

    return monitorData;
  }

  /** 鑾峰彇缁熻绠＄悊鍣ㄧ姸鎬?*/
  public Map<String, Object> getStatisticsManagerStatus() {
    return pushStatisticsProcessor.getManagerStatus();
  }

  /** 寮哄埗鍒锋柊缁熻鍒癛edis */
  public void forceFlushStatistics() {
    pushStatisticsProcessor.forceFlushToRedis();
  }

  /** 鑾峰彇绯荤粺鐩戞帶鏈嶅姟 */
  public SystemMonitorService getSystemMonitorService() {
    return systemMonitorService;
  }

  /** 鑾峰彇浠婃棩姒傝鏁版嵁 */
  public Map<String, Object> getTodayOverview() {
    Map<String, Object> overview = new HashMap<>();

    try {
      LocalDate today = LocalDate.now();
      String dateKey = today.format(DATE_FORMATTER);

      // 璁惧缁熻
      Map<String, Object> deviceStats = getDeviceStats(dateKey);
      overview.put("deviceStats", deviceStats);

      // 娑堟伅缁熻
      Map<String, Object> messageStats = getMessageStats(dateKey);
      overview.put("messageStats", messageStats);

      // 鎬ц兘缁熻
      Map<String, Object> performanceStats = getPerformanceStats(dateKey);
      overview.put("performanceStats", performanceStats);

      // 娓犻亾缁熻
      Map<String, Object> channelStats = getChannelStats(dateKey);
      overview.put("channelStats", channelStats);

      overview.put("timestamp", System.currentTimeMillis());

    } catch (Exception e) {
      log.error("[浠〃鐩榏 鑾峰彇浠婃棩姒傝鏁版嵁澶辫触", e);
      overview.put("error", "鑾峰彇浠婃棩姒傝鏁版嵁澶辫触");
    }

    return overview;
  }

  /** 鑾峰彇浠婃棩姒傝鏁版嵁锛堝甫鐢ㄦ埛鏉冮檺杩囨护锛?*/
  public Map<String, Object> getTodayOverviewWithUserFilter(String unionId, boolean isAdmin) {
    Map<String, Object> overview = new HashMap<>();

    try {
      LocalDate today = LocalDate.now();
      String dateKey = today.format(DATE_FORMATTER);

      // 璁惧缁熻锛堟牴鎹敤鎴锋潈闄愯繃婊わ級
      Map<String, Object> deviceStats = getDeviceStatsWithUserFilter(dateKey, unionId, isAdmin);
      overview.put("deviceStats", deviceStats);

      // 娑堟伅缁熻锛堟牴鎹敤鎴锋潈闄愯繃婊わ級
      Map<String, Object> messageStats = getMessageStatsWithUserFilter(dateKey, unionId, isAdmin);
      overview.put("messageStats", messageStats);

      // 鎬ц兘缁熻
      Map<String, Object> performanceStats = getPerformanceStats(dateKey);
      overview.put("performanceStats", performanceStats);

      // 娓犻亾缁熻锛堟牴鎹敤鎴锋潈闄愯繃婊わ級
      Map<String, Object> channelStats = getChannelStatsWithUserFilter(dateKey, unionId, isAdmin);
      overview.put("channelStats", channelStats);

      overview.put("timestamp", System.currentTimeMillis());

    } catch (Exception e) {
      log.error("[浠〃鐩榏 鑾峰彇浠婃棩姒傝鏁版嵁澶辫触", e);
      overview.put("error", "鑾峰彇浠婃棩姒傝鏁版嵁澶辫触");
    }

    return overview;
  }

  /** 浠庢暟鎹簱鑾峰彇璁惧缁熻鏁版嵁锛堝甫鐢ㄦ埛鏉冮檺杩囨护锛?*/
  public Map<String, Object> getDeviceStatsFromDB(String unionId, boolean isAdmin) {
    Map<String, Object> deviceStats = new HashMap<>();

    try {
      long totalDevices = 0;
      long onlineDevices = 0;

      if (isAdmin) {
        // 绠＄悊鍛橈細鏌ヨ鎵€鏈夎澶?        totalDevices = ioTDeviceMapper.countAllDevices();
        onlineDevices = ioTDeviceMapper.countOnlineDevices();
      } else {
        // 鏅€氱敤鎴凤細鍙煡璇㈣嚜宸辩殑璁惧
        totalDevices = ioTDeviceMapper.countDevicesByCreator(unionId);
        onlineDevices = ioTDeviceMapper.countOnlineDevicesByCreator(unionId);
      }

      long offlineDevices = totalDevices - onlineDevices;
      double onlineRate = totalDevices > 0 ? Math.round((double) onlineDevices / totalDevices * 100 * 100.0) / 100.0 : 0.0;

      deviceStats.put("totalDevices", totalDevices);
      deviceStats.put("onlineDevices", onlineDevices);
      deviceStats.put("offlineDevices", offlineDevices);
      deviceStats.put("onlineRate", onlineRate);

      log.debug(
          "[浠〃鐩榏 璁惧缁熻: 鎬绘暟={}, 鍦ㄧ嚎={}, 绂荤嚎={}, 鍦ㄧ嚎鐜?{}%",
          totalDevices, onlineDevices, offlineDevices, onlineRate);

    } catch (Exception e) {
      log.error("[浠〃鐩榏 鑾峰彇璁惧缁熻鏁版嵁澶辫触", e);
      deviceStats.put("error", "鑾峰彇璁惧缁熻鏁版嵁澶辫触");
    }

    return deviceStats;
  }

  // ==================== 绉佹湁鏂规硶 ====================

  /** 鑾峰彇璁惧缁熻鏁版嵁锛堝甫鐢ㄦ埛鏉冮檺杩囨护锛?*/
  private Map<String, Object> getDeviceStatsWithUserFilter(
      String dateKey, String unionId, boolean isAdmin) {
    Map<String, Object> deviceStats = new HashMap<>();

    try {
      long totalDevices = 0;
      long onlineDevices = 0;

      if (isAdmin) {
        // 绠＄悊鍛橈細鏌ヨ鎵€鏈夎澶?        totalDevices = ioTDeviceMapper.countAllDevices();
        onlineDevices = ioTDeviceMapper.countOnlineDevices();
      } else {
        // 鏅€氱敤鎴凤細鍙煡璇㈣嚜宸辩殑璁惧
        totalDevices = ioTDeviceMapper.countDevicesByCreator(unionId);
        onlineDevices = ioTDeviceMapper.countOnlineDevicesByCreator(unionId);
      }

      long offlineDevices = totalDevices - onlineDevices;
      double onlineRate = totalDevices > 0 ? Math.round((double) onlineDevices / totalDevices * 100 * 100.0) / 100.0 : 0.0;

      deviceStats.put("totalDevices", totalDevices);
      deviceStats.put("onlineDevices", onlineDevices);
      deviceStats.put("offlineDevices", offlineDevices);
      deviceStats.put("onlineRate", onlineRate);

      log.debug(
          "[浠〃鐩榏 璁惧缁熻(鐢ㄦ埛杩囨护): 鎬绘暟={}, 鍦ㄧ嚎={}, 绂荤嚎={}, 鍦ㄧ嚎鐜?{}%",
          totalDevices, onlineDevices, offlineDevices, onlineRate);

    } catch (Exception e) {
      log.error("[浠〃鐩榏 鑾峰彇璁惧缁熻鏁版嵁澶辫触", e);
      deviceStats.put("totalDevices", 0L);
      deviceStats.put("onlineDevices", 0L);
      deviceStats.put("offlineDevices", 0L);
      deviceStats.put("onlineRate", 0.0);
    }

    return deviceStats;
  }

  /** 鑾峰彇娑堟伅缁熻鏁版嵁锛堝甫鐢ㄦ埛鏉冮檺杩囨护锛?*/
  private Map<String, Object> getMessageStatsWithUserFilter(
      String dateKey, String unionId, boolean isAdmin) {
    Map<String, Object> messageStats = new HashMap<>();

    try {
      if (isAdmin) {
        // 绠＄悊鍛橈細鑾峰彇鎵€鏈夋秷鎭粺璁?        return getMessageStats(dateKey);
      } else {
        // 鏅€氱敤鎴凤細鑾峰彇鑷繁鐨勬秷鎭粺璁?        // 杩欓噷闇€瑕佹牴鎹敤鎴锋潈闄愯繃婊わ紝鏆傛椂杩斿洖绌烘暟鎹?        messageStats.put("totalMessages", 0L);
        messageStats.put("successMessages", 0L);
        messageStats.put("failedMessages", 0L);
        messageStats.put("successRate", 0.0);
        messageStats.put("avgPerHour", 0.0);
      }
    } catch (Exception e) {
      log.error("[浠〃鐩榏 鑾峰彇娑堟伅缁熻鏁版嵁澶辫触", e);
    }

    return messageStats;
  }

  /** 鑾峰彇娓犻亾缁熻鏁版嵁锛堝甫鐢ㄦ埛鏉冮檺杩囨护锛?*/
  private Map<String, Object> getChannelStatsWithUserFilter(
      String dateKey, String unionId, boolean isAdmin) {
    Map<String, Object> channelStats = new HashMap<>();

    try {
      if (isAdmin) {
        // 绠＄悊鍛橈細鑾峰彇鎵€鏈夋笭閬撶粺璁?        return getChannelStats(dateKey);
      } else {
        // 鏅€氱敤鎴凤細鑾峰彇鑷繁鐨勬笭閬撶粺璁?        // 杩欓噷闇€瑕佹牴鎹敤鎴锋潈闄愯繃婊わ紝鏆傛椂杩斿洖绌烘暟鎹?        channelStats.put("channels", new HashMap<>());
      }
    } catch (Exception e) {
      log.error("[浠〃鐩榏 鑾峰彇娓犻亾缁熻鏁版嵁澶辫触", e);
    }

    return channelStats;
  }

  /** 鑾峰彇璁惧缁熻鏁版嵁 */
  private Map<String, Object> getDeviceStats(String dateKey) {
    Map<String, Object> deviceStats = new HashMap<>();

    try {
      // 鐩存帴浠庢暟鎹簱鏌ヨ璁惧鎬绘暟
      long totalDevices = ioTDeviceMapper.countAllDevices();

      // 鐩存帴浠庢暟鎹簱鏌ヨ鍦ㄧ嚎璁惧鏁?      long onlineDevices = ioTDeviceMapper.countOnlineDevices();

      long offlineDevices = totalDevices - onlineDevices;
      double onlineRate = totalDevices > 0 ? Math.round((double) onlineDevices / totalDevices * 100 * 100.0) / 100.0 : 0.0;

      deviceStats.put("totalDevices", totalDevices);
      deviceStats.put("onlineDevices", onlineDevices);
      deviceStats.put("offlineDevices", offlineDevices);
      deviceStats.put("onlineRate", onlineRate);

      log.debug(
          "[浠〃鐩榏 璁惧缁熻: 鎬绘暟={}, 鍦ㄧ嚎={}, 绂荤嚎={}, 鍦ㄧ嚎鐜?{}%",
          totalDevices, onlineDevices, offlineDevices, onlineRate);

    } catch (Exception e) {
      log.error("[浠〃鐩榏 鑾峰彇璁惧缁熻鏁版嵁澶辫触", e);
      deviceStats.put("totalDevices", 0L);
      deviceStats.put("onlineDevices", 0L);
      deviceStats.put("offlineDevices", 0L);
      deviceStats.put("onlineRate", 0.0);
    }

    return deviceStats;
  }

  /** 鑾峰彇娑堟伅缁熻鏁版嵁 */
  private Map<String, Object> getMessageStats(String dateKey) {
    Map<String, Object> messageStats = new HashMap<>();

    try {
      // 娑堟伅鎬绘暟
      String totalKey = String.format("dashboard:metric:%s:all:all:all:message_total", dateKey);
      String totalValue = redisTemplate.opsForValue().get(totalKey);
      long totalMessages = totalValue != null ? Long.valueOf(totalValue) : 0L;

      // 鎴愬姛娑堟伅鏁?      String successKey = String.format("dashboard:metric:%s:all:all:all:message_success", dateKey);
      String successValue = redisTemplate.opsForValue().get(successKey);
      long successMessages = successValue != null ? Long.valueOf(successValue) : 0L;

      // 澶辫触娑堟伅鏁?      String failedKey = String.format("dashboard:metric:%s:all:all:all:message_failed", dateKey);
      String failedValue = redisTemplate.opsForValue().get(failedKey);
      long failedMessages = failedValue != null ? Long.valueOf(failedValue) : 0L;

      messageStats.put("totalMessages", totalMessages);
      messageStats.put("successMessages", successMessages);
      messageStats.put("failedMessages", failedMessages);
      messageStats.put(
          "successRate", totalMessages > 0 ? (double) successMessages / totalMessages * 100 : 0.0);
      messageStats.put("avgPerHour", totalMessages / 24.0); // 鍋囪24灏忔椂

    } catch (Exception e) {
      log.error("[浠〃鐩榏 鑾峰彇娑堟伅缁熻鏁版嵁澶辫触", e);
    }

    return messageStats;
  }

  /** 鑾峰彇鎬ц兘缁熻鏁版嵁 */
  private Map<String, Object> getPerformanceStats(String dateKey) {
    Map<String, Object> performanceStats = new HashMap<>();

    try {
      // 骞冲潎鍝嶅簲鏃堕棿
      String responseTimeKey =
          String.format("dashboard:metric:%s:all:all:all:response_time_total", dateKey);
      String responseCountKey =
          String.format("dashboard:metric:%s:all:all:all:response_count", dateKey);

      String totalTime = redisTemplate.opsForValue().get(responseTimeKey);
      String count = redisTemplate.opsForValue().get(responseCountKey);

      double avgResponseTime = 0.0;
      if (totalTime != null && count != null) {
        long total = Long.valueOf(totalTime);
        long responseCount = Long.valueOf(count);
        avgResponseTime = responseCount > 0 ? (double) total / responseCount : 0.0;
      }

      performanceStats.put("avgResponseTime", avgResponseTime);
      performanceStats.put("messageProcessingSpeed", getMessageProcessingSpeed(dateKey));
      performanceStats.put("systemThroughput", getSystemThroughput());
      performanceStats.put("connectionStability", getConnectionStability(dateKey));

    } catch (Exception e) {
      log.error("[浠〃鐩榏 鑾峰彇鎬ц兘缁熻鏁版嵁澶辫触", e);
    }

    return performanceStats;
  }

  /** 鑾峰彇娓犻亾缁熻鏁版嵁 */
  private Map<String, Object> getChannelStats(String dateKey) {
    Map<String, Object> channelStats = new HashMap<>();

    try {
      String[] channels = {"HTTP", "MQTT", "TCP", "Kafka"};
      Map<String, Long> channelData = new HashMap<>();

      for (String channel : channels) {
        String channelKey =
            String.format("dashboard:metric:%s:all:%s:all:message_total", dateKey, channel);
        String value = redisTemplate.opsForValue().get(channelKey);
        long count = value != null ? Long.valueOf(value) : 0L;
        channelData.put(channel, count);
      }

      channelStats.put("channels", channelData);

    } catch (Exception e) {
      log.error("[浠〃鐩榏 鑾峰彇娓犻亾缁熻鏁版嵁澶辫触", e);
    }

    return channelStats;
  }

  /** 鑾峰彇娑堟伅澶勭悊閫熷害锛堟秷鎭?绉掞級 */
  private double getMessageProcessingSpeed(String dateKey) {
    try {
      String totalKey = String.format("dashboard:metric:%s:all:all:all:message_total", dateKey);
      String value = redisTemplate.opsForValue().get(totalKey);
      long totalMessages = value != null ? Long.valueOf(value) : 0L;
      return totalMessages > 0 ? (double) totalMessages / 86400 : 0.0; // 86400绉?澶?    } catch (Exception e) {
      log.error("[浠〃鐩榏 鑾峰彇娑堟伅澶勭悊閫熷害澶辫触", e);
    }
    return 0.0;
  }

  /** 鑾峰彇绯荤粺鍚炲悙閲忥紙MB/s锛?*/
  private double getSystemThroughput() {
    // 杩欓噷鍙互闆嗘垚绯荤粺鐩戞帶鏁版嵁
    // 鏆傛椂杩斿洖妯℃嫙鏁版嵁
    return Math.random() * 10.0 + 1.0; // 1.0-11.0 MB/s
  }

  /** 鑾峰彇杩炴帴绋冲畾鎬э紙%锛?*/
  private double getConnectionStability(String dateKey) {
    try {
      String totalKey = String.format("dashboard:metric:%s:all:all:all:device_total", dateKey);
      String onlineKey = String.format("dashboard:metric:%s:all:all:all:device_online", dateKey);

      String totalValue = redisTemplate.opsForValue().get(totalKey);
      String onlineValue = redisTemplate.opsForValue().get(onlineKey);

      if (totalValue != null && onlineValue != null) {
        long total = Long.valueOf(totalValue);
        long online = Long.valueOf(onlineValue);
        return total > 0 ? (double) online / total * 100 : 0.0;
      }
    } catch (Exception e) {
      log.error("[浠〃鐩榏 鑾峰彇杩炴帴绋冲畾鎬уけ璐?, e);
    }
    return 0.0;
  }

  /** 鑾峰彇璁惧瓒嬪娍鏁版嵁 */
  private Map<String, Object> getDeviceTrendData(String dateKey) {
    Map<String, Object> data = new HashMap<>();
    // 杩欓噷鍙互瀹炵幇24灏忔椂璁惧鍦ㄧ嚎瓒嬪娍鏁版嵁
    // 鏆傛椂杩斿洖妯℃嫙鏁版嵁
    data.put("title", "璁惧鍦ㄧ嚎瓒嬪娍");
    data.put("series", new Object[0]); // 瀹為檯搴旇杩斿洖24灏忔椂鏁版嵁
    return data;
  }

  /** 鑾峰彇娑堟伅瓒嬪娍鏁版嵁 */
  private Map<String, Object> getMessageTrendData(String dateKey, String channel) {
    Map<String, Object> data = new HashMap<>();
    // 杩欓噷鍙互瀹炵幇24灏忔椂娑堟伅瓒嬪娍鏁版嵁
    data.put("title", "娑堟伅閲忚秼鍔?);
    data.put("series", new Object[0]); // 瀹為檯搴旇杩斿洖24灏忔椂鏁版嵁
    return data;
  }

  /** 鑾峰彇娓犻亾鍒嗗竷鏁版嵁 */
  private Map<String, Object> getChannelDistributionData(String dateKey) {
    Map<String, Object> data = new HashMap<>();
    data.put("title", "娓犻亾娑堟伅鍒嗗竷");
    data.put("series", new Object[0]); // 瀹為檯搴旇杩斿洖娓犻亾鍒嗗竷鏁版嵁
    return data;
  }

  /** 鑾峰彇鎬ц兘鎸囨爣鏁版嵁 */
  private Map<String, Object> getPerformanceMetricsData(String dateKey) {
    Map<String, Object> data = new HashMap<>();
    data.put("title", "绯荤粺鎬ц兘鎸囨爣");
    data.put("series", new Object[0]); // 瀹為檯搴旇杩斿洖鎬ц兘鎸囨爣鏁版嵁
    return data;
  }
}

