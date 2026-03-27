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

import jakarta.servlet.http.HttpServletRequest;

/**
 * EMQX 璇锋眰澶存牎楠屾湇鍔℃帴鍙?鐢ㄤ簬楠岃瘉 EMQX 璇锋眰鐨勫悎娉曟€? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
public interface EmqxHeaderValidationService {

  /**
   * 楠岃瘉璇锋眰澶?   *
   * @param request HTTP璇锋眰
   * @return 楠岃瘉缁撴灉
   */
  boolean validateHeader(HttpServletRequest request);

  /**
   * 鑾峰彇閰嶇疆鐨勮姹傚ご閿悕
   *
   * @return 璇锋眰澶撮敭鍚?   */
  String getHeaderKey();

  /**
   * 鑾峰彇閰嶇疆鐨勮姹傚ご鍊?   *
   * @return 璇锋眰澶村€?   */
  String getHeaderValue();
}

