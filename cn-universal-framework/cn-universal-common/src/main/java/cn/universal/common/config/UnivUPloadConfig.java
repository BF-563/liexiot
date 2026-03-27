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

package cn.universal.common.config;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/** 璇诲彇椤圭洰鐩稿叧閰嶇疆 @Author ruoyi */
@Data
@NoArgsConstructor
@Accessors(chain = true)
@Component
@ConfigurationProperties(prefix = "univ")
public class UnivUPloadConfig {

  /** 涓婁紶璺緞 */
  @Getter private static String profile;

  public void setProfile(String profile) {
    UnivUPloadConfig.profile = profile;
  }

  /** 鑾峰彇瀵煎叆涓婁紶璺緞 */
  public static String getImportPath() {
    return profile + "/import";
  }

  /** 鑾峰彇澶村儚涓婁紶璺緞 */
  public static String getAvatarPath() {
    return profile + "/avatar";
  }

  /** 鑾峰彇涓嬭浇璺緞 */
  public static String getDownloadPath() {
    return profile + "/download/";
  }

  /** 鑾峰彇涓婁紶璺緞 */
  public static String getUploadPath() {
    return profile + "/upload";
  }
}

