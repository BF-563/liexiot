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
package cn.universal.web.service;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import cn.hutool.core.date.DateUtil;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.IoTUserApplication;
import cn.universal.web.dto.EmqxAuthRequest;
import cn.universal.web.dto.EmqxAuthResponse;
import cn.universal.web.service.impl.EmqxAuthServiceImpl;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * EMQX 璁よ瘉鏈嶅姟娴嬭瘯绫? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("EMQX 璁よ瘉鏈嶅姟娴嬭瘯")
class EmqxAuthServiceTest {

  @Mock private EmqxAuthQueryService emqxAuthQueryService;

  @Mock private EmqxAuthLogService emqxAuthLogService;
  @Mock private BCryptPasswordEncoder bCryptPasswordEncoder;

  private EmqxAuthServiceImpl emqxAuthService;

  private EmqxAuthRequest validRequest;
  private IoTProduct validProduct;
  private IoTUserApplication validApplication;
  private IoTUser validUser;

  @BeforeEach
  void setUp() {
    // 鍒涘缓鏈嶅姟瀹炰緥锛堟瀯閫犲櫒娉ㄥ叆锛?    emqxAuthService = new EmqxAuthServiceImpl(emqxAuthQueryService, emqxAuthLogService);

    // 璁剧疆鏈夋晥鐨勮璇佽姹?    validRequest = new EmqxAuthRequest();
    validRequest.setUsername("test_user");
    validRequest.setPassword("test_password");
    validRequest.setClientid("test_client");
    validRequest.setIp_address("127.0.0.1");

    // 璁剧疆鏈夋晥鐨勪骇鍝?    validProduct =
        IoTProduct.builder()
            .productKey("test_product_key")
            .productSecret("test_product_secret")
            .name("娴嬭瘯浜у搧")
            .state((byte) 0)
            .isDeleted(0)
            .build();

    // 璁剧疆鏈夋晥鐨勫簲鐢?    validApplication =
        IoTUserApplication.builder()
            .appId("test_app_id")
            .appSecret("test_app_secret")
            .appName("娴嬭瘯搴旂敤")
            .appStatus(0)
            .deleted(0)
            .validEndDate(new Date(System.currentTimeMillis() + 86400000)) // 鏄庡ぉ杩囨湡
            .mqttEnable(true)
            .build();

    // 璁剧疆鏈夋晥鐨勭敤鎴?    validUser =
        IoTUser.builder()
            .username("test_user")
            .password("test_password")
            .status("0")
            .deleted(0)
            .build();
  }

  @Test
  @DisplayName("娴嬭瘯閰嶇疆璐﹀彿璁よ瘉鎴愬姛")
  void testAdminAuthenticationSuccess() {
    // 鍑嗗娴嬭瘯鏁版嵁
    EmqxAuthRequest request = new EmqxAuthRequest();
    request.setUsername("admin");
    request.setPassword("admin123456");
    request.setClientid("test_client");
    request.setIp_address("127.0.0.1");

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response = emqxAuthService.authenticate(request);

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("allow", response.getResult());
    assertFalse(response.getIs_superuser());
    assertNotNull(response.getAcl());
    assertEquals(3, response.getAcl().size());

    // 楠岃瘉璁㈤槄鏉冮檺
    assertTrue(
        response.getAcl().stream()
            .anyMatch(
                acl ->
                    acl.getTopic().equals("$thing/#")
                        && acl.getPermission().equals("allow")
                        && acl.getAction().equals("subscribe")));

    assertTrue(
        response.getAcl().stream()
            .anyMatch(
                acl ->
                    acl.getTopic().equals("$ota/#")
                        && acl.getPermission().equals("allow")
                        && acl.getAction().equals("subscribe")));

    // 楠岃瘉鍙戝竷鏉冮檺
    assertTrue(
        response.getAcl().stream()
            .anyMatch(
                acl ->
                    acl.getTopic().equals("$thing/down/#")
                        && acl.getPermission().equals("allow")
                        && acl.getAction().equals("publish")));

    // 楠岃瘉璋冪敤
    verify(emqxAuthLogService)
        .logAuthResult(anyString(), anyString(), anyString(), eq("ADMIN"), eq("allow"));
  }

