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

package cn.wvp.protocol.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * WVP 鍗忚閰嶇疆灞炴€? *
 * @version 2.0
 * @Author gitee.com/LiexIoT
 * @since 2025/1/8
 */
@ConfigurationProperties(prefix = "wvp.protocol")
@Data
public class WvpProperties {

  /** 鏄惁鍚敤WVP鍗忚妯″潡 */
  private boolean enabled = true;
}

