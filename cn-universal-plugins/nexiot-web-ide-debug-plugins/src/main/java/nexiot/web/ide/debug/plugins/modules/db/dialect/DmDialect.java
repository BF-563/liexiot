package liexiot.web.ide.debug.plugins.modules.db.dialect;

import liexiot.web.ide.debug.plugins.modules.db.BoundSql;

/**
 * @description: 杈炬ⅵ鏁版嵁搴撴柟瑷€
 * @author: qijiantuoluowang
 * @create: 2020-12-09 19:33
 */
public class DmDialect implements Dialect {

  @Override
  public boolean match(String jdbcUrl) {
    return jdbcUrl.contains(":dm:");
  }

  @Override
  public String getPageSql(String sql, BoundSql boundSql, long offset, long limit) {
    limit = (offset >= 1) ? (offset + limit) : limit;
    boundSql.addParameter(limit);
    boundSql.addParameter(offset);
    return "SELECT * FROM ( SELECT TMP.*, ROWNUM ROW_ID FROM ( \n"
        + sql
        + "\n ) TMP WHERE ROWNUM <= ? ) WHERE ROW_ID > ?";
  }
}

