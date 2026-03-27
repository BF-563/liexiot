/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 鏈枃浠剁敱 gitee.com/LiexIoT 寮€鍙戝苟鎷ユ湁鐗堟潈锛屾湭缁忔巿鏉冧弗绂佹搮鑷晢鐢ㄣ€佸鍒舵垨浼犳挱銆? * @Author: gitee.com/LiexIoT
 * @Email: wo8335224@gmail.com
 * @Wechat: outlookFil
 *
 *
 */

package cn.universal.mqtt.protocol.controller;

import cn.hutool.core.util.StrUtil;
import cn.universal.common.domain.R;
import cn.universal.dm.device.service.impl.IoTProductDeviceService;
import cn.universal.mqtt.protocol.entity.MQTTProductConfig;
import cn.universal.mqtt.protocol.entity.MQTTPublishMessage;
import cn.universal.mqtt.protocol.service.MqttMockDataService;
import cn.universal.mqtt.protocol.system.SysMQTTManager;
import cn.universal.mqtt.protocol.third.ThirdMQTTConfigService;
import cn.universal.mqtt.protocol.third.ThirdMQTTServerManager;
import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * MQTT涓诲姩鎺ㄩ€佹帶鍒跺櫒
 *
 * <p>鎻愪緵MQTT涓诲姩鎺ㄩ€佸姛鑳斤紝鏀寔锛?- 绯荤粺鍐呯疆MQTT鍜屽鎴风MQTT鑷姩閫夋嫨 - 鏍规嵁ProductKey鍜孌eviceId鎺ㄩ€佹秷鎭?- 鏍规嵁ProductKey鎵归噺鎺ㄩ€?-
 * 鑷姩鏋勫缓鍚堥€傜殑涓婚鏍煎紡
 *
 * <p>涓嶵CP涓嶅悓锛孧QTT鍩轰簬pub/sub妯″紡锛屾棤闇€鍒ゆ柇璁惧褰掑睘鏈嶅姟鍣? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j(topic = "mqtt")
@RestController
@RequestMapping("/monitor/mqtt/v2/push")
public class MqttActivePushController {

  @Autowired private ThirdMQTTServerManager mqttServerManager;

  @Autowired private ThirdMQTTConfigService mqttConfigService;

  @Autowired private SysMQTTManager sysMQTTManager;

  @Autowired private IoTProductDeviceService ioTProductDeviceService;

  @Autowired(required = false)
  private MqttMockDataService mqttMockDataService;

  @PostConstruct
  @Profile("test")
  public void init() {
    if (mqttMockDataService != null) {
      mqttMockDataService.startMockDataSending();
    }
  }

