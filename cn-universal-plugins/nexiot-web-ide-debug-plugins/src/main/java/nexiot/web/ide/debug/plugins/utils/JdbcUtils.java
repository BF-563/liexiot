package liexiot.web.ide.debug.plugins.utils;

import liexiot.web.ide.debug.plugins.core.exception.MagicAPIException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.jdbc.DatabaseDriver;

public class JdbcUtils {

  private static final Logger logger = LoggerFactory.getLogger(JdbcUtils.class);

  public static Connection getConnection(
      String driver, String url, String username, String password) {
    try {
      if (StringUtils.isBlank(driver)) {
        driver = DatabaseDriver.fromJdbcUrl(url).getDriverClassName();
        if (StringUtils.isBlank(driver)) {
          throw new MagicAPIException("鏃犳硶浠巙rl涓幏寰楅┍鍔ㄧ被");
        }
      }
      Class.forName(driver);
    } catch (ClassNotFoundException e) {
      throw new MagicAPIException("鎵句笉鍒伴┍鍔細" + driver);
    }
    try {
      return DriverManager.getConnection(url, username, password);
    } catch (SQLException e) {
      logger.error("鑾峰彇Jdbc閾炬帴澶辫触", e);
      throw new MagicAPIException("鑾峰彇Jdbc閾炬帴澶辫触锛? + e.getMessage());
    }
  }

  public static void close(Connection connection) {
    try {
      connection.close();
    } catch (Exception ignored) {

    }
  }
}

