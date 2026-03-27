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

package cn.universal.mqtt.protocol.entity;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * MQTT璁惧淇℃伅瀹炰綋
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MQTTDeviceInfo {

  /** 浜у搧Key */
  private String productKey;

  /** 璁惧ID */
  private String deviceId;

  /** 璁惧鍞竴鏍囪瘑 */
  private String deviceUniqueId;

  /** 璁惧鍚嶇О */
  private String deviceName;

  /** 璁惧鐘舵€?*/
  @Builder.Default private DeviceStatus status = DeviceStatus.OFFLINE;

  /** 鏈€鍚庢椿璺冩椂闂?*/
  private LocalDateTime lastActiveTime;

  /** 娉ㄥ唽鏃堕棿 */
  @Builder.Default private LocalDateTime registerTime = LocalDateTime.now();

  /** 鍏宠仈鐨凪QTT瀹㈡埛绔疘D */
  private String mqttClientId;

  /** 缃戝叧浜у搧Key锛堝鏋滄槸瀛愯澶囷級 */
  private String gatewayProductKey;

  /** 缃戝叧璁惧ID锛堝鏋滄槸瀛愯澶囷級 */
  private String gatewayDeviceId;

  /** 鏄惁涓虹綉鍏宠澶?*/
  @Builder.Default private boolean isGateway = false;

  /** 璁惧灞炴€?*/
  private String properties;

  /** 璁惧鏍囩 */
  private String tags;

  /** 璁惧鐘舵€佹灇涓?*/
  public enum DeviceStatus {
    ONLINE, // 鍦ㄧ嚎
    OFFLINE, // 绂荤嚎
    INACTIVE, // 涓嶆椿璺?    UNKNOWN // 鏈煡
  }

  /** 鑾峰彇璁惧鍞竴鏍囪瘑 */
  public String getDeviceUniqueId() {
    if (deviceUniqueId == null && productKey != null && deviceId != null) {
      deviceUniqueId = productKey + ":" + deviceId;
    }
    return deviceUniqueId;
  }

  /** 妫€鏌ユ槸鍚︿负瀛愯澶?*/
  public boolean isSubDevice() {
    return gatewayProductKey != null && gatewayDeviceId != null;
  }

  /** 鏇存柊鏈€鍚庢椿璺冩椂闂?*/
  public void updateLastActiveTime() {
    this.lastActiveTime = LocalDateTime.now();
    if (this.status == DeviceStatus.OFFLINE) {
      this.status = DeviceStatus.ONLINE;
    }
  }
}

