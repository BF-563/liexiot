package cn.universal.databridge.starter;

import cn.universal.databridge.plugin.DataBridgePlugin;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executor;
import org.springframework.beans.BeansException;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * 鏁版嵁妗ユ帴鑷姩閰嶇疆绫? *
 * <p>璐熻矗鑷姩瑁呴厤鏁版嵁妗ユ帴鐩稿叧鐨勭粍浠跺拰鎻掍欢</p>
 *
 * <p><b>娉ㄦ剰锛?/b>@EnableAsync 宸插湪涓诲惎鍔ㄧ被涓叏灞€鍚敤锛屾澶勬棤闇€閲嶅閰嶇疆</p>
 *
 * @author LiexIoT
 * @since 1.0
 */
@AutoConfiguration
@ComponentScan(basePackages = {"cn.universal.databridge"})
@ConditionalOnProperty(
    prefix = "databridge",
    name = "enabled",
    havingValue = "true",
    matchIfMissing = true)
public class DataBridgeAutoConfiguration implements ApplicationContextAware {

  private ApplicationContext applicationContext;

  @Override
  public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
    this.applicationContext = applicationContext;
  }

  @Bean(name = "dataBridgeExecutor")
  public Executor dataBridgeExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(4);
    executor.setMaxPoolSize(16);
    executor.setQueueCapacity(1000);
    executor.setThreadNamePrefix("databridge-");
    executor.initialize();
    return executor;
  }

  @Bean
  public Map<String, DataBridgePlugin> bridgePlugins() {
    Map<String, DataBridgePlugin> pluginMap = new HashMap<>();

    try {
      // 鑾峰彇鎵€鏈夊疄鐜颁簡DataBridgePlugin鎺ュ彛鐨刡ean
      Map<String, DataBridgePlugin> allPlugins =
          applicationContext.getBeansOfType(DataBridgePlugin.class);

      // 灏嗘彃浠舵寜bean鍚嶇О鏀惧叆map
      allPlugins.forEach(
          (beanName, plugin) -> {
            try {
              String pluginType = plugin.getPluginInfo().getPluginType();
              pluginMap.put(pluginType, plugin);
              System.out.println("宸叉敞鍐屾彃浠? " + pluginType + " (bean: " + beanName + ")");
            } catch (Exception e) {
              System.err.println("娉ㄥ唽鎻掍欢澶辫触: " + beanName + ", 閿欒: " + e.getMessage());
            }
          });

      System.out.println("鎬诲叡娉ㄥ唽浜?" + pluginMap.size() + " 涓彃浠?);

    } catch (Exception e) {
      System.err.println("鑾峰彇鎻掍欢澶辫触: " + e.getMessage());
      e.printStackTrace();
    }

    return pluginMap;
  }
}

