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

package cn.universal.admin.network.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 缃戠粶绫诲瀷鏋氫妇
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Getter
@AllArgsConstructor
public enum NetworkTypeEnum {

  /** TCP瀹㈡埛绔?*/
  TCP_CLIENT("TCP_CLIENT", "TCP瀹㈡埛绔?, "tcp_parser_type"),

  /** TCP鏈嶅姟绔?*/
  TCP_SERVER("TCP_SERVER", "TCP鏈嶅姟绔?, "tcp_parser_type"),

  /** MQTT瀹㈡埛绔?*/
  MQTT_CLIENT("MQTT_CLIENT", "MQTT瀹㈡埛绔?, "mqtt_parser_type"),

  /** MQTT鏈嶅姟绔?*/
  MQTT_SERVER("MQTT_SERVER", "MQTT鏈嶅姟绔?, "mqtt_parser_type");

  /** 绫诲瀷浠ｇ爜 */
  private final String code;

  /** 绫诲瀷鍚嶇О */
  private final String name;

  /** 瀛楀吀绫诲瀷 */
  private final String dictType;

  /**
   * 鏍规嵁浠ｇ爜鑾峰彇鏋氫妇
   *
   * @param code 绫诲瀷浠ｇ爜
   * @return 鏋氫妇
   */
  public static NetworkTypeEnum getByCode(String code) {
    for (NetworkTypeEnum type : values()) {
      if (type.getCode().equals(code)) {
        return type;
      }
    }
    return null;
  }

  /**
   * 鏍规嵁浠ｇ爜鑾峰彇鍚嶇О
   *
   * @param code 绫诲瀷浠ｇ爜
   * @return 绫诲瀷鍚嶇О
   */
  public static String getNameByCode(String code) {
    NetworkTypeEnum type = getByCode(code);
    return type != null ? type.getName() : code;
  }

  /**
   * 鏍规嵁浠ｇ爜鑾峰彇瀛楀吀绫诲瀷
   *
   * @param code 绫诲瀷浠ｇ爜
   * @return 瀛楀吀绫诲瀷
   */
  public static String getDictTypeByCode(String code) {
    NetworkTypeEnum type = getByCode(code);
    return type != null ? type.getDictType() : null;
  }
}

