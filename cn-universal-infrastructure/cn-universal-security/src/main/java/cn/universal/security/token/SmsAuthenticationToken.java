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

package cn.universal.security.token;

import org.springframework.security.authentication.AbstractAuthenticationToken;

public class SmsAuthenticationToken extends AbstractAuthenticationToken {

  private final String phone;
  private final String code;

  public SmsAuthenticationToken(String phone, String code) {
    super(null);
    this.phone = phone;
    this.code = code;
    setAuthenticated(false);
  }

  @Override
  public Object getCredentials() {
    return code;
  }

  @Override
  public Object getPrincipal() {
    return phone;
  }

  public String getPhone() {
    return phone;
  }

  public String getCode() {
    return code;
  }
}