  /**
   * 涓诲姩鎺ㄩ€佹秷鎭紙GET鏂瑰紡锛?   *
   * @param productKey 浜у搧Key
   * @param deviceId 璁惧ID
   * @param payload 娑堟伅鍐呭
   * @param topic 鍙€夌殑鑷畾涔変富棰?   * @param qos 鍙€夌殑QoS绾у埆锛岄粯璁や负1
   * @param retained 鍙€夌殑淇濈暀鏍囧織锛岄粯璁や负false
   * @return 鎺ㄩ€佺粨鏋?   */
  @GetMapping("/send")
  public R<?> sendToDeviceGet(
      @RequestParam String productKey,
      @RequestParam String deviceId,
      @RequestParam String payload,
      @RequestParam(required = false) String topic,
      @RequestParam(defaultValue = "1") int qos,
      @RequestParam(defaultValue = "false") boolean retained) {

    try {
      String networkUnionId = ioTProductDeviceService.selectNetworkUnionId(productKey);
      if (StrUtil.isBlank(networkUnionId)) {
        return R.error("娌℃湁缁戝畾缃戠粶");
      }
      // 鏋勫缓鎺ㄩ€佷富棰?      String publishTopic = buildPushTopic(productKey, deviceId, topic);

      // 鏋勫缓鍙戝竷娑堟伅
      MQTTPublishMessage publishMessage =
          MQTTPublishMessage.builder()
              .topic(publishTopic)
              .payload(StrUtil.bytes(payload))
              .qos(qos)
              .retained(retained)
              .productKey(productKey)
              .deviceId(deviceId)
              .messageType("ACTIVE_PUSH")
              .build();

      boolean success;
      // 浼樺厛鎺ㄩ€佸埌鍐呯疆MQTT锛圫ystem MQTT锛?      if (sysMQTTManager.isEnabled() && sysMQTTManager.isProductCovered(productKey)) {
        success =
            sysMQTTManager.publishMessage(
                publishTopic,
                publishMessage.getPayload(),
                publishMessage.getQos(),
                publishMessage.isRetained());
      } else {
        success = mqttServerManager.publishMessage(networkUnionId, publishMessage);
      }

      if (success) {
        log.info("[MQTT_PUSH] 娑堟伅鎺ㄩ€佹垚鍔?- 浜у搧: {}, 璁惧: {}, 涓婚: {}", productKey, deviceId, publishTopic);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "娑堟伅鎺ㄩ€佹垚鍔?);
        result.put("productKey", productKey);
        result.put("deviceId", deviceId);
        result.put("topic", publishTopic);
        result.put("payloadLength", payload.length());
        result.put("qos", qos);
        result.put("retained", retained);
        result.put("timestamp", System.currentTimeMillis());

        return R.ok(result);
      } else {
        return R.error("娑堟伅鎺ㄩ€佸け璐ワ紝璇锋鏌QTT杩炴帴鐘舵€?);
      }

    } catch (Exception e) {
      log.error("[MQTT_PUSH] 娑堟伅鎺ㄩ€佸紓甯?- 浜у搧: {}, 璁惧: {}, 寮傚父: ", productKey, deviceId, e);
      return R.error("娑堟伅鎺ㄩ€佸紓甯? " + e.getMessage());
    }
  }

  /**
   * 涓诲姩鎺ㄩ€佹秷鎭紙POST鏂瑰紡锛?   *
   * @param request 鎺ㄩ€佽姹?   * @return 鎺ㄩ€佺粨鏋?   */
  @PostMapping("/send")
  public R<?> sendToDevice(@RequestBody PushRequest request) {
    try {
      String networkUnionId = ioTProductDeviceService.selectNetworkUnionId(request.productKey);
      if (StrUtil.isBlank(networkUnionId)) {
        return R.error("娌℃湁缁戝畾缃戠粶");
      }
      if (StrUtil.isBlank(networkUnionId)) {
        return R.error("娌℃湁缁戝畾缃戠粶");
      }
      // 鍙傛暟鏍￠獙
      if (request.getProductKey() == null || request.getProductKey().trim().isEmpty()) {
        return R.error("浜у搧Key涓嶈兘涓虹┖");
      }
      if (request.getDeviceId() == null || request.getDeviceId().trim().isEmpty()) {
        return R.error("璁惧ID涓嶈兘涓虹┖");
      }
      if (request.getPayload() == null) {
        return R.error("娑堟伅鍐呭涓嶈兘涓虹┖");
      }
      // 鏋勫缓鎺ㄩ€佷富棰?      String publishTopic =
          buildPushTopic(request.getProductKey(), request.getDeviceId(), request.getTopic());

      // 鏋勫缓鍙戝竷娑堟伅
      MQTTPublishMessage publishMessage =
          MQTTPublishMessage.builder()
              .topic(publishTopic)
              .payload(StrUtil.bytes(request.getPayload()))
              .qos(request.getQos() != null ? request.getQos() : 1)
              .retained(request.getRetained() != null ? request.getRetained() : false)
              .productKey(request.getProductKey())
              .deviceId(request.getDeviceId())
              .messageType("ACTIVE_PUSH")
              .messageExpiryInterval(request.getTtl())
              .userProperties(request.getHeaders())
              .build();

      boolean success;
      // 浼樺厛鎺ㄩ€佸埌鍐呯疆MQTT锛圫ystem MQTT锛?      if (sysMQTTManager.isEnabled() && sysMQTTManager.isProductCovered(request.getProductKey())) {
        success =
            sysMQTTManager.publishMessage(
                publishTopic,
                publishMessage.getPayload(),
                publishMessage.getQos(),
                publishMessage.isRetained());
      } else {
        success = mqttServerManager.publishMessage(networkUnionId, publishMessage);
      }

      if (success) {
        log.info(
            "[MQTT_PUSH] 娑堟伅鎺ㄩ€佹垚鍔?- 浜у搧: {}, 璁惧: {}, 涓婚: {}",
            request.getProductKey(),
            request.getDeviceId(),
            publishTopic);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "娑堟伅鎺ㄩ€佹垚鍔?);
        result.put("productKey", request.getProductKey());
        result.put("deviceId", request.getDeviceId());
        result.put("topic", publishTopic);
        result.put("payloadLength", request.getPayload().length());
        result.put("qos", publishMessage.getQos());
        result.put("retained", publishMessage.isRetained());
        result.put("timestamp", System.currentTimeMillis());

        return R.ok(result);
      } else {
        return R.error("娑堟伅鎺ㄩ€佸け璐ワ紝璇锋鏌QTT杩炴帴鐘舵€?);
      }

    } catch (Exception e) {
      log.error(
          "[MQTT_PUSH] 娑堟伅鎺ㄩ€佸紓甯?- 浜у搧: {}, 璁惧: {}, 寮傚父: ",
          request.getProductKey(),
          request.getDeviceId(),
          e);
      return R.error("娑堟伅鎺ㄩ€佸紓甯? " + e.getMessage());
    }
  }

