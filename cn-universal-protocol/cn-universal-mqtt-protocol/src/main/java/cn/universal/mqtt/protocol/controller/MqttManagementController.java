package cn.universal.mqtt.protocol.controller;

import cn.hutool.core.util.StrUtil;
import cn.universal.common.domain.R;
import cn.universal.dm.device.service.impl.IoTProductDeviceService;
import cn.universal.mqtt.protocol.entity.MQTTPublishMessage;
import cn.universal.mqtt.protocol.third.ThirdMQTTServerManager;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * MQTT瀹㈡埛绔鐞嗘帶鍒跺櫒
 *
 * <p>涓撻棬璐熻矗MQTT瀹㈡埛绔殑鍔ㄦ€佺鐞嗗姛鑳斤紝鍖呮嫭锛?- 瀹㈡埛绔惎鍔?鍋滄/閲嶅惎 - 閰嶇疆閲嶆柊鍔犺浇 - 娑堟伅鍙戝竷 - 瀹㈡埛绔姸鎬佹煡璇? *
 * @version 3.0 @Author gitee.com/LiexIoT
 * @since 2025/1/20
 */
@Slf4j(topic = "mqtt")
@RestController
@RequestMapping("/monitor/mqtt/v2/management")
public class MqttManagementController {

  @Autowired private IoTProductDeviceService ioTProductDeviceService;

  @Autowired private ThirdMQTTServerManager mqttServerManager;

  // ==================== 瀹㈡埛绔姸鎬佹煡璇?====================

