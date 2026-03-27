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

import cn.universal.security.health.IpWhitelistFilter;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * 榛樿瀹夊叏閰嶇疆绫? *
 * <p>鎻愪緵IoT骞冲彴鐨勫畨鍏ㄩ厤缃紝鍖呮嫭锛?- Spring Security 6.x 瀹夊叏杩囨护鍣ㄩ摼閰嶇疆 - 寮€鍙戠幆澧冨拰鐢熶骇鐜鐨勫畨鍏ㄧ瓥鐣?- JWT璁よ瘉鍜屾巿鏉冮厤缃?- CORS璺ㄥ煙閰嶇疆 -
 * IP鐧藉悕鍗曞拰璁块棶鎺у埗 - OAuth2璧勬簮鏈嶅姟鍣ㄩ厤缃? *
 * <p>鏀寔鍔ㄦ€佸垏鎹㈠紑鍙戝拰鐢熶骇鐜鐨勫畨鍏ㄧ瓥鐣ワ紝 纭繚鍦ㄤ笉鍚岀幆澧冧笅鎻愪緵閫傚綋鐨勫畨鍏ㄤ繚鎶ょ骇鍒€? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/1
 */
@Slf4j
@Configuration
@EnableWebSecurity
public class DefaultSecurityConfig {

  /** 鏄惁鍚敤鐢熶骇鐜瀹夊叏妯″紡 */
  @Value("${security.production.enabled:false}")
  private boolean productionSecurityEnabled;

  /** 鍏佽璁块棶鐨処P鍦板潃鍒楄〃锛堥€楀彿鍒嗛殧锛?*/
  @Value("${security.allowed.ips:}")
  private String allowedIps;

  /** 鍏佽璁块棶鐨勪富鏈哄悕鍒楄〃锛堥€楀彿鍒嗛殧锛?*/
  @Value("${security.allowed.hosts:}")
  private String allowedHosts;

  /** 鏄惁鍚敤Actuator绔偣璁块棶 */
  @Value("${security.actuator.enabled:false}")
  private boolean actuatorEnabled;

  /**
   * 瀵嗙爜缂栫爜鍣?   *
   * <p>浣跨敤Spring Security鎺ㄨ崘鐨勫鎵樺瘑鐮佺紪鐮佸櫒锛?鏀寔澶氱瀵嗙爜缂栫爜绠楁硶
   *
   * @return 瀵嗙爜缂栫爜鍣ㄥ疄渚?   */
  @Bean
  public PasswordEncoder passwordEncoder() {
    return PasswordEncoderFactories.createDelegatingPasswordEncoder();
  }

  /**
   * JWT璁よ瘉杞崲鍣?   *
   * <p>灏咼WT浠ょ墝涓殑瑙掕壊淇℃伅杞崲涓篠pring Security鐨勬潈闄愬璞?   *
   * @return JWT璁よ瘉杞崲鍣?   */
  @Bean
  public JwtAuthenticationConverter jwtAuthenticationConverter() {
    JwtAuthenticationConverter converter = new JwtAuthenticationConverter();

    // 璁剧疆鏉冮檺杞崲鍣?    converter.setJwtGrantedAuthoritiesConverter(
        jwt -> {
          Collection<GrantedAuthority> authorities = new ArrayList<>();
          List<String> roles = jwt.getClaimAsStringList("roles");
          if (roles != null) {
            for (String role : roles) {
              authorities.add(new SimpleGrantedAuthority(role));
            }
          }
          return authorities;
        });

