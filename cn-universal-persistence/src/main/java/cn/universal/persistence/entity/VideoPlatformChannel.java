/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 瑙嗛骞冲彴閫氶亾琛ㄥ疄浣? * @Author: gitee.com/LiexIoT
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

/**
 * 瑙嗛骞冲彴閫氶亾琛? *
 * <p>瀛樺偍瑙嗛骞冲彴璁惧鐨勯€氶亾淇℃伅锛屼竴涓澶囧彲鍖呭惈澶氫釜閫氶亾
 *
 * @author gitee.com/LiexIoT
 * @version 2.0
 * @since 2025/11/08
 */
@Table(name = "video_platform_channel")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VideoPlatformChannel implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 涓婚敭ID */
  @Id private Long id;

  /** 鍏宠仈璁惧涓昏〃ID */
  @Column(name = "device_id")
  private Long deviceId;

  /** 骞冲彴瀹炰緥鍞竴鏍囪瘑 */
  @Column(name = "instance_key")
  private String instanceKey;

  /** 骞冲彴渚ц澶嘔D */
  @Column(name = "platform_device_id")
  private String platformDeviceId;

  /** 閫氶亾ID锛堝钩鍙颁晶鍞竴鏍囪瘑锛?*/
  @Column(name = "channel_id")
  private String channelId;

  // ==================== 閫氶亾鍏叡瀛楁 ====================

  /** 閫氶亾鍚嶇О */
  @Column(name = "channel_name")
  private String channelName;

  /** 閫氶亾鐘舵€? online/offline */
  @Column(name = "channel_status")
  private String channelStatus;

  /** 閫氶亾绫诲瀷: analog/digital/virtual */
  @Column(name = "channel_type")
  private String channelType;

  /** 鐖堕€氶亾ID锛堢骇鑱斿満鏅級 */
  @Column(name = "parent_id")
  private String parentId;

  /** 閫氶亾鍘傚晢 */
  @Column(name = "manufacturer")
  private String manufacturer;

  /** 閫氶亾鍨嬪彿 */
  @Column(name = "model")
  private String model;

  /** 閫氶亾鎵€鏈夎€?*/
  @Column(name = "owner")
  private String owner;

  /** 琛屾斂鍖哄垝 */
  @Column(name = "civil_code")
  private String civilCode;

  /** 瀹夎鍦板潃 */
  @Column(name = "address")
  private String address;

  /** 鏄惁鏈夊瓙璁惧: 0-鍚?1-鏄?*/
  @Column(name = "parental")
  private Integer parental;

  /** 淇′护瀹夊叏妯″紡 */
  @Column(name = "safety_way")
  private Integer safetyWay;

  /** 娉ㄥ唽鏂瑰紡 */
  @Column(name = "register_way")
  private Integer registerWay;

  /** 淇濆瘑灞炴€?*/
  @Column(name = "secrecy")
  private Integer secrecy;

  /** 閫氶亾IP鍦板潃 */
  @Column(name = "ip_address")
  private String ipAddress;

  /** 閫氶亾绔彛 */
  @Column(name = "port")
  private Integer port;

  /** 缁忓害 */
  @Column(name = "longitude")
  private String longitude;

  /** 绾害 */
  @Column(name = "latitude")
  private String latitude;

  /** 浜戝彴绫诲瀷: 0-涓嶆敮鎸?1-鐞冩満 2-鍗婄悆 3-鍥哄畾鏋満 4-閬ユ帶鏋満 */
  @Column(name = "ptz_type")
  private Integer ptzType;

  /** 浣嶇疆绫诲瀷 */
  @Column(name = "position_type")
  private Integer positionType;

  // ==================== WVP GB28181 閫氶亾绾х壒鏈夊瓧娈?====================

  /** WVP娴両D */
  @Column(name = "stream_id")
  private String streamId;

  /** WVP鍥芥爣娴両D */
  @Column(name = "gb_stream_id")
  private String gbStreamId;

  /** WVP鏄惁鏈夐煶棰?*/
  @Column(name = "has_audio")
  private Integer hasAudio;

  // ==================== 娴峰悍ISC 閫氶亾绾х壒鏈夊瓧娈?====================

  /** 娴峰悍鎽勫儚鏈哄敮涓€鏍囪瘑鐮?鐢ㄤ簬鎶撳浘/棰勮) */
  @Column(name = "camera_index_code")
  private String cameraIndexCode;

  /** 娴峰悍閫氶亾鍙?*/
  @Column(name = "channel_no")
  private String channelNo;

  /** 娴峰悍鎽勫儚鏈虹被鍨? 0-鏋満/1-鐞冩満/2-鍗婄悆 */
  @Column(name = "camera_type")
  private Integer cameraType;

  /** 娴峰悍鏄惁鏀寔浜戝彴: 0-鍚?1-鏄?*/
  @Column(name = "ptz")
  private Integer ptz;

  /** 娴峰悍閫氶亾鑳藉姏闆嗙紪鐮?*/
  @Column(name = "capability_set")
  private String capabilitySet;

  /** 娴峰悍瀹夎浣嶇疆 */
  @Column(name = "install_location")
  private String installLocation;

  // ==================== 澶у崕ICC 閫氶亾绾х壒鏈夊瓧娈?====================

  /** 澶у崕閫氶亾缂栫爜 */
  @Column(name = "channel_code")
  private String channelCode;

  /** 澶у崕閫氶亾搴忓彿 */
  @Column(name = "channel_seq")
  private Integer channelSeq;

  /** 澶у崕缂栫爜鏍煎紡 */
  @Column(name = "encode_format")
  private String encodeFormat;

  /** 澶у崕鍒嗚鲸鐜?*/
  @Column(name = "resolution")
  private String resolution;

  // ==================== 閫氶亾鑳藉姏涓庨厤缃?====================

  /** 閫氶亾鑳藉姏闆嗭紙JSON锛? 褰曞儚/鎶撳浘/瀵硅/鎶ヨ绛?*/
  @Column(name = "capabilities")
  private String capabilities;

  /** 娴侀厤缃紙JSON锛? 涓荤爜娴?瀛愮爜娴佸弬鏁?*/
  @Column(name = "stream_config")
  private String streamConfig;

  // ==================== 鎵╁睍瀛楁 ====================

  /** 鎵╁睍瀛楁1 */
  @Column(name = "ext_field1")
  private String extField1;

  /** 鎵╁睍瀛楁2 */
  @Column(name = "ext_field2")
  private String extField2;

  /** 鎵╁睍瀛楁3锛圝SON锛?*/
  @Column(name = "ext_field3")
  private String extField3;

  /** 鏄惁鍚敤锛?-绂佺敤锛?-鍚敤 */
  @Column(name = "enabled")
  private Integer enabled;

  /** 鍒涘缓鑰匢D */
  @Column(name = "create_id")
  private String createId;

  /** 鏇存柊鑰匢D */
  @Column(name = "update_id")
  private String updateId;

  /** 鍒涘缓鏃堕棿 */
  @Column(name = "create_time")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date createTime;

  /** 鏇存柊鏃堕棿 */
  @Column(name = "update_time")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date updateTime;
}

