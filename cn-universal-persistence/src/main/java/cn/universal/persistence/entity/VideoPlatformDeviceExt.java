/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 瑙嗛骞冲彴璁惧鎵╁睍琛ㄥ疄浣? * @Author: gitee.com/LiexIoT
 *
 */
package cn.universal.persistence.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 瑙嗛骞冲彴璁惧鎵╁睍琛? * 
 * 瀛樺偍鍚勮棰戝钩鍙拌澶囩殑鐗规湁瀛楁淇℃伅
 * 
 * @author gitee.com/LiexIoT
 * @version 2.0
 * @since 2025/11/08
 */
@Table(name = "video_platform_device_ext")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VideoPlatformDeviceExt implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 涓婚敭ID */
  @Id
  private Long id;

  /** 鍏宠仈涓昏〃璁惧ID */
  @Column(name = "device_id")
  private Long deviceId;

  /** 骞冲彴瀹炰緥鍞竴鏍囪瘑 */
  @Column(name = "instance_key")
  private String instanceKey;

  /** 骞冲彴渚ц澶嘔D */
  @Column(name = "platform_device_id")
  private String platformDeviceId;

  // ==================== WVP GB28181 鐗规湁瀛楁 ====================

  /** WVP瀛楃闆? GB2312/UTF-8 */
  @Column(name = "charset")
  private String charset;

  /** WVP浼犺緭鍗忚: UDP/TCP */
  @Column(name = "transport")
  private String transport;

  /** WVP娴佹ā寮? TCP-ACTIVE/TCP-PASSIVE/UDP */
  @Column(name = "stream_mode")
  private String streamMode;

  /** WVP涓绘満鍦板潃 */
  @Column(name = "host_address")
  private String hostAddress;

  /** WVP娉ㄥ唽鏈夋晥鏈?绉? */
  @Column(name = "expires")
  private Integer expires;

  /** WVP鏈€鍚庡績璺虫椂闂?*/
  @Column(name = "keepalive_time")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date keepaliveTime;

  /** WVP娉ㄥ唽鏃堕棿 */
  @Column(name = "register_time")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date registerTime;

  /** WVP娴佸獟浣撴湇鍔″櫒ID */
  @Column(name = "media_server_id")
  private String mediaServerId;

  // ==================== 娴峰悍ISC 璁惧绾х壒鏈夊瓧娈?====================

  /** 娴峰悍缂栫爜璁惧绱㈠紩鐮?*/
  @Column(name = "encode_dev_index_code")
  private String encodeDevIndexCode;

  /** 娴峰悍璁惧鑳藉姏闆嗙紪鐮?*/
  @Column(name = "device_capability_set")
  private String deviceCapabilitySet;

  // ==================== 澶у崕ICC鐗规湁瀛楁 ====================

  /** 澶у崕璁惧搴忓垪鍙?*/
  @Column(name = "device_sn")
  private String deviceSn;

  /** 澶у崕璁惧绫诲埆 */
  @Column(name = "device_category")
  private Integer deviceCategory;

  /** 澶у崕璁惧绫诲瀷 */
  @Column(name = "device_type")
  private String deviceType;

  /** 澶у崕鎵€灞炶€呯紪鐮?*/
  @Column(name = "owner_code")
  private String ownerCode;

  /** 澶у崕鍦ㄧ嚎鐘舵€? 0/1 */
  @Column(name = "is_online")
  private String isOnline;

  /** 澶у崕浼戠湢鐘舵€? 0-闈炰紤鐪?1-浼戠湢 */
  @Column(name = "sleep_stat")
  private Integer sleepStat;

  /** 澶у崕绗笁鏂逛唬鐞嗙鍙?*/
  @Column(name = "third_proxy_port")
  private Integer thirdProxyPort;

  /** 澶у崕绗笁鏂逛唬鐞嗘湇鍔″櫒缂栫爜 */
  @Column(name = "third_proxy_server_code")
  private String thirdProxyServerCode;

  /** 澶у崕license闄愬埗 */
  @Column(name = "license_limit")
  private Integer licenseLimit;

  /** 澶у崕绂荤嚎鍘熷洜 */
  @Column(name = "offline_reason")
  private String offlineReason;

  /** 澶у崕瀛愮郴缁熸爣璇?*/
  @Column(name = "sub_system")
  private String subSystem;

  /** 澶у崕鍗曞厓淇℃伅锛圝SON锛夊寘鍚玼nitType/channels绛?*/
  @Column(name = "units_info")
  private String unitsInfo;

  // ==================== 鎵╁睍瀛楁锛堥鐣欙級 ====================

  /** 鎵╁睍瀛楁1 */
  @Column(name = "ext_field1")
  private String extField1;

  /** 鎵╁睍瀛楁2 */
  @Column(name = "ext_field2")
  private String extField2;

  /** 鎵╁睍瀛楁3锛圝SON锛?*/
  @Column(name = "ext_field3")
  private String extField3;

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