  /**
   * 鏍规嵁ProductKey鎵归噺鎺ㄩ€佹秷鎭?   *
   * @param productKey 浜у搧Key
   * @param request 鎵归噺鎺ㄩ€佽姹?   * @return 鎺ㄩ€佺粨鏋?   */
  @PostMapping("/broadcast/{productKey}")
  public R<?> broadcastToProduct(
      @PathVariable String productKey, @RequestBody BroadcastRequest request) {
    try {
      String networkUnionId = ioTProductDeviceService.selectNetworkUnionId(productKey);
      if (StrUtil.isBlank(networkUnionId)) {
        return R.error("娌℃湁缁戝畾缃戠粶");
      }
      // 妫€鏌ヤ骇鍝侀厤缃槸鍚﹀瓨鍦?      if (!mqttConfigService.supportMQTTNetwork(productKey)) {
        return R.error("浜у搧閰嶇疆涓嶅瓨鍦ㄦ垨鏈惎鐢? " + productKey);
      }

      // 鏋勫缓骞挎挱涓婚
      String broadcastTopic = buildBroadcastTopic(productKey, request.getTopic());

      // 鏋勫缓鍙戝竷娑堟伅
      MQTTPublishMessage publishMessage =
          MQTTPublishMessage.builder()
              .topic(broadcastTopic)
              .payload(StrUtil.bytes(request.getPayload()))
              .qos(request.getQos() != null ? request.getQos() : 1)
              .retained(request.getRetained() != null ? request.getRetained() : false)
              .productKey(productKey)
              .messageType("BROADCAST")
              .messageExpiryInterval(request.getTtl())
              .userProperties(request.getHeaders())
              .build();

      // 鍙戝竷娑堟伅
      boolean success = mqttServerManager.publishMessage(networkUnionId, publishMessage);

      if (success) {
        log.info("[MQTT_BROADCAST] 骞挎挱娑堟伅鎺ㄩ€佹垚鍔?- 浜у搧: {}, 涓婚: {}", productKey, broadcastTopic);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "骞挎挱娑堟伅鎺ㄩ€佹垚鍔?);
        result.put("productKey", productKey);
        result.put("topic", broadcastTopic);
        result.put("payloadLength", request.getPayload().length());
        result.put("qos", publishMessage.getQos());
        result.put("retained", publishMessage.isRetained());
        result.put("timestamp", System.currentTimeMillis());

        return R.ok(result);
      } else {
        return R.error("骞挎挱娑堟伅鎺ㄩ€佸け璐ワ紝璇锋鏌QTT杩炴帴鐘舵€?);
      }

    } catch (Exception e) {
      log.error("[MQTT_BROADCAST] 骞挎挱娑堟伅鎺ㄩ€佸紓甯?- 浜у搧: {}, 寮傚父: ", productKey, e);
      return R.error("骞挎挱娑堟伅鎺ㄩ€佸紓甯? " + e.getMessage());
    }
  }

