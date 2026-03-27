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

package cn.universal.web.config.filter;

import cn.hutool.core.util.StrUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;

/**
 * @version 1.0 @Author ZQQ
 * @desc :
 * @since 2025/9/22 15:54
 */
@Slf4j
public class ResponseHeadFilter implements Filter {

  /** cookies 鐧藉悕鍗?*/
  private Set<String> whileCookies = Stream.of("").collect(Collectors.toSet());

  @Override
  public void init(FilterConfig filterConfig) {
    log.info("init success ResponseHeadFilter");
  }

  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    // 澧炲姞鍝嶅簲澶寸己澶变唬鐮?    HttpServletRequest req = (HttpServletRequest) request;
    HttpServletResponse res = (HttpServletResponse) response;
    res.addHeader("X-Frame-Options", "SAMEORIGIN");
    res.addHeader("Referrer-Policy", "origin");
    res.addHeader("Content-Security-Policy", "object-src 'self'");
    res.addHeader("X-Permitted-Cross-Domain-Policies", "master-only");
    res.addHeader("X-Content-Type-Options", "nosniff");
    res.addHeader("X-XSS-Protection", "1; mode=block");
    res.addHeader("X-Download-Options", "noopen");
    res.addHeader("Strict-Transport-Security", "max-age=63072000; includeSubdomains; preload");
    // 澶勭悊cookie闂銆?    try {
      Cookie[] cookies = req.getCookies();
      if (cookies != null) {
        for (Cookie cookie : cookies) {
          if (StrUtil.isNotBlank(cookie.getName()) && whileCookies.contains(cookie.getName())) {
            String value = cookie.getValue();
            StringBuilder builder = new StringBuilder();
            builder.append(cookie.getName() + "=" + value + ";");
            builder.append("Secure;"); // Cookie璁剧疆Secure鏍囪瘑
            builder.append("HttpOnly;"); // Cookie璁剧疆HttpOnly
            res.addHeader("Set-Cookie", builder.toString());
          }
        }
      }
    } catch (Exception e) {
      log.error("鎷︽埅鍣ㄥ紓甯?{}", e);
    }

    chain.doFilter(request, response);
  }

  @Override
  public void destroy() {}
}

