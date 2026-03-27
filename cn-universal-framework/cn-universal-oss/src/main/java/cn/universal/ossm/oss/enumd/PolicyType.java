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

package cn.universal.ossm.oss.enumd;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** minio绛栫暐閰嶇疆 @Author Lion Li */
@Getter
@AllArgsConstructor
public enum PolicyType {

  /** 鍙 */
  READ("read-only"),

  /** 鍙啓 */
  WRITE("write-only"),

  /** 璇诲啓 */
  READ_WRITE("read-write");

  /** 绫诲瀷 */
  private final String type;
}

