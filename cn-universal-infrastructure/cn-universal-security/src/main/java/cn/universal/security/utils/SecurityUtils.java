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

package cn.universal.security.utils;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpStatus;
import cn.universal.common.exception.BaseException;
import cn.universal.common.exception.IoTException;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.security.service.IoTUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/** 瀹夊叏鏈嶅姟宸ュ叿绫?*/
@Component
public class SecurityUtils {

  private static ApplicationContext applicationContext;
  private static final Logger log = LoggerFactory.getLogger(SecurityUtils.class);

  @Autowired
  public void setApplicationContext(ApplicationContext applicationContext) {
    SecurityUtils.applicationContext = applicationContext;
  }

  /** 鑾峰彇unionId鐢ㄦ埛 */
  public static String getUnionId() {
    try {
      Authentication authentication = getAuthentication();
      Object principal = authentication.getPrincipal();
      // 濡傛灉 principal 鏄?JWT锛屼粠 JWT 涓彁鍙栫敤鎴蜂俊鎭?      if (principal instanceof Jwt) {
        Jwt jwt = (Jwt) principal;
        // 浼樺厛浣跨敤 sub 瀛楁
        String subject = jwt.getSubject();
        String currentJti = jwt.getId();
        log.debug("oauth2 subject={}, currentJti={}", subject, currentJti);
        if (StringUtils.hasText(subject)) {
          return subject; // 濡傛灉 sub 灏辨槸 unionId锛岀洿鎺ヨ繑鍥?        }
      }
      // 濡傛灉鏃犳硶鑾峰彇鐢ㄦ埛淇℃伅锛屾姏鍑哄紓甯?      throw new BaseException("鏃犳硶鑾峰彇鐢ㄦ埛淇℃伅", HttpStatus.HTTP_UNAUTHORIZED + "");
    } catch (Exception e) {
      throw new IoTException("鑾峰彇鐢ㄦ埛淇℃伅寮傚父", HttpStatus.HTTP_UNAUTHORIZED);
    }
  }

  /** 鑾峰彇褰撳墠璁よ瘉鐢ㄦ埛淇℃伅锛堜粠 JWT 涓幏鍙栵級 */
  public static IoTUser getIoTUnionUser() {
    try {
      Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
      if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
        // 浼樺厛浣跨敤 sub 瀛楁
        String subject = jwt.getSubject();
        if (StringUtils.hasText(subject)) {
          // 浠庢暟鎹簱鍔犺浇鐢ㄦ埛淇℃伅
          return getIotUserByUnionId(subject);
        }
        // 濡傛灉 sub 涓虹┖锛屽皾璇曚粠 unionId claim 鑾峰彇
        String unionId = jwt.getClaimAsString("unionId");
        if (StringUtils.hasText(unionId)) {
          return getIotUserByUnionId(unionId);
        }
      }
    } catch (Exception e) {
      log.error("鑾峰彇褰撳墠鐢ㄦ埛淇℃伅澶辫触", e);
    }
    return null;
  }

  /** 鏍规嵁鐢ㄦ埛鍚嶈幏鍙?IoTUser */
  private static IoTUser getIotUserByUsername(String username) {
    if (StrUtil.isBlank(username)) {
      throw new BaseException("鑾峰彇鐢ㄦ埛淇℃伅寮傚父", HttpStatus.HTTP_UNAUTHORIZED + "");
    }
    try {
      IoTUserService ioTUserService = applicationContext.getBean(IoTUserService.class);
      return ioTUserService.selectUserByUserName(username);
    } catch (Exception e) {
      throw new BaseException("鑾峰彇鐢ㄦ埛淇℃伅寮傚父", HttpStatus.HTTP_UNAUTHORIZED + "");
    }
  }

  /** 鏍规嵁 unionId 鑾峰彇 IoTUser */
  private static IoTUser getIotUserByUnionId(String unionId) {
    if (StrUtil.isBlank(unionId)) {
      throw new BaseException("鑾峰彇鐢ㄦ埛淇℃伅寮傚父", HttpStatus.HTTP_UNAUTHORIZED + "");
    }
    try {
      IoTUserService ioTUserService = applicationContext.getBean(IoTUserService.class);
      return ioTUserService.selectUserByUnionId(unionId);
    } catch (Exception e) {
      throw new BaseException("鑾峰彇鐢ㄦ埛淇℃伅寮傚父", HttpStatus.HTTP_UNAUTHORIZED + "");
    }
  }

  /** 鑾峰彇Authentication */
  public static Authentication getAuthentication() {
    return SecurityContextHolder.getContext().getAuthentication();
  }

  /**
   * 鐢熸垚BCryptPasswordEncoder瀵嗙爜
   *
   * @param password 瀵嗙爜
   * @return 鍔犲瘑瀛楃涓?   */
  public static String encryptPassword(String password) {
    BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    return passwordEncoder.encode(password);
  }

  /**
   * 鍒ゆ柇瀵嗙爜鏄惁鐩稿悓
   *
   * @param realPwd 鐪熷疄瀵嗙爜
   * @param hexPwd 鍔犲瘑鍚庡瓧绗?   */
  public static boolean matchesPassword(String realPwd, String hexPwd) {
    BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    return passwordEncoder.matches(realPwd, hexPwd);
  }
}

