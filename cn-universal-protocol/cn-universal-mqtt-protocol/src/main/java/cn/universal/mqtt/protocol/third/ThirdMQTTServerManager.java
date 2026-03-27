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

package cn.universal.mqtt.protocol.third;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.universal.common.config.InstanceIdProvider;
import cn.universal.common.utils.PayloadCodecUtils;
import cn.universal.dm.device.service.impl.IoTProductDeviceService;
import cn.universal.mqtt.protocol.config.MqttConstant;
import cn.universal.mqtt.protocol.entity.MQTTProductConfig;
import cn.universal.mqtt.protocol.entity.MQTTPublishMessage;
import cn.universal.mqtt.protocol.entity.MQTTUPRequest;
import cn.universal.mqtt.protocol.metrics.MqttMetricsMananer;
import cn.universal.mqtt.protocol.processor.MqttUPProcessorChain;
import cn.universal.mqtt.protocol.system.SysMQTTManager;
import cn.universal.mqtt.protocol.topic.MQTTTopicManager;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.IMqttActionListener;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.IMqttToken;
import org.eclipse.paho.client.mqttv3.MqttAsyncClient;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Service;

/**
 * MQTT鏈嶅姟鍣ㄧ鐞嗗櫒 - 閲嶆瀯鐗? *
 * <p>涓撴敞浜嶮QTT瀹㈡埛绔殑杩炴帴绠＄悊鍜屾秷鎭鐞?閰嶇疆绠＄悊浜ょ敱MqttConfigService缁熶竴澶勭悊 绯荤粺MQTT浜ょ敱SystemMqttManager涓撻棬澶勭悊
 *
 * @version 3.0 @Author gitee.com/LiexIoT
 * @since 2025/1/20
 */
@Slf4j(topic = "mqtt")
@Service
@DependsOn("sysMQTTManager")
public class ThirdMQTTServerManager implements ApplicationListener<ApplicationReadyEvent> {

  @Autowired private cn.universal.common.util.DelayedStartupUtil delayedStartupUtil;

  @Override
  public void onApplicationEvent(ApplicationReadyEvent event) {
    // 绛夊緟SysMQTTManager鍒濆鍖栧畬鎴愬悗鍐嶅惎鍔?    delayedStartupUtil.executeAfterBeanReady(
        () -> {
          try {
            log.info("寮€濮嬪欢杩熷垵濮嬪寲ThirdMQTTServerManager...");
            initialize();
            log.info("ThirdMQTTServerManager鍒濆鍖栧畬鎴?);
          } catch (Exception e) {
            log.error("ThirdMQTTServerManager鍒濆鍖栧け璐?, e);
          }
        },
        "sysMQTTManager",
        10,
        executorService);
  }

  @Autowired private ThirdMQTTConfigService configService;

  @Autowired private SysMQTTManager sysMQTTManager;

  @Autowired private IoTProductDeviceService iotProductDeviceService;

  /** 鍛藉悕铏氭嫙绾跨▼鎵ц鍣?- 鐢ㄤ簬闇€瑕佺壒瀹氬懡鍚嶇殑浠诲姟 */
  @Resource(name = "namedVirtualThreadExecutor")
  private ExecutorService executorService;

  @Autowired private MqttUPProcessorChain processorChain;

  @Autowired private MqttMetricsMananer metricsCollector;
  @Autowired private MQTTTopicManager mqttTopicManager;

  @Resource private InstanceIdProvider instanceIdProvider;

  @Value("${mqtt.cfg.third.enabled:false}")
  private boolean enabled;

  @Value("${mqtt.cfg.third.maxInflight:500}")
  private int maxInflight;

  // === 瀹㈡埛绔鐞?===
  private final Map<String, MqttAsyncClient> networkClients = new ConcurrentHashMap<>();
  private final Map<String, MQTTProductConfig> networkConfigs = new ConcurrentHashMap<>();

  // === 杩炴帴鐘舵€佺鐞?===
  private final Map<String, Boolean> connectionStatus = new ConcurrentHashMap<>();
  private final Map<String, Long> lastConnectTime = new ConcurrentHashMap<>();

  // === 涓婚鍒嗙被缂撳瓨锛歱roductKey -> topicCategory ===
  private final Map<String, MqttConstant.TopicCategory> productKeyToTopicCategoryCache =
      new ConcurrentHashMap<>();

  // === 绾跨▼姹?===
  private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);
  private final ExecutorService startupExecutor =
      Executors.newThreadPerTaskExecutor(Thread.ofVirtual().name("MQTT-Startup-", 0).factory());

  // === 閲嶈繛绠＄悊 ===
  private final Map<String, Integer> reconnectRetryMap = new ConcurrentHashMap<>();
  private final Map<String, java.util.concurrent.ScheduledFuture<?>> reconnectFutures =
      new ConcurrentHashMap<>();
  private final int maxReconnectRetry = 15; // 鏈€澶ч噸璇曟鏁?  private final long maxReconnectDelayMillis = 30000; // 鏈€澶ч噸璇曢棿闅?0绉?
  private volatile boolean started = false;

  public void initialize() {
    if (!enabled) {
      log.info("[THIRD_MQTT] MQTT妯″潡宸茬鐢紝璺宠繃鍒濆鍖?);
      return;
    }

    log.info("[THIRD_MQTT] 寮€濮嬪垵濮嬪寲MQTT鏈嶅姟鍣?..");

    // 寤惰繜鎵ц锛岀‘淇濋厤缃敞鍏ュ畬鎴?    scheduler.schedule(
        () -> {
          try {
            //        // 1. 鍒濆鍖栫郴缁烳QTT
            //        sysMQTTManager.initialize(scheduler);

            // 2. 鍔犺浇骞跺惎鍔ㄤ骇鍝佸鎴风
            loadAndStartAllClients();

            // 3. 鍚姩鍋ュ悍妫€鏌?            startHealthCheck();

            started = true;
            log.info("[THIRD_MQTT] MQTT鏈嶅姟鍣ㄥ垵濮嬪寲瀹屾垚");

          } catch (Exception e) {
            log.error("[THIRD_MQTT] MQTT鏈嶅姟鍣ㄥ垵濮嬪寲澶辫触: ", e);
          }
        },
        2,
        TimeUnit.SECONDS);
  }

