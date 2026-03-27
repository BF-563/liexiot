package cn.universal.mqtt.protocol.third;

import cn.universal.common.utils.DelayedTaskUtil;
import cn.universal.mqtt.protocol.metrics.MqttMetricsMananer;
import cn.universal.mqtt.protocol.metrics.MqttMetricsSnapshot;
import cn.universal.mqtt.protocol.system.SysMQTTManager;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * MQTT缁熻淇℃伅瀹氭湡鎵撳嵃鏈嶅姟
 *
 * <p>瀹氭湡鏀堕泦骞舵墦鍗癕QTT妯″潡鐨勫叧閿粺璁′俊鎭紝鍖呮嫭锛?- 閰嶇疆缁熻 - 杩炴帴鐘舵€佺粺璁?- 鎬ц兘鎸囨爣缁熻 - 绯荤粺鍋ュ悍鐘舵€?@Author gitee.com/LiexIoT
 *
 * @since 2025/1/20
 */
@Slf4j(topic = "mqtt")
@Service
public class MQTTStatisticsLogger {

  @Autowired private ThirdMQTTConfigService mqttConfigService;

  @Autowired private ThirdMQTTServerManager mqttServerManager;

  @Autowired private SysMQTTManager sysMQTTManager;

  @Autowired private MqttMetricsMananer metricsCollector;

  @Value("${mqtt.v2.statistics.logging.enabled:true}")
  private boolean loggingEnabled;

  @Value("${mqtt.v2.statistics.logging.interval:3600}")
  private int loggingIntervalSeconds;

  @Value("${mqtt.v2.statistics.logging.detailed:false}")
  private boolean detailedLogging;

  private static final DateTimeFormatter TIME_FORMATTER =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  @Resource private DelayedTaskUtil delayedTaskUtil;

  @PostConstruct
  public void init() {
    if (!loggingEnabled) {
      log.info("[MQTT_STATS] 缁熻淇℃伅鏃ュ織鎵撳嵃宸茬鐢?);
      return;
    }

    log.info(
        "[MQTT_STATS] 鍚姩缁熻淇℃伅瀹氭湡鎵撳嵃鏈嶅姟锛岄棿闅? {}绉?({}鍒嗛挓)",
        loggingIntervalSeconds,
        loggingIntervalSeconds / 60);
    delayedTaskUtil.putFixedDelayTask(
        () -> {
          logStatistics();
        },
        300,
        loggingIntervalSeconds,
        TimeUnit.SECONDS);
  }

  @PreDestroy
  public void destroy() {
    log.warn("寮€濮媎estroy锛孧QTTStatisticsLogger");
  }

  /** 鎵撳嵃缁熻淇℃伅 */
  private void logStatistics() {
    try {
      String timestamp = LocalDateTime.now().format(TIME_FORMATTER);

      // 鎵撳嵃鍩虹缁熻淇℃伅
      logBasicStatistics(timestamp);

      // 濡傛灉鍚敤璇︾粏鏃ュ織锛屾墦鍗版洿澶氫俊鎭?      if (detailedLogging) {
        logDetailedStatistics(timestamp);
      }

    } catch (Exception e) {
      log.error("[MQTT_STATS] 鎵撳嵃缁熻淇℃伅澶辫触: ", e);
    }
  }

  /** 鎵撳嵃鍩虹缁熻淇℃伅 */
  private void logBasicStatistics(String timestamp) {
    try {
      // 閰嶇疆缁熻
      String configStats = mqttConfigService.getCompleteConfigStatistics();

      // 杩炴帴缁熻
      Map<String, String> allStatus = mqttServerManager.getAllClientStatus();
      long connectedCount =
          allStatus.values().stream().filter(status -> "CONNECTED".equals(status)).count();
      long disconnectedCount =
          allStatus.values().stream().filter(status -> "DISCONNECTED".equals(status)).count();
      long systemCoveredCount =
          allStatus.values().stream()
              .filter(status -> "SYSTEM_MQTT_COVERED".equals(status))
              .count();
      long errorCount =
          allStatus.values().stream().filter(status -> status.startsWith("ERROR")).count();
      long effectiveConnected = connectedCount + systemCoveredCount;

      // 鎬ц兘鎸囨爣
      MqttMetricsSnapshot snapshot = metricsCollector.getSnapshot();

      log.debug("[MQTT_STATS] ========== MQTT 缁熻淇℃伅 [{}] ==========", timestamp);
      log.debug("[MQTT_STATS] 閰嶇疆缁熻: {}", configStats);
      double connectionRate =
          allStatus.size() > 0 ? (effectiveConnected * 100.0 / allStatus.size()) : 0.0;
      log.info(
          "[MQTT_STATS] 杩炴帴鐘舵€? 鎬绘暟={}, 宸茶繛鎺?{}, 鏂紑={}, 绯荤粺瑕嗙洊={}, 閿欒={}, 鏈夋晥杩炴帴鐜?{}%",
          allStatus.size(),
          connectedCount,
          disconnectedCount,
          systemCoveredCount,
          errorCount,
          String.format("%.2f", connectionRate));
      log.debug(
          "[MQTT_STATS] 鎬ц兘鎸囨爣: 娑堟伅澶勭悊={}, 骞冲潎寤惰繜={}ms, 閿欒鐜?{}%",
          snapshot.getTotalMessageCount(),
          snapshot.getAverageProcessingTime(),
          String.format("%.2f", snapshot.getErrorRate()));
      log.debug("[MQTT_STATS] 绯荤粺MQTT: {}", sysMQTTManager.isEnabled() ? "宸插惎鐢? : "鏈惎鐢?);
      log.debug("[MQTT_STATS] =================================================");

    } catch (Exception e) {
      log.error("[MQTT_STATS] 鑾峰彇鍩虹缁熻淇℃伅澶辫触: ", e);
    }
  }

