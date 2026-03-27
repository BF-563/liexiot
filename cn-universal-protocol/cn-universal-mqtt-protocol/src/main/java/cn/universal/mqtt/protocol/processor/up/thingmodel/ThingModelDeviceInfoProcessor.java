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

package cn.universal.mqtt.protocol.processor.up.thingmodel;

import cn.universal.mqtt.protocol.config.MqttConstant;
import cn.universal.mqtt.protocol.config.MqttConstant.TopicCategory;
import cn.universal.mqtt.protocol.entity.MQTTUPRequest;
import cn.universal.mqtt.protocol.processor.up.common.BaseDeviceInfoProcessor;
import cn.universal.mqtt.protocol.topic.MQTTTopicManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 鐗╂ā鍨嬩富棰樿澶囦俊鎭鐞嗗櫒
 *
 * <p>澶勭悊鐗╂ā鍨嬩富棰樼殑璁惧淇℃伅鎻愬彇鍜屽洖濉細 - $thing/up/property/${productKey}/${deviceId} (灞炴€т笂鎶? -
 * $thing/up/event/${productKey}/${deviceId} (浜嬩欢涓婃姤) - $thing/down/${productKey}/${deviceId} (涓嬭鎺у埗)
 *
 * <p>鐗╂ā鍨嬬壒鐐癸細 - 娑堟伅鏍煎紡鏍囧噯鍖栵紝鐩存帴鍙敤涓嶉渶瑕佺紪瑙ｇ爜 - 鏀寔灞炴€у拰浜嬩欢涓ょ娑堟伅绫诲瀷 - 娑堟伅浣撳凡缁忔槸JSON鏍煎紡鐨勭墿妯″瀷鏁版嵁
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/20
 */
@Slf4j(topic = "mqtt")
@Component
public class ThingModelDeviceInfoProcessor extends BaseDeviceInfoProcessor {

  @Autowired private MQTTTopicManager topicManager;

  @Override
  protected String getTopicType() {
    return "鐗╂ā鍨?;
  }

  @Override
  public boolean supports(MQTTUPRequest request) {
    if (request.getUpTopic() == null
        || request.getPayload() == null
        || !request.isSysMQTTBroker()) {
      return false;
    }
    TopicCategory topicCategory = request.getTopicCategory();
    if (topicCategory != null) {
      return MqttConstant.TopicCategory.THING_MODEL.equals(topicCategory);
    }
    topicCategory = MQTTTopicManager.matchCategory(request.getUpTopic());
    request.setTopicCategory(topicCategory);
    return MqttConstant.TopicCategory.THING_MODEL.equals(topicCategory);
  }

  @Override
  public int getPriority() {
    return 10; // 鐗╂ā鍨嬪鐞嗕紭鍏堢骇鏈€楂?  }
}

