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

@Table(name = "iot_device_log")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IoTDeviceLog implements Serializable {

  @Id private Long id;

  /** 鍞竴缂栫爜 */
  @Column(name = "iot_id", length = 128)
  private String iotId;

  /** 璁惧鑷韩搴忓彿 */
  @Column(name = "device_id")
  private String deviceId;

  /** 浜у搧ID */
  @Column(name = "product_key")
  private String productKey;

  /** 璁惧鍚嶇О */
  @Column(name = "device_name")
  private String deviceName;

  /** 娑堟伅绫诲瀷 */
  @Column(name = "message_type")
  private String messageType;

  /** 鎸囦护ID */
  @Column(name = "command_id")
  private String commandId;

  /** 鎸囦护ID */
  @Column(name = "command_status")
  private Integer commandStatus;

  /** 浜嬩欢鍚嶇О */
  private String event;

  /** 鍒涘缓鏃堕棿 */
  @Column(name = "create_time")
  private LocalDateTime createTime;

  /** 鍐呭 */
  private String content;

  private String point;
  private static final long serialVersionUID = 1L;
}

