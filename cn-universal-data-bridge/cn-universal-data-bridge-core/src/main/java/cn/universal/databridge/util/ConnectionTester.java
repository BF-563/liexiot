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

package cn.universal.databridge.util;

import cn.hutool.db.ds.simple.SimpleDataSource;
import cn.hutool.json.JSONUtil;
import cn.universal.databridge.entity.ResourceConnection;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URL;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.ListTopicsResult;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.springframework.stereotype.Component;

/**
 * 杩炴帴娴嬭瘯鍣?鏀寔澶氱绫诲瀷鐨勮繛鎺ユ祴璇曪細MySQL銆並afka銆丮QTT銆丠TTP绛? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@Component
@Slf4j
public class ConnectionTester {

  /**
   * 娴嬭瘯杩炴帴
   *
   * @param connection 璧勬簮杩炴帴閰嶇疆
   * @return 娴嬭瘯缁撴灉
   */
  public ConnectionTestResult testConnection(ResourceConnection connection) {
    if (connection == null) {
      return ConnectionTestResult.failure("杩炴帴閰嶇疆涓嶈兘涓虹┖");
    }
    try {
      switch (connection.getType()) {
        case MYSQL:
          return testMySQLConnection(connection);
        case POSTGRESQL:
          return testPostgreSQLConnection(connection);
        case H2:
          return testH2Connection(connection);
        case ORACLE:
          return testOracleConnection(connection);
        case SQLSERVER:
          return testSQLServerConnection(connection);
        case KAFKA:
          return testKafkaConnection(connection);
        case MQTT:
          return testMqttConnection(connection);
        case HTTP:
          return testHttpConnection(connection);
        case REDIS:
          return testRedisConnection(connection);
        case IOTDB:
          return testIoTDBConnection(connection);
        case INFLUXDB:
          return testInfluxDBConnection(connection);
        case ELASTICSEARCH:
          return testElasticsearchConnection(connection);
        default:
          return ConnectionTestResult.failure("涓嶆敮鎸佺殑杩炴帴绫诲瀷: " + connection.getType());
      }
    } catch (Exception e) {
      log.error(
          "娴嬭瘯杩炴帴澶辫触锛岀被鍨? {}, 涓绘満: {}:{}",
          connection.getType(),
          connection.getHost(),
          connection.getPort(),
          e);
      return ConnectionTestResult.failure("杩炴帴娴嬭瘯寮傚父: " + e.getMessage());
    }
  }

  /** 娴嬭瘯MySQL杩炴帴 */
  private ConnectionTestResult testMySQLConnection(ResourceConnection connection) {
    try {
      // 鏋勫缓JDBC URL
      String jdbcUrl =
          String.format(
              "jdbc:mysql://%s:%d/%s?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true",
              connection.getHost(), connection.getPort(), connection.getDatabaseName());

      // 鍒涘缓鏁版嵁婧?      try (SimpleDataSource dataSource =
          new SimpleDataSource(jdbcUrl, connection.getUsername(), connection.getPassword())) {
        // 娴嬭瘯杩炴帴
        try (Connection conn = dataSource.getConnection()) {
          // 鎵ц绠€鍗曟煡璇㈤獙璇佽繛鎺?          conn.createStatement().executeQuery("SELECT 1");
          return ConnectionTestResult.success("MySQL杩炴帴娴嬭瘯鎴愬姛");
        }
      }
    } catch (SQLException e) {
      log.error("MySQL杩炴帴娴嬭瘯澶辫触", e);
      return ConnectionTestResult.failure("MySQL杩炴帴澶辫触: " + e.getMessage());
    }
  }

  /** 娴嬭瘯PostgreSQL杩炴帴 */
  private ConnectionTestResult testPostgreSQLConnection(ResourceConnection connection) {
    try {
      String jdbcUrl =
          String.format(
              "jdbc:postgresql://%s:%d/%s",
              connection.getHost(), connection.getPort(), connection.getDatabaseName());

      try (SimpleDataSource dataSource =
          new SimpleDataSource(jdbcUrl, connection.getUsername(), connection.getPassword())) {
        try (Connection conn = dataSource.getConnection()) {
          conn.createStatement().executeQuery("SELECT 1");
          return ConnectionTestResult.success("PostgreSQL杩炴帴娴嬭瘯鎴愬姛");
        }
      }
    } catch (SQLException e) {
      log.error("PostgreSQL杩炴帴娴嬭瘯澶辫触", e);
      return ConnectionTestResult.failure("PostgreSQL杩炴帴澶辫触: " + e.getMessage());
    }
  }

  /** 娴嬭瘯H2杩炴帴 */
  private ConnectionTestResult testH2Connection(ResourceConnection connection) {
    try {
      String jdbcUrl =
          String.format(
              "jdbc:h2:tcp://%s:%d/%s",
              connection.getHost(), connection.getPort(), connection.getDatabaseName());

      try (SimpleDataSource dataSource =
          new SimpleDataSource(jdbcUrl, connection.getUsername(), connection.getPassword())) {
        try (Connection conn = dataSource.getConnection()) {
          conn.createStatement().executeQuery("SELECT 1");
          return ConnectionTestResult.success("H2杩炴帴娴嬭瘯鎴愬姛");
        }
      }
    } catch (SQLException e) {
      log.error("H2杩炴帴娴嬭瘯澶辫触", e);
      return ConnectionTestResult.failure("H2杩炴帴澶辫触: " + e.getMessage());
    }
  }

  /** 娴嬭瘯Oracle杩炴帴 */
  private ConnectionTestResult testOracleConnection(ResourceConnection connection) {
    try {
      // Oracle浣跨敤SID鎴朣ervice Name
      String jdbcUrl =
          String.format(
              "jdbc:oracle:thin:@%s:%d:%s",
              connection.getHost(), connection.getPort(), connection.getDatabaseName());

      try (SimpleDataSource dataSource =
          new SimpleDataSource(jdbcUrl, connection.getUsername(), connection.getPassword())) {
        try (Connection conn = dataSource.getConnection()) {
          conn.createStatement().executeQuery("SELECT 1 FROM DUAL");
          return ConnectionTestResult.success("Oracle杩炴帴娴嬭瘯鎴愬姛");
        }
      }
    } catch (SQLException e) {
      log.error("Oracle杩炴帴娴嬭瘯澶辫触", e);
      return ConnectionTestResult.failure("Oracle杩炴帴澶辫触: " + e.getMessage());
    }
  }

  /** 娴嬭瘯SQL Server杩炴帴 */
  private ConnectionTestResult testSQLServerConnection(ResourceConnection connection) {
    try {
      // SQL Server杩炴帴URL锛屾坊鍔爀ncrypt=false鍜宼rustServerCertificate=true浠ラ伩鍏峉SL璇佷功楠岃瘉闂
      String jdbcUrl =
          String.format(
              "jdbc:sqlserver://%s:%d;databaseName=%s;encrypt=false;trustServerCertificate=true;characterEncoding=UTF-8",
              connection.getHost(), connection.getPort(), connection.getDatabaseName());

      try (SimpleDataSource dataSource =
          new SimpleDataSource(jdbcUrl, connection.getUsername(), connection.getPassword())) {
        try (Connection conn = dataSource.getConnection()) {
          conn.createStatement().executeQuery("SELECT 1");
          return ConnectionTestResult.success("SQL Server杩炴帴娴嬭瘯鎴愬姛");
        }
      }
    } catch (SQLException e) {
      log.error("SQL Server杩炴帴娴嬭瘯澶辫触", e);
      return ConnectionTestResult.failure("SQL Server杩炴帴澶辫触: " + e.getMessage());
    }
  }

  /** 娴嬭瘯Kafka杩炴帴 */
  private ConnectionTestResult testKafkaConnection(ResourceConnection connection) {
    Properties props = new Properties();
    props.put(
        AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG,
        connection.getHost() + ":" + connection.getPort());
    props.put(AdminClientConfig.REQUEST_TIMEOUT_MS_CONFIG, 5000);
    props.put(AdminClientConfig.CONNECTIONS_MAX_IDLE_MS_CONFIG, 10000);

    // 濡傛灉鏈夋墿灞曢厤缃紝瑙ｆ瀽骞跺簲鐢?    if (connection.getExtraConfig() != null && !connection.getExtraConfig().trim().isEmpty()) {
      try {
        @SuppressWarnings("unchecked")
        Map<String, Object> extraConfig = JSONUtil.toBean(connection.getExtraConfig(), Map.class);
        extraConfig.forEach((key, value) -> props.put(key, value.toString()));
      } catch (Exception e) {
        log.warn("瑙ｆ瀽Kafka鎵╁睍閰嶇疆澶辫触", e);
      }
    }

    try (AdminClient adminClient = AdminClient.create(props)) {
      // 灏濊瘯鍒楀嚭topics鏉ラ獙璇佽繛鎺?      ListTopicsResult result = adminClient.listTopics();
      result.names().get(5, TimeUnit.SECONDS);
      return ConnectionTestResult.success("Kafka杩炴帴娴嬭瘯鎴愬姛");
    } catch (Exception e) {
      log.error("Kafka杩炴帴娴嬭瘯澶辫触", e);
      return ConnectionTestResult.failure("Kafka杩炴帴澶辫触: " + e.getMessage());
    }
  }

  /** 娴嬭瘯MQTT杩炴帴 */
  private ConnectionTestResult testMqttConnection(ResourceConnection connection) {
    try {
      String brokerUrl = "tcp://" + connection.getHost() + ":" + connection.getPort();
      String clientId = "test_client_" + System.currentTimeMillis();

      MqttClient client = new MqttClient(brokerUrl, clientId);

      MqttConnectOptions options = new MqttConnectOptions();
      options.setCleanSession(true);
      options.setConnectionTimeout(10);
      options.setKeepAliveInterval(60);

      // 濡傛灉鏈夌敤鎴峰悕瀵嗙爜
      if (connection.getUsername() != null && !connection.getUsername().trim().isEmpty()) {
        options.setUserName(connection.getUsername());
        options.setPassword(connection.getPassword().toCharArray());
      }

      // 濡傛灉鏈夋墿灞曢厤缃紝瑙ｆ瀽骞跺簲鐢?      if (connection.getExtraConfig() != null && !connection.getExtraConfig().trim().isEmpty()) {
        try {
          @SuppressWarnings("unchecked")
          Map<String, Object> extraConfig = JSONUtil.toBean(connection.getExtraConfig(), Map.class);
          if (extraConfig.containsKey("cleanSession")) {
            options.setCleanSession((Boolean) extraConfig.get("cleanSession"));
          }
          if (extraConfig.containsKey("keepAliveInterval")) {
            options.setKeepAliveInterval(
                ((Number) extraConfig.get("keepAliveInterval")).intValue());
          }
        } catch (Exception e) {
          log.warn("瑙ｆ瀽MQTT鎵╁睍閰嶇疆澶辫触", e);
        }
      }

      client.connect(options);
      client.disconnect();
      client.close();

      return ConnectionTestResult.success("MQTT杩炴帴娴嬭瘯鎴愬姛");
    } catch (MqttException e) {
      log.error("MQTT杩炴帴娴嬭瘯澶辫触", e);
      return ConnectionTestResult.failure("MQTT杩炴帴澶辫触: " + e.getMessage());
    }
  }

  /** 娴嬭瘯HTTP杩炴帴 */
  private ConnectionTestResult testHttpConnection(ResourceConnection connection) {
    try {
      String url = "http://" + connection.getHost() + ":" + connection.getPort();

      // 濡傛灉鏈夋暟鎹簱鍚嶏紙瀹為檯鏄姹傝矾寰勶級锛屾坊鍔犲埌URL
      if (connection.getDatabaseName() != null && !connection.getDatabaseName().trim().isEmpty()) {
        if (!connection.getDatabaseName().startsWith("/")) {
          url += "/";
        }
        url += connection.getDatabaseName();
      }

      @SuppressWarnings("deprecation")
      HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
      conn.setRequestMethod("GET");
      conn.setConnectTimeout(5000);
      conn.setReadTimeout(5000);

      // 濡傛灉鏈夋墿灞曢厤缃紝瑙ｆ瀽骞跺簲鐢╤eaders
      if (connection.getExtraConfig() != null && !connection.getExtraConfig().trim().isEmpty()) {
        try {
          @SuppressWarnings("unchecked")
          Map<String, Object> extraConfig = JSONUtil.toBean(connection.getExtraConfig(), Map.class);
          if (extraConfig.containsKey("headers")) {
            @SuppressWarnings("unchecked")
            Map<String, String> headers = (Map<String, String>) extraConfig.get("headers");
            headers.forEach(conn::setRequestProperty);
          }
        } catch (Exception e) {
          log.warn("瑙ｆ瀽HTTP鎵╁睍閰嶇疆澶辫触", e);
        }
      }

      int responseCode = conn.getResponseCode();
      conn.disconnect();

      // HTTP鐘舵€佺爜200-299琛ㄧず鎴愬姛
      if (responseCode >= 200 && responseCode < 300) {
        return ConnectionTestResult.success("HTTP杩炴帴娴嬭瘯鎴愬姛锛岀姸鎬佺爜: " + responseCode);
      } else {
        return ConnectionTestResult.failure("HTTP杩炴帴澶辫触锛岀姸鎬佺爜: " + responseCode);
      }
    } catch (IOException e) {
      log.error("HTTP杩炴帴娴嬭瘯澶辫触", e);
      return ConnectionTestResult.failure("HTTP杩炴帴澶辫触: " + e.getMessage());
    }
  }

  /** 娴嬭瘯Redis杩炴帴 */
  private ConnectionTestResult testRedisConnection(ResourceConnection connection) {
    try (Socket socket = new Socket()) {
      socket.connect(new InetSocketAddress(connection.getHost(), connection.getPort()), 5000);

      // 绠€鍗曠殑Redis PING鍛戒护娴嬭瘯
      socket.getOutputStream().write("PING\r\n".getBytes());
      byte[] buffer = new byte[1024];
      int bytesRead = socket.getInputStream().read(buffer);
      String response = new String(buffer, 0, bytesRead);

      if (response.startsWith("+PONG")) {
        return ConnectionTestResult.success("Redis杩炴帴娴嬭瘯鎴愬姛");
      } else {
        return ConnectionTestResult.failure("Redis杩炴帴澶辫触锛屽搷搴? " + response);
      }
    } catch (IOException e) {
      log.error("Redis杩炴帴娴嬭瘯澶辫触", e);
      return ConnectionTestResult.failure("Redis杩炴帴澶辫触: " + e.getMessage());
    }
  }

  /** 娴嬭瘯IoTDB杩炴帴 */
  private ConnectionTestResult testIoTDBConnection(ResourceConnection connection) {
    try {
      // IoTDB浣跨敤JDBC杩炴帴锛岀被浼糓ySQL
      String jdbcUrl =
          String.format(
              "jdbc:iotdb://%s:%d/%s",
              connection.getHost(), connection.getPort(), connection.getDatabaseName());

      try (SimpleDataSource dataSource =
          new SimpleDataSource(jdbcUrl, connection.getUsername(), connection.getPassword())) {
        try (Connection conn = dataSource.getConnection()) {
          conn.createStatement().executeQuery("SHOW DATABASES");
          return ConnectionTestResult.success("IoTDB杩炴帴娴嬭瘯鎴愬姛");
        }
      }
    } catch (SQLException e) {
      log.error("IoTDB杩炴帴娴嬭瘯澶辫触", e);
      return ConnectionTestResult.failure("IoTDB杩炴帴澶辫触: " + e.getMessage());
    }
  }

  /** 娴嬭瘯InfluxDB杩炴帴 */
  private ConnectionTestResult testInfluxDBConnection(ResourceConnection connection) {
    try {
      // InfluxDB浣跨敤HTTP API
      String url = "http://" + connection.getHost() + ":" + connection.getPort() + "/ping";

      @SuppressWarnings("deprecation")
      HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
      conn.setRequestMethod("GET");
      conn.setConnectTimeout(5000);
      conn.setReadTimeout(5000);

      int responseCode = conn.getResponseCode();
      conn.disconnect();

      if (responseCode == 204) { // InfluxDB ping杩斿洖204
        return ConnectionTestResult.success("InfluxDB杩炴帴娴嬭瘯鎴愬姛");
      } else {
        return ConnectionTestResult.failure("InfluxDB杩炴帴澶辫触锛岀姸鎬佺爜: " + responseCode);
      }
    } catch (IOException e) {
      log.error("InfluxDB杩炴帴娴嬭瘯澶辫触", e);
      return ConnectionTestResult.failure("InfluxDB杩炴帴澶辫触: " + e.getMessage());
    }
  }

  /** 娴嬭瘯Elasticsearch杩炴帴 */
  private ConnectionTestResult testElasticsearchConnection(ResourceConnection connection) {
    try {
      String url =
          "http://" + connection.getHost() + ":" + connection.getPort() + "/_cluster/health";

      @SuppressWarnings("deprecation")
      HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
      conn.setRequestMethod("GET");
      conn.setConnectTimeout(5000);
      conn.setReadTimeout(5000);
      conn.setRequestProperty("Content-Type", "application/json");

      int responseCode = conn.getResponseCode();
      conn.disconnect();

      if (responseCode == 200) {
        return ConnectionTestResult.success("Elasticsearch杩炴帴娴嬭瘯鎴愬姛");
      } else {
        return ConnectionTestResult.failure("Elasticsearch杩炴帴澶辫触锛岀姸鎬佺爜: " + responseCode);
      }
    } catch (IOException e) {
      log.error("Elasticsearch杩炴帴娴嬭瘯澶辫触", e);
      return ConnectionTestResult.failure("Elasticsearch杩炴帴澶辫触: " + e.getMessage());
    }
  }

  /** 杩炴帴娴嬭瘯缁撴灉 */
  public static class ConnectionTestResult {
    private final boolean success;
    private final String message;
    private final long timestamp;

    private ConnectionTestResult(boolean success, String message) {
      this.success = success;
      this.message = message;
      this.timestamp = System.currentTimeMillis();
    }

    public static ConnectionTestResult success(String message) {
      return new ConnectionTestResult(true, message);
    }

    public static ConnectionTestResult failure(String message) {
      return new ConnectionTestResult(false, message);
    }

    public boolean isSuccess() {
      return success;
    }

    public String getMessage() {
      return message;
    }

    public long getTimestamp() {
      return timestamp;
    }
  }
}

