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

package cn.universal.databridge.plugin.iotdb;

import cn.universal.databridge.entity.DataBridgeConfig;
import cn.universal.databridge.entity.PluginInfo;
import cn.universal.databridge.entity.ResourceConnection;
import cn.universal.databridge.plugin.AbstractDataInputPlugin;
import cn.universal.databridge.plugin.SourceScope;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.iotdb.isession.SessionDataSet;
import org.apache.iotdb.session.Session;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

/**
 * 榛樿IoTDB鏁版嵁杈撳叆鎻掍欢 - 杈撳叆鏂瑰悜 涓撻棬澶勭悊浠嶪oTDB鏃跺簭鏁版嵁搴撹鍙栨暟鎹苟鍙戦€佸埌IoT骞冲彴
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/15
 */
@Component("defaultIoTDBDataInputPlugin")
@ConditionalOnMissingBean(name = "iotdbDataInputPlugin")
@Slf4j
public class DefaultIoTDBDataInputPlugin extends AbstractDataInputPlugin {

  @Override
  public PluginInfo getPluginInfo() {
    return PluginInfo.builder()
        .name("榛樿IoTDB鏁版嵁杈撳叆鎻掍欢")
        .version("2.0.0")
        .description("榛樿鐨処oTDB鏃跺簭鏁版嵁搴撴暟鎹緭鍏ュ疄鐜帮紝鏀寔浠嶪oTDB璇诲彇鏃堕棿搴忓垪鏁版嵁骞跺彂閫佸埌IoT骞冲彴")
        .author("gitee.com/LiexIoT")
        .pluginType("IOTDB")
        .supportedResourceTypes(List.of("IOTDB"))
        .dataDirection(PluginInfo.DataDirection.INPUT)
        .category("鏃跺簭鏁版嵁搴?)
        .icon("database")
        .build();
  }

  @Override
  public Boolean testConnection(ResourceConnection connection) {
    try {
      Session session = createSession(connection);
      session.open();
      session.close();
      return true;
    } catch (Exception e) {
      log.error("IoTDB杩炴帴娴嬭瘯澶辫触: {}", e.getMessage(), e);
      return false;
    }
  }

  @Override
  public Boolean validateConfig(DataBridgeConfig config) {
    if (config == null) {
      return false;
    }

    // 楠岃瘉杈撳叆閰嶇疆
    if (config.getConfig() == null || config.getConfig().trim().isEmpty()) {
      return false;
    }

    return true;
  }

  @Override
  public List<SourceScope> getSupportedSourceScopes() {
    return List.of(
        SourceScope.ALL_PRODUCTS, SourceScope.SPECIFIC_PRODUCTS, SourceScope.APPLICATION);
  }

  @Override
  protected void sendToIoTPlatform(Object processedData, DataBridgeConfig config) {
    try {
      // 杩欓噷闇€瑕佸疄鐜板皢澶勭悊鍚庣殑鏁版嵁鍙戦€佸埌IoT骞冲彴鐨勯€昏緫
      // 渚嬪锛氳皟鐢↖oT骞冲彴鐨凙PI銆佸彂閫佸埌娑堟伅闃熷垪绛?      log.debug("鍙戦€両oTDB鏁版嵁鍒癐oT骞冲彴: {}", processedData);

      // 绀轰緥瀹炵幇锛氳繖閲屽彲浠ヨ皟鐢↖oT骞冲彴鐨勬湇鍔?      // iotPlatformService.sendData(processedData, config.getConfig());

    } catch (Exception e) {
      log.error("鍙戦€両oTDB鏁版嵁鍒癐oT骞冲彴澶辫触: {}", e.getMessage(), e);
      throw new RuntimeException("鍙戦€両oTDB鏁版嵁鍒癐oT骞冲彴澶辫触: " + e.getMessage(), e);
    }
  }

  @Override
  protected void processExternalDataWithDefaultLogic(
      Object externalData, DataBridgeConfig config, ResourceConnection connection) {
    try {
      // 榛樿鐨処oTDB鏁版嵁澶勭悊閫昏緫
      log.debug("浣跨敤榛樿閫昏緫澶勭悊IoTDB鏁版嵁: {}", externalData);

      // 杩欓噷鍙互瀹炵幇榛樿鐨勬暟鎹浆鎹㈤€昏緫
      // 渚嬪锛氬皢IoTDB鏌ヨ缁撴灉杞崲涓篒oT璁惧鏁版嵁鏍煎紡

      if (externalData instanceof SessionDataSet) {
        SessionDataSet dataSet = (SessionDataSet) externalData;
        // 澶勭悊鏌ヨ缁撴灉
        processIoTDBQueryResult(dataSet, config);
      }

    } catch (Exception e) {
      log.error("榛樿IoTDB鏁版嵁澶勭悊澶辫触: {}", e.getMessage(), e);
      throw new RuntimeException("榛樿IoTDB鏁版嵁澶勭悊澶辫触: " + e.getMessage(), e);
    }
  }

  /** 澶勭悊IoTDB鏌ヨ缁撴灉 */
  private void processIoTDBQueryResult(SessionDataSet dataSet, DataBridgeConfig config) {
    try {
      // 閬嶅巻鏌ヨ缁撴灉
      while (dataSet.hasNext()) {
        // 鑾峰彇涓嬩竴琛屾暟鎹?        // 杩欓噷闇€瑕佹牴鎹疄闄呯殑IoTDB鏌ヨ缁撴灉缁撴瀯鏉ュ鐞?        log.debug("澶勭悊IoTDB鏌ヨ缁撴灉琛?);

        // 杞崲涓篒oT骞冲彴鏁版嵁鏍煎紡
        // 鍙戦€佸埌IoT骞冲彴
        sendToIoTPlatform(dataSet, config);
      }
    } catch (Exception e) {
      log.error("澶勭悊IoTDB鏌ヨ缁撴灉澶辫触: {}", e.getMessage(), e);
      throw new RuntimeException("澶勭悊IoTDB鏌ヨ缁撴灉澶辫触: " + e.getMessage(), e);
    }
  }

  /** 鍒涘缓IoTDB浼氳瘽 */
  private Session createSession(ResourceConnection connection) {
    Session session =
        new Session.Builder()
            .host(connection.getHost())
            .port(connection.getPort())
            .username(connection.getUsername())
            .password(connection.getPassword())
            .build();

    return session;
  }
}

