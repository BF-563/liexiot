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

package cn.universal.persistence.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/11/15
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class IoTAPIQuery extends BasePage {

  @Schema(name = "extDeviceId", description = "缃戝叧璁惧deviceId銆佺涓夋柟骞冲彴iotId")
  private String extDeviceId;

  @Schema(name = "applicationId", description = "搴旂敤涓婚敭Id")
  private String applicationId;

  @Schema(name = "iotUnionId", description = "璁惧褰掑睘鑰咃紝涓€鑸槸createId")
  private String iotUnionId;

  @Schema(name = "iotId", description = "productKey+deviceId")
  private String iotId;

  @Schema(name = "productName", description = "浜у搧鍚嶇О")
  private String productName;

  private String productKey;

  private String deviceName;

  private String deviceId;

  /** 浼犺緭鍗忚 */
  private String transportProtocol;

  private String deviceNode;

  private String companyNo;

  /** 浜у搧鍨嬪彿锛涗緥濡?WS101-470M */
  private String productId;

  /** 缁忓害 */
  private String longitude;

  /** 缁村害 */
  private String latitude;

  private String gwProductKey;

  /** 澶囨敞璇存槑 */
  private String detail;
}

