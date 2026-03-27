package cn.universal.rocketmq;

import cn.universal.core.config.InstanceIdProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;

/**
 * RocketMQ鑷姩閰嶇疆 鍦ㄥ簲鐢ㄥ惎鍔ㄦ椂鑷姩妫€娴嬪拰閰嶇疆杩囨护绛栫暐
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/27
 */
@Configuration
@Slf4j
public class RocketMQAutoConfig {

  @Autowired private RocketMQFilterStrategy filterStrategy;

  @Autowired private InstanceIdProvider instanceIdProvider;

  /** 搴旂敤鍚姩瀹屾垚鍚庤嚜鍔ㄦ娴婼QL92鐘舵€?*/
  @EventListener(ApplicationReadyEvent.class)
  public void onApplicationReady() {
    log.info("=== RocketMQ杩囨护绛栫暐鑷姩閰嶇疆 ===");

    try {
      // 鑾峰彇褰撳墠绛栫暐
      RocketMQFilterStrategy.FilterStrategy strategy = filterStrategy.getCurrentStrategy();
      log.info("褰撳墠杩囨护绛栫暐: {}", strategy.getDescription());
      log.info("瀹炰緥ID: {}", instanceIdProvider.getInstanceId());

      // 杈撳嚭閰嶇疆淇℃伅
      if (strategy == RocketMQFilterStrategy.FilterStrategy.SQL92) {
        log.info("SQL92杩囨护琛ㄨ揪寮? {}", filterStrategy.getSql92Expression());
        log.info("鉁?SQL92杩囨护宸插惎鐢紝灏嗕娇鐢ㄩ珮鎬ц兘鐨凷QL92杩囨护");
      } else {
        log.info("Tag杩囨护琛ㄨ揪寮? {}", filterStrategy.getTagExpression());
        log.info("鉁?Tag杩囨护宸插惎鐢紝灏嗕娇鐢ㄥ吋瀹规€ф洿濂界殑Tag杩囨护");
      }

      log.info("=== 杩囨护绛栫暐閰嶇疆瀹屾垚 ===");

    } catch (Exception e) {
      log.error("杩囨护绛栫暐閰嶇疆澶辫触: {}", e.getMessage(), e);
      // 璁剧疆榛樿绛栫暐涓篢ag杩囨护
      filterStrategy.setSql92Enabled(false);
      log.info("宸茶缃粯璁ょ瓥鐣ヤ负Tag杩囨护");
    }
  }

  /** 鎵嬪姩鍒囨崲杩囨护绛栫暐鐨勬柟娉?鍙互閫氳繃JMX鎴栧叾浠栨柟寮忚皟鐢?*/
  public void switchToSql92() {
    filterStrategy.setSql92Enabled(true);
    log.info("宸插垏鎹㈠埌SQL92杩囨护绛栫暐");
  }

  public void switchToTag() {
    filterStrategy.setSql92Enabled(false);
    log.info("宸插垏鎹㈠埌Tag杩囨护绛栫暐");
  }

  /** 鑾峰彇褰撳墠绛栫暐淇℃伅 */
  public String getCurrentStrategyInfo() {
    return filterStrategy.getStrategyInfo();
  }
}

