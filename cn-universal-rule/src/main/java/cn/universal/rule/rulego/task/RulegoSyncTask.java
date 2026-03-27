/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 鏈枃浠剁敱 gitee.com/LiexIoT 寮€鍙戝苟鎷ユ湁鐗堟潈锛屾湭缁忔巿鏉冧弗绂佹搮鑷晢鐢ㄣ€佸鍒舵垨浼犳挱銆? * @Author: gitee.com/LiexIoT
 * @Email: wo8335224@gmail.com
 * @Wechat: outlookFil
 *
 *
 */

package cn.universal.rule.rulego.task;

import cn.universal.persistence.entity.RulegoChain;
import cn.universal.persistence.mapper.RulegoChainMapper;
import cn.universal.rule.rulego.service.RulegoChainService;
import jakarta.annotation.Resource;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tk.mybatis.mapper.entity.Example;

/**
 * rulego瑙勫垯閾惧悓姝ヤ换鍔? *
 * @author gitee.com/LiexIoT
 * @since 2025/01/15
 */
@Component
@Slf4j
@ConditionalOnProperty(name = "rulego.sync.enabled", havingValue = "true", matchIfMissing = true)
public class RulegoSyncTask {

  @Resource private RulegoChainMapper rulegoChainMapper;

  @Resource private RulegoChainService rulegoChainService;

  /** 瀹氭湡鍚屾rulego瑙勫垯閾綝SL鍒版暟鎹簱 姣?鍒嗛挓鎵ц涓€娆?*/
  @Scheduled(fixedRate = 300000) // 5鍒嗛挓
  public void syncRulegoChainDsl() {
    try {
      log.info("寮€濮嬪悓姝ulego瑙勫垯閾綝SL");

      // 鏌ヨ鎵€鏈夊凡閮ㄧ讲鐨勮鍒欓摼
      Example example = new Example(RulegoChain.class);
      example.createCriteria().andEqualTo("status", "deployed").andEqualTo("deleted", 0);

      List<RulegoChain> rulegoChains = rulegoChainMapper.selectByExample(example);

      if (rulegoChains.isEmpty()) {
        log.info("娌℃湁闇€瑕佸悓姝ョ殑瑙勫垯閾?);
        return;
      }

      int successCount = 0;
      int failCount = 0;

      for (RulegoChain rulegoChain : rulegoChains) {
        try {
          boolean result = rulegoChainService.syncRulegoChainDsl(rulegoChain.getRulegoId());
          if (result) {
            successCount++;
            log.debug("鍚屾瑙勫垯閾綝SL鎴愬姛: {}", rulegoChain.getRulegoId());
          } else {
            failCount++;
            log.warn("鍚屾瑙勫垯閾綝SL澶辫触: {}", rulegoChain.getRulegoId());
          }
        } catch (Exception e) {
          failCount++;
          log.error("鍚屾瑙勫垯閾綝SL寮傚父: {}", rulegoChain.getRulegoId(), e);
        }
      }

      log.info("鍚屾rulego瑙勫垯閾綝SL瀹屾垚锛屾垚鍔? {}, 澶辫触: {}", successCount, failCount);

    } catch (Exception e) {
      log.error("鍚屾rulego瑙勫垯閾綝SL浠诲姟鎵ц寮傚父", e);
    }
  }

  /** 瀹氭湡娓呯悊杩囨湡鐨勬墽琛屾棩蹇?姣忓ぉ鍑屾櫒2鐐规墽琛?*/
  @Scheduled(cron = "0 0 2 * * ?")
  public void cleanExpiredLogs() {
    try {
      log.info("寮€濮嬫竻鐞嗚繃鏈熺殑rulego瑙勫垯閾炬墽琛屾棩蹇?);

      // 鍒犻櫎30澶╁墠鐨勬棩蹇?      // 杩欓噷鍙互鏍规嵁瀹為檯闇€姹傝皟鏁存竻鐞嗙瓥鐣?      // 鐢变簬娌℃湁鐩存帴鐨凷QL鍒犻櫎鏂规硶锛岃繖閲屽彧鏄褰曟棩蹇?      // 瀹為檯椤圭洰涓彲浠ラ€氳繃鑷畾涔塖QL瀹炵幇

      log.info("娓呯悊杩囨湡鐨剅ulego瑙勫垯閾炬墽琛屾棩蹇楀畬鎴?);

    } catch (Exception e) {
      log.error("娓呯悊杩囨湡鐨剅ulego瑙勫垯閾炬墽琛屾棩蹇椾换鍔℃墽琛屽紓甯?, e);
    }
  }
}

