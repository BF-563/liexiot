/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 鏈枃浠剁敱 gitee.com/LiexIoT 寮€鍙戝苟鎷ユ湁鐗堟潈锛屾湭缁忔巿鏉冧弗绂佹搮鑷晢鐢ㄣ€佸鍒舵垨浼犳挱銆? * @Author: gitee.com/LiexIoT
 * @Email: wo8335224@gmail.com
 * @Wechat: outlookFil
 *
 */
package cn.universal.core.message;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Request implements Serializable {

  /** 搴旂敤鍞竴鏍囪瘑锛屽悓鏁版嵁搴擄紙app_unique_id锛?*/
  private String applicationId;

  /** 鐢ㄦ埛鏍囪瘑 */
  private String appUnionId;

  /** 浜у搧鍞竴鏍囪瘑 */
  private String productKey;

  /** 璁惧鍞竴鏍囪瘑 */
  private String iotId;

  /** 璁惧ID */
  private String deviceId;

  /** 娑堟伅鍘熸枃 */
  private String payload;

  /** 鍘熷瀛楄妭 */
  private byte[] payloadRaw;

  /** 璁惧鍚嶇О */
  private String deviceName;

  private String requestId;
}

