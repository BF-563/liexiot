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

package cn.universal.persistence.entity.vo;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.persistence.entity.RuleModel;
import cn.universal.persistence.entity.RuleModelInstance;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

/**
 * 瑙勫垯妯″瀷 @Author gitee.com/LiexIoT
 *
 * @since 2023/1/13 14:28
 */
@Data
@Schema
@NoArgsConstructor
public class RuleModelVO implements Serializable {

  private static final long serialVersionUID = 1L;

  @Schema(description = "涓婚敭ID")
  private Long id;

  @Schema(description = "瑙勫垯鍚嶇О")
  private String ruleName;

  /** 鏁版嵁绾у埆 */
  @Schema(description = "鏁版嵁绾у埆")
  private String dataLevel;

  @Schema(description = "浜у搧KEY")
  private String productKey;

  @Schema(description = "鎻忚堪")
  private String description;

  @Schema(description = "鐘舵€?)
  private String status;

  @Schema(description = "瑙勫垯閰嶇疆")
  private String config;

  @Schema(description = "鍒嗙粍id")
  private String groupId;

  @Schema(description = "鍏宠仈璁惧id")
  private List<String> relationIds;

  @Schema(description = "鍒涘缓浜?)
  private String creatorId;

  @Schema(description = "鍒涘缓鏃堕棿")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date createTime;

  public RuleModelVO(RuleModel ruleModel, List<RuleModelInstance> instances) {
    BeanUtils.copyProperties(ruleModel, this);

    if ("group".equals(this.dataLevel)) {
      this.groupId = instances.get(0).getRelationId();
    }

    if ("device".equals(this.dataLevel)) {
      this.relationIds =
          instances.stream().map(RuleModelInstance::getRelationId).collect(Collectors.toList());
    }
  }

  public JSONObject getConfig() {
    return JSONUtil.parseObj(config);
  }
}

