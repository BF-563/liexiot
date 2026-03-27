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
package cn.universal.web.dto;

import lombok.Data;

/**
 * EMQX 璁よ瘉璇锋眰 DTO 瀵瑰簲 EMQX 鍙戦€佺殑璁よ瘉璇锋眰鍙傛暟
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Data
public class EmqxAuthRequest {

  /** 鐢ㄦ埛鍚?*/
  private String username;

  /** 瀵嗙爜 */
  private String password;

  /** 瀹㈡埛绔疘D */
  private String clientid;

  /** 鍗忚鍚嶇О */
  private String protocol;

  /** 鍗忚鐗堟湰 */
  private String proto_ver;

  /** 杩炴帴鏉ユ簮IP */
  private String ip_address;

  /** 杩炴帴鏉ユ簮绔彛 */
  private String port;

  /** 杩炴帴鏉ユ簮 */
  private String mountpoint;
}

