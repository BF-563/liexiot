package cn.universal.admin.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** 杩炴帴閰嶇疆绠＄悊 澶嶇敤鐜版湁閰嶇疆锛屽噺灏戦噸澶嶉厤缃」 */
@Data
@Component
public class ConnectionConfig {

  // TCP閰嶇疆 - 澶嶇敤鐜版湁閰嶇疆
  @Value("${tcp.protocol.sni.host.out:#productKey.tcp.liexiot.cc}")
  private String tcpSniHostTemplate;

  @Value("${tcp.protocol.sni.port.out:38883}")
  private Integer tcpSniPort;

  @Value("${connection.tcp.connection-type:TLS SNI鏂瑰紡}")
  private String tcpConnectionType;

  @Value("${connection.tcp.description:}")
  private String tcpDescription;

  // MQTT閰嶇疆 - 澶嶇敤鐜版湁閰嶇疆
  @Value("${mqtt.cfg.host.out:tcp://localhost:1883}")
  private String mqttHostOut;

  @Value("${mqtt.cfg.host:tcp://localhost:1883}")
  private String mqttHost;

  @Value("${mqtt.cfg.clientIdPrefix:univ_iot_test}")
  private String mqttClientIdPrefix;

  @Value("${connection.mqtt.connection-type:鍐呯疆MQTT Broker}")
  private String mqttConnectionType;

  @Value("${connection.mqtt.description:}")
  private String mqttDescription;

  // MQTT涓婚閰嶇疆 - 鐩存帴鍦ㄤ唬鐮佷腑瀹氫箟榛樿鍊硷紝閬垮厤Spring鍗犱綅绗﹁В鏋愰棶棰?  @Value("${connection.mqtt.default-topics.thing-topics.property-up:}")
  private String mqttThingPropertyUp;

  @Value("${connection.mqtt.default-topics.thing-topics.event-up:}")
  private String mqttThingEventUp;

  @Value("${connection.mqtt.default-topics.thing-topics.command-down:}")
  private String mqttThingCommandDown;

  @Value("${connection.mqtt.default-topics.passthrough-topics.data-up:}")
  private String mqttPassthroughDataUp;

  @Value("${connection.mqtt.default-topics.passthrough-topics.command-down:}")
  private String mqttPassthroughCommandDown;

  // 榛樿涓婚妯℃澘甯搁噺
  private static final String DEFAULT_THING_PROPERTY_UP =
      "$thing/up/property/{productKey}/{deviceId}";
  private static final String DEFAULT_THING_EVENT_UP = "$thing/up/event/{productKey}/{deviceId}";
  private static final String DEFAULT_THING_COMMAND_DOWN = "$thing/down/{productKey}/{deviceId}";
  private static final String DEFAULT_PASSTHROUGH_DATA_UP = "$thing/up/{productKey}/{deviceId}";
  private static final String DEFAULT_PASSTHROUGH_COMMAND_DOWN =
      "$thing/down/{productKey}/{deviceId}";

  // UDP閰嶇疆
  @Value("${connection.udp.connection-type:}")
  private String udpConnectionType;

  @Value("${connection.udp.description:}")
  private String udpDescription;

  @Value("${udp.cfg.port:1884}")
  private Integer udpPort;

  /** 鑾峰彇TCP涓绘満鍦板潃 */
  public String getTcpHost(String productKey) {
    return tcpSniHostTemplate.replace("#productKey", productKey);
  }

  /** 鑾峰彇MQTT涓绘満鍦板潃锛堜紭鍏堜娇鐢ㄥ閮ㄩ厤缃級 */
  public String getMqttHost() {
    return mqttHostOut != null && !mqttHostOut.isEmpty() ? mqttHostOut : mqttHost;
  }

  /** 浠庝富鏈哄湴鍧€涓彁鍙栫鍙?*/
  public Integer extractPortFromHost(String host) {
    if (host == null || host.isEmpty()) {
      return null;
    }

    if (host.contains(":")) {
      String[] parts = host.split(":");
      if (parts.length >= 2) {
        try {
          return Integer.parseInt(parts[parts.length - 1]);
        } catch (NumberFormatException e) {
          // 蹇界暐瑙ｆ瀽閿欒
        }
      }
    }

    return null;
  }

  /** 鑾峰彇MQTT鐗╂ā鍨嬪睘鎬т笂鎶ヤ富棰?*/
  public String getMqttThingPropertyUp() {
    return mqttThingPropertyUp.isEmpty() ? DEFAULT_THING_PROPERTY_UP : mqttThingPropertyUp;
  }

  /** 鑾峰彇MQTT鐗╂ā鍨嬩簨浠朵笂鎶ヤ富棰?*/
  public String getMqttThingEventUp() {
    return mqttThingEventUp.isEmpty() ? DEFAULT_THING_EVENT_UP : mqttThingEventUp;
  }

  /** 鑾峰彇MQTT鐗╂ā鍨嬫寚浠や笅鍙戜富棰?*/
  public String getMqttThingCommandDown() {
    return mqttThingCommandDown.isEmpty() ? DEFAULT_THING_COMMAND_DOWN : mqttThingCommandDown;
  }

  /** 鑾峰彇MQTT閫忎紶鏁版嵁涓婃姤涓婚 */
  public String getMqttPassthroughDataUp() {
    return mqttPassthroughDataUp.isEmpty() ? DEFAULT_PASSTHROUGH_DATA_UP : mqttPassthroughDataUp;
  }

  /** 鑾峰彇MQTT閫忎紶鎸囦护涓嬪彂涓婚 */
  public String getMqttPassthroughCommandDown() {
    return mqttPassthroughCommandDown.isEmpty()
        ? DEFAULT_PASSTHROUGH_COMMAND_DOWN
        : mqttPassthroughCommandDown;
  }
}

