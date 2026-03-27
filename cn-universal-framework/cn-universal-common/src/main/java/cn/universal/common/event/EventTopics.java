package cn.universal.common.event;

/**
 * 浜嬩欢涓婚绠＄悊绫?闆嗕腑绠＄悊鎵€鏈塕edis浜嬩欢涓婚
 *
 * <p>浣跨敤绀轰緥锛? *
 * <p>// 鍙戝竷浜嬩欢 eventPublisher.publishEvent(EventTopics.PROTOCOL_UPDATED, eventData);
 * eventPublisher.publishEvent(EventTopics.getTcpCommandTopic(instanceId), command);
 *
 * <p>// 璁㈤槄浜嬩欢锛堝湪RedisEventSubscriber涓級 container.addMessageListener( new MessageListenerAdapter(this,
 * "handleProtocolUpdated"), new ChannelTopic(EventTopics.PROTOCOL_UPDATED));
 *
 * <p>// 妯″紡鍖归厤璁㈤槄 container.addMessageListener( new MessageListenerAdapter(this, "handleTcpCommand"),
 * new PatternTopic(EventTopics.TCP_COMMAND));
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
public class EventTopics {

  // ==================== 鍗忚鐩稿叧浜嬩欢 ====================

  /** 鍗忚鏇存柊浜嬩欢 鐢ㄤ簬閫氱煡闆嗙兢鍐呭叾浠栧疄渚嬪崗璁厤缃凡鏇存柊 */
  public static final String PROTOCOL_UPDATED = "protocol:updated";

  // ==================== 鐢靛瓙鍥存爮鐩稿叧浜嬩欢 ====================

  /** 鐢靛瓙鍥存爮浜嬩欢 鐢ㄤ簬澶勭悊鐢靛瓙鍥存爮瑙﹀彂浜嬩欢 */
  public static final String FENCE_EVENT = "fence:event";

  // ==================== TCP鐩稿叧浜嬩欢 ====================

  /** TCP涓嬭鎸囦护浜嬩欢锛堟ā寮忓尮閰嶏級 鐢ㄤ簬澶勭悊TCP涓嬭鎸囦护 */
  public static final String TCP_DOWN = "tcp:down:*";

  // ==================== UDP鐩稿叧浜嬩欢 ====================

  /** UDP涓嬭鎸囦护浜嬩欢锛堟ā寮忓尮閰嶏級 鐢ㄤ簬澶勭悊UDP涓嬭鎸囦护 */
  public static final String UDP_DOWN = "udp:down:*";

  // ==================== 浜у搧閰嶇疆鐩稿叧浜嬩欢 ====================

  /** 浜у搧閰嶇疆鏇存柊浜嬩欢 鐢ㄤ簬閫氱煡浜у搧閰嶇疆鍙樻洿 */
  public static final String PRODUCT_CONFIG_UPDATED = "product:config:updated";

  // ==================== 娴嬭瘯鐩稿叧浜嬩欢 ====================

  /** 娴嬭瘯TCP浜嬩欢 鐢ㄤ簬娴嬭瘯TCP鐩稿叧鍔熻兘 */
  public static final String TEST_TCP_REL = "test:tcp:rel";

  // ==================== 宸ュ叿鏂规硶 ====================

  /**
   * 鑾峰彇TCP涓嬭鎸囦护涓婚锛堝甫瀹炰緥ID锛?   *
   * @param instanceId 瀹炰緥ID
   * @return 瀹屾暣鐨凾CP涓嬭鎸囦护涓婚
   */
  public static String getTcpDownTopic(String instanceId) {
    return "tcp:down:" + instanceId;
  }

  /**
   * 鑾峰彇UDP涓嬭鎸囦护涓婚锛堝甫瀹炰緥ID锛?   *
   * @param instanceId 瀹炰緥ID
   * @return 瀹屾暣鐨刄DP涓嬭鎸囦护涓婚
   */
  public static String getUdpDownTopic(String instanceId) {
    return "udp:down:" + instanceId;
  }
}

