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

import cn.universal.rule.model.RuleConfig;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * 娴嬭瘯sql璇锋眰 @Author gitee.com/LiexIoT
 *
 * @since 2023/1/14 14:16
 */
@Data
@Schema
public class RuleBo {

  @Schema(description = "瑙勫垯id")
  private Long id;

  private String creatorId;

  @Schema(description = "瑙勫垯鍚嶇О")
  private String ruleName;

  @Schema(description = "浜у搧key")
  private String productKey;

  @Schema(description = "鏁版嵁绾у埆")
  private String dataLevel;

  @Schema(description = "璁惧鍒嗙粍id")
  private String groupId;

  @Schema(description = "鍏宠仈璁惧id")
  private List<String> relationIds;

  @Schema(description = "妯℃嫙鏁版嵁")
  private String payload;

  @Schema(description = "瑙勫垯閰嶇疆")
  private RuleConfig config;

  /** 鎻忚堪 */
  @Schema(description = "鎻忚堪")
  private String description;
}

