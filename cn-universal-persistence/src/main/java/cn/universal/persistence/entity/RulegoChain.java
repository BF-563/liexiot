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
 * rulego瑙勫垯閾剧鐞嗗疄浣? *
 * @author gitee.com/LiexIoT
 * @since 2025/01/15
 */
@Table(name = "rulego_chain")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RulegoChain implements Serializable {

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

  /** 瑙勫垯閾炬弿杩?*/
  @Schema(description = "瑙勫垯閾炬弿杩?)
  @Column(name = "description")
  private String description;

  /** 鍒涘缓浜簎nionId */
  @Schema(description = "鍒涘缓浜簎nionId")
  @Column(name = "creator_id")
  private String creatorId;

  /** 鍒涘缓浜哄鍚?*/
  @Schema(description = "鍒涘缓浜哄鍚?)
  @Column(name = "creator_name")
  private String creatorName;

  /** 鐘舵€侊細draft-鑽夌锛宒eployed-宸查儴缃诧紝stopped-宸插仠姝?*/
  @Schema(description = "鐘舵€?)
  @Column(name = "status")
  private String status;

  /** 瑙勫垯閾綝SL鍐呭(JSON鏍煎紡) */
  @Schema(description = "瑙勫垯閾綝SL鍐呭")
  @Column(name = "dsl_content")
  private String dslContent;

  /** 鏈€鍚庡悓姝ユ椂闂?*/
  @Schema(description = "鏈€鍚庡悓姝ユ椂闂?)
  @Column(name = "last_sync_time")
  private Date lastSyncTime;

  /** 鍒涘缓鏃堕棿 */
  @Schema(description = "鍒涘缓鏃堕棿")
  @Column(name = "create_time")
  private Date createTime;

  /** 鏇存柊鏃堕棿 */
  @Schema(description = "鏇存柊鏃堕棿")
  @Column(name = "update_time")
  private Date updateTime;

  /** 鏄惁鍒犻櫎锛?-鏈垹闄わ紝1-宸插垹闄?*/
  @Schema(description = "鏄惁鍒犻櫎")
  @Column(name = "deleted")
  private Integer deleted;
}

