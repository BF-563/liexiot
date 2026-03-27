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

import cn.universal.security.token.PasswordAuthenticationToken;
import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2ClientAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.web.authentication.AuthenticationConverter;
import org.springframework.util.StringUtils;

public class PasswordAuthenticationConverter implements AuthenticationConverter {

  private final RegisteredClientRepository clientRepository;

  public PasswordAuthenticationConverter(RegisteredClientRepository clientRepository) {
    this.clientRepository = clientRepository;
  }

  @Override
  public Authentication convert(HttpServletRequest request) {
    // 鍙鐞?POST 璇锋眰
    if (!"POST".equals(request.getMethod())) {
      return null;
    }

    // 妫€鏌?grant_type 鍙傛暟
    String grantType = request.getParameter("grant_type");
    if (!AuthorizationGrantType.PASSWORD.getValue().equals(grantType)) {
      return null;
    }

    // 鑾峰彇瀹㈡埛绔疘D
    String clientId = request.getParameter("client_id");
    if (!StringUtils.hasText(clientId)) {
      throw new OAuth2AuthenticationException(
          new OAuth2Error(OAuth2ErrorCodes.INVALID_REQUEST, "invalid_request", null));
    }

    // 鏌ユ壘娉ㄥ唽鐨勫鎴风
    RegisteredClient registeredClient = this.clientRepository.findByClientId(clientId);
    if (registeredClient == null) {
      throw new OAuth2AuthenticationException(
          new OAuth2Error(OAuth2ErrorCodes.INVALID_REQUEST, "invalid_request", null));
    }

    // 楠岃瘉瀹㈡埛绔槸鍚︽敮鎸佸瘑鐮佹ā寮?    if (!registeredClient.getAuthorizationGrantTypes().contains(AuthorizationGrantType.PASSWORD)) {
      throw new OAuth2AuthenticationException(
          new OAuth2Error(OAuth2ErrorCodes.UNAUTHORIZED_CLIENT, "invalid_request", null));
    }

    // 鑾峰彇鐢ㄦ埛鍚嶅拰瀵嗙爜
    String username = request.getParameter("username");
    String password = request.getParameter("password");

    if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
      throw new OAuth2AuthenticationException(new OAuth2Error(OAuth2ErrorCodes.INVALID_REQUEST));
    }

    // 鍒涘缓瀹㈡埛绔璇佷护鐗?    Authentication clientPrincipal =
        new OAuth2ClientAuthenticationToken(
            registeredClient, ClientAuthenticationMethod.CLIENT_SECRET_POST, null);

    // 鎻愬彇璇锋眰鍙傛暟
    Map<String, Object> additionalParameters = new HashMap<>();
    additionalParameters.put("username", username);
    additionalParameters.put("password", password);
    additionalParameters.put("grant_type", grantType);

    return new PasswordAuthenticationToken(clientPrincipal, additionalParameters);
  }
}

