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

package cn.universal.web.controller.common;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OAuth2Controller {

  /** 鍚戝悗鍏煎鐨?/oauth/token 绔偣 杞彂鍒版柊鐨?Spring Authorization Server 鐨?/oauth2/token 绔偣 */
  @PostMapping("/oauth/token")
  public void forwardLegacyTokenEndpoint(HttpServletRequest request, HttpServletResponse response)
      throws IOException, ServletException {
    RequestDispatcher dispatcher = request.getRequestDispatcher("/oauth2/token");
    dispatcher.forward(request, response);
  }

  /** 鍚戝悗鍏煎鐨?/api/oauth/token 绔偣 杞彂鍒版柊鐨?Spring Authorization Server 鐨?/oauth2/token 绔偣 */
  @PostMapping("/api/oauth/token")
  public void forwardApiTokenEndpoint(HttpServletRequest request, HttpServletResponse response)
      throws IOException, ServletException {
    RequestDispatcher dispatcher = request.getRequestDispatcher("/oauth2/token");
    dispatcher.forward(request, response);
  }
}