  /** MQTT鍥炶皟澶勭悊鍣?*/
  private class MqttCallbackHandler implements MqttCallback {

    private final String networkUnionId;

    private final MQTTProductConfig mqttProductConfig;

    public MqttCallbackHandler(String networkUnionId, MQTTProductConfig mqttProductConfig) {
      this.networkUnionId = networkUnionId;
      this.mqttProductConfig = mqttProductConfig;
    }

    @Override
    public void connectionLost(Throwable cause) {
      log.warn("[THIRD_MQTT] 浜у搧杩炴帴涓㈠け: {}, 鍘熷洜: {}", networkUnionId, cause.getMessage());
      connectionStatus.put(networkUnionId, false);
      reconnectClient(networkUnionId, networkConfigs.get(networkUnionId));
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
      try {
        byte[] payloadRaw = message.getPayload();
        // 瑙ｆ瀽productKey锛氫紭鍏堥厤缃槧灏勶紝缂哄け鏃舵寜闇€鍔犺浇閰嶇疆锛屾渶缁堝洖閫€topic瑙ｆ瀽
        String productKey = resolveProductKey(networkUnionId, topic);
        // 鍚屾椂瑙ｆ瀽涓婚鍒嗙被浠ヤ究鍚庣画澶勭悊鍣ㄤ娇鐢?        MqttConstant.TopicCategory topicCategory = resolveTopicCategory(networkUnionId, topic);
        // 鏍规嵁浜у搧閰嶇疆鑾峰彇瑙ｇ爜绫诲瀷骞惰В鐮?payload
        String decoderType = iotProductDeviceService.getProductDecoderType(productKey);
        String payload = PayloadCodecUtils.decode(decoderType, payloadRaw);
        
        log.info(
            "[THIRD_MQTT] 鏀跺埌娑堟伅: network鏍囪瘑={},浜у搧={}, 涓婚={}, decoderType={}, 娑堟伅={}",
            networkUnionId,
            productKey,
            topic,
            decoderType,
            payload);
        if (productKey == null) {
          log.warn(
              "[THIRD_MQTT] 鏃犳硶鎻愬彇productKey锛宯etworkUnionId={},topic={},payload={}",
              networkUnionId,
              topic,
              payload);
          return;
        }

        boolean isSupport = configService.supportMQTTNetwork(productKey, networkUnionId);
        if (!isSupport) {
          log.warn(
              "[THIRD_MQTT] 娑堟伅涓嶆敮鎸侊紝浜у搧={},networkUnionId={},topic={},payload={} }",
              productKey,
              networkUnionId,
              topic,
              payload);
          return;
        }
        // 鏋勫缓UP璇锋眰骞跺鐞?        MQTTUPRequest request = buildMqttUPRequest(topic, payload, payloadRaw, productKey);
        if (topicCategory != null) {
          request.setTopicCategory(topicCategory);
          request.setContextValue("topicCategory", topicCategory);
        }
        // 閫氳繃澶勭悊閾惧鐞?        executorService.submit(() -> processorChain.process(request));
        metricsCollector.incrementActiveClientCount();

      } catch (Exception e) {
        log.error("[THIRD_MQTT] 娑堟伅澶勭悊寮傚父: 浜у搧={}, 涓婚={}, 寮傚父=", networkUnionId, topic, e);
        metricsCollector.incrementErrorCount();
      }
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
      log.debug(
          "[THIRD_MQTT] 娑堟伅鍙戦€佸畬鎴? 浜у搧={}, topics={} , 娑堟伅ID={}",
          networkUnionId,
          token.getTopics(),
          token.getMessageId());
    }

    /** 鏋勫缓MQTT UP璇锋眰 */
    private MQTTUPRequest buildMqttUPRequest(
        String topic, String payload, byte[] payloadRaw, String productKey) {
      return MQTTUPRequest.builder()
          .upTopic(topic)
          .productKey(productKey)
          .networkUnionId(networkUnionId)
          .messageId(IdUtil.simpleUUID())
          .payloadRaw(payloadRaw)
          .isSysMQTTBroker(false)
          .payload(payload)
          .build();
    }
  }

  /** 瑙ｆ瀽杈呭姪鏂规硶锛氫繚璇佸惎鍔?閲嶅惎闃舵涔熻兘瑙ｆ瀽productKey */
  private MQTTProductConfig ensureConfigLoaded(String networkUnionId) {
    MQTTProductConfig config = networkConfigs.get(networkUnionId);
    if (config == null) {
      try {
        MQTTProductConfig loaded = configService.getConfig(networkUnionId);
        if (loaded != null && loaded.isValid()) {
          networkConfigs.put(networkUnionId, loaded);
        }
        return loaded;
      } catch (Exception e) {
        log.warn("[THIRD_MQTT] 鎸夐渶鍔犺浇閰嶇疆澶辫触: {}", networkUnionId, e);
        return null;
      }
    }
    return config;
  }

