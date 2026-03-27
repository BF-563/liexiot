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

package cn.universal.security.provider;

import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.mapper.IoTUserMapper;
import cn.universal.security.token.PasswordAuthenticationToken;
import java.security.Principal;
import java.util.Collections;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2RefreshToken;
import org.springframework.security.oauth2.core.OAuth2Token;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AccessTokenAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2ClientAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.context.AuthorizationServerContextHolder;
import org.springframework.security.oauth2.server.authorization.token.DefaultOAuth2TokenContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;
import org.springframework.util.Assert;

public class PasswordAuthenticationProvider implements AuthenticationProvider {

  private final OAuth2TokenGenerator<?> tokenGenerator;
  private final RegisteredClientRepository clientRepository;
  private final IoTUserMapper iotUserMapper;
  private final BCryptPasswordEncoder passwordEncoder;
  private final OAuth2AuthorizationService authorizationService;

  public PasswordAuthenticationProvider(
      OAuth2TokenGenerator<?> tokenGenerator,
      RegisteredClientRepository clientRepository,
      IoTUserMapper iotUserMapper,
      OAuth2AuthorizationService authorizationService) {
    Assert.notNull(tokenGenerator, "tokenGenerator cannot be null");
    Assert.notNull(clientRepository, "clientRepository cannot be null");
    Assert.notNull(iotUserMapper, "iotUserMapper cannot be null");
    Assert.notNull(authorizationService, "authorizationService cannot be null");
    this.tokenGenerator = tokenGenerator;
    this.clientRepository = clientRepository;
    this.iotUserMapper = iotUserMapper;
    this.authorizationService = authorizationService;
    this.passwordEncoder = new BCryptPasswordEncoder();
  }

  @Override
  public Authentication authenticate(Authentication authentication) throws AuthenticationException {
    PasswordAuthenticationToken passwordAuthenticationToken =
        (PasswordAuthenticationToken) authentication;

    // 浠庡鎴风璁よ瘉浠ょ墝涓幏鍙朢egisteredClient
    OAuth2ClientAuthenticationToken clientPrincipal =
        (OAuth2ClientAuthenticationToken) passwordAuthenticationToken.getPrincipal();
    RegisteredClient registeredClient = clientPrincipal.getRegisteredClient();

    // 楠岃瘉鐢ㄦ埛鍚嶅拰瀵嗙爜
    String username = passwordAuthenticationToken.getUsername();
    String password = passwordAuthenticationToken.getPassword();

    if (username == null || password == null) {
      throw new OAuth2AuthenticationException(
          new OAuth2Error("invalid_request", "鐢ㄦ埛鍚嶆垨瀵嗙爜涓嶈兘涓虹┖", null));
    }

    // 鏌ヨ鐢ㄦ埛 - 浣跨敤 selectList 鏂规硶
    IoTUser queryUser = new IoTUser();
    queryUser.setUsername(username);
    java.util.List<IoTUser> users = iotUserMapper.selectList(queryUser);

    if (users == null || users.isEmpty()) {
      throw new OAuth2AuthenticationException(
          new OAuth2Error("invalid_request", "鐢ㄦ埛鍚嶆垨瀵嗙爜涓嶈兘涓虹┖", null));
    }

    IoTUser iotUser = users.get(0);

    // 楠岃瘉瀵嗙爜
    if (!passwordEncoder.matches(password, iotUser.getPassword())) {
      throw new OAuth2AuthenticationException(
          new OAuth2Error("invalid_request", "鐢ㄦ埛鍚嶆垨瀵嗙爜涓嶈兘涓虹┖", null));
    }

    // 鍒涘缓鐢ㄦ埛璇︽儏
    UserDetails userDetails =
        User.builder()
            .username(iotUser.getUsername())
            .password(iotUser.getPassword())
            .authorities(Collections.singletonList(new SimpleGrantedAuthority("USER")))
            .build();

    // 鍒涘缓鐢ㄦ埛璁よ瘉浠ょ墝
    UsernamePasswordAuthenticationToken userAuth =
        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

    // 鐢熸垚 OAuth2 浠ょ墝
    DefaultOAuth2TokenContext.Builder tokenContextBuilder =
        DefaultOAuth2TokenContext.builder()
            .registeredClient(registeredClient)
            .principal(userAuth)
            .authorizationServerContext(AuthorizationServerContextHolder.getContext())
            .authorizationGrantType(
                org.springframework.security.oauth2.core.AuthorizationGrantType.PASSWORD)
            .authorizationGrant(passwordAuthenticationToken);

    OAuth2TokenContext tokenContext =
        tokenContextBuilder.tokenType(OAuth2TokenType.ACCESS_TOKEN).build();
    OAuth2Token generatedAccessToken = tokenGenerator.generate(tokenContext);
    if (generatedAccessToken == null) {
      throw new OAuth2AuthenticationException(new OAuth2Error("server_error", "鏃犳硶鐢熸垚璁块棶浠ょ墝", null));
    }

    OAuth2AccessToken accessToken =
        new OAuth2AccessToken(
            OAuth2AccessToken.TokenType.BEARER,
            generatedAccessToken.getTokenValue(),
            generatedAccessToken.getIssuedAt(),
            generatedAccessToken.getExpiresAt(),
            registeredClient.getScopes());

    OAuth2RefreshToken refreshToken = null;
    if (registeredClient
        .getAuthorizationGrantTypes()
        .contains(org.springframework.security.oauth2.core.AuthorizationGrantType.REFRESH_TOKEN)) {
      tokenContext = tokenContextBuilder.tokenType(OAuth2TokenType.REFRESH_TOKEN).build();
      OAuth2Token generatedRefreshToken = tokenGenerator.generate(tokenContext);
      if (generatedRefreshToken != null) {
        refreshToken =
            new OAuth2RefreshToken(
                generatedRefreshToken.getTokenValue(),
                generatedRefreshToken.getIssuedAt(),
                generatedRefreshToken.getExpiresAt());
      }
    }

    // 淇濆瓨鎺堟潈淇℃伅
    OAuth2Authorization.Builder authorizationBuilder =
        OAuth2Authorization.withRegisteredClient(registeredClient)
            .principalName(userDetails.getUsername())
            .attribute(Principal.class.getName(), userAuth)
            .authorizationGrantType(
                org.springframework.security.oauth2.core.AuthorizationGrantType.PASSWORD)
            .authorizedScopes(registeredClient.getScopes());

    if (accessToken != null) {
      authorizationBuilder.accessToken(accessToken);
    }
    if (refreshToken != null) {
      authorizationBuilder.refreshToken(refreshToken);
    }

    OAuth2Authorization authorization = authorizationBuilder.build();
    authorizationService.save(authorization);

    return new OAuth2AccessTokenAuthenticationToken(
        registeredClient, clientPrincipal, accessToken, refreshToken);
  }

  @Override
  public boolean supports(Class<?> authentication) {
    return PasswordAuthenticationToken.class.isAssignableFrom(authentication);
  }
}

