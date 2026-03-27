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
import cn.universal.core.metadata.AbstractEventMetadata;
import cn.universal.core.metadata.DeviceMetadata;
import cn.universal.dm.device.service.AbstratIoTService;
import cn.universal.mqtt.protocol.entity.MQTTUPRequest;
import cn.universal.mqtt.protocol.processor.MqttMessageProcessor;
import cn.universal.persistence.base.BaseUPRequest;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

/**
 * 鍏叡鏃ュ織鍜屽奖瀛愬鐞嗗櫒鍩虹被
 *
 * <p>姝ラSIX锛氭棩蹇楁竻鏅板拰鍏ュ簱
 *
 * <p>涓夌涓婚绫诲瀷鐨勫叕鍏卞鐞嗛€昏緫锛?- 淇濆瓨璁惧鏃ュ織鏁版嵁 - 鏇存柊璁惧褰卞瓙鐘舵€?- 澶勭悊璁惧鏁版嵁鎸佷箙鍖? *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/20
 */
@Slf4j(topic = "mqtt")
public abstract class BaseLogShadowProcessor extends AbstratIoTService
    implements MqttMessageProcessor {

  @Override
  public String getName() {
    return "鏃ュ織褰卞瓙澶勭悊鍣?" + getTopicType();
  }

  @Override
  public String getDescription() {
    return "澶勭悊" + getTopicType() + "涓婚鐨勬棩蹇楄褰曞拰褰卞瓙鏇存柊";
  }

  @Override
  public int getOrder() {
    return 9999; // 鏃ュ織褰卞瓙澶勭悊鏄鍏
  }

  @Override
  public ProcessorResult process(MQTTUPRequest request) {
    try {
      log.debug("[{}] 寮€濮嬪鐞嗘棩蹇楀拰褰卞瓙锛岃澶? {}", getName(), request.getDeviceId());

      // 1. 鑾峰彇澶勭悊鍚庣殑璇锋眰鍒楄〃
      List<BaseUPRequest> requestList = request.getUpRequestList();
      if (CollUtil.isEmpty(requestList)) {
        log.debug("[{}] 璇锋眰鍒楄〃涓虹┖锛岃烦杩囨棩蹇楀奖瀛愬鐞?, getName());
        return ProcessorResult.CONTINUE;
      }

      // 2. 杩囨护闈炶皟璇曟秷鎭繘琛屽鐞?      int processedCount = 0;
      int shadowUpdatedCount = 0;

      for (BaseUPRequest upRequest : requestList) {
        if (upRequest != null && !upRequest.isDebug()) {
          // 淇濆瓨璁惧鏃ュ織
          if (saveDeviceLog(upRequest, request)) {
            processedCount++;
          }

          // 鏇存柊璁惧褰卞瓙
          if (updateDeviceShadow(upRequest, request)) {
            shadowUpdatedCount++;
          }
          // 璁惧浜嬩欢
          if (updateEventName(upRequest)) {}
        }
      }

      // 3. 涓婚绫诲瀷鐗瑰畾鐨勬棩蹇楀奖瀛愬鐞?      if (!processTopicSpecificLogShadow(request)) {
        log.error("[{}] 涓婚鐗瑰畾鏃ュ織褰卞瓙澶勭悊澶辫触", getName());
        return ProcessorResult.ERROR;
      }

      // 4. 鏇存柊澶勭悊缁熻
      request.setContextValue("logProcessedCount", processedCount);
      request.setContextValue("shadowUpdatedCount", shadowUpdatedCount);
      request.setContextValue("logShadowProcessed", true);

      log.debug("[{}] 鏃ュ織褰卞瓙澶勭悊瀹屾垚锛屾棩蹇? {}, 褰卞瓙: {}", getName(), processedCount, shadowUpdatedCount);
      return ProcessorResult.CONTINUE;

    } catch (Exception e) {
      log.error("[{}] 鏃ュ織褰卞瓙澶勭悊寮傚父锛岃澶? {}, 寮傚父: ", getName(), request.getDeviceId(), e);
      return ProcessorResult.ERROR;
    }
  }

  @Override
  public boolean supports(MQTTUPRequest request) {
    // 鏀寔鏈夎澶囦俊鎭拰璇锋眰鍒楄〃鐨勬秷鎭?    return request.getIoTDeviceDTO() != null
        && request.getIoTProduct() != null
        && CollUtil.isNotEmpty(request.getUpRequestList());
  }

  protected boolean updateEventName(BaseUPRequest upRequest) {
    // 濡傛灉鏄簨浠讹紝鍒欏畬鍠勪簨浠跺悕绉?    if (MessageType.EVENT.equals(upRequest.getMessageType())) {
      DeviceMetadata deviceMetadata =
          iotProductDeviceService.getDeviceMetadata(upRequest.getProductKey());
      AbstractEventMetadata metadata = deviceMetadata.getEventOrNull(upRequest.getEvent());
      if (metadata != null) {
        upRequest.setEventName(metadata.getName());
      }
    }
    return true;
  }

  /** 淇濆瓨璁惧鏃ュ織 */
  protected boolean saveDeviceLog(BaseUPRequest upRequest, MQTTUPRequest mqttRequest) {
    try {
      if (upRequest == null) {
        return false;
      }

      // 璋冪敤IoT鏈嶅姟淇濆瓨璁惧鏃ュ織
      iIoTDeviceDataService.saveDeviceLog(
          upRequest, mqttRequest.getIoTDeviceDTO(), mqttRequest.getIoTProduct());

      log.debug(
          "[{}] 璁惧鏃ュ織淇濆瓨鎴愬姛 - 浜у搧: {}, 璁惧: {}, 娑堟伅绫诲瀷: {}",
          getName(),
          upRequest.getProductKey(),
          upRequest.getIotId(),
          upRequest.getMessageType());
      return true;

    } catch (Exception e) {
      log.error(
          "[{}] 璁惧鏃ュ織淇濆瓨寮傚父 - 浜у搧: {}, 璁惧: {}, 寮傚父: ",
          getName(),
          upRequest.getProductKey(),
          upRequest.getIotId(),
          e);
      return false;
    }
  }

  /** 鏇存柊璁惧褰卞瓙 */
  protected boolean updateDeviceShadow(BaseUPRequest upRequest, MQTTUPRequest mqttRequest) {
    try {
      if (upRequest == null) {
        return false;
      }

      // 璋冪敤褰卞瓙鏈嶅姟鏇存柊璁惧褰卞瓙
      iotDeviceShadowService.doShadow(upRequest, mqttRequest.getIoTDeviceDTO());

      log.debug(
          "[{}] 璁惧褰卞瓙鏇存柊鎴愬姛 - 浜у搧: {}, 璁惧: {}",
          getName(),
          upRequest.getProductKey(),
          upRequest.getIotId());
      return true;

    } catch (Exception e) {
      log.error(
          "[{}] 璁惧褰卞瓙鏇存柊寮傚父 - 浜у搧: {}, 璁惧: {}, 寮傚父: ",
          getName(),
          upRequest.getProductKey(),
          upRequest.getIotId(),
          e);
      return false;
    }
  }

  /** 楠岃瘉鏃ュ織鏁版嵁 */
  protected boolean validateLogData(BaseUPRequest upRequest) {
    if (upRequest == null) {
      return false;
    }

    // 妫€鏌ュ繀瑕佸瓧娈?    if (upRequest.getProductKey() == null || upRequest.getIotId() == null) {
      log.warn(
          "[{}] 鏃ュ織鏁版嵁缂哄皯蹇呰瀛楁 - 浜у搧: {}, 璁惧: {}",
          getName(),
          upRequest.getProductKey(),
          upRequest.getIotId());
      return false;
    }

    // 妫€鏌ユ暟鎹畬鏁存€?    if (upRequest.getMessageType() == null) {
      log.warn("[{}] 鏃ュ織鏁版嵁缂哄皯娑堟伅绫诲瀷", getName());
      return false;
    }

    return true;
  }

  /** 鏀堕泦鏃ュ織缁熻淇℃伅 */
  protected void collectLogStatistics(MQTTUPRequest request) {
    try {
      List<BaseUPRequest> requestList = request.getUpRequestList();
      if (CollUtil.isEmpty(requestList)) {
        return;
      }

      int totalRequests = requestList.size();
      long debugRequests = requestList.stream().filter(req -> req != null && req.isDebug()).count();
      int normalRequests = totalRequests - (int) debugRequests;

      request.setContextValue("totalLogRequests", totalRequests);
      request.setContextValue("debugLogRequests", (int) debugRequests);
      request.setContextValue("normalLogRequests", normalRequests);

      log.debug(
          "[{}] 鏃ュ織缁熻 - 鎬绘暟: {}, 璋冭瘯: {}, 鏅€? {}",
          getName(),
          totalRequests,
          debugRequests,
          normalRequests);

    } catch (Exception e) {
      log.warn("[{}] 鏃ュ織缁熻寮傚父: ", getName(), e);
    }
  }

  /** 妫€鏌ユ暟鎹晱鎰熸€?*/
  protected boolean isSensitiveData(BaseUPRequest upRequest) {
    if (upRequest == null) {
      return false;
    }

    // 妫€鏌ユ槸鍚﹀寘鍚晱鎰熶俊鎭紙瀵嗙爜銆佸瘑閽ョ瓑锛?    String content = upRequest.toString().toLowerCase();
    return content.contains("password")
        || content.contains("secret")
        || content.contains("key")
        || content.contains("token");
  }

  /** 娓呯悊鏁忔劅鏁版嵁 */
  protected void sanitizeSensitiveData(BaseUPRequest upRequest) {
    if (isSensitiveData(upRequest)) {
      log.debug("[{}] 妫€娴嬪埌鏁忔劅鏁版嵁锛岃繘琛岃劚鏁忓鐞?, getName());
      // 杩欓噷鍙互瀹炵幇鍏蜂綋鐨勮劚鏁忛€昏緫
      // 渚嬪锛氭浛鎹㈡晱鎰熷瓧娈点€佸姞瀵嗗瓨鍌ㄧ瓑
    }
  }

  // ==================== 鎶借薄鏂规硶锛岀敱瀛愮被瀹炵幇 ====================

  /** 鑾峰彇涓婚绫诲瀷鍚嶇О */
  protected abstract String getTopicType();

  /** 澶勭悊涓婚绫诲瀷鐗瑰畾鐨勬棩蹇楀奖瀛愰€昏緫 */
  protected abstract boolean processTopicSpecificLogShadow(MQTTUPRequest request);

  // ==================== 鐢熷懡鍛ㄦ湡鏂规硶 ====================

  @Override
  public boolean preCheck(MQTTUPRequest request) {
    // 妫€鏌ュ繀瑕佺殑鏁版嵁
    return request.getIoTDeviceDTO() != null && request.getIoTProduct() != null;
  }

  @Override
  public void postProcess(MQTTUPRequest request, ProcessorResult result) {
    if (result == ProcessorResult.CONTINUE) {
      // 鏀堕泦鏃ュ織缁熻淇℃伅
      collectLogStatistics(request);

      Integer logCount = (Integer) request.getContextValue("logProcessedCount");
      Integer shadowCount = (Integer) request.getContextValue("shadowUpdatedCount");

      log.debug(
          "[{}] 鏃ュ織褰卞瓙澶勭悊鎴愬姛 - 璁惧: {}, 鏃ュ織: {}, 褰卞瓙: {}",
          getName(),
          request.getDeviceId(),
          logCount != null ? logCount : 0,
          shadowCount != null ? shadowCount : 0);
    } else {
      log.warn("[{}] 鏃ュ織褰卞瓙澶勭悊澶辫触 - 璁惧: {}, 缁撴灉: {}", getName(), request.getDeviceId(), result);
    }
  }

  @Override
  public void onError(MQTTUPRequest request, Exception e) {
    log.error("[{}] 鏃ュ織褰卞瓙澶勭悊寮傚父锛岃澶? {}, 寮傚父: ", getName(), request.getDeviceId(), e);
    request.setError("鏃ュ織褰卞瓙澶勭悊澶辫触: " + e.getMessage());
  }
}

