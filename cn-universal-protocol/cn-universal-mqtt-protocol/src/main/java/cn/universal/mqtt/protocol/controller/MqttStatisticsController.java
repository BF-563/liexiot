package cn.universal.mqtt.protocol.controller;

import cn.universal.mqtt.protocol.metrics.MqttMetricsMananer;
import cn.universal.mqtt.protocol.metrics.MqttMetricsSnapshot;
import cn.universal.mqtt.protocol.system.SysMQTTManager;
import cn.universal.mqtt.protocol.third.MQTTStatisticsLogger;
import cn.universal.mqtt.protocol.third.ThirdMQTTConfigService;
import cn.universal.mqtt.protocol.third.ThirdMQTTServerManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * MQTT缁熻鏌ヨ鎺у埗鍣? *
 * <p>涓撻棬璐熻矗MQTT鐩稿叧鐨勭粺璁℃煡璇㈠姛鑳斤紝鍖呮嫭锛?- 閰嶇疆缁熻 - 杩炴帴缁熻 - 鎬ц兘鎸囨爣 - 鍋ュ悍鐘舵€?- 璇︾粏缁熻淇℃伅
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j(topic = "mqtt")
@RestController
@RequestMapping("/monitor/mqtt/v2/statistics")
public class MqttStatisticsController {

  @Autowired private ThirdMQTTConfigService mqttConfigService;

  @Autowired private ThirdMQTTServerManager mqttServerManager;

  @Autowired private SysMQTTManager sysMQTTManager;

  @Autowired private MqttMetricsMananer metricsCollector;

  @Autowired private MQTTStatisticsLogger statisticsLogger;

  // ==================== 閰嶇疆缁熻 ====================

  /** 鑾峰彇瀹屾暣閰嶇疆缁熻淇℃伅 */
  @GetMapping("/config")
  public ResponseEntity<Map<String, Object>> getConfigStatistics() {
    try {
      String statistics = mqttConfigService.getCompleteConfigStatistics();

      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("message", "鑾峰彇閰嶇疆缁熻鎴愬姛");
      result.put("data", statistics);
      result.put("timestamp", System.currentTimeMillis());

      return ResponseEntity.ok(result);
    } catch (Exception e) {
      log.error("[THIRD_MQTT_STATS] 鑾峰彇閰嶇疆缁熻澶辫触: ", e);

      Map<String, Object> result = new HashMap<>();
      result.put("success", false);
      result.put("message", "鑾峰彇閰嶇疆缁熻澶辫触: " + e.getMessage());

      return ResponseEntity.status(500).body(result);
    }
  }

  /** 鑾峰彇浜у搧鍒楄〃缁熻 */
  @GetMapping("/products")
  public ResponseEntity<Map<String, Object>> getProductStatistics() {
    try {
      List<String> productKeys = mqttConfigService.getAllProductKeys();
      int totalCount = mqttConfigService.getTotalEnabledProductCount();

      Map<String, Object> productStats = new HashMap<>();
      productStats.put("productKeys", productKeys);
      productStats.put("totalCount", totalCount);
      productStats.put("clientCount", productKeys.size() - (sysMQTTManager.isEnabled() ? 1 : 0));
      productStats.put("systemMqttEnabled", sysMQTTManager.isEnabled());

      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("message", "鑾峰彇浜у搧缁熻鎴愬姛");
      result.put("data", productStats);
      result.put("timestamp", System.currentTimeMillis());

      return ResponseEntity.ok(result);
    } catch (Exception e) {
      log.error("[THIRD_MQTT_STATS] 鑾峰彇浜у搧缁熻澶辫触: ", e);

      Map<String, Object> result = new HashMap<>();
      result.put("success", false);
      result.put("message", "鑾峰彇浜у搧缁熻澶辫触: " + e.getMessage());

      return ResponseEntity.status(500).body(result);
    }
  }

