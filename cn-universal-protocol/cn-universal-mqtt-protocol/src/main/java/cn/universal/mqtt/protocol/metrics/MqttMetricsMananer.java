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

package cn.universal.mqtt.protocol.metrics;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * MQTT鎸囨爣鏀堕泦鍣? *
 * <p>鏀堕泦MQTT妯″潡鐨勫悇绉嶇粺璁℃寚鏍?鏀寔澶氱淮搴︾粺璁★細杩炴帴銆佹秷鎭€佷骇鍝併€佷富棰樸€佽澶囩瓑
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/20
 */
@Slf4j(topic = "mqtt")
@Component
public class MqttMetricsMananer {

  // 鍩虹璁℃暟鍣?  private final AtomicLong totalMessageCount = new AtomicLong(0);
  private final AtomicLong subscribeMessageCount = new AtomicLong(0);
  private final AtomicLong publishMessageCount = new AtomicLong(0);
  private final AtomicLong successfulProcessingCount = new AtomicLong(0);
  private final AtomicLong failedProcessingCount = new AtomicLong(0);
  private final AtomicLong skippedProcessingCount = new AtomicLong(0);
  private final AtomicLong errorCount = new AtomicLong(0);

  // QoS璁℃暟鍣?  private final AtomicLong qos0MessageCount = new AtomicLong(0);
  private final AtomicLong qos1MessageCount = new AtomicLong(0);
  private final AtomicLong qos2MessageCount = new AtomicLong(0);
  private final AtomicLong retainedMessageCount = new AtomicLong(0);
  private final AtomicLong duplicateMessageCount = new AtomicLong(0);

  // 澶勭悊鏃堕棿璁℃暟鍣?  private final AtomicLong fastProcessingCount = new AtomicLong(0);
  private final AtomicLong normalProcessingCount = new AtomicLong(0);
  private final AtomicLong slowProcessingCount = new AtomicLong(0);

  // 杩炴帴鎸囨爣
  private final AtomicLong activeClientCount = new AtomicLong(0);
  private final AtomicLong totalConnectionCount = new AtomicLong(0);
  private final AtomicLong disconnectionCount = new AtomicLong(0);

  // 浜у搧绾ф寚鏍?  private final Map<String, AtomicLong> productMessageCounts = new ConcurrentHashMap<>();
  private final Map<String, AtomicLong> productDeviceCounts = new ConcurrentHashMap<>();

  // 璁惧绾ф寚鏍?  private final Map<String, AtomicLong> deviceMessageCounts = new ConcurrentHashMap<>();
  private final Map<String, Long> deviceLastActiveTime = new ConcurrentHashMap<>();
  private final Map<String, Boolean> deviceOnlineStatus = new ConcurrentHashMap<>();

  // 涓婚绾ф寚鏍?  private final Map<String, AtomicLong> topicMessageCounts = new ConcurrentHashMap<>();
  private final Map<String, AtomicLong> topicTypeCounts = new ConcurrentHashMap<>();
  private final Map<Integer, AtomicLong> topicLevelCounts = new ConcurrentHashMap<>();

  // 娑堟伅澶у皬鍒嗗竷
  private final Map<String, AtomicLong> messageSizeDistribution = new ConcurrentHashMap<>();

  // 澶勭悊鏃堕棿鍒嗗竷
  private final AtomicLong totalProcessingTime = new AtomicLong(0);
  private final AtomicLong minProcessingTime = new AtomicLong(Long.MAX_VALUE);
  private final AtomicLong maxProcessingTime = new AtomicLong(0);

  // 閿欒绫诲瀷缁熻
  private final Map<String, AtomicLong> errorTypeCounts = new ConcurrentHashMap<>();

  /** 鍩虹娑堟伅璁℃暟 */
  public void incrementMessageCount() {
    totalMessageCount.incrementAndGet();
  }

  public void incrementSubscribeMessageCount() {
    subscribeMessageCount.incrementAndGet();
  }

  public void incrementPublishMessageCount() {
    publishMessageCount.incrementAndGet();
  }

  public void incrementSuccessfulProcessingCount() {
    successfulProcessingCount.incrementAndGet();
  }

  public void incrementFailedProcessingCount() {
    failedProcessingCount.incrementAndGet();
  }

  public void incrementSkippedProcessingCount() {
    skippedProcessingCount.incrementAndGet();
  }

  public void incrementErrorCount() {
    errorCount.incrementAndGet();
  }

  /** QoS璁℃暟 */
  public void recordQosDistribution(int qos) {
    switch (qos) {
      case 0:
        qos0MessageCount.incrementAndGet();
        break;
      case 1:
        qos1MessageCount.incrementAndGet();
        break;
      case 2:
        qos2MessageCount.incrementAndGet();
        break;
    }
  }

  public void incrementQos0MessageCount() {
    qos0MessageCount.incrementAndGet();
  }

  public void incrementQos1MessageCount() {
    qos1MessageCount.incrementAndGet();
  }

  public void incrementQos2MessageCount() {
    qos2MessageCount.incrementAndGet();
  }

