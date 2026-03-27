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

import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AuthorizationGrantAuthenticationToken;

public class OAuth2SmsAuthenticationToken extends OAuth2AuthorizationGrantAuthenticationToken {

  public static final AuthorizationGrantType SMS_GRANT_TYPE = new AuthorizationGrantType("sms");

  private final String phone;
  private final String code;

  public OAuth2SmsAuthenticationToken(
      Authentication clientPrincipal, Map<String, Object> additionalParameters) {
    super(SMS_GRANT_TYPE, clientPrincipal, additionalParameters);
    this.phone = (String) additionalParameters.get("phone");
    this.code = (String) additionalParameters.get("code");
  }

  public String getPhone() {
    return phone;
  }

  public String getCode() {
    return code;
  }
}

