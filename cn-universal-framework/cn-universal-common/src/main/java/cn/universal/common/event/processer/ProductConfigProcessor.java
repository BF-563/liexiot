package cn.universal.common.event.processer;

import cn.universal.common.event.EventMessage;

/**
 * 浜у搧閰嶇疆澶勭悊鍣ㄦ帴鍙? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
public interface ProductConfigProcessor {

  /**
   * 澶勭悊浜у搧閰嶇疆鏇存柊浜嬩欢
   *
   * @param message 浜嬩欢娑堟伅瀛楃涓?   */
  void handleProductConfigUpdated(EventMessage message);

  void handleProtocolUpdated(EventMessage message);
}

