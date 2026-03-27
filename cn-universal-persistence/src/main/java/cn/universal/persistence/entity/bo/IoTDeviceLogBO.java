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

package cn.universal.persistence.entity.bo;

import cn.universal.common.domain.BaseEntity;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class IoTDeviceLogBO extends BaseEntity {

  private static final long serialVersionUID = 1L;

  /** 鏃ュ織ID锛岄潪鑷 */
  private Long id;

  /** 璁惧缂栫爜 */
  private String iotId;

  /** 璁惧搴忓垪鍙?*/
  private String deviceId;

  /** 绗笁鏂硅澶嘔D鍞竴鏍囪瘑绗?*/
  @Transient private String extDeviceId;

  /** 浜у搧ID */
  private String productKey;

  /** 璁惧鍚嶇О */
  private String deviceName;

  /** 娑堟伅绫诲瀷 */
  private String messageType;

  /** 鍏徃鍚嶇О */
  private String companyNo;

  /** 鍗忚鍚嶇О */
  private String protocol;

  /** 鑺傜偣绫诲瀷 */
  private String deviceNode;

  /** 璁惧鍒嗙被缂栧彿 */
  private String classifiedId;

  /** 缁勭粐ID */
  private String orgId;

  /** 浜嬩欢鍚嶇О */
  private String event;

  /** 鍒涘缓浜?*/
  private String createId;

  /** 缁忕含搴?*/
  private String point;

  /** 鍐呭 */
  private String content;
}

