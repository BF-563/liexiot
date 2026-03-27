/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 瑙嗛骞冲彴璁惧涓昏〃瀹炰綋
 * @Author: gitee.com/LiexIoT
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
 * 瑙嗛骞冲彴璁惧涓昏〃
 * 
 * 瀛樺偍鍚勮棰戝钩鍙拌澶囩殑鍏叡瀛楁淇℃伅
 * 
 * @author gitee.com/LiexIoT
 * @version 2.0
 * @since 2025/11/08
 */
@Table(name = "video_platform_device")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VideoPlatformDevice implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 涓婚敭ID */
  @Id
  private Long id;

  /** 骞冲彴瀹炰緥鍞竴鏍囪瘑 */
  @Column(name = "instance_key")
  private String instanceKey;

  /** 璁惧ID锛堝钩鍙颁晶鍞竴鏍囪瘑锛?*/
  @Column(name = "device_id")
  private String deviceId;

  /** 璁惧鍚嶇О */
  @Column(name = "device_name")
  private String deviceName;

  /** 璁惧鐘舵€? online/offline/1/0绛?*/
  @Column(name = "device_status")
  private String deviceStatus;

  /** 璁惧鍨嬪彿 */
  @Column(name = "device_model")
  private String deviceModel;

  /** 璁惧IP鍦板潃 */
  @Column(name = "device_ip")
  private String deviceIp;

  /** 璁惧绔彛 */
  @Column(name = "device_port")
  private Integer devicePort;

  /** 璁惧鍘傚晢 */
  @Column(name = "manufacturer")
  private String manufacturer;

  /** 鎵€灞炵粍缁嘔D */
  @Column(name = "org_id")
  private String orgId;

  /** 鎵€灞炵粍缁囧悕绉?*/
  @Column(name = "org_name")
  private String orgName;

  /** 缁忓害锛坙ongitude锛?*/
  @Column(name = "gps_x")
  private String gpsX;

  /** 绾害锛坙atitude锛?*/
  @Column(name = "gps_y")
  private String gpsY;

  /** Z杞撮珮搴︼紙altitude锛?*/
  @Column(name = "gps_z")
  private String gpsZ;

  /** 璁惧閰嶇疆锛圝SON锛夊寘鍚玞hannelList銆佽兘鍔涢泦绛夊叕鍏辨墿灞曚俊鎭?*/
  @Column(name = "configuration")
  private String configuration;

  /** 澶囨敞璇存槑 */
  @Column(name = "remark")
  private String remark;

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

