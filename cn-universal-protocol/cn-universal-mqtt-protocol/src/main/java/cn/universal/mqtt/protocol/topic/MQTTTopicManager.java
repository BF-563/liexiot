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

import static cn.universal.mqtt.protocol.config.MqttConstant.OTA_REPORT_PATTERN;
import static cn.universal.mqtt.protocol.config.MqttConstant.OTA_UPDATE_PATTERN;
import static cn.universal.mqtt.protocol.config.MqttConstant.PASSTHROUGH_DOWN_PATTERN;
import static cn.universal.mqtt.protocol.config.MqttConstant.PASSTHROUGH_UP_PATTERN;
import static cn.universal.mqtt.protocol.config.MqttConstant.THING_DOWN_PATTERN;
import static cn.universal.mqtt.protocol.config.MqttConstant.THING_EVENT_UP_PATTERN;
import static cn.universal.mqtt.protocol.config.MqttConstant.THING_PROPERTY_UP_PATTERN;
import static cn.universal.mqtt.protocol.config.MqttConstant.TOPIC_OTA_PREFIX;
import static cn.universal.mqtt.protocol.config.MqttConstant.TOPIC_THING_PREFIX;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.mqtt.protocol.config.MqttConstant;
import cn.universal.mqtt.protocol.entity.MQTTProductConfig;
import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * MQTT涓婚绠＄悊鍣? *
 * <p>璐熻矗绠＄悊鏍囧噯鍖栫殑MQTT涓婚瑙勫垯锛屽湪鍚姩闃舵鍥哄畾涓婚鍒嗙被鍜屾牸寮忋€?鎻愪緵涓婚瑙ｆ瀽銆佽闃呯鐞嗐€佽矾鐢卞垎鍙戠瓑鏍稿績鍔熻兘銆? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j(topic = "mqtt")
@Component
public class MQTTTopicManager {

  /** 璁㈤槄涓婚鏄犲皠 */
  private final Map<MqttConstant.TopicCategory, List<String>> subscriptionTopics;

  /** 涓婚绫诲瀷缂撳瓨 - 鎻愰珮瑙ｆ瀽鎬ц兘 */
  private final Map<String, MQTTTopicType> topicTypeCache;

  // ========== ThirdMQTT 澶氬疄渚?topic 绫诲瀷缂撳瓨 ===========
  // key: networkUnionId, value: Map<topicType, topicPattern>
  private final Map<String, Map<String, String>> thirdPartyTopicTypeMap = new ConcurrentHashMap<>();

  @Value("${mqtt.cfg.defaultTopics:}")
  private String topicConfigJson;

  public MQTTTopicManager() {
    this.subscriptionTopics = new EnumMap<>(MqttConstant.TopicCategory.class);
    this.topicTypeCache = new ConcurrentHashMap<>();

    log.info("[TopicManager] MQTT涓婚绠＄悊鍣ㄥ垵濮嬪寲瀹屾垚");
  }

  @PostConstruct
  public void initialize() {
    try {
      // 浠嶫SON閰嶇疆瑙ｆ瀽涓婚閰嶇疆
      parseTopicConfigFromJson();

      // 鍒濆鍖栬闃呬富棰樻槧灏?      initializeSubscriptionTopics();

      log.info("[MQTT_TOPIC] Topic绠＄悊鍣ㄥ垵濮嬪寲瀹屾垚");
    } catch (Exception e) {
      log.error("[MQTT_TOPIC] Topic绠＄悊鍣ㄥ垵濮嬪寲澶辫触: ", e);
    }
  }

