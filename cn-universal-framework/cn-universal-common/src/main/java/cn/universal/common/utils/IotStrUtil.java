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

package cn.universal.common.utils;

import cn.hutool.core.util.StrUtil;
import java.util.regex.Pattern;

/**
 * 瀛楃涓叉墿灞曞伐鍏风被
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/8/23 22:10
 */
public class IotStrUtil {

  /**
   * 妫€楠屾槸鍚﹁Base64
   *
   * @param str
   * @return
   */
  public static boolean isBase64(String str) {
    if (StrUtil.isBlank(str)) {
      return false;
    }
    String base64Pattern =
        "^([A-Za-z0-9+/]{4})*([A-Za-z0-9+/]{4}|[A-Za-z0-9+/]{3}=|[A-Za-z0-9+/]{2}==)$";
    boolean matches = Pattern.matches(base64Pattern, str);
    if (matches) {
      return true;
    }
    return false;
  }
}