    return converter;
  }

  /**
   * 榛樿瀹夊叏杩囨护鍣ㄩ摼
   *
   * <p>閰嶇疆Spring Security鐨勪富瑕佸畨鍏ㄨ繃婊ゅ櫒閾撅紝 鏍规嵁鐜閰嶇疆涓嶅悓鐨勫畨鍏ㄧ瓥鐣?   *
   * @param http HTTP瀹夊叏閰嶇疆瀵硅薄
   * @return 瀹夊叏杩囨护鍣ㄩ摼
   * @throws Exception 閰嶇疆寮傚父
   */
  @Bean
  @Order(2)
  public SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
    log.info("寮€濮嬮厤缃畨鍏ㄨ繃婊ゅ櫒閾?..");
    log.info("閰嶇疆瀹夊叏杩囨护鍣ㄩ摼锛岀敓浜х幆澧冨畨鍏ㄦā寮? {}", productionSecurityEnabled);

    if (productionSecurityEnabled) {
      log.info("閰嶇疆鐢熶骇鐜瀹夊叏...");
      configureProductionSecurity(http);
    } else {
      log.info("閰嶇疆寮€鍙戠幆澧冨畨鍏?..");
      configureDevelopmentSecurity(http);
    }

    log.info("瀹夊叏杩囨护鍣ㄩ摼閰嶇疆瀹屾垚");
    return http.build();
  }

  /**
   * 鐢熶骇鐜瀹夊叏閰嶇疆
   *
   * <p>閰嶇疆鐢熶骇鐜鐨勪弗鏍煎畨鍏ㄧ瓥鐣ワ紝鍖呮嫭锛?- 绂佺敤CSRF淇濇姢锛圓PI鏈嶅姟锛?- 鍚敤CORS璺ㄥ煙鏀寔 - 涓ユ牸鐨勭鐐硅闂帶鍒?- IP鐧藉悕鍗曡繃婊?- OAuth2璧勬簮鏈嶅姟鍣ㄩ厤缃?   *
   * @param http HTTP瀹夊叏閰嶇疆瀵硅薄
   * @throws Exception 閰嶇疆寮傚父
   */
  private void configureProductionSecurity(HttpSecurity http) throws Exception {
    http.csrf(AbstractHttpConfigurer::disable)
        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
        .authorizeHttpRequests(
            authz ->
                authz
                    // OAuth2鐩稿叧绔偣
                    .requestMatchers("/oauth2/**", "/oauth/**", "/getCaptchaCode")
                    .permitAll()
                    // IoT鐩稿叧绔偣 - 涓嶉渶瑕佹潈闄愰獙璇?                    .requestMatchers("/iot/**")
                    .permitAll()
                    // IoT鐩稿叧绔偣 - 涓嶉渶瑕佹潈闄愰獙璇?                    .requestMatchers("/magic/**")
                    .permitAll()
                    //
                    .requestMatchers("/dashboard/**")
                    .permitAll()
                    .requestMatchers("/emqx/**")
                    .permitAll()
                    .requestMatchers("/ct/aiot/**")
                    .permitAll()
                    // 娴嬭瘯鎺ュ彛
                    .requestMatchers("/test/**")
                    .permitAll()
                    .requestMatchers("/monitor/**")
                    .permitAll()
                    // 闈欐€佽祫婧?                    .requestMatchers(
                        "/js/**",
                        "/css/**",
                        "/images/**",
                        "/fonts/**",
                        "/upload/**",
                        "/MP*.txt",
                        "/callback/hik")
                    .permitAll()
                    // 鍋ュ悍妫€鏌ョ鐐?                    .requestMatchers("/actuator/health")
                    .permitAll()
                    // Actuator绔偣 - 闇€瑕佺壒娈婃潈闄?                    .requestMatchers("/actuator/**")
                    .access(this::hasActuatorAccess)
                    // 鍏朵粬鎵€鏈夎姹傛嫆缁?                    .anyRequest()
                    .denyAll())
        .oauth2ResourceServer(
            oauth2 ->
                oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())))
        .httpBasic(basic -> basic.disable())
        .formLogin(form -> form.disable())
        .addFilterBefore(new IpWhitelistFilter(allowedIps), BasicAuthenticationFilter.class);
  }

  /**
   * 寮€鍙戠幆澧冨畨鍏ㄩ厤缃?   *
   * <p>閰嶇疆寮€鍙戠幆澧冪殑瀹芥澗瀹夊叏绛栫暐锛屼究浜庡紑鍙戝拰璋冭瘯
   *
   * @param http HTTP瀹夊叏閰嶇疆瀵硅薄
   * @throws Exception 閰嶇疆寮傚父
   */
  private void configureDevelopmentSecurity(HttpSecurity http) throws Exception {
    http.csrf(AbstractHttpConfigurer::disable)
        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
        .authorizeHttpRequests(
            authz ->
                authz
                    .requestMatchers(
                        "/oauth2/**",
                        "/oauth/**",
                        "/api/oauth/**",
                        "/getCaptchaCode",
                        "/magic/**",
                        "/dashboard/**")
                    .permitAll()
                    // IoT鐩稿叧绔偣 - 涓嶉渶瑕佹潈闄愰獙璇?                    .requestMatchers("/iot/**", "/emqx/**")
                    .permitAll()
                    // 娴嬭瘯鍜岀洃鎺х偣
                    .requestMatchers("/test/**", "/monitor/**")
                    .permitAll()
                    .requestMatchers("/ct/aiot/**")
                    .permitAll()
                    // 鍓嶇鐩稿叧
                    .requestMatchers(
                        "/js/**",
                        "/css/**",
                        "/images/**",
                        "/fonts/**",
                        "/upload/**",
                        "/MP*.txt",
                        "/callback/hik")
                    .permitAll()
                    // spring
                    .requestMatchers("/actuator/**")
                    .permitAll()
                    // 鍏朵粬鐜
                    .anyRequest()
                    .authenticated())
        // 璁よ瘉鏈嶅姟鍣?        .oauth2ResourceServer(
            oauth2 ->
                oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())))
        .httpBasic(basic -> basic.disable())
        .formLogin(form -> form.disable());
  }

  /**
   * 妫€鏌P璁块棶鏉冮檺
   *
   * <p>楠岃瘉璇锋眰IP鏄惁鍦ㄥ厑璁哥殑IP鍒楄〃涓垨涓哄唴缃慖P
   *
   * @param authentication 璁よ瘉淇℃伅鎻愪緵鑰?   * @param context 璇锋眰鎺堟潈涓婁笅鏂?   * @return 鎺堟潈鍐崇瓥
   */
  private AuthorizationDecision hasValidIpAccess(
      Supplier<Authentication> authentication, RequestAuthorizationContext context) {
    HttpServletRequest request = context.getRequest();
    String clientIp = getClientIpAddress(request);
    log.info("妫€鏌P璁块棶鏉冮檺: {}", clientIp);

    boolean hasAccess = false;
    if (allowedIps == null || allowedIps.trim().isEmpty()) {
      hasAccess = isInternalNetwork(clientIp);
    } else {
      List<String> allowedIpList = Arrays.asList(allowedIps.split(","));
      hasAccess = allowedIpList.contains(clientIp) || isInternalNetwork(clientIp);
    }

    return new AuthorizationDecision(hasAccess);
  }

  /**
   * 妫€鏌ctuator璁块棶鏉冮檺
   *
   * <p>楠岃瘉鏄惁鍏佽璁块棶Actuator鐩戞帶绔偣
   *
   * @param authentication 璁よ瘉淇℃伅鎻愪緵鑰?   * @param context 璇锋眰鎺堟潈涓婁笅鏂?   * @return 鎺堟潈鍐崇瓥
   */
  private AuthorizationDecision hasActuatorAccess(
      Supplier<Authentication> authentication, RequestAuthorizationContext context) {
    if (!actuatorEnabled) {
      log.warn("Actuator璁块棶琚鐢?);
      return new AuthorizationDecision(false);
    }

    HttpServletRequest request = context.getRequest();
    String clientIp = getClientIpAddress(request);
    log.info("妫€鏌ctuator璁块棶鏉冮檺: {}", clientIp);

    // 鍙厑璁稿唴缃戣闂瓵ctuator
    boolean hasAccess = isInternalNetwork(clientIp);
    return new AuthorizationDecision(hasAccess);
  }

  /**
   * 鍒ゆ柇鏄惁涓哄唴缃慖P
   *
   * <p>妫€鏌P鍦板潃鏄惁灞炰簬鍐呯綉鍦板潃娈?   *
   * @param ip IP鍦板潃
   * @return 鏄惁涓哄唴缃慖P
   */
  private boolean isInternalNetwork(String ip) {
    if (ip == null) {
      return false;
    }

    // 鍐呯綉IP娈?    return ip.startsWith("127.")
        || // 鏈湴鍥炵幆
        ip.startsWith("10.")
        || // A绫诲唴缃?        ip.startsWith("172.16.")
        || // B绫诲唴缃?        ip.startsWith("172.17.")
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
        || ip.startsWith("192.168."); // C绫诲唴缃?  }

  /** 鑾峰彇瀹㈡埛绔湡瀹濱P */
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

  /** CORS閰嶇疆 */
  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOriginPatterns(Arrays.asList("*"));
    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    configuration.setAllowedHeaders(Arrays.asList("*"));
    configuration.setAllowCredentials(true);

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
  }
}

