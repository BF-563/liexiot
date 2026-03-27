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

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant;
import cn.universal.core.message.UPRequest;
import cn.universal.dm.device.service.AbstratIoTService;
import cn.universal.mqtt.protocol.config.MqttConstant;
import cn.universal.mqtt.protocol.config.MqttConstant.TopicCategory;
import cn.universal.mqtt.protocol.entity.MQTTUPRequest;
import cn.universal.mqtt.protocol.processor.MqttMessageProcessor;
import cn.universal.mqtt.protocol.third.ThirdMQTTServerManager;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.query.IoTDeviceQuery;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 绗笁鏂硅嚜瀹氫箟MQTT璁惧淇℃伅澶勭悊鍣? *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/11/26
 */
@Slf4j(topic = "mqtt")
@Component
public class ThirdMQTTDeviceInfoProcessor extends AbstratIoTService
    implements MqttMessageProcessor {

  @Autowired private ThirdMQTTServerManager thirdMQTTServerManager;

  @Override
  public String getName() {
    return "绗笁鏂硅嚜瀹氫箟MQTT璁惧瑙ｆ瀽";
  }

  @Override
  public String getDescription() {
    return "閽堝鏃犳硶淇敼鐨勪富棰樺仛閫傞厤";
  }

  @Override
  public int getOrder() {
    return 50; // 绗笁鏂归€忎紶璁惧
  }

  @Override
  public boolean supports(MQTTUPRequest request) {
    if (request.getUpTopic() == null || request.getPayload() == null || request.isSysMQTTBroker()) {
      return false;
    }
    return true;
  }

  @Override
  public ProcessorResult process(MQTTUPRequest request) {
    try {
      log.debug("[{}] 寮€濮嬪鐞嗭紝璁惧topic: {}", getName(), request.getUpTopic());

      // 0. 璁剧疆涓婚鍒嗙被锛堝湪鍥炲～浜у搧淇℃伅涔嬪墠锛屽洜涓洪渶瑕乶etworkUnionId锛?      if (!setTopicCategory(request)) {
        log.error("[{}] 璁剧疆涓婚鍒嗙被澶辫触", getName());
        return ProcessorResult.ERROR;
      }

      // 1. 鏌ヨ鍜屽洖濉骇鍝佷俊鎭?      if (!fillProductInfo(request)) {
        log.error("[{}] 浜у搧淇℃伅鍥炲～澶辫触", getName());
        return ProcessorResult.ERROR;
      }
      // 鎵ц棰勮В鐮佽幏鍙栬澶嘔D
      UPRequest upRequest =
          preDecode(request.getProductKey(), request.getPayload(), request.getUpTopic());
      log.info("[{}] 寮€濮媎eviceId璇嗗埆,鎵ц[preDecode],杩斿洖={}", getName(), JSONUtil.toJsonStr(upRequest));
      // 濡傛灉寮€鍚簡涓诲姩娉ㄥ唽锛屼絾鏄病鏈夊啓缂栬В鐮佹垨鑰呰繑鍥炰负null锛岄偅涔堟妸娑堟伅涓㈢粰璁惧榛樿璁惧Id,渚夸簬璋冭瘯
      if (upRequest == null && upRequest.isAllowInsert()) {
        upRequest.setDeviceId(IoTConstant.LIEXIOT_DEBUG_DEVICE_ID);
      }
      if (upRequest == null || StrUtil.isBlank(upRequest.getDeviceId())) {
        log.info("[{}] deviceId preDecode 缂栬В鐮佷笉瀛樺湪锛屾殏鍋滆В鏋?, getName());
        return ProcessorResult.STOP;
      }
      request.setDeviceId(upRequest.getDeviceId());
      // 3. 鏌ヨ鍜屽洖濉澶囦俊鎭?      if (!fillDeviceInfo(request)) {
        log.error("[{}] 璁惧淇℃伅鍥炲～澶辫触", getName());
        return ProcessorResult.ERROR;
      }

      // 4. 瑙ｇ爜payload
      if (!decodePayload(request)) {
        log.error("[{}] 娑堟伅瑙ｇ爜澶辫触", getName());
        return ProcessorResult.ERROR;
      }
      return ProcessorResult.CONTINUE;
    } catch (Exception e) {
      log.error("[{}] 閫忎紶缂栬В鐮佸鐞嗗紓甯革紝璁惧: {}, 寮傚父: ", getName(), request.getDeviceId(), e);
      return ProcessorResult.ERROR;
    }
  }

  /** 璁剧疆涓婚鍒嗙被锛堢墿妯″瀷/閫忎紶锛?*/
  private boolean setTopicCategory(MQTTUPRequest request) {
    try {
      String productKey = request.getProductKey();

      if (StrUtil.isBlank(productKey)) {
        log.debug("[{}] 鏃犳硶璁剧疆涓婚鍒嗙被锛歱roductKey涓虹┖", getName());
        return false;
      }

      // 鐩存帴浠庣紦瀛樹腑鑾峰彇涓婚鍒嗙被锛堟€ц兘浼樺寲锛氶伩鍏嶆瘡娆¤В鏋愰厤缃級
      MqttConstant.TopicCategory topicCategory =
          thirdMQTTServerManager.getTopicCategoryByProductKey(productKey);

      if (topicCategory != null) {
        request.setContextValue("topicCategory", topicCategory);
        request.setTopicCategory(topicCategory);
        log.debug("[{}] 璁剧疆涓婚鍒嗙被: productKey={}, category={}", getName(), productKey, topicCategory);
        return true;
      } else {
        log.debug("[{}] 鏈壘鍒皃roductKey鐨勪富棰樺垎绫荤紦瀛? productKey={}", getName(), productKey);
      }
    } catch (Exception e) {
      log.warn("[{}] 璁剧疆涓婚鍒嗙被寮傚父: ", getName(), e);
    }
    return false;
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
    if (StrUtil.isBlank(request.getProductKey()) && StrUtil.isBlank(request.getProductKey())) {
      log.warn(
          "[{}] 鏌ヨ璁惧澶辫触锛孭roductKey鎴杁eviceId涓虹┖锛宒eviceId={},ProductKey={}",
          request.getDeviceId(),
          request.getProductKey());
      return false;
    }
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
      if (TopicCategory.THING_MODEL.equals(request.getTopicCategory())) {
        request.setContextValue("topicCategory", request.getTopicCategory());
        JSONObject messageJson = JSONUtil.parseObj(request.getPayload());
        request.setContextValue("messageJson", messageJson);
      }
      return true;
    } catch (Exception e) {
      log.error("[{}] 娑堟伅瑙ｇ爜寮傚父: ", getName(), e);
      return false;
    }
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
    return !request.isSysMQTTBroker();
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
    return 1; // 浼樺厛绾ф瀬楂?  }
}

