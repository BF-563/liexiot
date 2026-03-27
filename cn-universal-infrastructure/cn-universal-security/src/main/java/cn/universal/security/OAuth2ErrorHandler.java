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

package cn.universal.security;

import cn.hutool.json.JSONUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AuthorizationCodeRequestAuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

/** OAuth2 閿欒澶勭悊鍣?鐢ㄤ簬鏍煎紡鍖?OAuth2 璁よ瘉澶辫触鐨勯敊璇搷搴?@Author gitee.com/LiexIoT */
@Slf4j
@Component
public class OAuth2ErrorHandler implements AuthenticationFailureHandler {

  @Override
  public void onAuthenticationFailure(
      HttpServletRequest request, HttpServletResponse response, AuthenticationException exception)
      throws IOException {

    log.warn("OAuth2(onAuthenticationFailure) 璁よ瘉澶辫触: {}", exception.getMessage());

    // 璁剧疆鍝嶅簲澶?    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    response.setCharacterEncoding("UTF-8");

    // 鏋勫缓閿欒鍝嶅簲
    Map<String, Object> errorResponse = new HashMap<>();
    errorResponse.put("error", "invalid_grant");
    errorResponse.put("error_description", getErrorMessage(exception));
    errorResponse.put("timestamp", System.currentTimeMillis());
    errorResponse.put("path", request.getRequestURI());

    // 鍐欏叆鍝嶅簲浣?    response.getWriter().write(JSONUtil.toJsonStr(errorResponse));
  }

  /** 鑾峰彇閿欒淇℃伅 */
  private String getErrorMessage(AuthenticationException exception) {
    if (exception instanceof BadCredentialsException) {
      return exception.getMessage();
    }

    if (exception instanceof OAuth2AuthenticationException) {
      OAuth2Error error = ((OAuth2AuthenticationException) exception).getError();
      return error.getDescription() != null ? error.getDescription() : error.getErrorCode();
    }

    if (exception instanceof OAuth2AuthorizationCodeRequestAuthenticationException) {
      OAuth2AuthorizationCodeRequestAuthenticationException authException =
          (OAuth2AuthorizationCodeRequestAuthenticationException) exception;
      OAuth2Error error = authException.getError();
      return error.getDescription() != null ? error.getDescription() : error.getErrorCode();
    }

    // 榛樿閿欒淇℃伅
    return "璁よ瘉澶辫触: " + exception.getMessage();
  }
}