  @Test
  @DisplayName("娴嬭瘯浜у搧璁よ瘉鎴愬姛")
  void testProductAuthenticationSuccess() {
    // 鍑嗗娴嬭瘯鏁版嵁
    EmqxAuthRequest request = new EmqxAuthRequest();
    request.setUsername("test_product_key");
    request.setPassword("test_product_secret");
    request.setClientid("test_client");
    request.setIp_address("127.0.0.1");

    // Mock 鏌ヨ鏈嶅姟
    when(emqxAuthQueryService.queryProductByKey("test_product_key")).thenReturn(validProduct);

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response =
        emqxAuthService.authenticateProduct("test_product_key", "test_product_secret");

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("allow", response.getResult());
    assertFalse(response.getIs_superuser());
    assertNotNull(response.getAcl());
    assertEquals(1, response.getAcl().size());
    assertEquals("$product/test_product_key/#", response.getAcl().get(0).getTopic());
    assertEquals("allow", response.getAcl().get(0).getPermission());
    assertEquals("all", response.getAcl().get(0).getAction());

    // 楠岃瘉璋冪敤
    verify(emqxAuthQueryService).queryProductByKey("test_product_key");
    verify(emqxAuthLogService)
        .logAuthResult(anyString(), anyString(), anyString(), eq("PRODUCT"), eq("allow"));
  }

