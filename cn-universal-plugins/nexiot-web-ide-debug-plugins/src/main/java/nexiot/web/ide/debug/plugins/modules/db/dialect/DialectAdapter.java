package liexiot.web.ide.debug.plugins.modules.db.dialect;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 鏂硅█閫傞厤鍣? *
 * @author mxd
 */
public class DialectAdapter {

  private static final Logger logger = LoggerFactory.getLogger(DialectAdapter.class);

  private final List<Dialect> dialectList = new ArrayList<>();

  public DialectAdapter() {
    add(new MySQLDialect());
    add(new OracleDialect());
    add(new PostgreSQLDialect());
    add(new ClickhouseDialect());
    add(new DB2Dialect());
    add(new SQLServerDialect());
    add(new SQLServer2005Dialect());
    add(new DmDialect());
    add(new KingbaseSQLDialect());
  }

  public void add(Dialect dialect) {
    this.dialectList.add(0, dialect);
  }

  public Dialect getDialectFromConnection(Connection connection) {
    for (Dialect dialect : dialectList) {
      try {
        if (dialect.match(connection)) {
          return dialect;
        }
      } catch (SQLException e) {
        logger.debug("鏂硅█{}鍖归厤澶辫触", dialect, e);
      }
    }
    logger.warn("liexiot.ide.debug鍦▄}涓棤娉曡幏鍙杁ialect", connection);
    return null;
  }
}

