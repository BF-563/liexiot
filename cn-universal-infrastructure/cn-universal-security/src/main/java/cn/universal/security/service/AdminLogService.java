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

package cn.universal.security.service;

import cn.hutool.http.useragent.UserAgent;
import cn.hutool.http.useragent.UserAgentUtil;
import cn.universal.common.constant.Constants;
import cn.universal.common.utils.IPUtils;
import cn.universal.common.utils.LocationUtils;
import cn.universal.common.utils.ServletUtils;
import cn.universal.persistence.entity.SysLogininfor;
import cn.universal.persistence.entity.SysOperLog;
import cn.universal.persistence.mapper.SysLogininforMapper;
import cn.universal.persistence.mapper.SysOperLogMapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Date;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/** 鏃ュ織璁板綍 */
@Slf4j
@Component
public class AdminLogService {

  @Resource private SysLogininforMapper sysLogininforMapper;

  @Resource private SysOperLogMapper sysOperLogMapper;

  /**
   * 璁板綍鐧诲綍淇℃伅
   *
   * @param username 鐢ㄦ埛鍚?   * @param status 鐘舵€?   * @param message 娑堟伅
   * @param request HTTP璇锋眰瀵硅薄锛屽彲浠ヤ负null
   */
  public void recordLogininfor(
      final String username,
      final String status,
      final String message,
      final HttpServletRequest request) {
    HttpServletRequest httpRequest = request;
    // 濡傛灉浼犲叆鐨剅equest涓簄ull锛屽皾璇曚粠RequestContextHolder鑾峰彇
    if (httpRequest == null) {
      try {
        httpRequest = ServletUtils.getRequest();
      } catch (Exception e) {
        log.warn("鏃犳硶鑾峰彇HttpServletRequest锛屼娇鐢ㄩ粯璁ゅ€艰褰曠櫥褰曚俊鎭? {}", e.getMessage());
        // 鍒涘缓榛樿鐨勭櫥褰曚俊鎭褰?        recordLogininforWithDefaults(username, status, message);
        return;
      }
    }

    // 浣跨敤鑾峰彇鍒扮殑request鍙傛暟
    final UserAgent userAgent = UserAgentUtil.parse(httpRequest.getHeader("User-Agent"));
    final String ip = IPUtils.getIpAddr(httpRequest);
    // 鎿嶄綔绯荤粺
    String os = userAgent.getOs().getName();
    // 娴忚鍣?    String browser = userAgent.getBrowser().getName();
    // 鏍规嵁IP鍦板潃鑾峰彇鍦扮悊浣嶇疆
    String location = LocationUtils.getLocationByIp(ip);

    SysLogininfor login = new SysLogininfor();
    login.setUserName(username);
    login.setIpaddr(ip);
    login.setLoginLocation(location);
    login.setBrowser(browser);
    login.setOs(os);
    login.setMsg(message);
    // 鏃ュ織鐘舵€?    if (Constants.LOGIN_SUCCESS.equals(status) || Constants.LOGOUT.equals(status)) {
      login.setStatus(Constants.SUCCESS);
    } else if (Constants.LOGIN_FAIL.equals(status)) {
      login.setStatus(Constants.FAIL);
    }
    login.setLoginTime(new Date());
    // 鎻掑叆鏁版嵁
    sysLogininforMapper.insert(login);
  }

  /**
   * 浣跨敤榛樿鍊艰褰曠櫥褰曚俊鎭紙鐢ㄤ簬鏃犳硶鑾峰彇HttpServletRequest鐨勬儏鍐碉級
   *
   * @param username 鐢ㄦ埛鍚?   * @param status 鐘舵€?   * @param message 娑堟伅
   */
  private void recordLogininforWithDefaults(
      final String username, final String status, final String message) {
    // 鍒涘缓榛樿鐨勭櫥褰曚俊鎭褰?    SysLogininfor logininfor = new SysLogininfor();
    logininfor.setUserName(username);
    logininfor.setIpaddr("unknown");
    logininfor.setLoginLocation("鏈煡");
    logininfor.setBrowser("unknown");
    logininfor.setOs("unknown");
    logininfor.setMsg(message);
    // 鏃ュ織鐘舵€?    if (Constants.LOGIN_SUCCESS.equals(status) || Constants.LOGOUT.equals(status)) {
      logininfor.setStatus(Constants.SUCCESS);
    } else if (Constants.LOGIN_FAIL.equals(status)) {
      logininfor.setStatus(Constants.FAIL);
    }
    // 鎻掑叆鏁版嵁
    logininfor.setLoginTime(new Date());
    sysLogininforMapper.insert(logininfor);
  }

  /**
   * 鎿嶄綔鏃ュ織璁板綍
   *
   * @param operLog 鎿嶄綔鏃ュ織淇℃伅
   */
  public void recordOper(final SysOperLog operLog) {
    // 杩滅▼鏌ヨ鎿嶄綔鍦扮偣
    operLog.setOperTime(new Date());
    sysOperLogMapper.insert(operLog);
  }
}

