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
package cn.universal.web.controller;

import cn.hutool.extra.servlet.JakartaServletUtil;
import cn.hutool.json.JSONUtil;
import cn.universal.web.dto.EmqxAclRequest;
import cn.universal.web.dto.EmqxAclResponse;
import cn.universal.web.dto.EmqxAuthRequest;
import cn.universal.web.dto.EmqxAuthResponse;
import cn.universal.web.service.EmqxAclService;
import cn.universal.web.service.EmqxAuthService;
import cn.universal.web.service.EmqxHeaderValidationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * EMQX 璁よ瘉鎺у埗鍣?澶勭悊 EMQX 鐨?HTTP 璁よ瘉璇锋眰
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j
@RestController
@RequestMapping("/emqx")
public class EmqxAuthController {
  @Autowired private EmqxAclService emqxAclService;
  @Autowired private EmqxHeaderValidationService emqxHeaderValidationService;
  @Autowired private EmqxAuthService emqxAuthService;

  /**
   * EMQX 璁よ瘉鎺ュ彛 璺緞锛?emqx/sys/auth 瀵瑰簲 EMQX 閰嶇疆涓殑 HTTP 璁よ瘉鍦板潃
   *
   * @param request 璁よ瘉璇锋眰
   * @return 璁よ瘉鍝嶅簲
   */
  @PostMapping("/sys/auth")
  public EmqxAuthResponse authenticate(
      @RequestBody EmqxAuthRequest request, HttpServletRequest httpRequest) {
    log.info(
        "鏀跺埌 EMQX 璁よ瘉璇锋眰: username={}, clientId={}, ip={}",
        request.getUsername(),
        request.getClientid(),
        request.getIp_address());

    // 1. 棣栧厛楠岃瘉璇锋眰澶?    if (!emqxHeaderValidationService.validateHeader(httpRequest)) {
      log.warn(
          "EMQX 璇锋眰澶撮獙璇佸け璐? username={}, clientId={}, ip={}",
          request.getUsername(),
          request.getClientid(),
          request.getIp_address());
      return new EmqxAuthResponse("deny");
    }

    try {
      EmqxAuthResponse response = emqxAuthService.authenticate(request);
      log.info(
          "EMQX 璁よ瘉瀹屾垚: username={}, result={}", request.getUsername(), JSONUtil.toJsonStr(response));
      return response;
    } catch (Exception e) {
      log.error("EMQX 璁よ瘉寮傚父: username={}, error={}", request.getUsername(), e.getMessage(), e);
      // 鍙戠敓寮傚父鏃惰繑鍥炴嫆缁?      return new EmqxAuthResponse("deny");
    }
  }

  /**
   * EMQX ACL 鏉冮檺妫€鏌ユ帴鍙?璺緞锛?emqx/sys/acl
   *
   * @param request ACL 璇锋眰
   * @param httpRequest HTTP 璇锋眰
   * @return ACL 鍝嶅簲
   */
  @PostMapping("/sys/acl")
  public EmqxAclResponse checkAcl(
      @RequestBody EmqxAclRequest request, HttpServletRequest httpRequest) {
    log.info(
        "鏀跺埌 EMQX ACL 鏉冮檺妫€鏌ヨ姹? username={}, topic={}, action={}",
        request.getUsername(),
        request.getTopic(),
        request.getAction());

    // 1. 楠岃瘉璇锋眰澶?    if (!emqxHeaderValidationService.validateHeader(httpRequest)) {
      log.warn("EMQX ACL 璇锋眰澶撮獙璇佸け璐? IP={}", JakartaServletUtil.getClientIP(httpRequest));
      return new EmqxAclResponse("deny");
    }

    // 2. 妫€鏌?ACL 鏉冮檺
    try {
      EmqxAclResponse response = emqxAclService.checkAcl(request);
      log.info(
          "EMQX ACL 鏉冮檺妫€鏌ュ畬鎴? username={}, topic={}, action={}, result={}",
          request.getUsername(),
          request.getTopic(),
          request.getAction(),
          response.getResult());
      return response;
    } catch (Exception e) {
      log.error(
          "EMQX ACL 鏉冮檺妫€鏌ュ紓甯? username={}, topic={}, action={}, error={}",
          request.getUsername(),
          request.getTopic(),
          request.getAction(),
          e.getMessage(),
          e);
      return new EmqxAclResponse("deny");
    }
  }

  /**
   * EMQX 璁よ瘉鎺ュ彛 璺緞锛?emqx/third/auth 瀵瑰簲 EMQX 閰嶇疆涓殑 HTTP 璁よ瘉鍦板潃
   *
   * @param request 璁よ瘉璇锋眰
   * @return 璁よ瘉鍝嶅簲
   */
  @PostMapping("/third/auth")
  public EmqxAuthResponse thirdAuth(
      @RequestBody EmqxAuthRequest request, HttpServletRequest httpRequest) {
    log.info(
        "鏀跺埌 Third EMQX 璁よ瘉璇锋眰: username={}, clientId={}, ip={}",
        request.getUsername(),
        request.getClientid(),
        request.getIp_address());

    return new EmqxAuthResponse("allow", true);
  }
}

