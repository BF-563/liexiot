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

package cn.universal.security.health;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.util.StringUtils;

/** IP鐧藉悕鍗曡繃婊ゅ櫒 @Author gitee.com/LiexIoT */
@Slf4j
public class IpWhitelistFilter extends BasicAuthenticationFilter {

  private final List<String> allowedIps;

  public IpWhitelistFilter(String allowedIps) {
    super(null);
    this.allowedIps =
        StringUtils.hasText(allowedIps) ? Arrays.asList(allowedIps.split(",")) : Arrays.asList();
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {

    String clientIp = getClientIpAddress(request);
    String requestUri = request.getRequestURI();

    log.info("IP鐧藉悕鍗曟鏌?- IP: {}, URI: {}", clientIp, requestUri);

    // 妫€鏌P鐧藉悕鍗?    if (!allowedIps.isEmpty() && !allowedIps.contains(clientIp)) {
      log.warn("IP璁块棶琚嫆缁? {} - {}", clientIp, requestUri);
      response.setStatus(HttpServletResponse.SC_FORBIDDEN);
      response.getWriter().write("Access Denied: IP not in whitelist");
      return;
    }

    chain.doFilter(request, response);
  }

  private String getClientIpAddress(HttpServletRequest request) {
    String xForwardedFor = request.getHeader("X-Forwarded-For");
    if (xForwardedFor != null
        && !xForwardedFor.isEmpty()
        && !"unknown".equalsIgnoreCase(xForwardedFor)) {
      return xForwardedFor.split(",")[0].trim();
    }

    String xRealIp = request.getHeader("X-Real-IP");
    if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
      return xRealIp;
    }

    return request.getRemoteAddr();
  }
}

