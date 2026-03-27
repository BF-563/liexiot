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
import cn.universal.dm.device.service.AbstratIoTService;
import cn.universal.dm.device.service.sub.context.SubDeviceRequest;
import cn.universal.persistence.base.BaseUPRequest;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 瀛愯澶囨棩蹇楀奖瀛愬鐞嗗櫒
 *
 * <p>瀛愯澶囨棩蹇楀拰鍏ュ簱
 *
 * <p>淇濆瓨瀛愯澶囨棩蹇楁暟鎹?- 鏇存柊瀛愯澶囧奖瀛愮姸鎬?- 澶勭悊瀛愯澶囨暟鎹寔涔呭寲
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/10/20
 */
@Slf4j
@Component
public class SubDeviceLogShadowProcessor extends AbstratIoTService
    implements SubDeviceMessageProcessor {

  @Override
  public String getName() {
    return "瀛愯澶囨棩蹇楀奖瀛愬鐞嗗櫒";
  }

  @Override
  public String getDescription() {
    return "瀛愯澶囨棩蹇楀奖瀛愬鐞嗗櫒 - 澶勭悊瀛愯澶囨棩蹇楄褰曞拰褰卞瓙鏇存柊";
  }

  @Override
  public int getOrder() {
    return 888; // 鏃ュ織褰卞瓙澶勭悊鏄鍏
  }

  @Override
  public ProcessorResult process(SubDeviceRequest request) {
    try {
      log.debug(
          "[{}] 寮€濮嬪鐞嗗瓙璁惧鏃ュ織鍜屽奖瀛愶紝缃戝叧: {}, 瀛愯澶? {}",
          getName(),
          request.getGwDeviceId(),
          request.getDeviceId());

      // 1. 鑾峰彇澶勭悊鍚庣殑璇锋眰鍒楄〃
      List<BaseUPRequest> requestList = request.getUpRequestList();
      if (CollUtil.isEmpty(requestList)) {
        log.debug("[{}] 瀛愯澶囪姹傚垪琛ㄤ负绌猴紝璺宠繃鏃ュ織褰卞瓙澶勭悊", getName());
        return ProcessorResult.CONTINUE;
      }

      // 2. 杩囨护闈炶皟璇曟秷鎭繘琛屽鐞?      int processedCount = 0;
      int shadowUpdatedCount = 0;

      for (BaseUPRequest upRequest : requestList) {
        if (upRequest != null && !upRequest.isDebug()) {
          // 淇濆瓨瀛愯澶囨棩蹇?          if (saveSubDeviceLog(upRequest, request)) {
            processedCount++;
          }

          // 鏇存柊瀛愯澶囧奖瀛?          if (updateSubDeviceShadow(upRequest, request)) {
            shadowUpdatedCount++;
          }

          // 瀛愯澶囦簨浠?          if (updateSubDeviceEventName(upRequest)) {}
        }
      }

      // 3. 瀛愯澶囩壒瀹氱殑鏃ュ織褰卞瓙澶勭悊
      if (!processSubDeviceSpecificLogShadow(request)) {
        log.error("[{}] 瀛愯澶囩壒瀹氭棩蹇楀奖瀛愬鐞嗗け璐?, getName());
        return ProcessorResult.ERROR;
      }

      // 4. 鏇存柊澶勭悊缁熻
      request.setContextValue("logProcessedCount", processedCount);
      request.setContextValue("shadowUpdatedCount", shadowUpdatedCount);
      request.setContextValue("logShadowProcessed", true);
      request.setStage(SubDeviceRequest.ProcessingStage.LOGGED);

      log.debug("[{}] 瀛愯澶囨棩蹇楀奖瀛愬鐞嗗畬鎴愶紝鏃ュ織: {}, 褰卞瓙: {}", getName(), processedCount, shadowUpdatedCount);
      return ProcessorResult.CONTINUE;

    } catch (Exception e) {
      log.error(
          "[{}] 瀛愯澶囨棩蹇楀奖瀛愬鐞嗗紓甯革紝缃戝叧: {}, 瀛愯澶? {}, 寮傚父: ",
          getName(),
          request.getGwDeviceId(),
          request.getDeviceId(),
          e);
      return ProcessorResult.ERROR;
    }
  }

  @Override
  public boolean supports(SubDeviceRequest request) {
    // 鏀寔鏈夎澶囦俊鎭拰璇锋眰鍒楄〃鐨勬秷鎭?    return request.getIoTDeviceDTO() != null
        && request.getIoTProduct() != null
        && CollUtil.isNotEmpty(request.getUpRequestList())
        && request.getSubDevice() != null;
  }

  protected boolean updateSubDeviceEventName(BaseUPRequest upRequest) {
    // 濡傛灉鏄簨浠讹紝鍒欏畬鍠勪簨浠跺悕绉?    if (cn.universal.common.constant.IoTConstant.MessageType.EVENT.equals(
        upRequest.getMessageType())) {
      cn.universal.core.metadata.DeviceMetadata deviceMetadata =
          iotProductDeviceService.getDeviceMetadata(upRequest.getProductKey());
      cn.universal.core.metadata.AbstractEventMetadata metadata =
          deviceMetadata.getEventOrNull(upRequest.getEvent());
      if (metadata != null) {
        upRequest.setEventName(metadata.getName());
      }
    }
    return true;
  }

  /** 淇濆瓨瀛愯澶囨棩蹇?*/
  protected boolean saveSubDeviceLog(BaseUPRequest upRequest, SubDeviceRequest subDeviceRequest) {
    try {
      if (upRequest == null) {
        return false;
      }

      // 璋冪敤IoT鏈嶅姟淇濆瓨璁惧鏃ュ織
      iIoTDeviceDataService.saveDeviceLog(
          upRequest, subDeviceRequest.getIoTDeviceDTO(), subDeviceRequest.getIoTProduct());

      log.debug(
          "[{}] 瀛愯澶囨棩蹇椾繚瀛樻垚鍔?- 浜у搧: {}, 璁惧: {}, 娑堟伅绫诲瀷: {}",
          getName(),
          upRequest.getProductKey(),
          upRequest.getIotId(),
          upRequest.getMessageType());
      return true;

    } catch (Exception e) {
      log.error(
          "[{}] 瀛愯澶囨棩蹇椾繚瀛樺紓甯?- 浜у搧: {}, 璁惧: {}, 寮傚父: ",
          getName(),
          upRequest.getProductKey(),
          upRequest.getIotId(),
          e);
      return false;
    }
  }

  /** 鏇存柊瀛愯澶囧奖瀛?*/
  protected boolean updateSubDeviceShadow(
      BaseUPRequest upRequest, SubDeviceRequest subDeviceRequest) {
    try {
      if (upRequest == null) {
        return false;
      }

      // 璋冪敤褰卞瓙鏈嶅姟鏇存柊璁惧褰卞瓙
      iotDeviceShadowService.doShadow(upRequest, subDeviceRequest.getIoTDeviceDTO());

      log.debug(
          "[{}] 瀛愯澶囧奖瀛愭洿鏂版垚鍔?- 浜у搧: {}, 璁惧: {}",
          getName(),
          upRequest.getProductKey(),
          upRequest.getIotId());
      return true;

    } catch (Exception e) {
      log.error(
          "[{}] 瀛愯澶囧奖瀛愭洿鏂板紓甯?- 浜у搧: {}, 璁惧: {}, 寮傚父: ",
          getName(),
          upRequest.getProductKey(),
          upRequest.getIotId(),
          e);
      return false;
    }
  }

  /** 楠岃瘉瀛愯澶囨棩蹇楁暟鎹?*/
  protected boolean validateSubDeviceLogData(BaseUPRequest upRequest) {
    if (upRequest == null) {
      return false;
    }

    // 妫€鏌ュ繀瑕佸瓧娈?    if (upRequest.getProductKey() == null || upRequest.getIotId() == null) {
      log.warn(
          "[{}] 瀛愯澶囨棩蹇楁暟鎹己灏戝繀瑕佸瓧娈?- 浜у搧: {}, 璁惧: {}",
          getName(),
          upRequest.getProductKey(),
          upRequest.getIotId());
      return false;
    }

    return true;
  }

  /** 瀛愯澶囩壒瀹氱殑鏃ュ織褰卞瓙澶勭悊 */
  protected boolean processSubDeviceSpecificLogShadow(SubDeviceRequest request) {
    try {
      // 瀛愯澶囩壒瀹氱殑澶勭悊閫昏緫
      log.debug("[{}] 鎵ц瀛愯澶囩壒瀹氱殑鏃ュ織褰卞瓙澶勭悊", getName());

      // 鍙互鍦ㄨ繖閲屾坊鍔犲瓙璁惧鐗规湁鐨勫鐞嗛€昏緫
      // 渚嬪锛氬瓙璁惧鐘舵€佸悓姝ャ€佺綉鍏冲叧绯绘洿鏂扮瓑

      return true;
    } catch (Exception e) {
      log.error("[{}] 瀛愯澶囩壒瀹氭棩蹇楀奖瀛愬鐞嗗紓甯? ", getName(), e);
      return false;
    }
  }

  @Override
  public boolean preCheck(SubDeviceRequest request) {
    // 妫€鏌ュ繀瑕佺殑鏁版嵁
      return true;
  }

  @Override
  public void postProcess(SubDeviceRequest request, ProcessorResult result) {
    if (result == ProcessorResult.CONTINUE) {
      Integer processedCount = (Integer) request.getContextValue("logProcessedCount");
      Integer shadowUpdatedCount = (Integer) request.getContextValue("shadowUpdatedCount");

      log.debug(
          "[{}] 瀛愯澶囨棩蹇楀奖瀛愬鐞嗘垚鍔?- 缃戝叧: {}, 瀛愯澶? {}, 鏃ュ織: {}, 褰卞瓙: {}",
          getName(),
          request.getGwDeviceId(),
          request.getDeviceId(),
          processedCount != null ? processedCount : 0,
          shadowUpdatedCount != null ? shadowUpdatedCount : 0);
    } else {
      log.warn(
          "[{}] 瀛愯澶囨棩蹇楀奖瀛愬鐞嗗け璐?- 缃戝叧: {}, 瀛愯澶? {}, 缁撴灉: {}",
          getName(),
          request.getGwDeviceId(),
          request.getDeviceId(),
          result);
    }
  }

  @Override
  public void onError(SubDeviceRequest request, Exception e) {
    log.error(
        "[{}] 瀛愯澶囨棩蹇楀奖瀛愬鐞嗗紓甯革紝缃戝叧: {}, 瀛愯澶? {}, 寮傚父: ",
        getName(),
        request.getGwDeviceId(),
        request.getDeviceId(),
        e);
    request.setErrorMessage("瀛愯澶囨棩蹇楀奖瀛愬鐞嗗け璐? " + e.getMessage());
  }

  @Override
  public int getPriority() {
    return 10; // 鏃ュ織褰卞瓙澶勭悊浼樺厛绾ц緝浣?  }

  @Override
  public boolean isRequired() {
    return false; // 鏃ュ織褰卞瓙澶勭悊涓嶆槸蹇呴渶鐨勶紝澶辫触涓嶅奖鍝嶄富娴佺▼
  }
}

