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

package cn.universal.mqtt.protocol.system;

import cn.hutool.core.collection.ConcurrentHashSet;
import cn.hutool.core.util.IdUtil;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.utils.PayloadCodecUtils;
import cn.universal.dm.device.service.impl.IoTProductDeviceService;
import cn.universal.dm.device.service.push.MQTTPushService;
import cn.universal.mqtt.protocol.entity.MQTTProductConfig;
import cn.universal.mqtt.protocol.entity.MQTTUPRequest;
import cn.universal.mqtt.protocol.metrics.MqttMetricsMananer;
import cn.universal.mqtt.protocol.processor.MqttUPProcessorChain;
import cn.universal.mqtt.protocol.third.ThirdMQTTConfigChecker;
import cn.universal.mqtt.protocol.topic.MQTTTopicManager;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Service;

@Slf4j(topic = "mqtt")
@Service("sysMQTTManager")
public class SysMQTTManager
    implements SysMQTTStatusProvider, ApplicationListener<ApplicationReadyEvent>, MQTTPushService {

  /** 浣跨敤鍐呯疆MQTT鐨勯泦鍚?*/
  private final Set<String> convertProductKey = new ConcurrentHashSet<>();

  @Value("${mqtt.cfg.maxInflight:500}")
  private int maxInflight;

  @Autowired private cn.universal.common.util.WebInterfaceReadyChecker webInterfaceReadyChecker;

  @Override
  public void onApplicationEvent(ApplicationReadyEvent event) {
    // 浣跨敤Web鎺ュ彛灏辩华妫€鏌ュ櫒锛岀瓑寰呮墍鏈塁ontroller鍜學ebhook鎺ュ彛瀹屽叏灏辩华
    // 杩欏浜嶦MQX webhook鍥炶皟鐗瑰埆閲嶈
    webInterfaceReadyChecker.executeAfterWebInterfaceReady(
        () -> {
          try {
            log.info("寮€濮嬪欢杩熷垵濮嬪寲SysMQTTManager...");
            initialize();
            log.info("SysMQTTManager鍒濆鍖栧畬鎴?);
          } catch (Exception e) {
            log.error("SysMQTTManager鍒濆鍖栧け璐?, e);
          }
        },
        scheduledExecutor);
  }

  @Autowired private MqttUPProcessorChain processorChain;

  @Autowired private MqttMetricsMananer metricsCollector;

  @Autowired private ThirdMQTTConfigChecker thirdMQTTConfigChecker;

  @Autowired private MQTTTopicManager mqttTopicManager;

  @Autowired private IoTProductDeviceService iotProductDeviceService;

  @Autowired
  @Qualifier("virtualScheduledExecutor")
  private ScheduledExecutorService scheduledExecutor;

  // === 绯荤粺MQTT閰嶇疆 ===
  @Value("${mqtt.cfg.enable:true}")
  private boolean enabled;

  @Value("${mqtt.cfg.host:tcp://localhost:1883}")
  private String host;

  @Value("${mqtt.cfg.client.username:}")
  private String username;

  @Value("${mqtt.cfg.client.password:}")
  private String password;

  @Value("${mqtt.cfg.clientIdPrefix:univ_iot}")
  private String clientIdPrefix;

  @Value("${mqtt.cfg.keepAliveInterval:60}")
  private int keepAliveInterval;

  @Value("${mqtt.cfg.cleanSession:true}")
  private boolean cleanSession;

  @Value("${mqtt.cfg.autoReconnect:true}")
  private boolean autoReconnect;

  @Value("${mqtt.cfg.defaultQos:1}")
  private int defaultQos;

  // === 杩愯鏃剁姸鎬?===
  private MqttAsyncClient systemMqttClient;
  private MQTTProductConfig systemMqttConfig;
  private volatile boolean initialized = false;

  /** 绯荤粺MQTT鍥炶皟澶勭悊鍣?*/
  private class SystemMqttCallbackHandler implements MqttCallback {

    @Override
    public void connectionLost(Throwable cause) {
      log.warn("[MQTT] 杩炴帴涓㈠け: {}", cause.getMessage());
      reconnect();
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
      try {
        MDC.put(IoTConstant.TRACE_ID, IdUtil.objectId());
        // 瑙ｆ瀽浜у搧Key
        String productKey = mqttTopicManager.extractProductKeyFromTopic(topic);
        if (productKey != null) {
          // 鏍规嵁浜у搧閰嶇疆鑾峰彇瑙ｇ爜绫诲瀷骞惰В鐮?payload
          String decoderType = iotProductDeviceService.getProductDecoderType(productKey);
          String payload = PayloadCodecUtils.decode(decoderType, message.getPayload());

          log.info("[MQTT] 鏀跺埌娑堟伅 - 涓婚: {}, decoderType: {}, 娑堟伅: {}", topic, decoderType, payload);
          // 鏋勫缓UP璇锋眰骞跺鐞?          MQTTUPRequest request = buildMqttUPRequest(topic, payload, productKey);
          processorChain.process(request);
          metricsCollector.incrementActiveClientCount();
        } else {
          log.warn("[MQTT] 鏃犳硶浠庝富棰樹腑鎻愬彇浜у搧Key: {}", topic);
        }

      } catch (Exception e) {
        log.error("[MQTT] 娑堟伅澶勭悊寮傚父 - 涓婚: {}, 寮傚父: ", topic, e);
        metricsCollector.incrementErrorCount();
      } finally {
        MDC.clear();
      }
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
      log.info("[MQTT] 娑堟伅鍙戦€佸畬鎴恡opic: {},messageId={}", token.getTopics(), token.getMessageId());
    }
  }

  /** 鍒濆鍖栫郴缁烳QTT */
  public void initialize() {
    // 楠岃瘉閰嶇疆鏄惁姝ｇ‘娉ㄥ叆
    if (host == null || host.isEmpty()) {
      log.warn("[MQTT] 绯荤粺MQTT閰嶇疆鏈纭敞鍏ワ紝浣跨敤榛樿閰嶇疆");
    }
    log.info("[MQTT] 绯荤粺MQTT閰嶇疆 - enabled: {}, host: {}, username: {}", enabled, host, username);
    if (!enabled) {
      log.info("[MQTT] 绯荤粺MQTT宸茬鐢?);
      return;
    }

    try {
      // 鏋勫缓閰嶇疆
      buildSystemMqttConfig();

      // 鍚姩瀹㈡埛绔紙寮傛杩炴帴锛岄€氳繃鍥炶皟澶勭悊鍚庣画鎿嶄綔锛?      initializeSystemMqttClient();

      // 璁剧疆閲嶈繛璋冨害
      setupReconnectScheduler(scheduledExecutor);

      log.info("[MQTT] 绯荤粺MQTT鍒濆鍖栨祦绋嬪惎鍔ㄥ畬鎴愶紙瀹為檯杩炴帴鐘舵€佸緟鍥炶皟纭锛?);

    } catch (Exception e) {
      log.error("[MQTT] 绯荤粺MQTT鍒濆鍖栧け璐? ", e);
    }
  }

  /** 鏋勫缓绯荤粺MQTT閰嶇疆 */
  private void buildSystemMqttConfig() {
    systemMqttConfig =
        MQTTProductConfig.builder()
            .networkUnionId("SYSTEM_MQTT_BROKER")
            .networkName("绯荤粺MQTT Broker")
            .networkType("SYSTEM_MQTT")
            .host(host)
            .username(username.isEmpty() ? null : username)
            .password(password.isEmpty() ? null : password)
            .clientIdPrefix(clientIdPrefix)
            .keepAliveInterval(keepAliveInterval)
            .cleanSession(cleanSession)
            .autoReconnect(autoReconnect)
            .defaultQos(defaultQos)
            .ssl(false)
            .enabled(true)
            .subscribeTopics(parseSystemMqttTopics())
            .createdTime(LocalDateTime.now())
            .updatedTime(LocalDateTime.now())
            .build();
    log.info("[MQTT] 绯荤粺MQTT閰嶇疆鏋勫缓瀹屾垚: {}", host);
  }

  /** 瑙ｆ瀽绯荤粺MQTT璁㈤槄涓婚 */
  private List<MQTTProductConfig.MqttTopicConfig> parseSystemMqttTopics() {
    return mqttTopicManager.getAllSubscriptionTopics().stream()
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

  /** 鍒濆鍖栫郴缁烳QTT瀹㈡埛绔紙寮傛杩炴帴锛屽甫鍥炶皟锛?*/
  private void initializeSystemMqttClient() throws MqttException {
    String clientId = generateSystemClientId();
    systemMqttClient = new MqttAsyncClient(host, clientId, new MemoryPersistence());

    // 璁剧疆鍥炶皟
    systemMqttClient.setCallback(new SystemMqttCallbackHandler());

    // 閰嶇疆杩炴帴閫夐」
    MqttConnectOptions options = buildConnectOptions();

    // 寮傛杩炴帴锛屽苟閫氳繃鍥炶皟澶勭悊杩炴帴缁撴灉锛堝叧閿慨鏀癸級
    systemMqttClient.connect(
        options,
        null,
        new IMqttActionListener() {
          @Override
          public void onSuccess(IMqttToken asyncActionToken) {
            try {
              // 杩炴帴鎴愬姛鍚庢墽琛岃闃?              subscribeSystemTopics();
              initialized = true; // 浠呭湪杩炴帴+璁㈤槄鎴愬姛鍚庢爣璁颁负鍒濆鍖栧畬鎴?              log.info("[MQTT] 绯荤粺MQTT瀹㈡埛绔繛鎺ュ苟璁㈤槄鎴愬姛 - Broker: {}, ClientId: {}", host, clientId);
            } catch (MqttException e) {
              log.error("[MQTT] 杩炴帴鎴愬姛鍚庤闃呬富棰樺け璐?, e);
              initialized = false;
            }
          }

          @Override
          public void onFailure(IMqttToken asyncActionToken, Throwable exception) {
            log.error("[MQTT] 绯荤粺MQTT瀹㈡埛绔繛鎺ュけ璐?- Broker: {}, ClientId: {}", host, clientId, exception);
            initialized = false;
          }
        });
  }

  /** 鐢熸垚绯荤粺瀹㈡埛绔疘D */
  private String generateSystemClientId() {
    String instanceId = System.getProperty("server.port", "8080");
    long timestamp = System.currentTimeMillis();
    return String.format("%s-%s-%d", clientIdPrefix, instanceId, timestamp);
  }

  /** 鏋勫缓杩炴帴閫夐」 */
  private MqttConnectOptions buildConnectOptions() {
    MqttConnectOptions options = new MqttConnectOptions();
    options.setMaxInflight(maxInflight); // 鍙牴鎹疄闄呭苟鍙戦渶姹傝皟鏁?    options.setCleanSession(cleanSession);
    options.setKeepAliveInterval(keepAliveInterval);
    options.setConnectionTimeout(30); // 澧炲姞杩炴帴瓒呮椂鏃堕棿锛堢锛?
    if (username != null && !username.isEmpty()) {
      options.setUserName(username);
    }
    if (password != null && !password.isEmpty()) {
      options.setPassword(password.toCharArray());
    }

    options.setAutomaticReconnect(autoReconnect);
    options.setMaxReconnectDelay(5000);
    return options;
  }

  /** 璁㈤槄绯荤粺涓婚锛堜粎鍦ㄨ繛鎺ユ垚鍔熷悗璋冪敤锛?*/
  private void subscribeSystemTopics() throws MqttException {
    List<MQTTProductConfig.MqttTopicConfig> topicConfigs = systemMqttConfig.getSubscribeTopics();
    if (topicConfigs.isEmpty()) {
      log.warn("[MQTT] 绯荤粺MQTT鏃犺闃呬富棰橀厤缃紝璺宠繃璁㈤槄");
      return;
    }

    String[] topics =
        topicConfigs.stream()
            .map(MQTTProductConfig.MqttTopicConfig::getTopic)
            .toArray(String[]::new);
    int[] qosArray =
        topicConfigs.stream().mapToInt(MQTTProductConfig.MqttTopicConfig::getQos).toArray();

    // 寮傛璁㈤槄锛屾坊鍔犺闃呯粨鏋滃洖璋冿紙鍙€夛紝澧炲己鍙娴嬫€э級
    systemMqttClient.subscribe(
        topics,
        qosArray,
        null,
        new IMqttActionListener() {
          @Override
          public void onSuccess(IMqttToken asyncActionToken) {
            log.info("[MQTT] 璁㈤槄涓婚鎴愬姛锛屼富棰?{} 鎬绘暟: {}", topics, topics.length);
          }

          @Override
          public void onFailure(IMqttToken asyncActionToken, Throwable exception) {
            log.info("[MQTT] 璁㈤槄涓婚澶辫触: {}", topics, exception);
          }
        });
  }

  /** 璁剧疆閲嶈繛璋冨害鍣?*/
  private void setupReconnectScheduler(ScheduledExecutorService scheduler) {
    scheduler.scheduleWithFixedDelay(
        () -> {
          try {
            if (!initialized || (systemMqttClient != null && !systemMqttClient.isConnected())) {
              // initialized鍜岀姸鎬佷笉涓€鑷达紝鏈夊亣姝婚闄╋紝鐩存帴鏂紑
              systemMqttClient.disconnect();
              log.warn("[MQTT] 妫€娴嬪埌杩炴帴鏂紑锛屽皾璇曢噸杩?..");
              reconnect();
            }
          } catch (Exception e) {
            log.error("[MQTT] 鍋ュ悍妫€鏌ュ紓甯? ", e);
            reconnect();
          }
        },
        30,
        30,
        TimeUnit.SECONDS);
  }

  /** 閲嶆柊杩炴帴锛堝甫鍥炶皟鐨勫紓姝ラ噸杩烇級 */
  private void reconnect() {
    try {
      log.info("SysMQTT寮€濮嬭繘鍏ラ噸杩?);
      if (systemMqttClient == null) {
        log.warn("[MQTT] 瀹㈡埛绔湭鍒濆鍖栵紝璺宠繃閲嶈繛");
        return;
      }

      if (systemMqttClient.isConnected()) {
        log.debug("[MQTT] 瀹㈡埛绔凡杩炴帴锛屾棤闇€閲嶈繛");
        return;
      }

      MqttConnectOptions options = buildConnectOptions();
      // 寮傛閲嶈繛锛岃繛鎺ユ垚鍔熷悗閲嶆柊璁㈤槄
      systemMqttClient.connect(
          options,
          null,
          new IMqttActionListener() {
            @Override
            public void onSuccess(IMqttToken asyncActionToken) {
              try {
                subscribeSystemTopics(); // 閲嶈繛鎴愬姛鍚庨噸鏂拌闃?                log.info("[MQTT] 閲嶈繛鎴愬姛");
                initialized = true;
              } catch (MqttException e) {
                log.error("[MQTT] 閲嶈繛鎴愬姛鍚庤闃呭け璐?, e);
                initialized = false;
              }
            }

            @Override
            public void onFailure(IMqttToken asyncActionToken, Throwable exception) {
              log.error("[MQTT] 閲嶈繛澶辫触", exception);
              initialized = false;
            }
          });
    } catch (Exception e) {
      log.error("[MQTT] 閲嶈繛鎿嶄綔瑙﹀彂寮傚父", e);
    }
  }

  /** 鍙戝竷娑堟伅锛堟坊鍔犺繛鎺ョ姸鎬佹鏌ワ級 */
  @Override
  public boolean publishMessage(String topic, byte[] payload, int qos, boolean retained) {
    try {
      if (systemMqttClient == null || !systemMqttClient.isConnected()) {
        log.warn("[MQTT] 绯荤粺MQTT鏈繛鎺ワ紝鏃犳硶鍙戝竷娑堟伅锛堜富棰? {}锛?, topic);
        return false;
      }

      MqttMessage mqttMessage = new MqttMessage();
      mqttMessage.setPayload(payload);
      mqttMessage.setQos(qos);
      mqttMessage.setRetained(retained);

      // 寮傛鍙戝竷锛屾坊鍔犲彂甯冪粨鏋滃洖璋冿紙鍙€夛級
      systemMqttClient.publish(
          topic,
          mqttMessage,
          null,
          new IMqttActionListener() {
            @Override
            public void onSuccess(IMqttToken asyncActionToken) {
              log.info("[MQTT] 娑堟伅鍙戝竷鎴愬姛 - 涓婚={},qos={},retained={}", topic, qos, retained);
              metricsCollector.incrementPublishMessageCount();
            }

            @Override
            public void onFailure(IMqttToken asyncActionToken, Throwable exception) {
              log.error("[MQTT] 娑堟伅鍙戝竷澶辫触 - 涓婚: {}", topic, exception);
              metricsCollector.incrementErrorCount();
            }
          });

      return true;

    } catch (Exception e) {
      log.error("[MQTT] 娑堟伅鍙戝竷澶辫触 - 涓婚: {}", topic, e);
      metricsCollector.incrementErrorCount();
      return false;
    }
  }

  /** 妫€鏌ヤ骇鍝佹槸鍚﹁绯荤粺MQTT瑕嗙洊 */
  public boolean isProductCovered(String productKey) {
    return isUseSysMQTT(productKey);
  }

  /** 鑾峰彇杩炴帴鐘舵€?*/
  public boolean isConnected() {
    return systemMqttClient != null && systemMqttClient.isConnected();
  }

  /** 鑾峰彇閰嶇疆 */
  public MQTTProductConfig getConfig() {
    return systemMqttConfig;
  }

  /** 鏄惁鍚敤 */
  public boolean isEnabled() {
    return enabled;
  }

  /** 鍏抽棴绯荤粺MQTT */
  public void shutdown() {
    if (systemMqttClient != null) {
      try {
        if (systemMqttClient.isConnected()) {
          // 寮傛鏂紑杩炴帴锛屽甫鍥炶皟
          systemMqttClient.disconnect(
              null,
              new IMqttActionListener() {
                @Override
                public void onSuccess(IMqttToken asyncActionToken) {
                  try {
                    systemMqttClient.close();
                    log.info("[MQTT] 绯荤粺MQTT瀹㈡埛绔凡鍏抽棴");
                  } catch (MqttException e) {
                    log.error("[MQTT] 鍏抽棴瀹㈡埛绔け璐?, e);
                  }
                }

                @Override
                public void onFailure(IMqttToken asyncActionToken, Throwable exception) {
                  log.error("[MQTT] 鏂紑杩炴帴澶辫触", exception);
                }
              });
        } else {
          systemMqttClient.close();
          log.info("[MQTT] 绯荤粺MQTT瀹㈡埛绔凡鍏抽棴");
        }
      } catch (Exception e) {
        log.error("[MQTT] 鍏抽棴绯荤粺MQTT瀹㈡埛绔紓甯? ", e);
      }
    }
  }

  /** 鏋勫缓MQTT UP璇锋眰 */
  private MQTTUPRequest buildMqttUPRequest(String topic, String payload, String productKey) {
    MQTTUPRequest request =
        MQTTUPRequest.builder()
            .upTopic(topic)
            .productKey(productKey)
            .messageId(IdUtil.simpleUUID())
            .isSysMQTTBroker(true)
            .deviceId(mqttTopicManager.extractDeviceIdFromTopic(topic))
            .build();
    request.setPayload(payload);
    convertProductKey.add(productKey);
    return request;
  }

  @Override
  public boolean isUseSysMQTT(String productKey) {
    if (productKey == null) {
      return false;
    }
    return convertProductKey.contains(productKey);
  }
}

