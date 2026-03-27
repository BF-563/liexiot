/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 鏈枃浠剁敱 gitee.com/LiexIoTXin 寮€鍙戝苟鎷ユ湁鐗堟潈锛屾湭缁忔巿鏉冧弗绂佹搮鑷晢鐢ㄣ€佸鍒舵垨浼犳挱銆? * @Author: gitee.com/LiexIoTXin
 * @Email: wo8335224@gmail.com
 * @Wechat: outlookFil
 *
 *
 */
package cn.universal.common.enums;

public enum NetworkType {
  TCP_CLIENT("TCP_CLIENT", "TCP瀹㈡埛绔?),
  TCP_SERVER("TCP_SERVER", "TCP鏈嶅姟"),
  // MQTT
  MQTT_CLIENT("MQTT_CLIENT", "MQTT瀹㈡埛绔?),
  MQTT_SERVER("MQTT_SERVER", "MQTT鏈嶅姟"),

  HTTP_CLIENT("HTTP_CLIENT", "HTTP瀹㈡埛绔?),
  HTTP_SERVER("HTTP_SERVER", "HTTP鏈嶅姟"),

  WEB_SOCKET_CLIENT("WEB_SOCKET_CLIENT", "WebSocket瀹㈡埛绔?),
  WEB_SOCKET_SERVER("WEB_SOCKET_SERVER", "WebSocket鏈嶅姟"),

  UDP("UDP", "UDP"),

  COAP_CLIENT("COAP_CLIENT", "CoAP瀹㈡埛绔?),
  COAP_SERVER("COAP_SERVER", "CoAP鏈嶅姟");

  private final String id;
  private final String description;

  NetworkType(String id, String description) {
    this.id = id;
    this.description = description;
  }

  public String getId() {
    return id;
  }

  public String getDescription() {
    return description;
  }
}

