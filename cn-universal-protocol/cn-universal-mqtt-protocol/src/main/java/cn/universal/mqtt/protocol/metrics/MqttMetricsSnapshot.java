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

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * MQTT鎸囨爣蹇収
 *
 * <p>鐢ㄤ簬淇濆瓨鏌愪釜鏃堕棿鐐圭殑MQTT鎸囨爣鏁版嵁 鎻愪緵涓嶅彲鍙樼殑鎸囨爣鏁版嵁瑙嗗浘
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MqttMetricsSnapshot {

  /** 蹇収鏃堕棿鎴?*/
  @Builder.Default private long timestamp = System.currentTimeMillis();

  /** 鍩虹璁℃暟鎸囨爣 */
  private long totalMessageCount;

  private long subscribeMessageCount;
  private long publishMessageCount;
  private long successfulProcessingCount;
  private long failedProcessingCount;
  private long skippedProcessingCount;
  private long errorCount;

  /** QoS鐩稿叧鎸囨爣 */
  private long qos0MessageCount;

  private long qos1MessageCount;
  private long qos2MessageCount;
  private long retainedMessageCount;
  private long duplicateMessageCount;

  /** 澶勭悊鏃堕棿鐩稿叧鎸囨爣 */
  private long fastProcessingCount;

  private long normalProcessingCount;
  private long slowProcessingCount;
  private double averageProcessingTime;
  private long minProcessingTime;
  private long maxProcessingTime;

  /** 杩炴帴鐩稿叧鎸囨爣 */
  private long activeClientCount;

  private long totalConnectionCount;
  private long disconnectionCount;

  /** 璁＄畻澶勭悊鎴愬姛鐜?*/
  public double getSuccessRate() {
    long totalProcessed = successfulProcessingCount + failedProcessingCount;
    if (totalProcessed == 0) {
      return 0.0;
    }
    return (double) successfulProcessingCount / totalProcessed * 100;
  }

  /** 璁＄畻閿欒鐜?*/
  public double getErrorRate() {
    if (totalMessageCount == 0) {
      return 0.0;
    }
    return (double) errorCount / totalMessageCount * 100;
  }

  /** 璁＄畻QoS鍒嗗竷 */
  public QosDistribution getQosDistribution() {
    long totalQosMessages = qos0MessageCount + qos1MessageCount + qos2MessageCount;
    if (totalQosMessages == 0) {
      return new QosDistribution(0.0, 0.0, 0.0);
    }

    double qos0Percentage = (double) qos0MessageCount / totalQosMessages * 100;
    double qos1Percentage = (double) qos1MessageCount / totalQosMessages * 100;
    double qos2Percentage = (double) qos2MessageCount / totalQosMessages * 100;

    return new QosDistribution(qos0Percentage, qos1Percentage, qos2Percentage);
  }

  /** 璁＄畻澶勭悊鏃堕棿鍒嗗竷 */
  public ProcessingTimeDistribution getProcessingTimeDistribution() {
    long totalTimeProcessed = fastProcessingCount + normalProcessingCount + slowProcessingCount;
    if (totalTimeProcessed == 0) {
      return new ProcessingTimeDistribution(0.0, 0.0, 0.0);
    }

    double fastPercentage = (double) fastProcessingCount / totalTimeProcessed * 100;
    double normalPercentage = (double) normalProcessingCount / totalTimeProcessed * 100;
    double slowPercentage = (double) slowProcessingCount / totalTimeProcessed * 100;

    return new ProcessingTimeDistribution(fastPercentage, normalPercentage, slowPercentage);
  }

  /** 妫€鏌ョ郴缁熷仴搴风姸鎬?*/
  public HealthStatus getHealthStatus() {
    double successRate = getSuccessRate();
    double errorRate = getErrorRate();

    if (successRate >= 95 && errorRate <= 1 && averageProcessingTime <= 100) {
      return HealthStatus.HEALTHY;
    } else if (successRate >= 80 && errorRate <= 5 && averageProcessingTime <= 500) {
      return HealthStatus.WARNING;
    } else {
      return HealthStatus.CRITICAL;
    }
  }

  /** 鑾峰彇鏍煎紡鍖栫殑缁熻鎽樿 */
  public String getSummary() {
    StringBuilder summary = new StringBuilder();
    summary.append("MQTT 鎸囨爣鎽樿 (").append(java.time.Instant.ofEpochMilli(timestamp)).append(")\n");
    summary.append("----------------------------------------\n");
    summary.append("鎬绘秷鎭暟: ").append(totalMessageCount).append("\n");
    summary.append("澶勭悊鎴愬姛鐜? ").append(String.format("%.2f", getSuccessRate())).append("%\n");
    summary.append("閿欒鐜? ").append(String.format("%.2f", getErrorRate())).append("%\n");
    summary.append("骞冲潎澶勭悊鏃堕棿: ").append(String.format("%.2f", averageProcessingTime)).append("ms\n");
    summary.append("娲昏穬瀹㈡埛绔? ").append(activeClientCount).append("\n");
    summary.append("鍋ュ悍鐘舵€? ").append(getHealthStatus()).append("\n");

    return summary.toString();
  }

  /** QoS鍒嗗竷鍐呴儴绫?*/
  @Data
  @AllArgsConstructor
  public static class QosDistribution {

    private double qos0Percentage;
    private double qos1Percentage;
    private double qos2Percentage;
  }

  /** 澶勭悊鏃堕棿鍒嗗竷鍐呴儴绫?*/
  @Data
  @AllArgsConstructor
  public static class ProcessingTimeDistribution {

    private double fastPercentage;
    private double normalPercentage;
    private double slowPercentage;
  }

  /** 鍋ュ悍鐘舵€佹灇涓?*/
  public enum HealthStatus {
    HEALTHY("鍋ュ悍"),
    WARNING("璀﹀憡"),
    CRITICAL("涓ラ噸");

    private final String description;

    HealthStatus(String description) {
      this.description = description;
    }

    public String getDescription() {
      return description;
    }

    @Override
    public String toString() {
      return description;
    }
  }
}

