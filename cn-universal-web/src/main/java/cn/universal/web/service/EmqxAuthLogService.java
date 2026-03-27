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
package cn.universal.web.service;

/**
 * EMQX 璁よ瘉鏃ュ織鏈嶅姟鎺ュ彛 鐢ㄤ簬璁板綍璁よ瘉鐩稿叧鐨勬棩蹇椾俊鎭? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
public interface EmqxAuthLogService {

  /**
   * 璁板綍璁よ瘉缁撴灉鏃ュ織
   *
   * @param username 鐢ㄦ埛鍚?   * @param clientId 瀹㈡埛绔疘D
   * @param ipAddress IP鍦板潃
   * @param authType 璁よ瘉绫诲瀷
   * @param result 璁よ瘉缁撴灉
   */
  void logAuthResult(
      String username, String clientId, String ipAddress, String authType, String result);
}