  /** 妫€鏌ユ寚瀹氫骇鍝侀厤缃槸鍚﹀瓨鍦?*/
  @GetMapping("/products/{productKey}/exists")
  public ResponseEntity<Map<String, Object>> checkProductExists(@PathVariable String productKey) {
    try {
      boolean exists = mqttConfigService.supportMQTTNetwork(productKey);

      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("message", "妫€鏌ヤ骇鍝侀厤缃畬鎴?);
      result.put("data", exists);
      result.put("productKey", productKey);
      result.put("timestamp", System.currentTimeMillis());

      return ResponseEntity.ok(result);
    } catch (Exception e) {
      log.error("[THIRD_MQTT_STATS] 妫€鏌ヤ骇鍝侀厤缃け璐? productKey={}", productKey, e);

      Map<String, Object> result = new HashMap<>();
      result.put("success", false);
      result.put("message", "妫€鏌ヤ骇鍝侀厤缃け璐? " + e.getMessage());
      result.put("productKey", productKey);

      return ResponseEntity.status(500).body(result);
    }
  }

  // ==================== 杩炴帴缁熻 ====================

  /** 鑾峰彇杩炴帴缁熻淇℃伅 */
  @GetMapping("/connections")
  public ResponseEntity<Map<String, Object>> getConnectionStatistics() {
    try {
      Map<String, String> allStatus = mqttServerManager.getAllClientStatus();

      // 缁熻鍚勭鐘舵€佺殑鏁伴噺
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

      Map<String, Object> connectionStats = new HashMap<>();
      connectionStats.put("total", allStatus.size());
      connectionStats.put("connected", connectedCount);
      connectionStats.put("disconnected", disconnectedCount);
      connectionStats.put("systemCovered", systemCoveredCount);
      connectionStats.put("error", errorCount);
      connectionStats.put("effectiveConnected", effectiveConnected);
      connectionStats.put(
          "connectionRate",
          allStatus.size() > 0
              ? String.format("%.2f%%", (effectiveConnected * 100.0 / allStatus.size()))
              : "0.00%");

      // 娣诲姞璇︾粏鐘舵€佸垎甯?      Map<String, Long> statusDistribution =
          allStatus.values().stream()
              .collect(
                  java.util.stream.Collectors.groupingBy(
                      java.util.function.Function.identity(),
                      java.util.stream.Collectors.counting()));
      connectionStats.put("statusDistribution", statusDistribution);

      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("message", "鑾峰彇杩炴帴缁熻鎴愬姛");
      result.put("data", connectionStats);
      result.put("timestamp", System.currentTimeMillis());

      return ResponseEntity.ok(result);
    } catch (Exception e) {
      log.error("[THIRD_MQTT_STATS] 鑾峰彇杩炴帴缁熻澶辫触: ", e);

      Map<String, Object> result = new HashMap<>();
      result.put("success", false);
      result.put("message", "鑾峰彇杩炴帴缁熻澶辫触: " + e.getMessage());

      return ResponseEntity.status(500).body(result);
    }
  }

  /** 鑾峰彇璇︾粏鐨勫鎴风杩炴帴淇℃伅 */
  @GetMapping("/connections/details")
  public ResponseEntity<Map<String, Object>> getConnectionDetails() {
    try {
      Map<String, String> allStatus = mqttServerManager.getAllClientStatus();
      List<Map<String, Object>> configDetails = mqttConfigService.getConfigDetails();

      // 鍚堝苟鐘舵€佸拰閰嶇疆淇℃伅
      List<Map<String, Object>> connectionDetails = new ArrayList<>();

      for (Map.Entry<String, String> entry : allStatus.entrySet()) {
        String unionId = entry.getKey();
        String status = entry.getValue();

        Map<String, Object> detail = new HashMap<>();
        detail.put("unionId", unionId);
        detail.put("status", status);
        detail.put("isSystemMqtt", "SYSTEM_MQTT_BROKER".equals(unionId));
        detail.put("isSystemCovered", "SYSTEM_MQTT_COVERED".equals(status));

        // 鏌ユ壘瀵瑰簲鐨勯厤缃俊鎭?        configDetails.stream()
            .filter(config -> unionId.equals(config.get("unionId")))
            .findFirst()
            .ifPresent(
                config -> {
                  detail.put("networkType", config.get("networkType"));
                  detail.put("host", config.get("host"));
                  detail.put("username", config.get("username"));
                  detail.put("subscribeTopics", config.get("subscribeTopics"));
                  detail.put("enabled", config.get("enabled"));
                });

        connectionDetails.add(detail);
      }

      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("message", "鑾峰彇杩炴帴璇︽儏鎴愬姛");
      result.put("data", connectionDetails);
      result.put("total", connectionDetails.size());
      result.put("timestamp", System.currentTimeMillis());

      return ResponseEntity.ok(result);
    } catch (Exception e) {
      log.error("[THIRD_MQTT_STATS] 鑾峰彇杩炴帴璇︽儏澶辫触: ", e);

      Map<String, Object> result = new HashMap<>();
      result.put("success", false);
      result.put("message", "鑾峰彇杩炴帴璇︽儏澶辫触: " + e.getMessage());

      return ResponseEntity.status(500).body(result);
    }
  }

  // ==================== 鎬ц兘鎸囨爣缁熻 ====================

  /** 鑾峰彇鎬ц兘鎸囨爣蹇収 */
  @GetMapping("/metrics/snapshot")
  public ResponseEntity<Map<String, Object>> getMetricsSnapshot() {
    try {
      MqttMetricsSnapshot snapshot = metricsCollector.getSnapshot();

      Map<String, Object> metricsData = new HashMap<>();
      metricsData.put("activeClientCount", snapshot.getActiveClientCount());
      metricsData.put("totalMessageCount", snapshot.getTotalMessageCount());
      metricsData.put("publishMessageCount", snapshot.getPublishMessageCount());
      metricsData.put("subscribeMessageCount", snapshot.getSubscribeMessageCount());
      metricsData.put("errorCount", snapshot.getErrorCount());
      metricsData.put("averageProcessingTime", snapshot.getAverageProcessingTime());
      metricsData.put("maxProcessingTime", snapshot.getMaxProcessingTime());
      metricsData.put("minProcessingTime", snapshot.getMinProcessingTime());
      metricsData.put("successfulProcessingCount", snapshot.getSuccessfulProcessingCount());
      metricsData.put("failedProcessingCount", snapshot.getFailedProcessingCount());
      metricsData.put("successRate", snapshot.getSuccessRate());
      metricsData.put("errorRate", snapshot.getErrorRate());
      metricsData.put("healthStatus", snapshot.getHealthStatus().toString());
      metricsData.put("timestamp", snapshot.getTimestamp());

      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("message", "鑾峰彇鎬ц兘鎸囨爣鎴愬姛");
      result.put("data", metricsData);
      result.put("timestamp", System.currentTimeMillis());

      return ResponseEntity.ok(result);
    } catch (Exception e) {
      log.error("[THIRD_MQTT_STATS] 鑾峰彇鎬ц兘鎸囨爣澶辫触: ", e);

      Map<String, Object> result = new HashMap<>();
      result.put("success", false);
      result.put("message", "鑾峰彇鎬ц兘鎸囨爣澶辫触: " + e.getMessage());

      return ResponseEntity.status(500).body(result);
    }
  }

  /** 鑾峰彇璇︾粏鐨勬€ц兘缁熻 */
  @GetMapping("/metrics/detailed")
  public ResponseEntity<Map<String, Object>> getDetailedMetrics() {
    try {
      String detailedStats = metricsCollector.getDetailedStatistics();

      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("message", "鑾峰彇璇︾粏鎬ц兘缁熻鎴愬姛");
      result.put("data", detailedStats);
      result.put("timestamp", System.currentTimeMillis());

      return ResponseEntity.ok(result);
    } catch (Exception e) {
      log.error("[THIRD_MQTT_STATS] 鑾峰彇璇︾粏鎬ц兘缁熻澶辫触: ", e);

      Map<String, Object> result = new HashMap<>();
      result.put("success", false);
      result.put("message", "鑾峰彇璇︾粏鎬ц兘缁熻澶辫触: " + e.getMessage());

      return ResponseEntity.status(500).body(result);
    }
  }

  /** 閲嶇疆鎬ц兘鎸囨爣 */
  @PostMapping("/metrics/reset")
  public ResponseEntity<Map<String, Object>> resetMetrics() {
    try {
      metricsCollector.reset();

      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("message", "鎬ц兘鎸囨爣閲嶇疆鎴愬姛");
      result.put("timestamp", System.currentTimeMillis());

      return ResponseEntity.ok(result);
    } catch (Exception e) {
      log.error("[THIRD_MQTT_STATS] 閲嶇疆鎬ц兘鎸囨爣澶辫触: ", e);

      Map<String, Object> result = new HashMap<>();
      result.put("success", false);
      result.put("message", "閲嶇疆鎬ц兘鎸囨爣澶辫触: " + e.getMessage());

      return ResponseEntity.status(500).body(result);
    }
  }

  // ==================== 鍋ュ悍鐘舵€佺粺璁?====================

  /** 鑾峰彇绯荤粺鍋ュ悍鐘舵€?*/
  @GetMapping("/health")
  public ResponseEntity<Map<String, Object>> getHealthStatus() {
    try {
      Map<String, String> allStatus = mqttServerManager.getAllClientStatus();
      MqttMetricsSnapshot metricsSnapshot = metricsCollector.getSnapshot();
      int enabledCount = mqttConfigService.getTotalEnabledProductCount();

      // 璁＄畻鍋ュ悍鎸囨爣
      long connectedCount =
          allStatus.values().stream().filter(status -> "CONNECTED".equals(status)).count();
      long systemCoveredCount =
          allStatus.values().stream()
              .filter(status -> "SYSTEM_MQTT_COVERED".equals(status))
              .count();
      long errorCount =
          allStatus.values().stream().filter(status -> status.startsWith("ERROR")).count();

      long effectiveConnected = connectedCount + systemCoveredCount;

      // 纭畾鍋ュ悍鐘舵€?      String healthStatus;
      if (errorCount > 0) {
        healthStatus = "ERROR";
      } else if (effectiveConnected == enabledCount && enabledCount > 0) {
        healthStatus = "HEALTHY";
      } else if (effectiveConnected > 0) {
        healthStatus = "PARTIAL";
      } else {
        healthStatus = "DOWN";
      }

      Map<String, Object> health = new HashMap<>();
      health.put("status", healthStatus);
      health.put("enabledProducts", enabledCount);
      health.put("runningClients", allStatus.size());
      health.put("connectedClients", connectedCount);
      health.put("systemCoveredClients", systemCoveredCount);
      health.put("errorClients", errorCount);
      health.put(
          "systemMqttStatus",
          sysMQTTManager.isEnabled()
              ? (sysMQTTManager.isConnected() ? "CONNECTED" : "DISCONNECTED")
              : "DISABLED");
      health.put("metricsHealthStatus", metricsSnapshot.getHealthStatus().toString());
      health.put("metricsSuccessRate", metricsSnapshot.getSuccessRate());
      health.put("metricsErrorRate", metricsSnapshot.getErrorRate());
      health.put("snapshotTimestamp", metricsSnapshot.getTimestamp());
      health.put("timestamp", System.currentTimeMillis());

      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("message", "鑾峰彇鍋ュ悍鐘舵€佹垚鍔?);
      result.put("data", health);

      return ResponseEntity.ok(result);
    } catch (Exception e) {
      log.error("[THIRD_MQTT_STATS] 鑾峰彇鍋ュ悍鐘舵€佸け璐? ", e);

      Map<String, Object> result = new HashMap<>();
      result.put("success", false);
      result.put("message", "鑾峰彇鍋ュ悍鐘舵€佸け璐? " + e.getMessage());

      return ResponseEntity.status(500).body(result);
    }
  }

  // ==================== 缁煎悎缁熻 ====================

  /** 鑾峰彇瀹屾暣鐨勭粺璁℃瑙?*/
  @GetMapping("/overview")
  public ResponseEntity<Map<String, Object>> getStatisticsOverview() {
    try {
      // 閰嶇疆缁熻
      int totalProducts = mqttConfigService.getTotalEnabledProductCount();
      List<String> productKeys = mqttConfigService.getAllProductKeys();

      // 杩炴帴缁熻
      Map<String, String> allStatus = mqttServerManager.getAllClientStatus();
      long connectedCount =
          allStatus.values().stream().filter(status -> "CONNECTED".equals(status)).count();
      long systemCoveredCount =
          allStatus.values().stream()
              .filter(status -> "SYSTEM_MQTT_COVERED".equals(status))
              .count();

      // 鎬ц兘鎸囨爣
      MqttMetricsSnapshot metricsSnapshot = metricsCollector.getSnapshot();

      // 绯荤粺鐘舵€?      boolean systemMqttEnabled = sysMQTTManager.isEnabled();
      boolean systemMqttConnected = sysMQTTManager.isConnected();

      Map<String, Object> overview = new HashMap<>();

      // 閰嶇疆姒傝
      Map<String, Object> configOverview = new HashMap<>();
      configOverview.put("totalProducts", totalProducts);
      configOverview.put("systemMqttEnabled", systemMqttEnabled);
      configOverview.put("databaseConfigCount", totalProducts - (systemMqttEnabled ? 1 : 0));
      overview.put("config", configOverview);

      // 杩炴帴姒傝
      Map<String, Object> connectionOverview = new HashMap<>();
      connectionOverview.put("totalClients", allStatus.size());
      connectionOverview.put("connectedClients", connectedCount);
      connectionOverview.put("systemCoveredClients", systemCoveredCount);
      connectionOverview.put("effectiveConnections", connectedCount + systemCoveredCount);
      connectionOverview.put(
          "connectionRate",
          allStatus.size() > 0
              ? String.format(
                  "%.2f%%", ((connectedCount + systemCoveredCount) * 100.0 / allStatus.size()))
              : "0.00%");
      overview.put("connections", connectionOverview);

      // 鎬ц兘姒傝
      Map<String, Object> performanceOverview = new HashMap<>();
      performanceOverview.put("totalMessages", metricsSnapshot.getTotalMessageCount());
      performanceOverview.put("averageProcessingTime", metricsSnapshot.getAverageProcessingTime());
      performanceOverview.put("errorCount", metricsSnapshot.getErrorCount());
      performanceOverview.put("successRate", metricsSnapshot.getSuccessRate());
      performanceOverview.put("healthStatus", metricsSnapshot.getHealthStatus().toString());
      overview.put("performance", performanceOverview);

      // 绯荤粺姒傝
      Map<String, Object> systemOverview = new HashMap<>();
      systemOverview.put("systemMqttEnabled", systemMqttEnabled);
      systemOverview.put("systemMqttConnected", systemMqttConnected);
      systemOverview.put(
          "serverManagerActiveConnections", mqttServerManager.getActiveConnectionCount());
      overview.put("system", systemOverview);

      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("message", "鑾峰彇缁熻姒傝鎴愬姛");
      result.put("data", overview);
      result.put("timestamp", System.currentTimeMillis());

      return ResponseEntity.ok(result);
    } catch (Exception e) {
      log.error("[THIRD_MQTT_STATS] 鑾峰彇缁熻姒傝澶辫触: ", e);

      Map<String, Object> result = new HashMap<>();
      result.put("success", false);
      result.put("message", "鑾峰彇缁熻姒傝澶辫触: " + e.getMessage());

      return ResponseEntity.status(500).body(result);
    }
  }

  // ==================== 缁熻淇℃伅鏃ュ織 ====================

  /** 鎵嬪姩瑙﹀彂缁熻淇℃伅鏃ュ織鎵撳嵃 */
  @PostMapping("/logging/trigger")
  public ResponseEntity<Map<String, Object>> triggerStatisticsLog() {
    try {
      statisticsLogger.triggerStatisticsLog();

      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("message", "缁熻淇℃伅鏃ュ織鎵撳嵃宸茶Е鍙?);
      result.put("timestamp", System.currentTimeMillis());

      return ResponseEntity.ok(result);
    } catch (Exception e) {
      log.error("[THIRD_MQTT_STATS] 瑙﹀彂缁熻淇℃伅鏃ュ織鎵撳嵃澶辫触: ", e);

      Map<String, Object> result = new HashMap<>();
      result.put("success", false);
      result.put("message", "瑙﹀彂缁熻淇℃伅鏃ュ織鎵撳嵃澶辫触: " + e.getMessage());

      return ResponseEntity.status(500).body(result);
    }
  }

  /** 鑾峰彇缁熻淇℃伅鏃ュ織閰嶇疆 */
  @GetMapping("/logging/config")
  public ResponseEntity<Map<String, Object>> getLoggingConfig() {
    try {
      Map<String, Object> config = statisticsLogger.getLoggingConfig();

      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("message", "鑾峰彇缁熻淇℃伅鏃ュ織閰嶇疆鎴愬姛");
      result.put("data", config);
      result.put("timestamp", System.currentTimeMillis());

      return ResponseEntity.ok(result);
    } catch (Exception e) {
      log.error("[THIRD_MQTT_STATS] 鑾峰彇缁熻淇℃伅鏃ュ織閰嶇疆澶辫触: ", e);

      Map<String, Object> result = new HashMap<>();
      result.put("success", false);
      result.put("message", "鑾峰彇缁熻淇℃伅鏃ュ織閰嶇疆澶辫触: " + e.getMessage());

      return ResponseEntity.status(500).body(result);
    }
  }
}

