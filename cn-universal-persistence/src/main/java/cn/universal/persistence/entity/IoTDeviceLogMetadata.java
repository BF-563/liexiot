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
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Table(name = "iot_device_log_metadata")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IoTDeviceLogMetadata implements Serializable {

  @Id private Long id;

  @Column(name = "iot_id")
  private String iotId;

  /** 浜у搧鍞竴鏍囪瘑 */
  @Column(name = "product_key")
  private String productKey;

  /** 璁惧鍚嶇О */
  @Column(name = "device_name", length = 64)
  private String deviceName;

  @Column(name = "device_id", length = 64)
  private String deviceId;

  /** 娑堟伅绫诲瀷 */
  @Column(name = "message_type")
  private String messageType;

  @Column(length = 32)
  private String event;

  /** 灞炴€?*/
  private String property;

  private String ext1;

  private String ext2;

  private String ext3;

  /** 鍙戠敓鏃堕棿 */
  @Column(name = "create_time")
  private LocalDateTime createTime;

  /** 鍏朵粬 */
  private String content;

  private static final long serialVersionUID = 1L;
}

