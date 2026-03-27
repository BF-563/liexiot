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

package cn.universal.persistence.codec;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 璇锋眰鍙傛暟瀹炰綋 @Author gitee.com/LiexIoT
 *
 * @since 2023/11/23 9:10
 */
@Data
@AllArgsConstructor
public class CodecParam {

  /** 鍞竴缂栧彿 */
  private String codeKey;

  /** 缂栬В鐮佸唴瀹?*/
  private Object codeBody;
}

