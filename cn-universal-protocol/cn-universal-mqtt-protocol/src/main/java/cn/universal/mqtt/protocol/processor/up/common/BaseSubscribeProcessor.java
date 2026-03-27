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

import cn.hutool.core.collection.CollUtil;
import cn.universal.common.constant.IoTConstant.MessageType;
import cn.universal.dm.device.service.AbstratIoTService;
import cn.universal.mqtt.protocol.entity.MQTTUPRequest;
import cn.universal.mqtt.protocol.processor.MqttMessageProcessor;
import cn.universal.persistence.base.BaseUPRequest;
import cn.universal.persistence.entity.IoTDeviceSubscribe;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

/**
 * 鍏叡璁㈤槄澶勭悊鍣ㄥ熀绫? *
 * <p>姝ラFIVE锛氫互鍙婁笂灞傚簲鐢ㄦ暟鎹闃呯殑鍥炲～
 *
 * <p>涓夌涓婚绫诲瀷鐨勫叕鍏卞鐞嗛€昏緫锛?- 鏌ヨ璁惧璁㈤槄閰嶇疆 - 鍥炲～璁㈤槄URL淇℃伅 - 鍑嗗鏁版嵁鎺ㄩ€侀厤缃? *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/20
 */
@Slf4j(topic = "mqtt")
public abstract class BaseSubscribeProcessor extends AbstratIoTService
    implements MqttMessageProcessor {

  @Override
  public String getName() {
    return "璁㈤槄澶勭悊鍣?" + getTopicType();
  }

  @Override
  public String getDescription() {
    return "澶勭悊" + getTopicType() + "涓婚鐨勬暟鎹闃呭洖濉?;
  }

  @Override
  public int getOrder() {
    return 500; // 璁㈤槄澶勭悊鏄浜旀
  }

  @Override
  public ProcessorResult process(MQTTUPRequest request) {
    try {
      log.debug("[{}] 寮€濮嬪鐞嗚闃呭洖濉紝璁惧: {}", getName(), request.getDeviceId());

      // 1. 鑾峰彇澶勭悊鍚庣殑璇锋眰鍒楄〃
      List<BaseUPRequest> requestList = request.getUpRequestList();
      if (CollUtil.isEmpty(requestList)) {
        log.debug("[{}] 璇锋眰鍒楄〃涓虹┖锛岃烦杩囪闃呭鐞?, getName());
        return ProcessorResult.CONTINUE;
      }

      // 2. 涓烘瘡涓姹傚洖濉闃呬俊鎭?      int processedCount = 0;
      for (BaseUPRequest upRequest : requestList) {
        if (processSubscribeForRequest(upRequest)) {
          processedCount++;
        }
      }

      // 3. 涓婚绫诲瀷鐗瑰畾鐨勮闃呭鐞?      if (!processTopicSpecificSubscribe(request)) {
        log.error("[{}] 涓婚鐗瑰畾璁㈤槄澶勭悊澶辫触", getName());
        return ProcessorResult.ERROR;
      }

      // 4. 鏇存柊澶勭悊缁熻
      request.setContextValue("subscribeProcessedCount", processedCount);
      request.setContextValue("subscribeProcessed", true);

      log.debug("[{}] 璁㈤槄澶勭悊瀹屾垚锛屽鐞嗘暟閲? {}", getName(), processedCount);
      return ProcessorResult.CONTINUE;

    } catch (Exception e) {
      log.error("[{}] 璁㈤槄澶勭悊寮傚父锛岃澶? {}, 寮傚父: ", getName(), request.getDeviceId(), e);
      return ProcessorResult.ERROR;
    }
  }

  @Override
  public boolean supports(MQTTUPRequest request) {
    // 鏀寔鏈夎澶囦俊鎭拰璇锋眰鍒楄〃鐨勬秷鎭?    return request.getIoTDeviceDTO() != null && CollUtil.isNotEmpty(request.getUpRequestList());
  }

  /** 涓哄崟涓姹傚鐞嗚闃呬俊鎭?*/
  protected boolean processSubscribeForRequest(BaseUPRequest upRequest) {
    try {
      if (upRequest == null) {
        return false;
      }

      String productKey = upRequest.getProductKey();
      String iotId = upRequest.getIotId();
      MessageType messageType = upRequest.getMessageType();

      // 鏌ヨ璁㈤槄閰嶇疆
      List<IoTDeviceSubscribe> subscribeList = querySubscribeUrl(productKey, iotId, messageType);

      if (CollUtil.isNotEmpty(subscribeList)) {
        upRequest.setDevSubscribe(subscribeList);

        log.debug(
            "[{}] 璁㈤槄淇℃伅鍥炲～鎴愬姛 - 浜у搧: {}, 璁惧: {}, 娑堟伅绫诲瀷: {}, 璁㈤槄鏁? {}",
            getName(),
            productKey,
            iotId,
            messageType,
            subscribeList.size());
        return true;
      } else {
        log.debug(
            "[{}] 鏃犺闃呴厤缃?- 浜у搧: {}, 璁惧: {}, 娑堟伅绫诲瀷: {}", getName(), productKey, iotId, messageType);
        return false;
      }

    } catch (Exception e) {
      log.error("[{}] 鍗曚釜璇锋眰璁㈤槄澶勭悊寮傚父: ", getName(), e);
      return false;
    }
  }

  /** 楠岃瘉璁㈤槄閰嶇疆 */
  protected boolean validateSubscribeConfig(List<IoTDeviceSubscribe> subscribeList) {
    if (CollUtil.isEmpty(subscribeList)) {
      return false;
    }

    for (IoTDeviceSubscribe subscribe : subscribeList) {
      if (subscribe == null) {
        log.warn("[{}] 鍙戠幇绌虹殑璁㈤槄閰嶇疆", getName());
        continue;
      }

      String subscribeUrl = subscribe.getUrl();
      if (subscribeUrl == null || subscribeUrl.trim().isEmpty()) {
        log.warn("[{}] 璁㈤槄URL涓虹┖: {}", getName(), subscribe);
        continue;
      }

      // 楠岃瘉URL鏍煎紡
      if (!isValidSubscribeUrl(subscribeUrl)) {
        log.warn("[{}] 璁㈤槄URL鏍煎紡鏃犳晥: {}", getName(), subscribeUrl);
        continue;
      }
    }

    return true;
  }

  /** 楠岃瘉璁㈤槄URL鏍煎紡 */
  protected boolean isValidSubscribeUrl(String url) {
    if (url == null || url.trim().isEmpty()) {
      return false;
    }

    // 绠€鍗曠殑URL鏍煎紡楠岃瘉
    return url.startsWith("http://")
        || url.startsWith("https://")
        || url.startsWith("mqtt://")
        || url.startsWith("tcp://");
  }

  /** 缁熻璁㈤槄淇℃伅 */
  protected void collectSubscribeStatistics(MQTTUPRequest request) {
    try {
      List<BaseUPRequest> requestList = request.getUpRequestList();
      if (CollUtil.isEmpty(requestList)) {
        return;
      }

      int totalSubscribes = 0;
      int activeSubscribes = 0;

      for (BaseUPRequest upRequest : requestList) {
        Object subscribeObj = upRequest.getDevSubscribe();
        if (subscribeObj instanceof List) {
          @SuppressWarnings("unchecked")
          List<IoTDeviceSubscribe> subscribeList = (List<IoTDeviceSubscribe>) subscribeObj;
          if (CollUtil.isNotEmpty(subscribeList)) {
            totalSubscribes += subscribeList.size();

            // 缁熻娲昏穬璁㈤槄
            long active =
                subscribeList.stream()
                    .filter(sub -> sub.getEnabled() != null && sub.getEnabled())
                    .count();
            activeSubscribes += active;
          }
        }

        request.setContextValue("totalSubscribes", totalSubscribes);
        request.setContextValue("activeSubscribes", activeSubscribes);

        log.debug("[{}] 璁㈤槄缁熻 - 鎬绘暟: {}, 娲昏穬: {}", getName(), totalSubscribes, activeSubscribes);
      }
    } catch (Exception e) {
      log.warn("[{}] 璁㈤槄缁熻寮傚父: ", getName(), e);
    }
  }

  // ==================== 鎶借薄鏂规硶锛岀敱瀛愮被瀹炵幇 ====================

  /** 鑾峰彇涓婚绫诲瀷鍚嶇О */
  protected abstract String getTopicType();

  /** 澶勭悊涓婚绫诲瀷鐗瑰畾鐨勮闃呴€昏緫 */
  protected abstract boolean processTopicSpecificSubscribe(MQTTUPRequest request);

  // ==================== 鐢熷懡鍛ㄦ湡鏂规硶 ====================

  @Override
  public boolean preCheck(MQTTUPRequest request) {
    // 妫€鏌ュ繀瑕佺殑鏁版嵁
    return request.getIoTDeviceDTO() != null;
  }

  @Override
  public void postProcess(MQTTUPRequest request, ProcessorResult result) {
    if (result == ProcessorResult.CONTINUE) {
      // 鏀堕泦璁㈤槄缁熻淇℃伅
      collectSubscribeStatistics(request);

      Integer processedCount = (Integer) request.getContextValue("subscribeProcessedCount");
      log.debug(
          "[{}] 璁㈤槄澶勭悊鎴愬姛 - 璁惧: {}, 澶勭悊鏁伴噺: {}",
          getName(),
          request.getDeviceId(),
          processedCount != null ? processedCount : 0);
    } else {
      log.warn("[{}] 璁㈤槄澶勭悊澶辫触 - 璁惧: {}, 缁撴灉: {}", getName(), request.getDeviceId(), result);
    }
  }

  @Override
  public void onError(MQTTUPRequest request, Exception e) {
    log.error("[{}] 璁㈤槄澶勭悊寮傚父锛岃澶? {}, 寮傚父: ", getName(), request.getDeviceId(), e);
    request.setError("璁㈤槄澶勭悊澶辫触: " + e.getMessage());
  }
}

