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
package cn.universal.web.service.impl;

import cn.universal.web.service.EmqxAuthLogService;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * EMQX 璁よ瘉鏃ュ織鏈嶅姟瀹炵幇绫? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j
@Service
public class EmqxAuthLogServiceImpl implements EmqxAuthLogService {

  private static final DateTimeFormatter FORMATTER =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  @Override
  public void logAuthResult(
      String username, String clientId, String ipAddress, String authType, String result) {
    try {
      String timestamp = LocalDateTime.now().format(FORMATTER);

      // 璁板綍璁よ瘉缁撴灉鏃ュ織
      log.info(
          "EMQX璁よ瘉鏃ュ織 - 鏃堕棿: {}, 鐢ㄦ埛鍚? {}, 瀹㈡埛绔疘D: {}, IP鍦板潃: {}, 璁よ瘉绫诲瀷: {}, 缁撴灉: {}",
          timestamp,
          username,
          clientId,
          ipAddress,
          authType,
          result);

      // TODO: 杩欓噷鍙互娣诲姞鏁版嵁搴撴棩蹇楄褰曢€昏緫
      // 渚嬪锛氳褰曞埌璁よ瘉鏃ュ織琛紝鐢ㄤ簬瀹¤鍜岀洃鎺?
    } catch (Exception e) {
      log.error("璁板綍璁よ瘉鏃ュ織澶辫触: username={}, error={}", username, e.getMessage(), e);
    }
  }
}

