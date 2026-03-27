package liexiot.web.ide.debug.plugins.datasource.model;

import liexiot.web.ide.debug.plugins.core.exception.MagicAPIException;
import liexiot.web.ide.debug.plugins.modules.db.dialect.Dialect;
import liexiot.web.ide.debug.plugins.modules.db.dialect.DialectAdapter;
import liexiot.web.ide.debug.plugins.utils.Assert;
import liexiot.web.ide.debug.plugins.utils.IoUtils;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DataSourceUtils;

/**
 * 鍔ㄦ€佹暟鎹簮瀵硅薄
 *
 * @author mxd
 */
public class MagicDynamicDataSource {

  private static final Logger logger = LoggerFactory.getLogger(MagicDynamicDataSource.class);

  private final Map<String, DataSourceNode> dataSourceMap = new HashMap<>();

  /** 娉ㄥ唽榛樿鏁版嵁婧?*/
  public void put(DataSource dataSource) {
    put(null, dataSource);
  }

  /**
   * 娉ㄥ唽鏁版嵁婧愶紙鍙互杩愯鏃舵敞鍐岋級
   *
   * @param dataSourceKey 鏁版嵁婧怟ey
   */
  public void put(String dataSourceKey, DataSource dataSource) {
    put(dataSourceKey, dataSource, -1);
  }

  /**
   * 娉ㄥ唽鏁版嵁婧愶紙鍙互杩愯鏃舵敞鍐岋級
   *
   * @param dataSourceKey 鏁版嵁婧怟ey
   * @param maxRows 鏈€澶ц繑鍥炶鏁?   */
  public void put(String dataSourceKey, DataSource dataSource, int maxRows) {
    put(null, dataSourceKey, dataSourceKey, dataSource, maxRows);
  }

  /**
   * 娉ㄥ唽鏁版嵁婧愶紙鍙互杩愯鏃舵敞鍐岋級
   *
   * @param id 鏁版嵁婧怚D
   * @param dataSourceKey 鏁版嵁婧怟ey
   * @param datasourceName 鏁版嵁婧愬悕绉?   */
  public void put(
      String id, String dataSourceKey, String datasourceName, DataSource dataSource, int maxRows) {
    if (dataSourceKey == null) {
      dataSourceKey = "";
    }
    logger.info("娉ㄥ唽鏁版嵁婧愶細{}", StringUtils.isNotBlank(dataSourceKey) ? dataSourceKey : "default");
    DataSourceNode node =
        this.dataSourceMap.put(
            dataSourceKey,
            new DataSourceNode(dataSource, dataSourceKey, datasourceName, id, maxRows));
    if (node != null) {
      node.close();
    }
    if (id != null) {
      String finalDataSourceKey = dataSourceKey;
      this.dataSourceMap.entrySet().stream()
          .filter(
              it ->
                  id.equals(it.getValue().getId())
                      && !finalDataSourceKey.equals(it.getValue().getKey()))
          .findFirst()
          .ifPresent(
              it -> {
                logger.info("绉婚櫎鏃ф暟鎹簮:{}", it.getValue().getKey());
                this.dataSourceMap.remove(it.getValue().getKey()).close();
              });
    }
  }

  /** 鑾峰彇鍏ㄩ儴鏁版嵁婧?*/
  public List<String> datasources() {
    return new ArrayList<>(this.dataSourceMap.keySet());
  }

  public boolean isEmpty() {
    return this.dataSourceMap.isEmpty();
  }

  /** 鑾峰彇鍏ㄩ儴鏁版嵁婧?*/
  public Collection<DataSourceNode> datasourceNodes() {
    return this.dataSourceMap.values();
  }

  /**
   * 鍒犻櫎鏁版嵁婧?   *
   * @param datasourceKey 鏁版嵁婧怟ey
   */
  public boolean delete(String datasourceKey) {
    boolean result = false;
    // 妫€鏌ュ弬鏁版槸鍚﹀悎娉?    if (datasourceKey != null && !datasourceKey.isEmpty()) {
      DataSourceNode node = this.dataSourceMap.remove(datasourceKey);
      result = node != null;
      if (result) {
        node.close();
      }
    }
    logger.info("鍒犻櫎鏁版嵁婧愶細{}:{}", datasourceKey, result ? "鎴愬姛" : "澶辫触");
    return result;
  }

  /** 鑾峰彇榛樿鏁版嵁婧?*/
  public DataSourceNode getDataSource() {
    return getDataSource(null);
  }

  /**
   * 鑾峰彇鏁版嵁婧?   *
   * @param datasourceKey 鏁版嵁婧怟ey
   */
  public DataSourceNode getDataSource(String datasourceKey) {
    if (datasourceKey == null) {
      datasourceKey = "";
    }
    DataSourceNode dataSourceNode = dataSourceMap.get(datasourceKey);
    Assert.isNotNull(dataSourceNode, String.format("鎵句笉鍒版暟鎹簮%s", datasourceKey));
    return dataSourceNode;
  }

  /** 璁剧疆榛樿鏁版嵁婧?*/
  public void setDefault(DataSource dataSource) {
    put(dataSource);
  }

  /**
   * 璁剧疆榛樿鏁版嵁婧?   *
   * @param maxRows 鏈€澶ц繑鍥炶鏁?   */
  public void setDefault(DataSource dataSource, int maxRows) {
    put(null, null, null, dataSource, maxRows);
  }

  public void add(String dataSourceKey, DataSource dataSource) {
    put(dataSourceKey, dataSource);
  }

  public void add(String dataSourceKey, DataSource dataSource, int maxRows) {
    put(null, dataSourceKey, dataSourceKey, dataSource, maxRows);
  }

  public static class DataSourceNode {

    private final String id;

    private final String key;

    private final String name;

    /** 浜嬪姟绠＄悊鍣?*/
    private final DataSourceTransactionManager dataSourceTransactionManager;

    private final JdbcTemplate jdbcTemplate;

    private final DataSource dataSource;

    private Dialect dialect;

    DataSourceNode(DataSource dataSource, String key, String name, String id, int maxRows) {
      this.dataSource = dataSource;
      this.key = key;
      this.name = name;
      this.id = id;
      this.dataSourceTransactionManager = new DataSourceTransactionManager(this.dataSource);
      this.jdbcTemplate = new JdbcTemplate(dataSource);
      this.jdbcTemplate.setMaxRows(maxRows);
    }

    public String getId() {
      return id;
    }

    public String getName() {
      return name;
    }

    public String getKey() {
      return key;
    }

    public JdbcTemplate getJdbcTemplate() {
      return this.jdbcTemplate;
    }

    public DataSourceTransactionManager getDataSourceTransactionManager() {
      return dataSourceTransactionManager;
    }

    public Dialect getDialect(DialectAdapter dialectAdapter) {
      if (this.dialect == null) {
        Connection connection = null;
        try {
          connection = this.dataSource.getConnection();
          this.dialect = dialectAdapter.getDialectFromConnection(connection);
          if (this.dialect == null) {
            throw new MagicAPIException("鑷姩鑾峰彇鏁版嵁搴撴柟瑷€澶辫触");
          }
        } catch (Exception e) {
          throw new MagicAPIException("鑷姩鑾峰彇鏁版嵁搴撴柟瑷€澶辫触", e);
        } finally {
          DataSourceUtils.releaseConnection(connection, this.dataSource);
        }
      }
      return dialect;
    }

    public DataSource getDataSource() {
      return dataSource;
    }

    public void close() {
      IoUtils.closeDataSource(this.dataSource);
    }
  }
}

