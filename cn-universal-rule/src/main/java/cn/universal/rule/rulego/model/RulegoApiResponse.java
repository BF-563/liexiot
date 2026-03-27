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

package cn.universal.rule.rulego.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * RuleGo API 缁熶竴鍝嶅簲瀵硅薄
 *
 * @param <T> 鏁版嵁绫诲瀷娉涘瀷
 * @author gitee.com/LiexIoT
 * @since 2025/01/15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RulegoApiResponse<T> {

  /** 鏄惁鎴愬姛 */
  private Boolean success;

  /** 鍝嶅簲娑堟伅 */
  private String message;

  /** 鍝嶅簲鏁版嵁 */
  private T data;

  /**
   * 鍒涘缓鎴愬姛鍝嶅簲
   *
   * @param data 鍝嶅簲鏁版嵁
   * @param <T> 鏁版嵁绫诲瀷娉涘瀷
   * @return 鎴愬姛鍝嶅簲
   */
  public static <T> RulegoApiResponse<T> success(T data) {
    return RulegoApiResponse.<T>builder().success(true).message("鎿嶄綔鎴愬姛").data(data).build();
  }

  /**
   * 鍒涘缓鎴愬姛鍝嶅簲
   *
   * @param data 鍝嶅簲鏁版嵁
   * @param message 鎴愬姛娑堟伅
   * @param <T> 鏁版嵁绫诲瀷娉涘瀷
   * @return 鎴愬姛鍝嶅簲
   */
  public static <T> RulegoApiResponse<T> success(T data, String message) {
    return RulegoApiResponse.<T>builder().success(true).message(message).data(data).build();
  }

  /**
   * 鍒涘缓澶辫触鍝嶅簲
   *
   * @param message 閿欒娑堟伅
   * @param <T> 鏁版嵁绫诲瀷娉涘瀷
   * @return 澶辫触鍝嶅簲
   */
  public static <T> RulegoApiResponse<T> error(String message) {
    return RulegoApiResponse.<T>builder().success(false).message(message).data(null).build();
  }

  /**
   * 鍒涘缓澶辫触鍝嶅簲
   *
   * @param message 閿欒娑堟伅
   * @param data 閿欒鏁版嵁
   * @param <T> 鏁版嵁绫诲瀷娉涘瀷
   * @return 澶辫触鍝嶅簲
   */
  public static <T> RulegoApiResponse<T> error(String message, T data) {
    return RulegoApiResponse.<T>builder().success(false).message(message).data(data).build();
  }
}

