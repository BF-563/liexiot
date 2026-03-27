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

package cn.universal.persistence.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 棣栭〉缁熻鏁版嵁 */
@Data
@Schema
public class IndexQueryDTO {

  @Schema(description = "搴旂敤鏁?)
  private Integer apps;

  @Schema(description = "浜у搧鏁?)
  private Integer product;

  @Schema(description = "瑙勫垯鏁?)
  private Integer rule;

  @Schema(description = "璁惧鎬绘暟")
  private Integer device;

  @Schema(description = "鍦ㄧ嚎鏁?)
  private Integer online;

  @Schema(description = "绂荤嚎鏁?)
  private Integer offline;
}

