package cn.universal.mqtt.protocol.third;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.universal.mqtt.protocol.entity.MQTTProductConfig;
import cn.universal.mqtt.protocol.topic.MQTTTopicManager;
import cn.universal.persistence.entity.Network;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * MQTT閰嶇疆瑙ｆ瀽鍣? *
 * <p>璐熻矗灏哊etwork瀵硅薄瑙ｆ瀽涓篗qttProductConfig锛屽寘鍚墍鏈夊瓧娈垫槧灏勩€佺被鍨嬭浆鎹€佷富棰樿В鏋愮瓑銆?宸ュ叿鏂规硶闆嗕腑锛屼究浜庣淮鎶ゅ拰鍗曞厓娴嬭瘯銆?@Author gitee.com/LiexIoT
 *
 * @since 2025/1/20
 */
@Component
public class ThirdMQTTConfigParser {

  @Autowired private MQTTTopicManager mqttTopicManager;

  /** 瑙ｆ瀽Network涓篗qttProductConfig */
  public MQTTProductConfig parse(Network network) {
    return parse(network, true);
  }

  /**
   * 瑙ｆ瀽Network涓篗qttProductConfig
   *
   * @param network Network瀵硅薄
   * @param setTimestamps 鏄惁璁剧疆鏃堕棿鎴?   * @return MQTTProductConfig
   */
  public MQTTProductConfig parse(Network network, boolean setTimestamps) {
    try {
      String networkUnionId = network.getUnionId();
      String configuration = network.getConfiguration();
      if (configuration == null || configuration.trim().isEmpty()) {
        return null;
      }

      Map<String, Object> configMap = JSONUtil.parseObj(configuration).toBean(Map.class);
      String brokerHost = getStringValue(configMap, "host", getStringValue(configMap, "url", null));
      // 濡傛灉brokerHost涓虹┖锛屽垯涔嬮棿蹇界暐
      if (StrUtil.isNullOrUndefined(brokerHost)) {
        return null;
      }
      MQTTProductConfig.MQTTProductConfigBuilder builder =
          MQTTProductConfig.builder()
              .networkUnionId(networkUnionId)
              .networkName(network.getName())
              .networkType(network.getType())
              .host(brokerHost)
              .username(getStringValue(configMap, "username", null))
              .password(getStringValue(configMap, "password", null))
              .clientIdPrefix(
                  getStringValue(
                      configMap,
                      "clientIdPrefix",
                      networkUnionId + "_" + RandomUtil.randomString(4)))
              .connectTimeout(
                  getIntValue(
                      configMap, "connectionTimeout", getIntValue(configMap, "connectTimeout", 30)))
              .keepAliveInterval(getIntValue(configMap, "keepAliveInterval", 60))
              .cleanSession(getBooleanValue(configMap, "cleanSession", true))
              .autoReconnect(getBooleanValue(configMap, "autoReconnect", true))
              .defaultQos(getIntValue(configMap, "defaultQos", 1))
              .ssl(
                  getBooleanValue(
                      configMap, "ssl", getBooleanValue(configMap, "sslEnabled", false)))
              .enabled(network.getState())
              .subscribeTopics(parseSubscribeTopics(networkUnionId, configMap));
      if (setTimestamps) {
        builder.createdTime(LocalDateTime.now()).updatedTime(LocalDateTime.now());
      }
      return builder.build();
    } catch (Exception e) {
      return null;
    }
  }

  /** 瑙ｆ瀽璁㈤槄涓婚 */
  public List<MQTTProductConfig.MqttTopicConfig> parseSubscribeTopics(
      String networkUnionId, Map<String, Object> configMap) {
    int defaultQos = getIntValue(configMap, "defaultQos", 1);
    return mqttTopicManager.parseThirdMQTTSubscribeTopicsFromConfig(
        networkUnionId, configMap, defaultQos);
  }

  // 宸ュ叿鏂规硶
  private String getStringValue(Map<String, Object> map, String key, String defaultValue) {
    Object value = map.get(key);
    return value != null ? String.valueOf(value) : defaultValue;
  }

  private Integer getIntValue(Map<String, Object> map, String key, Integer defaultValue) {
    Object value = map.get(key);
    if (value instanceof Number) {
      return ((Number) value).intValue();
    }
    if (value instanceof String) {
      try {
        return Integer.parseInt((String) value);
      } catch (NumberFormatException e) {
        return defaultValue;
      }
    }
    return defaultValue;
  }

  private Boolean getBooleanValue(Map<String, Object> map, String key, Boolean defaultValue) {
    Object value = map.get(key);
    if (value instanceof Boolean) {
      return (Boolean) value;
    }
    if (value instanceof String) {
      return Boolean.parseBoolean((String) value);
    }
    return defaultValue;
  }
}

