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

package cn.universal.persistence.entity.vo;

import cn.universal.common.annotation.Excel;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import java.io.Serializable;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IoTProductExportVO implements Serializable {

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
  @Excel(name = "浜у搧缂栧彿")
  private String productId;

  /**
   * 浜у搧KEY
   */
  @Column(name = "product_key")
  @Excel(name = "浜у搧KEY")
  private String productKey;

  /**
   * 浜у搧瀵嗛挜锛?鍨?瀵嗭級
   */
  @Column(name = "product_secret")
  private String productSecret;

  /**
   * 绗笁鏂瑰钩鍙?ctwing,onenet,alibaba,baidu
   */
  @Column(name = "third_platform")
  @Excel(name = "绗笁鏂瑰钩鍙?ctwing,onenet,alibaba,baidu")
  private String thirdPlatform;

  /**
   * 绗笁鏂瑰钩鍙伴厤缃俊鎭?   */
  @Column(name = "third_configuration")
  @Excel(name = "绗笁鏂瑰钩鍙伴厤缃俊鎭?)
  private String thirdConfiguration;

  /**
   * 鍘傚晢缂栧彿
   */
  @Column(name = "company_no")
  @Excel(name = "鍘傚晢缂栧彿")
  private String companyNo;

  /**
   * 鍒嗙被ID
   */
  @Column(name = "classified_id")
  //  @Excel(name = "鍒嗙被ID")
  private String classifiedId;

  /**
   * 缃戠粶缁勪欢锛氬叧鑱攏etwork琛?   */
  @Column(name = "network_union_id")
  //  @Excel(name = "缃戠粶缁勪欢锛氬叧鑱攏etwork琛?)
  private String networkUnionId;

  /**
   * 璁惧绫诲瀷: 缃戝叧锛岃澶?   */
  @Column(name = "device_node")
  @Excel(name = "璁惧绫诲瀷: 缃戝叧锛岃澶?)
  private String deviceNode;

  /**
   * 鎵€灞為」鐩?   */
  @Column(name = "gw_product_key")
  private String gwProductKey;

  /**
   * 鍒嗙被鍚嶇О
   */
  @Column(name = "classified_name")
  //  @Excel(name = "鍒嗙被鍚嶇О")
  private String classifiedName;

  /**
   * 娑堟伅鍗忚:
   */
  @Column(name = "message_protocol")
  //  @Excel(name = "娑堟伅鍗忚")
  private String messageProtocol;

  /**
   * 鍚嶇О
   */
  @Excel(name = "鍚嶇О")
  private String name;

  /**
   * 鍒涘缓鑰卛d
   */
  @Column(name = "creator_id")
  private String creatorId;

  /**
   * 浜у搧鐘舵€?   */
  @Excel(name = "浜у搧鐘舵€?)
  private Byte state;

  /**
   * 璇存槑
   */
  @Column(name = "`describe`")
  //  @Excel(name = "璇存槑")
  private String describe;

  /**
   * 鏁版嵁瀛樺偍绛栫暐
   */
  @Column(name = "store_policy")
  @Excel(name = "瀛樺偍绛栫暐")
  private String storePolicy;

  /**
   * 浼犺緭鍗忚: MQTT,COAP,UDP
   */
  @Column(name = "transport_protocol")
  @Excel(name = "浼犺緭鍗忚: MQTT,COAP,UDP")
  private String transportProtocol;

  /**
   * 鍥剧墖鍦板潃
   */
  @Column(name = "photo_url")
  @Excel(name = "鍥剧墖鍦板潃")
  private String photoUrl;

  /**
   * 鍗忚閰嶇疆
   */
  @Column(name = "configuration")
  @Excel(name = "浜у搧閰嶇疆")
  private String configuration;

  /**
   * 鍒涘缓鏃堕棿
   */
  @Column(name = "create_time")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date createTime;

  /**
   * 鏁版嵁瀛樺偍绛栫暐閰嶇疆
   */
  @Column(name = "store_policy_configuration")
  @Excel(name = "鏁版嵁瀛樺偍绛栫暐閰嶇疆")
  private String storePolicyConfiguration;

  /**
   * 鐗╂ā鍨?   */
  @Excel(name = "鐗╂ā鍨?)
  private String metadata;

  /**
   * 绗笁鏂瑰钩鍙颁骇鍝佷笅鍙戜俊鎭?   */
  @Excel(name = "绗笁鏂瑰钩鍙颁骇鍝佷笅鍙戜俊鎭?)
  private String thirdDownRequest;

  /**
   * 鍗忚鐘舵€?   */
  @Excel(name = "鍗忚鐘舵€?0鍋滅敤  1鍚敤")
  private Byte protocolState;

  /**
   * 鍗忚绫诲瀷
   */
  @Excel(name = "鍗忚绫诲瀷")
  private String protocolType;

  /**
   * 鍗忚閰嶇疆
   */
  @Excel(name = "缂栬В鐮佸崗璁厤缃?)
  private String protocolConfiguration;

  /**
   * 鍗忚缂栬В鐮佺ず渚?   */
  @Excel(name = "鍗忚缂栬В鐮佺ず渚?)
  private String example;
}

