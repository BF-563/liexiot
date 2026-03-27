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

package cn.universal.mqtt.protocol.topic;

import cn.universal.mqtt.protocol.config.MqttConstant;

/**
 * MQTT涓婚绫诲瀷鏋氫妇
 *
 * <p>瀹氫箟涓夌鏍囧噯鍖栫殑涓婚鍒嗙被锛?- 鐗╂ā鍨婽opic: 灞炴€т笂鎶ャ€佷簨浠朵笂鎶ャ€佷笅琛屾帶鍒?- 绯荤粺绾opic: 鍥轰欢涓婃姤銆佸浐浠舵洿鏂?- 閫忎紶绾opic: 閫忎紶鍗忚涓婅銆佷笅琛? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
public enum MQTTTopicType {

  // ==================== 鐗╂ā鍨婽opic ====================

  /** 灞炴€т笂鎶?鏍煎紡: $thing/up/property/${productKey}/${deviceId} */
  THING_PROPERTY_UP(MqttConstant.TOPIC_THING_PREFIX + "/up/property", "鐗╂ā鍨?灞炴€т笂鎶?, true),

  /** 浜嬩欢涓婃姤 鏍煎紡: $thing/up/event/${productKey}/${deviceId} */
  THING_EVENT_UP(MqttConstant.TOPIC_THING_PREFIX + "/up/event", "鐗╂ā鍨?浜嬩欢涓婃姤", true),

  /** 涓嬭鎺у埗 鏍煎紡: $thing/down/${productKey}/${deviceId} */
  THING_DOWN(MqttConstant.TOPIC_THING_PREFIX + "/down", "鐗╂ā鍨?涓嬭鎺у埗", false),

  // ==================== 绯荤粺绾opic ====================

  /** 鍥轰欢涓婃姤 鏍煎紡: $ota/report/${productKey}/${deviceId} */
  OTA_REPORT(MqttConstant.TOPIC_OTA_PREFIX + "/report", "绯荤粺绾?鍥轰欢涓婃姤", true),

  /** 鍥轰欢鏇存柊 鏍煎紡: $ota/update/${productKey}/${deviceId} */
  OTA_UPDATE(MqttConstant.TOPIC_OTA_PREFIX + "/update", "绯荤粺绾?鍥轰欢鏇存柊", false),

  // ==================== 閫忎紶绾opic ====================

  /** 閫忎紶鍗忚涓婅 鏍煎紡: $thing/up/${productKey}/${deviceId} */
  PASSTHROUGH_UP(MqttConstant.TOPIC_THING_PREFIX + "/up", "閫忎紶绾?涓婅鏁版嵁", true),

  /** 閫忎紶鍗忚涓嬭 鏍煎紡: $thing/down/${productKey}/${deviceId} */
  PASSTHROUGH_DOWN(MqttConstant.TOPIC_THING_PREFIX + "/down", "閫忎紶绾?涓嬭鏁版嵁", false);

  /** 涓婚鍓嶇紑 */
  private final String topicPrefix;

  /** 涓婚鎻忚堪 */
  private final String description;

  /** 鏄惁涓轰笂琛屼富棰橈紙璁惧->骞冲彴锛?*/
  private final boolean isUpstream;

  MQTTTopicType(String topicPrefix, String description, boolean isUpstream) {
    this.topicPrefix = topicPrefix;
    this.description = description;
    this.isUpstream = isUpstream;
  }

  public String getTopicPrefix() {
    return topicPrefix;
  }

  public String getDescription() {
    return description;
  }

  public boolean isUpstream() {
    return isUpstream;
  }

  public boolean isDownstream() {
    return !isUpstream;
  }

  /**
   * 鏋勫缓瀹屾暣鐨勪富棰樿矾寰?   *
   * @param productKey 浜у搧Key
   * @param deviceId 璁惧ID
   * @return 瀹屾暣涓婚璺緞
   */
  public String buildTopic(String productKey, String deviceId) {
    return topicPrefix + "/" + productKey + "/" + deviceId;
  }

  /**
   * 浠庝富棰樹腑鎻愬彇浜у搧Key
   *
   * @param topic 涓婚璺緞
   * @return 浜у搧Key锛屽鏋滄彁鍙栧け璐ヨ繑鍥瀗ull
   */
  public String extractProductKey(String topic) {
    String[] parts = topic.split("/");
    // 鏍煎紡: $thing/up/property/${productKey}/${deviceId}
    // 鎴? $ota/report/${productKey}/${deviceId}
    if (parts.length >= 4) {
      return parts[parts.length - 2]; // 鍊掓暟绗簩涓儴鍒嗘槸productKey
    }

    return null;
  }

  /**
   * 浠庝富棰樹腑鎻愬彇璁惧ID
   *
   * @param topic 涓婚璺緞
   * @return 璁惧ID锛屽鏋滄彁鍙栧け璐ヨ繑鍥瀗ull
   */
  public String extractDeviceId(String topic) {
    String[] parts = topic.split("/");
    // 鏍煎紡: $thing/up/property/${productKey}/${deviceId}
    // 鎴? $ota/report/${productKey}/${deviceId}
    if (parts.length >= 4) {
      return parts[parts.length - 1]; // 鏈€鍚庝竴涓儴鍒嗘槸deviceId
    }

    return null;
  }

  /**
   * 鑾峰彇涓婚鍒嗙被
   *
   * @return 涓婚鍒嗙被
   */
  public MqttConstant.TopicCategory getCategory() {
    switch (this) {
      case THING_PROPERTY_UP:
      case THING_EVENT_UP:
      case THING_DOWN:
        return MqttConstant.TopicCategory.THING_MODEL;
      case OTA_REPORT:
      case OTA_UPDATE:
        return MqttConstant.TopicCategory.SYSTEM_LEVEL;
      case PASSTHROUGH_UP:
      case PASSTHROUGH_DOWN:
        return MqttConstant.TopicCategory.PASSTHROUGH;
      default:
        return MqttConstant.TopicCategory.UNKNOWN;
    }
  }
}

