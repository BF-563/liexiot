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

package cn.universal.admin.network.utils;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.persistence.entity.Network;
import lombok.extern.slf4j.Slf4j;

/**
 * 缃戠粶缁勪欢閰嶇疆宸ュ叿绫? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j
public class NetworkConfigUtil {

  /**
   * 楠岃瘉缃戠粶缁勪欢閰嶇疆
   *
   * @param network 缃戠粶缁勪欢
   * @return 楠岃瘉缁撴灉
   */
  public static boolean validateConfig(Network network) {
    if (network == null) {
      return false;
    }

    // 楠岃瘉蹇呭～瀛楁
    if (StrUtil.isBlank(network.getType())
        || StrUtil.isBlank(network.getUnionId())
        || StrUtil.isBlank(network.getName())) {
      return false;
    }

    // 楠岃瘉閰嶇疆JSON鏍煎紡
    if (StrUtil.isNotBlank(network.getConfiguration())) {
      try {
        JSONUtil.parseObj(network.getConfiguration());
      } catch (Exception e) {
        log.warn("缃戠粶缁勪欢閰嶇疆JSON鏍煎紡閿欒: {}", e.getMessage());
        return false;
      }
    }

    return true;
  }

  /**
   * 楠岃瘉TCP閰嶇疆
   *
   * @param config 閰嶇疆JSON瀛楃涓?   * @return 楠岃瘉缁撴灉
   */
  public static boolean validateTcpConfig(String config) {
    if (StrUtil.isBlank(config)) {
      return false;
    }

    try {
      JSONObject jsonConfig = JSONUtil.parseObj(config);

      // 楠岃瘉蹇呭～瀛楁
      if (!jsonConfig.containsKey("host") || !jsonConfig.containsKey("port")) {
        return false;
      }

      // 楠岃瘉绔彛鑼冨洿
      int port = jsonConfig.getInt("port", 0);
      if (port <= 0 || port > 65535) {
        return false;
      }

      return true;
    } catch (Exception e) {
      log.warn("TCP閰嶇疆楠岃瘉澶辫触: {}", e.getMessage());
      return false;
    }
  }

  /**
   * 楠岃瘉MQTT閰嶇疆
   *
   * @param config 閰嶇疆JSON瀛楃涓?   * @return 楠岃瘉缁撴灉
   */
  public static boolean validateMqttConfig(String config) {
    if (StrUtil.isBlank(config)) {
      return false;
    }

    try {
      JSONObject jsonConfig = JSONUtil.parseObj(config);

      // 楠岃瘉蹇呭～瀛楁
      if (!jsonConfig.containsKey("host")) {
        return false;
      }

      // 楠岃瘉QoS鑼冨洿
      if (jsonConfig.containsKey("defaultQos")) {
        int qos = jsonConfig.getInt("defaultQos", -1);
        if (qos < 0 || qos > 2) {
          return false;
        }
      }

      // 楠岃瘉蹇冭烦闂撮殧
      if (jsonConfig.containsKey("keepAliveInterval")) {
        int keepAlive = jsonConfig.getInt("keepAliveInterval", 0);
        if (keepAlive < 0) {
          return false;
        }
      }

      return true;
    } catch (Exception e) {
      log.warn("MQTT閰嶇疆楠岃瘉澶辫触: {}", e.getMessage());
      return false;
    }
  }

  /**
   * 鏍规嵁缃戠粶绫诲瀷楠岃瘉閰嶇疆
   *
   * @param network 缃戠粶缁勪欢
   * @return 楠岃瘉缁撴灉
   */
  public static boolean validateConfigByType(Network network) {
    if (network == null
        || StrUtil.isBlank(network.getType())
        || StrUtil.isBlank(network.getConfiguration())) {
      return false;
    }

    switch (network.getType()) {
      case "TCP_CLIENT":
      case "TCP_SERVER":
        return validateTcpConfig(network.getConfiguration());
      case "MQTT_CLIENT":
      case "MQTT_SERVER":
        return validateMqttConfig(network.getConfiguration());
      default:
        return false;
    }
  }

  /**
   * 鑾峰彇榛樿TCP閰嶇疆
   *
   * @return 榛樿TCP閰嶇疆
   */
  public static String getDefaultTcpConfig() {
    JSONObject config = new JSONObject();
    config.set("host", "0.0.0.0");
    config.set("port", 8080);
    config.set("ssl", false);
    config.set("allIdleTime", 0);
    config.set("readerIdleTime", 360);
    config.set("writerIdleTime", 0);
    config.set("decoderType", "STRING");
    config.set("parserType", "DELIMITER");
    config.set(
        "parserConfiguration",
        new JSONObject()
            .set("byteOrderLittle", true)
            .set("delimiter", "]")
            .set("delimitedMaxlength", 1024)
            .set("failFast", true));
    return config.toString();
  }

  /**
   * 鑾峰彇榛樿MQTT閰嶇疆
   *
   * @return 榛樿MQTT閰嶇疆
   */
  public static String getDefaultMqttConfig() {
    JSONObject config = new JSONObject();
    config.set("host", "tcp://localhost:1883");
    config.set("username", "");
    config.set("password", "");
    config.set("clientIdPrefix", "univ_cli_");
    config.set("defaultQos", 1);
    config.set("keepAliveInterval", 60);
    config.set("connectTimeout", 30);
    config.set("autoReconnect", true);
    config.set("cleanSession", true);
    config.set("ssl", false);
    config.set("enabled", true);
    return config.toString();
  }

  /**
   * 鏍规嵁缃戠粶绫诲瀷鑾峰彇榛樿閰嶇疆
   *
   * @param type 缃戠粶绫诲瀷
   * @return 榛樿閰嶇疆
   */
  public static String getDefaultConfigByType(String type) {
    switch (type) {
      case "TCP_CLIENT":
      case "TCP_SERVER":
        return getDefaultTcpConfig();
      case "MQTT_CLIENT":
      case "MQTT_SERVER":
        return getDefaultMqttConfig();
      default:
        return "{}";
    }
  }

  /**
   * 鏍煎紡鍖栭厤缃樉绀?   *
   * @param config 閰嶇疆JSON瀛楃涓?   * @return 鏍煎紡鍖栧悗鐨勯厤缃?   */
  public static String formatConfig(String config) {
    if (StrUtil.isBlank(config)) {
      return "{}";
    }

    try {
      return JSONUtil.parseObj(config).toStringPretty();
    } catch (Exception e) {
      log.warn("鏍煎紡鍖栭厤缃け璐? {}", e.getMessage());
      return config;
    }
  }
}

