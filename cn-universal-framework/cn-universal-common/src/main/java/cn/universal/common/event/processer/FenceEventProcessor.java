package cn.universal.common.event.processer;

import cn.universal.common.event.EventMessage;

/**
 * 鐢靛瓙鍥存爮浜嬩欢澶勭悊鍣ㄦ帴鍙? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
public interface FenceEventProcessor {

  /**
   * 澶勭悊鐢靛瓙鍥存爮浜嬩欢
   *
   * @param message 浜嬩欢娑堟伅瀛楃涓?   */
  void handleFenceEvent(EventMessage message);
}

