package cn.universal.common.event.processer;

import cn.universal.common.event.EventMessage;

/**
 * UDP涓嬭鎸囦护澶勭悊鍣ㄦ帴鍙? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
public interface UdpDownProcessor {

  /**
   * 澶勭悊UDP涓嬭鎸囦护浜嬩欢
   *
   * @param message 浜嬩欢娑堟伅瀛楃涓?   */
  void handleUdpDownEvent(EventMessage message);
}

