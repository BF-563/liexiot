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
import java.util.List;
import lombok.Data;
import org.springframework.util.StringUtils;

/**
 * todo @Author gitee.com/LiexIoT
 *
 * @since 2023/1/14 16:02
 */
@Data
@Schema
public class RuleConfig {

  @Schema(description = "鏌ヨ瀛楁")
  private String fields;

  @Schema(description = "搴旂敤id")
  private String appId;

  @Schema(description = "杩囨护鏉′欢")
  private String condition;

  @Schema(description = "鎵цsql")
  private List<RuleTarget> targets;

  public String getSql() {
    return String.format(
        "select %s from %s %s",
        fields, appId, StringUtils.isEmpty(condition) ? "" : " where " + condition);
  }
}