  /**
   * 鑾峰彇浜у搧鎺ㄩ€佺姸鎬?   *
   * @param productKey 浜у搧Key
   * @return 浜у搧鐘舵€佷俊鎭?   */
  @GetMapping("/status/{productKey}")
  public R<?> getProductStatus(@PathVariable String productKey) {
    try {
      boolean hasConfig = mqttConfigService.supportMQTTNetwork(productKey);
      boolean isConnected = mqttServerManager.isConnected(productKey);

      Map<String, Object> status = new HashMap<>();
      status.put("productKey", productKey);
      status.put("hasConfig", hasConfig);
      status.put("isConnected", isConnected);
      status.put("canPush", hasConfig && isConnected);
      status.put("timestamp", System.currentTimeMillis());

      if (hasConfig) {
        // 鑾峰彇閰嶇疆璇︽儏
        Map<String, MQTTProductConfig> configs = mqttConfigService.loadAllConfigs();
        MQTTProductConfig config = configs.get(productKey);
        if (config != null) {
          status.put("networkType", config.getNetworkType());
          status.put("host", config.getHost());
          status.put("enabled", config.isEnabled());
        }
      }

      return R.ok(status);

    } catch (Exception e) {
      log.error("[MQTT_PUSH] 鑾峰彇浜у搧鐘舵€佸紓甯?- 浜у搧: {}, 寮傚父: ", productKey, e);
      return R.error("鑾峰彇浜у搧鐘舵€佸紓甯? " + e.getMessage());
    }
  }

  /**
   * 鑾峰彇鎵€鏈夊彲鎺ㄩ€佺殑浜у搧鍒楄〃
   *
   * @return 浜у搧鍒楄〃
   */
  @GetMapping("/products")
  public R<?> getAvailableProducts() {
    try {
      List<String> productKeys = mqttConfigService.getAllProductKeys();

      Map<String, Object> result = new HashMap<>();
      result.put("products", productKeys);
      result.put("total", productKeys.size());
      result.put("timestamp", System.currentTimeMillis());

      return R.ok(result);

    } catch (Exception e) {
      log.error("[MQTT_PUSH] 鑾峰彇浜у搧鍒楄〃寮傚父: ", e);
      return R.error("鑾峰彇浜у搧鍒楄〃寮傚父: " + e.getMessage());
    }
  }

  /** 鏋勫缓鎺ㄩ€佷富棰?*/
  private String buildPushTopic(String productKey, String deviceId, String customTopic) {
    if (customTopic != null && !customTopic.trim().isEmpty()) {
      // 浣跨敤鑷畾涔変富棰橈紝鏀寔鍙橀噺鏇挎崲
      return customTopic.replace("{productKey}", productKey).replace("{deviceId}", deviceId);
    }

    // 浣跨敤榛樿鐨勪笅琛屾帹閫佷富棰樻牸寮?    return "/" + productKey + "/" + deviceId + "/down";
  }

  /** 鏋勫缓骞挎挱涓婚 */
  private String buildBroadcastTopic(String productKey, String customTopic) {
    if (customTopic != null && !customTopic.trim().isEmpty()) {
      // 浣跨敤鑷畾涔変富棰橈紝鏀寔鍙橀噺鏇挎崲
      return customTopic.replace("{productKey}", productKey);
    }

    // 浣跨敤榛樿鐨勫箍鎾富棰樻牸寮?    return "/" + productKey + "/broadcast";
  }

