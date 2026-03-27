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
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * MQTT浜у搧閰嶇疆瀹炰綋
 *
 * <p>鍖呭惈MQTT杩炴帴銆佽璇併€佷富棰樿闃呯瓑鎵€鏈夐厤缃俊鎭?鏀寔澶氱MQTT Broker绫诲瀷鍜岃璇佹柟寮? *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MQTTProductConfig {

  /** 缃戠粶鏍囪瘑 */
  private String networkUnionId;

  /** 缃戠粶閰嶇疆鍚嶇О */
  private String networkName;

  /** 缃戠粶绫诲瀷 */
  private String networkType;

  /** 鏄惁鍚敤 */
  @Builder.Default private boolean enabled = true;

  /** 鍒涘缓鏃堕棿 */
  private LocalDateTime createdTime;

  /** 鏇存柊鏃堕棿 */
  private LocalDateTime updatedTime;

  // MQTT Broker閰嶇疆
  /**
   * MQTT Broker鍦板潃
   *
   * <p>tcp://125.210.48.96:1883
   */
  private String host;

  /** 瀹㈡埛绔疘D鍓嶇紑 */
  private String clientIdPrefix;

  // 璁よ瘉閰嶇疆
  /** 鐢ㄦ埛鍚?*/
  private String username;

  /** 瀵嗙爜 */
  private String password;

  /** 鏄惁鍚敤SSL/TLS */
  @Builder.Default private boolean ssl = false;

  /** SSL璇佷功璺緞 */
  private String sslCertPath;

  /** SSL瀵嗛挜璺緞 */
  private String sslKeyPath;

  /** SSL CA璇佷功璺緞 */
  private String sslCaPath;

  // 杩炴帴閰嶇疆
  /** 杩炴帴瓒呮椂鏃堕棿锛堢锛?*/
  @Builder.Default private int connectTimeout = 30;

  /** 淇濇椿闂撮殧锛堢锛?*/
  @Builder.Default private int keepAliveInterval = 60;

  /** 鑷姩閲嶈繛 */
  @Builder.Default private boolean autoReconnect = true;

  /** 娓呴櫎浼氳瘽 */
  @Builder.Default private boolean cleanSession = true;

  /** 鏈€澶ч噸杩為棿闅旓紙绉掞級 */
  @Builder.Default private int maxReconnectDelay = 300;

  // 涓婚閰嶇疆
  /** 璁㈤槄涓婚鍒楄〃 */
  private List<MqttTopicConfig> subscribeTopics;

  /** 鍙戝竷涓婚閰嶇疆 */
  private Map<String, MqttTopicConfig> publishTopics;

  // 娑堟伅閰嶇疆
  /** 榛樿QoS绾у埆 */
  @Builder.Default private int defaultQos = 1;

  /** 鏄惁淇濈暀娑堟伅 */
  @Builder.Default private boolean retainMessage = false;

  /** 娑堟伅杩囨湡鏃堕棿锛堢锛?*/
  @Builder.Default private long messageExpiry = 3600;

  // 鎬ц兘閰嶇疆
  /** 鏈€澶у湪閫旀秷鎭暟 */
  @Builder.Default private int maxInflightMessages = 10;

  /** 娑堟伅缂撳啿鍖哄ぇ灏?*/
  @Builder.Default private int messageBufferSize = 1000;

  /** 绾跨▼姹犲ぇ灏?*/
  @Builder.Default private int threadPoolSize = 4;

  // 鐩戞帶閰嶇疆
  /** 鏄惁鍚敤鎸囨爣缁熻 */
  @Builder.Default private boolean metricsEnabled = true;

  /** 鍋ュ悍妫€鏌ラ棿闅旓紙绉掞級 */
  @Builder.Default private int healthCheckInterval = 60;

  // 璁惧鎻愬彇閰嶇疆
  /** 璁惧ID鎻愬彇绛栫暐 */
  @Builder.Default private String deviceIdExtractStrategy = "TOPIC_PATH";

  /** 璁惧ID鎻愬彇閰嶇疆 */
  private Map<String, Object> deviceIdExtractConfig;

  /** 涓婚瑙ｆ瀽瑙勫垯 */
  private Map<String, String> topicParseRules;

  // 鎵╁睍閰嶇疆
  /** 鑷畾涔夐厤缃?*/
  private Map<String, Object> customConfig;

  /** MQTT涓婚閰嶇疆 */
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class MqttTopicConfig {

    /** 涓婚妯″紡 */
    private String topic;

    /** QoS绾у埆 */
    @Builder.Default private int qos = 1;

    /** 鏄惁淇濈暀娑堟伅 */
    @Builder.Default private boolean retained = false;

    /** 涓婚绫诲瀷 */
    private String topicType;

    /** 鎻忚堪 */
    private String description;

    /** 鏄惁鍚敤 */
    @Builder.Default private boolean enabled = true;

    /** 鍏宠仈鐨勪骇鍝並ey锛堝彲閫夛紝鐢ㄤ簬涓€у寲topic鏄犲皠锛?濡傛灉鏈厤缃紝灏嗘牴鎹畉opic pattern鍜屽疄闄呮秷鎭痶opic鑷姩鍖归厤鎻愬彇 */
    private String productKey;

    /** 涓婚鍒嗙被锛歍HING_MODEL锛堢墿妯″瀷锛夋垨 PASSTHROUGH锛堥€忎紶锛?鐢ㄤ簬绗笁鏂筂QTT鏃讹紝鏄庣‘鎸囧畾涓婚绫诲瀷锛岀‘淇濇秷鎭兘姝ｇ‘璺敱鍒板搴旂殑澶勭悊鍣?*/
    private cn.universal.mqtt.protocol.config.MqttConstant.TopicCategory topicCategory;

    /** 鍏煎鏂规硶锛岃幏鍙栦富棰?*/
    public String getTopic() {
      return topic;
    }

    /** 鍏煎鏂规硶锛岃缃富棰?*/
    public void setTopic(String topic) {
      this.topic = topic;
    }
  }

  /** 妫€鏌ラ厤缃湁鏁堟€?*/
  public boolean isValid() {
    return networkUnionId != null && !networkUnionId.isEmpty() && host != null && !host.isEmpty();
  }

  // 鍏煎鏂规硶锛屼负浜嗕笌鍏朵粬妯″潡淇濇寔涓€鑷寸殑鎺ュ彛
  public int getConnectionTimeout() {
    return connectTimeout;
  }

  public String getHost() {
    return host;
  }

  /** 鍏煎鏂规硶锛岃幏鍙朆roker URL */
  public String getBrokerUrl() {
    return host;
  }

  public boolean isCleanSession() {
    return cleanSession;
  }

  public int getDefaultQos() {
    return defaultQos;
  }
}

