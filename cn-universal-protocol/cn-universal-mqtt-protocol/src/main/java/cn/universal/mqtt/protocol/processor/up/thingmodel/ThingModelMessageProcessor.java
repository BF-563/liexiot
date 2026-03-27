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

import cn.hutool.json.JSONObject;
import cn.universal.common.constant.IoTConstant.MessageType;
import cn.universal.dm.device.service.AbstratIoTService;
import cn.universal.mqtt.protocol.config.MqttConstant;
import cn.universal.mqtt.protocol.config.MqttConstant.TopicCategory;
import cn.universal.mqtt.protocol.entity.MQTTUPRequest;
import cn.universal.mqtt.protocol.processor.MqttMessageProcessor;
import cn.universal.mqtt.protocol.topic.MQTTTopicManager;
import cn.universal.persistence.base.BaseUPRequest;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 鐗╂ā鍨嬫秷鎭浆鎹㈠鐞嗗櫒
 *
 * <p>鏇夸唬缂栬В鐮佹楠HREE锛屼笓闂ㄥ鐞嗙墿妯″瀷鏍煎紡鐨勬秷鎭浆鎹細 - 灏嗙墿妯″瀷JSON娑堟伅杞崲涓築aseUPRequest鍒楄〃 - 璁剧疆姝ｇ‘鐨勬秷鎭被鍨嬪拰鏁版嵁缁撴瀯 - 澶勭悊灞炴€у拰浜嬩欢鐨勪笉鍚屾牸寮? *
 * <p>鐗╂ā鍨嬬壒鐐癸細 - 鏃犻渶缂栬В鐮侊紝鐩存帴瑙ｆ瀽JSON - 娑堟伅鏍煎紡鏍囧噯鍖栦笖缁撴瀯娓呮櫚 - 鏀寔灞炴€ф壒閲忎笂鎶ュ拰鍗曚竴浜嬩欢涓婃姤
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/20
 */
@Slf4j(topic = "mqtt")
@Component
public class ThingModelMessageProcessor extends AbstratIoTService implements MqttMessageProcessor {

  @Autowired private MQTTTopicManager topicManager;

  @Override
  public String getName() {
    return "鐗╂ā鍨嬫秷鎭浆鎹㈠鐞嗗櫒";
  }

  @Override
  public String getDescription() {
    return "灏嗙墿妯″瀷JSON娑堟伅杞崲涓築aseUPRequest鍒楄〃";
  }

  @Override
  public int getOrder() {
    return 300; // 娑堟伅杞崲澶勭悊鏄涓夋
  }

  @Override
  public boolean supports(MQTTUPRequest request) {
    if (request.getUpTopic() == null || request.getPayload() == null) {
      return false;
    }

    // 浼樺厛妫€鏌ョ涓夋柟MQTT閰嶇疆鐨勪富棰樺垎绫?    MqttConstant.TopicCategory configuredCategory = request.getContextValue("topicCategory");
    if (configuredCategory != null) {
      boolean supported = configuredCategory == MqttConstant.TopicCategory.THING_MODEL;
      if (supported) {
        log.debug("[{}] 閫氳繃閰嶇疆鐨勪富棰樺垎绫诲尮閰? category={}", getName(), configuredCategory);
      }
      return supported;
    }

    // 鍥為€€鍒扮郴缁熷唴缃殑涓婚鍖归厤閫昏緫
     boolean match = TopicCategory.THING_MODEL.equals(
        MQTTTopicManager.matchCategory(request.getUpTopic()));
    return match;
  }

  @Override
  public ProcessorResult process(MQTTUPRequest request) {
    try {
      log.debug("[{}] 寮€濮嬪鐞嗙墿妯″瀷娑堟伅杞崲锛岃澶? {}", getName(), request.getDeviceId());

      // 1. 鑾峰彇娑堟伅JSON
      JSONObject messageJson = (JSONObject) request.getContextValue("messageJson");
      if (messageJson == null) {
        log.error("[{}] 娑堟伅JSON涓虹┖", getName());
        return ProcessorResult.ERROR;
      }

      // 2. 鏍规嵁涓婚绫诲瀷杞崲娑堟伅
      List<BaseUPRequest> upRequestList = convertThingModelMessage(request, messageJson);
      if (upRequestList == null || upRequestList.isEmpty()) {
        log.error("[{}] 娑堟伅杞崲澶辫触", getName());
        return ProcessorResult.ERROR;
      }

      // 3. 璁剧疆杞崲缁撴灉
      request.setUpRequestList(upRequestList);
      request.setContextValue("convertedRequestCount", upRequestList.size());
      request.setContextValue("messageConverted", true);

      log.debug("[{}] 鐗╂ā鍨嬫秷鎭浆鎹㈠畬鎴愶紝鐢熸垚璇锋眰鏁伴噺: {}", getName(), upRequestList.size());
      return ProcessorResult.CONTINUE;

    } catch (Exception e) {
      log.error("[{}] 鐗╂ā鍨嬫秷鎭浆鎹㈠紓甯革紝璁惧: {}, 寮傚父: ", getName(), request.getDeviceId(), e);
      return ProcessorResult.ERROR;
    }
  }

