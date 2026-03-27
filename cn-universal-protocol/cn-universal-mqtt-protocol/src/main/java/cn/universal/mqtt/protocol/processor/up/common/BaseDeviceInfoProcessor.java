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

package cn.universal.mqtt.protocol.processor.up.common;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant;
import cn.universal.dm.device.service.AbstratIoTService;
import cn.universal.mqtt.protocol.config.MqttConstant.TopicCategory;
import cn.universal.mqtt.protocol.entity.MQTTUPRequest;
import cn.universal.mqtt.protocol.entity.ProcessingStage;
import cn.universal.mqtt.protocol.processor.MqttMessageProcessor;
import cn.universal.mqtt.protocol.topic.MQTTTopicManager;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.query.IoTDeviceQuery;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 鍏叡璁惧淇℃伅澶勭悊鍣ㄥ熀绫? *
 * <p>姝ラONE锛氬疄鐜拌澶?IoTDeviceDTO 鍜屼骇鍝両oTProduct鐨勪俊鎭洖濉紝纭繚涓婃姤鐨勬秷鎭骇鍝佹垨璁惧鏄瓨鍦ㄧ殑
 *
 * <p>涓夌涓婚绫诲瀷鐨勫叕鍏卞鐞嗛€昏緫锛?- 璁惧鍜屼骇鍝佷俊鎭煡璇㈠拰鍥炲～ - 娑堟伅鍩虹淇℃伅鎻愬彇 - 涓婚瑙ｆ瀽鍜岃澶囨爣璇嗘彁鍙? *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/20
 */
