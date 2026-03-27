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

import jakarta.annotation.Resource;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** 娉ㄥ唽鎷︽埅鍣?*/
@Configuration
public class WebAppConfig implements WebMvcConfigurer {

  @Resource private IPWhitelistInterceptor IPWhitelistInterceptor;

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(new AuthContextIntercepter()).addPathPatterns("/api/**", "/admin/**");
    registry.addInterceptor(new APILogPrintIntercepter()).addPathPatterns("/api/**");
    registry
        .addInterceptor(IPWhitelistInterceptor)
        .addPathPatterns("/iot/**", "/api/**", "/debug/**", "/test/**", "/emqx/**", "/ct/aiot/**");
  }
}

