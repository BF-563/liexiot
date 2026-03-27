/// *
// *
// * Copyright (c) 2025, LiexIoT. All Rights Reserved.
// *
// * @Description: 鏈枃浠剁敱 gitee.com/LiexIoT 寮€鍙戝苟鎷ユ湁鐗堟潈锛屾湭缁忔巿鏉冧弗绂佹搮鑷晢鐢ㄣ€佸鍒舵垨浼犳挱銆?// * @Author: gitee.com/LiexIoT
// * @Email: wo8335224@gmail.com
// * @Wechat: outlookFil
// *
// *
// */
//
// package cn.universal.databridge.plugin.jdbc;
//
// import cn.universal.databridge.entity.DataBridgeConfig;
// import cn.universal.databridge.entity.PluginInfo;
// import cn.universal.databridge.entity.ResourceConnection;
// import cn.universal.databridge.enums.PluginStatus;
// import cn.universal.databridge.plugin.DataBridgePlugin;
// import cn.universal.databridge.plugin.SourceScope;
// import java.sql.Connection;
// import java.util.List;
// import javax.sql.DataSource;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
// import org.springframework.jdbc.datasource.DriverManagerDataSource;
// import org.springframework.stereotype.Component;
//
/// **
// * 鐢ㄦ埛鑷畾涔塉DBC鏁版嵁妗ユ帴鎻掍欢绀轰緥 杩欎釜鎻掍欢浼氳鐩栭粯璁ょ殑JDBC鎻掍欢瀹炵幇
// *
// * <p>浣跨敤鏂瑰紡锛?1. 鍦ㄩ厤缃枃浠朵腑璁剧疆锛歞atabridge.plugins.jdbc.custom.enabled=true 2.
// * 鎴栬€呯洿鎺ヤ娇鐢ˊComponent("jdbcDataBridgePlugin")鏉ヨ鐩栭粯璁ゅ疄鐜?// *
// * @version 2.0 @Author gitee.com/LiexIoT
// * @since 2025/1/15
// */
// @Component("jdbcDataBridgePlugin")
// @ConditionalOnProperty(
//    prefix = "databridge.plugins.jdbc.custom",
//    name = "enabled",
//    havingValue = "true",
//    matchIfMissing = false)
// @Slf4j
// public class CustomJdbcDataBridgePlugin implements DataBridgePlugin {
//
//  private PluginStatus status = PluginStatus.INITIALIZING;
//
//  @Override
//  public PluginInfo getPluginInfo() {
//    return PluginInfo.builder()
//        .name("鑷畾涔塉DBC鏁版嵁妗ユ帴鎻掍欢")
//        .version("2.0.0")
//        .description("鐢ㄦ埛鑷畾涔夌殑JDBC鏁版嵁妗ユ帴瀹炵幇锛屾敮鎸佹洿澶嶆潅鐨勪笟鍔￠€昏緫")
//        .author("鐢ㄦ埛")
//        .pluginType("JDBC")
//        .supportedResourceTypes(List.of("MYSQL", "POSTGRESQL", "H2", "ORACLE", "SQLSERVER"))
//        .dataDirection(PluginInfo.DataDirection.BIDIRECTIONAL)
//        .category("鏁版嵁搴?)
//        .icon("database")
//        .build();
//  }
//
//  @Override
//  public Boolean testConnection(ResourceConnection connection) {
//    try {
//      DataSource dataSource = createDataSource(connection);
//      try (Connection conn = dataSource.getConnection()) {
//        return conn.isValid(5);
//      }
//    } catch (Exception e) {
//      log.error("鑷畾涔塉DBC杩炴帴娴嬭瘯澶辫触: {}", e.getMessage(), e);
//      return false;
//    }
//  }
//
//  @Override
//  public Boolean validateConfig(DataBridgeConfig config) {
//    return Boolean.TRUE;
//  }
//
//  @Override
//  public List<SourceScope> getSupportedSourceScopes() {
//    return List.of(
//        SourceScope.ALL_PRODUCTS, SourceScope.SPECIFIC_PRODUCTS, SourceScope.APPLICATION);
//  }
//
//  /** 鍒涘缓鏁版嵁婧?*/
//  private DataSource createDataSource(ResourceConnection connection) {
//    DriverManagerDataSource dataSource = new DriverManagerDataSource();
//
//    // 鏍规嵁鏁版嵁搴撶被鍨嬭缃┍鍔?//    String driverClassName = getDriverClassName(connection.getType().name());
//    dataSource.setDriverClassName(driverClassName);
//
//    // 鏋勫缓杩炴帴URL
//    String url = buildConnectionUrl(connection);
//    dataSource.setUrl(url);
//    dataSource.setUsername(connection.getUsername());
//    dataSource.setPassword(connection.getPassword());
//
//    return dataSource;
//  }
//
//  /** 鑾峰彇椹卞姩绫诲悕 */
//  private String getDriverClassName(String dbType) {
//    return switch (dbType.toUpperCase()) {
//      case "MYSQL" -> "com.mysql.cj.jdbc.Driver";
//      case "POSTGRESQL" -> "org.postgresql.Driver";
//      case "H2" -> "org.h2.Driver";
//      case "ORACLE" -> "oracle.jdbc.driver.OracleDriver";
//      case "SQLSERVER" -> "com.microsoft.sqlserver.jdbc.SQLServerDriver";
//      default -> throw new IllegalArgumentException("涓嶆敮鎸佺殑鏁版嵁搴撶被鍨? " + dbType);
//    };
//  }
//
//  /** 鏋勫缓杩炴帴URL */
//  private String buildConnectionUrl(ResourceConnection connection) {
//    String dbType = connection.getType().name().toLowerCase();
//    String host = connection.getHost();
//    Integer port = connection.getPort();
//    String databaseName = connection.getDatabaseName();
//
//    return switch (dbType) {
//      case "mysql" ->
//          String.format(
//
// "jdbc:mysql://%s:%d/%s?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai",
//              host, port, databaseName);
//      case "postgresql" -> String.format("jdbc:postgresql://%s:%d/%s", host, port, databaseName);
//      case "h2" -> String.format("jdbc:h2:tcp://%s:%d/%s", host, port, databaseName);
//      case "oracle" -> String.format("jdbc:oracle:thin:@%s:%d:%s", host, port, databaseName);
//      case "sqlserver" ->
//          String.format("jdbc:sqlserver://%s:%d;databaseName=%s", host, port, databaseName);
//      default -> throw new IllegalArgumentException("涓嶆敮鎸佺殑鏁版嵁搴撶被鍨? " + dbType);
//    };
//  }
// }