  /** 鎵撳嵃璇︾粏缁熻淇℃伅 */
  private void logDetailedStatistics(String timestamp) {
    try {
      log.info("[MQTT_STATS] ========== 璇︾粏缁熻淇℃伅 [{}] ==========", timestamp);

      // 浜у搧閰嶇疆璇︽儏
      logProductDetails();

      // 杩炴帴璇︽儏
      logConnectionDetails();

      // 鎬ц兘鎸囨爣璇︽儏
      logPerformanceDetails();

      log.info("[MQTT_STATS] =================================================");

    } catch (Exception e) {
      log.error("[MQTT_STATS] 鑾峰彇璇︾粏缁熻淇℃伅澶辫触: ", e);
    }
  }

  /** 鎵撳嵃浜у搧閰嶇疆璇︽儏 */
  private void logProductDetails() {
    try {
      var configDetails = mqttConfigService.getConfigDetails();
      log.info("[MQTT_STATS] 浜у搧閰嶇疆璇︽儏 (鍏眥}涓?:", configDetails.size());

      for (var detail : configDetails) {
        log.info(
            "[MQTT_STATS]   - {}: {} ({}), 鐘舵€? {}",
            detail.get("productKey"),
            detail.get("networkName"),
            detail.get("networkType"),
            detail.get("enabled"));
      }
    } catch (Exception e) {
      log.error("[MQTT_STATS] 鑾峰彇浜у搧閰嶇疆璇︽儏澶辫触: ", e);
    }
  }

  /** 鎵撳嵃杩炴帴璇︽儏 */
  private void logConnectionDetails() {
    try {
      Map<String, String> allStatus = mqttServerManager.getAllClientStatus();
      log.info("[MQTT_STATS] 杩炴帴鐘舵€佽鎯?(鍏眥}涓?:", allStatus.size());

      // 鎸夌姸鎬佸垎缁勭粺璁?      Map<String, Long> statusCounts =
          allStatus.values().stream()
              .collect(
                  java.util.stream.Collectors.groupingBy(
                      java.util.function.Function.identity(),
                      java.util.stream.Collectors.counting()));

      statusCounts.forEach(
          (status, count) -> {
            log.info("[MQTT_STATS]   - {}: {}涓?, status, count);
          });

      // 鎵撳嵃閿欒鐘舵€佺殑璇︾粏淇℃伅
      allStatus.entrySet().stream()
          .filter(entry -> entry.getValue().startsWith("ERROR"))
          .forEach(
              entry -> {
                log.warn("[MQTT_STATS]   閿欒杩炴帴: {} -> {}", entry.getKey(), entry.getValue());
              });

    } catch (Exception e) {
      log.error("[MQTT_STATS] 鑾峰彇杩炴帴璇︽儏澶辫触: ", e);
    }
  }

  /** 鎵撳嵃鎬ц兘鎸囨爣璇︽儏 */
  private void logPerformanceDetails() {
    try {
      MqttMetricsSnapshot snapshot = metricsCollector.getSnapshot();
      log.info("[MQTT_STATS] 鎬ц兘鎸囨爣璇︽儏:");
      log.info("[MQTT_STATS]   - 鎬诲鐞嗘秷鎭? {}", snapshot.getTotalMessageCount());
      log.info("[MQTT_STATS]   - 鎴愬姛澶勭悊: {}", snapshot.getSuccessfulProcessingCount());
      log.info("[MQTT_STATS]   - 澶勭悊閿欒: {}", snapshot.getFailedProcessingCount());
      log.info("[MQTT_STATS]   - 骞冲潎澶勭悊鏃堕棿: {}ms", snapshot.getAverageProcessingTime());
      log.info("[MQTT_STATS]   - 鏈€澶у鐞嗘椂闂? {}ms", snapshot.getMaxProcessingTime());
      log.info("[MQTT_STATS]   - 鏈€灏忓鐞嗘椂闂? {}ms", snapshot.getMinProcessingTime());
      log.info("[MQTT_STATS]   - 娲昏穬瀹㈡埛绔? {}", snapshot.getActiveClientCount());
      log.info("[MQTT_STATS]   - 鍋ュ悍鐘舵€? {}", snapshot.getHealthStatus());

    } catch (Exception e) {
      log.error("[MQTT_STATS] 鑾峰彇鎬ц兘鎸囨爣璇︽儏澶辫触: ", e);
    }
  }

  /** 鎵嬪姩瑙﹀彂缁熻淇℃伅鎵撳嵃 */
  public void triggerStatisticsLog() {
    if (loggingEnabled) {
      log.info("[MQTT_STATS] 鎵嬪姩瑙﹀彂缁熻淇℃伅鎵撳嵃");
      logStatistics();
    }
  }

  /** 鑾峰彇缁熻淇℃伅鎵撳嵃閰嶇疆 */
  public Map<String, Object> getLoggingConfig() {
    return Map.of(
        "enabled", loggingEnabled,
        "intervalSeconds", loggingIntervalSeconds,
        "detailedLogging", detailedLogging);
  }
}

