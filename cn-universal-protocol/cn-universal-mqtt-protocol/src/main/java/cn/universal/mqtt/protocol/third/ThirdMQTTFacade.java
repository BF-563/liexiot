/// *
// *
// * Copyright (c) 2025, LiexIoT. All Rights Reserved.
// *
// * @Description: 鏈枃浠剁敱 gitee.com/LiexIoT 寮€鍙戝苟鎷ユ湁鐗堟潈锛屾湭缁忔巿鏉冧弗绂佹搮鑷晢鐢ㄣ€佸鍒舵垨浼犳挱銆?// * @Author: gitee.com/LiexIoT
// * @Email: wo8335224@gmail.com
// * @Wechat: outlookFil
// *
// *
// */
//
// package cn.universal.protocol.mqtt.v2.third;
//
// import entity.cn.universal.protocol.mqtt.MQTTProductConfig;
// import entity.cn.universal.protocol.mqtt.MQTTPublishMessage;
// import metrics.cn.universal.protocol.mqtt.MqttMetricsSnapshot;
// import java.util.Map;
// import lombok.extern.slf4j.Slf4j;
//
/// **
// * MQTT 涓绘湇鍔＄被
// * <p>
// * 鎻愪緵MQTT娑堟伅鏈嶅姟鑳藉姏 绠＄悊MQTT鏈嶅姟鍣ㄣ€佸鐞嗗櫒閾俱€佹寚鏍囨敹闆嗙瓑鏍稿績鍔熻兘
// *
// * @Author gitee.com/LiexIoT
// * @version 3.0
// * @since 2025/1/20
// */
// @Slf4j(topic = "mqtt")
// public class ThirdMQTTFacade {
//
//
//  // 鏈嶅姟鐘舵€?//  private volatile boolean initialized = false;
//  private volatile boolean running = false;
//
//
//  public String name() {
//    return "MQTT";
//  }
//
//  public String version() {
//    return "3.0.0";
//  }
//
//  public String description() {
//    return "MQTT娑堟伅鏈嶅姟锛屾敮鎸丮QTT鍗忚鐨勮澶囨帴鍏ュ拰娑堟伅澶勭悊";
//  }
//
//  public boolean isEnabled() {
//    return true;
//  }
//
//  public boolean isRunning() {
//    return running;
//  }
//
//  /**
//   * 鍒濆鍖栨湇鍔?//   */
//  public synchronized boolean initialize() {
//    if (initialized) {
//      log.warn("[THIRD_MQTT] 鏈嶅姟宸插垵濮嬪寲锛屾棤闇€閲嶅鍒濆鍖?);
//      return true;
//    }
//
//    try {
//      log.info("[THIRD_MQTT] 寮€濮嬪垵濮嬪寲MQTT鏈嶅姟...");
//
//      // 1. 妫€鏌ヤ緷璧栫粍浠?//      if (!checkDependencies()) {
//        log.error("[THIRD_MQTT] 渚濊禆缁勪欢妫€鏌ュけ璐?);
//        return false;
//      }
//
//      // 2. 鏈嶅姟鍣ㄧ鐞嗗櫒浼氬湪PostConstruct涓嚜鍔ㄥ垵濮嬪寲
//      // 鏃犻渶鎵嬪姩鍚姩锛岀瓑寰呭垵濮嬪寲瀹屾垚鍗冲彲
//
//      // 3. 楠岃瘉澶勭悊鍣ㄩ摼
//      if (!validateProcessorChain()) {
//        log.error("[THIRD_MQTT] 澶勭悊鍣ㄩ摼楠岃瘉澶辫触");
//        return false;
//      }
//
//      initialized = true;
//      running = true;
//
//      // 4. 杈撳嚭鍒濆鍖栦俊鎭?//      logInitializationInfo();
//
//      log.info("[THIRD_MQTT] MQTT鏈嶅姟鍒濆鍖栨垚鍔?);
//      return true;
//
//    } catch (Exception e) {
//      log.error("[THIRD_MQTT] MQTT鏈嶅姟鍒濆鍖栧け璐? ", e);
//      return false;
//    }
//  }
//
//  /**
//   * 鍚姩鏈嶅姟
//   */
//  public synchronized boolean start() {
//    if (!initialized) {
//      return initialize();
//    }
//
//    if (running) {
//      log.warn("[THIRD_MQTT] 鏈嶅姟宸插湪杩愯涓?);
//      return true;
//    }
//
//    try {
//      log.info("[THIRD_MQTT] 鍚姩MQTT鏈嶅姟...");
//
//      // 閲嶆柊鍔犺浇鍜屽惎鍔ㄦ墍鏈夊鎴风
//      serverManager.loadAndStartAllClients();
//      running = true;
//      log.info("[THIRD_MQTT] MQTT鏈嶅姟鍚姩鎴愬姛");
//      return true;
//
//    } catch (Exception e) {
//      log.error("[THIRD_MQTT] MQTT鏈嶅姟鍚姩寮傚父: ", e);
//      return false;
//    }
//  }
//
//  /**
//   * 鍋滄鏈嶅姟
//   */
//  public synchronized boolean stop() {
//    if (!running) {
//      log.warn("[THIRD_MQTT] 鏈嶅姟鏈湪杩愯涓?);
//      return true;
//    }
//
//    try {
//      log.info("[THIRD_MQTT] 鍋滄MQTT鏈嶅姟...");
//
//      // 璋冪敤destroy鏂规硶鏉ュ仠姝㈡墍鏈夊鎴风
//      serverManager.destroy();
//      running = false;
//      log.info("[THIRD_MQTT] MQTT鏈嶅姟鍋滄鎴愬姛");
//      return true;
//
//    } catch (Exception e) {
//      log.error("[THIRD_MQTT] MQTT鏈嶅姟鍋滄寮傚父: ", e);
//      return false;
//    }
//  }
//
//  /**
//   * 閲嶅惎鏈嶅姟
//   */
//  public boolean restart() {
//    log.info("[THIRD_MQTT] 閲嶅惎MQTT鏈嶅姟...");
//    return stop() && start();
//  }
//
//  /**
//   * 涓诲姩鍙戦€佹秷鎭?//   */
//  public boolean sendMessage(String productKey, String deviceId, String topic, String payload) {
//    return sendMessage(productKey, deviceId, topic, payload, 1, false);
//  }
//
//  /**
//   * 涓诲姩鍙戦€佹秷鎭紙瀹屾暣鍙傛暟锛?//   */
//  public boolean sendMessage(String productKey, String deviceId, String topic, String payload,
//      int qos, boolean retained) {
//    try {
//      if (!running) {
//        log.warn("[THIRD_MQTT] 鏈嶅姟鏈繍琛岋紝鏃犳硶鍙戦€佹秷鎭?);
//        return false;
//      }
//
//      // 鏋勫缓鍙戝竷娑堟伅
//      MQTTPublishMessage message = MQTTPublishMessage.builder().topic(topic)
//          .content(payload).qos(qos).retained(retained).productKey(productKey)
//          .deviceId(deviceId).messageType("API_SEND").build();
//
//      // 鍙戦€佹秷鎭?//      boolean success = serverManager.publishMessage(productKey, message);
//
//      if (success) {
//        log.debug("[THIRD_MQTT] API鍙戦€佹秷鎭垚鍔?- 浜у搧: {}, 璁惧: {}, 涓婚: {}", productKey,
//            deviceId, topic);
//      } else {
//        log.warn("[THIRD_MQTT] API鍙戦€佹秷鎭け璐?- 浜у搧: {}, 璁惧: {}, 涓婚: {}", productKey,
//            deviceId, topic);
//      }
//
//      return success;
//
//    } catch (Exception e) {
//      log.error("[THIRD_MQTT] API鍙戦€佹秷鎭紓甯?- 浜у搧: {}, 璁惧: {}, 涓婚: {}, 寮傚父: ", productKey,
//          deviceId, topic, e);
//      return false;
//    }
//  }
//
//  /**
//   * 娣诲姞浜у搧閰嶇疆
//   */
//  public boolean addProductConfig(MQTTProductConfig config) {
//    try {
//      // 閲嶆瀯鍚庨€氳繃閲嶆柊鍔犺浇閰嶇疆鏉ユ坊鍔犱骇鍝?//      serverManager.reloadAllConfigs();
//      log.info("[THIRD_MQTT] 娣诲姞浜у搧閰嶇疆鎴愬姛: {}", config.getProductKey());
//      return true;
//    } catch (Exception e) {
//      log.error("[THIRD_MQTT] 娣诲姞浜у搧閰嶇疆寮傚父: ", e);
//      return false;
//    }
//  }
//
//  /**
//   * 绉婚櫎浜у搧閰嶇疆
//   */
//  public boolean removeProductConfig(String productKey) {
//    try {
//      // 鍋滄鎸囧畾浜у搧鐨勫鎴风
//      boolean success = serverManager.stopMqttClient(productKey);
//      if (success) {
//        log.info("[THIRD_MQTT] 绉婚櫎浜у搧閰嶇疆鎴愬姛: {}", productKey);
//      } else {
//        log.warn("[THIRD_MQTT] 绉婚櫎浜у搧閰嶇疆澶辫触: {}", productKey);
//      }
//      return success;
//    } catch (Exception e) {
//      log.error("[THIRD_MQTT] 绉婚櫎浜у搧閰嶇疆寮傚父: ", e);
//      return false;
//    }
//  }
//
//  /**
//   * 閲嶆柊鍔犺浇閰嶇疆
//   */
//  public boolean reloadConfigs() {
//    try {
//      log.info("[THIRD_MQTT] 閲嶆柊鍔犺浇閰嶇疆...");
//
//      // 浣跨敤鏂扮殑閰嶇疆鏈嶅姟閲嶆柊鍔犺浇閰嶇疆
//      serverManager.reloadAllConfigs();
//
//      Map<String, MQTTProductConfig> configs = configService.loadAllConfigs();
//      log.info("[THIRD_MQTT] 閰嶇疆閲嶆柊鍔犺浇瀹屾垚锛岄厤缃暟: {}", configs.size());
//      return true;
//
//    } catch (Exception e) {
//      log.error("[THIRD_MQTT] 閲嶆柊鍔犺浇閰嶇疆澶辫触: ", e);
//      return false;
//    }
//  }
//
//  /**
//   * 鑾峰彇鏈嶅姟鐘舵€?//   */
//  public Map<String, Object> getStatus() {
//    Map<String, Object> status = new java.util.HashMap<>();
//
//    status.put("serviceName", name());
//    status.put("version", version());
//    status.put("initialized", initialized);
//    status.put("running", running);
//    status.put("serverManagerStarted", isServerManagerStarted());
//    status.put("processorCount", processorChain.getProcessorCount());
//    status.put("enabledProcessorCount", processorChain.getEnabledProcessorCount());
//
//    return status;
//  }
//
//  /**
//   * 妫€鏌ユ湇鍔″櫒绠＄悊鍣ㄦ槸鍚﹀惎鍔?//   */
//  private boolean isServerManagerStarted() {
//    try {
//      // 閫氳繃妫€鏌ユ椿璺冭繛鎺ユ暟鏉ュ垽鏂槸鍚﹀惎鍔?//      int activeCount = serverManager.getActiveConnectionCount();
//      return activeCount >= 0; // 濡傛灉鑳借幏鍙栧埌杩炴帴鏁帮紝璇存槑宸插惎鍔?//    } catch (Exception e) {
//      return false;
//    }
//  }
//
//  /**
//   * 鑾峰彇鎸囨爣蹇収
//   */
//  public MqttMetricsSnapshot getMetricsSnapshot() {
//    return metricsCollector.getSnapshot();
//  }
//
//  /**
//   * 鑾峰彇璇︾粏缁熻淇℃伅
//   */
//  public String getDetailedStatistics() {
//    StringBuilder stats = new StringBuilder();
//
//    // 鏈嶅姟鍩虹淇℃伅
//    stats.append("=== MQTT 鏈嶅姟淇℃伅 ===\n");
//    stats.append("鏈嶅姟鍚嶇О: ").append(name()).append("\n");
//    stats.append("鐗堟湰: ").append(version()).append("\n");
//    stats.append("鎻忚堪: ").append(description()).append("\n");
//    stats.append("鍒濆鍖栫姸鎬? ").append(initialized ? "宸插垵濮嬪寲" : "鏈垵濮嬪寲").append("\n");
//    stats.append("杩愯鐘舵€? ").append(running ? "杩愯涓? : "宸插仠姝?).append("\n");
//
//    // 澶勭悊鍣ㄩ摼淇℃伅
//    stats.append("\n").append(processorChain.getStatistics()).append("\n");
//
//    // 鏈嶅姟鍣ㄧ鐞嗗櫒淇℃伅
//    stats.append(serverManager.getStatistics()).append("\n");
//
//    // 鎸囨爣淇℃伅
//    stats.append(metricsCollector.getDetailedStatistics());
//
//    return stats.toString();
//  }
//
//  /**
//   * 閲嶇疆鎸囨爣
//   */
//  public void resetMetrics() {
//    metricsCollector.reset();
//    log.info("[THIRD_MQTT] 鎸囨爣宸查噸缃?);
//  }
//
//  /**
//   * 妫€鏌ヤ緷璧栫粍浠?//   */
//  private boolean checkDependencies() {
//    try {
//      // 妫€鏌ユ牳蹇冪粍浠舵槸鍚﹀瓨鍦?//      if (serverManager == null) {
//        log.error("[THIRD_MQTT] MqttServerManager鏈敞鍏?);
//        return false;
//      }
//
//      if (processorChain == null) {
//        log.error("[THIRD_MQTT] MqttProcessorChain鏈敞鍏?);
//        return false;
//      }
//
//      if (metricsCollector == null) {
//        log.error("[THIRD_MQTT] MqttMetricsCollector鏈敞鍏?);
//        return false;
//      }
//
//      if (configService == null) {
//        log.error("[THIRD_MQTT] MqttConfigService鏈敞鍏?);
//        return false;
//      }
//
//      log.debug("[THIRD_MQTT] 渚濊禆缁勪欢妫€鏌ラ€氳繃");
//      return true;
//
//    } catch (Exception e) {
//      log.error("[THIRD_MQTT] 渚濊禆缁勪欢妫€鏌ュ紓甯? ", e);
//      return false;
//    }
//  }
//
//  /**
//   * 楠岃瘉澶勭悊鍣ㄩ摼
//   */
//  private boolean validateProcessorChain() {
//    try {
//      int processorCount = processorChain.getProcessorCount();
//      if (processorCount == 0) {
//        log.warn("[THIRD_MQTT] 澶勭悊鍣ㄩ摼涓病鏈夊鐞嗗櫒");
//        return false;
//      }
//
//      long enabledCount = processorChain.getEnabledProcessorCount();
//      if (enabledCount == 0) {
//        log.warn("[THIRD_MQTT] 澶勭悊鍣ㄩ摼涓病鏈夊惎鐢ㄧ殑澶勭悊鍣?);
//        return false;
//      }
//
//      if (!processorChain.isHealthy()) {
//        log.warn("[THIRD_MQTT] 澶勭悊鍣ㄩ摼鍋ュ悍妫€鏌ュけ璐?);
//        return false;
//      }
//
//      log.debug("[THIRD_MQTT] 澶勭悊鍣ㄩ摼楠岃瘉閫氳繃锛屾€诲鐞嗗櫒: {}, 鍚敤澶勭悊鍣? {}", processorCount,
//          enabledCount);
//      return true;
//
//    } catch (Exception e) {
//      log.error("[THIRD_MQTT] 澶勭悊鍣ㄩ摼楠岃瘉寮傚父: ", e);
//      return false;
//    }
//  }
//
//  /**
//   * 杈撳嚭鍒濆鍖栦俊鎭?//   */
//  private void logInitializationInfo() {
//    log.info("[THIRD_MQTT] ==========================================");
//    log.info("[THIRD_MQTT] MQTT 鏈嶅姟鍒濆鍖栦俊鎭?);
//    log.info("[THIRD_MQTT] 鏈嶅姟鍚嶇О: {}", name());
//    log.info("[THIRD_MQTT] 鐗堟湰: {}", version());
//    log.info("[THIRD_MQTT] 鎻忚堪: {}", description());
//    log.info("[THIRD_MQTT] 澶勭悊鍣ㄦ暟閲? {}", processorChain.getProcessorCount());
//    log.info("[THIRD_MQTT] 鍚敤澶勭悊鍣? {}", processorChain.getEnabledProcessorCount());
//    log.info("[THIRD_MQTT] 澶勭悊鍣ㄥ垪琛? {}", processorChain.getProcessorNames());
//    log.info("[THIRD_MQTT] 閰嶇疆浜у搧鏁? {}", configService.getTotalEnabledProductCount());
//    log.info("[THIRD_MQTT] ==========================================");
//  }
//
//  /**
//   * 鍋ュ悍妫€鏌?//   */
//  public boolean healthCheck() {
//    try {
//      // 妫€鏌ユ湇鍔＄姸鎬?//      if (!initialized || !running) {
//        return false;
//      }
//
//      // 妫€鏌ユ湇鍔″櫒绠＄悊鍣?//      if (!isServerManagerStarted()) {
//        return false;
//      }
//
//      // 妫€鏌ュ鐞嗗櫒閾?//      if (!processorChain.isHealthy()) {
//        return false;
//      }
//
//      // 妫€鏌ユ寚鏍囩姸鎬?//      MqttMetricsSnapshot snapshot = metricsCollector.getSnapshot();
//      if (snapshot.getHealthStatus() == MqttMetricsSnapshot.HealthStatus.CRITICAL) {
//        return false;
//      }
//
//      return true;
//
//    } catch (Exception e) {
//      log.error("[THIRD_MQTT] 鍋ュ悍妫€鏌ュ紓甯? ", e);
//      return false;
//    }
//  }
// }

