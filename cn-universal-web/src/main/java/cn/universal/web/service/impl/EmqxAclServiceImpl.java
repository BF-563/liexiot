package cn.universal.web.service.impl;

import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.IoTUserApplication;
import cn.universal.web.dto.EmqxAclRequest;
import cn.universal.web.dto.EmqxAclResponse;
import cn.universal.web.service.EmqxAclLogService;
import cn.universal.web.service.EmqxAclQueryService;
import cn.universal.web.service.EmqxAclService;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * EMQX ACL 鎺堟潈鏈嶅姟瀹炵幇绫?澶嶇敤鐜版湁鐨勮璇侀€昏緫杩涜鏉冮檺妫€鏌? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j
@Component
public class EmqxAclServiceImpl implements EmqxAclService {

  private final EmqxAclQueryService emqxAclQueryService;
  private final EmqxAclLogService emqxAclLogService;
  private final BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();

  @Value("${mqtt.cfg.client.username:admin}")
  private String adminUsername;

  @Value("${mqtt.cfg.client.password:admin123456}")
  private String adminPassword;

  @Value("${mqtt.cfg.enable:true}")
  private boolean adminEnable;

  @Value("${mqtt.cfg.defined.thing:$thing}")
  private String thingPrefix;

  public EmqxAclServiceImpl(
      EmqxAclQueryService emqxAclQueryService, EmqxAclLogService emqxAclLogService) {
    this.emqxAclQueryService = emqxAclQueryService;
    this.emqxAclLogService = emqxAclLogService;
  }

  @Override
  public EmqxAclResponse checkAcl(EmqxAclRequest request) {
    if (request == null
        || !StringUtils.hasText(request.getUsername())
        || !StringUtils.hasText(request.getTopic())
        || !StringUtils.hasText(request.getAction())) {
      log.warn(
          "ACL 璇锋眰鍙傛暟鏃犳晥: username={}, topic={}, action={}",
          request != null ? request.getUsername() : "null",
          request != null ? request.getTopic() : "null",
          request != null ? request.getAction() : "null");
      return new EmqxAclResponse("deny");
    }

    String username = request.getUsername();
    String topic = request.getTopic();
    String action = request.getAction();
    String clientId = request.getClientid();
    String ipAddress = request.getIp_address();

    log.info(
        "寮€濮嬪鐞?EMQX ACL 鎺堟潈璇锋眰: username={}, topic={}, action={}, clientId={}, ip={}",
        username,
        topic,
        action,
        clientId,
        ipAddress);

    String aclType = null;
    boolean hasPermission = false;

    try {
      // 1. 灏濊瘯閰嶇疆璐﹀彿鎺堟潈
      hasPermission = checkAdminAcl(username, topic, action);
      if (hasPermission) {
        aclType = "ADMIN";
        log.info("閰嶇疆璐﹀彿 ACL 鎺堟潈鎴愬姛: username={}, topic={}, action={}", username, topic, action);
      }
    } catch (Exception e) {
      log.warn("閰嶇疆璐﹀彿 ACL 鎺堟潈寮傚父: username={}, error={}", username, e.getMessage(), e);
    }

    // 2. 濡傛灉閰嶇疆璐﹀彿鎺堟潈澶辫触锛屽皾璇曚骇鍝佹巿鏉?    if (!hasPermission) {
      try {
        hasPermission = checkProductAcl(username, topic, action);
        if (hasPermission) {
          aclType = "PRODUCT";
          log.info("浜у搧 ACL 鎺堟潈鎴愬姛: username={}, topic={}, action={}", username, topic, action);
        }
      } catch (Exception e) {
        log.warn("浜у搧 ACL 鎺堟潈寮傚父: username={}, error={}", username, e.getMessage(), e);
      }
    }