  public void incrementRetainedMessageCount() {
    retainedMessageCount.incrementAndGet();
  }

  public void incrementDuplicateMessageCount() {
    duplicateMessageCount.incrementAndGet();
  }

  /** 澶勭悊鏃堕棿缁熻 */
  public void recordProcessingTime(long processingTime) {
    totalProcessingTime.addAndGet(processingTime);

    // 鏇存柊鏈€灏忓€?    minProcessingTime.updateAndGet(current -> Math.min(current, processingTime));

    // 鏇存柊鏈€澶у€?    maxProcessingTime.updateAndGet(current -> Math.max(current, processingTime));
  }

  public void incrementFastProcessingCount() {
    fastProcessingCount.incrementAndGet();
  }

  public void incrementNormalProcessingCount() {
    normalProcessingCount.incrementAndGet();
  }

  public void incrementSlowProcessingCount() {
    slowProcessingCount.incrementAndGet();
  }

  /** 杩炴帴鎸囨爣 */
  public void incrementActiveClientCount() {
    activeClientCount.incrementAndGet();
  }

  public void decrementActiveClientCount() {
    activeClientCount.decrementAndGet();
  }

  public void incrementTotalConnectionCount() {
    totalConnectionCount.incrementAndGet();
  }

  public void incrementDisconnectionCount() {
    disconnectionCount.incrementAndGet();
  }

  /** 浜у搧绾ф寚鏍?*/
  public void incrementProductMessageCount(String productKey) {
    productMessageCounts.computeIfAbsent(productKey, k -> new AtomicLong(0)).incrementAndGet();
  }

  public void recordActiveDevice(String productKey, String deviceId) {
    productDeviceCounts.computeIfAbsent(productKey, k -> new AtomicLong(0)).incrementAndGet();
  }

  /** 璁惧绾ф寚鏍?*/
  public void incrementDeviceMessageCount(String productKey, String deviceId) {
    String deviceKey = productKey + ":" + deviceId;
    deviceMessageCounts.computeIfAbsent(deviceKey, k -> new AtomicLong(0)).incrementAndGet();
  }

  public void recordDeviceActivity(String productKey, String deviceId) {
    String deviceKey = productKey + ":" + deviceId;
    deviceLastActiveTime.put(deviceKey, System.currentTimeMillis());
  }

  public void updateDeviceOnlineStatus(String productKey, String deviceId, boolean online) {
    String deviceKey = productKey + ":" + deviceId;
    deviceOnlineStatus.put(deviceKey, online);

    if (online) {
      recordDeviceActivity(productKey, deviceId);
    }
  }

  /** 涓婚绾ф寚鏍?*/
  public void incrementTopicMessageCount(String topic) {
    topicMessageCounts.computeIfAbsent(topic, k -> new AtomicLong(0)).incrementAndGet();
  }

  public void incrementTopicTypeCount(String topicType) {
    topicTypeCounts.computeIfAbsent(topicType, k -> new AtomicLong(0)).incrementAndGet();
  }

  public void recordTopicLevelDistribution(int level) {
    topicLevelCounts.computeIfAbsent(level, k -> new AtomicLong(0)).incrementAndGet();
  }

  /** 娑堟伅澶у皬缁熻 */
  public void recordMessageSize(int size) {
    String sizeRange = getSizeRange(size);
    messageSizeDistribution.computeIfAbsent(sizeRange, k -> new AtomicLong(0)).incrementAndGet();
  }

  private String getSizeRange(int size) {
    if (size <= 100) {
      return "0-100";
    } else if (size <= 500) {
      return "101-500";
    } else if (size <= 1024) {
      return "501-1K";
    } else if (size <= 5120) {
      return "1K-5K";
    } else if (size <= 10240) {
      return "5K-10K";
    } else {
      return "10K+";
    }
  }

  /** 閿欒缁熻 */
  public void recordError(String errorType, String errorMessage) {
    errorTypeCounts.computeIfAbsent(errorType, k -> new AtomicLong(0)).incrementAndGet();
  }

  /** 鑾峰彇鎸囨爣蹇収 */
  public MqttMetricsSnapshot getSnapshot() {
    return MqttMetricsSnapshot.builder()
        .totalMessageCount(totalMessageCount.get())
        .subscribeMessageCount(subscribeMessageCount.get())
        .publishMessageCount(publishMessageCount.get())
        .successfulProcessingCount(successfulProcessingCount.get())
        .failedProcessingCount(failedProcessingCount.get())
        .skippedProcessingCount(skippedProcessingCount.get())
        .errorCount(errorCount.get())
        .qos0MessageCount(qos0MessageCount.get())
        .qos1MessageCount(qos1MessageCount.get())
        .qos2MessageCount(qos2MessageCount.get())
        .retainedMessageCount(retainedMessageCount.get())
        .duplicateMessageCount(duplicateMessageCount.get())
        .fastProcessingCount(fastProcessingCount.get())
        .normalProcessingCount(normalProcessingCount.get())
        .slowProcessingCount(slowProcessingCount.get())
        .activeClientCount(activeClientCount.get())
        .totalConnectionCount(totalConnectionCount.get())
        .disconnectionCount(disconnectionCount.get())
        .averageProcessingTime(calculateAverageProcessingTime())
        .minProcessingTime(minProcessingTime.get() == Long.MAX_VALUE ? 0 : minProcessingTime.get())
        .maxProcessingTime(maxProcessingTime.get())
        .build();
  }

