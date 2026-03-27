package liexiot.web.ide.debug.plugins.modules.db.dialect;

/**
 * ClickHouse鏂硅█
 *
 * @author mxd
 */
public class ClickhouseDialect extends MySQLDialect {

  @Override
  public boolean match(String jdbcUrl) {
    return jdbcUrl.contains(":clickhouse:");
  }
}

