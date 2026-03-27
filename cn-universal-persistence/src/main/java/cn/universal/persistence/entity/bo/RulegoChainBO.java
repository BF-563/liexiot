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

package cn.universal.persistence.entity.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * rulego瑙勫垯閾綛O
 *
 * @author gitee.com/LiexIoT
 * @since 2025/01/15
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema
public class RulegoChainBO implements Serializable {

  private static final long serialVersionUID = 1L;

  @Schema(description = "涓婚敭ID")
  private Long id;

  @Schema(description = "rulego瑙勫垯閾綢D")
  private String rulegoId;

  @Schema(description = "瑙勫垯閾惧悕绉?)
  private String chainName;

  @Schema(description = "瑙勫垯閾炬弿杩?)
  private String description;

  @Schema(description = "鍒涘缓浜簎nionId")
  private String creatorId;

  @Schema(description = "鍒涘缓浜哄鍚?)
  private String creatorName;

  @Schema(description = "鐘舵€?)
  private String status;

  @Schema(description = "瑙勫垯閾綝SL鍐呭")
  private String dslContent;

  @Schema(description = "鏈€鍚庡悓姝ユ椂闂?)
  private String lastSyncTime;

  @Schema(description = "鍒涘缓鏃堕棿")
  private String createTime;

  @Schema(description = "鏇存柊鏃堕棿")
  private String updateTime;

  @Schema(description = "鏄惁鍒犻櫎")
  private Integer deleted;

  @Schema(description = "椤电爜")
  private Integer pageNum;

  @Schema(description = "椤靛ぇ灏?)
  private Integer pageSize;
}

