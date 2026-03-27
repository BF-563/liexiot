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

package cn.universal.http.protocol.config;

import cn.universal.core.protocol.ProtocolModuleInfo;
import org.springframework.stereotype.Component;

/**
 * HTTP 鍗忚妯″潡淇℃伅
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/2
 */
@Component
public class HttpModuleInfo implements ProtocolModuleInfo {

  @Override
  public String getCode() {
    return "http";
  }

  @Override
  public String getName() {
    return "HTTP";
  }

  @Override
  public String getDescription() {
    return "鏀寔RESTful API鍜學eb鏈嶅姟";
  }

  @Override
  public String getVersion() {
    return "1.0";
  }

  @Override
  public String getVendor() {
    return "Universal IoT";
  }

  @Override
  public boolean isCore() {
    return false; // HTTP鏄彲閫夊崗璁?  }

  @Override
  public ProtocolCategory getCategory() {
    return ProtocolCategory.APPLICATION;
  }
}

