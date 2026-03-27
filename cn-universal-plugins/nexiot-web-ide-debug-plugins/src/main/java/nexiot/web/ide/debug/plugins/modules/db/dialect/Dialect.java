package liexiot.web.ide.debug.plugins.modules.db.dialect;

import liexiot.web.ide.debug.plugins.modules.db.BoundSql;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.regex.Pattern;

/**
 * 鏁版嵁搴撴柟瑷€鎺ュ彛
 *
 * @author mxd
 */
public interface Dialect {

  Pattern REPLACE_ORDER_BY =
      Pattern.compile(
          "\\s+order\\s+by\\s+[^,\\s]+(\\s+asc|\\s+desc)?(\\s*,\\s*[^,\\s]+(\\s+asc|\\s+desc)?)*\\s*$",
          Pattern.CASE_INSENSITIVE | Pattern.MULTILINE);

  /**
   * 鏍规嵁jdbcUrl鍖归厤
   *
   * @param jdbcUrl jdbc閾炬帴
   * @return 鏄惁鍖归厤
   */
  default boolean match(String jdbcUrl) {
    return false;
  }

  /**
   * 鏍规嵁Connection鍖归厤
   *
   * @param connection jdbc杩炴帴
   * @return 鏄惁鍖归厤
   * @throws SQLException 鍖归厤澶辫触鏃舵姏鍑虹殑寮傚父
   */
  default boolean match(Connection connection) throws SQLException {
    return match(connection.getMetaData().getURL());
  }

  /**
   * 鑾峰彇鏌ユ€绘暟鐨剆ql
   *
   * @param sql 鍘熷SQL
   * @return 鍒嗛〉 count SQL
   */
  default String getCountSql(String sql) {
    return "select count(1) from ( \n"
        + REPLACE_ORDER_BY.matcher(sql).replaceAll("")
        + "\n ) count_";
  }

  /**
   * 鑾峰彇鍒嗛〉sql
   *
   * @param sql 鍘熷SQL
   * @param boundSql boundSql瀵硅薄
   * @param offset 璺宠繃鏉℃暟
   * @param limit 闄愬埗鏉℃暟
   * @return 杩斿洖鍒嗛〉SQL
   */
  String getPageSql(String sql, BoundSql boundSql, long offset, long limit);
}