  /** 鎺ㄩ€佽姹傚疄浣?*/
  public static class PushRequest {

    private String productKey;
    private String deviceId;
    private String payload;
    private String topic;
    private Integer qos;
    private Boolean retained;
    private Long ttl;
    private Map<String, String> headers;

    // Getters and Setters
    public String getProductKey() {
      return productKey;
    }

    public void setProductKey(String productKey) {
      this.productKey = productKey;
    }

    public String getDeviceId() {
      return deviceId;
    }

    public void setDeviceId(String deviceId) {
      this.deviceId = deviceId;
    }

    public String getPayload() {
      return payload;
    }

    public void setPayload(String payload) {
      this.payload = payload;
    }

    public String getTopic() {
      return topic;
    }

    public void setTopic(String topic) {
      this.topic = topic;
    }

    public Integer getQos() {
      return qos;
    }

    public void setQos(Integer qos) {
      this.qos = qos;
    }

    public Boolean getRetained() {
      return retained;
    }

    public void setRetained(Boolean retained) {
      this.retained = retained;
    }

    public Long getTtl() {
      return ttl;
    }

    public void setTtl(Long ttl) {
      this.ttl = ttl;
    }

    public Map<String, String> getHeaders() {
      return headers;
    }

    public void setHeaders(Map<String, String> headers) {
      this.headers = headers;
    }
  }

  /** 骞挎挱璇锋眰瀹炰綋 */
  public static class BroadcastRequest {

    private String payload;
    private String topic;
    private Integer qos;
    private Boolean retained;
    private Long ttl;
    private Map<String, String> headers;

    // Getters and Setters
    public String getPayload() {
      return payload;
    }

    public void setPayload(String payload) {
      this.payload = payload;
    }

    public String getTopic() {
      return topic;
    }

    public void setTopic(String topic) {
      this.topic = topic;
    }

    public Integer getQos() {
      return qos;
    }

    public void setQos(Integer qos) {
      this.qos = qos;
    }

    public Boolean getRetained() {
      return retained;
    }

    public void setRetained(Boolean retained) {
      this.retained = retained;
    }

    public Long getTtl() {
      return ttl;
    }

    public void setTtl(Long ttl) {
      this.ttl = ttl;
    }

    public Map<String, String> getHeaders() {
      return headers;
    }

    public void setHeaders(Map<String, String> headers) {
      this.headers = headers;
    }
  }

  /**
   * Mock鏁版嵁娴嬭瘯鏂规硶锛堜粎鍦╰est鐜鐢熸晥锛?   *
   * <p>鍙戦€佹ā鎷熺殑璁惧鏁版嵁鍒癕QTT涓婚
   *
   * @return 鎺ㄩ€佺粨鏋?   */
  @GetMapping("/mock/test")
  @org.springframework.context.annotation.Profile("test")
  public R<?> sendMockData() {
    return mqttMockDataService.sendSingleMockData();
  }

  /**
   * 鍚姩鑷姩鍙戦€丮ock鏁版嵁锛堟瘡2绉掑彂閫佷竴娆★級
   *
   * @return 鍚姩缁撴灉
   */
  @GetMapping("/mock/start")
  @org.springframework.context.annotation.Profile("test")
  public R<?> startMockDataSending() {
    return mqttMockDataService.startMockDataSending();
  }

  /**
   * 鍋滄鑷姩鍙戦€丮ock鏁版嵁
   *
   * @return 鍋滄缁撴灉
   */
  @GetMapping("/mock/stop")
  @org.springframework.context.annotation.Profile("test")
  public R<?> stopMockDataSending() {
    return mqttMockDataService.stopMockDataSending();
  }

  /**
   * 鑾峰彇Mock鏁版嵁鍙戦€佺姸鎬?   *
   * @return 鍙戦€佺姸鎬?   */
  @GetMapping("/mock/status")
  @org.springframework.context.annotation.Profile("test")
  public R<?> getMockDataStatus() {
    return mqttMockDataService.getMockDataStatus();
  }
}

