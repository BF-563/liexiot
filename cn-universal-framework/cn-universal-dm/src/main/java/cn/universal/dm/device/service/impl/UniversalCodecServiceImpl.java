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

package cn.universal.dm.device.service.impl;

import cn.universal.core.protocol.support.ProtocolSupportDefinition;
import cn.universal.core.service.AbstractCodecService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 缁熶竴缂栬В鐮佹湇鍔″疄鐜扮被
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/01/20
 */
@Slf4j
@Service
public class UniversalCodecServiceImpl extends AbstractCodecService {

  @Autowired private IoTProductDeviceService iotProductDeviceService;

  @Override
  protected ProtocolSupportDefinition getProtocolDefinition(String productKey) {
    return iotProductDeviceService.selectProtocolDef(productKey);
  }

  @Override
  protected ProtocolSupportDefinition getProtocolDefinitionNoScript(String productKey) {
    return iotProductDeviceService.selectProtocolDefNoScript(productKey);
  }

  @Override
  protected ProtocolSupportDefinition getProtocolDefinitionWithScript(String productKey) {
    return iotProductDeviceService.selectProtocolDef(productKey);
  }
}

