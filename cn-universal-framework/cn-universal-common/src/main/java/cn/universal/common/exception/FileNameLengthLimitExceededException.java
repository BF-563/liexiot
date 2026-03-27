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

package cn.universal.common.exception;

/** 鏂囦欢鍚嶇О瓒呴暱闄愬埗寮傚父绫?@Author ruoyi */
public class FileNameLengthLimitExceededException extends FileException {

  private static final long serialVersionUID = 1L;

  public FileNameLengthLimitExceededException(int defaultFileNameLength) {
    super("upload.filename.exceed.length", new Object[] {defaultFileNameLength});
  }
}

