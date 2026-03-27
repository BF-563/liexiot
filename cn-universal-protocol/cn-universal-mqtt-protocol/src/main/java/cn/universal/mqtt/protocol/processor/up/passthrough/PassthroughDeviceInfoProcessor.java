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

package cn.universal.mqtt.protocol.processor.up.passthrough;

import cn.universal.mqtt.protocol.config.MqttConstant;
import cn.universal.mqtt.protocol.config.MqttConstant.TopicCategory;
import cn.universal.mqtt.protocol.entity.MQTTUPRequest;
import cn.universal.mqtt.protocol.processor.up.common.BaseDeviceInfoProcessor;
import cn.universal.mqtt.protocol.topic.MQTTTopicManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 閫忎紶涓婚璁惧淇℃伅澶勭悊鍣? *
 * <p>澶勭悊閫忎紶涓婚鐨勮澶囦俊鎭彁鍙栧拰鍥炲～锛?- $thing/up/${productKey}/${deviceId} (閫忎紶涓婅) -
 * $thing/down/${productKey}/${deviceId} (閫忎紶涓嬭)
 *
 * <p>閫忎紶鐗圭偣锛?- 娑堟伅鏍煎紡涓嶅浐瀹氾紝闇€瑕佺紪瑙ｇ爜 - 鏀寔鍚勭鑷畾涔夊崗璁牸寮?- 鍘熷鏁版嵁闇€瑕侀€氳繃缂栬В鐮佸櫒杞崲涓虹墿妯″瀷
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/20
 */
@Slf4j(topic = "mqtt")
@Component
public class PassthroughDeviceInfoProcessor extends BaseDeviceInfoProcessor {

  @Autowired private MQTTTopicManager topicManager;

  @Override
  protected String getTopicType() {
    return "閫忎紶";
  }

  @Override
  public boolean supports(MQTTUPRequest request) {
    if (request.getUpTopic() == null
        || request.getPayload() == null
        || !request.isSysMQTTBroker()) {
      return false;
    }
    // 妫€鏌ユ槸鍚︿负閫忎紶涓婚
    TopicCategory topicCategory = request.getTopicCategory();
    if (topicCategory != null) {
      return MqttConstant.TopicCategory.PASSTHROUGH.equals(topicCategory);
    }
    topicCategory = MQTTTopicManager.matchCategory(request.getUpTopic());
    request.setTopicCategory(topicCategory);
    return MqttConstant.TopicCategory.PASSTHROUGH.equals(topicCategory);
  }

  @Override
  public int getPriority() {
    return 5; // 閫忎紶澶勭悊浼樺厛绾т腑绛?  }
}

