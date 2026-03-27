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

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.universal.dm.device.service.IoTUPPushAdapter;
import cn.universal.mqtt.protocol.entity.MQTTUPRequest;
import cn.universal.mqtt.protocol.entity.ProcessingStage;
import cn.universal.mqtt.protocol.processor.MqttMessageProcessor;
import cn.universal.persistence.base.BaseUPRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * MQTT鍙戝竷澶勭悊鍣? *
 * <p>澶勭悊娑堟伅鍙戝竷鍜屽洖澶?鏀寔涓诲姩鎺ㄩ€併€佸洖澶嶆秷鎭€侀€氱煡鍙戦€佺瓑
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/20
 */
@Slf4j(topic = "mqtt")
@Component
public class MqttPublishUPProcessor extends IoTUPPushAdapter<BaseUPRequest>
    implements MqttMessageProcessor {

  @Override
  public String getName() {
    return "MQTT娑堟伅鎺ㄩ€佸鐞嗗櫒";
  }

  @Override
  public String getDescription() {
    return "MQTT娑堟伅鎺ㄩ€佸鐞嗗櫒";
  }

  @Override
  public int getOrder() {
    return 1999;
  }

  @Override
  public boolean supports(MQTTUPRequest request) {
    // 鏀寔宸插畬鎴愪笟鍔″鐞嗙殑娑堟伅
    if (request.getIoTDeviceDTO() != null
        && StrUtil.isNotBlank(request.getIoTDeviceDTO().getApplicationId())) {
      return true;
    }
    if (request.getIoTDeviceDTO() != null && request.getDevSubscribe() != null) {
      return true;
    }
    return false;
  }

  @Override
  public ProcessorResult process(MQTTUPRequest request) {
    try {
      log.debug(
          "[{}] 寮€濮嬫秷鎭鐞嗭紝璁惧: {}, 涓婚: {}", getName(), request.getDeviceId(), request.getUpTopic());
      if (CollUtil.isNotEmpty(request.getUpRequestList())) {
        doUp(request.getUpRequestList());
      }
      // 4. 鏇存柊澶勭悊闃舵
      request.setStage(ProcessingStage.PUBLISH_PROCESSED);
      log.debug("[{}] 娑堟伅鎺ㄩ€佸鐞嗗畬鎴愶紝璁惧: {}", getName(), request.getDeviceId());
      return ProcessorResult.STOP; // 澶勭悊瀹屾垚锛屽仠姝㈠悗缁鐞?    } catch (Exception e) {
      log.error("[{}] 娑堟伅鎺ㄩ€佸鐞嗗紓甯革紝璁惧: {}, 寮傚父: ", getName(), request.getDeviceId(), e);
      return ProcessorResult.ERROR;
    }
  }
}

