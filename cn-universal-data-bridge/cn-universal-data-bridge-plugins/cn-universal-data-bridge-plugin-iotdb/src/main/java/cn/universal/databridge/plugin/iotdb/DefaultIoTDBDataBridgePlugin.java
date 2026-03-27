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
import cn.universal.databridge.plugin.AbstractDataOutputPlugin;
import cn.universal.databridge.plugin.SourceScope;
import cn.universal.persistence.base.BaseUPRequest;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.apache.iotdb.session.Session;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

/**
 * 榛樿IoTDB鏁版嵁妗ユ帴鎻掍欢 - 杈撳嚭鏂瑰悜 涓撻棬澶勭悊IoTDB鏃跺簭鏁版嵁搴撶殑鏁版嵁鍐欏叆
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/15
 */
@Component("defaultIoTDBDataBridgePlugin")
@ConditionalOnMissingBean(name = "iotdbDataBridgePlugin")
@Slf4j
public class DefaultIoTDBDataBridgePlugin extends AbstractDataOutputPlugin {

  @Override
  public PluginInfo getPluginInfo() {
    return PluginInfo.builder()
        .name("榛樿IoTDB鏁版嵁妗ユ帴鎻掍欢")
        .version("2.0.0")
        .description("榛樿鐨処oTDB鏃跺簭鏁版嵁搴撴暟鎹ˉ鎺ュ疄鐜帮紝鏀寔楂樻晥鐨勬椂闂村簭鍒楁暟鎹啓鍏ワ紝鏀寔Magic鑴氭湰鑷畾涔夊鐞嗛€昏緫")
        .author("gitee.com/LiexIoT")
        .pluginType("IOTDB")
        .supportedResourceTypes(List.of("IOTDB"))
        .dataDirection(PluginInfo.DataDirection.OUTPUT)
        .category("鏃跺簭鏁版嵁搴?)
        .icon("database")
        .build();
  }

  @Override
  public Boolean testConnection(ResourceConnection connection) {
    try {
      // 浣跨敤Session API娴嬭瘯IoTDB杩炴帴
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

    // 楠岃瘉妯℃澘
    if (config.getTemplate() == null || config.getTemplate().trim().isEmpty()) {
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
  protected void processProcessedData(
      Object processedData,
      BaseUPRequest request,
      DataBridgeConfig config,
      ResourceConnection connection) {
    try {
      Session session = createSession(connection);
      session.open();

      try {
        // 鏍规嵁Magic鑴氭湰杩斿洖鐨勬暟鎹紝鐢熸垚IoTDB鎻掑叆璇彞
        List<String> insertStatements =
            generateIoTDBInsertStatements(processedData, config, request);

        // 鎵归噺鎵ц鎻掑叆璇彞
        for (String statement : insertStatements) {
          session.executeNonQueryStatement(statement);
        }

        log.debug("IoTDB鏁版嵁鎻掑叆鎴愬姛锛岃鍙ユ暟閲? {}", insertStatements.size());

      } finally {
        session.close();
      }

    } catch (Exception e) {
      log.error("澶勭悊IoTDB鏁版嵁澶辫触: {}", e.getMessage(), e);
      throw new RuntimeException("澶勭悊IoTDB鏁版嵁澶辫触: " + e.getMessage(), e);
    }
  }

  @Override
  protected void processTemplateResult(
      String templateResult,
      BaseUPRequest request,
      DataBridgeConfig config,
      ResourceConnection connection) {
    try {
      Session session = createSession(connection);
      session.open();

      try {
        // 鐩存帴鎵ц妯℃澘缁撴灉
        session.executeNonQueryStatement(templateResult);
        log.debug("IoTDB妯℃澘鎵ц鎴愬姛: {}", templateResult);

      } finally {
        session.close();
      }

    } catch (Exception e) {
      log.error("鎵цIoTDB妯℃澘澶辫触: {}", e.getMessage(), e);
      throw new RuntimeException("鎵цIoTDB妯℃澘澶辫触: " + e.getMessage(), e);
    }
  }

  /** 鐢熸垚IoTDB鎻掑叆璇彞 */
  private List<String> generateIoTDBInsertStatements(
      Object processedData, DataBridgeConfig config, BaseUPRequest request) {
    List<String> statements = new java.util.ArrayList<>();

    try {
      String deviceKey =
          request.getIoTDeviceDTO() != null ? request.getIoTDeviceDTO().getDeviceId() : "unknown";
      long timestamp = System.currentTimeMillis(); // 浣跨敤褰撳墠鏃堕棿鎴?
      // 濡傛灉Magic鑴氭湰鐩存帴杩斿洖SQL瀛楃涓?      if (processedData instanceof String) {
        statements.add((String) processedData);
      }
      // 濡傛灉Magic鑴氭湰杩斿洖SQL瀛楃涓插垪琛?      else if (processedData instanceof List) {
        @SuppressWarnings("unchecked")
        List<Object> dataList = (List<Object>) processedData;
        for (Object item : dataList) {
          if (item instanceof String) {
            statements.add((String) item);
          }
        }
      }
      // 濡傛灉Magic鑴氭湰杩斿洖鐨勬槸Map锛屼娇鐢ㄦā鏉跨敓鎴怚oTDB璇彞
      else if (processedData instanceof Map) {
        @SuppressWarnings("unchecked")
        Map<String, Object> dataMap = (Map<String, Object>) processedData;
        String statement = generateIoTDBStatement(deviceKey, timestamp, dataMap, config);
        statements.add(statement);
      }
      // 濡傛灉Magic鑴氭湰杩斿洖鐨勬槸List<Map>锛屼负姣忎釜Map鐢熸垚IoTDB璇彞
      else if (processedData instanceof List) {
        @SuppressWarnings("unchecked")
        List<Object> dataList = (List<Object>) processedData;
        for (Object item : dataList) {
          if (item instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> dataMap = (Map<String, Object>) item;
            String statement = generateIoTDBStatement(deviceKey, timestamp, dataMap, config);
            statements.add(statement);
          }
        }
      } else {
        log.warn(
            "Magic鑴氭湰杩斿洖鐨勬暟鎹被鍨嬩笉鏀寔: {}",
            processedData != null ? processedData.getClass().getSimpleName() : "null");
      }

    } catch (Exception e) {
      log.error("鐢熸垚IoTDB鎻掑叆璇彞澶辫触: {}", e.getMessage(), e);
      throw new RuntimeException("鐢熸垚IoTDB鎻掑叆璇彞澶辫触: " + e.getMessage(), e);
    }

    return statements;
  }

  /** 鐢熸垚IoTDB鎻掑叆璇彞 */
  private String generateIoTDBStatement(
      String deviceKey, long timestamp, Map<String, Object> dataMap, DataBridgeConfig config) {
    StringBuilder statement = new StringBuilder();
    statement.append("INSERT INTO root.device.").append(deviceKey).append(" (timestamp");

    // 娣诲姞娴嬮噺鍊?    for (String key : dataMap.keySet()) {
      statement.append(", ").append(key);
    }

    statement.append(") VALUES (").append(timestamp);

    // 娣诲姞鍊?    for (Object value : dataMap.values()) {
      statement.append(", ").append(formatValue(value));
    }

    statement.append(")");

    return statement.toString();
  }

  /** 鏍煎紡鍖栧€?*/
  private String formatValue(Object value) {
    if (value == null) {
      return "null";
    }

    if (value instanceof String) {
      return "'" + value + "'";
    }

    if (value instanceof Number) {
      return value.toString();
    }

    if (value instanceof Boolean) {
      return value.toString();
    }

    // 鍏朵粬绫诲瀷杞崲涓哄瓧绗︿覆
    return "'" + value.toString() + "'";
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

