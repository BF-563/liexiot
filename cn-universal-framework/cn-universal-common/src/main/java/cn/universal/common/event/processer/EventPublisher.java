package cn.universal.common.event.processer;

/**
 * 浜嬩欢鍙戝竷鍣ㄦ帴鍙? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
public interface EventPublisher {

  /**
   * 鍙戝竷浜嬩欢
   *
   * @param topic 浜嬩欢涓婚
   * @param event 浜嬩欢瀵硅薄
   */
  void publishEvent(String topic, Object event);

  /**
   * 鍙戝竷寤惰繜浜嬩欢
   *
   * @param topic 浜嬩欢涓婚
   * @param event 浜嬩欢瀵硅薄
   * @param delaySeconds 寤惰繜绉掓暟
   */
  void publishEvent(String topic, Object event, long delaySeconds);

  /**
   * 鍙戝竷浜嬩欢锛堝甫鑺傜偣杩囨护锛?   *
   * @param topic 浜嬩欢涓婚
   * @param event 浜嬩欢瀵硅薄
   * @param excludeNodeId 鎺掗櫎鐨勮妭鐐笽D
   */
  void publishEvent(String topic, Object event, String excludeNodeId);
}

