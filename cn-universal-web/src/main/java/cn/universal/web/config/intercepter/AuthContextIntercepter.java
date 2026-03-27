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

package cn.universal.web.config.intercepter;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.universal.common.constant.IoTConstant;
import cn.universal.web.context.TtlAuthContextHolder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@Order(99)
@Slf4j
public class AuthContextIntercepter implements HandlerInterceptor {

  @Override
  public boolean preHandle(
      HttpServletRequest request, HttpServletResponse response, Object handler) {
    if (request.getRequestURI().contains("api") || request.getRequestURI().contains("admin")) {
      String traceId = request.getHeader(IoTConstant.TRACE_ID);
      if (StrUtil.isEmpty(traceId)) {
        traceId = IdUtil.simpleUUID();
      }
      MDC.put(IoTConstant.TRACE_ID, traceId);
      response.addHeader(IoTConstant.TRACE_ID, MDC.get(IoTConstant.TRACE_ID));
    }
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (Objects.isNull(authentication) || Objects.isNull(authentication.getPrincipal())) {
      // 鏃犱笂涓嬫枃淇℃伅锛岀洿鎺ユ斁琛?      return true;
    }
    final Object principal = authentication.getPrincipal();
    Jwt jwt = (Jwt) principal;
    // 浼樺厛浣跨敤 sub 瀛楁
    String subject = jwt.getSubject();
    String currentJti = jwt.getId();
    log.debug("oauth2 subject={}, currentJti={}", subject, currentJti);
    if (StrUtil.isNotBlank(subject)) {
      TtlAuthContextHolder.getInstance().setContext(subject);
    }
    return true;
  }

  @Override
  public void afterCompletion(
      HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
    TtlAuthContextHolder.getInstance().clear();
    MDC.remove(IoTConstant.TRACE_ID);
  }
}

