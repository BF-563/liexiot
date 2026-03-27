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

package cn.universal.dm.device.service.push;

import cn.universal.persistence.base.BaseUPRequest;
import cn.universal.persistence.dto.IoTDeviceDTO;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 娑堟伅鏍煎紡澶勭悊鍣?- 缁熶竴娑堟伅鏍煎紡杞崲
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
@Slf4j
@Component
public class MessageFormatProcessor implements UPProcessor<BaseUPRequest> {

  @Override
  public String getName() {
    return "MessageFormatProcessor";
  }

  @Override
  public String getDescription() {
    return "缁熶竴娑堟伅鏍煎紡杞崲澶勭悊鍣?;
  }

  @Override
  public int getOrder() {
    return 100; // 楂樹紭鍏堢骇锛屼紭鍏堟墽琛?  }

  @Override
  public List<BaseUPRequest> beforePush(List<BaseUPRequest> upRequests) {
    log.debug("[娑堟伅鏍煎紡澶勭悊鍣╙ 寮€濮嬪鐞?{} 鏉℃秷鎭?, upRequests.size());

    upRequests.forEach(
        request -> {
          // 缁熶竴娑堟伅鏍煎紡杞崲
          formatMessage(request);
        });

    log.debug("[娑堟伅鏍煎紡澶勭悊鍣╙ 澶勭悊瀹屾垚");
    return upRequests;
  }

  /**
   * 鏍煎紡鍖栨秷鎭?   *
   * @param request 璇锋眰瀵硅薄
   */
  private void formatMessage(BaseUPRequest request) {
    IoTDeviceDTO deviceDTO = request.getIoTDeviceDTO();
    if (deviceDTO != null) {
      // 娣诲姞鏃堕棿鎴?      if (request.getTime() == null) {
        request.setTime(System.currentTimeMillis());
      }

      // 娣诲姞娑堟伅鏉ユ簮鏍囪瘑
      if (deviceDTO.getThirdPlatform() == null) {
        deviceDTO.setThirdPlatform("universal");
      }

      log.debug("[娑堟伅鏍煎紡澶勭悊鍣╙ 鏍煎紡鍖栨秷鎭? {}", request.getIotId());
    }
  }
}

