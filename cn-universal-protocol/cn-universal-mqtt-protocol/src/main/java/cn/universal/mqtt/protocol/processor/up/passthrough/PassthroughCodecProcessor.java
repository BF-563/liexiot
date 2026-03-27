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

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.dm.device.service.AbstratIoTService;
import cn.universal.dm.device.service.impl.IoTDeviceShadowService;
import cn.universal.mqtt.protocol.config.MqttConstant;
import cn.universal.mqtt.protocol.entity.MQTTUPRequest;
import cn.universal.mqtt.protocol.entity.ProcessingStage;
import cn.universal.mqtt.protocol.processor.MqttMessageProcessor;
import cn.universal.mqtt.protocol.topic.MQTTTopicManager;
import cn.universal.persistence.base.BaseUPRequest;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.IoTProduct;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 閫忎紶缂栬В鐮佸鐞嗗櫒
 *
 * <p>瀵瑰簲姝ラTHREE锛氬鏋滄槸閫忎紶璁惧锛屽垯闇€瑕佽皟鐢ㄧ紪瑙ｇ爜锛岀‘淇濇秷鎭兘琚墿妯″瀷姝ｇ‘璇嗗埆
 *
 * <p>閫忎紶缂栬В鐮佺壒鐐癸細 - 璋冪敤浜у搧閰嶇疆鐨勭紪瑙ｇ爜鍣?- 灏嗗師濮嬫暟鎹浆鎹负鏍囧噯鐨勭墿妯″瀷鏍煎紡 - 鍏煎MQTT鎶ユ枃鎸夌収鏈钩鍙版牸寮忕殑澶勭悊 - 鏀寔澶氱鏁版嵁鏍煎紡鐨勮В鐮? *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/20
 */
@Slf4j(topic = "mqtt")
@Component
public class PassthroughCodecProcessor extends AbstratIoTService implements MqttMessageProcessor {

  @Autowired private IoTDeviceShadowService ioTDeviceShadowService;

  @Override
  public String getName() {
    return "閫忎紶缂栬В鐮佸鐞嗗櫒";
  }

  @Override
  public String getDescription() {
    return "澶勭悊閫忎紶鏁版嵁鐨勭紪瑙ｇ爜杞崲";
  }

  @Override
  public int getOrder() {
    return 300; // 缂栬В鐮佸鐞嗘槸绗笁姝?  }

  @Override
  public boolean supports(MQTTUPRequest request) {
    if (request.getIoTDeviceDTO() == null || request.getIoTProduct() == null) {
      return false;
    }
    
    // 浼樺厛妫€鏌ョ涓夋柟MQTT閰嶇疆鐨勪富棰樺垎绫?    MqttConstant.TopicCategory configuredCategory = request.getContextValue("topicCategory");
    if (configuredCategory != null) {
      boolean supported = configuredCategory == MqttConstant.TopicCategory.PASSTHROUGH;
      if (supported) {
        log.debug("[{}] 閫氳繃閰嶇疆鐨勪富棰樺垎绫诲尮閰? category={}", getName(), configuredCategory);
      }
      return supported;
    }
    
    // 鍥為€€鍒扮郴缁熷唴缃殑涓婚鍖归厤閫昏緫
    return MqttConstant.TopicCategory.PASSTHROUGH.equals(
        MQTTTopicManager.matchCategory(request.getUpTopic()));
  }

  @Override
  public ProcessorResult process(MQTTUPRequest request) {
    try {
      log.debug("[{}] 寮€濮嬪鐞嗛€忎紶缂栬В鐮侊紝璁惧: {}", getName(), request.getDeviceId());

      // 1. 灏濊瘯浜у搧缂栬В鐮佸櫒瑙ｇ爜
      List<BaseUPRequest> upRequestList = tryProductCodec(request);

      // 2. 濡傛灉缂栬В鐮佸櫒瑙ｇ爜澶辫触锛屽皾璇曞钩鍙版牸寮忓吋瀹?      if (CollUtil.isEmpty(upRequestList)) {
        upRequestList = tryPlatformFormat(request);
      }

      // 3. 濡傛灉閮藉け璐ワ紝鍒涘缓閫忎紶鍘熷鏁版嵁璇锋眰
      if (CollUtil.isEmpty(upRequestList)) {
        //        upRequestList = createRawDataRequest(request);
      }
      // 4. 璁剧疆瑙ｇ爜缁撴灉
      request.setUpRequestList(upRequestList);
      request.setContextValue("codecProcessedCount", upRequestList.size());
      request.setContextValue("codecProcessed", true);
      log.debug("[{}] 閫忎紶缂栬В鐮佸鐞嗗畬鎴愶紝鐢熸垚璇锋眰鏁伴噺: {}", getName(), upRequestList.size());
      return ProcessorResult.CONTINUE;
    } catch (Exception e) {
      log.error("[{}] 閫忎紶缂栬В鐮佸鐞嗗紓甯革紝璁惧: {}, 寮傚父: ", getName(), request.getDeviceId(), e);
      return ProcessorResult.ERROR;
    }
  }

