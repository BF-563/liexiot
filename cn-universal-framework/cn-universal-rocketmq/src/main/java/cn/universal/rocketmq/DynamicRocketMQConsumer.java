// package cn.universal.rocketmq;
//
// import cn.universal.core.config.InstanceIdProvider;
// import lombok.extern.slf4j.Slf4j;
// import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
// import org.apache.rocketmq.spring.annotation.SelectorType;
// import org.apache.rocketmq.spring.core.RocketMQListener;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.stereotype.Component;
//
/// **
// * 鍔ㄦ€丷ocketMQ娑堣垂鑰呴厤缃?鏍规嵁SQL92鐘舵€佽嚜鍔ㄩ€夋嫨杩囨护绛栫暐
// *
// * @author gitee.com/LiexIoT
 * @version 1.0
// * @since 2025/1/27
// */
// @Slf4j
// @Component
// public class DynamicRocketMQConsumer {
//
//  @Autowired private RocketMQFilterStrategy filterStrategy;
//
//  /** 浜у搧鍒锋柊閰嶇疆 - 鍔ㄦ€佽繃婊ょ瓥鐣?鏍规嵁SQL92鐘舵€佽嚜鍔ㄩ€夋嫨SQL92鎴朤ag杩囨护 */
//  @Component
//  @RocketMQMessageListener(
//      topic = "${platform.rocketmq.product.flush.topic}",
//      consumerGroup = "${rocketmq.producer.group}-reload-dynamic")
//  public static class DynamicProductFlushConfigure implements RocketMQListener<String> {
//
//    @Autowired private InstanceIdProvider instanceIdProvider;
//
//    @Override
//    public void onMessage(String message) {
//      try {
//        // 搴旂敤灞傝繃婊わ細妫€鏌ユ槸鍚︿负鑷繁鐨勬秷鎭?//        if (message != null && message.contains("sourceId")) {
//          String sourceId = extractSourceId(message);
//          if (sourceId != null && instanceIdProvider.isOwnMessage(sourceId)) {
//            log.debug("璺宠繃鑷繁鍙戝嚭鐨勪骇鍝佸埛鏂版秷鎭? sourceId={}", sourceId);
//            return;
//          }
//        }
//
//        log.info("鎺ユ敹鍒颁骇鍝佸埛鏂版秷鎭細{}", message);
//        // 澶勭悊娑堟伅閫昏緫
//
//      } catch (Exception e) {
//        log.error("澶勭悊浜у搧鍒锋柊娑堟伅澶辫触: message={}, error={}", message, e.getMessage(), e);
//      }
//    }
//
//    private String extractSourceId(String message) {
//      try {
//        int startIndex = message.indexOf("\"sourceId\":\"");
//        if (startIndex != -1) {
//          startIndex += 12;
//          int endIndex = message.indexOf("\"", startIndex);
//          if (endIndex != -1) {
//            return message.substring(startIndex, endIndex);
//          }
//        }
//      } catch (Exception e) {
//        log.debug("鎻愬彇sourceId澶辫触: {}", e.getMessage());
//      }
//      return null;
//    }
//  }
//
//  /** 鏅鸿兘娑堣垂鑰呭伐鍘?鏍规嵁杩囨护绛栫暐鍔ㄦ€佸垱寤烘秷璐硅€呴厤缃?*/
//  public static class SmartConsumerFactory {
//
//    /**
//     * 鍒涘缓鏅鸿兘娑堣垂鑰呴厤缃?//     *
//     * @param topic 涓婚
//     * @param consumerGroup 娑堣垂鑰呯粍
//     * @param filterStrategy 杩囨护绛栫暐
//     * @return 娑堣垂鑰呴厤缃?//     */
//    public static ConsumerConfig createConsumerConfig(
//        String topic, String consumerGroup, RocketMQFilterStrategy filterStrategy) {
//      ConsumerConfig config = new ConsumerConfig();
//      config.setTopic(topic);
//      config.setConsumerGroup(consumerGroup);
//
//      if (filterStrategy.isSql92Enabled()) {
//        config.setSelectorType(SelectorType.SQL92);
//        config.setSelectorExpression(filterStrategy.getSql92Expression());
//        log.info("浣跨敤SQL92杩囨护: topic={}, expression={}", topic, config.getSelectorExpression());
//      } else {
//        config.setSelectorType(SelectorType.TAG);
//        config.setSelectorExpression(filterStrategy.getTagExpression());
//        log.info("浣跨敤Tag杩囨护: topic={}, expression={}", topic, config.getSelectorExpression());
//      }
//
//      return config;
//    }
//  }
//
//  /** 娑堣垂鑰呴厤缃被 */
//  public static class ConsumerConfig {
//
//    private String topic;
//    private String consumerGroup;
//    private SelectorType selectorType;
//    private String selectorExpression;
//
//    // getters and setters
//    public String getTopic() {
//      return topic;
//    }
//
//    public void setTopic(String topic) {
//      this.topic = topic;
//    }
//
//    public String getConsumerGroup() {
//      return consumerGroup;
//    }
//
//    public void setConsumerGroup(String consumerGroup) {
//      this.consumerGroup = consumerGroup;
//    }
//
//    public SelectorType getSelectorType() {
//      return selectorType;
//    }
//
//    public void setSelectorType(SelectorType selectorType) {
//      this.selectorType = selectorType;
//    }
//
//    public String getSelectorExpression() {
//      return selectorExpression;
//    }
//
//    public void setSelectorExpression(String selectorExpression) {
//      this.selectorExpression = selectorExpression;
//    }
//  }
// }

