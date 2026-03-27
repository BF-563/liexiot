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

public class CaptchaAuthenticationToken extends AbstractAuthenticationToken {

  private final String username;
  private final String password;
  private final String code;
  private final String uuid;

  public CaptchaAuthenticationToken(String username, String password, String code, String uuid) {
    super(null);
    this.username = username;
    this.password = password;
    this.code = code;
    this.uuid = uuid;
    setAuthenticated(false);
  }

  @Override
  public Object getCredentials() {
    return password;
  }

  @Override
  public Object getPrincipal() {
    return username;
  }

  public String getUsername() {
    return username;
  }

  public String getPassword() {
    return password;
  }

  public String getCode() {
    return code;
  }

  public String getUuid() {
    return uuid;
  }
}

