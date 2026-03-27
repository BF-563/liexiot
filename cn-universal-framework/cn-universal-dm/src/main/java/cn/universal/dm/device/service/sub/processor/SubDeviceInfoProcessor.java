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

import cn.universal.dm.device.service.AbstratIoTService;
import cn.universal.dm.device.service.impl.IoTDeviceShadowService;
import cn.universal.dm.device.service.sub.context.SubDeviceRequest;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.query.IoTDeviceQuery;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 瀛愯澶囦俊鎭鐞嗗櫒
 *
 * @version 2.0
 * @since 2025/10/20
 */
@Slf4j
@Component
public class SubDeviceInfoProcessor extends AbstratIoTService implements SubDeviceMessageProcessor {

  @Autowired private IoTDeviceShadowService ioTDeviceShadowService;

  @Override
  public String getName() {
    return "瀛愯澶囦俊鎭鐞嗗櫒";
  }

  @Override
  public String getDescription() {
    return "瀛愯澶囦俊鎭鐞嗗櫒,瑙ｆ瀽鍑鸿澶囧拰浜у搧鐨勪俊鎭?;
  }

  @Override
  public int getOrder() {
    return 1; // 缂栬В鐮佸鐞嗘槸绗竴姝?  }

  @Override
  public boolean supports(SubDeviceRequest request) {
    return request.getGwDeviceId() != null
        && request.getGwProductKey() != null
        && request.getSubDevice() != null
        && request.getDeviceId() != null
        && request.getProductKey() != null;
  }

  @Override
  public ProcessorResult process(SubDeviceRequest request) {
    try {
      log.debug(
          "[{}] 寮€濮嬪鐞嗗瓙璁惧淇℃伅锛岀綉鍏? {}, 瀛愯澶? {}",
          getName(),
          request.getGwDeviceId(),
          request.getDeviceId());
      IoTProduct ioTProduct = getProduct(request.getProductKey());
      IoTDeviceDTO ioTDeviceDTO =
          lifeCycleDevInstance(
              IoTDeviceQuery.builder()
                  .deviceId(request.getDeviceId())
                  .productKey(request.getProductKey())
                  .build());
      if (ioTProduct == null) {
        log.warn("[{}] 浜у搧涓嶅瓨鍦? {}", getName(), request.getProductKey());
        return ProcessorResult.ERROR;
      }
      if (ioTDeviceDTO == null) {
        log.warn("[{}] 璁惧涓嶅瓨鍦? {}", getName(), request.getProductKey());
        return ProcessorResult.ERROR;
      }
      request.setIoTProduct(ioTProduct);
      request.setIoTDeviceDTO(ioTDeviceDTO);
      return ProcessorResult.CONTINUE;
    } catch (Exception e) {
      log.error(
          "[{}] 瀛愯澶囦俊鎭鐞嗗櫒寮傚父锛岀綉鍏? {}, 瀛愯澶? {}, 寮傚父: ",
          getName(),
          request.getGwDeviceId(),
          request.getDeviceId(),
          e);
      return ProcessorResult.ERROR;
    }
  }

  @Override
  public boolean preCheck(SubDeviceRequest request) {
    return true;
  }

  @Override
  public void postProcess(SubDeviceRequest request, ProcessorResult result) {
    return;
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

