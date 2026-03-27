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

import cn.universal.common.constant.IoTConstant;
import cn.universal.dm.device.service.sub.bridge.SubDeviceBridgeProcessor;
import cn.universal.mqtt.protocol.entity.MQTTUPRequest;
import cn.universal.mqtt.protocol.processor.MqttMessageProcessor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * TCP瀛愯澶囧鐞嗗櫒
 *
 * <p>璐熻矗鍦═CP澶勭悊閾剧殑鏈熬澶勭悊瀛愯澶囨暟鎹? *
 * <p>鐗圭偣锛?- 鍦═CP缂栬В鐮佸畬鎴愬悗鎵ц - 妫€娴嬬綉鍏宠澶囧苟澶勭悊瀛愯澶囨暟鎹?- 涓嶅奖鍝峊CP涓绘祦绋?- 鏀寔澶氱缃戝叧璁惧璇嗗埆鏂瑰紡
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/16
 */
@Slf4j(topic = "mqtt")
@Component
public class MQTTSubDeviceProcessor implements MqttMessageProcessor {

  @Autowired private SubDeviceBridgeProcessor subDeviceBridgeProcessor;

  @Override
  public String getName() {
    return "tcp瀛愯澶囧鐞嗗櫒";
  }

  @Override
  public String getDescription() {
    return "tcp瀛愯澶囧鐞嗗櫒 - 鍦═CP澶勭悊閾炬湯灏惧鐞嗗瓙璁惧鏁版嵁";
  }

  @Override
  public int getOrder() {
    return 9999; // 鍦ㄧ紪瑙ｇ爜澶勭悊鍣ㄤ箣鍚庢墽琛?  }

  @Override
  public boolean supports(MQTTUPRequest request) {
    if (request.getIoTDeviceDTO() == null
        || request.getSubDevice() == null
        || request.getIoTProduct() == null) {
      return false;
    }
    return request.getIoTDeviceDTO() != null
        && IoTConstant.DeviceNode.GATEWAY.equals(request.getIoTDeviceDTO().getDeviceNode());
  }

  @Override
  public ProcessorResult process(MQTTUPRequest request) {
    try {
      log.debug("[{}] 寮€濮嬪鐞哅QTT瀛愯澶囨暟鎹紝璁惧: {}", getName(), request.getDeviceId());
      // 4. 灏咮aseUPRequest杞崲涓篗ap鏍煎紡锛屼緵瀛愯澶囨ˉ鎺ュ櫒浣跨敤

      // 5. 璋冪敤瀛愯澶囨ˉ鎺ュ櫒澶勭悊
      subDeviceBridgeProcessor.processSubDevices(
          request.getDeviceId(), // 缃戝叧璁惧ID
          request.getProductKey(), // 缃戝叧浜у搧Key
          request.getPayload(), // 鍘熷鎶ユ枃
          request.getSubDevice() // 瑙ｆ瀽鍚庣殑鏁版嵁
          );

      log.debug("[{}] MQTT瀛愯澶囨暟鎹鐞嗗畬鎴? {}", getName(), request.getDeviceId());
      return ProcessorResult.CONTINUE;

    } catch (Exception e) {
      log.error("[{}] MQTT瀛愯澶囨暟鎹鐞嗗紓甯? {}", getName(), request.getDeviceId(), e);
      // 瀛愯澶囧鐞嗗紓甯镐笉褰卞搷MQTT涓绘祦绋嬶紝缁х画澶勭悊
      return ProcessorResult.CONTINUE;
    }
  }

  @Override
  public boolean preCheck(MQTTUPRequest request) {
    // 妫€鏌ュ繀瑕佺殑鏁版嵁
    return request.getIoTDeviceDTO() != null
        && request.getIoTProduct() != null
        && request.getPayload() != null
        && request.getSubDevice() != null;
  }

  @Override
  public void postProcess(MQTTUPRequest request, ProcessorResult result) {
    if (result == ProcessorResult.CONTINUE) {
      log.debug("[{}] MQTT瀛愯澶囧鐞嗗畬鎴?- 璁惧: {}, 缁撴灉: {}", getName(), request.getDeviceId(), result);
    } else {
      log.warn("[{}] MQTT瀛愯澶囧鐞嗗け璐?- 璁惧: {}, 缁撴灉: {}", getName(), request.getDeviceId(), result);
    }
  }

  @Override
  public void onError(MQTTUPRequest request, Exception e) {
    log.error("[{}] MQTT瀛愯澶囧鐞嗗紓甯革紝璁惧: {}, 寮傚父: ", getName(), request.getDeviceId(), e);
    // 瀛愯澶囧鐞嗗紓甯镐笉褰卞搷MQTT涓绘祦绋嬶紝涓嶈缃敊璇?  }

  @Override
  public int getPriority() {
    return 9999; // 瀛愯澶囧鐞嗕紭鍏堢骇杈冧綆
  }

  @Override
  public boolean isRequired() {
    return false; // 瀛愯澶囧鐞嗕笉鏄繀闇€鐨?  }
}

