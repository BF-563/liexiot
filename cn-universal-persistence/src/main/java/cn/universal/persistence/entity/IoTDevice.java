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

import cn.universal.common.annotation.Excel;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Table(name = "iot_device")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IoTDevice implements Serializable {

  private static final long serialVersionUID = 1L;
  @Id private Long id;

  /** 瀵瑰璁惧鍞竴鏍囪瘑绗?*/
  @Column(name = "iot_id")
  private String iotId;

  /** 璁惧鑷韩搴忓彿 */
  @Excel(name = "璁惧搴忓垪鍙?)
  @Column(name = "device_id")
  private String deviceId;

  /** 瀹炰緥鍚嶇О */
  // @Excel(name = "瀹炰緥鍚嶇О")
  @Column(name = "instance")
  private String instance;

  /** 褰掑睘搴旂敤 */
  @Column(name = "application")
  private String application;

  /** 婵€娲绘椂闂?*/
  @Column(name = "registry_time")
  private Integer registryTime;

  /** 鏈€鍚庝笂绾挎椂闂?*/
  @Column(name = "online_time")
  private Long onlineTime;

  /** 绗笁鏂硅澶嘔D鍞竴鏍囪瘑绗?*/
  @Column(name = "ext_device_id")
  private String extDeviceId;

  /** 璁惧鍚嶇О */
  @Column(name = "product_name")
  private String productName;

  /** 缃戝叧浜у搧ProductKey */
  @Excel(name = "缃戝叧浜у搧ProductKey")
  @Column(name = "gw_product_key")
  private String gwProductKey;

  /** 璁惧瀵嗛挜 */
  @Excel(name = "璁惧瀵嗛挜")
  @Column(name = "device_secret")
  private String deviceSecret;

  /** 浜у搧key */
  @Column(name = "product_key")
  private String productKey;

  /** 璁惧瀹炰緥鍚嶇О */
  @Excel(name = "璁惧鍚嶇О")
  @Column(name = "device_name")
  private String deviceName;

  @Column(name = "creator_id")
  private String creatorId;

  /** 鎵╁睍瀛楁1 */
  @Column(name = "ext1")
  private String ext1;

  /** 鎵╁睍瀛楁2 */
  @Column(name = "ext2")
  private String ext2;

  /** 鎵╁睍瀛楁3 */
  @Column(name = "ext3")
  private String ext3;

  /** 鎵╁睍瀛楁4 */
  @Column(name = "ext4")
  private String ext4;

  /** CSQ淇″彿寮哄害 */
  @Column(name = "signal_strength")
  private String signalStrength;

  /** 璁惧鏍囩 */
  @Column(name = "device_tag")
  private String deviceTag;

  /** 璁惧鍦板潃 */
  @Column(name = "device_address")
  private String deviceAddress;

  /** 0-绂荤嚎锛?-鍦ㄧ嚎 */
  @Excel(name = "鍦ㄧ嚎鐘舵€?)
  private Boolean state;

  /** 璇存槑 */
  @Excel(name = "澶囨敞")
  private String detail;

  @Column(name = "create_time")
  private Long createTime;

  /** 娲剧敓鍏冩暟鎹?鏈夌殑璁惧鐨勫睘鎬э紝鍔熻兘锛屼簨浠跺彲鑳戒細鍔ㄦ€佺殑娣诲姞 */
  @Column(name = "derive_metadata")
  private String deriveMetadata;

  /** 鍏朵粬閰嶇疆 */
  @Column(name = "configuration")
  private String configuration;

  /** 鍖哄煙ID */
  private String areasId;

  /** 鍧愭爣 */
  // @Excel(name = "璁惧鍧愭爣")
  private String coordinate;

  @Transient private String deviceNode;

  @Transient private String thirdPlatform;

  /** 绾害 */
  @Excel(name = "绾害")
  private transient String latitude;

  /** 缁忓害 */
  @Excel(name = "缁忓害")
  private transient String longitude;

  /** 璇锋眰鍙傛暟 */
  @Builder.Default private Map<String, Object> params = new HashMap<>();

  /** 鎺ユ敹棰濆鍙傛暟 */
  @Excel(name = "鍏朵粬閰嶇疆")
  @Builder.Default
  private Map<String, Object> otherParams = new HashMap<>();
}

