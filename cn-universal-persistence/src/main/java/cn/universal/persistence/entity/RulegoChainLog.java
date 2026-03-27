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

package cn.universal.persistence.entity;

import cn.universal.persistence.common.inteceptor.SQenGenId;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tk.mybatis.mapper.annotation.KeySql;

/**
 * rulego瑙勫垯閾炬墽琛屾棩蹇楀疄浣? *
 * @author gitee.com/LiexIoT
 * @since 2025/01/15
 */
@Table(name = "rulego_chain_log")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RulegoChainLog implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 涓婚敭ID */
  @Id
  @KeySql(genId = SQenGenId.class)
  @Schema(description = "涓婚敭ID")
  private Long id;

  /** rulego瑙勫垯閾綢D */
  @Schema(description = "rulego瑙勫垯閾綢D")
  @Column(name = "rulego_id")
  private String rulegoId;

  /** 瑙勫垯閾惧悕绉?*/
  @Schema(description = "瑙勫垯閾惧悕绉?)
  @Column(name = "chain_name")
  private String chainName;

  /** 鎵цID */
  @Schema(description = "鎵цID")
  @Column(name = "execution_id")
  private String executionId;

  /** 杈撳叆鏁版嵁 */
  @Schema(description = "杈撳叆鏁版嵁")
  @Column(name = "input_data")
  private String inputData;

  /** 杈撳嚭鏁版嵁 */
  @Schema(description = "杈撳嚭鏁版嵁")
  @Column(name = "output_data")
  private String outputData;

  /** 鎵ц鐘舵€侊細success-鎴愬姛锛宖ailed-澶辫触 */
  @Schema(description = "鎵ц鐘舵€?)
  @Column(name = "execution_status")
  private String executionStatus;

  /** 閿欒淇℃伅 */
  @Schema(description = "閿欒淇℃伅")
  @Column(name = "error_message")
  private String errorMessage;

  /** 鎵ц鑰楁椂(姣) */
  @Schema(description = "鎵ц鑰楁椂")
  @Column(name = "execution_time")
  private Long executionTime;

  /** 鍒涘缓鏃堕棿 */
  @Schema(description = "鍒涘缓鏃堕棿")
  @Column(name = "create_time")
  private Date createTime;
}

