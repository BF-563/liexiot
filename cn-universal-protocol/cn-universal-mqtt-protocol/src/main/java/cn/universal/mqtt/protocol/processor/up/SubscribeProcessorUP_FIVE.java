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
import cn.universal.mqtt.protocol.processor.up.common.BaseSubscribeProcessor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * MQTT瑙ｇ爜澶勭悊鍣? *
 * <p>MQTTUPRequest锛岃礋璐ｅ皢MQTT鍗忚杞崲
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/20
 */
@Slf4j(topic = "mqtt")
@Component
public class SubscribeProcessorUP_FIVE extends BaseSubscribeProcessor {

  @Override
  protected String getTopicType() {
    return "娑堟伅璁㈤槄";
  }

  @Override
  protected boolean processTopicSpecificSubscribe(MQTTUPRequest request) {
    return true;
  }
}