    // 3. 濡傛灉浜у搧鎺堟潈澶辫触锛屽皾璇曞簲鐢ㄦ巿鏉?    if (!hasPermission) {
      try {
        hasPermission = checkApplicationAcl(username, topic, action);
        if (hasPermission) {
          aclType = "APPLICATION";
          log.info("搴旂敤 ACL 鎺堟潈鎴愬姛: username={}, topic={}, action={}", username, topic, action);
        }
      } catch (Exception e) {
        log.warn("搴旂敤 ACL 鎺堟潈寮傚父: username={}, error={}", username, e.getMessage(), e);
      }
    }

    // 4. 濡傛灉搴旂敤鎺堟潈澶辫触锛屽皾璇曠敤鎴锋巿鏉?    if (!hasPermission) {
      try {
        hasPermission = checkUserAcl(username, topic, action);
        if (hasPermission) {
          aclType = "USER";
          log.info("鐢ㄦ埛 ACL 鎺堟潈鎴愬姛: username={}, topic={}, action={}", username, topic, action);
        }
      } catch (Exception e) {
        log.warn("鐢ㄦ埛 ACL 鎺堟潈寮傚父: username={}, error={}", username, e.getMessage(), e);
      }
    }

    // 5. 璁板綍 ACL 妫€鏌ョ粨鏋?    String result = hasPermission ? "allow" : "deny";
    emqxAclLogService.logAclResult(username, topic, action, clientId, ipAddress, aclType, result);

    log.info(
        "EMQX ACL 鎺堟潈瀹屾垚: username={}, topic={}, action={}, result={}, type={}",
        username,
        topic,
        action,
        result,
        aclType);

    return new EmqxAclResponse(result);
  }

  /** 妫€鏌ラ厤缃处鍙?ACL 鏉冮檺 */
  private boolean checkAdminAcl(String username, String topic, String action) {
    if (!adminEnable) {
      return false;
    }
    if (!adminUsername.equals(username)) {
      return false;
    }
    return true;
    // 閰嶇疆璐﹀彿鏉冮檺瑙勫垯
    //    if ("subscribe".equals(action)) {
    //      // 鍏佽璁㈤槄 $thing/# 鍜?$ota/#
    //      return topic.startsWith(thingPrefix + "/") || topic.startsWith("$ota/");
    //    } else if ("publish".equals(action)) {
    //      // 鍏佽鍙戝竷鍒?$thing/down/#
    //      return topic.startsWith(thingPrefix + "/down/");
    //    }
    //    return false;
  }

  /** 妫€鏌ヤ骇鍝?ACL 鏉冮檺 */
  private boolean checkProductAcl(String username, String topic, String action) {
    // 鏌ヨ浜у搧淇℃伅
    IoTProduct product = emqxAclQueryService.queryProductByKey(username);
    if (product == null || product.getState() != 0) {
      return false;
    }

    // 浜у搧鍙兘鍙戝竷锛屼笉鑳借闃?    if (!"publish".equals(action)) {
      return false;
    }

    String productKey = product.getProductKey();

    // 鍏佽鍙戝竷鍒颁互涓嬩富棰橈細
    // 1. $thing/${productKey}/#
    // 2. $thing/down/${productKey}/#
    // 3. $ota/update/${productKey}/#
    return topic.startsWith(thingPrefix + "/" + productKey + "/")
        || topic.startsWith(thingPrefix + "/down/" + productKey + "/")
        || topic.startsWith("$ota/update/" + productKey + "/");
  }

  /** 妫€鏌ュ簲鐢?ACL 鏉冮檺 */
  private boolean checkApplicationAcl(String username, String topic, String action) {
    // 鏌ヨ搴旂敤淇℃伅
    IoTUserApplication application = emqxAclQueryService.queryApplicationById(username);
    if (application == null
        || application.getAppStatus() != 0
        || !Boolean.TRUE.equals(application.getMqttEnable())
        || application.getValidEndDate() != null
            && application.getValidEndDate().getTime() < System.currentTimeMillis()) {
      return false;
    }

    // 搴旂敤鍙兘璁㈤槄锛屼笉鑳藉彂甯?    if (!"subscribe".equals(action)) {
      return false;
    }

    String appId = application.getAppId();
    if (appId == null) {
      return false;
    }

    // 鍏佽璁㈤槄 $thing/${appId} 涓婚
    return topic.equals(thingPrefix + "/" + appId);
  }

  /** 妫€鏌ョ敤鎴?ACL 鏉冮檺 */
  private boolean checkUserAcl(String username, String topic, String action) {
    // 鏌ヨ鐢ㄦ埛淇℃伅
    IoTUser user = emqxAclQueryService.queryUserByUsername(username);
    if (user == null) {
      return false;
    }

    // 鐢ㄦ埛鍙兘璁㈤槄锛屼笉鑳藉彂甯?    if (!"subscribe".equals(action)) {
      return false;
    }

    // 鏌ヨ鐢ㄦ埛鍏宠仈鐨勫簲鐢?    List<IoTUserApplication> applications =
        emqxAclQueryService.queryApplicationsByUnionId(username);
    if (applications == null || applications.isEmpty()) {
      return false;
    }

    // 妫€鏌ョ敤鎴锋槸鍚︽湁鏉冮檺璁㈤槄璇ヤ富棰?    for (IoTUserApplication app : applications) {
      String appId = app.getAppId();
      if (appId != null && topic.equals(thingPrefix + "/" + appId)) {
        return true;
      }
    }
    return false;
  }
}