  private double calculateAverageProcessingTime() {
    long totalMessages = successfulProcessingCount.get() + failedProcessingCount.get();
    if (totalMessages == 0) {
      return 0.0;
    }
    return (double) totalProcessingTime.get() / totalMessages;
  }

  /** 閲嶇疆鎵€鏈夋寚鏍?*/
  public void reset() {
    totalMessageCount.set(0);
    subscribeMessageCount.set(0);
    publishMessageCount.set(0);
    successfulProcessingCount.set(0);
    failedProcessingCount.set(0);
    skippedProcessingCount.set(0);
    errorCount.set(0);

    qos0MessageCount.set(0);
    qos1MessageCount.set(0);
    qos2MessageCount.set(0);
    retainedMessageCount.set(0);
    duplicateMessageCount.set(0);

    fastProcessingCount.set(0);
    normalProcessingCount.set(0);
    slowProcessingCount.set(0);

    activeClientCount.set(0);
    totalConnectionCount.set(0);
    disconnectionCount.set(0);

    totalProcessingTime.set(0);
    minProcessingTime.set(Long.MAX_VALUE);
    maxProcessingTime.set(0);

    productMessageCounts.clear();
    productDeviceCounts.clear();
    deviceMessageCounts.clear();
    deviceLastActiveTime.clear();
    deviceOnlineStatus.clear();
    topicMessageCounts.clear();
    topicTypeCounts.clear();
    topicLevelCounts.clear();
    messageSizeDistribution.clear();
    errorTypeCounts.clear();

    log.info("MQTT鎸囨爣宸查噸缃?);
  }

  /** 鑾峰彇璇︾粏缁熻淇℃伅 */
  public String getDetailedStatistics() {
    StringBuilder stats = new StringBuilder();
    stats.append("=== MQTT 鎸囨爣缁熻 ===\n");

    // 鍩虹缁熻
    stats.append("鍩虹缁熻:\n");
    stats.append("  鎬绘秷鎭暟: ").append(totalMessageCount.get()).append("\n");
    stats.append("  璁㈤槄娑堟伅鏁? ").append(subscribeMessageCount.get()).append("\n");
    stats.append("  鍙戝竷娑堟伅鏁? ").append(publishMessageCount.get()).append("\n");
    stats.append("  澶勭悊鎴愬姛鏁? ").append(successfulProcessingCount.get()).append("\n");
    stats.append("  澶勭悊澶辫触鏁? ").append(failedProcessingCount.get()).append("\n");
    stats.append("  璺宠繃澶勭悊鏁? ").append(skippedProcessingCount.get()).append("\n");
    stats.append("  閿欒鏁? ").append(errorCount.get()).append("\n");

    // QoS缁熻
    stats.append("QoS缁熻:\n");
    stats.append("  QoS 0: ").append(qos0MessageCount.get()).append("\n");
    stats.append("  QoS 1: ").append(qos1MessageCount.get()).append("\n");
    stats.append("  QoS 2: ").append(qos2MessageCount.get()).append("\n");
    stats.append("  淇濈暀娑堟伅: ").append(retainedMessageCount.get()).append("\n");
    stats.append("  閲嶅娑堟伅: ").append(duplicateMessageCount.get()).append("\n");

    // 杩炴帴缁熻
    stats.append("杩炴帴缁熻:\n");
    stats.append("  娲昏穬瀹㈡埛绔? ").append(activeClientCount.get()).append("\n");
    stats.append("  鎬昏繛鎺ユ暟: ").append(totalConnectionCount.get()).append("\n");
    stats.append("  鏂紑杩炴帴鏁? ").append(disconnectionCount.get()).append("\n");

    // 澶勭悊鏃堕棿缁熻
    stats.append("澶勭悊鏃堕棿缁熻:\n");
    stats
        .append("  骞冲潎澶勭悊鏃堕棿: ")
        .append(String.format("%.2f", calculateAverageProcessingTime()))
        .append("ms\n");
    stats
        .append("  鏈€灏忓鐞嗘椂闂? ")
        .append(minProcessingTime.get() == Long.MAX_VALUE ? 0 : minProcessingTime.get())
        .append("ms\n");
    stats.append("  鏈€澶у鐞嗘椂闂? ").append(maxProcessingTime.get()).append("ms\n");
    stats.append("  蹇€熷鐞?<10ms): ").append(fastProcessingCount.get()).append("\n");
    stats.append("  姝ｅ父澶勭悊(10-100ms): ").append(normalProcessingCount.get()).append("\n");
    stats.append("  鎱㈤€熷鐞?>100ms): ").append(slowProcessingCount.get()).append("\n");

    return stats.toString();
  }
}

