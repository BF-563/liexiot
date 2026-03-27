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

package cn.universal.admin.network.utils;

import cn.universal.persistence.entity.IoTUser;
import cn.universal.security.utils.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** 鐢ㄦ埛涓婁笅鏂囧伐鍏风被 鐢ㄤ簬鑾峰彇褰撳墠鐧诲綍鐢ㄦ埛淇℃伅 @Author gitee.com/LiexIoT */
public class UserContextUtil {

  private static final Logger log = LoggerFactory.getLogger(UserContextUtil.class);

  /**
   * 鑾峰彇褰撳墠鐧诲綍鐢ㄦ埛鐨?unionId 濡傛灉鏃犳硶鑾峰彇鐢ㄦ埛淇℃伅锛岃繑鍥為粯璁ゅ€?"system"
   *
   * @return 褰撳墠鐢ㄦ埛鐨?unionId锛屽鏋滆幏鍙栧け璐ュ垯杩斿洖 "system"
   */
  public static String getCurrentUserUnionId() {
    try {
      IoTUser currentUser = SecurityUtils.getIoTUnionUser();
      if (currentUser != null && currentUser.getUnionId() != null) {
        return currentUser.getUnionId();
      }
    } catch (Exception e) {
      log.warn("鑾峰彇褰撳墠鐢ㄦ埛淇℃伅澶辫触锛屼娇鐢ㄩ粯璁ょ敤鎴? {}", e.getMessage());
    }
    return "system";
  }

  /**
   * 鑾峰彇褰撳墠鐧诲綍鐢ㄦ埛淇℃伅 濡傛灉鏃犳硶鑾峰彇鐢ㄦ埛淇℃伅锛岃繑鍥?null
   *
   * @return 褰撳墠鐢ㄦ埛淇℃伅锛屽鏋滆幏鍙栧け璐ュ垯杩斿洖 null
   */
  public static IoTUser getCurrentUser() {
    try {
      return SecurityUtils.getIoTUnionUser();
    } catch (Exception e) {
      log.warn("鑾峰彇褰撳墠鐢ㄦ埛淇℃伅澶辫触: {}", e.getMessage());
      return null;
    }
  }
}

