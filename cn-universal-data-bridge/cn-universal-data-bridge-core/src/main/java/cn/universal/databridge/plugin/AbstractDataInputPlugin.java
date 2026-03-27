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

package cn.universal.databridge.plugin;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.universal.databridge.entity.DataBridgeConfig;
import cn.universal.databridge.entity.ResourceConnection;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

/**
 * 鏁版嵁杈撳叆鎻掍欢鎶借薄鍩虹被 鎻愪緵杈撳叆鏂瑰悜鐨勫叕鍏卞疄鐜? *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/15
 */
@Slf4j
public abstract class AbstractDataInputPlugin extends AbstractDataBridgePlugin
    implements DataInputPlugin {

  @Override
  public void batchProcessInput(
      List<Object> externalDataList, DataBridgeConfig config, ResourceConnection connection) {
    if (CollectionUtil.isEmpty(externalDataList)) {
      return;
    }

    try {
      log.info("鎵归噺澶勭悊澶栭儴鏁版嵁杈撳叆锛屾暟閲? {}", externalDataList.size());

      for (Object externalData : externalDataList) {
        try {
          processExternalDataInput(externalData, config, connection);
        } catch (Exception e) {
          log.error("澶勭悊澶栭儴鏁版嵁杈撳叆澶辫触锛屾暟鎹? {}, 閿欒: {}", externalData, e.getMessage(), e);
        }
      }

      log.info("鎵归噺澶勭悊澶栭儴鏁版嵁杈撳叆瀹屾垚锛屽鐞嗘暟閲? {}", externalDataList.size());
    } catch (Exception e) {
      log.error("鎵归噺澶勭悊澶栭儴鏁版嵁杈撳叆澶辫触: {}", e.getMessage(), e);
      throw new RuntimeException("鎵归噺澶勭悊澶栭儴鏁版嵁杈撳叆澶辫触: " + e.getMessage(), e);
    }
  }

  /** 澶勭悊鍗曚釜澶栭儴鏁版嵁杈撳叆 */
  protected void processExternalDataInput(
      Object externalData, DataBridgeConfig config, ResourceConnection connection) {
    try {
      // 妫€鏌ユ槸鍚︽湁Magic鑴氭湰
      if (StrUtil.isNotBlank(config.getMagicScript())) {
        // 浣跨敤Magic鑴氭湰澶勭悊
        Object processedData =
            executeYourToIotScript(config.getMagicScript(), externalData, config, connection);
        // 鍙戦€佸埌IoT骞冲彴
        sendToIoTPlatform(processedData, config);
      } else {
        // 浣跨敤榛樿澶勭悊閫昏緫
        processExternalDataWithDefaultLogic(externalData, config, connection);
      }
    } catch (Exception e) {
      log.error("澶勭悊澶栭儴鏁版嵁杈撳叆澶辫触: {}", e.getMessage(), e);
      throw new RuntimeException("澶勭悊澶栭儴鏁版嵁杈撳叆澶辫触: " + e.getMessage(), e);
    }
  }

  /** 鍙戦€佹暟鎹埌IoT骞冲彴 - 瀛愮被蹇呴』瀹炵幇 */
  protected abstract void sendToIoTPlatform(Object processedData, DataBridgeConfig config);

  /** 浣跨敤榛樿閫昏緫澶勭悊澶栭儴鏁版嵁 - 瀛愮被鍙噸鍐?*/
  protected void processExternalDataWithDefaultLogic(
      Object externalData, DataBridgeConfig config, ResourceConnection connection) {
    try {
      // 榛樿鐨勫閮ㄦ暟鎹鐞嗛€昏緫
      log.debug("浣跨敤榛樿閫昏緫澶勭悊澶栭儴鏁版嵁: {}", externalData);

      // 杩欓噷鍙互瀹炵幇榛樿鐨勬暟鎹浆鎹㈤€昏緫
      // 渚嬪锛氬皢澶栭儴鏁版嵁杞崲涓篒oT璁惧鏁版嵁鏍煎紡

    } catch (Exception e) {
      log.error("榛樿澶栭儴鏁版嵁澶勭悊澶辫触: {}", e.getMessage(), e);
      throw new RuntimeException("榛樿澶栭儴鏁版嵁澶勭悊澶辫触: " + e.getMessage(), e);
    }
  }
}

