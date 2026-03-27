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

import cn.universal.persistence.entity.OAuth2ClientDetails;
import cn.universal.persistence.mapper.OauthClientDetailsMapper;
import java.time.Duration;
import java.util.Arrays;
import java.util.Collections;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@Primary
public class CustomClientRegistrationService implements RegisteredClientRepository {

  private static final Logger logger =
      LoggerFactory.getLogger(CustomClientRegistrationService.class);
  private String DEGAULT_CLIENT_ID = "web";
  private final OauthClientDetailsMapper oauthClientDetailsMapper;
  private final InMemoryRegisteredClientRepository fallbackRepository;

  public CustomClientRegistrationService(
      @Autowired(required = false) OauthClientDetailsMapper oauthClientDetailsMapper) {
    this.oauthClientDetailsMapper = oauthClientDetailsMapper;

    logger.info(
        "CustomClientRegistrationService 鍒濆鍖栵紝oauthClientDetailsMapper: {}",
        oauthClientDetailsMapper != null ? "鍙敤" : "涓嶅彲鐢?);

    // 鍒涘缓鍥為€€鐨勫唴瀛樺鎴风閰嶇疆锛屼繚鎸佷笌鍘熸湁绯荤粺鐨勫吋瀹规€?    RegisteredClient univIotClient =
        RegisteredClient.withId(UUID.randomUUID().toString())
            .clientId("web")
            .clientSecret("{noop}web")
            .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
            .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_POST)
            .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
            .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
            .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
            .authorizationGrantType(new AuthorizationGrantType("password"))
            .authorizationGrantType(new AuthorizationGrantType("captcha"))
            .authorizationGrantType(new AuthorizationGrantType("sms"))
            .redirectUri("http://127.0.0.1:8080/login/oauth2/code/cn-universal-client")
            .redirectUri("http://127.0.0.1:8080/authorized")
            .scope("read")
            .scope("write")
            .scope("all")
            .clientSettings(ClientSettings.builder().requireAuthorizationConsent(false).build())
            .tokenSettings(
                TokenSettings.builder()
                    .accessTokenTimeToLive(Duration.ofHours(1))
                    .refreshTokenTimeToLive(Duration.ofDays(30))
                    .build())
            .build();

    this.fallbackRepository = new InMemoryRegisteredClientRepository(univIotClient);
    logger.info("鍐呭瓨鍥為€€瀹㈡埛绔厤缃凡鍒涘缓锛宑lient_id: web");
  }

  @Override
  public void save(RegisteredClient registeredClient) {
    // 杩欓噷鍙互瀹炵幇淇濆瓨閫昏緫锛屾殏鏃朵笉瀹炵幇
  }

  @Override
  public RegisteredClient findById(String id) {
    logger.debug("鏌ユ壘瀹㈡埛绔?by ID: {}", id);

    // 棣栧厛灏濊瘯浠庢暟鎹簱鏌ユ壘,鎺掗櫎web
    if (oauthClientDetailsMapper != null && !DEGAULT_CLIENT_ID.equals(id)) {
      OAuth2ClientDetails clientDetails = findByClientIdFromDb(id);
      if (clientDetails != null) {
        logger.debug("浠庢暟鎹簱鎵惧埌瀹㈡埛绔? {}", clientDetails.getClientId());
        return convertToRegisteredClient(clientDetails);
      }
    }

    // 濡傛灉鏁版嵁搴撲腑娌℃湁鎵惧埌锛屽洖閫€鍒板唴瀛橀厤缃?    logger.debug("鏁版嵁搴撲腑娌℃湁鎵惧埌瀹㈡埛绔紝鍥為€€鍒板唴瀛橀厤缃?);
    return fallbackRepository.findById(id);
  }

