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
package cn.universal.web.service.impl;

import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.IoTUserApplication;
import cn.universal.web.dto.EmqxAuthRequest;
import cn.universal.web.dto.EmqxAuthResponse;
import cn.universal.web.service.EmqxAuthLogService;
import cn.universal.web.service.EmqxAuthQueryService;
import cn.universal.web.service.EmqxAuthService;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * EMQX 璁よ瘉鏈嶅姟瀹炵幇绫? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j
@Service
public class EmqxAuthServiceImpl implements EmqxAuthService {

  private final EmqxAuthQueryService emqxAuthQueryService;
  private final EmqxAuthLogService emqxAuthLogService;
  private final BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();

  @Value("${mqtt.cfg.client.username:admin}")
  private String adminUsername;

  @Value("${mqtt.cfg.client.password:admin123456}")
  private String adminPassword;

  @Value("${mqtt.cfg.enable:true}")
  private boolean adminEnable;

  @Value("${mqtt.cfg.defined.thing:$thing}")
  private String thingPrefix;

  public EmqxAuthServiceImpl(
      EmqxAuthQueryService emqxAuthQueryService, EmqxAuthLogService emqxAuthLogService) {
    this.emqxAuthQueryService = emqxAuthQueryService;
    this.emqxAuthLogService = emqxAuthLogService;
  }

  @Override
  public EmqxAuthResponse authenticate(EmqxAuthRequest request) {
    if (request == null
        || !StringUtils.hasText(request.getUsername())
        || !StringUtils.hasText(request.getPassword())) {
      log.warn(
          "璁よ瘉璇锋眰鍙傛暟鏃犳晥: username={}, password={}",
          request != null ? request.getUsername() : "null",
          request != null ? request.getPassword() : "null");
      return new EmqxAuthResponse("deny");
    }

    String username = request.getUsername();
    String password = request.getPassword();
    String clientId = request.getClientid();
    String ipAddress = request.getIp_address();

    log.info("寮€濮嬪鐞?EMQX 璁よ瘉璇锋眰: username={}, clientId={}, ip={}", username, clientId, ipAddress);

    EmqxAuthResponse response = null;
    String authType = null;

    try {
      // 1. 灏濊瘯閰嶇疆璐﹀彿璁よ瘉
      response = authenticateAdmin(username, password);
      if ("allow".equals(response.getResult())) {
        authType = "ADMIN";
        log.info("閰嶇疆璐﹀彿璁よ瘉鎴愬姛: username={}, clientId={}", username, clientId);
      }
    } catch (Exception e) {
      log.warn("閰嶇疆璐﹀彿璁よ瘉寮傚父: username={}, error={}", username, e.getMessage(), e);
    }

    // 2. 濡傛灉閰嶇疆璐﹀彿璁よ瘉澶辫触锛屽皾璇曚骇鍝佽璇?    if (response == null || !"allow".equals(response.getResult())) {
      try {
        response = authenticateProduct(username, password);
        if ("allow".equals(response.getResult())) {
          authType = "PRODUCT";
          log.info("浜у搧璁よ瘉鎴愬姛: username={}, clientId={}", username, clientId);
        }
      } catch (Exception e) {
        log.warn("浜у搧璁よ瘉寮傚父: username={}, error={}", username, e.getMessage(), e);
      }
    }

