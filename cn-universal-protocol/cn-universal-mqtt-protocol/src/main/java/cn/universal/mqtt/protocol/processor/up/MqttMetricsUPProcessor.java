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

package cn.universal.mqtt.protocol.processor.up;

import cn.universal.mqtt.protocol.entity.MQTTUPRequest;
import cn.universal.mqtt.protocol.metrics.MqttMetricsMananer;
import cn.universal.mqtt.protocol.processor.MqttMessageProcessor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * MQTT鎸囨爣缁熻澶勭悊鍣? *
 * <p>鏀堕泦MQTT娑堟伅澶勭悊鐨勫悇椤规寚鏍?鏀寔澶氱淮搴︾粺璁★細杩炴帴銆佹秷鎭€佷骇鍝併€佷富棰樸€佽澶囩瓑
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/20
 */
@Slf4j(topic = "mqtt")
@Component
public class MqttMetricsUPProcessor implements MqttMessageProcessor {

  @Autowired private MqttMetricsMananer metricsCollector;

  @Override
  public String getName() {
    return "MQTT鎸囨爣缁熻澶勭悊鍣?;
  }

  @Override
  public String getDescription() {
    return "鏀堕泦MQTT娑堟伅澶勭悊鐨勫悇椤规寚鏍?;
  }

  @Override
  public int getOrder() {
    return 600;
  }

  @Override
  public boolean supports(MQTTUPRequest request) {
    // 鏀寔鎵€鏈夋秷鎭紝杩涜缁熻
    return true;
  }

  @Override
  public ProcessorResult process(MQTTUPRequest request) {
    try {
      log.debug(
          "[{}] 寮€濮嬫敹闆嗘寚鏍囷紝璁惧: {}, 涓婚: {}", getName(), request.getDeviceId(), request.getUpTopic());

      // 1. 鍩虹娑堟伅鎸囨爣
      collectBasicMetrics(request);

      // 2. 璁惧鎸囨爣
      collectDeviceMetrics(request);

      // 3. 涓婚鎸囨爣
      collectTopicMetrics(request);

      // 4. 浜у搧鎸囨爣
      collectProductMetrics(request);

      // 5. QoS鎸囨爣
      collectQosMetrics(request);

      // 6. 澶勭悊鏃堕棿鎸囨爣
      collectProcessingMetrics(request);

      log.debug("[{}] 鎸囨爣鏀堕泦瀹屾垚锛岃澶? {}", getName(), request.getDeviceId());
      return ProcessorResult.CONTINUE;

    } catch (Exception e) {
      log.error("[{}] 鎸囨爣鏀堕泦寮傚父锛岃澶? {}, 寮傚父: ", getName(), request.getDeviceId(), e);
      // 鎸囨爣鏀堕泦澶辫触涓嶅簲璇ュ奖鍝嶆秷鎭鐞?      return ProcessorResult.CONTINUE;
    }
  }

  /** 鏀堕泦鍩虹娑堟伅鎸囨爣 */
  private void collectBasicMetrics(MQTTUPRequest request) {
    try {
      // 娑堟伅鎬绘暟
      metricsCollector.incrementMessageCount();

      // 璁㈤槄娑堟伅鏁?      metricsCollector.incrementSubscribeMessageCount();

      // 娑堟伅澶у皬鍒嗗竷
      int payloadSize = request.getPayload().length();
      metricsCollector.recordMessageSize(payloadSize);

      // QoS鍒嗗竷
      metricsCollector.recordQosDistribution(request.getQos());

      // 淇濈暀娑堟伅缁熻
      if (request.isRetained()) {
        metricsCollector.incrementRetainedMessageCount();
      }

      // 閲嶅娑堟伅缁熻
      if (request.isDuplicate()) {
        metricsCollector.incrementDuplicateMessageCount();
      }

      log.debug("[{}] 鍩虹娑堟伅鎸囨爣鏀堕泦瀹屾垚 - 澶у皬: {}, QoS: {}", getName(), payloadSize, request.getQos());

    } catch (Exception e) {
      log.warn("[{}] 鍩虹鎸囨爣鏀堕泦澶辫触: ", getName(), e);
    }
  }

  /** 鏀堕泦璁惧鎸囨爣 */
  private void collectDeviceMetrics(MQTTUPRequest request) {
    try {
      String deviceId = request.getDeviceId();
      String productKey = request.getProductKey();

      if (deviceId != null && productKey != null) {
        // 璁惧娑堟伅鏁?        metricsCollector.incrementDeviceMessageCount(productKey, deviceId);

        // 璁惧娲昏穬搴?        metricsCollector.recordDeviceActivity(productKey, deviceId);

        // 璁惧鍦ㄧ嚎鐘舵€?        metricsCollector.updateDeviceOnlineStatus(productKey, deviceId, true);

        log.debug("[{}] 璁惧鎸囨爣鏀堕泦瀹屾垚 - 浜у搧: {}, 璁惧: {}", getName(), productKey, deviceId);
      }

    } catch (Exception e) {
      log.warn("[{}] 璁惧鎸囨爣鏀堕泦澶辫触: ", getName(), e);
    }
  }

