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
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tk.mybatis.mapper.annotation.KeySql;

/**
 * 瑙勫垯瀹炰緥 @Author gitee.com/LiexIoT
 *
 * @since 2023/1/13 14:28
 */
@Table(name = "rule_model_instance")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RuleModelInstance implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 涓婚敭ID */
  @Id
  @KeySql(genId = SQenGenId.class)
  private Long id;

  /** 妯″瀷id */
  @Column(name = "model_id")
  private Long modelId;

  /** 鍏宠仈绫诲瀷 */
  @Column(name = "relation_type")
  private String relationType;

  /** 鍏宠仈id */
  @Column(name = "relation_id")
  private String relationId;
}

