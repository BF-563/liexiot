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

package cn.universal.databridge.plugin.influxdb;

import cn.universal.databridge.entity.DataBridgeConfig;
import cn.universal.databridge.entity.PluginInfo;
import cn.universal.databridge.entity.ResourceConnection;
import cn.universal.databridge.plugin.AbstractDataInputPlugin;
import cn.universal.databridge.plugin.SourceScope;
import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.InfluxDBClientFactory;
import com.influxdb.query.FluxTable;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

/**
 * 榛樿InfluxDB鏁版嵁杈撳叆鎻掍欢 - 杈撳叆鏂瑰悜 涓撻棬澶勭悊浠嶪nfluxDB鏃跺簭鏁版嵁搴撹鍙栨暟鎹苟鍙戦€佸埌IoT骞冲彴
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/15
 */
@Component("defaultInfluxDBDataInputPlugin")
@ConditionalOnMissingBean(name = "influxdbDataInputPlugin")
@Slf4j
public class DefaultInfluxDBDataInputPlugin extends AbstractDataInputPlugin {

  @Override
  public PluginInfo getPluginInfo() {
    return PluginInfo.builder()
        .name("榛樿InfluxDB鏁版嵁杈撳叆鎻掍欢")
        .version("2.0.0")
        .description("榛樿鐨処nfluxDB鏃跺簭鏁版嵁搴撴暟鎹緭鍏ュ疄鐜帮紝鏀寔浠嶪nfluxDB璇诲彇鏃堕棿搴忓垪鏁版嵁骞跺彂閫佸埌IoT骞冲彴")
        .author("gitee.com/LiexIoT")
        .pluginType("INFLUXDB")
        .supportedResourceTypes(List.of("INFLUXDB"))
        .dataDirection(PluginInfo.DataDirection.INPUT)
        .category("鏃跺簭鏁版嵁搴?)
        .icon("database")
        .build();
  }

  @Override
  public Boolean testConnection(ResourceConnection connection) {
    try {
      InfluxDBClient client = createInfluxDBClient(connection);
      client.ping();
      client.close();
      return true;
    } catch (Exception e) {
      log.error("InfluxDB杩炴帴娴嬭瘯澶辫触: {}", e.getMessage(), e);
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
      // 渚嬪锛氳皟鐢↖oT骞冲彴鐨凙PI銆佸彂閫佸埌娑堟伅闃熷垪绛?      log.debug("鍙戦€両nfluxDB鏁版嵁鍒癐oT骞冲彴: {}", processedData);

      // 绀轰緥瀹炵幇锛氳繖閲屽彲浠ヨ皟鐢↖oT骞冲彴鐨勬湇鍔?      // iotPlatformService.sendData(processedData, config.getConfig());

    } catch (Exception e) {
      log.error("鍙戦€両nfluxDB鏁版嵁鍒癐oT骞冲彴澶辫触: {}", e.getMessage(), e);
      throw new RuntimeException("鍙戦€両nfluxDB鏁版嵁鍒癐oT骞冲彴澶辫触: " + e.getMessage(), e);
    }
  }

  @Override
  protected void processExternalDataWithDefaultLogic(
      Object externalData, DataBridgeConfig config, ResourceConnection connection) {
    try {
      // 榛樿鐨処nfluxDB鏁版嵁澶勭悊閫昏緫
      log.debug("浣跨敤榛樿閫昏緫澶勭悊InfluxDB鏁版嵁: {}", externalData);

      // 杩欓噷鍙互瀹炵幇榛樿鐨勬暟鎹浆鎹㈤€昏緫
      // 渚嬪锛氬皢InfluxDB鏌ヨ缁撴灉杞崲涓篒oT璁惧鏁版嵁鏍煎紡

      if (externalData instanceof List) {
        @SuppressWarnings("unchecked")
        List<FluxTable> fluxTables = (List<FluxTable>) externalData;
        // 澶勭悊鏌ヨ缁撴灉
        processInfluxDBQueryResult(fluxTables, config);
      }

    } catch (Exception e) {
      log.error("榛樿InfluxDB鏁版嵁澶勭悊澶辫触: {}", e.getMessage(), e);
      throw new RuntimeException("榛樿InfluxDB鏁版嵁澶勭悊澶辫触: " + e.getMessage(), e);
    }
  }

  /** 澶勭悊InfluxDB鏌ヨ缁撴灉 */
  private void processInfluxDBQueryResult(List<FluxTable> fluxTables, DataBridgeConfig config) {
    try {
      // 閬嶅巻鏌ヨ缁撴灉
      for (FluxTable fluxTable : fluxTables) {
        // 澶勭悊姣忎釜琛ㄧ殑鏁版嵁
        fluxTable
            .getRecords()
            .forEach(
                record -> {
                  log.debug("澶勭悊InfluxDB鏌ヨ缁撴灉璁板綍: {}", record);

                  // 杞崲涓篒oT骞冲彴鏁版嵁鏍煎紡
                  // 鍙戦€佸埌IoT骞冲彴
                  sendToIoTPlatform(record, config);
                });
      }
    } catch (Exception e) {
      log.error("澶勭悊InfluxDB鏌ヨ缁撴灉澶辫触: {}", e.getMessage(), e);
      throw new RuntimeException("澶勭悊InfluxDB鏌ヨ缁撴灉澶辫触: " + e.getMessage(), e);
    }
  }

  /** 鍒涘缓InfluxDB瀹㈡埛绔?*/
  private InfluxDBClient createInfluxDBClient(ResourceConnection connection) {
    String url = "http://" + connection.getHost() + ":" + connection.getPort();
    String token = connection.getPassword(); // InfluxDB浣跨敤token浣滀负瀵嗙爜

    return InfluxDBClientFactory.create(url, token.toCharArray());
  }
}