  /** 鏀堕泦涓婚鎸囨爣 */
  private void collectTopicMetrics(MQTTUPRequest request) {
    try {
      String topic = request.getUpTopic();
      if (topic != null) {
        // 涓婚娑堟伅鏁?        metricsCollector.incrementTopicMessageCount(topic);

        // 涓婚绫诲瀷缁熻
        String topicType = (String) request.getContextValue("topicType");
        if (topicType != null) {
          metricsCollector.incrementTopicTypeCount(topicType);
        }

        // 涓婚灞傜骇鍒嗗竷
        Integer topicLevel = (Integer) request.getContextValue("topicLevel");
        if (topicLevel != null) {
          metricsCollector.recordTopicLevelDistribution(topicLevel);
        }

        log.debug("[{}] 涓婚鎸囨爣鏀堕泦瀹屾垚 - 涓婚: {}, 绫诲瀷: {}", getName(), topic, topicType);
      }

    } catch (Exception e) {
      log.warn("[{}] 涓婚鎸囨爣鏀堕泦澶辫触: ", getName(), e);
    }
  }

  /** 鏀堕泦浜у搧鎸囨爣 */
  private void collectProductMetrics(MQTTUPRequest request) {
    try {
      String productKey = request.getProductKey();
      if (productKey != null) {
        // 浜у搧娑堟伅鏁?        metricsCollector.incrementProductMessageCount(productKey);

        // 浜у搧娲昏穬璁惧鏁?        String deviceId = request.getDeviceId();
        if (deviceId != null) {
          metricsCollector.recordActiveDevice(productKey, deviceId);
        }

        log.debug("[{}] 浜у搧鎸囨爣鏀堕泦瀹屾垚 - 浜у搧: {}", getName(), productKey);
      }

    } catch (Exception e) {
      log.warn("[{}] 浜у搧鎸囨爣鏀堕泦澶辫触: ", getName(), e);
    }
  }

  /** 鏀堕泦QoS鎸囨爣 */
  private void collectQosMetrics(MQTTUPRequest request) {
    try {
      int qos = request.getQos();

      // QoS绾у埆缁熻
      switch (qos) {
        case 0:
          metricsCollector.incrementQos0MessageCount();
          break;
        case 1:
          metricsCollector.incrementQos1MessageCount();
          break;
        case 2:
          metricsCollector.incrementQos2MessageCount();
          break;
        default:
          log.warn("[{}] 鏈煡QoS绾у埆: {}", getName(), qos);
      }

      log.debug("[{}] QoS鎸囨爣鏀堕泦瀹屾垚 - QoS: {}", getName(), qos);

    } catch (Exception e) {
      log.warn("[{}] QoS鎸囨爣鏀堕泦澶辫触: ", getName(), e);
    }
  }

  /** 鏀堕泦澶勭悊鏃堕棿鎸囨爣 */
  private void collectProcessingMetrics(MQTTUPRequest request) {
    try {
      Long startTime = null;
      if (startTime != null && startTime > 0) {
        long processingTime = System.currentTimeMillis() - startTime;

        // 璁板綍澶勭悊鏃堕棿
        metricsCollector.recordProcessingTime(processingTime);

        // 澶勭悊鏃堕棿鍒嗗竷
        if (processingTime < 10) {
          metricsCollector.incrementFastProcessingCount();
        } else if (processingTime < 100) {
          metricsCollector.incrementNormalProcessingCount();
        } else {
          metricsCollector.incrementSlowProcessingCount();
        }

        log.debug("[{}] 澶勭悊鏃堕棿鎸囨爣鏀堕泦瀹屾垚 - 鑰楁椂: {}ms", getName(), processingTime);
      }

    } catch (Exception e) {
      log.warn("[{}] 澶勭悊鏃堕棿鎸囨爣鏀堕泦澶辫触: ", getName(), e);
    }
  }

  @Override
  public boolean preCheck(MQTTUPRequest request) {
    // 鎸囨爣鏀堕泦涓嶉渶瑕佺壒鍒殑鍓嶇疆鏉′欢
    return true;
  }

  @Override
  public void postProcess(MQTTUPRequest request, ProcessorResult result) {
    try {
      // 鏍规嵁澶勭悊缁撴灉鏀堕泦鎴愬姛/澶辫触鎸囨爣
      if (result == ProcessorResult.CONTINUE || result == ProcessorResult.STOP) {
        metricsCollector.incrementSuccessfulProcessingCount();
      } else if (result == ProcessorResult.ERROR) {
        metricsCollector.incrementFailedProcessingCount();
      } else if (result == ProcessorResult.SKIP) {
        metricsCollector.incrementSkippedProcessingCount();
      }

      log.debug("[{}] 鍚庣疆鎸囨爣鏀堕泦瀹屾垚 - 缁撴灉: {}", getName(), result);

    } catch (Exception e) {
      log.warn("[{}] 鍚庣疆鎸囨爣鏀堕泦澶辫触: ", getName(), e);
    }
  }

  @Override
  public void onError(MQTTUPRequest request, Exception e) {
    try {
      // 鏀堕泦閿欒鎸囨爣
      metricsCollector.incrementErrorCount();
      metricsCollector.recordError(e.getClass().getSimpleName(), e.getMessage());

      log.error("[{}] 鎸囨爣鏀堕泦寮傚父锛岃澶? {}, 寮傚父: ", getName(), request.getDeviceId(), e);

    } catch (Exception ex) {
      log.error("[{}] 閿欒鎸囨爣鏀堕泦澶辫触: ", getName(), ex);
    }
  }

  @Override
  public boolean isRequired() {
    // 鎸囨爣鏀堕泦閫氬父鏄繀闇€鐨?    return true;
  }

  @Override
  public int getPriority() {
    // 鎸囨爣鏀堕泦浼樺厛绾ц緝楂?    return 10;
  }
}

