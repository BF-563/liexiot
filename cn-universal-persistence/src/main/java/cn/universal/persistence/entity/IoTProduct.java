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

@Table(name = "iot_product")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IoTProduct implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * 涓婚敭ID
   */
  @Id
  private Long id;

  /**
   * 浜у搧缂栧彿
   */
  @Column(name = "product_id")
  private String productId;

  /**
   * 浜у搧鏍囩
   */
  @Column(name = "tags")
  private String tags;

  /**
   * 浜у搧KEY
   */
  @Column(name = "product_key")
  private String productKey;

  /**
   * 浜у搧瀵嗛挜锛?鍨?瀵嗭級
   */
  @Column(name = "product_secret")
//  @SensitiveField(showPrefix = 3, showSuffix = 3)
  private String productSecret;

  /**
   * 鎺ュ叆鏂瑰紡
   */
  @Column(name = "third_platform")
  private String thirdPlatform;

  /**
   * 绗笁鏂瑰钩鍙伴厤缃俊鎭?   */
  @Column(name = "third_configuration")
  private String thirdConfiguration;

  /**
   * 鍘傚晢缂栧彿
   */
  @Column(name = "company_no")
  private String companyNo;

  /**
   * 鍒嗙被ID
   */
  @Column(name = "classified_id")
  private String classifiedId;

  /**
   * 缃戠粶缁勪欢锛氬叧鑱攏etwork琛?   */
  @Column(name = "network_union_id")
  private String networkUnionId;

  /**
   * 璁惧绫诲瀷: 缃戝叧锛岃澶?   */
  @Column(name = "device_node")
  private String deviceNode;

  /**
   * 鎵€灞炵綉鍏宠澶囩殑ProductKey
   */
  @Column(name = "gw_product_key")
  private String gwProductKey;

  /**
   * 鍒嗙被鍚嶇О
   */
  @Column(name = "classified_name")
  private String classifiedName;

  /**
   * 娑堟伅鍗忚:
   */
  @Column(name = "message_protocol")
  private String messageProtocol;

  /**
   * 鍚嶇О
   */
  private String name;

  /**
   * 鍒涘缓鑰卛d
   */
  @Column(name = "creator_id")
  private String creatorId;

  /**
   * 浜у搧鐘舵€?   */
  private Byte state;

  /**
   * 璇存槑
   */
  @Column(name = "`describe`")
  private String describe;

  /**
   * 鏁版嵁瀛樺偍绛栫暐
   */
  @Column(name = "store_policy")
  private String storePolicy;

  /**
   * 浼犺緭鍗忚: MQTT,COAP,UDP
   */
  @Column(name = "transport_protocol")
  private String transportProtocol;

  /**
   * 鍥剧墖鍦板潃
   */
  @Column(name = "photo_url")
  private String photoUrl;

  /**
   * 鍒涘缓鏃堕棿
   */
  @Column(name = "create_time")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date createTime;

  /**
   * 鍗忚閰嶇疆
   */
  private String configuration;

  /**
   * 鏁版嵁瀛樺偍绛栫暐閰嶇疆
   */
  @Column(name = "store_policy_configuration")
  private String storePolicyConfiguration;

  /**
   * 鐗╂ā鍨?   */
  private String metadata;

  /**
   * 绗笁鏂瑰钩鍙颁骇鍝佷笅鍙戜俊鎭?   */
  private String thirdDownRequest;

  @Column(name = "update_time")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date updateTime;

  @Column(name = "instance")
  private String instance;

  @Column(name = "is_deleted")
  private Integer isDeleted;
}

