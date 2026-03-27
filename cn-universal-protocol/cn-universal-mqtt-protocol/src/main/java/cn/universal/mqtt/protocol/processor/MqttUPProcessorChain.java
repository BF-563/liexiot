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

package cn.universal.mqtt.protocol.processor;

import cn.universal.dm.device.service.plugin.ProcessorExecutor;
import cn.universal.mqtt.protocol.entity.MQTTUPRequest;
import cn.universal.mqtt.protocol.processor.MqttMessageProcessor.ProcessorResult;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * MQTT 澶勭悊鍣ㄩ摼
 *
 * <p>浣跨敤閫氱敤鐨凱rocessorExecutor鎵ц澶勭悊鍣ㄩ€昏緫 涓撴敞浜嶮QTT涓氬姟閫昏緫锛岄€氱敤閫昏緫鐢盤rocessorExecutor澶勭悊
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/01/20
 */
@Slf4j(topic = "mqtt")
@Component
public class MqttUPProcessorChain {

  @Autowired private ProcessorExecutor processorExecutor;

  @Autowired private List<MqttMessageProcessor> processors;

  /**
   * 澶勭悊MQTT娑堟伅
   *
   * @param request MQTT涓婅璇锋眰
   * @return 澶勭悊缁撴灉
   */
  public boolean process(MQTTUPRequest request) {
    if (request == null) {
      log.warn("[THIRD_MQTT_UP] 璇锋眰涓虹┖锛岃烦杩囧鐞?);
      return false;
    }

    log.debug(
        "[THIRD_MQTT_UP] 寮€濮嬪鐞哅QTT娑堟伅锛岃澶? {}, 涓婚: {}, 娑堟伅ID: {}",
        request.getDeviceId(),
        request.getUpTopic(),
        request.getMessageId());

    // 浣跨敤ProcessorExecutor鎵ц澶勭悊鍣ㄩ摼
    boolean success =
        processorExecutor.executeChain(
            processors,
            "THIRD_MQTT_UP",
            processor -> {
              try {
                // 鎵ц鍓嶇疆妫€鏌?                if (!processor.preCheck(request)) {
                  log.debug("[THIRD_MQTT_UP] 澶勭悊鍣?{} 棰勬鏌ュけ璐?, processor.getName());
                  return null; // 杩斿洖null琛ㄧず璺宠繃
                }

                // 鎵ц澶勭悊鍣?                ProcessorResult result = processor.process(request);
                // 鎵ц鍚庣疆澶勭悊
                processor.postProcess(request, result);

                return result;
              } catch (Exception e) {
                // 璋冪敤澶勭悊鍣ㄧ殑寮傚父澶勭悊鏂规硶
                processor.onError(request, e);
                log.error("[THIRD_MQTT_UP] 澶勭悊鍣?{} 鎵ц寮傚父: ", processor.getName(), e);
                return null;
              }
            },
            result ->
                result != null
                    && (ProcessorResult.CONTINUE.equals(result)
                        || ProcessorResult.STOP.equals(result)),
            // 鎴愬姛妫€鏌?            processor -> processor.supports(request) // 鏀寔鎬ф鏌?            );

    log.debug("[THIRD_MQTT_UP] MQTT娑堟伅澶勭悊瀹屾垚锛岃澶? {}, 鎴愬姛: {}", request.getDeviceId(), success);

    return success;
  }

  /**
   * 鎵归噺澶勭悊MQTT娑堟伅
   *
   * @param requests MQTT涓婅璇锋眰鍒楄〃
   * @return 鎴愬姛澶勭悊鐨勬暟閲?   */
  public int processBatch(List<MQTTUPRequest> requests) {
    if (requests == null || requests.isEmpty()) {
      log.warn("[THIRD_MQTT_UP] 鎵归噺璇锋眰鍒楄〃涓虹┖锛岃烦杩囧鐞?);
      return 0;
    }

    log.info("[THIRD_MQTT_UP] 寮€濮嬫壒閲忓鐞哅QTT娑堟伅锛岃姹傛暟閲? {}", requests.size());

    int successCount = 0;
    for (MQTTUPRequest request : requests) {
      try {
        if (process(request)) {
          successCount++;
        }
      } catch (Exception e) {
        log.error("[THIRD_MQTT_UP] 鎵归噺澶勭悊寮傚父锛屾秷鎭疘D: {}, 寮傚父: ", request.getMessageId(), e);
      }
    }

    log.info("[THIRD_MQTT_UP] 鎵归噺澶勭悊瀹屾垚锛屾€绘暟: {}, 鎴愬姛: {}", requests.size(), successCount);
    return successCount;
  }
}

