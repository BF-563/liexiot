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

import jakarta.servlet.Filter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** 杩囨护鍣紝xss,auth绛?*/
@Configuration
public class FilterConfig {

  @Bean(name = "responseHeadFilter")
  public Filter responseHeadFilter() {
    return new ResponseHeadFilter();
  }

  @Bean
  public FilterRegistrationBean responseHeadFilterInit() {
    FilterRegistrationBean registration = new FilterRegistrationBean();

    registration.setFilter(responseHeadFilter());
    registration.addUrlPatterns("/*");
    registration.setOrder(0);
    return registration;
  }

  @Bean(name = "xssFilter")
  public Filter xssFilter() {
    return new XssFilter();
  }

  @Bean
  public FilterRegistrationBean xssFilterInit() {
    FilterRegistrationBean registration = new FilterRegistrationBean();
    registration.setFilter(xssFilter());
    registration.addUrlPatterns("/*");
    registration.addUrlPatterns("!/admin/v1/protocol/*");
    registration.setOrder(1);
    return registration;
  }

  /*
   * 鍒涘缓涓€涓猙ean
   * @return
   */
  @Bean(name = "replaceStreamFilter")
  public Filter replaceStreamFilter() {
    return new ReplaceStreamFilter();
  }

  @Bean
  public FilterRegistrationBean replaceStreamFilterInit() {
    FilterRegistrationBean registration = new FilterRegistrationBean();
    registration.setFilter(replaceStreamFilter());
    registration.addUrlPatterns("/api/*");
    registration.setOrder(0);
    return registration;
  }
}

