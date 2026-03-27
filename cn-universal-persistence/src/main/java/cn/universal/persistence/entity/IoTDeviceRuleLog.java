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

@Table(name = "iot_device_rule_log")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IoTDeviceRuleLog implements Serializable {

  @Id private Long id;

  /** 涓氬姟ID */
  @Column(name = "c_id")
  private String cId;

  /** 涓氬姟鍚嶇О */
  @Column(name = "c_name")
  private String cName;

  /** 鎵ц鐘舵€?*/
  @Column(name = "c_status")
  private Byte cStatus;

  /** 1-鍦烘櫙鑱斿姩锛?-鏁版嵁娴佽浆 */
  @Column(name = "c_type")
  private Byte cType;

  /** 鏉′欢 */
  private String conditions;

  @Column(name = "create_by")
  private String createBy;

  @Column(name = "create_time")
  private Date createTime;

  @Column(name = "update_time")
  private Date updateTime;

  @Column(name = "c_device_meta")
  private String cDeviceMeta;

  private String content;

  private static final long serialVersionUID = 1L;
}