  /** 瑙ｆ瀽productKey锛氫紭鍏堥厤缃槧灏勶紝缂哄け鏃舵寜闇€鍔犺浇锛屾渶鍚庡洖閫€topic */
  private String resolveProductKey(String networkUnionId, String topic) {
    try {
      MQTTProductConfig cfg = ensureConfigLoaded(networkUnionId);
      if (cfg != null && cfg.getSubscribeTopics() != null) {
        String pk = mqttTopicManager.extractProductKeyFromConfig(topic, cfg.getSubscribeTopics());
        if (StrUtil.isNotBlank(pk)) {
          return pk;
        }
      }
      return mqttTopicManager.extractProductKeyFromTopic(topic);
    } catch (Exception e) {
      log.warn(
          "[THIRD_MQTT] 瑙ｆ瀽productKey寮傚父: networkUnionId={}, topic={}", networkUnionId, topic, e);
      return null;
    }
  }

  /** 瑙ｆ瀽涓婚鍒嗙被锛氫紭鍏堥厤缃槧灏勶紝鍏舵绯荤粺鍐呯疆鍖归厤 */
  private MqttConstant.TopicCategory resolveTopicCategory(String networkUnionId, String topic) {
    try {
      MQTTProductConfig cfg = networkConfigs.get(networkUnionId);
      if (cfg != null && cfg.getSubscribeTopics() != null) {
        MqttConstant.TopicCategory cat =
            mqttTopicManager.getTopicCategoryFromConfig(topic, cfg.getSubscribeTopics());
        if (cat != null) {
          return cat;
        }
      }
      return MQTTTopicManager.matchCategory(topic);
    } catch (Exception e) {
      return MqttConstant.TopicCategory.UNKNOWN;
    }
  }

  /** 鍔犺浇骞跺惎鍔ㄦ墍鏈変骇鍝佸鎴风 */
  public void loadAndStartAllClients() {
    try {
      // 浠庨厤缃湇鍔″姞杞芥墍鏈塎QTT閰嶇疆
      Map<String, MQTTProductConfig> allConfigs = configService.loadAllConfigs();
      networkConfigs.putAll(allConfigs);

      // 寤虹珛 productKey -> topicCategory 缂撳瓨
      buildProductKeyTopicCategoryCache();

      // 鍚姩鎵€鏈変骇鍝佸鎴风
      for (Map.Entry<String, MQTTProductConfig> entry : networkConfigs.entrySet()) {
        String unionId = entry.getKey();
        MQTTProductConfig config = entry.getValue();

        try {
          // 妫€鏌ユ槸鍚﹁绯荤粺MQTT瑕嗙洊
          if (sysMQTTManager.isProductCovered(unionId)) {
            log.info("[THIRD_MQTT] 浜у搧 {} 宸茶绯荤粺MQTT瑕嗙洊锛岃烦杩囧崟鐙惎鍔?, unionId);
            continue;
          }

          // 鍚姩浜у搧瀹㈡埛绔?          initializeClient(unionId, config);

        } catch (Exception e) {
          log.error("[THIRD_MQTT] 鍚姩浜у搧瀹㈡埛绔け璐? unionId={}, error={}", unionId, e.getMessage(), e);
        }
      }

      log.info("[THIRD_MQTT] 浜у搧瀹㈡埛绔惎鍔ㄥ畬鎴愶紝鏁伴噺: {}", networkClients.size());

    } catch (Exception e) {
      log.error("[THIRD_MQTT] 鍔犺浇鍜屽惎鍔ㄥ鎴风澶辫触: ", e);
    }
  }

  /** 寤虹珛 productKey -> topicCategory 缂撳瓨 鍦ㄩ厤缃姞杞芥椂璋冪敤锛岄伩鍏嶆瘡娆℃秷鎭鐞嗘椂閮借В鏋愰厤缃?*/
  private void buildProductKeyTopicCategoryCache() {
    productKeyToTopicCategoryCache.clear();

    for (Map.Entry<String, MQTTProductConfig> entry : networkConfigs.entrySet()) {
      MQTTProductConfig config = entry.getValue();
      if (config == null || config.getSubscribeTopics() == null) {
        continue;
      }

      // 閬嶅巻鎵€鏈夎闃呬富棰橀厤缃?      for (MQTTProductConfig.MqttTopicConfig topicConfig : config.getSubscribeTopics()) {
        if (!topicConfig.isEnabled() || StrUtil.isBlank(topicConfig.getProductKey())) {
          continue;
        }

        String productKey = topicConfig.getProductKey();
        MqttConstant.TopicCategory topicCategory = topicConfig.getTopicCategory();

        // 濡傛灉閰嶇疆浜嗕富棰樺垎绫伙紝寤虹珛鏄犲皠
        if (topicCategory != null) {
          // 濡傛灉鍚屼竴涓猵roductKey鏈夊涓猼opicCategory锛屼互绗竴涓潪绌虹殑涓哄噯
          productKeyToTopicCategoryCache.putIfAbsent(productKey, topicCategory);
          log.debug(
              "[THIRD_MQTT] 寤虹珛涓婚鍒嗙被缂撳瓨: productKey={}, topicCategory={}", productKey, topicCategory);
        }
      }
    }

    log.info("[THIRD_MQTT] 涓婚鍒嗙被缂撳瓨寤虹珛瀹屾垚锛屾暟閲? {}", productKeyToTopicCategoryCache.size());
  }

  /**
   * 鏍规嵁productKey鑾峰彇涓婚鍒嗙被锛堜粠缂撳瓨涓幏鍙栵級
   *
   * @param productKey 浜у搧Key
   * @return 涓婚鍒嗙被锛歍HING_MODEL锛堢墿妯″瀷锛夋垨 PASSTHROUGH锛堥€忎紶锛夛紝濡傛灉鏈壘鍒拌繑鍥瀗ull
   */
  public MqttConstant.TopicCategory getTopicCategoryByProductKey(String productKey) {
    if (StrUtil.isBlank(productKey)) {
      return null;
    }
    return productKeyToTopicCategoryCache.get(productKey);
  }

