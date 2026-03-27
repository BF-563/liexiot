/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 鏈枃浠剁敱 gitee.com/LiexIoTXin 寮€鍙戝苟鎷ユ湁鐗堟潈锛屾湭缁忔巿鏉冧弗绂佹搮鑷晢鐢ㄣ€佸鍒舵垨浼犳挱銆? * @Author: gitee.com/LiexIoTXin
 * @Email: wo8335224@gmail.com
 * @Wechat: outlookFil
 *
 *
 */

package cn.universal.security;

import cn.universal.security.converter.OAuth2CaptchaAuthenticationConverter;
import cn.universal.security.provider.OAuth2CaptchaAuthenticationProvider;
import cn.universal.security.provider.PasswordAuthenticationProvider;
import java.util.ArrayList;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.server.authorization.web.authentication.DelegatingAuthenticationConverter;
import org.springframework.security.oauth2.server.authorization.web.authentication.OAuth2AuthorizationCodeRequestAuthenticationConverter;
import org.springframework.security.oauth2.server.authorization.web.authentication.OAuth2ClientCredentialsAuthenticationConverter;
import org.springframework.security.oauth2.server.authorization.web.authentication.OAuth2RefreshTokenAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationConverter;

@Configuration
public class AuthorizationServerConfig {

  @Bean
  @Order(2)
  public SecurityFilterChain authorizationServerSecurityFilterChain(
      HttpSecurity http,
      OAuth2CaptchaAuthenticationProvider captchaProvider,
      @Autowired(required = false) PasswordAuthenticationProvider passwordProvider,
      @Autowired(required = false) AuthenticationConverter passwordConverter,
      OAuth2ErrorHandler oauth2ErrorHandler)
      throws Exception {

    OAuth2AuthorizationServerConfiguration.applyDefaultSecurity(http);

    // 鏋勫缓璁よ瘉杞崲鍣ㄥ垪琛?    var converters = new ArrayList<AuthenticationConverter>();
    converters.add(new OAuth2AuthorizationCodeRequestAuthenticationConverter());
    converters.add(new OAuth2RefreshTokenAuthenticationConverter());
    converters.add(new OAuth2ClientCredentialsAuthenticationConverter());

    // 娣诲姞瀵嗙爜妯″紡杞崲鍣紙濡傛灉鍙敤锛?    if (passwordConverter != null) {
      converters.add(passwordConverter);
    }

    // 娣诲姞楠岃瘉鐮佽浆鎹㈠櫒
    converters.add(new OAuth2CaptchaAuthenticationConverter());

    http.getConfigurer(OAuth2AuthorizationServerConfigurer.class)
        .tokenEndpoint(
            tokenEndpoint -> {
              tokenEndpoint.accessTokenRequestConverter(
                  new DelegatingAuthenticationConverter(converters));
              tokenEndpoint.authenticationProvider(captchaProvider);
              tokenEndpoint.errorResponseHandler(oauth2ErrorHandler);

              // 娣诲姞瀵嗙爜妯″紡鎻愪緵鑰咃紙濡傛灉鍙敤锛?              if (passwordProvider != null) {
                tokenEndpoint.authenticationProvider(passwordProvider);
              }
            });

    return http.build();
  }
}

