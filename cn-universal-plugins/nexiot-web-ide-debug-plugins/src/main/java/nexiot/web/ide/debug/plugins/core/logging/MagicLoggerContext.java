package liexiot.web.ide.debug.plugins.core.logging;

import liexiot.web.ide.debug.plugins.core.config.WebSocketSessionManager;

/**
 * 鏃ュ織涓婁笅鏂? *
 * @author mxd
 */
public interface MagicLoggerContext {

  String LOGGER_NAME = "magic";

  ThreadLocal<String> SESSION = new InheritableThreadLocal<>();

  /**
   * 鎵撳嵃鏃ュ織 re
   *
   * @param logInfo 鏃ュ織淇℃伅
   */
  static void println(String logInfo) {
    // 鑾峰彇SessionId
    String sessionId = SESSION.get();
    if (sessionId != null) {
      WebSocketSessionManager.sendLogs(sessionId, logInfo);
    }
  }

  /** 绉婚櫎ThreadLocal涓殑sessionId */
  static void remove() {
    SESSION.remove();
  }

  /** 鐢熸垚appender */
  void generateAppender();
}