  /** 灏濊瘯浣跨敤浜у搧缂栬В鐮佸櫒瑙ｇ爜 */
  private List<BaseUPRequest> tryProductCodec(MQTTUPRequest request) {
    try {
      String productKey = request.getProductKey();
      String payload = request.getPayload();
      IoTProduct ioTProduct = request.getIoTProduct();
      codecWithShadow(request, ioTProduct);
      log.debug("[{}] 灏濊瘯浜у搧缂栬В鐮佸櫒瑙ｇ爜 - 浜у搧: {}", getName(), productKey);
      // 璋冪敤浜у搧缂栬В鐮佸櫒
      List<MQTTUPRequest> decodedList =
          decode(productKey, payload, request.getCodecContext(), MQTTUPRequest.class);

      if (CollUtil.isNotEmpty(decodedList)) {
        log.debug("[{}] 浜у搧缂栬В鐮佸櫒瑙ｇ爜鎴愬姛锛岃В鐮佹暟閲? {}", getName(), decodedList.size());

        List<BaseUPRequest> upRequestList = new ArrayList<>();
        for (MQTTUPRequest codecResult : decodedList) {
          BaseUPRequest upRequest = convertCodecResult(request, codecResult);
          if (upRequest != null) {
            upRequestList.add(upRequest);
          }
        }
        request.setContextValue("codecSuccess", true);
        request.setContextValue("codecType", "PRODUCT_CODEC");
        request.setStage(ProcessingStage.DECODED);
        return upRequestList;
      } else {
        log.debug("[{}] 浜у搧缂栬В鐮佸櫒鏈繑鍥炶В鐮佺粨鏋?, getName());
        request.setContextValue("codecSuccess", false);
        request.setStage(ProcessingStage.DECODED);
        JSONObject jsonObject = new JSONObject();
        if (JSONUtil.isTypeJSON(request.getPayload())) {
          jsonObject = JSONUtil.parseObj(request.getPayload());
        }
        return Stream.of(buildCodecNullBean(jsonObject, request)).collect(Collectors.toList());
      }

    } catch (Exception e) {
      log.warn("[{}] 浜у搧缂栬В鐮佸櫒瑙ｇ爜寮傚父: ", getName(), e);
      request.setContextValue("codecSuccess", false);
      request.setContextValue("codecError", e.getMessage());
      return null;
    }
  }

  /** 缂栬В鐮佹槸鍚﹀甫褰卞瓙 */
  private void codecWithShadow(MQTTUPRequest request, IoTProduct ioTProduct) {
    if (StringUtils.isNotEmpty(ioTProduct.getConfiguration())) {
      JSONObject jsonObject = JSONUtil.parseObj(ioTProduct.getConfiguration());
      // 涓婅鎶ユ枃鏄惁闇€瑕侀檮鍔犲奖瀛?      Boolean requireUpShadow = jsonObject.getBool("requireUpShadow", false);
      if (requireUpShadow) {
        JSONObject shadowObj =
            ioTDeviceShadowService.getDeviceShadowObj(
                request.getProductKey(), request.getDeviceId());
        if (ObjectUtil.isNotNull(shadowObj)) {
          request.setShadow(shadowObj);
          request.setCodecContextValue("shadow", shadowObj);
          request.setCodecContextValue("productConfig", jsonObject);
        }
      }
      // 鏄惁鑷畾涔変簡downTopic
      String downTopic = jsonObject.getStr("downTopic", null);
      if (StringUtils.isNotEmpty(downTopic)) {
        request.setDownTopic(downTopic);
      }
    }
  }

  /** 灏濊瘯骞冲彴鏍煎紡鍏煎 */
  private List<BaseUPRequest> tryPlatformFormat(MQTTUPRequest request) {
    try {
      String messageContent = request.getPayload();

      log.debug("[{}] 灏濊瘯骞冲彴鏍煎紡鍏煎瑙ｆ瀽", getName());

      // 瑙ｆ瀽MQTT鎶ユ枃鎸夌収鏈钩鍙版牸寮?      JSONObject jsonObject = parseJsonPayload(messageContent);
      if (jsonObject == null || jsonObject.isEmpty()) {
        log.debug("[{}] 骞冲彴鏍煎紡瑙ｆ瀽澶辫触", getName());
        return null;
      }

      // 鍒涘缓BaseUPRequest
      BaseUPRequest upRequest = buildPlatformFormatRequest(request, jsonObject);
      if (upRequest == null) {
        return null;
      }

      List<BaseUPRequest> upRequestList = new ArrayList<>();
      upRequestList.add(upRequest);

      log.debug("[{}] 骞冲彴鏍煎紡鍏煎瑙ｆ瀽鎴愬姛", getName());
      request.setContextValue("codecSuccess", true);
      request.setContextValue("codecType", "PLATFORM_FORMAT");
      return upRequestList;

    } catch (Exception e) {
      log.warn("[{}] 骞冲彴鏍煎紡鍏煎瑙ｆ瀽寮傚父: ", getName(), e);
      return null;
    }
  }

  /** 杞崲缂栬В鐮佸櫒缁撴灉 */
  private BaseUPRequest convertCodecResult(MQTTUPRequest request, MQTTUPRequest codecResult) {
    try {
      if (codecResult == null) {
        return null;
      }
      IoTDeviceDTO deviceDTO = request.getIoTDeviceDTO();
      BaseUPRequest.BaseUPRequestBuilder<?, ?> builder = getBaseUPRequest(deviceDTO);

      // 鏋勫缓缂栬В鐮佺粨鏋?      JSONObject messageJson = parseJsonPayload(request.getPayload());
      buildCodecNotNullBean(messageJson, deviceDTO, codecResult, builder);
      // 璁剧疆鍥炲鍊?      if (StrUtil.isNotBlank(codecResult.getReplyPayload())) {
        request.setReplyPayload(codecResult.getReplyPayload());
      }
      if (codecResult.getSubDevice() != null) {
        request.setSubDevice(codecResult.getSubDevice());
      }
      if (StrUtil.isNotBlank(codecResult.getDownTopic())) {
        request.setDownTopic(codecResult.getDownTopic());
      }
      // 榛樿涓?
      if (codecResult.getQos() != 1) {
        request.setQos(codecResult.getQos());
      }

      BaseUPRequest upRequest = builder.build();

      log.debug("[{}] 缂栬В鐮佸櫒缁撴灉杞崲鎴愬姛", getName());
      return upRequest;
    } catch (Exception e) {
      log.error("[{}] 缂栬В鐮佸櫒缁撴灉杞崲寮傚父: ", getName(), e);
      return null;
    }
  }

