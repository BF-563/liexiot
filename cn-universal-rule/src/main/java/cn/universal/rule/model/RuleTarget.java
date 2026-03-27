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

package cn.universal.rule.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 鎺ㄩ€佺涓夋柟閰嶇疆 @Author gitee.com/LiexIoT
 *
 * @since 2023/1/14 16:25
 */
@Schema
@Data
public class RuleTarget {

  @Schema(description = "鎺ㄩ€乮d")
  private String id;

  @Schema(description = "鎺ㄩ€佺被鍨?)
  private String type;

  @Schema(description = "璇锋眰鍦板潃")
  private String url;
}

