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

package cn.universal.dm.device.service.sub.processor;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.dm.device.service.AbstratIoTService;
import cn.universal.dm.device.service.impl.IoTDeviceShadowService;
import cn.universal.dm.device.service.sub.context.SubDeviceRequest;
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
 * 瀛愯澶囩紪瑙ｇ爜澶勭悊鍣? *
 * <p>瀵瑰簲姝ラTHREE锛氬瓙璁惧鏁版嵁缂栬В鐮侊紝纭繚娑堟伅鑳借鐗╂ā鍨嬫纭瘑鍒? *
 * <p>瀛愯澶囩紪瑙ｇ爜鐗圭偣锛?- 璋冪敤瀛愯澶囦骇鍝侀厤缃殑缂栬В鐮佸櫒 - 灏嗗師濮嬫暟鎹浆鎹负鏍囧噯鐨勭墿妯″瀷鏍煎紡 - 鍏煎鎶ユ枃鎸夌収鏈钩鍙版牸寮忕殑澶勭悊 - 鏀寔澶氱鏁版嵁鏍煎紡鐨勮В鐮? *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/20
 */
@Slf4j
@Component
public class SubDeviceCodecProcessor extends AbstratIoTService
    implements SubDeviceMessageProcessor {

  @Autowired private IoTDeviceShadowService ioTDeviceShadowService;

  @Override
  public String getName() {
    return "瀛愯澶囩紪瑙ｇ爜澶勭悊鍣?;
  }

  @Override
  public String getDescription() {
    return "瀛愯澶囩紪瑙ｇ爜澶勭悊鍣?- 澶勭悊瀛愯澶囨暟鎹殑缂栬В鐮?;
  }

  @Override
  public int getOrder() {
    return 300; // 缂栬В鐮佸鐞嗘槸绗笁姝?  }

  @Override
  public boolean supports(SubDeviceRequest request) {
    if (request.getIoTDeviceDTO() == null || request.getIoTProduct() == null) {
      return false;
    }
    return request.getGwDeviceId() != null
        && request.getGwProductKey() != null
        && request.getSubDevice() != null;
  }

  @Override
  public ProcessorResult process(SubDeviceRequest request) {
    try {
      log.debug(
          "[{}] 寮€濮嬪鐞嗗瓙璁惧缂栬В鐮侊紝缃戝叧: {}, 瀛愯澶? {}",
          getName(),
          request.getGwDeviceId(),
          request.getDeviceId());

      // 1. 灏濊瘯瀛愯澶囦骇鍝佺紪瑙ｇ爜鍣ㄨВ鐮?      List<BaseUPRequest> upRequestList = trySubDeviceProductCodec(request);

      // 2. 濡傛灉缂栬В鐮佸櫒瑙ｇ爜澶辫触锛屽皾璇曞钩鍙版牸寮忓吋瀹?      if (CollUtil.isEmpty(upRequestList)) {
        upRequestList = tryPlatformFormat(request);
      }

      // 4. 璁剧疆瑙ｇ爜缁撴灉
      request.setUpRequestList(upRequestList);

      request.setContextValue("codecProcessedCount", upRequestList.size());
      request.setContextValue("codecProcessed", true);
      request.setStage(SubDeviceRequest.ProcessingStage.DECODED);

      log.debug("[{}] 瀛愯澶囩紪瑙ｇ爜澶勭悊鍣ㄥ畬鎴愶紝鐢熸垚璇锋眰鏁伴噺: {}", getName(), upRequestList.size());
      return ProcessorResult.CONTINUE;
    } catch (Exception e) {
      log.error(
          "[{}] 瀛愯澶囩紪瑙ｇ爜澶勭悊鍣ㄥ紓甯革紝缃戝叧: {}, 瀛愯澶? {}, 寮傚父: ",
          getName(),
          request.getGwDeviceId(),
          request.getDeviceId(),
          e);
      return ProcessorResult.ERROR;
    }
  }

  /** 灏濊瘯浣跨敤瀛愯澶囦骇鍝佺紪瑙ｇ爜鍣ㄨВ鐮?*/
  private List<BaseUPRequest> trySubDeviceProductCodec(SubDeviceRequest request) {
    try {
      String subDeviceId = request.getDeviceId();
      String payload = request.getPayload();
      IoTProduct ioTProduct = request.getIoTProduct();

      if (StringUtils.isNotEmpty(ioTProduct.getConfiguration())) {
        JSONObject jsonObject = JSONUtil.parseObj(ioTProduct.getConfiguration());
        // 涓婅鎶ユ枃鏄惁闇€瑕侀檮鍔犲奖瀛?        Boolean requireUpShadow = jsonObject.getBool("requireUpShadow", false);
        if (requireUpShadow) {
          JSONObject shadowObj =
              ioTDeviceShadowService.getDeviceShadowObj(request.getProductKey(), subDeviceId);
          if (ObjectUtil.isNotNull(shadowObj)) {
            request.setShadow(shadowObj);
            request.setCodecContextValue("shadow", shadowObj);
            request.setCodecContextValue("productConfig", jsonObject);
          }
        }
      }
      log.debug(
          "[{}] 灏濊瘯瀛愯澶囦骇鍝佺紪瑙ｇ爜鍣ㄨВ鐮?- 浜у搧: {}, 瀛愯澶? {}", getName(), request.getProductKey(), subDeviceId);

      // 璋冪敤瀛愯澶囦骇鍝佺紪瑙ｇ爜鍣?      List<SubDeviceRequest> decodedList =
          decode(
              request.getProductKey(), payload, request.getCodecContext(), SubDeviceRequest.class);

      if (CollUtil.isNotEmpty(decodedList)) {
        log.debug("[{}] 瀛愯澶囦骇鍝佺紪瑙ｇ爜鍣ㄨВ鐮佹垚鍔燂紝瑙ｇ爜鏁伴噺: {}", getName(), decodedList.size());
        List<BaseUPRequest> upRequestList = new ArrayList<>();
        for (SubDeviceRequest codecResult : decodedList) {
          BaseUPRequest upRequest = convertSubDeviceCodecResult(request, codecResult);
          if (upRequest != null) {
            upRequestList.add(upRequest);
          }
        }
        request.setContextValue("codecSuccess", true);
        request.setContextValue("codecType", "SUB_DEVICE_PRODUCT_CODEC");
        request.setStage(SubDeviceRequest.ProcessingStage.PROTOCOL_DECODED);
        return upRequestList;
      } else {
        log.debug("[{}] 瀛愯澶囦骇鍝佺紪瑙ｇ爜鍣ㄦ湭杩斿洖瑙ｇ爜缁撴灉", getName());
        request.setContextValue("codecSuccess", false);
        request.setStage(SubDeviceRequest.ProcessingStage.DECODED);
        JSONObject jsonObject = new JSONObject();
        if (JSONUtil.isTypeJSON(request.getPayload())) {
          jsonObject = JSONUtil.parseObj(request.getPayload());
        }
        return Stream.of(buildCodecNullBean(jsonObject, request)).collect(Collectors.toList());
      }

    } catch (Exception e) {
      log.warn("[{}] 瀛愯澶囦骇鍝佺紪瑙ｇ爜鍣ㄨВ鐮佸紓甯? ", getName(), e);
      request.setContextValue("codecSuccess", false);
      request.setContextValue("codecError", e.getMessage());
      return null;
    }
  }

  /** 灏濊瘯骞冲彴鏍煎紡鍏煎 */
  private List<BaseUPRequest> tryPlatformFormat(SubDeviceRequest request) {
    try {
      String messageContent = request.getPayload();

      log.debug("[{}] 灏濊瘯瀛愯澶囧钩鍙版牸寮忓吋瀹硅В鏋?, getName());

      // 瑙ｆ瀽payload
      JSONObject jsonObject = parseJsonPayload(messageContent);
      if (jsonObject == null || jsonObject.isEmpty()) {
        log.debug("[{}] 瀛愯澶囧钩鍙版牸寮忚В鏋愬け璐?, getName());
        return null;
      }

      // 鍒涘缓BaseUPRequest
      BaseUPRequest upRequest = buildPlatformFormatRequest(request, jsonObject);
      if (upRequest == null) {
        return null;
      }

      List<BaseUPRequest> upRequestList = new ArrayList<>();
      upRequestList.add(upRequest);

      log.debug("[{}] 瀛愯澶囧钩鍙版牸寮忓吋瀹硅В鏋愭垚鍔?, getName());
      request.setContextValue("codecSuccess", true);
      request.setContextValue("codecType", "SUB_DEVICE_PLATFORM_FORMAT");
      return upRequestList;

    } catch (Exception e) {
      log.warn("[{}] 瀛愯澶囧钩鍙版牸寮忓吋瀹硅В鏋愬紓甯? ", getName(), e);
      return null;
    }
  }

  /** 杞崲瀛愯澶囩紪瑙ｇ爜鍣ㄧ粨鏋?*/
  private BaseUPRequest convertSubDeviceCodecResult(
      SubDeviceRequest request, SubDeviceRequest codecResult) {
    try {
      if (codecResult == null) {
        return null;
      }
      IoTDeviceDTO deviceDTO = request.getIoTDeviceDTO();
      BaseUPRequest.BaseUPRequestBuilder<?, ?> builder = getBaseUPRequest(deviceDTO);

      // 鏋勫缓缂栬В鐮佺粨鏋?      JSONObject messageJson = parseJsonPayload(request.getPayload());
      buildCodecNotNullBean(messageJson, deviceDTO, codecResult, builder);

      BaseUPRequest upRequest = builder.build();

      log.debug("[{}] 瀛愯澶囩紪瑙ｇ爜鍣ㄧ粨鏋滆浆鎹㈡垚鍔?, getName());
      return upRequest;
    } catch (Exception e) {
      log.error("[{}] 瀛愯澶囩紪瑙ｇ爜鍣ㄧ粨鏋滆浆鎹㈠紓甯? ", getName(), e);
      return null;
    }
  }

  /** 鏋勫缓瀛愯澶囧钩鍙版牸寮忚姹?*/
  private BaseUPRequest buildPlatformFormatRequest(
      SubDeviceRequest request, JSONObject jsonObject) {
    try {
      BaseUPRequest upRequest = buildCodecNullBean(jsonObject, request);

      log.debug("[{}] 瀛愯澶囧钩鍙版牸寮忚姹傛瀯寤烘垚鍔?, getName());
      return upRequest;

    } catch (Exception e) {
      log.error("[{}] 瀛愯澶囧钩鍙版牸寮忚姹傛瀯寤哄紓甯? ", getName(), e);
      return null;
    }
  }

  /** 缁熻瀛愯澶囩紪瑙ｇ爜缁撴灉 */
  private void collectSubDeviceCodecStatistics(SubDeviceRequest request) {
    try {
      Boolean codecSuccess = (Boolean) request.getContextValue("codecSuccess");
      String codecType = (String) request.getContextValue("codecType");
      Integer processedCount = (Integer) request.getContextValue("codecProcessedCount");

      request.setContextValue(
          "codecStatistics",
          "鎴愬姛: " + codecSuccess + ", 绫诲瀷: " + codecType + ", 鏁伴噺: " + processedCount);

      log.debug(
          "[{}] 瀛愯澶囩紪瑙ｇ爜缁熻 - 鎴愬姛: {}, 绫诲瀷: {}, 鏁伴噺: {}",
          getName(),
          codecSuccess,
          codecType,
          processedCount != null ? processedCount : 0);

    } catch (Exception e) {
      log.warn("[{}] 瀛愯澶囩紪瑙ｇ爜缁熻寮傚父: ", getName(), e);
    }
  }

  @Override
  public boolean preCheck(SubDeviceRequest request) {
    return true;
  }

  @Override
  public void postProcess(SubDeviceRequest request, ProcessorResult result) {
    if (result == ProcessorResult.CONTINUE) {
      // 鏀堕泦缂栬В鐮佺粺璁′俊鎭?      collectSubDeviceCodecStatistics(request);

      Integer processedCount = (Integer) request.getContextValue("codecProcessedCount");
      Boolean codecSuccess = (Boolean) request.getContextValue("codecSuccess");

      log.debug(
          "[{}] 瀛愯澶囩紪瑙ｇ爜澶勭悊鎴愬姛 - 缃戝叧: {}, 瀛愯澶? {}, 鎴愬姛: {}, 鐢熸垚璇锋眰: {}",
          getName(),
          request.getGwDeviceId(),
          request.getDeviceId(),
          codecSuccess,
          processedCount != null ? processedCount : 0);
    } else {
      log.warn(
          "[{}] 瀛愯澶囩紪瑙ｇ爜澶勭悊澶辫触 - 缃戝叧: {}, 瀛愯澶? {}, 缁撴灉: {}",
          getName(),
          request.getGwDeviceId(),
          request.getDeviceId(),
          result);
    }
  }

  @Override
  public void onError(SubDeviceRequest request, Exception e) {
    log.error(
        "[{}] 瀛愯澶囩紪瑙ｇ爜澶勭悊寮傚父锛岀綉鍏? {}, 瀛愯澶? {}, 寮傚父: ",
        getName(),
        request.getGwDeviceId(),
        request.getDeviceId(),
        e);
    request.setErrorMessage("瀛愯澶囩紪瑙ｇ爜澶勭悊澶辫触: " + e.getMessage());
  }

  @Override
  public int getPriority() {
    return 5; // 瀛愯澶囩紪瑙ｇ爜澶勭悊浼樺厛绾т腑绛?  }

  @Override
  public boolean isRequired() {
    return true; // 缂栬В鐮佸鐞嗘槸蹇呴渶鐨?  }
}

