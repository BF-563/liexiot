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

import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 璁惧鍜屽洿鏍忎腑闂磋〃 @Author gitee.com/LiexIoT
 *
 * @since 2023/8/5 8:51
 */
@Table(name = "iot_device_fence_rel")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IoTDeviceFenceRel implements Serializable {

  @Id private Long id;

  /** 鍥存爮id */
  private Long fenceId;

  /** 璁惧鍞竴鏍囪瘑绗?*/
  private String iotId;

  /** 璁惧搴忓垪鍙?*/
  private String deviceId;

  /** 鍒涘缓浜?*/
  private String creatorId;

  /** 鍒涘缓鏃堕棿 */
  private Date createDate;
}

