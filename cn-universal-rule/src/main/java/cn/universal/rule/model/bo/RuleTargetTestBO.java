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

package cn.universal.rule.model.bo;

import cn.universal.rule.model.RuleTarget;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * todo @Author gitee.com/LiexIoT
 *
 * @since 2023/1/18 15:36
 */
@Data
@Schema
public class RuleTargetTestBO {

  public RuleTarget ruleTarget;

  public String param;
}

