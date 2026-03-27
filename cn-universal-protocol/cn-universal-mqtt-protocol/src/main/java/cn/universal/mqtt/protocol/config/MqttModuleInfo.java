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

package cn.universal.mqtt.protocol.config;

import cn.universal.core.protocol.ProtocolModuleInfo;
import org.springframework.stereotype.Component;

/**
 * MQTT 鍗忚妯″潡淇℃伅
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/2
 */
@Component
public class MqttModuleInfo implements ProtocolModuleInfo {

  @Override
  public String getCode() {
    return "mqtt";
  }

  @Override
  public String getName() {
    return "MQTT";
  }

  @Override
  public String getDescription() {
    return "浣跨敤EMQX浣滀负鍐呯疆MQTT锛岃交閲忕骇鐨勫彂甯?璁㈤槄娑堟伅浼犺緭";
  }

  @Override
  public String getVersion() {
    return "2.0";
  }

  @Override
  public String getVendor() {
    return "Universal IoT";
  }

  @Override
  public boolean isCore() {
    return true; // MQTT鏄牳蹇冨崗璁?  }

  @Override
  public ProtocolCategory getCategory() {
    return ProtocolCategory.MESSAGING;
  }
}