  /** 杞崲鐗╂ā鍨嬫秷鎭?*/
  private List<BaseUPRequest> convertThingModelMessage(
      MQTTUPRequest request, JSONObject messageJson) {
    try {

      // 瀵逛簬鐗╂ā鍨嬫秷鎭紝鏍规嵁娑堟伅鍐呭鍒ゆ柇鏄睘鎬ц繕鏄簨浠?      // 濡傛灉鍖呭惈"event"瀛楁锛屽垯涓轰簨浠舵秷鎭紱鍚﹀垯涓哄睘鎬ф秷鎭?      if (messageJson.containsKey("event")) {
        return convertEventMessage(request, messageJson);
      } else {
        return convertPropertyMessage(request, messageJson);
      }

    } catch (Exception e) {
      log.error("[{}] 鐗╂ā鍨嬫秷鎭浆鎹㈠紓甯? ", getName(), e);
      return null;
    }
  }

  /** 杞崲灞炴€ф秷鎭?鏍煎紡锛歿"battery": "99", "ecl": "30", "switchStatus": 0} */
  private List<BaseUPRequest> convertPropertyMessage(
      MQTTUPRequest request, JSONObject messageJson) {
    try {
      if (request.getUpRequestList() != null && request.getUpRequestList().size() > 0) {
        return request.getUpRequestList();
      }
      List<BaseUPRequest> upRequestList = new ArrayList<>();

      if (messageJson == null || messageJson.isEmpty()) {
        log.warn("[{}] 灞炴€ф秷鎭负绌?, getName());
        return upRequestList;
      }
      // 鐩存帴瑙ｆ瀽messageJson鐨勬墍鏈夐敭鍊煎浣滀负灞炴€?      BaseUPRequest upRequest = getBaseUPRequest(request.getIoTDeviceDTO()).build();
      upRequest.setMessageType(MessageType.PROPERTIES);
      upRequest.setProperties(messageJson);
      upRequestList.add(upRequest);

      log.debug("[{}] 灞炴€ф秷鎭浆鎹㈠畬鎴愶紝灞炴€ф暟閲? {}", getName(), upRequestList.size());
      return upRequestList;

    } catch (Exception e) {
      log.error("[{}] 灞炴€ф秷鎭浆鎹㈠紓甯? ", getName(), e);
      return null;
    }
  }

  /** 杞崲浜嬩欢娑堟伅 鏍煎紡锛歿"messageType": "EVENT", "event": "online"} */
  private List<BaseUPRequest> convertEventMessage(MQTTUPRequest request, JSONObject messageJson) {
    try {
      if (request.getUpRequestList() != null && request.getUpRequestList().size() > 0) {
        return request.getUpRequestList();
      }
      List<BaseUPRequest> upRequestList = new ArrayList<>();

      String eventType = messageJson.getStr("event");
      if (eventType == null || eventType.trim().isEmpty()) {
        log.warn("[{}] 浜嬩欢娑堟伅鏃犳湁鏁堜簨浠剁被鍨?, getName());
        return upRequestList;
      }

      BaseUPRequest upRequest = getBaseUPRequest(request.getIoTDeviceDTO()).build();
      upRequest.setMessageType(MessageType.EVENT);
      upRequest.setEvent(eventType);

      // 璁剧疆浜嬩欢鏁版嵁锛堝鏋滃瓨鍦級
      JSONObject eventData = messageJson.getJSONObject("data");
      if (eventData != null) {
        upRequest.setData(eventData);
      }

      // 璁剧疆浜嬩欢绾у埆锛堝鏋滃瓨鍦級

      upRequestList.add(upRequest);

      log.debug("[{}] 浜嬩欢娑堟伅杞崲瀹屾垚锛屼簨浠剁被鍨? {}", getName(), eventType);
      return upRequestList;

    } catch (Exception e) {
      log.error("[{}] 浜嬩欢娑堟伅杞崲寮傚父: ", getName(), e);
      return null;
    }
  }

  @Override
  public boolean preCheck(MQTTUPRequest request) {
    // 妫€鏌ュ繀瑕佺殑鏁版嵁
    return request.getIoTDeviceDTO() != null
        && request.getIoTProduct() != null
        && request.getContextValue("messageJson") != null;
  }

  @Override
  public void postProcess(MQTTUPRequest request, ProcessorResult result) {
    if (result == ProcessorResult.CONTINUE) {
      Integer convertedCount = (Integer) request.getContextValue("convertedRequestCount");
      log.debug(
          "[{}] 鐗╂ā鍨嬫秷鎭浆鎹㈡垚鍔?- 璁惧: {}, 鐢熸垚璇锋眰: {}",
          getName(),
          request.getDeviceId(),
          convertedCount != null ? convertedCount : 0);
    } else {
      log.warn("[{}] 鐗╂ā鍨嬫秷鎭浆鎹㈠け璐?- 璁惧: {}, 缁撴灉: {}", getName(), request.getDeviceId(), result);
    }
  }

  @Override
  public void onError(MQTTUPRequest request, Exception e) {
    log.error("[{}] 鐗╂ā鍨嬫秷鎭浆鎹㈠紓甯革紝璁惧: {}, 寮傚父: ", getName(), request.getDeviceId(), e);
    request.setError("鐗╂ā鍨嬫秷鎭浆鎹㈠け璐? " + e.getMessage());
  }

  @Override
  public int getPriority() {
    return 10; // 鐗╂ā鍨嬪鐞嗕紭鍏堢骇鏈€楂?  }
}

