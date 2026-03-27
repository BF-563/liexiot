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

package cn.universal.dm.device.service.processor;

import cn.universal.core.message.DownRequest;
import cn.universal.persistence.base.IoTDevicePostProcessor;
import cn.universal.persistence.dto.IoTDeviceDTO;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 璁惧鍚庣疆澶勭悊鍣ㄧ鐞嗗櫒
 *
 * <p>璐熻矗绠＄悊鍜屾墽琛屾墍鏈夎澶囧悗缃鐞嗗櫒
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@Component
@Slf4j
public class DevicePostProcessorManager {

  @Autowired private List<IoTDevicePostProcessor> postProcessors;

  /**
   * 鎵ц璁惧鍚庣疆澶勭悊
   *
   * @param operation 鎿嶄綔绫诲瀷
   * @param deviceDTO 璁惧淇℃伅
   * @param downRequest 涓嬭璇锋眰锛堝彲鑳戒负null锛?   */
  public void executePostProcessors(
      IoTDevicePostProcessor.Operation operation, IoTDeviceDTO deviceDTO, DownRequest downRequest) {
    if (deviceDTO == null) {
      log.warn("璁惧淇℃伅涓虹┖锛岃烦杩囧悗缃鐞? operation={}", operation);
      return;
    }

    // 鑾峰彇鏀寔璇ユ搷浣滅被鍨嬬殑澶勭悊鍣紝骞舵寜浼樺厛绾ф帓搴?    List<IoTDevicePostProcessor> supportedProcessors =
        postProcessors.stream()
            .filter(processor -> processor.supports(operation))
            .sorted((p1, p2) -> Integer.compare(p1.getOrder(), p2.getOrder()))
            .collect(Collectors.toList());

    if (supportedProcessors.isEmpty()) {
      log.debug("娌℃湁鎵惧埌鏀寔鎿嶄綔 {} 鐨勫悗缃鐞嗗櫒", operation);
      return;
    }

    log.debug(
        "寮€濮嬫墽琛岃澶囧悗缃鐞? operation={}, deviceId={}, 澶勭悊鍣ㄦ暟閲?{}",
        operation,
        deviceDTO.getDeviceId(),
        supportedProcessors.size());

    // 渚濇鎵ц鎵€鏈夋敮鎸佺殑澶勭悊鍣?    for (IoTDevicePostProcessor processor : supportedProcessors) {
      try {
        log.debug(
            "鎵ц鍚庣疆澶勭悊鍣? {}, operation={}, deviceId={}",
            processor.getName(),
            operation,
            deviceDTO.getDeviceId());

        processor.process(operation, deviceDTO, downRequest);

      } catch (Exception e) {
        log.error(
            "鍚庣疆澶勭悊鍣ㄦ墽琛屽け璐? {}, operation={}, deviceId={}, error={}",
            processor.getName(),
            operation,
            deviceDTO.getDeviceId(),
            e.getMessage(),
            e);
        // 缁х画鎵ц鍏朵粬澶勭悊鍣紝涓嶅洜涓轰竴涓鐞嗗櫒澶辫触鑰屼腑鏂暣涓祦绋?      }
    }

    log.debug("璁惧鍚庣疆澶勭悊瀹屾垚, operation={}, deviceId={}", operation, deviceDTO.getDeviceId());
  }
}

