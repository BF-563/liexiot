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

/** 缂栬В鐮侀敊璇?*/
public class CodecException extends Exception {

  private static final long serialVersionUID = 1L;

  private String msg;
  private int code = 758;

  public CodecException(String msg) {
    super(msg);
    this.msg = msg;
  }

  public CodecException(String msg, Throwable e) {
    super(msg, e);
    this.msg = msg;
  }

  public CodecException(String msg, int code) {
    super(msg);
    this.msg = msg;
    this.code = code;
  }

  public CodecException(String msg, int code, Throwable e) {
    super(msg, e);
    this.msg = msg;
    this.code = code;
  }

  public String getMsg() {
    return msg;
  }

  public void setMsg(String msg) {
    this.msg = msg;
  }

  public int getCode() {
    return code;
  }

  public void setCode(int code) {
    this.code = code;
  }
}

