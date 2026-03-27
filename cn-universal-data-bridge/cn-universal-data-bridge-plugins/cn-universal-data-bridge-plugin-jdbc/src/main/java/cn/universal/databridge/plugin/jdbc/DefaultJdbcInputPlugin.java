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

package cn.universal.databridge.plugin.jdbc;

import cn.universal.databridge.entity.DataBridgeConfig;
import cn.universal.databridge.entity.PluginInfo;
import cn.universal.databridge.entity.ResourceConnection;
import cn.universal.databridge.plugin.AbstractDataInputPlugin;
import cn.universal.databridge.plugin.SourceScope;
import java.sql.Connection;
import java.util.List;
import javax.sql.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.stereotype.Component;

/**
 * 榛樿JDBC鏁版嵁杈撳叆鎻掍欢 - 杈撳叆鏂瑰悜 鐢ㄦ埛鍙互閫氳繃瀹炵幇鑷繁鐨勬彃浠舵潵瑕嗙洊姝ら粯璁ゅ疄鐜? *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/15
 */
@Component("defaultJdbcInputPlugin")
@ConditionalOnMissingBean(name = "jdbcInputPlugin")
@Slf4j
public class DefaultJdbcInputPlugin extends AbstractDataInputPlugin {

  @Override
  public PluginInfo getPluginInfo() {
    return PluginInfo.builder()
        .name("榛樿JDBC鏁版嵁杈撳叆鎻掍欢")
        .version("2.0.0")
        .description("榛樿鐨凧DBC鏁版嵁杈撳叆瀹炵幇锛屾敮鎸佷粠MySQL銆丳ostgreSQL绛夊叧绯诲瀷鏁版嵁搴撹鍙栨暟鎹苟鍙戦€佸埌IoT骞冲彴")
        .author("gitee.com/LiexIoT")
        .pluginType("JDBC")
        .supportedResourceTypes(List.of("MYSQL", "POSTGRESQL", "H2", "ORACLE", "SQLSERVER"))
        .dataDirection(PluginInfo.DataDirection.INPUT)
        .category("鏁版嵁搴?)
        .icon("database")
        .build();
  }

  @Override
  public Boolean testConnection(ResourceConnection connection) {
    try {
      DataSource dataSource = createDataSource(connection);
      try (Connection conn = dataSource.getConnection()) {
        return conn.isValid(5);
      }
    } catch (Exception e) {
      log.error("JDBC杩炴帴娴嬭瘯澶辫触: {}", e.getMessage(), e);
      return false;
    }
  }

  @Override
  public Boolean validateConfig(DataBridgeConfig config) {
    if (config == null) {
      return false;
    }

    // 楠岃瘉杈撳叆閰嶇疆
    //    if (config.getConfig() == null || config.getConfig().trim().isEmpty()) {
    //      return false;
    //    }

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
      // 渚嬪锛氳皟鐢↖oT骞冲彴鐨凙PI銆佸彂閫佸埌娑堟伅闃熷垪绛?      log.debug("鍙戦€佹暟鎹埌IoT骞冲彴: {}", processedData);

      // 绀轰緥瀹炵幇锛氳繖閲屽彲浠ヨ皟鐢↖oT骞冲彴鐨勬湇鍔?      // iotPlatformService.sendData(processedData, config.getConfig());

    } catch (Exception e) {
      log.error("鍙戦€佹暟鎹埌IoT骞冲彴澶辫触: {}", e.getMessage(), e);
      throw new RuntimeException("鍙戦€佹暟鎹埌IoT骞冲彴澶辫触: " + e.getMessage(), e);
    }
  }

  /** 鍒涘缓鏁版嵁婧?*/
  private DataSource createDataSource(ResourceConnection connection) {
    DriverManagerDataSource dataSource = new DriverManagerDataSource();

    // 鏍规嵁鏁版嵁搴撶被鍨嬭缃┍鍔?    String driverClassName = getDriverClassName(connection.getType().name());
    dataSource.setDriverClassName(driverClassName);

    // 鏋勫缓杩炴帴URL
    String url = buildConnectionUrl(connection);
    dataSource.setUrl(url);
    dataSource.setUsername(connection.getUsername());
    dataSource.setPassword(connection.getPassword());

    return dataSource;
  }

  /** 鑾峰彇椹卞姩绫诲悕 */
  private String getDriverClassName(String dbType) {
    return switch (dbType.toUpperCase()) {
      case "MYSQL" -> "com.mysql.cj.jdbc.Driver";
      case "POSTGRESQL" -> "org.postgresql.Driver";
      case "H2" -> "org.h2.Driver";
      case "ORACLE" -> "oracle.jdbc.driver.OracleDriver";
      case "SQLSERVER" -> "com.microsoft.sqlserver.jdbc.SQLServerDriver";
      default -> throw new IllegalArgumentException("涓嶆敮鎸佺殑鏁版嵁搴撶被鍨? " + dbType);
    };
  }

  /** 鏋勫缓杩炴帴URL */
  private String buildConnectionUrl(ResourceConnection connection) {
    String dbType = connection.getType().name().toLowerCase();
    String host = connection.getHost();
    Integer port = connection.getPort();
    String databaseName = connection.getDatabaseName();

    return switch (dbType) {
      case "mysql" ->
          String.format(
              "jdbc:mysql://%s:%d/%s?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai",
              host, port, databaseName);
      case "postgresql" -> String.format("jdbc:postgresql://%s:%d/%s", host, port, databaseName);
      case "h2" -> String.format("jdbc:h2:tcp://%s:%d/%s", host, port, databaseName);
      case "oracle" -> String.format("jdbc:oracle:thin:@%s:%d:%s", host, port, databaseName);
      case "sqlserver" ->
          String.format("jdbc:sqlserver://%s:%d;databaseName=%s;characterEncoding=UTF-8", host, port, databaseName);
      default -> throw new IllegalArgumentException("涓嶆敮鎸佺殑鏁版嵁搴撶被鍨? " + dbType);
    };
  }
}

