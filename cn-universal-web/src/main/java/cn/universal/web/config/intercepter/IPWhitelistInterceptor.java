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

import cn.universal.admin.system.service.IPWhitelistService;
import cn.universal.web.config.annotation.Whitelist;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class IPWhitelistInterceptor implements HandlerInterceptor {

  @Resource private IPWhitelistService IPWhitelistService;

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
      throws Exception {
    if (handler instanceof HandlerMethod handlerMethod) {
      Whitelist whitelistAnnotation = handlerMethod.getMethod().getAnnotation(Whitelist.class);
      if (whitelistAnnotation != null) {
        List<String> whitelistKeys = Arrays.asList(whitelistAnnotation.key());
        String clientIpAddress = request.getRemoteAddr();
        if (!IPWhitelistService.isWhitelisted(whitelistKeys, clientIpAddress)) {
          response.setStatus(HttpServletResponse.SC_FORBIDDEN);
          return false;
        }
      }
    }
    return true;
  }
}

