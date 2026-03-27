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
package cn.universal.common.constant;

/**
 * 缃戠粶绫诲瀷甯搁噺绫?鐢ㄤ簬鏇挎崲纭紪鐮佺殑缃戠粶绫诲瀷瀛楃涓? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
public final class NetworkTypeConstants {

  private NetworkTypeConstants() {
    // 绉佹湁鏋勯€犲嚱鏁帮紝闃叉瀹炰緥鍖?  }

  // TCP鐩稿叧
  public static final String TCP_CLIENT = "TCP_CLIENT";
  public static final String TCP_SERVER = "TCP_SERVER";

  // MQTT鐩稿叧
  public static final String MQTT_CLIENT = "MQTT_CLIENT";
  public static final String MQTT_SERVER = "MQTT_SERVER";

  // HTTP鐩稿叧
  public static final String HTTP_CLIENT = "HTTP_CLIENT";
  public static final String HTTP_SERVER = "HTTP_SERVER";

  // WebSocket鐩稿叧
  public static final String WEB_SOCKET_CLIENT = "WEB_SOCKET_CLIENT";
  public static final String WEB_SOCKET_SERVER = "WEB_SOCKET_SERVER";

  // UDP鐩稿叧
  public static final String UDP = "UDP";

  // CoAP鐩稿叧
  public static final String COAP_CLIENT = "COAP_CLIENT";
  public static final String COAP_SERVER = "COAP_SERVER";
}

