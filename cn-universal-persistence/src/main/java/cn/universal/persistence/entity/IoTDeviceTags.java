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

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Table(name = "iot_device_tags")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IoTDeviceTags implements Serializable {

  @Id private Long id;

  /** 璁惧deviceId */
  @Column(name = "device_id")
  private String deviceId;

  /** 浜у搧ID鎴栬€呰澶囧敮涓€鏍囪瘑 */
  @Column(name = "product_key")
  private String productKey;

  @Column(name = "iot_id")
  private String iotId;

  @Column(name = "create_time")
  private Long createTime;

  @Column(name = "`name`")
  private String name;

  private String description;

  @Column(name = "`type`")
  private String type;

  @Column(name = "`value`")
  private String value;

  @Column(name = "`key`")
  private String key;

  @Column(name = "`instance`")
  private String instance;

  private static final long serialVersionUID = 1L;
}