  /** 鏋勫缓瀹㈡埛绔疘D */
  private String buildClientId(String networkUnionId) {
    String instanceId = instanceIdProvider.getInstanceId();
    return String.format("%s-%s", networkUnionId, instanceId);
  }

  /** 鏋勫缓杩炴帴閫夐」 */
  private MqttConnectOptions buildConnectOptions(MQTTProductConfig config) {
    MqttConnectOptions options = new MqttConnectOptions();
    options.setMaxInflight(maxInflight);
    options.setCleanSession(config.isCleanSession());
    options.setKeepAliveInterval(config.getKeepAliveInterval());
    options.setConnectionTimeout(config.getConnectTimeout());

    if (config.getUsername() != null && !config.getUsername().isEmpty()) {
      options.setUserName(config.getUsername());
    }
    if (config.getPassword() != null && !config.getPassword().isEmpty()) {
      options.setPassword(config.getPassword().toCharArray());
    }

    options.setAutomaticReconnect(config.isAutoReconnect());

    return options;
  }

  /** 鍒濆鍖栧崟涓鎴风 */
  private boolean initializeClient(String unionId, MQTTProductConfig config) {
    try {
      String clientId = buildClientId(unionId);
      MqttAsyncClient client =
          new MqttAsyncClient(config.getHost(), clientId, new MemoryPersistence());

      // 璁剧疆鍥炶皟
      client.setCallback(new MqttCallbackHandler(unionId, config));

      // 閰嶇疆杩炴帴閫夐」
      MqttConnectOptions options = buildConnectOptions(config);

      // 寮傛杩炴帴锛屽苟娣诲姞杩炴帴缁撴灉鍥炶皟锛堝叧閿慨鏀癸級
      client.connect(
          options,
          null,
          new IMqttActionListener() {
            @Override
            public void onSuccess(IMqttToken asyncActionToken) {
              // 杩炴帴鎴愬姛鍚庢墽琛岃闃?              try {
                subscribeTopics(client, config);
                // 杩炴帴鎴愬姛鍚庢洿鏂扮姸鎬?                networkClients.put(unionId, client);
                connectionStatus.put(unionId, true);
                lastConnectTime.put(unionId, System.currentTimeMillis());
                log.info("[THIRD_MQTT] MQTT瀹㈡埛绔繛鎺ュ苟璁㈤槄鎴愬姛: {} -> {}", unionId, config.getHost());
                metricsCollector.incrementActiveClientCount();
                // 娓呯悊閲嶈瘯璁℃暟鍜宖uture
                reconnectRetryMap.remove(unionId);
                reconnectFutures.remove(unionId);
              } catch (MqttException e) {
                log.error("[THIRD_MQTT] 杩炴帴鎴愬姛鍚庤闃呬富棰樺け璐? unionId={}", unionId, e);
                connectionStatus.put(unionId, false);
              }
            }

            @Override
            public void onFailure(IMqttToken asyncActionToken, Throwable exception) {
              // 杩炴帴澶辫触澶勭悊
              log.error(
                  "[THIRD_MQTT] 瀹㈡埛绔繛鎺ュけ璐? unionId={}, 鍘熷洜: {}",
                  unionId,
                  exception.getMessage(),
                  exception);
              connectionStatus.put(unionId, false);
              metricsCollector.incrementErrorCount();

              // 鑷姩閲嶈繛
              int retryCount = reconnectRetryMap.getOrDefault(unionId, 0) + 1;
              MQTTProductConfig config = networkConfigs.get(unionId);
              if (config != null) {
                scheduleReconnect(unionId, config, retryCount);
              }
            }
          });

      return true; // 姝ゅ浠呰〃绀衡€滃彂璧疯繛鎺ユ垚鍔熲€濓紝瀹為檯杩炴帴缁撴灉鍦ㄥ洖璋冧腑澶勭悊

    } catch (Exception e) {
      log.error("[THIRD_MQTT] 鍒濆鍖朚QTT瀹㈡埛绔け璐? unionId={}", unionId, e);
      connectionStatus.put(unionId, false);
      metricsCollector.incrementErrorCount();
      return false;
    }
  }

  /** 璁㈤槄涓婚锛堜繚鎸佷笉鍙橈紝浣嗙‘淇濅粎鍦ㄨ繛鎺ユ垚鍔熷悗璋冪敤锛?*/
  private void subscribeTopics(MqttAsyncClient client, MQTTProductConfig config)
      throws MqttException {
    List<MQTTProductConfig.MqttTopicConfig> topicConfigs = config.getSubscribeTopics();

    String[] topics =
        topicConfigs.stream()
            .map(MQTTProductConfig.MqttTopicConfig::getTopic)
            .toArray(String[]::new);
    int[] qosArray =
        topicConfigs.stream().mapToInt(MQTTProductConfig.MqttTopicConfig::getQos).toArray();

    // 寮傛璁㈤槄锛堝彲閫夛細娣诲姞璁㈤槄缁撴灉鍥炶皟锛屾洿缁嗚嚧鍦板鐞嗚闃呮垚鍔?澶辫触锛?    client.subscribe(
        topics,
        qosArray,
        null,
        new IMqttActionListener() {
          @Override
          public void onSuccess(IMqttToken asyncActionToken) {
            log.info("[THIRD_MQTT] 璁㈤槄涓婚鎴愬姛锛屼富棰?{} 鎬绘暟: {}", topics, topics.length);
          }

          @Override
          public void onFailure(IMqttToken asyncActionToken, Throwable exception) {
            log.warn("[THIRD_MQTT] 璁㈤槄涓婚澶辫触: {}", Arrays.toString(topics), exception);
          }
        });
  }

  /** 鍚姩鍋ュ悍妫€鏌?*/
  private void startHealthCheck() {
    scheduler.scheduleWithFixedDelay(
        () -> {
          try {
            performHealthCheck();
          } catch (Exception e) {
            log.error("[THIRD_MQTT] 鍋ュ悍妫€鏌ュ紓甯? ", e);
          }
        },
        30,
        30,
        TimeUnit.SECONDS);
  }

  /** 鎵ц鍋ュ悍妫€鏌?*/
  private void performHealthCheck() {
    for (Map.Entry<String, MqttAsyncClient> entry : networkClients.entrySet()) {
      String unionId = entry.getKey();
      MqttAsyncClient client = entry.getValue();

      try {
        boolean isConnected = client != null && client.isConnected();
        connectionStatus.put(unionId, isConnected);

        if (!isConnected) {
          log.warn("[THIRD_MQTT] 妫€娴嬪埌杩炴帴鏂紑: {}", unionId);

          // 灏濊瘯閲嶈繛
          MQTTProductConfig config = networkConfigs.get(unionId);
          if (config != null) {
            reconnectClient(unionId, config);
          }
        }
      } catch (Exception e) {
        log.error("[THIRD_MQTT] 鍋ュ悍妫€鏌ュけ璐? unionId={}, error={}", unionId, e.getMessage());
        connectionStatus.put(unionId, false);
      }
    }
  }

  /** 閲嶈繛瀹㈡埛绔?*/
  private void reconnectClient(String unionId, MQTTProductConfig config) {
    try {
      log.info("[THIRD_MQTT] 灏濊瘯閲嶈繛瀹㈡埛绔? {}", unionId);

      // 鍏堝叧闂棫杩炴帴
      stopMqttClient(unionId);

      // 绛夊緟鐗囧埢
      Thread.sleep(1000);

      // 閲嶆柊鍒濆鍖?      if (initializeClient(unionId, config)) {
        log.info("[THIRD_MQTT] 瀹㈡埛绔噸杩炴垚鍔? {}", unionId);
      }

    } catch (Exception e) {
      log.error("[THIRD_MQTT] 瀹㈡埛绔噸杩炲け璐? unionId={}, error={}", unionId, e.getMessage());
    }
  }

  /** 灏佽鑷姩閲嶈繛璋冨害鏂规硶 */
  private void scheduleReconnect(String unionId, MQTTProductConfig config, int retryCount) {
    if (retryCount > maxReconnectRetry) {
      log.error("[THIRD_MQTT] unionId={} 瓒呰繃鏈€澶ч噸杩炴鏁?{})锛屼笉鍐嶉噸杩?, unionId, maxReconnectRetry);
      reconnectRetryMap.remove(unionId);
      reconnectFutures.remove(unionId);
      return;
    }

    // 鍙栨秷涔嬪墠鐨勯噸杩炰换鍔★紙濡傛灉瀛樺湪锛?    cancelReconnectTasks(unionId);

    long delay =
        Math.min((1L << (retryCount - 1)) * 2000, maxReconnectDelayMillis); // 2s, 4s, 8s, 16s, 30s
    log.warn("[THIRD_MQTT] unionId={} 绗瑊}娆￠噸杩烇紝{}ms鍚庨噸璇?, unionId, retryCount, delay);

    reconnectRetryMap.put(unionId, retryCount);

    // 淇濆瓨future浠ヤ究鍚庣画鍙栨秷
    java.util.concurrent.ScheduledFuture<?> future =
        scheduler.schedule(
            () -> {
              try {
                // 鍦ㄩ噸杩炲墠閲嶆柊鍔犺浇閰嶇疆锛岀‘淇濅娇鐢ㄦ渶鏂伴厤缃?                MQTTProductConfig latestConfig = networkConfigs.get(unionId);
                if (latestConfig == null) {
                  log.warn("[THIRD_MQTT] 閲嶈繛鏃堕厤缃凡涓嶅瓨鍦紝閲嶆柊鍔犺浇: {}", unionId);
                  Map<String, MQTTProductConfig> allConfigs = configService.loadAllConfigs();
                  latestConfig = allConfigs.get(unionId);
                  if (latestConfig != null) {
                    networkConfigs.put(unionId, latestConfig);
                  } else {
                    log.error("[THIRD_MQTT] 閲嶈繛鏃舵棤娉曞姞杞介厤缃紝鍋滄閲嶈繛: {}", unionId);
                    reconnectRetryMap.remove(unionId);
                    reconnectFutures.remove(unionId);
                    return;
                  }
                }

                boolean success = initializeClient(unionId, latestConfig);
                if (!success) {
                  // 閫掑綊璋冨害涓嬩竴娆￠噸杩?                  scheduleReconnect(unionId, latestConfig, retryCount + 1);
                } else {
                  // 杩炴帴鎴愬姛锛屾竻鐞嗛噸杩炵姸鎬?                  reconnectRetryMap.remove(unionId);
                  reconnectFutures.remove(unionId);
                }
              } catch (Exception e) {
                log.error("[THIRD_MQTT] unionId={} 閲嶈繛寮傚父", unionId, e);
                // 妫€鏌ユ槸鍚﹀簲璇ョ户缁噸杩?                if (networkConfigs.containsKey(unionId)) {
                  scheduleReconnect(unionId, config, retryCount + 1);
                } else {
                  log.warn("[THIRD_MQTT] unionId={} 閰嶇疆宸茬Щ闄わ紝鍋滄閲嶈繛", unionId);
                  reconnectRetryMap.remove(unionId);
                  reconnectFutures.remove(unionId);
                }
              }
            },
            delay,
            TimeUnit.MILLISECONDS);

    reconnectFutures.put(unionId, future);
  }

  // ==================== 绠＄悊API ====================

  /** 鍚姩MQTT瀹㈡埛绔?*/
  public boolean startMqttClient(String unionId) {
    try {
      log.info("[THIRD_MQTT] 寮€濮嬪惎鍔ㄥ鎴风: {}", unionId);

      // 1. 鍏堝畬鍏ㄥ仠姝㈢幇鏈夊鎴风锛堝寘鎷噸杩炰换鍔★級锛岀‘淇濇竻鐞嗗共鍑€
      stopMqttClient(unionId);

      // 2. 绛夊緟鐗囧埢锛岀‘淇濊祫婧愰噴鏀?      try {
        Thread.sleep(500);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        log.warn("[THIRD_MQTT] 绛夊緟涓柇: {}", unionId);
      }

      // 3. 浠庢暟鎹簱閲嶆柊鍔犺浇鏈€鏂伴厤缃紙涓嶄娇鐢ㄧ紦瀛橈級
      log.info("[THIRD_MQTT] 浠庢暟鎹簱閲嶆柊鍔犺浇閰嶇疆: {}", unionId);
      Map<String, MQTTProductConfig> allConfigs = configService.loadAllConfigs();

      // 4. 鑾峰彇鎸囧畾unionId鐨勯厤缃?      MQTTProductConfig config = allConfigs.get(unionId);
      if (config == null) {
        log.warn("[THIRD_MQTT] 鏁版嵁搴撲腑鏈壘鍒颁骇鍝侀厤缃? {}", unionId);
        return false;
      }

      // 5. 鏇存柊缂撳瓨閰嶇疆锛堜娇鐢ㄦ渶鏂伴厤缃級
      networkConfigs.put(unionId, config);

      // 6. 閲嶅缓涓婚鍒嗙被缂撳瓨锛堝洜涓洪厤缃彲鑳藉凡鏇存柊锛?      buildProductKeyTopicCategoryCache();

      log.info("[THIRD_MQTT] 閰嶇疆宸查噸鏂板姞杞? unionId={}, host={}", unionId, config.getHost());

      // 7. 鍒濆鍖栧苟鍚姩瀹㈡埛绔?      boolean success = initializeClient(unionId, config);
      if (success) {
        log.info("[THIRD_MQTT] 瀹㈡埛绔惎鍔ㄦ垚鍔? {}", unionId);
      } else {
        log.error("[THIRD_MQTT] 瀹㈡埛绔惎鍔ㄥけ璐? {}", unionId);
      }
      return success;

    } catch (Exception e) {
      log.error("[THIRD_MQTT] 鍚姩瀹㈡埛绔け璐? unionId={}, error={}", unionId, e.getMessage(), e);
      // 娓呯悊鐘舵€?      networkClients.remove(unionId);
      connectionStatus.put(unionId, false);
      return false;
    }
  }

  /** 鍋滄MQTT瀹㈡埛绔?*/
  public boolean stopMqttClient(String unionId) {
    try {
      log.info("[THIRD_MQTT] 寮€濮嬪仠姝㈠鎴风: {}", unionId);

      // 1. 鍙栨秷鎵€鏈夐噸杩炰换鍔?      cancelReconnectTasks(unionId);

      // 2. 鍋滄瀹㈡埛绔繛鎺?      MqttAsyncClient client = networkClients.get(unionId);
      if (client != null) {
        try {
          if (client.isConnected()) {
            client.disconnect();
          }
          client.close();
        } catch (Exception e) {
          log.warn("[THIRD_MQTT] 鍏抽棴瀹㈡埛绔繛鎺ユ椂鍙戠敓寮傚父: unionId={}, error={}", unionId, e.getMessage());
        }
        networkClients.remove(unionId);
        metricsCollector.decrementActiveClientCount();
      }

      // 3. 娓呯悊鎵€鏈夌姸鎬?      connectionStatus.put(unionId, false);
      networkConfigs.remove(unionId);
      reconnectRetryMap.remove(unionId);
      reconnectFutures.remove(unionId);
      lastConnectTime.remove(unionId);

      // 4. 娓呯悊涓婚鍒嗙被缂撳瓨涓缃戠粶鐩稿叧鐨刾roductKey锛堥渶瑕侀亶鍘嗘煡鎵撅級
      cleanupTopicCategoryCacheForNetwork(unionId);

      log.info("[THIRD_MQTT] 瀹㈡埛绔凡瀹屽叏鍋滄: {}", unionId);
      return true;

    } catch (Exception e) {
      log.error("[THIRD_MQTT] 鍋滄瀹㈡埛绔け璐? unionId={}, error={}", unionId, e.getMessage(), e);
      // 鍗充娇鍑洪敊涔熸竻鐞嗙姸鎬?      networkClients.remove(unionId);
      connectionStatus.put(unionId, false);
      networkConfigs.remove(unionId);
      reconnectRetryMap.remove(unionId);
      reconnectFutures.remove(unionId);

      // 娓呯悊涓婚鍒嗙被缂撳瓨涓缃戠粶鐩稿叧鐨刾roductKey
      cleanupTopicCategoryCacheForNetwork(unionId);

      return false;
    }
  }

  /** 鍙栨秷鎸囧畾unionId鐨勬墍鏈夐噸杩炰换鍔?*/
  private void cancelReconnectTasks(String unionId) {
    java.util.concurrent.ScheduledFuture<?> future = reconnectFutures.remove(unionId);
    if (future != null && !future.isDone()) {
      boolean cancelled = future.cancel(false);
      if (cancelled) {
        log.info("[THIRD_MQTT] 宸插彇娑堥噸杩炰换鍔? {}", unionId);
      }
    }
    reconnectRetryMap.remove(unionId);
  }

  /** 閲嶅惎MQTT瀹㈡埛绔?*/
  public boolean restartMqttClient(String unionId) {
    log.info("[THIRD_MQTT] 閲嶅惎瀹㈡埛绔? {}", unionId);

    // 鍏堝仠姝㈠鎴风
    stopMqttClient(unionId);

    try {
      Thread.sleep(1000); // 绛夊緟鐗囧埢
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }

    // 閲嶆柊鍚姩瀹㈡埛绔紙浼氳嚜鍔ㄤ粠鏁版嵁搴撳姞杞介厤缃級
    return startMqttClient(unionId);
  }

  /** 鍙戝竷娑堟伅 */
  public boolean publishMessage(String unionId, String topic, String payload) {
    try {
      if (StrUtil.isBlank(unionId)) {
        return false;
      }
      // 浣跨敤浜у搧瀹㈡埛绔彂甯?      MqttAsyncClient client = networkClients.get(unionId);
      MQTTProductConfig mqttProductConfig = networkConfigs.get(unionId);
      if (client == null || !client.isConnected() || mqttProductConfig == null) {
        log.debug("[THIRD_MQTT] 瀹㈡埛绔湭杩炴帴锛屾棤娉曞彂甯冩秷鎭? {}", unionId);
        return false;
      }

      MqttMessage mqttMessage = new MqttMessage();
      mqttMessage.setPayload(payload.getBytes());
      mqttMessage.setQos(mqttProductConfig.getDefaultQos());
      mqttMessage.setRetained(false);

      client.publish(
          topic,
          mqttMessage,
          null,
          new IMqttActionListener() {
            @Override
            public void onSuccess(IMqttToken asyncActionToken) {
              log.info(
                  "[THIRD_MQTT] 娑堟伅鍙戝竷鎴愬姛 - unionId={}, 涓婚={},qos={},retained={}",
                  unionId,
                  topic,
                  mqttProductConfig.getDefaultQos(),
                  false);
              metricsCollector.incrementPublishMessageCount();
            }

            @Override
            public void onFailure(IMqttToken asyncActionToken, Throwable exception) {
              log.error("[THIRD_MQTT] 娑堟伅鍙戝竷澶辫触 - 涓婚: {}", topic, exception);
              metricsCollector.incrementErrorCount();
            }
          });
      metricsCollector.incrementPublishMessageCount();
      return true;

    } catch (Exception e) {
      log.error("[THIRD_MQTT] 娑堟伅鍙戝竷澶辫触 - 涓婚: {}, 寮傚父: ", topic, e);
      metricsCollector.incrementErrorCount();
      return false;
    }
  }

  /** 鍙戝竷娑堟伅 */
  public boolean publishMessage(String unionId, MQTTPublishMessage message) {
    try {
      if (StrUtil.isBlank(unionId)) {
        log.warn("publishMessage unionId is empty");
        return false;
      }
      // 浣跨敤浜у搧瀹㈡埛绔彂甯?      MqttAsyncClient client = networkClients.get(unionId);
      if (client == null || !client.isConnected()) {
        log.debug("[THIRD_MQTT] 瀹㈡埛绔湭杩炴帴锛屾棤娉曞彂甯冩秷鎭? {}", unionId);
        return false;
      }

      MqttMessage mqttMessage = new MqttMessage();
      mqttMessage.setPayload(message.getPayloadAsBytes());
      mqttMessage.setQos(message.getQos());
      mqttMessage.setRetained(message.isRetained());

      client.publish(
          message.getTopic(),
          mqttMessage,
          null,
          new IMqttActionListener() {
            @Override
            public void onSuccess(IMqttToken asyncActionToken) {
              log.info(
                  "[THIRD_MQTT] 娑堟伅鍙戝竷鎴愬姛 - unionId={},涓婚={},qos={},retained={}",
                  unionId,
                  message.getTopic(),
                  mqttMessage.getQos(),
                  false);
              metricsCollector.incrementPublishMessageCount();
            }

            @Override
            public void onFailure(IMqttToken asyncActionToken, Throwable exception) {
              log.error("[THIRD_MQTT] 娑堟伅鍙戝竷澶辫触 - 涓婚: {}", message.getTopic(), exception);
              metricsCollector.incrementErrorCount();
            }
          });
      metricsCollector.incrementPublishMessageCount();
      return true;

    } catch (Exception e) {
      log.error("[THIRD_MQTT] 娑堟伅鍙戝竷澶辫触: unionId={}, topic={}", unionId, message.getTopic(), e);
      metricsCollector.incrementErrorCount();
      return false;
    }
  }

  /** 鑾峰彇杩炴帴鐘舵€?*/
  public boolean isConnected(String unionId) {
    // 妫€鏌ョ郴缁烳QTT瑕嗙洊
    if (sysMQTTManager.isProductCovered(unionId)) {
      return sysMQTTManager.isConnected();
    }

    // 妫€鏌ヤ骇鍝佸鎴风
    MqttAsyncClient client = networkClients.get(unionId);
    return client != null && client.isConnected();
  }

  /** 鑾峰彇鎵€鏈夊鎴风鐘舵€?*/
  public Map<String, String> getAllClientStatus() {
    Map<String, String> status = new HashMap<>();

    // 浜у搧瀹㈡埛绔姸鎬?    for (String unionId : networkConfigs.keySet()) {
      if (sysMQTTManager.isProductCovered(unionId)) {
        status.put(unionId, "SYSTEM_MQTT_COVERED");
      } else {
        status.put(unionId, isConnected(unionId) ? "CONNECTED" : "DISCONNECTED");
      }
    }

    // 绯荤粺MQTT鐘舵€?    if (sysMQTTManager.isEnabled()) {
      status.put("SYSTEM_MQTT_BROKER", sysMQTTManager.isConnected() ? "CONNECTED" : "DISCONNECTED");
    }

    return status;
  }

  /** 閲嶆柊鍔犺浇閰嶇疆 */
  public void reloadAllConfigs() {
    log.info("[THIRD_MQTT] 閲嶆柊鍔犺浇鎵€鏈夐厤缃?..");

    try {
      // 鍋滄鎵€鏈夊鎴风
      for (String unionId : new HashSet<>(networkClients.keySet())) {
        stopMqttClient(unionId);
      }

      // 娓呯┖閰嶇疆鍜岀紦瀛?      networkConfigs.clear();
      productKeyToTopicCategoryCache.clear();

      // 閲嶆柊鍔犺浇鍜屽惎鍔?      loadAndStartAllClients();

      log.info("[THIRD_MQTT] 閰嶇疆閲嶆柊鍔犺浇瀹屾垚");

    } catch (Exception e) {
      log.error("[THIRD_MQTT] 閲嶆柊鍔犺浇閰嶇疆澶辫触: ", e);
    }
  }

  /** 鑾峰彇缁熻淇℃伅 */
  public String getStatistics() {
    StringBuilder stats = new StringBuilder();
    stats.append("MQTT鏈嶅姟鍣ㄧ姸鎬?\n");
    stats.append("鏈嶅姟鐘舵€? ").append(started ? "宸插惎鍔? : "鏈惎鍔?).append("\n");
    stats.append("浜у搧瀹㈡埛绔暟: ").append(networkClients.size()).append("\n");
    stats.append("娲昏穬杩炴帴鏁? ").append(getActiveConnectionCount()).append("\n");
    stats
        .append("绯荤粺MQTT: ")
        .append(sysMQTTManager.isEnabled() ? (sysMQTTManager.isConnected() ? "宸茶繛鎺? : "宸叉柇寮€") : "宸茬鐢?)
        .append("\n");

    return stats.toString();
  }

  /** 鑾峰彇娲昏穬杩炴帴鏁?*/
  public int getActiveConnectionCount() {
    int count = 0;
    for (String unionId : networkConfigs.keySet()) {
      if (isConnected(unionId)) {
        count++;
      }
    }
    if (sysMQTTManager.isConnected()) {
      count++;
    }
    return count;
  }

  /** 娓呯悊鎸囧畾缃戠粶鐨勪富棰樺垎绫荤紦瀛?褰撶綉缁滃仠姝㈡垨鍒犻櫎鏃讹紝闇€瑕佹竻鐞嗚缃戠粶鍏宠仈鐨刾roductKey缂撳瓨 */
  private void cleanupTopicCategoryCacheForNetwork(String networkUnionId) {
    MQTTProductConfig config = networkConfigs.get(networkUnionId);
    if (config == null || config.getSubscribeTopics() == null) {
      return;
    }

    // 鏀堕泦璇ョ綉缁滃叧鑱旂殑鎵€鏈塸roductKey
    for (MQTTProductConfig.MqttTopicConfig topicConfig : config.getSubscribeTopics()) {
      if (StrUtil.isNotBlank(topicConfig.getProductKey())) {
        // 妫€鏌ヨproductKey鏄惁杩樿鍏朵粬缃戠粶浣跨敤
        boolean stillInUse = false;
        for (Map.Entry<String, MQTTProductConfig> entry : networkConfigs.entrySet()) {
          if (entry.getKey().equals(networkUnionId)) {
            continue; // 璺宠繃褰撳墠缃戠粶
          }
          MQTTProductConfig otherConfig = entry.getValue();
          if (otherConfig != null && otherConfig.getSubscribeTopics() != null) {
            for (MQTTProductConfig.MqttTopicConfig otherTopicConfig :
                otherConfig.getSubscribeTopics()) {
              if (topicConfig.getProductKey().equals(otherTopicConfig.getProductKey())) {
                stillInUse = true;
                break;
              }
            }
          }
          if (stillInUse) {
            break;
          }
        }

        // 濡傛灉璇roductKey涓嶅啀琚叾浠栫綉缁滀娇鐢紝浠庣紦瀛樹腑绉婚櫎
        if (!stillInUse) {
          productKeyToTopicCategoryCache.remove(topicConfig.getProductKey());
          log.debug(
              "[THIRD_MQTT] 娓呯悊涓婚鍒嗙被缂撳瓨: productKey={}, networkUnionId={}",
              topicConfig.getProductKey(),
              networkUnionId);
        }
      }
    }
  }

  // ==================== 鍐呴儴绫?====================

  // ==================== 鐢熷懡鍛ㄦ湡绠＄悊 ====================

  @PreDestroy
  public void destroy() {
    log.info("[THIRD_MQTT] 寮€濮嬪叧闂璏QTT鏈嶅姟鍣?..");

    try {
      // 鍏抽棴鎵€鏈変骇鍝佸鎴风
      for (String unionId : new HashSet<>(networkClients.keySet())) {
        stopMqttClient(unionId);
      }

      // 鍏抽棴绯荤粺MQTT
      sysMQTTManager.shutdown();

      // 鍏抽棴绾跨▼姹?      scheduler.shutdown();
      startupExecutor.shutdown();

      started = false;
      log.info("[THIRD_MQTT] MQTT鏈嶅姟鍣ㄥ凡鍏抽棴");

    } catch (Exception e) {
      log.error("[THIRD_MQTT] 鍏抽棴MQTT鏈嶅姟鍣ㄥ紓甯? ", e);
    }
  }
}

