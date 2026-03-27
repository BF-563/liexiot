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

package cn.universal.security.converter;

import cn.universal.security.token.OAuth2CaptchaAuthenticationToken;
import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2ClientAuthenticationToken;
import org.springframework.security.web.authentication.AuthenticationConverter;

public class OAuth2CaptchaAuthenticationConverter implements AuthenticationConverter {

  @Override
  public Authentication convert(HttpServletRequest request) {
    String grantType = request.getParameter("grant_type");
    if (!"captcha".equals(grantType)) {
      return null;
    }

    // 浠?SecurityContext 鑾峰彇瀹㈡埛绔璇佷俊鎭?    Authentication clientPrincipal = SecurityContextHolder.getContext().getAuthentication();
    if (!(clientPrincipal instanceof OAuth2ClientAuthenticationToken)) {
      return null;
    }

    // 鎻愬彇璇锋眰鍙傛暟
    Map<String, Object> additionalParameters = new HashMap<>();
    additionalParameters.put("username", request.getParameter("username"));
    additionalParameters.put("password", request.getParameter("password"));
    additionalParameters.put("code", request.getParameter("code"));
    additionalParameters.put("uuid", request.getParameter("uuid"));
    additionalParameters.put("grant_type", grantType);

    return new OAuth2CaptchaAuthenticationToken(clientPrincipal, additionalParameters);
  }
}

