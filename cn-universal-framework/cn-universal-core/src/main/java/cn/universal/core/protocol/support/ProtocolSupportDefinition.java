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

package cn.universal.core.protocol.support;

import cn.universal.core.protocol.support.ProtocolCodecSupport.CodecMethod;
import java.util.Map;
import java.util.Set;
import lombok.Data;

/**
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/8/9 19:11
 */
@Data
public class ProtocolSupportDefinition {

  private String id;
  private String name;
  private String description;
  private String provider;
  private String type;
  private byte state;
  private Map<String, Object> configuration;
  private Set<String> supportMethods;

  public boolean supportMethod(CodecMethod method) {
    if (supportMethods == null) {
      return false;
    }
    if (supportMethods.contains(method.name())) {
      return true;
    }
    return false;
  }
}

