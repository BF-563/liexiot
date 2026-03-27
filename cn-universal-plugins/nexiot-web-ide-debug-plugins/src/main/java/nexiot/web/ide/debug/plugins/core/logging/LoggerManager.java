package liexiot.web.ide.debug.plugins.core.logging;

import org.slf4j.ILoggerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 鏃ュ織绠＄悊
 *
 * @author mxd
 */
public class LoggerManager {

  private static final Logger logger = LoggerFactory.getLogger(LoggerManager.class);

  /** 鍒涘缓涓€涓柊鐨刟ppender鑷抽」鐩腑锛岀敤浜嶶I鐣岄潰 */
  public static void createMagicAppender() {
    ILoggerFactory loggerFactory = LoggerFactory.getILoggerFactory();
    String loggerFactoryClassName = loggerFactory.getClass().getName();
    MagicLoggerContext magicLoggerContext = null;
    // logback
    if ("ch.qos.logback.classic.LoggerContext".equalsIgnoreCase(loggerFactoryClassName)) {
      magicLoggerContext = new LogbackLoggerContext();
    } else if ("org.apache.logging.slf4j.Log4jLoggerFactory"
        .equalsIgnoreCase(loggerFactoryClassName)) {
      // log4j2
      magicLoggerContext = new Log4j2LoggerContext();
    }
    if (magicLoggerContext == null) {
      logger.error("鏃犳硶璇嗗埆LoggerContext:{}", loggerFactoryClassName);
    } else {
      magicLoggerContext.generateAppender();
    }
  }
}

