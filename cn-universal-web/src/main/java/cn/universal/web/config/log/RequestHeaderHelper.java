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

package cn.universal.web.config.log;

import java.util.HashSet;
import java.util.Set;

/**
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2023/04/19
 */
public class RequestHeaderHelper {

  public static final String AUTHORIZATION = "Authorization";

  public static final Set<String> headers = new HashSet<>();

  static {
    headers.add(AUTHORIZATION);
    headers.add(AUTHORIZATION.toLowerCase());
  }

  public static boolean matchHeader(String key) {
    return headers.contains(key.toLowerCase());
  }
}

