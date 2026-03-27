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

package cn.universal.databridge.exception;

/**
 * 鏁版嵁妗ユ帴寮傚父
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
public class DataBridgeException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  private String errorCode;

  public DataBridgeException(String message) {
    super(message);
  }

  public DataBridgeException(String errorCode, String message) {
    super(message);
    this.errorCode = errorCode;
  }

  public DataBridgeException(String message, Throwable cause) {
    super(message, cause);
  }

  public DataBridgeException(String errorCode, String message, Throwable cause) {
    super(message, cause);
    this.errorCode = errorCode;
  }

  public String getErrorCode() {
    return errorCode;
  }

  public void setErrorCode(String errorCode) {
    this.errorCode = errorCode;
  }
}

