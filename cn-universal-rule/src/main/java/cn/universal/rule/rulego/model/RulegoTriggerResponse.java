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
 * rulego瑙﹀彂鍝嶅簲
 *
 * @author gitee.com/LiexIoT
 * @since 2025/01/15
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RulegoTriggerResponse {

  /** 鏄惁鎴愬姛 */
  private boolean success;

  /** 鍝嶅簲娑堟伅 */
  private String message;

  /** 鍝嶅簲浠ｇ爜 */
  private String code;

  /** 鎵ц缁撴灉 */
  private Object data;

  /** 鎵цID */
  private String executionId;
}

