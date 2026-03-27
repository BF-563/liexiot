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

import cn.universal.web.dto.EmqxAuthRequest;
import cn.universal.web.dto.EmqxAuthResponse;

/**
 * EMQX 璁よ瘉鏈嶅姟鎺ュ彛 鐢ㄤ簬澶勭悊 EMQX 鐨?HTTP 璁よ瘉璇锋眰
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
public interface EmqxAuthService {

  /**
   * 澶勭悊 EMQX 璁よ瘉璇锋眰
   *
   * @param request 璁よ瘉璇锋眰
   * @return 璁よ瘉鍝嶅簲
   */
  EmqxAuthResponse authenticate(EmqxAuthRequest request);

  /**
   * 楠岃瘉浜у搧璁よ瘉
   *
   * @param username 鐢ㄦ埛鍚嶏紙浜у搧key锛?   * @param password 瀵嗙爜锛堜骇鍝佸瘑閽ワ級
   * @return 璁よ瘉缁撴灉
   */
  EmqxAuthResponse authenticateProduct(String username, String password);

  /**
   * 楠岃瘉搴旂敤璁よ瘉
   *
   * @param username 鐢ㄦ埛鍚嶏紙搴旂敤ID锛?   * @param password 瀵嗙爜锛堝簲鐢ㄥ瘑閽ワ級
   * @return 璁よ瘉缁撴灉
   */
  EmqxAuthResponse authenticateApplication(String username, String password);

  /**
   * 楠岃瘉鐢ㄦ埛璁よ瘉
   *
   * @param username 鐢ㄦ埛鍚?   * @param password 瀵嗙爜
   * @return 璁よ瘉缁撴灉
   */
  EmqxAuthResponse authenticateUser(String username, String password);
}