  @Override
  public RegisteredClient findByClientId(String clientId) {
    logger.debug("鏌ユ壘瀹㈡埛绔?by ClientId: {}", clientId);

    // 棣栧厛灏濊瘯浠庢暟鎹簱鏌ユ壘
    if (oauthClientDetailsMapper != null && !DEGAULT_CLIENT_ID.equals(clientId)) {
      OAuth2ClientDetails clientDetails = findByClientIdFromDb(clientId);
      if (clientDetails != null) {
        logger.debug(
            "浠庢暟鎹簱鎵惧埌瀹㈡埛绔? {}, 鎺堟潈绫诲瀷: {}",
            clientDetails.getClientId(),
            clientDetails.getAuthorizedGrantTypes());
        return convertToRegisteredClient(clientDetails);
      } else {
        logger.debug("鏁版嵁搴撲腑娌℃湁鎵惧埌瀹㈡埛绔? {}", clientId);
      }
    } else {
      logger.debug("oauthClientDetailsMapper 涓嶅彲鐢紝璺宠繃鏁版嵁搴撴煡璇?);
    }

    // 濡傛灉鏁版嵁搴撲腑娌℃湁鎵惧埌锛屽洖閫€鍒板唴瀛橀厤缃?    logger.debug("鍥為€€鍒板唴瀛橀厤缃煡鎵惧鎴风: {}", clientId);
    RegisteredClient fallbackClient = fallbackRepository.findByClientId(clientId);
    if (fallbackClient != null) {
      logger.debug("浠庡唴瀛橀厤缃壘鍒板鎴风: {}", clientId);
    } else {
      logger.debug("鍐呭瓨閰嶇疆涓篃娌℃湁鎵惧埌瀹㈡埛绔? {}", clientId);
    }
    return fallbackClient;
  }

  private OAuth2ClientDetails findByClientIdFromDb(String clientId) {
    try {
      // 浣跨敤 selectOne 鏂规硶鏌ヨ
      OAuth2ClientDetails query = new OAuth2ClientDetails();
      query.setClientId(clientId);
      OAuth2ClientDetails result = oauthClientDetailsMapper.selectOne(query);
      logger.debug("鏁版嵁搴撴煡璇㈢粨鏋? {}", result != null ? "鎵惧埌" : "鏈壘鍒?);
      return result;
    } catch (Exception e) {
      logger.error("鏁版嵁搴撴煡璇㈠紓甯? {}", e.getMessage(), e);
      return null;
    }
  }

  private RegisteredClient convertToRegisteredClient(OAuth2ClientDetails clientDetails) {
    logger.debug("杞崲瀹㈡埛绔厤缃? {}", clientDetails.getClientId());

    // 瑙ｆ瀽鎺堟潈绫诲瀷
    Set<String> authorizedGrantTypes =
        parseCommaDelimitedString(clientDetails.getAuthorizedGrantTypes());

    // 瑙ｆ瀽浣滅敤鍩?    Set<String> scopes = parseCommaDelimitedString(clientDetails.getScope());

    // 瑙ｆ瀽閲嶅畾鍚慤RI
    Set<String> redirectUris = parseCommaDelimitedString(clientDetails.getWebServerRedirectUri());

    // 瑙ｆ瀽鏉冮檺
    Set<String> authorities = parseCommaDelimitedString(clientDetails.getAuthorities());

    logger.debug(
        "瑙ｆ瀽缁撴灉 - 鎺堟潈绫诲瀷: {}, 浣滅敤鍩? {}, 閲嶅畾鍚慤RI: {}", authorizedGrantTypes, scopes, redirectUris);

    // 妫€鏌ュ鎴风瀵嗛挜鏍煎紡
    String clientSecret = clientDetails.getClientSecret();
    logger.debug(
        "瀹㈡埛绔瘑閽? {}",
        clientSecret != null
            ? clientSecret.substring(0, Math.min(10, clientSecret.length())) + "..."
            : "null");

    // 澶勭悊涓嶅悓鏍煎紡鐨勫鎴风瀵嗛挜
    if (clientSecret != null && !DEGAULT_CLIENT_ID.equalsIgnoreCase(clientSecret)) {
      if (clientSecret.startsWith("$2a$")
          || clientSecret.startsWith("$2b$")
          || clientSecret.startsWith("$2y$")) {
        // BCrypt 鏍煎紡锛屾坊鍔?{bcrypt} 鍓嶇紑
        clientSecret = "{bcrypt}" + clientSecret;
        logger.debug(
            "娣诲姞 {bcrypt} 鍓嶇紑鍚庣殑瀹㈡埛绔瘑閽? {}",
            clientSecret.substring(0, Math.min(15, clientSecret.length())) + "...");
      } else if (!clientSecret.startsWith("{noop}")
          && !clientSecret.startsWith("{bcrypt}")
          && !clientSecret.startsWith("{pbkdf2}")
          && !clientSecret.startsWith("{scrypt}")) {
        // 鏄庢枃瀵嗙爜锛屾坊鍔?{noop} 鍓嶇紑
        clientSecret = "{noop}" + clientSecret;
        logger.debug(
            "娣诲姞 {noop} 鍓嶇紑鍚庣殑瀹㈡埛绔瘑閽? {}",
            clientSecret.substring(0, Math.min(15, clientSecret.length())) + "...");
      }
    }

    // 鏋勫缓瀹㈡埛绔缃?    ClientSettings.Builder clientSettingsBuilder =
        ClientSettings.builder()
            .requireAuthorizationConsent("1".equals(clientDetails.getAutoapprove()));

    // 鏋勫缓浠ょ墝璁剧疆
    TokenSettings.Builder tokenSettingsBuilder = TokenSettings.builder();
    if (clientDetails.getAccessTokenValidity() != null) {
      tokenSettingsBuilder.accessTokenTimeToLive(
          Duration.ofSeconds(clientDetails.getAccessTokenValidity()));
    }
    if (clientDetails.getRefreshTokenValidity() != null) {
      tokenSettingsBuilder.refreshTokenTimeToLive(
          Duration.ofSeconds(clientDetails.getRefreshTokenValidity()));
    }

    RegisteredClient registeredClient =
        RegisteredClient.withId(clientDetails.getClientId())
            .clientId(clientDetails.getClientId())
            .clientSecret(clientSecret)
            .clientAuthenticationMethods(
                authenticationMethods -> {
                  if (authorizedGrantTypes.contains("client_credentials")) {
                    authenticationMethods.add(ClientAuthenticationMethod.CLIENT_SECRET_BASIC);
                    authenticationMethods.add(ClientAuthenticationMethod.CLIENT_SECRET_POST);
                  }
                })
            .authorizationGrantTypes(
                authorizationGrantTypes -> {
                  if (authorizedGrantTypes.contains("password")) {
                    authorizationGrantTypes.add(AuthorizationGrantType.PASSWORD);
                  }
                  if (authorizedGrantTypes.contains("authorization_code")) {
                    authorizationGrantTypes.add(AuthorizationGrantType.AUTHORIZATION_CODE);
                  }
                  if (authorizedGrantTypes.contains("refresh_token")) {
                    authorizationGrantTypes.add(AuthorizationGrantType.REFRESH_TOKEN);
                  }
                  if (authorizedGrantTypes.contains("client_credentials")) {
                    authorizationGrantTypes.add(AuthorizationGrantType.CLIENT_CREDENTIALS);
                  }
                })
            .redirectUris(redirectUris::addAll)
            .scopes(scopes::addAll)
            .clientSettings(clientSettingsBuilder.build())
            .tokenSettings(tokenSettingsBuilder.build())
            .build();

    logger.debug(
        "鍒涘缓鐨?RegisteredClient: clientId={}, hasClientSecret={}, authMethods={}, grantTypes={}",
        registeredClient.getClientId(),
        registeredClient.getClientSecret() != null,
        registeredClient.getClientAuthenticationMethods(),
        registeredClient.getAuthorizationGrantTypes());

    return registeredClient;
  }

  private Set<String> parseCommaDelimitedString(String value) {
    if (!StringUtils.hasText(value)) {
      return Collections.emptySet();
    }
    return Arrays.stream(value.split(","))
        .map(String::trim)
        .filter(StringUtils::hasText)
        .collect(Collectors.toSet());
  }
}

