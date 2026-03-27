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

import cn.universal.mqtt.protocol.processor.up.common.BaseReplyProcessor;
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
public class MQTTReplyUPProcessor extends BaseReplyProcessor {

  @Override
  protected String getTopicType() {
    return "MQTT娑堟伅鍥炲";
  }
}

