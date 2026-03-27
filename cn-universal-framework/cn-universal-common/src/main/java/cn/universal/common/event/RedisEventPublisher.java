package cn.universal.common.event;

import cn.hutool.json.JSONUtil;
import cn.universal.common.config.InstanceIdProvider;
import cn.universal.common.event.processer.EventPublisher;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * Redis浜嬩欢鍙戝竷鍣ㄥ疄鐜? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
@Slf4j
@Component
public class RedisEventPublisher implements EventPublisher {

  @Autowired private StringRedisTemplate redisTemplate;

  @Autowired private InstanceIdProvider instanceIdProvider;

  @Override
  public void publishEvent(String topic, Object event) {
    try {
      EventMessage eventMessage =
          EventMessage.builder()
              .eventType(topic)
              .data(event)
              .nodeId(instanceIdProvider.getInstanceId())
              .timestamp(System.currentTimeMillis())
              .createTime(LocalDateTime.now())
              .eventId(UUID.randomUUID().toString())
              .build();

      String message = JSONUtil.toJsonStr(eventMessage);
      redisTemplate.convertAndSend(topic, message);

      log.info("[Redis浜嬩欢鍙戝竷] 鍙戝竷浜嬩欢鍒颁富棰? {}, 娑堟伅: {}", topic, message);
    } catch (Exception e) {
      log.error("[Redis浜嬩欢鍙戝竷] 鍙戝竷浜嬩欢澶辫触: topic={}, event={}", topic, event, e);
    }
  }

  /**
   * 鍙戝竷寤惰繜浜嬩欢
   *
   * @param topic 涓婚
   * @param event 浜嬩欢鏁版嵁
   * @param delaySeconds 寤惰繜绉掓暟
   */
  public void publishEvent(String topic, Object event, long delaySeconds) {
    try {
      EventMessage eventMessage =
          EventMessage.builder()
              .eventType(topic)
              .data(event)
              .nodeId(instanceIdProvider.getInstanceId())
              .timestamp(System.currentTimeMillis())
              .createTime(LocalDateTime.now())
              .delaySeconds(delaySeconds)
              .eventId(UUID.randomUUID().toString())
              .build();

      String message = JSONUtil.toJsonStr(eventMessage);

      if (delaySeconds > 0) {
        // 寤惰繜浜嬩欢锛氬瓨鍌ㄥ埌Redis锛岀敱瀹氭椂浠诲姟澶勭悊
        String delayKey = "delay:" + eventMessage.getEventId();
        redisTemplate.opsForValue().set(delayKey, message, delaySeconds, TimeUnit.SECONDS);
        log.debug(
            "[Redis浜嬩欢鍙戝竷] 寤惰繜浜嬩欢宸插瓨鍌? topic={}, delaySeconds={}, eventId={}",
            topic,
            delaySeconds,
            eventMessage.getEventId());
      } else {
        // 绔嬪嵆鍙戝竷
        redisTemplate.convertAndSend(topic, message);
        log.debug("[Redis浜嬩欢鍙戝竷] 浜嬩欢宸插彂甯? topic={}, eventId={}", topic, eventMessage.getEventId());
      }
    } catch (Exception e) {
      log.error("[Redis浜嬩欢鍙戝竷] 鍙戝竷浜嬩欢澶辫触: topic={}, event={}", topic, event, e);
    }
  }

  @Override
  public void publishEvent(String topic, Object event, String excludeNodeId) {
    try {
      EventMessage eventMessage =
          EventMessage.builder()
              .eventType(topic)
              .data(event)
              .nodeId(instanceIdProvider.getInstanceId())
              .timestamp(System.currentTimeMillis())
              .createTime(LocalDateTime.now())
              .eventId(UUID.randomUUID().toString())
              .build();
      // 鍦ㄦ秷鎭腑鏍囪鎺掗櫎鐨勮妭鐐?      eventMessage.setNodeId(excludeNodeId);

      String message = JSONUtil.toJsonStr(eventMessage);
      redisTemplate.convertAndSend(topic, message);

      log.debug(
          "[Redis浜嬩欢鍙戝竷] 鍙戝竷浜嬩欢(鎺掗櫎鑺傜偣): topic={}, excludeNode={}, message={}",
          topic,
          excludeNodeId,
          message);
    } catch (Exception e) {
      log.error(
          "[Redis浜嬩欢鍙戝竷] 鍙戝竷浜嬩欢澶辫触: topic={}, event={}, excludeNode={}", topic, event, excludeNodeId, e);
    }
  }
}

