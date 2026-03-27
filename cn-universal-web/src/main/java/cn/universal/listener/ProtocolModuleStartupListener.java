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

package cn.universal.listener;

import cn.universal.core.protocol.ProtocolModuleInfo;
import cn.universal.core.protocol.ProtocolModuleRuntimeRegistry;
import java.util.Collection;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

/**
 * 鍗忚妯″潡鍚姩鐩戝惉鍣?鍦ㄥ簲鐢ㄥ畬鍏ㄥ惎鍔ㄥ悗鏄剧ず宸插惎鐢ㄧ殑鍗忚妯″潡淇℃伅
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/2
 */
@Slf4j
@Component
public class ProtocolModuleStartupListener implements ApplicationListener<ApplicationReadyEvent> {

  @Override
  public void onApplicationEvent(ApplicationReadyEvent event) {
    displayProtocolModules();
  }

  private void displayProtocolModules() {
    Collection<ProtocolModuleInfo> runtimeProtocols =
        ProtocolModuleRuntimeRegistry.getAllRuntimeProtocols();
    ProtocolModuleRuntimeRegistry.RuntimeStatistics stats =
        ProtocolModuleRuntimeRegistry.getStatistics();

    log.info("==================== 鍗忚妯″潡鍚姩淇℃伅 ====================");

    if (runtimeProtocols.isEmpty()) {
      log.warn("鈿狅笍  鏈娴嬪埌浠讳綍宸插惎鐢ㄧ殑鍗忚妯″潡!");
      log.info("璇锋鏌ラ厤缃枃浠朵腑鐨勫崗璁紑鍏宠缃?);
    } else {
      log.info("馃殌 鍗忚妯″潡鍚姩缁熻:");
      log.info("   鎬昏鍚敤: {} 涓崗璁ā鍧?, stats.getTotalRunning());
      log.info("   鏍稿績鍗忚: {} 涓?, stats.getCoreCount());
      log.info("   鍙€夊崗璁? {} 涓?, stats.getOptionalCount());

      // 鏄剧ず鏍稿績鍗忚
      displayCoreProtocols();

      // 鏄剧ず鍙€夊崗璁?      displayOptionalProtocols();

      // 鏄剧ず鍒嗙被缁熻
      displayCategoryStatistics(stats);
    }

    log.info("======================================================");
  }

  private void displayCoreProtocols() {
    List<ProtocolModuleInfo> coreProtocols = ProtocolModuleRuntimeRegistry.getCoreProtocols();
    if (!coreProtocols.isEmpty()) {
      log.info("馃敀 鏍稿績鍗忚妯″潡:");
      coreProtocols.forEach(
          protocol ->
              log.info(
                  "   鉁?{} - {} ({})",
                  protocol.getCode().toUpperCase(),
                  protocol.getName(),
                  protocol.getDescription()));
    }
  }

  private void displayOptionalProtocols() {
    List<ProtocolModuleInfo> optionalProtocols =
        ProtocolModuleRuntimeRegistry.getOptionalProtocols();
    if (!optionalProtocols.isEmpty()) {
      log.info("馃敡 鍙€夊崗璁ā鍧?");
      optionalProtocols.forEach(
          protocol ->
              log.info(
                  "   鉁?{} - {} ({})",
                  protocol.getCode().toUpperCase(),
                  protocol.getName(),
                  protocol.getDescription()));
    }
  }

  private void displayCategoryStatistics(ProtocolModuleRuntimeRegistry.RuntimeStatistics stats) {
    if (!stats.getCategoryStats().isEmpty()) {
      log.info("馃搳 鍒嗙被缁熻:");
      stats
          .getCategoryStats()
          .forEach((category, count) -> log.info("   {} 绫诲崗璁? {} 涓?, category.name(), count));
    }
  }
}

