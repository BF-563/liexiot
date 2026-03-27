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

package cn.universal.persistence.base;

import cn.universal.core.message.DownRequest;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class IoTDeviceExtendService {

  private final Map<String, IoTDeviceExtendDTO> deviceExtMap;

  public IoTDeviceExtendService(List<IoTDeviceExtendDTO> deviceExtList) {
    deviceExtMap =
        deviceExtList.stream()
            .collect(Collectors.toMap(IoTDeviceExtendDTO::productKey, Function.identity()));
  }

  public void downExt(DownRequest downRequest) {
    IoTDeviceExtendDTO ioTDeviceExtendDTO = deviceExtMap.get(downRequest.getProductKey());
    if (Objects.nonNull(ioTDeviceExtendDTO)) {
      ioTDeviceExtendDTO.downExt(downRequest);
    }
  }

  public void upExt(BaseUPRequest upRequest) {
    IoTDeviceExtendDTO ioTDeviceExtendDTO = deviceExtMap.get(upRequest.getProductKey());
    if (Objects.nonNull(ioTDeviceExtendDTO)) {
      ioTDeviceExtendDTO.upExt(upRequest);
    }
  }
}

