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

/** IoT 寮傚父锛岄粯璁ら敊璇?00 */
public class IoTException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  private String msg;
  private int code = 500;

  public IoTException(String msg) {
    super(msg);
    this.msg = msg;
  }

  public IoTException(String msg, Throwable e) {
    super(msg, e);
    this.msg = msg;
  }

  public IoTException(String msg, int code) {
    super(msg);
    this.msg = msg;
    this.code = code;
  }

  public IoTException(String msg, int code, Throwable e) {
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

