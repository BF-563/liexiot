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
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Table(name = "iot_device_shadow")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IoTDeviceShadow implements Serializable {

  @Id private Long id;

  /** 鏈钩鍙拌澶囧敮涓€鏍囪瘑绗?*/
  @Column(name = "iot_id")
  private String iotId;

  /** 浜у搧KEY */
  @Column(name = "product_key")
  private String productKey;

  /** 璁惧鑷韩搴忓彿 */
  @Column(name = "device_id")
  private String deviceId;

  /** 绗笁鏂瑰钩鍙拌澶嘔D鍞竴鏍囪瘑绗?*/
  @Column(name = "ext_device_id")
  private String extDeviceId;

  /** 娉ㄥ唽鏃堕棿 */
  @Column(name = "active_time")
  private Date activeTime;

  /** 婵€娲绘椂闂?*/
  @Column(name = "online_time")
  private Date onlineTime;

  /** 鏈€鍚庨€氫俊鏃堕棿 */
  @Column(name = "last_time")
  private Date lastTime;

  /** 鏇存柊鏃堕棿 */
  @Column(name = "update_date")
  private Date updateDate;

  /** 褰卞瓙鏁版嵁 */
  private String metadata;

  @Column(name = "`instance`")
  private String instance;

  /** 鐗堟湰鍙?*/
  @Column(name = "version")
  private Long version;

  private static final long serialVersionUID = 1L;
}

