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
 * 瑙勫垯妯″瀷 @Author gitee.com/LiexIoT
 *
 * @since 2023/1/13 14:28
 */
@Table(name = "rule_model")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RuleModel implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 涓婚敭ID */
  @Id
  @KeySql(genId = SQenGenId.class)
  @Schema(description = "涓婚敭ID")
  private Long id;

  /** 瑙勫垯鍚嶇О */
  @Schema(description = "瑙勫垯鍚嶇О")
  @Column(name = "rule_name")
  private String ruleName;

  /** 鏁版嵁绾у埆 */
  @Schema(description = "鏁版嵁绾у埆")
  @Column(name = "data_level")
  private String dataLevel;

  /** 鎻忚堪 */
  @Schema(description = "鎻忚堪")
  @Column(name = "description")
  private String description;

  /** 鐘舵€?*/
  @Schema(description = "鐘舵€?)
  @Column(name = "status")
  private String status;

  ;

  /** 浜у搧KEY */
  @Schema(description = "浜у搧KEY")
  @Column(name = "product_key")
  private String productKey;

  /** 瑙勫垯閰嶇疆 */
  @Schema(description = "瑙勫垯閰嶇疆")
  @Column(name = "config")
  private String config;

  /** 鍒涘缓浜?*/
  @Schema(description = "鍒涘缓浜?)
  @Column(name = "creator_id")
  private String creatorId;

  /** 鍒涘缓鏃堕棿 */
  @Schema(description = "鍒涘缓鏃堕棿")
  @Column(name = "create_time")
  private Date createTime;

  /** 鍒涘缓鏃堕棿 */
  @Schema(description = "鍒涘缓鏃堕棿")
  @Column(name = "update_time")
  private Date updateTime;
}