  /** 鏋勫缓骞冲彴鏍煎紡璇锋眰 */
  private BaseUPRequest buildPlatformFormatRequest(MQTTUPRequest request, JSONObject jsonObject) {
    try {
      BaseUPRequest upRequest = buildCodecNullBean(jsonObject, request);

      log.debug("[{}] 骞冲彴鏍煎紡璇锋眰鏋勫缓鎴愬姛", getName());
      return upRequest;

    } catch (Exception e) {
      log.error("[{}] 骞冲彴鏍煎紡璇锋眰鏋勫缓寮傚父: ", getName(), e);
      return null;
    }
  }

  /** 楠岃瘉缂栬В鐮佺粨鏋?*/
  private boolean validateCodecResults(List<BaseUPRequest> upRequestList) {
    if (CollUtil.isEmpty(upRequestList)) {
      return false;
    }

    for (BaseUPRequest upRequest : upRequestList) {
      if (upRequest == null) {
        log.warn("[{}] 鍙戠幇绌虹殑BaseUPRequest", getName());
        return false;
      }

      if (upRequest.getProductKey() == null || upRequest.getDeviceId() == null) {
        log.warn("[{}] BaseUPRequest缂哄皯蹇呰瀛楁", getName());
        return false;
      }
    }

    return true;
  }

