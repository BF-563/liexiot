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

package cn.universal.core.protocol.support;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONUtil;

/**
 * 缂栬В鐮佹敮鎸佺被
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2023/5/20 19:08
 */
public abstract class ProtocolCodecSupportWrapper {

  protected String str(Object obj) {
    if (null == obj || "null".equalsIgnoreCase(obj + "")) {
      return CharSequenceUtil.EMPTY;
    } else if (obj instanceof String) {
      return obj.toString();
    } else {
      return JSONUtil.toJsonStr(obj);
    }
  }
}

