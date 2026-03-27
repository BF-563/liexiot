package liexiot.web.ide.debug.plugins.starter;

import liexiot.web.ide.debug.plugins.core.config.MagicAPIProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.stereotype.Component;

/**
 * Magic API 鎻掍欢鍚姩鍣? *
 * @author gitee.com/LiexIoTXin
 * @since 2025-01-15
 */
@Component
@ConditionalOnProperty(
    prefix = "liexiot.ide.debug",
    name = "enabled",
    havingValue = "true",
    matchIfMissing = false)
@ComponentScan(basePackages = "liexiot.web.ide.debug")
public class MagicAPIPluginStarter implements ApplicationRunner {

  private static final Logger logger = LoggerFactory.getLogger(MagicAPIPluginStarter.class);

  @Autowired private MagicAPIProperties pluginProperties;

  @Override
  public void run(ApplicationArguments args) throws Exception {
    if (pluginProperties.isEnabled()) {
      logger.info("=== Magic API 鎻掍欢宸插惎鐢?===");
      logger.info("Web璺緞: {}", pluginProperties.getWeb());
      logger.info("鍓嶇紑: {}", pluginProperties.getPrefix());
      logger.info("璧勬簮绫诲瀷: {}", pluginProperties.getResource().getType());
      logger.info("璋冭瘯瓒呮椂: {}绉?, pluginProperties.getDebug().getTimeout());
      logger.info("璺ㄥ煙鏀寔: {}", pluginProperties.isSupportCrossDomain());
      logger.info("瀹夊叏璁よ瘉: {}", pluginProperties.getSecurity().getUsername() != null);
      logger.info("澶囦唤鍔熻兘: {}", pluginProperties.getBackup().isEnable());
      logger.info("================================");
    } else {
      logger.info("Magic API 鎻掍欢宸茬鐢?);
    }
  }
}

