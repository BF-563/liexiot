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

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.Constants;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.utils.RSAUtils;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.security.service.AdminLogService;
import cn.universal.security.service.IoTUserService;
import cn.universal.security.token.OAuth2CaptchaAuthenticationToken;
import java.security.Principal;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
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
import org.springframework.security.oauth2.server.authorization.context.AuthorizationServerContextHolder;
import org.springframework.security.oauth2.server.authorization.token.DefaultOAuth2TokenContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class OAuth2CaptchaAuthenticationProvider implements AuthenticationProvider {

  @Autowired private StringRedisTemplate stringRedisTemplate;
  @Autowired private UserDetailsService userDetailsService;

  @Autowired private AdminLogService adminLogService;
  @Autowired private IoTUserService ioTUserService;
  @Autowired private OAuth2AuthorizationService authorizationService;
  @Autowired private OAuth2TokenGenerator<?> tokenGenerator;

  private static final Integer maxRetryCount = 5;
  private static final Integer maxIpRetryCount = 15;

  @Override
  public Authentication authenticate(Authentication authentication) throws AuthenticationException {
    OAuth2CaptchaAuthenticationToken captchaToken =
        (OAuth2CaptchaAuthenticationToken) authentication;

    // 鑾峰彇瀹㈡埛绔俊鎭?    OAuth2ClientAuthenticationToken clientPrincipal =
        (OAuth2ClientAuthenticationToken) captchaToken.getPrincipal();
    RegisteredClient registeredClient = clientPrincipal.getRegisteredClient();

    String username = captchaToken.getUsername();
    String password = captchaToken.getPassword();
    String captcha = captchaToken.getCode();
    String uuid = captchaToken.getUuid();

    // 鑾峰彇IP鍦板潃
    String ip = "unknown";
    Object details = authentication.getDetails();
    if (details instanceof WebAuthenticationDetails) {
      ip = ((WebAuthenticationDetails) details).getRemoteAddress();
    }

    // 鏍￠獙楠岃瘉鐮?    if (!StringUtils.hasText(captcha)) {
      throw new OAuth2AuthenticationException(new OAuth2Error("invalid_grant", "楠岃瘉鐮佷笉鑳戒负绌?, null));
    }
    String code = stringRedisTemplate.opsForValue().get("captcha_codes:" + uuid);
    if (!StringUtils.hasText(code)) {
      throw new OAuth2AuthenticationException(new OAuth2Error("invalid_grant", "楠岃瘉鐮佸凡杩囨湡", null));
    }
    if (!code.equalsIgnoreCase(captcha)) {
      throw new OAuth2AuthenticationException(new OAuth2Error("invalid_grant", "楠岃瘉鐮佽緭鍏ラ敊璇?, null));
    }

    // 鐧诲綍閲嶈瘯娆℃暟/IP 闄愬埗
    String retryKey = "loginCheck:retryCount:" + username;
    String ipKey = "loginCheck:retryIpCount:" + ip;
    Integer retryCount =
        stringRedisTemplate.opsForValue().get(retryKey) != null
            ? Integer.parseInt(stringRedisTemplate.opsForValue().get(retryKey))
            : 0;
    Integer ipCount =
        stringRedisTemplate.opsForValue().get(ipKey) != null
            ? Integer.parseInt(stringRedisTemplate.opsForValue().get(ipKey))
            : 0;

    if (ipCount > maxIpRetryCount) {
      throw new OAuth2AuthenticationException(
          new OAuth2Error("invalid_grant", "ip宸查攣瀹氾紝璇蜂竴灏忔椂鍚庡啀璇?, null));
    }
    if (retryCount > maxRetryCount) {
      throw new OAuth2AuthenticationException(
          new OAuth2Error("invalid_grant", "璐﹀彿宸查攣瀹氾紝璇?5鍒嗛挓鍚庡啀璇?, null));
    }

    try {
      String privateKey = stringRedisTemplate.opsForValue().get("RSAPrivateKey");
      if (privateKey != null) {
        password = RSAUtils.decrypt(password, privateKey);
      }
    } catch (Exception e) {
      stringRedisTemplate
          .opsForValue()
          .set(retryKey, String.valueOf(retryCount + 1), 10, TimeUnit.MINUTES);
      stringRedisTemplate
          .opsForValue()
          .set(ipKey, String.valueOf(ipCount + 1), 60, TimeUnit.MINUTES);
      throw new OAuth2AuthenticationException(new OAuth2Error("invalid_grant", "瀵嗛挜宸茶繃鏈?, null));
    }

    Matcher matcher = IoTConstant.pattern.matcher(password);
    if (!matcher.matches()) {
      throw new OAuth2AuthenticationException(
          new OAuth2Error("invalid_grant", "瀵嗙爜涓繀椤诲寘鍚瓧姣嶃€佹暟瀛椼€佺壒娈婂瓧绗︼紝鑷冲皯8涓瓧绗︼紝鏈€澶?0涓瓧绗?, null));
    }

    // 鐙崰寮忕櫥褰曞垽鏂?    IoTUser user = ioTUserService.selectUserByUserName(username);
    if (ObjectUtil.isEmpty(user)) {
      stringRedisTemplate
          .opsForValue()
          .set(ipKey, String.valueOf(ipCount + 1), 60, TimeUnit.MINUTES);
      throw new OAuth2AuthenticationException(new OAuth2Error("invalid_grant", "鐢ㄦ埛鍚嶆垨瀵嗙爜閿欒", null));
    }
    if (IoTConstant.UN_NORMAL.toString().equals(user.getStatus())) {
      throw new OAuth2AuthenticationException(
          new OAuth2Error("invalid_grant", "鐢ㄦ埛宸插喕缁?璇疯仈绯荤鐞嗗憳瑙ｅ喕", null));
    }

    boolean isExclusive =
        "true".equals(JSONUtil.parseObj(user.getCfg()).getStr(IoTConstant.EXCLUSIVE_FIRST_LOGIN));
    if (isExclusive) {
      String loginedIp =
          stringRedisTemplate.opsForValue().get(IoTConstant.EXCLUSIVE_LOGIN + ":" + username);
      if (StrUtil.isNotBlank(loginedIp)) {
        throw new OAuth2AuthenticationException(
            new OAuth2Error("invalid_grant", "璐﹀彿宸茬櫥褰曪紝璇峰厛閫€鍑哄凡鐧诲綍鐨勮处鍙?IP锛? + loginedIp, null));
      }
    }

    UserDetails userDetails = userDetailsService.loadUserByUsername(username);
    // 娉ㄩ噴瀵嗙爜楠岃瘉锛屼笓娉ㄨВ鍐崇被鍨嬭浆鎹㈤棶棰?    BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    if (!passwordEncoder.matches(password, userDetails.getPassword())) {
      adminLogService.recordLogininfor(username, Constants.LOGIN_FAIL, "鐢ㄦ埛鍚嶆垨瀵嗙爜閿欒", null);
      stringRedisTemplate
          .opsForValue()
          .set(retryKey, String.valueOf(retryCount + 1), 10, TimeUnit.MINUTES);
      stringRedisTemplate
          .opsForValue()
          .set(ipKey, String.valueOf(ipCount + 1), 60, TimeUnit.MINUTES);
      throw new OAuth2AuthenticationException(new OAuth2Error("invalid_grant", "鐢ㄦ埛鍚嶆垨瀵嗙爜閿欒", null));
    }

    // 鐧诲綍鎴愬姛
    adminLogService.recordLogininfor(username, Constants.LOGIN_SUCCESS, "楠岃瘉鐮佺櫥褰曟垚鍔?, null);
    stringRedisTemplate.delete(retryKey);
    stringRedisTemplate.delete(ipKey);

    if (isExclusive) {
      stringRedisTemplate
          .opsForValue()
          .set(IoTConstant.EXCLUSIVE_LOGIN + ":" + username, ip, 1800, TimeUnit.SECONDS);
    }

    // 鐢熸垚 OAuth2 浠ょ墝
    UsernamePasswordAuthenticationToken userAuth =
        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
    DefaultOAuth2TokenContext.Builder tokenContextBuilder =
        DefaultOAuth2TokenContext.builder()
            .registeredClient(registeredClient)
            .principal(userAuth)
            .authorizationServerContext(AuthorizationServerContextHolder.getContext())
            .authorizationGrantType(OAuth2CaptchaAuthenticationToken.CAPTCHA_GRANT_TYPE)
            .authorizationGrant(captchaToken);

    OAuth2TokenContext tokenContext =
        tokenContextBuilder.tokenType(OAuth2TokenType.ACCESS_TOKEN).build();
    OAuth2Token generatedAccessToken = tokenGenerator.generate(tokenContext);
    if (generatedAccessToken == null) {
      throw new OAuth2AuthenticationException(new OAuth2Error("invalid_grant", "璇疯仈绯荤鐞嗗憳", null));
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
            .authorizationGrantType(OAuth2CaptchaAuthenticationToken.CAPTCHA_GRANT_TYPE)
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
    return OAuth2CaptchaAuthenticationToken.class.isAssignableFrom(authentication);
  }
}