  /** 鑾峰彇鎵€鏈塎QTT瀹㈡埛绔姸鎬?*/
  @GetMapping("/clients/status")
  public ResponseEntity<Map<String, Object>> getAllClientsStatus() {
    try {
      Map<String, String> status = mqttServerManager.getAllClientStatus();

      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("message", "鑾峰彇瀹㈡埛绔姸鎬佹垚鍔?);
      result.put("data", status);
      result.put("total", status.size());
      result.put("timestamp", System.currentTimeMillis());

      return ResponseEntity.ok(result);
    } catch (Exception e) {
      log.error("[THIRD_MQTT_MGMT] 鑾峰彇瀹㈡埛绔姸鎬佸け璐? ", e);

      Map<String, Object> result = new HashMap<>();
      result.put("success", false);
      result.put("message", "鑾峰彇瀹㈡埛绔姸鎬佸け璐? " + e.getMessage());

      return ResponseEntity.status(500).body(result);
    }
  }

  /** 鑾峰彇鎸囧畾浜у搧鐨勫鎴风鐘舵€?*/
  @GetMapping("/clients/{unionId}/status")
  public ResponseEntity<Map<String, Object>> getClientStatus(@PathVariable String networkUnionId) {
    try {
      Map<String, String> allStatus = mqttServerManager.getAllClientStatus();
      String status = allStatus.get(networkUnionId);

      Map<String, Object> result = new HashMap<>();
      if (status != null) {
        result.put("success", true);
        result.put("message", "鑾峰彇瀹㈡埛绔姸鎬佹垚鍔?);
        result.put("data", status);
        result.put("networkUnionId", networkUnionId);
      } else {
        result.put("success", false);
        result.put("message", "瀹㈡埛绔笉瀛樺湪");
        result.put("networkUnionId", networkUnionId);
      }
      result.put("timestamp", System.currentTimeMillis());

      return ResponseEntity.ok(result);
    } catch (Exception e) {
      log.error("[THIRD_MQTT_MGMT] 鑾峰彇瀹㈡埛绔姸鎬佸け璐? networkUnionId={}", networkUnionId, e);

      Map<String, Object> result = new HashMap<>();
      result.put("success", false);
      result.put("message", "鑾峰彇瀹㈡埛绔姸鎬佸け璐? " + e.getMessage());
      result.put("networkUnionId", networkUnionId);

      return ResponseEntity.status(500).body(result);
    }
  }

  // ==================== 瀹㈡埛绔鐞嗘搷浣?====================

  /** 鍚姩MQTT瀹㈡埛绔?*/
  @PostMapping("/clients/{networkUnionId}/start")
  public ResponseEntity<Map<String, Object>> startClient(@PathVariable String networkUnionId) {
    try {
      boolean success = mqttServerManager.startMqttClient(networkUnionId);

      Map<String, Object> result = new HashMap<>();
      result.put("success", success);
      result.put("message", success ? "瀹㈡埛绔惎鍔ㄦ垚鍔? : "瀹㈡埛绔惎鍔ㄥけ璐?);
      result.put("networkUnionId", networkUnionId);
      result.put("timestamp", System.currentTimeMillis());

      return ResponseEntity.ok(result);
    } catch (Exception e) {
      log.error("[THIRD_MQTT_MGMT] 鍚姩瀹㈡埛绔け璐? networkUnionId={}", networkUnionId, e);

      Map<String, Object> result = new HashMap<>();
      result.put("success", false);
      result.put("message", "鍚姩瀹㈡埛绔け璐? " + e.getMessage());
      result.put("productKey", networkUnionId);

      return ResponseEntity.status(500).body(result);
    }
  }

  /** 鍋滄MQTT瀹㈡埛绔?*/
  @PostMapping("/clients/{networkUnionId}/stop")
  public ResponseEntity<Map<String, Object>> stopClient(@PathVariable String networkUnionId) {
    try {
      boolean success = mqttServerManager.stopMqttClient(networkUnionId);

      Map<String, Object> result = new HashMap<>();
      result.put("success", success);
      result.put("message", success ? "瀹㈡埛绔仠姝㈡垚鍔? : "瀹㈡埛绔仠姝㈠け璐?);
      result.put("networkUnionId", networkUnionId);
      result.put("timestamp", System.currentTimeMillis());

      return ResponseEntity.ok(result);
    } catch (Exception e) {
      log.error("[THIRD_MQTT_MGMT] 鍋滄瀹㈡埛绔け璐? networkUnionId={}", networkUnionId, e);

      Map<String, Object> result = new HashMap<>();
      result.put("success", false);
      result.put("message", "鍋滄瀹㈡埛绔け璐? " + e.getMessage());
      result.put("networkUnionId", networkUnionId);

      return ResponseEntity.status(500).body(result);
    }
  }

  /** 閲嶅惎MQTT瀹㈡埛绔?*/
  @PostMapping("/clients/{networkUnionId}/restart")
  public ResponseEntity<Map<String, Object>> restartClient(@PathVariable String networkUnionId) {
    try {
      boolean success = mqttServerManager.restartMqttClient(networkUnionId);

      Map<String, Object> result = new HashMap<>();
      result.put("success", success);
      result.put("message", success ? "瀹㈡埛绔噸鍚垚鍔? : "瀹㈡埛绔噸鍚け璐?);
      result.put("networkUnionId", networkUnionId);
      result.put("timestamp", System.currentTimeMillis());

      return ResponseEntity.ok(result);
    } catch (Exception e) {
      log.error("[THIRD_MQTT_MGMT] 閲嶅惎瀹㈡埛绔け璐? productKey={}", networkUnionId, e);

      Map<String, Object> result = new HashMap<>();
      result.put("success", false);
      result.put("message", "閲嶅惎瀹㈡埛绔け璐? " + e.getMessage());
      result.put("networkUnionId", networkUnionId);

      return ResponseEntity.status(500).body(result);
    }
  }

  // ==================== 閰嶇疆绠＄悊 ====================

  /** 閲嶆柊鍔犺浇鎵€鏈夐厤缃?*/
  @PostMapping("/config/reload")
  public ResponseEntity<Map<String, Object>> reloadAllConfigs() {
    try {
      mqttServerManager.reloadAllConfigs();

      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("message", "閰嶇疆閲嶆柊鍔犺浇鎴愬姛");
      result.put("timestamp", System.currentTimeMillis());

      return ResponseEntity.ok(result);
    } catch (Exception e) {
      log.error("[THIRD_MQTT_MGMT] 閲嶆柊鍔犺浇閰嶇疆澶辫触: ", e);

      Map<String, Object> result = new HashMap<>();
      result.put("success", false);
      result.put("message", "閲嶆柊鍔犺浇閰嶇疆澶辫触: " + e.getMessage());

      return ResponseEntity.status(500).body(result);
    }
  }

  // ==================== 娑堟伅鍙戝竷 ====================

  /** 鍙戝竷娑堟伅鍒版寚瀹氫富棰?*/
  @PostMapping("/clients/{productKey}/publish")
  public R<?> publishMessage(
      @PathVariable String productKey,
      @RequestParam String topic,
      @RequestParam String message,
      @RequestParam(defaultValue = "1") int qos,
      @RequestParam(defaultValue = "false") boolean retained) {

    try {
      String networkUnionId = ioTProductDeviceService.selectNetworkUnionId(productKey);
      if (StrUtil.isBlank(networkUnionId)) {
        return R.error("娌℃湁缁戝畾缃戠粶");
      }
      // 鏋勫缓鍙戝竷娑堟伅瀵硅薄
      MQTTPublishMessage publishMessage =
          MQTTPublishMessage.builder()
              .topic(topic)
              .payload(StrUtil.bytes(message))
              .qos(qos)
              .retained(retained)
              .productKey(productKey)
              .messageType("MANAGEMENT_PUBLISH")
              .build();

      boolean success = mqttServerManager.publishMessage(networkUnionId, publishMessage);

      Map<String, Object> result = new HashMap<>();
      result.put("success", success);
      result.put("message", success ? "娑堟伅鍙戝竷鎴愬姛" : "娑堟伅鍙戝竷澶辫触");
      result.put("productKey", productKey);
      result.put("topic", topic);
      result.put("messageLength", message.length());
      result.put("qos", qos);
      result.put("retained", retained);
      result.put("timestamp", System.currentTimeMillis());

      return R.ok(result);
    } catch (Exception e) {
      log.error("[THIRD_MQTT_MGMT] 鍙戝竷娑堟伅澶辫触: productKey={}, topic={}", productKey, topic, e);

      Map<String, Object> result = new HashMap<>();
      result.put("success", false);
      result.put("message", "鍙戝竷娑堟伅澶辫触: " + e.getMessage());
      result.put("productKey", productKey);
      result.put("topic", topic);

      return R.error("鍙戝竷娑堟伅澶辫触", result);
    }
  }

  // ==================== 绯荤粺绠＄悊 ====================

  /** 鑾峰彇鏈嶅姟鍣ㄧ鐞嗕俊鎭?*/
  @GetMapping("/server/info")
  public ResponseEntity<Map<String, Object>> getServerInfo() {
    try {
      String statistics = mqttServerManager.getStatistics();
      int activeConnections = mqttServerManager.getActiveConnectionCount();

      Map<String, Object> serverInfo = new HashMap<>();
      serverInfo.put("statistics", statistics);
      serverInfo.put("activeConnections", activeConnections);
      serverInfo.put("serverStatus", "RUNNING");

      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("message", "鑾峰彇鏈嶅姟鍣ㄤ俊鎭垚鍔?);
      result.put("data", serverInfo);
      result.put("timestamp", System.currentTimeMillis());

      return ResponseEntity.ok(result);
    } catch (Exception e) {
      log.error("[THIRD_MQTT_MGMT] 鑾峰彇鏈嶅姟鍣ㄤ俊鎭け璐? ", e);

      Map<String, Object> result = new HashMap<>();
      result.put("success", false);
      result.put("message", "鑾峰彇鏈嶅姟鍣ㄤ俊鎭け璐? " + e.getMessage());

      return ResponseEntity.status(500).body(result);
    }
  }

  /** 鎵归噺鎿嶄綔 - 鍚姩鎵€鏈夊鎴风 */
  @PostMapping("/clients/start-all")
  public ResponseEntity<Map<String, Object>> startAllClients() {
    try {
      mqttServerManager.loadAndStartAllClients();

      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("message", "鎵€鏈夊鎴风鍚姩鎿嶄綔宸叉墽琛?);
      result.put("timestamp", System.currentTimeMillis());

      return ResponseEntity.ok(result);
    } catch (Exception e) {
      log.error("[THIRD_MQTT_MGMT] 鍚姩鎵€鏈夊鎴风澶辫触: ", e);

      Map<String, Object> result = new HashMap<>();
      result.put("success", false);
      result.put("message", "鍚姩鎵€鏈夊鎴风澶辫触: " + e.getMessage());

      return ResponseEntity.status(500).body(result);
    }
  }
}

