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

package cn.universal.persistence.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Author gitee.com/LiexIoT
 *
 * @since 2018骞?2鏈?7鏃?涓婂崍11:38
 */
@Data
@Schema(description = "杩斿洖缁熶竴瀵硅薄")
public class AjaxResult<T> {

  private static final long serialVersionUID = 1L;

  @Schema(description = "閿欒缂栫爜 姝ｅ父杩斿洖0")
  private Integer code;

  @Schema(description = "澶勭悊缁撴灉淇℃伅")
  private String msg;

  @Schema(description = "杩斿洖缁撴灉")
  private T data;

  public static final Integer SUCCESS = 0;
  public static final Integer ERROR = 500;
  public static final String ERROR_MSG = "error";
  public static final String SUCCESS_MSG = "success";

  private AjaxResult(int code, String msg) {
    this.code = code;
    this.msg = msg;
  }

  private AjaxResult(int code, String msg, T data) {
    this.code = code;
    this.msg = msg;
    this.data = data;
  }

  public static AjaxResult<Void> success() {
    return success(SUCCESS_MSG);
  }

  public static <T> AjaxResult<T> success(T data) {
    return success(SUCCESS_MSG, data);
  }

  public static AjaxResult<Void> success(String msg) {
    return new AjaxResult<>(SUCCESS, msg, null);
  }

  public static <T> AjaxResult<T> success(String msg, T data) {
    return new AjaxResult<>(SUCCESS, msg, data);
  }

  public AjaxResult() {}

  public static AjaxResult<Void> error() {
    return error(ERROR_MSG);
  }

  public static AjaxResult<Void> error(String msg) {
    return new AjaxResult<>(ERROR, msg, null);
  }

  public static <T> AjaxResult<T> error(String msg, T data) {
    return new AjaxResult<>(ERROR, msg, data);
  }

  public static AjaxResult<Void> error(int code, String msg) {
    return new AjaxResult<>(code, msg, null);
  }

  public static AjaxResult<Void> toAjax(int rows) {
    if (rows > 0) {
      return success();
    } else {
      return error();
    }
  }
}

