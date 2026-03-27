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

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Table(name = "iot_device_subscribe")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IoTDeviceSubscribe implements Serializable {

  @Id private Long id;

  /** 娑堟伅绫诲埆锛氬睘鎬э紙PROPERTIES锛夛紝鎸囦护锛圧EPLY锛夛紝浜嬩欢锛圗VENT锛夛紝涓婁笅绾匡紙EVENT锛歰nline,offline锛夛紝鎵€鏈?*/
  @Column(name = "msg_type")
  private String msgType;

  /** 璁㈤槄绾у埆锛氳澶囩骇锛屼骇鍝佺骇 */
  @Column(name = "sub_type")
  private String subType;

  /** 璁惧deviceId */
  @Column(name = "device_id")
  private String deviceId;

  /** 浜у搧ID鎴栬€呰澶囧敮涓€鏍囪瘑 */
  @Column(name = "product_key")
  private String productKey;

  /** 浜у搧ID鎴栬€呰澶囧敮涓€鏍囪瘑 */
  @Column(name = "iot_id")
  private String iotId;

  /** 璁㈤槄鍦板潃 */
  private String url;

  /** 涓婚 */
  private String topic;

  /** 鍒涘缓鏃堕棿 */
  @Column(name = "create_date")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date createDate;

  /** 鍒涘缓浜?*/
  private String creater;

  /** 瀹炰緥缂栧彿(搴旂敤鏍囪瘑) */
  @Column(name = "`instance`")
  private String instance;

  /** 鏄惁鍚敤 */
  private Boolean enabled;

  private static final long serialVersionUID = 1L;
}