  /** 浠嶫SON閰嶇疆瑙ｆ瀽涓婚閰嶇疆 */
  private void parseTopicConfigFromJson() {
    try {
      if (StrUtil.isBlank(topicConfigJson)) {
        log.warn("[MQTT_TOPIC] Topic閰嶇疆涓虹┖锛屼娇鐢ㄩ粯璁ら厤缃?);
        initializeDefaultTopicConfig();
        return;
      }

      JSONObject config = JSONUtil.parseObj(topicConfigJson);

      // 瑙ｆ瀽鐗╂ā鍨嬩富棰?      if (config.containsKey("thing-model")) {
        JSONObject thingModel = config.getJSONObject("thing-model");
        List<String> topics = thingModel.getBeanList("topics", String.class);
        addTopicsFromConfig(MqttConstant.TopicCategory.THING_MODEL, topics);
        log.debug("[MQTT_TOPIC] 鍔犺浇鐗╂ā鍨嬩富棰? {}", topics);
      }

      // 瑙ｆ瀽绯荤粺绾т富棰?      if (config.containsKey("system-level")) {
        JSONObject systemLevel = config.getJSONObject("system-level");
        List<String> topics = systemLevel.getBeanList("topics", String.class);
        addTopicsFromConfig(MqttConstant.TopicCategory.SYSTEM_LEVEL, topics);
        log.debug("[MQTT_TOPIC] 鍔犺浇绯荤粺绾т富棰? {}", topics);
      }

      // 瑙ｆ瀽閫忎紶涓婚
      if (config.containsKey("passthrough")) {
        JSONObject passthrough = config.getJSONObject("passthrough");
        List<String> topics = passthrough.getBeanList("topics", String.class);
        addTopicsFromConfig(MqttConstant.TopicCategory.PASSTHROUGH, topics);
        log.debug("[MQTT_TOPIC] 鍔犺浇閫忎紶涓婚: {}", topics);
      }

    } catch (Exception e) {
      log.error("[MQTT_TOPIC] 瑙ｆ瀽Topic閰嶇疆澶辫触锛屼娇鐢ㄩ粯璁ら厤缃? ", e);
      initializeDefaultTopicConfig();
    }
  }

  /** 鍒濆鍖栭粯璁や富棰橀厤缃?*/
  private void initializeDefaultTopicConfig() {
    // 榛樿鐗╂ā鍨嬩富棰?    List<String> thingModelTopics = new ArrayList<>();
    thingModelTopics.add(TOPIC_THING_PREFIX + "/up/property/+/+");
    thingModelTopics.add(TOPIC_THING_PREFIX + "/up/event/+/+");
    //    thingModelTopics.add(TOPIC_THING_PREFIX + "/down/+/+");
    addTopicsFromConfig(MqttConstant.TopicCategory.THING_MODEL, thingModelTopics);

    // 榛樿绯荤粺绾т富棰?    List<String> systemLevelTopics = new ArrayList<>();
    systemLevelTopics.add(TOPIC_OTA_PREFIX + "/report/+/+");
    //    systemLevelTopics.add(TOPIC_OTA_PREFIX + "/update/+/+");
    addTopicsFromConfig(MqttConstant.TopicCategory.SYSTEM_LEVEL, systemLevelTopics);

    // 榛樿閫忎紶涓婚
    List<String> passthroughTopics = new ArrayList<>();
    passthroughTopics.add(TOPIC_THING_PREFIX + "/up/+/+");
    //    passthroughTopics.add(TOPIC_THING_PREFIX + "/down/+/+");
    addTopicsFromConfig(MqttConstant.TopicCategory.PASSTHROUGH, passthroughTopics);
  }

  /** 浠庨厤缃坊鍔犱富棰樺埌鎸囧畾鍒嗙被 */
  private void addTopicsFromConfig(MqttConstant.TopicCategory category, List<String> topics) {
    if (topics == null || topics.isEmpty()) {
      return;
    }
    List<String> list = subscriptionTopics.computeIfAbsent(category, k -> new ArrayList<>());
    list.addAll(topics);
  }

  /** 鍒濆鍖栬闃呬富棰樻槧灏?*/
  private void initializeSubscriptionTopics() {
    // 纭繚鎵€鏈夊垎绫婚兘鏈夊搴旂殑鍒楄〃
    for (MqttConstant.TopicCategory category : MqttConstant.TopicCategory.values()) {
      subscriptionTopics.computeIfAbsent(category, k -> new ArrayList<>());
    }
    logSubscriptionSummary();
  }

  /**
   * 鑾峰彇鎸囧畾鍒嗙被鐨勮闃呬富棰樺垪琛?   *
   * @param category 涓婚鍒嗙被
   * @return 璁㈤槄涓婚鍒楄〃锛堝彧璇伙級
   */
  public List<String> getSubscriptionTopics(MqttConstant.TopicCategory category) {
    return Collections.unmodifiableList(
        subscriptionTopics.getOrDefault(category, Collections.emptyList()));
  }

  /**
   * 鑾峰彇鎵€鏈夎闃呬富棰?   *
   * @return 鎵€鏈夎闃呬富棰樼殑涓嶅彲鍙樺垪琛?   */
  public List<String> getAllSubscriptionTopics() {
    return subscriptionTopics.values().stream().flatMap(List::stream).collect(Collectors.toList());
  }

  /**
   * 瑙ｆ瀽涓婚绫诲瀷锛堝甫缂撳瓨锛?   *
   * @param topic 涓婚璺緞
   * @return 涓婚绫诲瀷锛屾湭鍖归厤杩斿洖null
   */
  public MQTTTopicType parseTopicType(String topic) {
    if (topic == null || topic.trim().isEmpty()) {
      return null;
    }

    // 鍏堟煡缂撳瓨
    MQTTTopicType cachedType = topicTypeCache.get(topic);
    if (cachedType != null) {
      return cachedType;
    }

    // 浣跨敤浼樺寲鍚庣殑 matchCategory 鏂规硶瑙ｆ瀽涓婚绫诲瀷
    MqttConstant.TopicCategory category = matchCategory(topic);
    MQTTTopicType topicType = null;

    if (category != MqttConstant.TopicCategory.UNKNOWN) {
      // 鏍规嵁鍒嗙被鍜屼富棰樿矾寰勭‘瀹氬叿浣撶殑涓婚绫诲瀷
      topicType = determineTopicTypeFromCategory(category, topic);
    }

    // 缂撳瓨缁撴灉锛堝寘鎷琻ull缁撴灉锛岄伩鍏嶉噸澶嶈В鏋愶級
    if (topicType != null) {
      topicTypeCache.put(topic, topicType);
    }

    return topicType;
  }

  /**
   * 鏍规嵁涓婚鍒嗙被鍜屼富棰樿矾寰勭‘瀹氬叿浣撶殑涓婚绫诲瀷
   *
   * @param category 涓婚鍒嗙被
   * @param topic 涓婚璺緞
   * @return 鍏蜂綋鐨勪富棰樼被鍨?   */
  private MQTTTopicType determineTopicTypeFromCategory(
      MqttConstant.TopicCategory category, String topic) {
    switch (category) {
      case THING_MODEL:
        // 鐗╂ā鍨嬩富棰橈細鏍规嵁璺緞鍒ゆ柇鏄睘鎬т笂鎶ャ€佷簨浠朵笂鎶ヨ繕鏄笅琛?        if (topic.contains("/up/property/")) {
          return MQTTTopicType.THING_PROPERTY_UP;
        } else if (topic.contains("/up/event/")) {
          return MQTTTopicType.THING_EVENT_UP;
        } else if (topic.contains("/down/")) {
          return MQTTTopicType.THING_DOWN;
        }
        break;

      case SYSTEM_LEVEL:
        // 绯荤粺绾т富棰橈細鏍规嵁璺緞鍒ゆ柇鏄浐浠朵笂鎶ヨ繕鏄洿鏂?        if (topic.contains("/report/")) {
          return MQTTTopicType.OTA_REPORT;
        } else if (topic.contains("/update/")) {
          return MQTTTopicType.OTA_UPDATE;
        }
        break;

      case PASSTHROUGH:
        // 閫忎紶涓婚锛氭牴鎹矾寰勫垽鏂槸涓婅杩樻槸涓嬭
        if (topic.contains("/up/")) {
          return MQTTTopicType.PASSTHROUGH_UP;
        } else if (topic.contains("/down/")) {
          return MQTTTopicType.PASSTHROUGH_DOWN;
        }
        break;

      default:
        break;
    }

    return null;
  }

  /**
   * 妫€鏌ヤ富棰樻槸鍚︿负鏍囧噯涓婚
   *
   * @param topic 涓婚璺緞
   * @return true-鏍囧噯涓婚锛宖alse-闈炴爣鍑嗕富棰?   */
  public boolean isStandardTopic(String topic) {
    return parseTopicType(topic) != null;
  }

  /**
   * 鎻愬彇涓婚淇℃伅
   *
   * @param topic 涓婚璺緞
   * @return 涓婚淇℃伅瀵硅薄
   */
  public TopicInfo extractTopicInfo(String topic) {
    MQTTTopicType topicType = parseTopicType(topic);
    if (topicType == null) {
      return TopicInfo.unknown(topic);
    }

    String productKey = topicType.extractProductKey(topic);
    String deviceId = topicType.extractDeviceId(topic);

    // 浣跨敤topicType.getCategory()鑾峰彇鍒嗙被
    MqttConstant.TopicCategory category = topicType.getCategory();

    return TopicInfo.builder()
        .originalTopic(topic)
        .topicType(topicType)
        .category(category)
        .productKey(productKey)
        .deviceId(deviceId)
        .isUpstream(topicType.isUpstream())
        .isValid(productKey != null && deviceId != null)
        .build();
  }

  /** 璁板綍璁㈤槄涓婚鎽樿 */
  private void logSubscriptionSummary() {
    StringBuilder summary = new StringBuilder();
    summary.append("[TopicManager] 璁㈤槄涓婚閰嶇疆鎽樿:\n");

    for (MqttConstant.TopicCategory category : MqttConstant.TopicCategory.values()) {
      List<String> topics = subscriptionTopics.get(category);
      summary.append(String.format("  %s: %d涓富棰榎n", category.name(), topics.size()));

      for (String topic : topics) {
        summary.append(String.format("    - %s\n", topic));
      }
    }

    summary.append(String.format("  鎬昏: %d涓富棰?, getAllSubscriptionTopics().size()));
    log.info(summary.toString());
  }

  /** 涓婚淇℃伅灏佽绫?*/
  public static class TopicInfo {

    private final String originalTopic;
    private final MQTTTopicType topicType;
    private final MqttConstant.TopicCategory category;
    private final String productKey;
    private final String deviceId;
    private final boolean isUpstream;
    private final boolean isValid;

    private TopicInfo(
        String originalTopic,
        MQTTTopicType topicType,
        MqttConstant.TopicCategory category,
        String productKey,
        String deviceId,
        boolean isUpstream,
        boolean isValid) {
      this.originalTopic = originalTopic;
      this.topicType = topicType;
      this.category = category;
      this.productKey = productKey;
      this.deviceId = deviceId;
      this.isUpstream = isUpstream;
      this.isValid = isValid;
    }

    public static TopicInfoBuilder builder() {
      return new TopicInfoBuilder();
    }

    public static TopicInfo unknown(String topic) {
      return new TopicInfo(
          topic, null, MqttConstant.TopicCategory.UNKNOWN, null, null, false, false);
    }

    // Getters
    public String getOriginalTopic() {
      return originalTopic;
    }

    public MQTTTopicType getTopicType() {
      return topicType;
    }

    public MqttConstant.TopicCategory getCategory() {
      return category;
    }

    public String getProductKey() {
      return productKey;
    }

    public String getDeviceId() {
      return deviceId;
    }

    public boolean isUpstream() {
      return isUpstream;
    }

    public boolean isDownstream() {
      return !isUpstream;
    }

    public boolean isValid() {
      return isValid;
    }

    public String getDeviceUniqueId() {
      return productKey != null && deviceId != null ? productKey + ":" + deviceId : null;
    }

    @Override
    public String toString() {
      return String.format(
          "TopicInfo{topic='%s', type=%s, category=%s, product='%s', device='%s', upstream=%s, valid=%s}",
          originalTopic, topicType, category, productKey, deviceId, isUpstream, isValid);
    }

    public static class TopicInfoBuilder {

      private String originalTopic;
      private MQTTTopicType topicType;
      private MqttConstant.TopicCategory category;
      private String productKey;
      private String deviceId;
      private boolean isUpstream;
      private boolean isValid;

      public TopicInfoBuilder originalTopic(String originalTopic) {
        this.originalTopic = originalTopic;
        return this;
      }

      public TopicInfoBuilder topicType(MQTTTopicType topicType) {
        this.topicType = topicType;
        return this;
      }

      public TopicInfoBuilder category(MqttConstant.TopicCategory category) {
        this.category = category;
        return this;
      }

      public TopicInfoBuilder productKey(String productKey) {
        this.productKey = productKey;
        return this;
      }

      public TopicInfoBuilder deviceId(String deviceId) {
        this.deviceId = deviceId;
        return this;
      }

      public TopicInfoBuilder isUpstream(boolean isUpstream) {
        this.isUpstream = isUpstream;
        return this;
      }

      public TopicInfoBuilder isValid(boolean isValid) {
        this.isValid = isValid;
        return this;
      }

      public TopicInfo build() {
        return new TopicInfo(
            originalTopic, topicType, category, productKey, deviceId, isUpstream, isValid);
      }
    }
  }

  public static MqttConstant.TopicCategory matchCategory(String topic) {
    // 鐗╂ā鍨?    if (THING_PROPERTY_UP_PATTERN.matcher(topic).matches()
        || THING_EVENT_UP_PATTERN.matcher(topic).matches()
        || THING_DOWN_PATTERN.matcher(topic).matches()) {
      return MqttConstant.TopicCategory.THING_MODEL;
    }
    // 閫忎紶
    if (PASSTHROUGH_UP_PATTERN.matcher(topic).matches()
        || PASSTHROUGH_DOWN_PATTERN.matcher(topic).matches()) {
      return MqttConstant.TopicCategory.PASSTHROUGH;
    }
    // 绯荤粺绾?    if (OTA_REPORT_PATTERN.matcher(topic).matches()
        || OTA_UPDATE_PATTERN.matcher(topic).matches()) {
      return MqttConstant.TopicCategory.SYSTEM_LEVEL;
    }
    return MqttConstant.TopicCategory.UNKNOWN;
  }

  /** 浠庝富棰樹腑鎻愬彇浜у搧Key 鏀寔鏍囧噯鐗╂ā鍨?閫忎紶/绯荤粺绾opic鍜屽巻鍙叉牸寮忥紝浼樺厛鐢ㄦ鍒欒〃杈惧紡鎻愬彇銆?*/
  public String extractProductKeyFromTopic(String topic) {
    try {
      java.util.regex.Matcher m;
      if ((m = THING_PROPERTY_UP_PATTERN.matcher(topic)).matches()) {
        return m.group(1);
      }
      if ((m = THING_EVENT_UP_PATTERN.matcher(topic)).matches()) {
        return m.group(1);
      }
      if ((m = THING_DOWN_PATTERN.matcher(topic)).matches()) {
        return m.group(1);
      }
      if ((m = PASSTHROUGH_UP_PATTERN.matcher(topic)).matches()) {
        return m.group(1);
      }
      if ((m = PASSTHROUGH_DOWN_PATTERN.matcher(topic)).matches()) {
        return m.group(1);
      }
      if ((m = OTA_REPORT_PATTERN.matcher(topic)).matches()) {
        return m.group(1);
      }
      if ((m = OTA_UPDATE_PATTERN.matcher(topic)).matches()) {
        return m.group(1);
      }
      // 鍘嗗彶鍏煎鏍煎紡
      String[] parts = topic.split("/");
      if (parts.length >= 2) {
        return parts[parts.length - 2];
      }
      if (parts.length == 1) {
        return parts[0];
      }
      return null;
    } catch (Exception e) {
      log.error("[MQTT] 鎻愬彇浜у搧Key澶辫触 - 涓婚: {}, 寮傚父: ", topic, e);
      return null;
    }
  }

  /** 浠庝富棰樹腑鎻愬彇璁惧ID 鏀寔鏍囧噯鐗╂ā鍨?閫忎紶/绯荤粺绾opic鍜屽巻鍙叉牸寮忥紝浼樺厛鐢ㄦ鍒欒〃杈惧紡鎻愬彇銆?*/
  public String extractDeviceIdFromTopic(String topic) {
    try {
      java.util.regex.Matcher m;
      if ((m = THING_PROPERTY_UP_PATTERN.matcher(topic)).matches()) {
        return m.group(2);
      }
      if ((m = THING_EVENT_UP_PATTERN.matcher(topic)).matches()) {
        return m.group(2);
      }
      if ((m = THING_DOWN_PATTERN.matcher(topic)).matches()) {
        return m.group(2);
      }
      if ((m = PASSTHROUGH_UP_PATTERN.matcher(topic)).matches()) {
        return m.group(2);
      }
      if ((m = PASSTHROUGH_DOWN_PATTERN.matcher(topic)).matches()) {
        return m.group(2);
      }
      if ((m = OTA_REPORT_PATTERN.matcher(topic)).matches()) {
        return m.group(2);
      }
      if ((m = OTA_UPDATE_PATTERN.matcher(topic)).matches()) {
        return m.group(2);
      }
      // 鍘嗗彶鍏煎鏍煎紡
      String[] parts = topic.split("/");
      if (parts.length >= 1) {
        return parts[parts.length - 1];
      }
      return "unknown";
    } catch (Exception e) {
      log.error("[MQTT] 鎻愬彇璁惧ID澶辫触 - 涓婚: {}, 寮傚父: ", topic, e);
      return "unknown";
    }
  }

  /**
   * 瑙ｆ瀽绗笁鏂筂QTT璁㈤槄涓婚锛堜粎鏀寔瀵硅薄鏁扮粍鏍煎紡锛?   *
   * <p>鍙敮鎸佹柊鏍煎紡鐨勫璞℃暟缁勶紝鏍煎紡绀轰緥锛?   *
   * <pre>
   * [
   *   {
   *     "enabled": true,
   *     "productKey": "xxx",
   *     "qos": 0,
   *     "topicCategory": "THING_MODEL",
   *     "topicPattern": "$third/up/#"
   *   }
   * ]
   * </pre>
   *
   * @param networkUnionId 绗笁鏂筂QTT鍞竴鏍囪瘑
   * @param configMap 閰嶇疆Map
   * @param defaultQos 榛樿QoS
   * @return 涓婚閰嶇疆鍒楄〃
   */
  public List<MQTTProductConfig.MqttTopicConfig> parseThirdMQTTSubscribeTopicsFromConfig(
      String networkUnionId, Map<String, Object> configMap, int defaultQos) {
    try {
      Object topicsObj = configMap.get("subscribeTopics");
      if (topicsObj == null) {
        topicsObj = configMap.get("topics");
      }

      if (topicsObj == null) {
        log.warn("[MQTT_TOPIC] 缃戠粶={}娌℃湁閰嶇疆subscribeTopics锛屼娇鐢ㄩ粯璁や富棰?, networkUnionId);
        return getDefaultSubscriptionTopics(defaultQos);
      }

      // 鍙敮鎸?List 绫诲瀷锛堝璞℃暟缁勬牸寮忥級
      if (!(topicsObj instanceof List)) {
        log.error(
            "[MQTT_TOPIC] 缃戠粶={}鐨勪富棰橀厤缃牸寮忛敊璇紝鏈熸湜List绫诲瀷锛堝璞℃暟缁勶級锛屽疄闄呯被鍨?{}锛屽€?{}",
            networkUnionId,
            topicsObj.getClass().getName(),
            topicsObj);
        return getDefaultSubscriptionTopics(defaultQos);
      }

      List<?> topicList = (List<?>) topicsObj;
      if (topicList.isEmpty()) {
        log.warn("[MQTT_TOPIC] 缃戠粶={}鐨勪富棰橀厤缃负绌哄垪琛紝浣跨敤榛樿涓婚", networkUnionId);
        return getDefaultSubscriptionTopics(defaultQos);
      }

      return parseObjectTopics(topicList, defaultQos, networkUnionId);

    } catch (Exception e) {
      log.error("[MQTT_TOPIC] 瑙ｆ瀽璁㈤槄涓婚澶辫触锛岀綉缁?{}锛屼娇鐢ㄩ粯璁や富棰橈紝閿欒={}", networkUnionId, e.getMessage(), e);
      return getDefaultSubscriptionTopics(defaultQos);
    }
  }

  /**
   * 鑾峰彇榛樿璁㈤槄涓婚閰嶇疆鍒楄〃
   *
   * @param defaultQos 榛樿QoS
   * @return 榛樿涓婚閰嶇疆鍒楄〃
   */
  private List<MQTTProductConfig.MqttTopicConfig> getDefaultSubscriptionTopics(int defaultQos) {
    return getAllSubscriptionTopics().stream()
        .map(String::trim)
        .filter(topic -> !topic.isEmpty())
        .map(
            topic ->
                MQTTProductConfig.MqttTopicConfig.builder()
                    .topic(topic)
                    .qos(defaultQos)
                    .enabled(true)
                    .build())
        .collect(Collectors.toList());
  }

  /**
   * 瑙ｆ瀽瀵硅薄鏁扮粍鏍煎紡鐨勪富棰橀厤缃?   *
   * @param topicList 涓婚閰嶇疆鍒楄〃
   * @param defaultQos 榛樿QoS
   * @param networkUnionId 缃戠粶鏍囪瘑
   * @return 涓婚閰嶇疆鍒楄〃
   */
  private List<MQTTProductConfig.MqttTopicConfig> parseObjectTopics(
      List<?> topicList, int defaultQos, String networkUnionId) {
    Map<String, String> typeMap = new ConcurrentHashMap<>();
    List<MQTTProductConfig.MqttTopicConfig> configs = new ArrayList<>();

    for (Object item : topicList) {
      try {
        if (item instanceof Map || item instanceof JSONObject) {
          // 瀵硅薄鏍煎紡锛屾敮鎸佹柊鍔熻兘
          @SuppressWarnings("unchecked")
          Map<String, Object> topicMap = (Map<String, Object>) item;
          String topic =
              getStringValue(topicMap, "topicPattern", getStringValue(topicMap, "topic", null));
          if (StrUtil.isBlank(topic)) {
            continue;
          }

          int qos = getIntValue(topicMap, "qos", defaultQos);
          boolean enabled = getBooleanValue(topicMap, "enabled", true);
          String productKey = getStringValue(topicMap, "productKey", null);
          String topicCategoryStr = getStringValue(topicMap, "topicCategory", null);
          // 灏嗗瓧绗︿覆杞崲涓烘灇涓?          MqttConstant.TopicCategory topicCategory = null;
          if (StrUtil.isNotBlank(topicCategoryStr)) {
            try {
              topicCategory = MqttConstant.TopicCategory.valueOf(topicCategoryStr);
            } catch (IllegalArgumentException e) {
              log.warn("[MQTT_TOPIC] 鏃犳晥鐨勪富棰樺垎绫诲€? {}, 灏嗗拷鐣?, topicCategoryStr);
            }
          }

          MQTTProductConfig.MqttTopicConfig config =
              MQTTProductConfig.MqttTopicConfig.builder()
                  .topic(topic)
                  .qos(qos)
                  .enabled(enabled)
                  .productKey(productKey)
                  .topicCategory(topicCategory)
                  .build();

          configs.add(config);
        }
      } catch (Exception e) {
        log.warn("[MQTT_TOPIC] 瑙ｆ瀽涓婚閰嶇疆椤瑰け璐? {}", item, e);
      }
    }

    thirdPartyTopicTypeMap.put(networkUnionId, typeMap);
    return configs;
  }

  /** 浠嶮ap涓幏鍙栨暣鏁板€?*/
  private int getIntValue(Map<String, Object> map, String key, int defaultValue) {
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

  /** 浠嶮ap涓幏鍙栧竷灏斿€?*/
  private boolean getBooleanValue(Map<String, Object> map, String key, boolean defaultValue) {
    Object value = map.get(key);
    if (value instanceof Boolean) {
      return (Boolean) value;
    }
    if (value instanceof String) {
      return Boolean.parseBoolean((String) value);
    }
    return defaultValue;
  }

  /**
   * 鑾峰彇绗笁鏂筂QTT涓嬪彂topic pattern
   *
   * @param networkUnionId 绗笁鏂筂QTT鍞竴鏍囪瘑
   * @param type 涓婚绫诲瀷甯搁噺锛屽 MqttConstant.TYPE_THING_DOWN
   * @return topic pattern 鎴?null
   */
  public String getThirdPartyDownTopicPattern(String networkUnionId, String type) {
    Map<String, String> typeMap = thirdPartyTopicTypeMap.get(networkUnionId);
    if (typeMap != null) {
      return typeMap.get(type);
    }
    return null;
  }

  /**
   * 鍒ゆ柇topic鏄惁鍖归厤pattern锛堟敮鎸丮QTT閫氶厤绗︼級
   *
   * @param topic 瀹為檯topic
   * @param pattern 涓婚妯″紡锛屾敮鎸?+ 鍜?# 閫氶厤绗?   * @return 鏄惁鍖归厤
   */
  public boolean matchesTopic(String topic, String pattern) {
    if (topic == null || pattern == null) {
      return false;
    }
    if (topic.equals(pattern)) {
      return true;
    }

    // 灏哅QTT閫氶厤绗﹁浆鎹负姝ｅ垯琛ㄨ揪寮?    // + 鍖归厤鍗曚釜灞傜骇锛岃浆鎹负 [^/]+
    // # 鍖归厤澶氫釜灞傜骇锛岃浆鎹负 .*
    String regex = pattern.replace("+", "[^/]+").replace("#", ".*").replace("$", "\\$"); // 杞箟 $ 绗﹀彿

    try {
      return topic.matches(regex);
    } catch (Exception e) {
      log.warn("[MQTT_TOPIC] Topic鍖归厤澶辫触: topic={}, pattern={}", topic, pattern, e);
      return false;
    }
  }

  /**
   * 浠庣涓夋柟MQTT閰嶇疆涓彁鍙杙roductKey锛堝叕鍏辨柟娉曪級
   *
   * <p>鏍规嵁閰嶇疆鐨勪富棰樻槧灏勫叧绯伙紝浠庡疄闄卼opic涓彁鍙栧搴旂殑productKey
   *
   * @param topic 瀹為檯鎺ユ敹鍒扮殑topic
   * @param subscribeTopics 璁㈤槄涓婚閰嶇疆鍒楄〃
   * @return productKey锛屽鏋滄湭鎵惧埌杩斿洖null
   */
  public String extractProductKeyFromConfig(
      String topic, List<MQTTProductConfig.MqttTopicConfig> subscribeTopics) {
    if (StrUtil.isBlank(topic) || subscribeTopics == null || subscribeTopics.isEmpty()) {
      return null;
    }

    // 閬嶅巻璁㈤槄涓婚閰嶇疆锛屾煡鎵惧尮閰嶇殑topic
    for (MQTTProductConfig.MqttTopicConfig topicConfig : subscribeTopics) {
      if (!topicConfig.isEnabled()) {
        continue;
      }

      String pattern = topicConfig.getTopic();
      if (pattern == null) {
        continue;
      }

      // 鍒ゆ柇topic鏄惁鍖归厤pattern
      if (matchesTopic(topic, pattern)) {
        // 濡傛灉閰嶇疆浜唒roductKey锛岀洿鎺ヨ繑鍥?        if (StrUtil.isNotBlank(topicConfig.getProductKey())) {
          log.debug(
              "[MQTT_TOPIC] 浠庨厤缃槧灏勪腑鎵惧埌productKey: topic={}, pattern={}, productKey={}",
              topic,
              pattern,
              topicConfig.getProductKey());
          return topicConfig.getProductKey();
        }

        // 濡傛灉娌℃湁閰嶇疆productKey锛屽皾璇曚粠瀹為檯topic涓嚜鍔ㄦ彁鍙?        String extractedKey = extractProductKeyFromTopicPattern(topic, pattern);
        if (StrUtil.isNotBlank(extractedKey)) {
          log.debug(
              "[MQTT_TOPIC] 浠巘opic pattern鑷姩鎻愬彇productKey: topic={}, pattern={}, productKey={}",
              topic,
              pattern,
              extractedKey);
          return extractedKey;
        }
      }
    }

    return null;
  }

  /**
   * 浠庨厤缃腑鑾峰彇涓婚鍒嗙被锛堢墿妯″瀷/閫忎紶锛?   *
   * @param topic 瀹為檯鎺ユ敹鍒扮殑MQTT涓婚
   * @param subscribeTopics 璁㈤槄涓婚閰嶇疆鍒楄〃
   * @return 涓婚鍒嗙被锛歍HING_MODEL锛堢墿妯″瀷锛夋垨 PASSTHROUGH锛堥€忎紶锛夛紝濡傛灉鏈壘鍒拌繑鍥瀗ull
   */
  public MqttConstant.TopicCategory getTopicCategoryFromConfig(
      String topic, List<MQTTProductConfig.MqttTopicConfig> subscribeTopics) {
    if (StrUtil.isBlank(topic) || subscribeTopics == null || subscribeTopics.isEmpty()) {
      return null;
    }

    // 閬嶅巻璁㈤槄涓婚閰嶇疆锛屾煡鎵惧尮閰嶇殑topic
    for (MQTTProductConfig.MqttTopicConfig topicConfig : subscribeTopics) {
      if (!topicConfig.isEnabled()) {
        continue;
      }

      String pattern = topicConfig.getTopic();
      if (StrUtil.isBlank(pattern)) {
        continue;
      }

      // 妫€鏌opic鏄惁鍖归厤pattern
      if (matchesTopic(topic, pattern)) {
        // 濡傛灉閰嶇疆浜嗕富棰樺垎绫伙紝鐩存帴杩斿洖
        if (topicConfig.getTopicCategory() != null) {
          log.debug(
              "[MQTT_TOPIC] 浠庨厤缃槧灏勪腑鎵惧埌涓婚鍒嗙被: topic={}, pattern={}, category={}",
              topic,
              pattern,
              topicConfig.getTopicCategory());
          return topicConfig.getTopicCategory();
        }
        // 濡傛灉娌℃湁閰嶇疆锛屽皾璇曚娇鐢ㄧ郴缁熷唴缃殑鍖归厤閫昏緫
        MqttConstant.TopicCategory category = matchCategory(topic);
        if (category != MqttConstant.TopicCategory.UNKNOWN) {
          return category;
        }
        break;
      }
    }

    return null;
  }

  /**
   * 浠巘opic pattern涓彁鍙杙roductKey 浣跨敤鏂扮殑鍖归厤妯″紡锛氬厛楠岃瘉topic鏄惁鍖归厤pattern锛岀劧鍚庝粠鍖归厤鐨勪綅缃彁鍙杙roductKey
   *
   * @param topic 瀹為檯topic
   * @param pattern topic pattern锛堝彲鑳藉寘鍚?鍜?閫氶厤绗︼級
   * @return productKey锛屽鏋滄棤娉曟彁鍙栬繑鍥瀗ull
   */
  private String extractProductKeyFromTopicPattern(String topic, String pattern) {
    try {
      // 棣栧厛楠岃瘉topic鏄惁鍖归厤pattern
      if (!matchesTopic(topic, pattern)) {
        return null;
      }

      // 灏唒attern鍜宼opic鎸?鍒嗗壊
      String[] patternParts = pattern.split("/");
      String[] topicParts = topic.split("/");

      // 澶勭悊#閫氶厤绗︼細濡傛灉pattern浠?缁撳熬锛屽彧鍖归厤#涔嬪墠鐨勯儴鍒?      int maxCompareLength = patternParts.length;
      if (pattern.endsWith("/#") || pattern.endsWith("#")) {
        // 鎵惧埌鏈€鍚庝竴涓?鐨勪綅缃?        for (int i = patternParts.length - 1; i >= 0; i--) {
          if (patternParts[i].equals("#")) {
            maxCompareLength = i;
            break;
          }
        }
      }

      // 浠庡尮閰嶇殑閮ㄥ垎涓彁鍙杙roductKey
      // 浼樺厛浠?閫氶厤绗︿綅缃彁鍙?      for (int i = 0; i < maxCompareLength && i < topicParts.length; i++) {
        String patternPart = patternParts[i];
        String topicPart = topicParts[i];

        // 濡傛灉鏄€氶厤绗?锛岃繖涓綅缃彲鑳芥槸productKey
        if (patternPart.equals("+")) {
          if (StrUtil.isNotBlank(topicPart) && !topicPart.equals("+") && !topicPart.equals("#")) {
            // 楠岃瘉鎻愬彇鐨刾roductKey鏄惁鏈夋晥锛堝熀鏈牸寮忔鏌ワ級
            if (isValidProductKey(topicPart)) {
              return topicPart;
            }
          }
        }
      }

      // 濡傛灉娌℃湁鎵惧埌+閫氶厤绗︼紝灏濊瘯浠?閫氶厤绗﹀尮閰嶇殑閮ㄥ垎鎻愬彇
      if (pattern.endsWith("/#") || pattern.endsWith("#")) {
        // 浠?涔嬪墠鐨勯儴鍒嗘煡鎵惧彲鑳界殑productKey
        for (int i = 0; i < maxCompareLength && i < topicParts.length; i++) {
          String topicPart = topicParts[i];
          if (StrUtil.isNotBlank(topicPart) && isValidProductKey(topicPart)) {
            return topicPart;
          }
        }
      }

      return null;
    } catch (Exception e) {
      log.warn("[MQTT_TOPIC] 浠巔attern鎻愬彇productKey澶辫触: topic={}, pattern={}", topic, pattern, e);
      return null;
    }
  }

  /**
   * 楠岃瘉productKey鏍煎紡鏄惁鏈夋晥
   *
   * @param productKey 寰呴獙璇佺殑productKey
   * @return 鏄惁鏈夋晥
   */
  private boolean isValidProductKey(String productKey) {
    if (StrUtil.isBlank(productKey)) {
      return false;
    }
    // 鍩烘湰鏍煎紡妫€鏌ワ細闀垮害鍚堢悊锛屼笉鍖呭惈鐗规畩瀛楃
    return productKey.length() >= 4
        && productKey.length() <= 64
        && productKey.matches("^[a-zA-Z0-9_-]+$");
  }

  /**
   * 鏍规嵁鎻愬彇瑙勫垯浠巘opic涓彁鍙杙roductKey
   *
   * @param topic 瀹為檯topic
   * @param extractRule 鎻愬彇瑙勫垯锛屾牸寮忥細 - "regex:pattern" - 浣跨敤姝ｅ垯琛ㄨ揪寮忔彁鍙栵紝绗竴涓崟鑾风粍浣滀负productKey - "path:index" -
   *     浠巘opic璺緞涓彁鍙栵紝index涓鸿矾寰勬绱㈠紩锛堜粠0寮€濮嬶級
   * @return productKey锛屽鏋滄彁鍙栧け璐ヨ繑鍥瀗ull
   */
  public String extractProductKeyByRule(String topic, String extractRule) {
    if (StrUtil.isBlank(topic) || StrUtil.isBlank(extractRule)) {
      return null;
    }

    try {
      if (extractRule.startsWith("regex:")) {
        // 姝ｅ垯琛ㄨ揪寮忔彁鍙?        String pattern = extractRule.substring(6);
        java.util.regex.Pattern regexPattern = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher matcher = regexPattern.matcher(topic);
        if (matcher.find() && matcher.groupCount() > 0) {
          return matcher.group(1);
        }
      } else if (extractRule.startsWith("path:")) {
        // 璺緞鎻愬彇
        String indexStr = extractRule.substring(5);
        int index = Integer.parseInt(indexStr);
        String[] parts = topic.split("/");
        if (index >= 0 && index < parts.length) {
          return parts[index];
        }
      }
    } catch (Exception e) {
      log.warn("[MQTT_TOPIC] 鏍规嵁瑙勫垯鎻愬彇productKey澶辫触: topic={}, rule={}", topic, extractRule, e);
    }

    return null;
  }

  /**
   * 灏唗opic pattern涓殑鍗犱綅绗︽浛鎹负瀹為檯鍊硷紙鍏叡鏂规硶锛?   *
   * <p>鏀寔鐨勫崰浣嶇鏍煎紡锛?   *
   * <ul>
   *   <li>#{productKey} 鎴?{{productKey}} - 鏇挎崲涓轰骇鍝並ey
   *   <li>#{deviceId} 鎴?{{deviceId}} - 鏇挎崲涓鸿澶嘔D
   *   <li>+ - MQTT閫氶厤绗︼紝鎸夐『搴忔浛鎹负productKey鍜宒eviceId锛堝悜鍚庡吋瀹癸級
   * </ul>
   *
   * <p>绀轰緥锛?   *
   * <ul>
   *   <li>"$third/up/#{productKey}/set/#{deviceId}" -> "$third/up/product123/set/device456"
   *   <li>"$third/upxcz/set/#{deviceId}" -> "$third/upxcz/set/device456"
   *   <li>"$third/+/+/set" -> "$third/product123/device456/set"锛堝悜鍚庡吋瀹癸級
   * </ul>
   *
   * @param pattern 涓婚妯″紡
   * @param productKey 浜у搧Key
   * @param deviceId 璁惧ID
   * @return 鏇挎崲鍚庣殑涓婚
   */
  public String fillTopicPattern(String pattern, String productKey, String deviceId) {
    if (StrUtil.isBlank(pattern)) {
      return pattern;
    }

    String result = pattern;
    // 浼樺厛澶勭悊 #{productKey}||{{productKey}} 鍜?#{deviceId}||{{deviceId}} 鍗犱綅绗?    if (pattern.contains("#{productKey}") || pattern.contains("{{productKey}}")) {
      result = result.replace("#{productKey}", StrUtil.blankToDefault(productKey, ""));
      result = result.replace("{{productKey}}", StrUtil.blankToDefault(productKey, ""));
    }
    if (pattern.contains("#{deviceId}") || pattern.contains("{{deviceId}}")) {
      result = result.replace("#{deviceId}", StrUtil.blankToDefault(deviceId, ""));
      result = result.replace("{{deviceId}}", StrUtil.blankToDefault(deviceId, ""));
    }

    // 濡傛灉宸茬粡浣跨敤浜嗗崰浣嶇鏍煎紡锛岀洿鎺ヨ繑鍥?    if (pattern.contains("#{productKey}")
        || pattern.contains("#{deviceId}")
        || pattern.contains("{{productKey}}")
        || pattern.contains("{{deviceId}}")) {
      return result;
    }

    // 鍚戝悗鍏煎锛氬鐞?+ 閫氶厤绗︼紙鍙浛鎹㈠墠涓や釜+锛岄槻姝㈣鏇挎崲锛?    int firstPlus = result.indexOf("+");
    int secondPlus = result.indexOf("+", firstPlus + 1);
    if (firstPlus >= 0 && secondPlus > firstPlus) {
      return result.substring(0, firstPlus)
          + StrUtil.blankToDefault(productKey, "")
          + result.substring(firstPlus + 1, secondPlus)
          + StrUtil.blankToDefault(deviceId, "")
          + result.substring(secondPlus + 1);
    } else if (firstPlus >= 0) {
      // 鍙湁涓€涓?锛屾浛鎹负productKey
      return result.replaceFirst("\\+", StrUtil.blankToDefault(productKey, ""));
    }

    return result;
  }

  // 杈呭姪鏂规硶
  private String getStringValue(Map<String, Object> map, String key, String defaultValue) {
    Object value = map.get(key);
    return value != null ? String.valueOf(value) : defaultValue;
  }
}