@Slf4j(topic = "mqtt")
public abstract class BaseDeviceInfoProcessor extends AbstratIoTService
    implements MqttMessageProcessor {

  @Autowired private MQTTTopicManager topicManager;

  @Override
  public String getName() {
    return "璁惧淇℃伅澶勭悊鍣?" + getTopicType();
  }

  @Override
  public String getDescription() {
    return "澶勭悊" + getTopicType() + "涓婚鐨勮澶囧拰浜у搧淇℃伅鍥炲～";
  }

  @Override
  public int getOrder() {
    return 100; // 璁惧淇℃伅澶勭悊鏄涓€姝?  }

  @Override
  public ProcessorResult process(MQTTUPRequest request) {
    try {
      log.debug(
          "[{}] 寮€濮嬪鐞嗚澶囦俊鎭紝涓婚: {}, 娑堟伅ID: {}",
          getName(),
          request.getUpTopic(),
          request.getMessageId());

      // 1. 瑙ｆ瀽涓婚鍜屾彁鍙栬澶囦俊鎭?      if (!parseTopicAndExtractDevice(request)) {
        log.error("[{}] 涓婚瑙ｆ瀽澶辫触", getName());
        return ProcessorResult.ERROR;
      }

      // 2. 鏌ヨ鍜屽洖濉骇鍝佷俊鎭?      if (!fillProductInfo(request)) {
        log.error("[{}] 浜у搧淇℃伅鍥炲～澶辫触", getName());
        return ProcessorResult.ERROR;
      }

      // 3. 鏌ヨ鍜屽洖濉澶囦俊鎭?      if (!fillDeviceInfo(request)) {
        log.error("[{}] 璁惧淇℃伅鍥炲～澶辫触", getName());
        return ProcessorResult.ERROR;
      }

      // 4. 瑙ｇ爜payload
      if (!decodePayload(request)) {
        log.error("[{}] 娑堟伅瑙ｇ爜澶辫触", getName());
        return ProcessorResult.ERROR;
      }
      // 鐗╂ā鍨?      processTopicSpecificInfo(request);

      // 5. 鎻愬彇鍩虹淇℃伅
      extractBasicInfo(request);

      // 7. 鏇存柊澶勭悊闃舵
      request.setStage(ProcessingStage.DEVICE_EXTRACTED);

      log.debug(
          "[{}] 璁惧淇℃伅澶勭悊瀹屾垚锛屼骇鍝? {}, 璁惧: {}",
          getName(),
          request.getProductKey(),
          request.getDeviceId());
      return ProcessorResult.CONTINUE;

    } catch (Exception e) {
      log.error("[{}] 璁惧淇℃伅澶勭悊寮傚父锛屼富棰? {}, 寮傚父: ", getName(), request.getUpTopic(), e);
      return ProcessorResult.ERROR;
    }
  }

  /** 瑙ｆ瀽涓婚骞舵彁鍙栬澶囦俊鎭?*/
  protected boolean parseTopicAndExtractDevice(MQTTUPRequest request) {
    try {
      String topic = request.getUpTopic();
      if (StrUtil.isBlank(topic)) {
        log.warn("[{}] 涓婚涓虹┖", getName());
        return false;
      }
      // 璋冪敤瀛愮被鐨勪富棰樿В鏋愰€昏緫
      if (!parseTopicForThisType(request, topic)) {
        log.warn("[{}] 涓婚瑙ｆ瀽澶辫触: {}", getName(), topic);
        return false;
      }
      // 楠岃瘉鎻愬彇鐨勮澶囦俊鎭?      if (StrUtil.isBlank(request.getProductKey()) || StrUtil.isBlank(request.getDeviceId())) {
        log.warn(
            "[{}] 璁惧淇℃伅鎻愬彇涓嶅畬鏁达紝浜у搧: {}, 璁惧: {}",
            getName(),
            request.getProductKey(),
            request.getDeviceId());
        return false;
      }

      // 璁剧疆璁惧鍞竴鏍囪瘑
      String deviceUniqueId = request.getProductKey() + ":" + request.getDeviceId();
      request.setDeviceUniqueId(deviceUniqueId);

      log.debug(
          "[{}] 涓婚瑙ｆ瀽鎴愬姛锛屼骇鍝? {}, 璁惧: {}", getName(), request.getProductKey(), request.getDeviceId());
      return true;

    } catch (Exception e) {
      log.error("[{}] 涓婚瑙ｆ瀽寮傚父: ", getName(), e);
      return false;
    }
  }

  /** 鍥炲～浜у搧淇℃伅 */
  protected boolean fillProductInfo(MQTTUPRequest request) {
    try {
      String productKey = request.getProductKey();
      IoTProduct ioTProduct = getProduct(productKey);

      if (ioTProduct == null) {
        log.warn("[{}] 浜у搧涓嶅瓨鍦? {}", getName(), productKey);
        return false;
      }
      if (StrUtil.isNotBlank(ioTProduct.getConfiguration())
          && JSONUtil.isTypeJSON(ioTProduct.getConfiguration())) {
        JSONObject config = JSONUtil.parseObj(ioTProduct.getConfiguration());
        request.setAllowInsert(config.getBool(IoTConstant.ALLOW_INSERT, true));
      }
      request.setIoTProduct(ioTProduct);
      request.setContextValue("productInfo", ioTProduct);

      log.debug("[{}] 浜у搧淇℃伅鍥炲～鎴愬姛: {}", getName(), productKey);
      return true;

    } catch (Exception e) {
      log.error("[{}] 浜у搧淇℃伅鍥炲～寮傚父: ", getName(), e);
      return false;
    }
  }

  /** 鍥炲～璁惧淇℃伅 */
  protected boolean fillDeviceInfo(MQTTUPRequest request) {
    try {
      IoTDeviceDTO ioTDeviceDTO =
          lifeCycleDevInstance(
              IoTDeviceQuery.builder()
                  .deviceId(request.getDeviceId())
                  .productKey(request.getProductKey())
                  .build());

      request.setIoTDeviceDTO(ioTDeviceDTO);
      request.setContextValue("deviceInfo", ioTDeviceDTO);

      if (ioTDeviceDTO != null) {
        log.debug("[{}] 璁惧淇℃伅鍥炲～鎴愬姛: {}", getName(), request.getDeviceId());
      } else {
        log.debug("[{}] 璁惧涓嶅瓨鍦紝鍙兘闇€瑕佽嚜鍔ㄦ敞鍐? {}", getName(), request.getDeviceId());
      }

      return true;

    } catch (Exception e) {
      log.error("[{}] 璁惧淇℃伅鍥炲～寮傚父: ", getName(), e);
      return false;
    }
  }

  /** 瑙ｇ爜payload */
  protected boolean decodePayload(MQTTUPRequest request) {
    try {
      // 杞崲涓哄瓧绗︿覆
      request.setPayload(request.getPayload());
      return true;
    } catch (Exception e) {
      log.error("[{}] 娑堟伅瑙ｇ爜寮傚父: ", getName(), e);
      return false;
    }
  }

  /** 鎻愬彇鍩虹淇℃伅 */
  protected void extractBasicInfo(MQTTUPRequest request) {
    try {

      // 璁剧疆鍩虹涓婁笅鏂囦俊鎭?      request.setContextValue("protocol", "MQTT");
      request.setContextValue("version", "2.0");
      request.setContextValue("topicType", getTopicType());
      request.setContextValue("messageId", request.getMessageId());
      request.setContextValue("qos", request.getQos());
      request.setContextValue("retained", request.isRetained());

      log.debug("[{}] 鍩虹淇℃伅鎻愬彇瀹屾垚", getName());

    } catch (Exception e) {
      log.warn("[{}] 鍩虹淇℃伅鎻愬彇寮傚父: ", getName(), e);
    }
  }

  private boolean processTopicSpecificInfo(MQTTUPRequest request) {
    try {

      String topic = request.getUpTopic();
      if (StrUtil.isBlank(topic)) {
        log.warn("[{}] 涓婚涓虹┖", getName());
        return false;
      }
      // 1. 瑙ｆ瀽娑堟伅鍐呭
      if (parseThingModelMessage(request)) {
        // 3. 鎻愬彇鐗╂ā鍨嬩俊鎭?        extractThingModelInfo(request);
      }

      log.debug("[{}] 鐗╂ā鍨嬬壒瀹氫俊鎭鐞嗗畬鎴?, getName());
      return true;

    } catch (Exception e) {
      log.error("[{}] 鐗╂ā鍨嬬壒瀹氫俊鎭鐞嗗紓甯? ", getName(), e);
      return false;
    }
  }

  /** 瑙ｆ瀽鐗╂ā鍨嬫秷鎭唴瀹?*/
  private boolean parseThingModelMessage(MQTTUPRequest request) {
    try {
      String payload = request.getPayload();
      if (StrUtil.isBlank(payload)
          || !TopicCategory.THING_MODEL.equals(request.getTopicCategory())) {
        log.warn("[{}] 鐗╂ā鍨嬫秷鎭唴瀹逛负绌?, getName());
        return false;
      }
      // 瑙ｆ瀽JSON娑堟伅
      JSONObject messageJson;
      try {
        messageJson = JSONUtil.parseObj(payload);
      } catch (Exception e) {
        log.warn("[{}] 鐗╂ā鍨嬫秷鎭笉鏄湁鏁堢殑JSON鏍煎紡: {}", getName(), payload);
        return false;
      }
      request.setContextValue("messageJson", messageJson);
      request.setContextValue("messageSize", payload.length());

      log.debug("[{}] 鐗╂ā鍨嬫秷鎭В鏋愭垚鍔燂紝澶у皬: {}瀛楄妭", getName(), payload.length());

      return true;

    } catch (Exception e) {
      log.error("[{}] 鐗╂ā鍨嬫秷鎭В鏋愬紓甯? ", getName(), e);
      return false;
    }
  }

  protected boolean parseTopicForThisType(MQTTUPRequest request, String topic) {
    try {
      // 浣跨敤TopicManager瑙ｆ瀽鐗╂ā鍨嬩富棰?      MQTTTopicManager.TopicInfo topicInfo = topicManager.extractTopicInfo(topic);

      if (!topicInfo.isValid()) {
        log.warn("[{}] 鐗╂ā鍨嬩富棰樻牸寮忔棤鏁? {}", getName(), topic);
        return false;
      }
      // 璁剧疆璁惧淇℃伅
      request.setProductKey(topicInfo.getProductKey());
      request.setDeviceId(topicInfo.getDeviceId());
      // 璁剧疆鐗╂ā鍨嬬壒瀹氫笂涓嬫枃
      request.setContextValue("topicInfo", topicInfo);
      request.setContextValue("topicType", topicInfo.getTopicType());

      log.debug(
          "[{}] 鐗╂ā鍨嬩富棰樿В鏋愭垚鍔?- 绫诲瀷: {}, 浜у搧: {}, 璁惧: {}",
          getName(),
          topicInfo.getTopicType(),
          topicInfo.getProductKey(),
          topicInfo.getDeviceId());

      return true;

    } catch (Exception e) {
      log.error("[{}] 鐗╂ā鍨嬩富棰樿В鏋愬紓甯? ", getName(), e);
      return false;
    }
  }

  /** 鎻愬彇鐗╂ā鍨嬩俊鎭?*/
  private void extractThingModelInfo(MQTTUPRequest request) {
    try {
      JSONObject messageJson = (JSONObject) request.getContextValue("messageJson");
      MQTTTopicManager.TopicInfo topicInfo =
          (MQTTTopicManager.TopicInfo) request.getContextValue("topicInfo");
      // 鏍规嵁涓婚绫诲瀷鎻愬彇鐗瑰畾淇℃伅
      switch (topicInfo.getTopicType()) {
        case THING_PROPERTY_UP:
          extractPropertyInfo(request, messageJson);
          break;
        case THING_EVENT_UP:
          extractEventInfo(request, messageJson);
          break;
        case THING_DOWN:
          extractDownstreamInfo(request, messageJson);
          break;
      }

      // 璁剧疆澶勭悊鏍囪瘑
      request.setContextValue("isThingModel", true);
      request.setContextValue("needDecode", false); // 鐗╂ā鍨嬩笉闇€瑕佺紪瑙ｇ爜

      log.debug("[{}] 鐗╂ā鍨嬩俊鎭彁鍙栧畬鎴?- 娑堟伅绫诲瀷: {}", getName(), topicInfo.getTopicType());

    } catch (Exception e) {
      log.warn("[{}] 鐗╂ā鍨嬩俊鎭彁鍙栧紓甯? ", getName(), e);
    }
  }

  /** 鎻愬彇灞炴€т俊鎭?*/
  private void extractPropertyInfo(MQTTUPRequest request, JSONObject messageJson) {
    request.setProperties(messageJson);
  }

  /** 鎻愬彇浜嬩欢淇℃伅 */
  private void extractEventInfo(MQTTUPRequest request, JSONObject messageJson) {
    String event = messageJson.getStr("event");
    if (event != null) {
      request.setEvent(event);
    }
    JSONObject data = messageJson.getJSONObject("data");
    if (data != null) {
      request.setData(data);
    }
  }

  /** 鎻愬彇涓嬭淇℃伅 */
  private void extractDownstreamInfo(MQTTUPRequest request, JSONObject messageJson) {
    // 鎻愬彇涓嬭鍛戒护淇℃伅
    log.debug("[{}] 涓嬭淇℃伅鎻愬彇瀹屾垚 - 鍛戒护: {}", getName());
  }

  // ==================== 鎶借薄鏂规硶锛岀敱瀛愮被瀹炵幇 ====================

  /** 鑾峰彇涓婚绫诲瀷鍚嶇О */
  protected abstract String getTopicType();

  // ==================== 鐢熷懡鍛ㄦ湡鏂规硶 ====================

  @Override
  public boolean preCheck(MQTTUPRequest request) {
    // 妫€鏌ュ繀瑕佺殑鏁版嵁
    return request.getUpTopic() != null && request.getPayload() != null;
  }

  @Override
  public void postProcess(MQTTUPRequest request, ProcessorResult result) {
    if (result == ProcessorResult.CONTINUE) {
      log.debug(
          "[{}] 璁惧淇℃伅澶勭悊鎴愬姛 - 浜у搧: {}, 璁惧: {}",
          getName(),
          request.getProductKey(),
          request.getDeviceId());
    } else {
      log.warn("[{}] 璁惧淇℃伅澶勭悊澶辫触 - 涓婚: {}, 缁撴灉: {}", getName(), request.getUpTopic(), result);
    }
  }

  @Override
  public void onError(MQTTUPRequest request, Exception e) {
    log.error("[{}] 璁惧淇℃伅澶勭悊寮傚父锛屼富棰? {}, 寮傚父: ", getName(), request.getUpTopic(), e);
    request.setError("璁惧淇℃伅澶勭悊澶辫触: " + e.getMessage());
  }
}

