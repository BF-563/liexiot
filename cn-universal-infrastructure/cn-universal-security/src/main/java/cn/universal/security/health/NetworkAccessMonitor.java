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

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/** 缃戠粶璁块棶鐩戞帶 @Author gitee.com/LiexIoT */
@Slf4j
@Component
public class NetworkAccessMonitor implements HandlerInterceptor {

  @Value("${security.production.enabled:false}")
  private boolean productionSecurityEnabled;

  @Value("${security.access.monitor.enabled:true}")
  private boolean accessMonitorEnabled;

  private final ConcurrentHashMap<String, AtomicInteger> accessCountMap = new ConcurrentHashMap<>();

  @Override
  public boolean preHandle(
      HttpServletRequest request, HttpServletResponse response, Object handler) {
    if (!accessMonitorEnabled) {
      return true;
    }

    String clientIp = getClientIpAddress(request);
    String userAgent = request.getHeader("User-Agent");
    String requestUri = request.getRequestURI();
    String method = request.getMethod();

    // 璁板綍璁块棶鏃ュ織
    log.info(
        "缃戠粶璁块棶 - IP: {}, URI: {}, Method: {}, User-Agent: {}",
        clientIp,
        requestUri,
        method,
        userAgent);

    // 缁熻璁块棶娆℃暟
    AtomicInteger count = accessCountMap.computeIfAbsent(clientIp, k -> new AtomicInteger(0));
    int currentCount = count.incrementAndGet();

    // 鐢熶骇鐜涓嬬殑寮傚父璁块棶鐩戞帶
    if (productionSecurityEnabled && isExternalNetwork(clientIp)) {
      log.warn("妫€娴嬪埌澶栫綉璁块棶 - IP: {}, 璁块棶娆℃暟: {}, URI: {}", clientIp, currentCount, requestUri);

      // 濡傛灉澶栫綉IP璁块棶娆℃暟杩囧锛屽彲浠ヨ€冭檻鍛婅
      if (currentCount > 100) {
        log.error("澶栫綉IP璁块棶棰戠巼寮傚父 - IP: {}, 璁块棶娆℃暟: {}", clientIp, currentCount);
        // 杩欓噷鍙互娣诲姞鍛婅閫昏緫锛屾瘮濡傚彂閫侀拤閽夈€侀偖浠剁瓑
      }
    }

    return true;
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

  private boolean isExternalNetwork(String ip) {
    if (ip == null) {
      return true;
    }

    return !(ip.startsWith("127.")
        || ip.startsWith("10.")
        || ip.startsWith("172.16.")
        || ip.startsWith("172.17.")
        || ip.startsWith("172.18.")
        || ip.startsWith("172.19.")
        || ip.startsWith("172.20.")
        || ip.startsWith("172.21.")
        || ip.startsWith("172.22.")
        || ip.startsWith("172.23.")
        || ip.startsWith("172.24.")
        || ip.startsWith("172.25.")
        || ip.startsWith("172.26.")
        || ip.startsWith("172.27.")
        || ip.startsWith("172.28.")
        || ip.startsWith("172.29.")
        || ip.startsWith("172.30.")
        || ip.startsWith("172.31.")
        || ip.startsWith("192.168."));
  }
}

