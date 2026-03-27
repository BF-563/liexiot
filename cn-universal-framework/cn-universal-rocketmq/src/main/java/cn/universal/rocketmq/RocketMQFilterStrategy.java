package cn.universal.rocketmq;

import cn.universal.core.config.InstanceIdProvider;
import jakarta.annotation.PostConstruct;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.SelectorType;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * RocketMQ杩囨护绛栫暐绠＄悊鍣?鑷姩妫€娴婼QL92鏄惁寮€鍚紝骞堕€夋嫨鐩稿簲鐨勮繃婊ゆ柟妗? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/27
 */
@Component
@Slf4j
public class RocketMQFilterStrategy {

  @Autowired private RocketMQTemplate rocketMQTemplate;

  @Autowired private InstanceIdProvider instanceIdProvider;

  private final AtomicBoolean sql92Enabled = new AtomicBoolean(false);
  private final AtomicBoolean initialized = new AtomicBoolean(false);

  @PostConstruct
  public void init() {
    detectSql92Support();
  }

  /** 妫€娴婼QL92鏄惁鏀寔 */
  private void detectSql92Support() {
    try {
      // 灏濊瘯鍙戦€佷竴涓祴璇曟秷鎭潵妫€娴婼QL92鏀寔
      // 濡傛灉SQL92涓嶆敮鎸侊紝浼氬湪鍚姩鏃舵姏鍑哄紓甯?      log.info("姝ｅ湪妫€娴婻ocketMQ SQL92鏀寔...");

      // 杩欓噷鍙互閫氳繃妫€鏌ocketMQ鐨勯厤缃垨鑰呭皾璇曞垱寤篠QL92娑堣垂鑰呮潵妫€娴?      // 鐢变簬妫€娴嬫瘮杈冨鏉傦紝鎴戜滑鎻愪緵涓€涓厤缃紑鍏?      String sql92EnabledConfig = System.getProperty("rocketmq.sql92.enabled", "false");
      boolean enabled = Boolean.parseBoolean(sql92EnabledConfig);

      if (enabled) {
        sql92Enabled.set(true);
        log.info("SQL92杩囨护宸插惎鐢?);
      } else {
        sql92Enabled.set(false);
        log.info("SQL92杩囨护鏈惎鐢紝灏嗕娇鐢═ag杩囨护");
      }

    } catch (Exception e) {
      log.warn("SQL92妫€娴嬪け璐ワ紝榛樿浣跨敤Tag杩囨护: {}", e.getMessage());
      sql92Enabled.set(false);
    } finally {
      initialized.set(true);
    }
  }

  /**
   * 鑾峰彇褰撳墠杩囨护绛栫暐
   *
   * @return 杩囨护绛栫暐
   */
  public FilterStrategy getCurrentStrategy() {
    if (!initialized.get()) {
      detectSql92Support();
    }

    if (sql92Enabled.get()) {
      return FilterStrategy.SQL92;
    } else {
      return FilterStrategy.TAG;
    }
  }

  /**
   * 鑾峰彇SQL92杩囨护琛ㄨ揪寮?   *
   * @return SQL92杩囨护琛ㄨ揪寮?   */
  public String getSql92Expression() {
    return "sourceId != '" + instanceIdProvider.getInstanceId() + "'";
  }

  /**
   * 鑾峰彇Tag杩囨护琛ㄨ揪寮?   *
   * @return Tag杩囨护琛ㄨ揪寮?   */
  public String getTagExpression() {
    return "!instance-" + instanceIdProvider.getInstanceId();
  }

  /**
   * 鑾峰彇褰撳墠瀹炰緥鐨凾ag
   *
   * @return 瀹炰緥Tag
   */
  public String getInstanceTag() {
    return "instance-" + instanceIdProvider.getInstanceId();
  }

  /**
   * 鑾峰彇SelectorType
   *
   * @return SelectorType
   */
  public SelectorType getSelectorType() {
    return sql92Enabled.get() ? SelectorType.SQL92 : SelectorType.TAG;
  }

  /**
   * 鑾峰彇SelectorExpression
   *
   * @return SelectorExpression
   */
  public String getSelectorExpression() {
    return sql92Enabled.get() ? getSql92Expression() : getTagExpression();
  }

  /**
   * 鎵嬪姩璁剧疆SQL92鍚敤鐘舵€?   *
   * @param enabled 鏄惁鍚敤
   */
  public void setSql92Enabled(boolean enabled) {
    sql92Enabled.set(enabled);
    log.info("鎵嬪姩璁剧疆SQL92杩囨护: {}", enabled ? "鍚敤" : "绂佺敤");
  }

  /**
   * 妫€鏌QL92鏄惁鍚敤
   *
   * @return true琛ㄧず鍚敤
   */
  public boolean isSql92Enabled() {
    return sql92Enabled.get();
  }

  /**
   * 鑾峰彇杩囨护绛栫暐淇℃伅
   *
   * @return 绛栫暐淇℃伅
   */
  public String getStrategyInfo() {
    FilterStrategy strategy = getCurrentStrategy();
    return String.format(
        "褰撳墠杩囨护绛栫暐: %s, 瀹炰緥ID: %s", strategy.name(), instanceIdProvider.getSimpleInstanceId());
  }

  /** 杩囨护绛栫暐鏋氫妇 */
  public enum FilterStrategy {
    SQL92("SQL92杩囨护"),
    TAG("Tag杩囨护");

    private final String description;

    FilterStrategy(String description) {
      this.description = description;
    }

    public String getDescription() {
      return description;
    }
  }
}