  @Test
  @DisplayName("娴嬭瘯閰嶇疆璐﹀彿璁よ瘉澶辫触 - 鐢ㄦ埛鍚嶉敊璇?)
  void testAdminAuthenticationFailure_WrongUsername() {
    // 鍑嗗娴嬭瘯鏁版嵁
    EmqxAuthRequest request = new EmqxAuthRequest();
    request.setUsername("wrong_admin");
    request.setPassword("admin123456");
    request.setClientid("test_client");
    request.setIp_address("127.0.0.1");

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response = emqxAuthService.authenticate(request);

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("deny", response.getResult());
  }

  @Test
  @DisplayName("娴嬭瘯閰嶇疆璐﹀彿璁よ瘉澶辫触 - 瀵嗙爜閿欒")
  void testAdminAuthenticationFailure_WrongPassword() {
    // 鍑嗗娴嬭瘯鏁版嵁
    EmqxAuthRequest request = new EmqxAuthRequest();
    request.setUsername("admin");
    request.setPassword("wrong_password");
    request.setClientid("test_client");
    request.setIp_address("127.0.0.1");

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response = emqxAuthService.authenticate(request);

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("deny", response.getResult());
  }

  @Test
  @DisplayName("娴嬭瘯浜у搧璁よ瘉澶辫触 - 浜у搧涓嶅瓨鍦?)
  void testProductAuthenticationFailure_ProductNotFound() {
    // Mock 鏌ヨ鏈嶅姟杩斿洖绌?    when(emqxAuthQueryService.queryProductByKey("nonexistent_product")).thenReturn(null);

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response =
        emqxAuthService.authenticateProduct("nonexistent_product", "any_password");

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("deny", response.getResult());

    // 楠岃瘉璋冪敤
    verify(emqxAuthQueryService).queryProductByKey("nonexistent_product");
  }

  @Test
  @DisplayName("娴嬭瘯浜у搧璁よ瘉澶辫触 - 浜у搧宸插仠鐢?)
  void testProductAuthenticationFailure_ProductDisabled() {
    // 璁剧疆鍋滅敤鐨勪骇鍝?    IoTProduct disabledProduct =
        IoTProduct.builder()
            .productKey("disabled_product")
            .productSecret("test_secret")
            .state((byte) 1) // 宸插仠鐢?            .isDeleted(0)
            .build();

    when(emqxAuthQueryService.queryProductByKey("disabled_product")).thenReturn(disabledProduct);

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response =
        emqxAuthService.authenticateProduct("disabled_product", "test_secret");

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("deny", response.getResult());

    // 楠岃瘉璋冪敤
    verify(emqxAuthQueryService).queryProductByKey("disabled_product");
  }

  @Test
  @DisplayName("娴嬭瘯浜у搧璁よ瘉澶辫触 - 浜у搧宸插垹闄?)
  void testProductAuthenticationFailure_ProductDeleted() {
    // 璁剧疆宸插垹闄ょ殑浜у搧
    IoTProduct deletedProduct =
        IoTProduct.builder()
            .productKey("deleted_product")
            .productSecret("test_secret")
            .state((byte) 0)
            .isDeleted(1) // 宸插垹闄?            .build();

    when(emqxAuthQueryService.queryProductByKey("deleted_product")).thenReturn(deletedProduct);

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response =
        emqxAuthService.authenticateProduct("deleted_product", "test_secret");

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("deny", response.getResult());

    // 楠岃瘉璋冪敤
    verify(emqxAuthQueryService).queryProductByKey("deleted_product");
  }

  @Test
  @DisplayName("娴嬭瘯浜у搧璁よ瘉澶辫触 - 瀵嗛挜閿欒")
  void testProductAuthenticationFailure_WrongSecret() {
    when(emqxAuthQueryService.queryProductByKey("test_product_key")).thenReturn(validProduct);

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response =
        emqxAuthService.authenticateProduct("test_product_key", "wrong_secret");

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("deny", response.getResult());

    // 楠岃瘉璋冪敤
    verify(emqxAuthQueryService).queryProductByKey("test_product_key");
  }

  @Test
  @DisplayName("娴嬭瘯搴旂敤璁よ瘉鎴愬姛")
  void testApplicationAuthenticationSuccess() {
    // Mock 鏌ヨ鏈嶅姟
    when(emqxAuthQueryService.queryApplicationById("test_app_id")).thenReturn(validApplication);

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response =
        emqxAuthService.authenticateApplication("test_app_id", "test_app_secret");

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("allow", response.getResult());
    assertFalse(response.getIs_superuser());
    assertNotNull(response.getAcl());
    assertEquals(1, response.getAcl().size());
    assertEquals("$test_app_id", response.getAcl().get(0).getTopic());
    assertEquals("allow", response.getAcl().get(0).getPermission());
    assertEquals("subscribe", response.getAcl().get(0).getAction());

    // 楠岃瘉璋冪敤
    verify(emqxAuthQueryService).queryApplicationById("test_app_id");
    verify(emqxAuthLogService)
        .logAuthResult(anyString(), anyString(), anyString(), eq("APPLICATION"), eq("allow"));
  }

  @Test
  @DisplayName("娴嬭瘯搴旂敤璁よ瘉澶辫触 - 搴旂敤涓嶅瓨鍦?)
  void testApplicationAuthenticationFailure_AppNotFound() {
    when(emqxAuthQueryService.queryApplicationById("nonexistent_app")).thenReturn(null);

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response =
        emqxAuthService.authenticateApplication("nonexistent_app", "any_secret");

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("deny", response.getResult());

    // 楠岃瘉璋冪敤
    verify(emqxAuthQueryService).queryApplicationById("nonexistent_app");
  }

  @Test
  @DisplayName("娴嬭瘯搴旂敤璁よ瘉澶辫触 - 搴旂敤宸插仠鐢?)
  void testApplicationAuthenticationFailure_AppDisabled() {
    // 璁剧疆鍋滅敤鐨勫簲鐢?    IoTUserApplication disabledApp =
        IoTUserApplication.builder()
            .appId("disabled_app")
            .appSecret("test_secret")
            .appStatus(1) // 宸插仠鐢?            .deleted(0)
            .mqttEnable(true)
            .build();

    when(emqxAuthQueryService.queryApplicationById("disabled_app")).thenReturn(disabledApp);

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response =
        emqxAuthService.authenticateApplication("disabled_app", "test_secret");

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("deny", response.getResult());

    // 楠岃瘉璋冪敤
    verify(emqxAuthQueryService).queryApplicationById("disabled_app");
  }

  @Test
  @DisplayName("娴嬭瘯搴旂敤璁よ瘉澶辫触 - 搴旂敤宸茶繃鏈?)
  void testApplicationAuthenticationFailure_AppExpired() {
    // 璁剧疆宸茶繃鏈熺殑搴旂敤
    IoTUserApplication expiredApp =
        IoTUserApplication.builder()
            .appId("expired_app")
            .appSecret("test_secret")
            .appStatus(0)
            .deleted(0)
            .validEndDate(new Date(System.currentTimeMillis() - 86400000)) // 鏄ㄥぉ杩囨湡
            .mqttEnable(true)
            .build();

    when(emqxAuthQueryService.queryApplicationById("expired_app")).thenReturn(expiredApp);

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response =
        emqxAuthService.authenticateApplication("expired_app", "test_secret");

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("deny", response.getResult());

    // 楠岃瘉璋冪敤
    verify(emqxAuthQueryService).queryApplicationById("expired_app");
  }

  @Test
  @DisplayName("娴嬭瘯搴旂敤璁よ瘉澶辫触 - MQTT鏈惎鐢?)
  void testApplicationAuthenticationFailure_MqttDisabled() {
    // 璁剧疆MQTT鏈惎鐢ㄧ殑搴旂敤
    IoTUserApplication mqttDisabledApp =
        IoTUserApplication.builder()
            .appId("mqtt_disabled_app")
            .appSecret("test_secret")
            .appStatus(0)
            .deleted(0)
            .validEndDate(new Date(System.currentTimeMillis() + 86400000))
            .mqttEnable(false) // MQTT鏈惎鐢?            .build();

    when(emqxAuthQueryService.queryApplicationById("mqtt_disabled_app"))
        .thenReturn(mqttDisabledApp);

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response =
        emqxAuthService.authenticateApplication("mqtt_disabled_app", "test_secret");

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("deny", response.getResult());

    // 楠岃瘉璋冪敤
    verify(emqxAuthQueryService).queryApplicationById("mqtt_disabled_app");
  }

  @Test
  @DisplayName("娴嬭瘯搴旂敤璁よ瘉澶辫触 - 瀵嗛挜閿欒")
  void testApplicationAuthenticationFailure_WrongSecret() {
    when(emqxAuthQueryService.queryApplicationById("test_app_id")).thenReturn(validApplication);

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response =
        emqxAuthService.authenticateApplication("test_app_id", "wrong_secret");

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("deny", response.getResult());

    // 楠岃瘉璋冪敤
    verify(emqxAuthQueryService).queryApplicationById("test_app_id");
  }

  @Test
  @DisplayName("娴嬭瘯鐢ㄦ埛璁よ瘉鎴愬姛")
  void testUserAuthenticationSuccess() {
    // 璁剧疆鍏宠仈鐨勫簲鐢ㄥ垪琛?    List<IoTUserApplication> userApps =
        Arrays.asList(
            IoTUserApplication.builder().appId("app1").build(),
            IoTUserApplication.builder().appId("app2").build());

    // Mock 鏌ヨ鏈嶅姟
    when(emqxAuthQueryService.queryUserByUsername("test_user")).thenReturn(validUser);
    when(emqxAuthQueryService.queryApplicationsByUnionId("test_user")).thenReturn(userApps);

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response = emqxAuthService.authenticateUser("test_user", "test_password");

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("allow", response.getResult());
    assertFalse(response.getIs_superuser());
    assertNotNull(response.getAcl());
    assertEquals(2, response.getAcl().size());

    // 楠岃瘉ACL瑙勫垯
    assertTrue(response.getAcl().stream().anyMatch(acl -> acl.getTopic().equals("$app1")));
    assertTrue(response.getAcl().stream().anyMatch(acl -> acl.getTopic().equals("$app2")));

    // 楠岃瘉璋冪敤
    verify(emqxAuthQueryService).queryUserByUsername("test_user");
    verify(emqxAuthQueryService).queryApplicationsByUnionId("test_user");
    verify(emqxAuthLogService)
        .logAuthResult(anyString(), anyString(), anyString(), eq("USER"), eq("allow"));
  }

  @Test
  @DisplayName("娴嬭瘯鐢ㄦ埛璁よ瘉澶辫触 - 鐢ㄦ埛涓嶅瓨鍦?)
  void testUserAuthenticationFailure_UserNotFound() {
    when(emqxAuthQueryService.queryUserByUsername("nonexistent_user")).thenReturn(null);

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response =
        emqxAuthService.authenticateUser("nonexistent_user", "any_password");

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("deny", response.getResult());

    // 楠岃瘉璋冪敤
    verify(emqxAuthQueryService).queryUserByUsername("nonexistent_user");
  }

  @Test
  @DisplayName("娴嬭瘯鐢ㄦ埛璁よ瘉澶辫触 - 瀵嗙爜閿欒")
  void testUserAuthenticationFailure_WrongPassword() {
    when(emqxAuthQueryService.queryUserByUsername("test_user")).thenReturn(validUser);

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response = emqxAuthService.authenticateUser("test_user", "wrong_password");

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("deny", response.getResult());

    // 楠岃瘉璋冪敤
    verify(emqxAuthQueryService).queryUserByUsername("test_user");
  }

  @Test
  @DisplayName("娴嬭瘯鐢ㄦ埛璁よ瘉澶辫触 - 鏈叧鑱斿簲鐢?)
  void testUserAuthenticationFailure_NoAssociatedApps() {
    when(emqxAuthQueryService.queryUserByUsername("test_user")).thenReturn(validUser);
    when(emqxAuthQueryService.queryApplicationsByUnionId("test_user")).thenReturn(null);

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response = emqxAuthService.authenticateUser("test_user", "test_password");

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("deny", response.getResult());

    // 楠岃瘉璋冪敤
    verify(emqxAuthQueryService).queryUserByUsername("test_user");
    verify(emqxAuthQueryService).queryApplicationsByUnionId("test_user");
  }

  @Test
  @DisplayName("娴嬭瘯鐢ㄦ埛璁よ瘉澶辫触 - 鍏宠仈搴旂敤鍒楄〃涓虹┖")
  void testUserAuthenticationFailure_EmptyAssociatedApps() {
    when(emqxAuthQueryService.queryUserByUsername("test_user")).thenReturn(validUser);
    when(emqxAuthQueryService.queryApplicationsByUnionId("test_user")).thenReturn(Arrays.asList());

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response = emqxAuthService.authenticateUser("test_user", "test_password");

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("deny", response.getResult());

    // 楠岃瘉璋冪敤
    verify(emqxAuthQueryService).queryUserByUsername("test_user");
    verify(emqxAuthQueryService).queryApplicationsByUnionId("test_user");
  }

  @Test
  @DisplayName("娴嬭瘯缁煎悎璁よ瘉娴佺▼ - 浜у搧璁よ瘉浼樺厛")
  void testComprehensiveAuthentication_ProductFirst() {
    // 璁剧疆浜у搧璁よ瘉璇锋眰
    EmqxAuthRequest request = new EmqxAuthRequest();
    request.setUsername("test_product_key");
    request.setPassword("test_product_secret");
    request.setClientid("test_client");
    request.setIp_address("127.0.0.1");

    // Mock 鏌ヨ鏈嶅姟
    when(emqxAuthQueryService.queryProductByKey("test_product_key")).thenReturn(validProduct);

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response = emqxAuthService.authenticate(request);

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("allow", response.getResult());
    assertNotNull(response.getAcl());
    assertEquals(1, response.getAcl().size());

    // 楠岃瘉璋冪敤
    verify(emqxAuthQueryService).queryProductByKey("test_product_key");
    verify(emqxAuthQueryService, never()).queryApplicationById(anyString());
    verify(emqxAuthQueryService, never()).queryUserByUsername(anyString());
  }

  @Test
  @DisplayName("娴嬭瘯缁煎悎璁よ瘉娴佺▼ - 搴旂敤璁よ瘉娆′箣")
  void testComprehensiveAuthentication_ApplicationSecond() {
    // 璁剧疆搴旂敤璁よ瘉璇锋眰锛堜骇鍝佽璇佸け璐ワ級
    EmqxAuthRequest request = new EmqxAuthRequest();
    request.setUsername("test_app_id");
    request.setPassword("test_app_secret");
    request.setClientid("test_client");
    request.setIp_address("127.0.0.1");

    // Mock 鏌ヨ鏈嶅姟
    when(emqxAuthQueryService.queryProductByKey("test_app_id")).thenReturn(null); // 浜у搧涓嶅瓨鍦?    when(emqxAuthQueryService.queryApplicationById("test_app_id")).thenReturn(validApplication);

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response = emqxAuthService.authenticate(request);

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("allow", response.getResult());
    assertNotNull(response.getAcl());
    assertEquals(1, response.getAcl().size());

    // 楠岃瘉璋冪敤
    verify(emqxAuthQueryService).queryProductByKey("test_app_id");
    verify(emqxAuthQueryService).queryApplicationById("test_app_id");
    verify(emqxAuthQueryService, never()).queryUserByUsername(anyString());
  }

  @Test
  @DisplayName("娴嬭瘯缁煎悎璁よ瘉娴佺▼ - 鐢ㄦ埛璁よ瘉鏈€鍚?)
  void testComprehensiveAuthentication_UserLast() {
    // 璁剧疆鐢ㄦ埛璁よ瘉璇锋眰锛堜骇鍝佸拰搴旂敤璁よ瘉閮藉け璐ワ級
    EmqxAuthRequest request = new EmqxAuthRequest();
    request.setUsername("test_user");
    request.setPassword("test_password");
    request.setClientid("test_client");
    request.setIp_address("127.0.0.1");

    List<IoTUserApplication> userApps =
        Arrays.asList(IoTUserApplication.builder().appId("app1").build());

    // Mock 鏌ヨ鏈嶅姟
    when(emqxAuthQueryService.queryProductByKey("test_user")).thenReturn(null); // 浜у搧涓嶅瓨鍦?    when(emqxAuthQueryService.queryApplicationById("test_user")).thenReturn(null); // 搴旂敤涓嶅瓨鍦?    when(emqxAuthQueryService.queryUserByUsername("test_user")).thenReturn(validUser);
    when(emqxAuthQueryService.queryApplicationsByUnionId("test_user")).thenReturn(userApps);

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response = emqxAuthService.authenticate(request);

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("allow", response.getResult());
    assertNotNull(response.getAcl());
    assertEquals(1, response.getAcl().size());

    // 楠岃瘉璋冪敤
    verify(emqxAuthQueryService).queryProductByKey("test_user");
    verify(emqxAuthQueryService).queryApplicationById("test_user");
    verify(emqxAuthQueryService).queryUserByUsername("test_user");
    verify(emqxAuthQueryService).queryApplicationsByUnionId("test_user");
  }

  @Test
  @DisplayName("娴嬭瘯缁煎悎璁よ瘉娴佺▼ - 鎵€鏈夎璇佹柟寮忛兘澶辫触")
  void testComprehensiveAuthentication_AllFailed() {
    // 璁剧疆鏃犳晥鐨勮璇佽姹?    EmqxAuthRequest request = new EmqxAuthRequest();
    request.setUsername("invalid_user");
    request.setPassword("invalid_password");
    request.setClientid("test_client");
    request.setIp_address("127.0.0.1");

    // Mock 鏌ヨ鏈嶅姟閮借繑鍥炵┖
    when(emqxAuthQueryService.queryProductByKey("invalid_user")).thenReturn(null);
    when(emqxAuthQueryService.queryApplicationById("invalid_user")).thenReturn(null);
    when(emqxAuthQueryService.queryUserByUsername("invalid_user")).thenReturn(null);

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response = emqxAuthService.authenticate(request);

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("deny", response.getResult());

    // 楠岃瘉璋冪敤
    verify(emqxAuthQueryService).queryProductByKey("invalid_user");
    verify(emqxAuthQueryService).queryApplicationById("invalid_user");
    verify(emqxAuthQueryService).queryUserByUsername("invalid_user");
  }

  @Test
  @DisplayName("娴嬭瘯寮傚父澶勭悊 - 鏌ヨ鏈嶅姟寮傚父")
  void testExceptionHandling_QueryServiceException() {
    // 璁剧疆浜у搧璁よ瘉璇锋眰
    EmqxAuthRequest request = new EmqxAuthRequest();
    request.setUsername("test_product_key");
    request.setPassword("test_product_secret");
    request.setClientid("test_client");
    request.setIp_address("127.0.0.1");

    // Mock 鏌ヨ鏈嶅姟鎶涘嚭寮傚父
    when(emqxAuthQueryService.queryProductByKey("test_product_key"))
        .thenThrow(new RuntimeException("鏁版嵁搴撹繛鎺ュけ璐?));

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response = emqxAuthService.authenticate(request);

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("deny", response.getResult());

    // 楠岃瘉璋冪敤
    verify(emqxAuthQueryService).queryProductByKey("test_product_key");
  }

  @Test
  @DisplayName("娴嬭瘯杈圭晫鎯呭喌 - 绌虹敤鎴峰悕")
  void testEdgeCase_EmptyUsername() {
    // 璁剧疆绌虹敤鎴峰悕鐨勮姹?    EmqxAuthRequest request = new EmqxAuthRequest();
    request.setUsername("");
    request.setPassword("test_password");
    request.setClientid("test_client");
    request.setIp_address("127.0.0.1");

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response = emqxAuthService.authenticate(request);

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("deny", response.getResult());

    // 楠岃瘉娌℃湁璋冪敤鏌ヨ鏈嶅姟
    verify(emqxAuthQueryService, never()).queryProductByKey(anyString());
    verify(emqxAuthQueryService, never()).queryApplicationById(anyString());
    verify(emqxAuthQueryService, never()).queryUserByUsername(anyString());
  }

  @Test
  @DisplayName("娴嬭瘯杈圭晫鎯呭喌 - 绌哄瘑鐮?)
  void testEdgeCase_EmptyPassword() {
    // 璁剧疆绌哄瘑鐮佺殑璇锋眰
    EmqxAuthRequest request = new EmqxAuthRequest();
    request.setUsername("test_user");
    request.setPassword("");
    request.setClientid("test_client");
    request.setIp_address("127.0.0.1");

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response = emqxAuthService.authenticate(request);

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("deny", response.getResult());

    // 楠岃瘉娌℃湁璋冪敤鏌ヨ鏈嶅姟
    verify(emqxAuthQueryService, never()).queryProductByKey(anyString());
    verify(emqxAuthQueryService, never()).queryApplicationById(anyString());
    verify(emqxAuthQueryService, never()).queryUserByUsername(anyString());
  }

  @Test
  @DisplayName("娴嬭瘯杈圭晫鎯呭喌 - 绌鸿姹傚璞?)
  void testEdgeCase_NullRequest() {
    // 鎵ц娴嬭瘯
    EmqxAuthResponse response = emqxAuthService.authenticate(null);

    // 楠岃瘉缁撴灉
    assertNotNull(response);
    assertEquals("deny", response.getResult());

    // 楠岃瘉娌℃湁璋冪敤鏌ヨ鏈嶅姟
    verify(emqxAuthQueryService, never()).queryProductByKey(anyString());
    verify(emqxAuthQueryService, never()).queryApplicationById(anyString());
    verify(emqxAuthQueryService, never()).queryUserByUsername(anyString());
  }

  @Test
  @DisplayName("娴嬭瘯ACL瑙勫垯鏋勫缓 - 浜у搧鏉冮檺")
  void testAclRuleBuilding_Product() {
    // 閫氳繃鍙嶅皠璋冪敤绉佹湁鏂规硶
    EmqxAuthResponse response =
        emqxAuthService.authenticateProduct("test_product_key", "test_product_secret");

    // 楠岃瘉ACL瑙勫垯
    assertNotNull(response.getAcl());
    assertEquals(1, response.getAcl().size());

    EmqxAuthResponse.AclRule rule = response.getAcl().get(0);
    assertEquals("$product/test_product_key/#", rule.getTopic());
    assertEquals("allow", rule.getPermission());
    assertEquals("all", rule.getAction());
  }

  @Test
  @DisplayName("娴嬭瘯ACL瑙勫垯鏋勫缓 - 搴旂敤鏉冮檺")
  void testAclRuleBuilding_Application() {
    // 閫氳繃鍙嶅皠璋冪敤绉佹湁鏂规硶
    EmqxAuthResponse response =
        emqxAuthService.authenticateApplication("test_app_id", "test_app_secret");

    // 楠岃瘉ACL瑙勫垯
    assertNotNull(response.getAcl());
    assertEquals(1, response.getAcl().size());

    EmqxAuthResponse.AclRule rule = response.getAcl().get(0);
    assertEquals("$test_app_id", rule.getTopic());
    assertEquals("allow", rule.getPermission());
    assertEquals("subscribe", rule.getAction());
  }

  @Test
  @DisplayName("娴嬭瘯ACL瑙勫垯鏋勫缓 - 鐢ㄦ埛鏉冮檺")
  void testAclRuleBuilding_User() {
    // 璁剧疆鍏宠仈鐨勫簲鐢ㄥ垪琛?    List<IoTUserApplication> userApps =
        Arrays.asList(
            IoTUserApplication.builder().appId("app1").build(),
            IoTUserApplication.builder().appId("app2").build());

    when(emqxAuthQueryService.queryUserByUsername("test_user")).thenReturn(validUser);
    when(emqxAuthQueryService.queryApplicationsByUnionId("test_user")).thenReturn(userApps);

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response = emqxAuthService.authenticateUser("test_user", "test_password");

    // 楠岃瘉ACL瑙勫垯
    assertNotNull(response.getAcl());
    assertEquals(2, response.getAcl().size());

    // 楠岃瘉鎵€鏈夊簲鐢ㄧ殑鏉冮檺瑙勫垯
    assertTrue(
        response.getAcl().stream()
            .allMatch(
                rule ->
                    rule.getPermission().equals("allow") && rule.getAction().equals("subscribe")));

    assertTrue(response.getAcl().stream().anyMatch(rule -> rule.getTopic().equals("$app1")));
    assertTrue(response.getAcl().stream().anyMatch(rule -> rule.getTopic().equals("$app2")));
  }

  @Test
  void testUserAuthenticationSuccess_WithMultipleApplications() {
    // 鍑嗗娴嬭瘯鏁版嵁
    String username = "testuser";
    String password = "password123";

    IoTUser user = new IoTUser();
    user.setUsername(username);
    user.setPassword(bCryptPasswordEncoder.encode(password));

    IoTUserApplication app1 = new IoTUserApplication();
    app1.setAppId("abc");
    app1.setAppName("App ABC");

    IoTUserApplication app2 = new IoTUserApplication();
    app2.setAppId("bdc");
    app2.setAppName("App BDC");

    List<IoTUserApplication> applications = Arrays.asList(app1, app2);

    // Mock 鏈嶅姟璋冪敤
    when(emqxAuthQueryService.queryUserByUsername(username)).thenReturn(user);
    when(emqxAuthQueryService.queryApplicationsByUnionId(username)).thenReturn(applications);

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response = emqxAuthService.authenticateUser(username, password);

    // 楠岃瘉缁撴灉
    assertThat(response.getResult()).isEqualTo("allow");
    assertThat(response.getIs_superuser()).isFalse();
    assertThat(response.getAcl()).hasSize(3); // 2涓闃呮潈闄?+ 1涓彂甯冩嫆缁濇潈闄?
    // 楠岃瘉璁㈤槄鏉冮檺
    List<EmqxAuthResponse.AclRule> subscribeRules =
        response.getAcl().stream()
            .filter(rule -> "subscribe".equals(rule.getAction()))
            .collect(Collectors.toList());

    assertThat(subscribeRules).hasSize(2);
    assertThat(subscribeRules)
        .anyMatch(
            rule -> rule.getTopic().equals("$thing/abc") && "allow".equals(rule.getPermission()));
    assertThat(subscribeRules)
        .anyMatch(
            rule -> rule.getTopic().equals("$thing/bdc") && "allow".equals(rule.getPermission()));

    // 楠岃瘉鍙戝竷鎷掔粷鏉冮檺
    List<EmqxAuthResponse.AclRule> publishDenyRules =
        response.getAcl().stream()
            .filter(
                rule -> "publish".equals(rule.getAction()) && "deny".equals(rule.getPermission()))
            .collect(Collectors.toList());

    assertThat(publishDenyRules).hasSize(1);
    assertThat(publishDenyRules).anyMatch(rule -> rule.getTopic().equals("#"));
  }

  @Test
  void testApplicationAuthenticationSuccess_WithThingPrefix() {
    // 鍑嗗娴嬭瘯鏁版嵁
    String appId = "testapp";
    String appSecret = "secret123";

    IoTUserApplication application = new IoTUserApplication();
    application.setAppId(appId);
    application.setAppSecret(appSecret);
    application.setAppName("Test App");
    application.setAppStatus(0);
    application.setValidEndDate(DateUtil.offsetDay(new Date(), 30));
    application.setMqttEnable(true);

    // Mock 鏈嶅姟璋冪敤
    when(emqxAuthQueryService.queryApplicationById(appId)).thenReturn(application);

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response = emqxAuthService.authenticateApplication(appId, appSecret);

    // 楠岃瘉缁撴灉
    assertThat(response.getResult()).isEqualTo("allow");
    assertThat(response.getIs_superuser()).isFalse();
    assertThat(response.getAcl()).hasSize(2); // 1涓闃呮潈闄?+ 1涓彂甯冩嫆缁濇潈闄?
    // 楠岃瘉璁㈤槄鏉冮檺
    List<EmqxAuthResponse.AclRule> subscribeRules =
        response.getAcl().stream()
            .filter(rule -> "subscribe".equals(rule.getAction()))
            .collect(Collectors.toList());

    assertThat(subscribeRules).hasSize(1);
    assertThat(subscribeRules)
        .anyMatch(
            rule ->
                rule.getTopic().equals("$thing/testapp") && "allow".equals(rule.getPermission()));

    // 楠岃瘉鍙戝竷鎷掔粷鏉冮檺
    List<EmqxAuthResponse.AclRule> publishDenyRules =
        response.getAcl().stream()
            .filter(
                rule -> "publish".equals(rule.getAction()) && "deny".equals(rule.getPermission()))
            .collect(Collectors.toList());

    assertThat(publishDenyRules).hasSize(1);
    assertThat(publishDenyRules).anyMatch(rule -> rule.getTopic().equals("#"));
  }

  @Test
  void testProductAuthenticationSuccess_WithThingPrefix() {
    // 鍑嗗娴嬭瘯鏁版嵁
    String productKey = "testproduct";
    String productSecret = "secret123";

    IoTProduct product = new IoTProduct();
    product.setProductKey(productKey);
    product.setProductSecret(productSecret);
    product.setState((byte) 0);

    // Mock 鏈嶅姟璋冪敤
    when(emqxAuthQueryService.queryProductByKey(productKey)).thenReturn(product);

    // 鎵ц娴嬭瘯
    EmqxAuthResponse response = emqxAuthService.authenticateProduct(productKey, productSecret);

    // 楠岃瘉缁撴灉
    assertThat(response.getResult()).isEqualTo("allow");
    assertThat(response.getIs_superuser()).isFalse();
    assertThat(response.getAcl()).hasSize(3); // 3涓彂甯冩潈闄?
    // 楠岃瘉鍙戝竷鏉冮檺
    List<EmqxAuthResponse.AclRule> publishRules =
        response.getAcl().stream()
            .filter(rule -> "publish".equals(rule.getAction()))
            .collect(Collectors.toList());

    assertThat(publishRules).hasSize(3);
    assertThat(publishRules)
        .anyMatch(
            rule ->
                rule.getTopic().equals("$thing/testproduct/#")
                    && "allow".equals(rule.getPermission()));
    assertThat(publishRules)
        .anyMatch(
            rule ->
                rule.getTopic().equals("$thing/down/testproduct/#")
                    && "allow".equals(rule.getPermission()));
    assertThat(publishRules)
        .anyMatch(
            rule ->
                rule.getTopic().equals("$ota/update/testproduct/#")
                    && "allow".equals(rule.getPermission()));
  }
}

