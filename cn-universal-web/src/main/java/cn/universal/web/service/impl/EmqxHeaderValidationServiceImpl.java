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
package cn.universal.web.service.impl;

import cn.universal.web.service.EmqxHeaderValidationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * EMQX 璇锋眰澶存牎楠屾湇鍔″疄鐜扮被
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j
@Service
public class EmqxHeaderValidationServiceImpl implements EmqxHeaderValidationService {

  @Value("${mqtt.cfg.emqx.header.key:universal-emqx}")
  private String headerKey;

  @Value("${mqtt.cfg.emqx.header.value:d41d8cd98f00b204e9800998ecf8427e}")
  private String headerValue;

  @Override
  public boolean validateHeader(HttpServletRequest request) {
    if (request == null) {
      log.warn("璇锋眰瀵硅薄涓虹┖锛屾棤娉曢獙璇佽姹傚ご");
      return false;
    }

    // 鑾峰彇璇锋眰澶村€?    String requestHeaderValue = request.getHeader(headerKey);

    if (!StringUtils.hasText(requestHeaderValue)) {
      log.warn("璇锋眰澶撮獙璇佸け璐? 缂哄皯璇锋眰澶?{}, 璇锋眰IP: {}", headerKey, getClientIp(request));
      return false;
    }

    // 楠岃瘉璇锋眰澶村€?    boolean isValid = headerValue.equals(requestHeaderValue);

    if (!isValid) {
      log.warn(
          "璇锋眰澶撮獙璇佸け璐? 璇锋眰澶?{}={}, 鏈熸湜鍊? {}, 璇锋眰IP: {}",
          headerKey,
          requestHeaderValue,
          headerValue,
          getClientIp(request));
    } else {
      log.debug("璇锋眰澶撮獙璇佹垚鍔? {}={}, 璇锋眰IP: {}", headerKey, requestHeaderValue, getClientIp(request));
    }

    return isValid;
  }

  @Override
  public String getHeaderKey() {
    return headerKey;
  }

  @Override
  public String getHeaderValue() {
    return headerValue;
  }

  /**
   * 鑾峰彇瀹㈡埛绔湡瀹濱P鍦板潃
   *
   * @param request HTTP璇锋眰
   * @return 瀹㈡埛绔疘P鍦板潃
   */
  private String getClientIp(HttpServletRequest request) {
    String ip = request.getHeader("X-Forwarded-For");
    if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
      ip = request.getHeader("Proxy-Client-IP");
    }
    if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
      ip = request.getHeader("WL-Proxy-Client-IP");
    }
    if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
      ip = request.getHeader("HTTP_CLIENT_IP");
    }
    if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
      ip = request.getHeader("HTTP_X_FORWARDED_FOR");
    }
    if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
      ip = request.getRemoteAddr();
    }

    // 濡傛灉鏄涓狪P锛屽彇绗竴涓?    if (ip != null && ip.contains(",")) {
      ip = ip.split(",")[0].trim();
    }

    return ip;
  }
}