  /** 缁熻缂栬В鐮佺粨鏋?*/
  private void collectCodecStatistics(MQTTUPRequest request) {
    try {
      Boolean codecSuccess = (Boolean) request.getContextValue("codecSuccess");
      String codecType = (String) request.getContextValue("codecType");
      Integer processedCount = (Integer) request.getContextValue("codecProcessedCount");

      request.setContextValue(
          "codecStatistics",
          "鎴愬姛: " + codecSuccess + ", 绫诲瀷: " + codecType + ", 鏁伴噺: " + processedCount);

      log.debug(
          "[{}] 缂栬В鐮佺粺璁?- 鎴愬姛: {}, 绫诲瀷: {}, 鏁伴噺: {}",
          getName(),
          codecSuccess,
          codecType,
          processedCount != null ? processedCount : 0);

    } catch (Exception e) {
      log.warn("[{}] 缂栬В鐮佺粺璁″紓甯? ", getName(), e);
    }
  }

  @Override
  public boolean preCheck(MQTTUPRequest request) {
    // 妫€鏌ュ繀瑕佺殑鏁版嵁
    return request.getIoTDeviceDTO() != null
        && request.getIoTProduct() != null
        && request.getPayload() != null;
  }

  @Override
  public void postProcess(MQTTUPRequest request, ProcessorResult result) {
    if (result == ProcessorResult.CONTINUE) {
      // 鏀堕泦缂栬В鐮佺粺璁′俊鎭?      collectCodecStatistics(request);

      Integer processedCount = (Integer) request.getContextValue("codecProcessedCount");
      Boolean codecSuccess = (Boolean) request.getContextValue("codecSuccess");

      log.debug(
          "[{}] 閫忎紶缂栬В鐮佸鐞嗘垚鍔?- 璁惧: {}, 鎴愬姛: {}, 鐢熸垚璇锋眰: {}",
          getName(),
          request.getDeviceId(),
          codecSuccess,
          processedCount != null ? processedCount : 0);
    } else {
      log.warn("[{}] 閫忎紶缂栬В鐮佸鐞嗗け璐?- 璁惧: {}, 缁撴灉: {}", getName(), request.getDeviceId(), result);
    }
  }

  @Override
  public void onError(MQTTUPRequest request, Exception e) {
    log.error("[{}] 閫忎紶缂栬В鐮佸鐞嗗紓甯革紝璁惧: {}, 寮傚父: ", getName(), request.getDeviceId(), e);
    request.setError("閫忎紶缂栬В鐮佸鐞嗗け璐? " + e.getMessage());
  }

  @Override
  public int getPriority() {
    return 5; // 閫忎紶澶勭悊浼樺厛绾т腑绛?  }
}

