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

import cn.universal.persistence.mapper.IoTUserMapper;
import cn.universal.security.converter.PasswordAuthenticationConverter;
import cn.universal.security.provider.PasswordAuthenticationProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;
import org.springframework.security.web.authentication.AuthenticationConverter;

/** 瀵嗙爜妯″紡 OAuth2 閰嶇疆 鐙珛閰嶇疆锛屼笉褰卞搷鍘熸湁鐨勯獙璇佺爜妯″紡 */
@Configuration
public class PasswordOAuth2Config {

  @Bean
  public AuthenticationConverter passwordAuthenticationConverter(
      @Autowired(required = false) CustomClientRegistrationService clientRegistrationService) {
    if (clientRegistrationService == null) {
      return null; // 濡傛灉娌℃湁鏁版嵁搴撻厤缃紝杩斿洖null
    }
    return new PasswordAuthenticationConverter(clientRegistrationService);
  }

  @Bean
  public PasswordAuthenticationProvider passwordAuthenticationProvider(
      @Autowired(required = false) CustomClientRegistrationService clientRegistrationService,
      @Autowired(required = false) IoTUserMapper iotUserMapper,
      @Autowired(required = false) OAuth2TokenGenerator<?> tokenGenerator,
      @Autowired(required = false) OAuth2AuthorizationService AuthorizationService) {
    if (clientRegistrationService == null
        || iotUserMapper == null
        || tokenGenerator == null
        || AuthorizationService == null) {
      return null; // 濡傛灉缂哄皯渚濊禆锛岃繑鍥瀗ull
    }
    return new PasswordAuthenticationProvider(
        tokenGenerator, clientRegistrationService,
        iotUserMapper, AuthorizationService);
  }
}