    // 2. 濡傛灉浜у搧璁よ瘉澶辫触锛屽皾璇曞簲鐢ㄨ璇?    if (response == null || !"allow".equals(response.getResult())) {
      try {
        response = authenticateApplication(username, password);
        if ("allow".equals(response.getResult())) {
          authType = "APPLICATION";
          log.info("搴旂敤璁よ瘉鎴愬姛: username={}, clientId={}", username, clientId);
        }
      } catch (Exception e) {
        log.warn("搴旂敤璁よ瘉寮傚父: username={}, error={}", username, e.getMessage(), e);
      }
    }

    // 3. 濡傛灉搴旂敤璁よ瘉澶辫触锛屽皾璇曠敤鎴疯璇?    if (response == null || !"allow".equals(response.getResult())) {
      try {
        response = authenticateUser(username, password);
        if ("allow".equals(response.getResult())) {
          authType = "USER";
          log.info("鐢ㄦ埛璁よ瘉鎴愬姛: username={}, clientId={}", username, clientId);
        }
      } catch (Exception e) {
        log.warn("鐢ㄦ埛璁よ瘉寮傚父: username={}, error={}", username, e.getMessage(), e);
      }
    }

    // 5. 濡傛灉鎵€鏈夎璇侀兘澶辫触锛岃繑鍥炴嫆缁?    if (response == null || !"allow".equals(response.getResult())) {
      response = new EmqxAuthResponse("deny");
      log.warn("鎵€鏈夎璇佹柟寮忛兘澶辫触: username={}, clientId={}", username, clientId);
    }

    // 6. 璁板綍璁よ瘉鏃ュ織
    try {
      emqxAuthLogService.logAuthResult(
          username, clientId, ipAddress, authType, response.getResult());
    } catch (Exception e) {
      log.error("璁板綍璁よ瘉鏃ュ織澶辫触: username={}, error={}", username, e.getMessage(), e);
    }

    return response;
  }

  /** 閰嶇疆璐﹀彿璁よ瘉 */
  private EmqxAuthResponse authenticateAdmin(String username, String password) {
    // 妫€鏌ラ厤缃处鍙锋槸鍚﹀惎鐢?    if (!adminEnable) {
      log.debug("閰嶇疆璐﹀彿璁よ瘉鏈惎鐢?);
      return new EmqxAuthResponse("deny");
    }

    // 楠岃瘉閰嶇疆璐﹀彿鐢ㄦ埛鍚嶅拰瀵嗙爜
    if (!adminUsername.equals(username) || !adminPassword.equals(password)) {
      log.debug("閰嶇疆璐﹀彿璁よ瘉澶辫触: username={}", username);
      return new EmqxAuthResponse("deny");
    }

    // 鏋勫缓閰嶇疆璐﹀彿鏉冮檺 ACL
    List<EmqxAuthResponse.AclRule> acl = buildAdminAcl();

    log.info("閰嶇疆璐﹀彿璁よ瘉鎴愬姛: username={}", username);
    return new EmqxAuthResponse("allow", true, acl);
  }

  @Override
  public EmqxAuthResponse authenticateProduct(String username, String password) {
    log.debug("寮€濮嬩骇鍝佽璇? username={}", username);

    // 鏌ヨ浜у搧淇℃伅
    IoTProduct product = emqxAuthQueryService.queryProductByKey(username);
    if (product == null) {
      log.debug("浜у搧涓嶅瓨鍦? username={}", username);
      return new EmqxAuthResponse("deny");
    }

    // 妫€鏌ヤ骇鍝佺姸鎬?    if (product.getState() != 0 || product.getIsDeleted() != 0) {
      log.warn(
          "浜у搧鐘舵€佸紓甯? username={}, state={}, isDeleted={}",
          username,
          product.getState(),
          product.getIsDeleted());
      return new EmqxAuthResponse("deny");
    }

    // 楠岃瘉浜у搧瀵嗛挜
    if (!password.equals(product.getProductSecret())) {
      log.warn("浜у搧瀵嗛挜楠岃瘉澶辫触: username={}", username);
      return new EmqxAuthResponse("deny");
    }

    // 鏋勫缓浜у搧鏉冮檺
    List<EmqxAuthResponse.AclRule> acl = buildProductAcl(username);

    log.info("浜у搧璁よ瘉鎴愬姛: username={}, productName={}", username, product.getName());
    return new EmqxAuthResponse("allow", false, acl);
  }

  @Override
  public EmqxAuthResponse authenticateApplication(String username, String password) {
    log.debug("寮€濮嬪簲鐢ㄨ璇? username={}", username);

    // 鏌ヨ搴旂敤淇℃伅
    IoTUserApplication application = emqxAuthQueryService.queryApplicationById(username);
    if (application == null) {
      log.debug("搴旂敤涓嶅瓨鍦? username={}", username);
      return new EmqxAuthResponse("deny");
    }

    // 妫€鏌ュ簲鐢ㄧ姸鎬?    if (application.getAppStatus() != 0 || application.getDeleted() != 0) {
      log.warn(
          "搴旂敤鐘舵€佸紓甯? username={}, appStatus={}, deleted={}",
          username,
          application.getAppStatus(),
          application.getDeleted());
      return new EmqxAuthResponse("deny");
    }

    // 妫€鏌ュ簲鐢ㄦ湁鏁堟湡
    if (application.getValidEndDate() != null
        && System.currentTimeMillis() > application.getValidEndDate().getTime()) {
      log.warn("搴旂敤宸茶繃鏈? username={}, validEndDate={}", username, application.getValidEndDate());
      return new EmqxAuthResponse("deny");
    }

    // 妫€鏌QTT鏄惁鍚敤
    if (!Boolean.TRUE.equals(application.getMqttEnable())) {
      log.warn("搴旂敤MQTT鏈惎鐢? username={}, mqttEnable={}", username, application.getMqttEnable());
      return new EmqxAuthResponse("deny");
    }

    // 楠岃瘉搴旂敤瀵嗛挜
    if (!password.equals(application.getAppSecret())) {
      log.warn("搴旂敤瀵嗛挜楠岃瘉澶辫触: username={}", username);
      return new EmqxAuthResponse("deny");
    }

    // 鏋勫缓搴旂敤鏉冮檺
    List<EmqxAuthResponse.AclRule> acl = buildApplicationAcl(username);

    log.info("搴旂敤璁よ瘉鎴愬姛: username={}, appName={}", username, application.getAppName());
    return new EmqxAuthResponse("allow", false, acl);
  }

  @Override
  public EmqxAuthResponse authenticateUser(String username, String password) {
    log.debug("寮€濮嬬敤鎴疯璇? username={}", username);

    // 鏌ヨ鐢ㄦ埛淇℃伅
    IoTUser user = emqxAuthQueryService.queryUserByUsername(username);
    if (user == null) {
      log.debug("鐢ㄦ埛涓嶅瓨鍦? username={}", username);
      return new EmqxAuthResponse("deny");
    }

    // 楠岃瘉鐢ㄦ埛瀵嗙爜
    if (!bCryptPasswordEncoder.matches(password, user.getPassword())) {
      log.warn("鐢ㄦ埛瀵嗙爜楠岃瘉澶辫触: username={}", username);
      return new EmqxAuthResponse("deny");
    }

    // 鏌ヨ鐢ㄦ埛鍏宠仈鐨勫簲鐢?    List<IoTUserApplication> applications =
        emqxAuthQueryService.queryApplicationsByUnionId(username);
    if (applications == null || applications.isEmpty()) {
      log.warn("鐢ㄦ埛鏈叧鑱斾换浣曞簲鐢? username={}", username);
      return new EmqxAuthResponse("deny");
    }

    // 鏋勫缓鐢ㄦ埛鏉冮檺
    List<EmqxAuthResponse.AclRule> acl = buildUserAcl(applications);

    log.info("鐢ㄦ埛璁よ瘉鎴愬姛: username={}, 鍏宠仈搴旂敤鏁伴噺={}", username, applications.size());
    return new EmqxAuthResponse("allow", false, acl);
  }

  /** 鏋勫缓閰嶇疆璐﹀彿鏉冮檺 ACL */
  private List<EmqxAuthResponse.AclRule> buildAdminAcl() {
    List<EmqxAuthResponse.AclRule> acl = new ArrayList<>();

    // 璁㈤槄鏉冮檺锛?thing/# 鍜?$ota/#
    acl.add(new EmqxAuthResponse.AclRule(thingPrefix + "/#", "allow", "subscribe"));
    acl.add(new EmqxAuthResponse.AclRule("$ota/#", "allow", "subscribe"));

    // 鍙戝竷鏉冮檺锛?thing/down/#
    acl.add(new EmqxAuthResponse.AclRule(thingPrefix + "/down/#", "allow", "publish"));

    return acl;
  }

  /** 鏋勫缓浜у搧鏉冮檺 ACL */
  private List<EmqxAuthResponse.AclRule> buildProductAcl(String productKey) {
    List<EmqxAuthResponse.AclRule> acl = new ArrayList<>();

    // 浜у搧鍙兘鍙戝竷鑷繁鐨勪骇鍝佷俊鎭紙$thing/up/property/${productKey}/# 鐗╂ā鍨嬫牸寮忥級
    acl.add(
        new EmqxAuthResponse.AclRule(
            thingPrefix + "/up/property/" + productKey + "/#", "allow", "publish"));

    // 浜у搧鍙兘鍙戝竷鑷繁鐨勪骇鍝佷俊鎭紙$thing/up/${productKey}/# 閫忎紶鏍煎紡锛?    acl.add(
        new EmqxAuthResponse.AclRule(thingPrefix + "/up/" + productKey + "/#", "allow", "publish"));

    // 浜у搧鍙兘璁㈤槄涓嬭娑堟伅锛?thing/down/${productKey}/# 鏍煎紡锛?    acl.add(
        new EmqxAuthResponse.AclRule(
            thingPrefix + "/down/" + productKey + "/#", "allow", "subscribe"));

    // 浜у搧鍙兘鍙戝竷OTA鏇存柊娑堟伅锛?ota/update/${productKey}/# 鏍煎紡锛?    acl.add(new EmqxAuthResponse.AclRule("$ota/update/" + productKey + "/#", "allow", "publish"));

    return acl;
  }

  /** 鏋勫缓搴旂敤鏉冮檺 ACL */
  private List<EmqxAuthResponse.AclRule> buildApplicationAcl(String appId) {
    List<EmqxAuthResponse.AclRule> acl = new ArrayList<>();

    // 搴旂敤鍙兘璁㈤槄鑷繁鐨勪富棰橈紙$thing/${app_id} 鏍煎紡锛?    acl.add(new EmqxAuthResponse.AclRule(thingPrefix + "/" + appId + "/#", "allow", "subscribe"));

    // 鏄庣‘绂佹鍙戝竷鏉冮檺锛堥粯璁ゆ嫆缁濇墍鏈夊彂甯冿級
    acl.add(new EmqxAuthResponse.AclRule("#", "deny", "publish"));

    return acl;
  }

  /** 鏋勫缓鐢ㄦ埛鏉冮檺 ACL */
  private List<EmqxAuthResponse.AclRule> buildUserAcl(List<IoTUserApplication> applications) {
    List<EmqxAuthResponse.AclRule> acl = new ArrayList<>();

    // 鐢ㄦ埛鍙兘璁㈤槄鍏宠仈搴旂敤鐨勪富棰橈紙$thing/${app_id} 鏍煎紡锛?    for (IoTUserApplication app : applications) {
      String appId = app.getAppId();
      if (appId != null) {
        acl.add(
            new EmqxAuthResponse.AclRule(thingPrefix + "/" + appId + "/#", "allow", "subscribe"));
      }
    }

    // 鏄庣‘绂佹鍙戝竷鏉冮檺锛堥粯璁ゆ嫆缁濇墍鏈夊彂甯冿級
    acl.add(new EmqxAuthResponse.AclRule("#", "deny", "publish"));

    return acl;
  }
}

