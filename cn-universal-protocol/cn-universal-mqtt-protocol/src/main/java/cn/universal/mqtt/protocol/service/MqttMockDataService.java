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

package cn.universal.mqtt.protocol.service;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.universal.common.domain.R;
import cn.universal.dm.device.service.impl.IoTProductDeviceService;
import cn.universal.mqtt.protocol.entity.MQTTPublishMessage;
import cn.universal.mqtt.protocol.system.SysMQTTManager;
import cn.universal.mqtt.protocol.third.ThirdMQTTServerManager;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

/**
 * MQTT Mock鏁版嵁鏈嶅姟
 *
 * <p>鎻愪緵Mock鏁版嵁鑷姩鍙戦€佸姛鑳斤紝鐢ㄤ簬娴嬭瘯鐜
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j(topic = "mqtt")
@Service
@Profile({"test2"})
public class MqttMockDataService {

  @Autowired private ThirdMQTTServerManager thirdMQTTServerManager;

  @Autowired private SysMQTTManager sysMQTTManager;

  @Autowired private IoTProductDeviceService ioTProductDeviceService;

  @Value("${mock.size:30}")
  private int sendSize;

  // Mock鏁版嵁鍙戦€佺姸鎬佹帶鍒?  private volatile boolean mockDataSending = false;
  private volatile Thread mockDataThread = null;

  // Mock鏁版嵁閰嶇疆
  private static final String PRODUCT_KEY = "681c0775c2dc427d0480ab5f";
  private static final String DEVICE_ID_PREFIX = "ov0001411";
  private static final String TOPIC_PREFIX = "$thing/up/property/";

  public R<?> startMockDataSending() {
    if (mockDataSending) {
      return R.error("Mock鏁版嵁鍙戦€佸凡鍦ㄨ繍琛屼腑");
    }

    mockDataSending = true;

    // 浣跨敤铏氭嫙绾跨▼鏇夸唬浼犵粺绾跨▼
    mockDataThread =
        Thread.startVirtualThread(
            () -> {
              log.debug("[MQTT_MOCK] 寮€濮嬭嚜鍔ㄥ彂閫丮ock鏁版嵁锛屾瘡绉掑彂閫?0鏉?);

              while (mockDataSending && !Thread.currentThread().isInterrupted()) {
                try {
                  long startTime = System.currentTimeMillis();
                  // 姣忕鍙戦€?0鏉℃暟鎹?                  for (int i = 0; i < sendSize; i++) {
                    if (!mockDataSending || Thread.currentThread().isInterrupted()) {
                      break;
                    }
                    // 鍙戦€佸崟鏉ock鏁版嵁
                    sendSingleMockDataInternal();
                    //                    TimeUnit.MILLISECONDS.sleep(RandomUtil.randomInt(300,
                    // 800));
                  }
                  long endTime = System.currentTimeMillis();
                  long elapsedTime = endTime - startTime;

                  // 璁＄畻闇€瑕佷紤鐪犵殑鏃堕棿锛岀‘淇濇瘡绉掑彂閫?0鏉?                  if (elapsedTime < 1000) {
                    Thread.sleep(1000 - elapsedTime);
                  }
                } catch (InterruptedException e) {
                  log.debug("[MQTT_MOCK] Mock鏁版嵁鍙戦€佺嚎绋嬭涓柇");
                  break;
                } catch (Exception e) {
                  log.error("[MQTT_MOCK] 鑷姩鍙戦€丮ock鏁版嵁寮傚父: ", e);
                }
              }

              log.debug("[MQTT_MOCK] 鑷姩鍙戦€丮ock鏁版嵁宸插仠姝?);
            });

    mockDataThread.setName("MockDataSender");
    // 铏氭嫙绾跨▼涓嶉渶瑕佽缃负瀹堟姢绾跨▼锛屼細闅忕潃杞戒綋绾跨▼閫€鍑?
    return R.ok("Mock鏁版嵁鑷姩鍙戦€佸凡鍚姩锛屾瘡绉掑彂閫?0鏉?);
  }

  /**
   * 鍚姩鑷姩鍙戦€丮ock鏁版嵁锛堟瘡2绉掑彂閫佷竴娆★級
   *
   * @return 鍚姩缁撴灉
   */
  public R<?> startMockDataSendingx() {
    if (mockDataSending) {
      return R.error("Mock鏁版嵁鍙戦€佸凡鍦ㄨ繍琛屼腑");
    }

    mockDataSending = true;

    mockDataThread =
        new Thread(
            () -> {
              log.debug("[MQTT_MOCK] 寮€濮嬭嚜鍔ㄥ彂閫丮ock鏁版嵁锛屾瘡2绉掑彂閫佷竴娆?);

              while (mockDataSending && !Thread.currentThread().isInterrupted()) {
                try {
                  // 鍙戦€佷竴娆ock鏁版嵁
                  sendSingleMockDataInternal();

                  // 绛夊緟2绉?                  Thread.sleep(1000);
                } catch (InterruptedException e) {
                  log.debug("[MQTT_MOCK] Mock鏁版嵁鍙戦€佺嚎绋嬭涓柇");
                  break;
                } catch (Exception e) {
                  log.error("[MQTT_MOCK] 鑷姩鍙戦€丮ock鏁版嵁寮傚父: ", e);
                }
              }

              log.debug("[MQTT_MOCK] 鑷姩鍙戦€丮ock鏁版嵁宸插仠姝?);
            });

    mockDataThread.setName("MockDataSender");
    mockDataThread.setDaemon(true);
    mockDataThread.start();

    return R.ok("Mock鏁版嵁鑷姩鍙戦€佸凡鍚姩锛屾瘡2绉掑彂閫佷竴娆?);
  }

  /**
   * 鍋滄鑷姩鍙戦€丮ock鏁版嵁
   *
   * @return 鍋滄缁撴灉
   */
  public R<?> stopMockDataSending() {
    if (!mockDataSending) {
      return R.error("Mock鏁版嵁鍙戦€佹湭鍦ㄨ繍琛?);
    }

    mockDataSending = false;

    if (mockDataThread != null) {
      mockDataThread.interrupt();
      mockDataThread = null;
    }

    log.debug("[MQTT_MOCK] 宸插仠姝㈣嚜鍔ㄥ彂閫丮ock鏁版嵁");
    return R.ok("Mock鏁版嵁鑷姩鍙戦€佸凡鍋滄");
  }

  /**
   * 鑾峰彇Mock鏁版嵁鍙戦€佺姸鎬?   *
   * @return 鍙戦€佺姸鎬?   */
  public R<?> getMockDataStatus() {
    Map<String, Object> status = new HashMap<>();
    status.put("sending", mockDataSending);
    status.put("threadAlive", mockDataThread != null && mockDataThread.isAlive());
    status.put("timestamp", System.currentTimeMillis());

    return R.ok(status);
  }

  /**
   * 鍙戦€佸崟娆ock鏁版嵁
   *
   * @return 鍙戦€佺粨鏋?   */
  public R<?> sendSingleMockData() {
    try {
      // 闅忔満鐢熸垚璁惧ID鍚庣紑 (0-9)
      int randomSuffix = (int) (Math.random() * 10);
      String finalDeviceId = DEVICE_ID_PREFIX + randomSuffix;

      // 鏋勫缓涓婚
      String topic = TOPIC_PREFIX + PRODUCT_KEY + "/" + finalDeviceId;

      // 鐢熸垚闅忔満鏁版嵁
      int battery = 80 + (int) (Math.random() * 20); // 80-99
      int ecl = 90 + (int) (Math.random() * 10); // 90-99
      int switchStatus = (int) (Math.random() * 2); // 0鎴?
      int csq = 15 + (int) (Math.random() * 10); // 15-24

      // 鏋勫缓payload
      String payload =
          String.format(
              "{\"battery\":\"%d\",\"ecl\":\"%d\",\"switchStatus\":%d,\"csq\":%d}",
              battery, ecl, switchStatus, csq);

      log.debug(
          "[MQTT_MOCK] 鍙戦€丮ock鏁版嵁 - 浜у搧: {}, 璁惧: {}, 涓婚: {}, 鏁版嵁: {}",
          PRODUCT_KEY,
          finalDeviceId,
          topic,
          payload);

      // 鍙戦€佹秷鎭?      return sendMockMessage(PRODUCT_KEY, finalDeviceId, topic, payload);

    } catch (Exception e) {
      log.error("[MQTT_MOCK] 鍙戦€丮ock鏁版嵁寮傚父: ", e);
      return R.error("Mock鏁版嵁鍙戦€佸紓甯? " + e.getMessage());
    }
  }

  /** 鍙戦€佸崟娆ock鏁版嵁锛堝唴閮ㄦ柟娉曪紝鐢ㄤ簬鑷姩鍙戦€侊級 */
  private void sendSingleMockDataInternal() {
    try {
      // 闅忔満鐢熸垚璁惧ID鍚庣紑 (0-9)
      int randomSuffix = (int) (Math.random() * 10);
      String finalDeviceId = DEVICE_ID_PREFIX + randomSuffix;

      // 鏋勫缓涓婚
      String topic = TOPIC_PREFIX + PRODUCT_KEY + "/" + finalDeviceId;

      // 鐢熸垚闅忔満鏁版嵁
      int battery = RandomUtil.randomInt(0, 99); // 80-99
      int ecl = RandomUtil.randomInt(0, 99); // 90-99
      int switchStatus = (int) (Math.random() * 2); // 0鎴?
      int csq = RandomUtil.randomInt(0, 31);
      ; // 15-24

      // 鏋勫缓payload
      String payload =
          String.format(
              "{\"battery\":\"%d\",\"ecl\":\"%d\",\"switchStatus\":%d,\"csq\":%d}",
              battery, ecl, switchStatus, csq);

      log.debug(
          "[MQTT_MOCK] 鑷姩鍙戦€丮ock鏁版嵁 - 浜у搧: {}, 璁惧: {}, 涓婚: {}, 鏁版嵁: {}",
          PRODUCT_KEY,
          finalDeviceId,
          topic,
          payload);

      // 鍙戦€佹秷鎭?      sendMockMessage(PRODUCT_KEY, finalDeviceId, topic, payload);

    } catch (Exception e) {
      log.error("[MQTT_MOCK] 鑷姩鍙戦€丮ock鏁版嵁寮傚父: ", e);
    }
  }

  /**
   * 鍙戦€丮ock娑堟伅鍒癕QTT
   *
   * @param productKey 浜у搧Key
   * @param deviceId 璁惧ID
   * @param topic 涓婚
   * @param payload 娑堟伅鍐呭
   * @return 鍙戦€佺粨鏋?   */
  private R<?> sendMockMessage(String productKey, String deviceId, String topic, String payload) {
    try {
      String networkUnionId = ioTProductDeviceService.selectNetworkUnionId(productKey);
      // 鏋勫缓鍙戝竷娑堟伅
      MQTTPublishMessage publishMessage =
          MQTTPublishMessage.builder()
              .topic(topic)
              .payload(StrUtil.bytes(payload))
              .qos(0)
              .retained(false)
              .productKey(productKey)
              .deviceId(deviceId)
              .messageType("MOCK_DATA")
              .build();

      boolean success;
      // 浼樺厛鎺ㄩ€佸埌鍐呯疆MQTT锛圫ystem MQTT锛?      if (sysMQTTManager.isEnabled() && StrUtil.isBlank(networkUnionId)) {
        success =
            sysMQTTManager.publishMessage(
                topic,
                publishMessage.getPayload(),
                publishMessage.getQos(),
                publishMessage.isRetained());
        log.info("閫氳繃sys-mqtt鎺ㄩ€佹秷鎭?topic={},payload={}", topic, payload);
      } else {
        success = thirdMQTTServerManager.publishMessage(networkUnionId, publishMessage);
        log.info("閫氳繃third-mqtt鎺ㄩ€佹秷鎭?topic={},payload={}", topic, payload);
      }

      if (success) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Mock鏁版嵁鍙戦€佹垚鍔?);
        result.put("productKey", productKey);
        result.put("deviceId", deviceId);
        result.put("topic", topic);
        result.put("payloadLength", payload.length());
        result.put("timestamp", System.currentTimeMillis());

        return R.ok(result);
      } else {
        return R.error("Mock鏁版嵁鍙戦€佸け璐ワ紝璇锋鏌QTT杩炴帴鐘舵€?);
      }

    } catch (Exception e) {
      log.error("[MQTT_MOCK] 鍙戦€丮ock娑堟伅寮傚父 - 浜у搧: {}, 璁惧: {}, 寮傚父: ", productKey, deviceId, e);
      return R.error("Mock娑堟伅鍙戦€佸紓甯? " + e.getMessage());
    }
  }
}

