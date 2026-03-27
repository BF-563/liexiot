package liexiot.web.ide.debug.plugins.modules.db;

import cn.universal.core.engine.MagicScriptContext;
import cn.universal.core.engine.annotation.Comment;
import cn.universal.core.engine.functions.DynamicAttribute;
import cn.universal.core.engine.parsing.ast.statement.ClassConverter;
import cn.universal.core.engine.runtime.RuntimeContext;
import liexiot.web.ide.debug.plugins.core.annotation.MagicModule;
import liexiot.web.ide.debug.plugins.core.context.RequestContext;
import liexiot.web.ide.debug.plugins.core.context.RequestEntity;
import liexiot.web.ide.debug.plugins.core.interceptor.ResultProvider;
import liexiot.web.ide.debug.plugins.core.model.Options;
import liexiot.web.ide.debug.plugins.datasource.model.MagicDynamicDataSource;
import liexiot.web.ide.debug.plugins.datasource.model.MagicDynamicDataSource.DataSourceNode;
import liexiot.web.ide.debug.plugins.modules.DynamicModule;
import liexiot.web.ide.debug.plugins.modules.db.cache.SqlCache;
import liexiot.web.ide.debug.plugins.modules.db.dialect.Dialect;
import liexiot.web.ide.debug.plugins.modules.db.dialect.DialectAdapter;
import liexiot.web.ide.debug.plugins.modules.db.inteceptor.NamedTableInterceptor;
import liexiot.web.ide.debug.plugins.modules.db.inteceptor.SQLInterceptor;
import liexiot.web.ide.debug.plugins.modules.db.model.Page;
import liexiot.web.ide.debug.plugins.modules.db.model.SqlTypes;
import liexiot.web.ide.debug.plugins.modules.db.provider.PageProvider;
import liexiot.web.ide.debug.plugins.modules.db.table.NamedTable;
import liexiot.web.ide.debug.plugins.utils.ScriptManager;
import java.beans.Transient;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.ArgumentPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.SqlParameterValue;
import org.springframework.jdbc.core.StatementCreatorUtils;
import org.springframework.jdbc.support.GeneratedKeyHolder;

/**
 * 鏁版嵁搴撴煡璇㈡ā鍧? *
 * @author mxd
 */
@MagicModule("db")
public class SQLModule implements DynamicAttribute<SQLModule, SQLModule>, DynamicModule<SQLModule> {

  static {
    try {
      ClassConverter.register(
          "sql",
          (value, params) -> {
            if (params == null || params.length == 0) {
              return value;
            }
            if (params[0] instanceof Number) {
              return new SqlParameterValue(((Number) params[0]).intValue(), value);
            }
            String target = Objects.toString(params[0], null);
            if (StringUtils.isBlank(target)) {
              return value;
            }
            Integer sqlType = SqlTypes.getSqlType(target);
            return sqlType == null ? value : new SqlParameterValue(sqlType, target, value);
          });
    } catch (Exception ignored) {

    }
  }

  private MagicDynamicDataSource dynamicDataSource;
  private DataSourceNode dataSourceNode;
  private PageProvider pageProvider;
  private ResultProvider resultProvider;
  private ColumnMapperAdapter columnMapperAdapter;
  private DialectAdapter dialectAdapter;
  private RowMapper<Map<String, Object>> columnMapRowMapper;
  private Function<String, String> rowMapColumnMapper;
  private SqlCache sqlCache;
  private String cacheName;
  private List<SQLInterceptor> sqlInterceptors;
  private List<NamedTableInterceptor> namedTableInterceptors;
  private long ttl;
  private String logicDeleteColumn;
  private String logicDeleteValue;
  public static List<SqlParameter> params;

  public SQLModule() {}

  public SQLModule(MagicDynamicDataSource dynamicDataSource) {
    this.dynamicDataSource = dynamicDataSource;
  }

  @Transient
  public void setPageProvider(PageProvider pageProvider) {
    this.pageProvider = pageProvider;
  }

  @Transient
  public void setResultProvider(ResultProvider resultProvider) {
    this.resultProvider = resultProvider;
  }

  @Transient
  public void setColumnMapperProvider(ColumnMapperAdapter columnMapperAdapter) {
    this.columnMapperAdapter = columnMapperAdapter;
  }

  @Transient
  public void setDialectAdapter(DialectAdapter dialectAdapter) {
    this.dialectAdapter = dialectAdapter;
  }

  @Transient
  public void setColumnMapRowMapper(RowMapper<Map<String, Object>> columnMapRowMapper) {
    this.columnMapRowMapper = columnMapRowMapper;
  }

  @Transient
  public void setRowMapColumnMapper(Function<String, String> rowMapColumnMapper) {
    this.rowMapColumnMapper = rowMapColumnMapper;
  }

  @Transient
  public void setDynamicDataSource(MagicDynamicDataSource dynamicDataSource) {
    this.dynamicDataSource = dynamicDataSource;
  }

  @Transient
  public void setSqlInterceptors(List<SQLInterceptor> sqlInterceptors) {
    this.sqlInterceptors = sqlInterceptors;
  }

  @Transient
  public void setNamedTableInterceptors(List<NamedTableInterceptor> namedTableInterceptors) {
    this.namedTableInterceptors = namedTableInterceptors;
  }

  @Transient
  public void setDataSourceNode(DataSourceNode dataSourceNode) {
    this.dataSourceNode = dataSourceNode;
  }

  @Transient
  public String getCacheName() {
    return cacheName;
  }

  @Transient
  public void setCacheName(String cacheName) {
    this.cacheName = cacheName;
  }

  @Transient
  public long getTtl() {
    return ttl;
  }

  @Transient
  public void setTtl(long ttl) {
    this.ttl = ttl;
  }

  @Transient
  public String getLogicDeleteColumn() {
    return logicDeleteColumn;
  }

  @Transient
  public void setLogicDeleteColumn(String logicDeleteColumn) {
    this.logicDeleteColumn = logicDeleteColumn;
  }

  @Transient
  public String getLogicDeleteValue() {
    return logicDeleteValue;
  }

  @Transient
  public void setLogicDeleteValue(String logicDeleteValue) {
    this.logicDeleteValue = logicDeleteValue;
  }

  @Transient
  public SqlCache getSqlCache() {
    return sqlCache;
  }

  @Transient
  public void setSqlCache(SqlCache sqlCache) {
    this.sqlCache = sqlCache;
  }

  @Transient
  public SQLModule cloneSQLModule() {
    SQLModule sqlModule = new SQLModule();
    sqlModule.setDynamicDataSource(this.dynamicDataSource);
    sqlModule.setDataSourceNode(this.dataSourceNode);
    sqlModule.setPageProvider(this.pageProvider);
    sqlModule.setColumnMapperProvider(this.columnMapperAdapter);
    sqlModule.setColumnMapRowMapper(this.columnMapRowMapper);
    sqlModule.setRowMapColumnMapper(this.rowMapColumnMapper);
    sqlModule.setSqlCache(this.sqlCache);
    sqlModule.setTtl(this.ttl);
    sqlModule.setCacheName(this.cacheName);
    sqlModule.setResultProvider(this.resultProvider);
    sqlModule.setDialectAdapter(this.dialectAdapter);
    sqlModule.setSqlInterceptors(this.sqlInterceptors);
    sqlModule.setLogicDeleteValue(this.logicDeleteValue);
    sqlModule.setLogicDeleteColumn(this.logicDeleteColumn);
    sqlModule.setNamedTableInterceptors(this.namedTableInterceptors);
    return sqlModule;
  }

  /**
   * 寮€鍚簨鍔★紝鍦ㄤ竴涓洖璋冧腑杩涜鎿嶄綔
   *
   * @param function 鍥炶皟鍑芥暟
   */
  @Comment("寮€鍚簨鍔★紝骞跺湪鍥炶皟涓鐞?)
  public Object transaction(
      @Comment(name = "function", value = "鍥炶皟鍑芥暟锛屽锛?)=>{....}") Function<?, ?> function) {
    // 鍒涘缓浜嬪姟
    Transaction transaction = transaction();
    try {
      Object val = function.apply(null);
      transaction.commit(); // 鎻愪氦浜嬪姟
      return val;
    } catch (Throwable throwable) {
      transaction.rollback(); // 鍥炴粴浜嬪姟
      throw throwable;
    }
  }

  /** 寮€鍚簨鍔★紝鎵嬪姩鎻愪氦鍜屽洖婊?*/
  @Comment("寮€鍚簨鍔★紝杩斿洖浜嬪姟瀵硅薄")
  public Transaction transaction() {
    return new Transaction(this.dataSourceNode.getDataSourceTransactionManager());
  }

  /**
   * 浣跨敤缂撳瓨
   *
   * @param cacheName 缂撳瓨鍚?   * @param ttl 杩囨湡鏃堕棿
   */
  @Comment("浣跨敤缂撳瓨")
  public SQLModule cache(
      @Comment(name = "cacheName", value = "缂撳瓨鍚?) String cacheName,
      @Comment(name = "ttl", value = "杩囨湡鏃堕棿") long ttl) {
    if (cacheName == null) {
      return this;
    }
    SQLModule sqlModule = cloneSQLModule();
    sqlModule.setCacheName(cacheName);
    sqlModule.setTtl(ttl);
    return sqlModule;
  }

  /**
   * 浣跨敤缂撳瓨锛堥噰鐢ㄩ粯璁ょ紦瀛樻椂闂达級
   *
   * @param cacheName 缂撳啿鍚?   */
  @Comment("浣跨敤缂撳瓨锛岃繃鏈熸椂闂撮噰鐢ㄩ粯璁ら厤缃?)
  public SQLModule cache(@Comment(name = "cacheName", value = "缂撳瓨鍚?) String cacheName) {
    return cache(cacheName, 0);
  }

  @Comment("閲囩敤椹煎嘲鍒楀悕")
  public SQLModule camel() {
    return columnCase("camel");
  }

  @Comment("閲囩敤甯曟柉鍗″垪鍚?)
  public SQLModule pascal() {
    return columnCase("pascal");
  }

  @Comment("閲囩敤鍏ㄥ皬鍐欏垪鍚?)
  public SQLModule lower() {
    return columnCase("lower");
  }

  @Comment("閲囩敤鍏ㄥぇ鍐欏垪鍚?)
  public SQLModule upper() {
    return columnCase("upper");
  }

  @Comment("鍒楀悕淇濇寔鍘熸牱")
  public SQLModule normal() {
    return columnCase("default");
  }

  @Comment("鎸囧畾鍒楀悕杞崲")
  public SQLModule columnCase(String name) {
    SQLModule sqlModule = cloneSQLModule();
    sqlModule.setColumnMapRowMapper(this.columnMapperAdapter.getColumnMapRowMapper(name));
    sqlModule.setRowMapColumnMapper(this.columnMapperAdapter.getRowMapColumnMapper(name));
    return sqlModule;
  }

  /** 鏁版嵁婧愬垏鎹?*/
  @Override
  @Transient
  public SQLModule getDynamicAttribute(String key) {
    SQLModule sqlModule = cloneSQLModule();
    if (key == null) {
      sqlModule.setDataSourceNode(dynamicDataSource.getDataSource());
    } else {
      sqlModule.setDataSourceNode(dynamicDataSource.getDataSource(key));
    }
    return sqlModule;
  }

  /** 鏌ヨList */
  @Comment("鏌ヨSQL锛岃繑鍥濴ist绫诲瀷缁撴灉")
  public List<Map<String, Object>> select(
      RuntimeContext runtimeContext,
      @Comment(name = "sqlOrXml", value = "`SQL`璇彞鎴朻xml`") String sqlOrXml) {
    return select(runtimeContext, sqlOrXml, null);
  }

  /** 鏌ヨList锛屽苟浼犲叆鍙橀噺淇℃伅 */
  @Comment("鏌ヨSQL锛屽苟浼犲叆鍙橀噺淇℃伅锛岃繑鍥濴ist绫诲瀷缁撴灉")
  public List<Map<String, Object>> select(
      RuntimeContext runtimeContext,
      @Comment(name = "sqlOrXml", value = "`SQL`璇彞鎴朻xml`") String sqlOrXml,
      @Comment(name = "params", value = "鍙橀噺淇℃伅") Map<String, Object> params) {
    return select(new BoundSql(runtimeContext, sqlOrXml, params, this));
  }

  @Transient
  public List<Map<String, Object>> select(BoundSql boundSql) {
    assertDatasourceNotNull();
    return boundSql.execute(this.sqlInterceptors, () -> queryForList(boundSql));
  }

  private List<Map<String, Object>> queryForList(BoundSql boundSql) {
    List<Map<String, Object>> list =
        dataSourceNode
            .getJdbcTemplate()
            .query(boundSql.getSql(), this.columnMapRowMapper, boundSql.getParameters());
    if (boundSql.getExcludeColumns() != null) {
      list.forEach(row -> boundSql.getExcludeColumns().forEach(row::remove));
    }
    return list;
  }

  private void assertDatasourceNotNull() {
    if (dataSourceNode == null) {
      throw new NullPointerException("褰撳墠鏁版嵁婧愭湭璁剧疆");
    }
  }

  /** 鎵цupdate */
  @Comment("鎵цupdate鎿嶄綔锛岃繑鍥炲彈褰卞搷琛屾暟")
  public int update(
      RuntimeContext runtimeContext,
      @Comment(name = "sqlOrXml", value = "`SQL`璇彞鎴朻xml`") String sqlOrXml) {
    return update(runtimeContext, sqlOrXml, null);
  }

  /** 鎵цupdate锛屽苟浼犲叆鍙橀噺淇℃伅 */
  @Comment("鎵цupdate鎿嶄綔锛屽苟浼犲叆鍙橀噺淇℃伅锛岃繑鍥炲彈褰卞搷琛屾暟")
  public int update(
      RuntimeContext runtimeContext,
      @Comment(name = "sqlOrXml", value = "`SQL`璇彞鎴朻xml`") String sqlOrXml,
      @Comment(name = "params", value = "鍙橀噺淇℃伅") Map<String, Object> params) {
    return update(new BoundSql(runtimeContext, sqlOrXml, params, this));
  }

  @Transient
  public int update(BoundSql boundSql) {
    assertDatasourceNotNull();
    return (int)
        boundSql.execute(
            sqlInterceptors,
            () -> {
              Object value =
                  dataSourceNode
                      .getJdbcTemplate()
                      .update(boundSql.getSql(), boundSql.getParameters());
              deleteCache(this.cacheName);
              return value;
            });
  }

  /** 鎻掑叆骞惰繑鍥炰富閿?*/
  @Comment("鎵цinsert鎿嶄綔锛岃繑鍥炴彃鍏ヤ富閿?)
  public Object insert(
      RuntimeContext runtimeContext,
      @Comment(name = "sqlOrXml", value = "`SQL`璇彞鎴朻xml`") String sqlOrXml) {
    return insert(runtimeContext, sqlOrXml, null, null);
  }

  /** 鎻掑叆骞惰繑鍥炰富閿紝骞朵紶鍏ュ彉閲忎俊鎭?*/
  @Comment("鎵цinsert鎿嶄綔锛屽苟浼犲叆鍙橀噺淇℃伅锛岃繑鍥炴彃鍏ヤ富閿?)
  public Object insert(
      RuntimeContext runtimeContext,
      @Comment(name = "sqlOrXml", value = "`SQL`璇彞鎴朻xml`") String sqlOrXml,
      @Comment(name = "params", value = "鍙橀噺淇℃伅") Map<String, Object> params) {
    return insert(runtimeContext, sqlOrXml, null, params);
  }

  /** 鎻掑叆骞惰繑鍥炰富閿?*/
  @Comment("鎵цinsert鎿嶄綔锛岃繑鍥炴彃鍏ヤ富閿?)
  public Object insert(
      RuntimeContext runtimeContext,
      @Comment(name = "sqlOrXml", value = "`SQL`璇彞鎴朻xml`") String sqlOrXml,
      @Comment(name = "primary", value = "涓婚敭鍒?) String primary) {
    return insert(runtimeContext, sqlOrXml, primary, null);
  }

  /** 鎻掑叆骞惰繑鍥炰富閿?*/
  @Comment("鎵цinsert鎿嶄綔锛屽苟浼犲叆涓婚敭鍜屽彉閲忎俊鎭紝杩斿洖鎻掑叆涓婚敭")
  public Object insert(
      RuntimeContext runtimeContext,
      @Comment(name = "sqlOrXml", value = "`SQL`璇彞鎴朻xml`") String sqlOrXml,
      @Comment(name = "primary", value = "涓婚敭鍒?) String primary,
      @Comment(name = "params", value = "鍙橀噺淇℃伅") Map<String, Object> params) {
    return insert(new BoundSql(runtimeContext, sqlOrXml, params, this), primary);
  }

  void insert(BoundSql boundSql, MagicKeyHolder keyHolder) {
    assertDatasourceNotNull();
    dataSourceNode
        .getJdbcTemplate()
        .update(
            con -> {
              PreparedStatement ps = keyHolder.createPrepareStatement(con, boundSql.getSql());
              new ArgumentPreparedStatementSetter(boundSql.getParameters()).setValues(ps);
              return ps;
            },
            keyHolder);
    deleteCache(this.cacheName);
  }

  /** 鎻掑叆骞惰繑鍥炰富閿?*/
  @Comment("鎵归噺鎵ц鎿嶄綔锛岃繑鍥炲彈褰卞搷鐨勮鏁?)
  public int batchUpdate(RuntimeContext runtimeContext, String sql, List<Object[]> args) {
    assertDatasourceNotNull();
    BoundSql boundSql = new BoundSql(runtimeContext, sql, new ArrayList<>(args), this);
    return boundSql.execute(
        sqlInterceptors,
        () -> {
          int[] values =
              dataSourceNode
                  .getJdbcTemplate()
                  .batchUpdate(boundSql.getSql(), boundSql.getBatchParameters());
          deleteCache(this.cacheName);
          return Arrays.stream(values).sum();
        });
  }

  @Transient
  public JdbcTemplate getJdbcTemplate() {
    assertDatasourceNotNull();
    return dataSourceNode.getJdbcTemplate();
  }

  @Comment("鍒犻櫎`SQL`缂撳瓨")
  public SQLModule deleteCache(@Comment("缂撳瓨鍚嶇О") String name) {
    if (StringUtils.isNotBlank(name)) {
      sqlCache.delete(name);
    }
    return this;
  }

  /** 鎻掑叆骞惰繑鍥炰富閿?*/
  @Comment("鎵归噺鎵ц鎿嶄綔锛岃繑鍥炲彈褰卞搷鐨勮鏁?)
  public int batchUpdate(
      RuntimeContext runtimeContext, String sql, int batchSize, List<Object[]> args) {
    assertDatasourceNotNull();
    BoundSql boundSql = new BoundSql(runtimeContext, sql, new ArrayList<>(args), this);
    return boundSql.execute(
        sqlInterceptors,
        () -> {
          int[][] values =
              dataSourceNode
                  .getJdbcTemplate()
                  .batchUpdate(
                      boundSql.getSql(),
                      boundSql.getBatchParameters(),
                      batchSize,
                      (ps, arguments) -> {
                        int colIndex = 1;
                        for (Object value : arguments) {
                          if (value instanceof SqlParameterValue) {
                            SqlParameterValue paramValue = (SqlParameterValue) value;
                            StatementCreatorUtils.setParameterValue(
                                ps, colIndex++, paramValue, paramValue.getValue());
                          } else {
                            StatementCreatorUtils.setParameterValue(
                                ps,
                                colIndex++,
                                StatementCreatorUtils.javaTypeToSqlParameterType(
                                    value == null ? null : value.getClass()),
                                value);
                          }
                        }
                      });
          deleteCache(this.cacheName);
          int count = 0;
          for (int[] value : values) {
            count += Arrays.stream(value).sum();
          }
          return count;
        },
        false);
  }

  /** 鎻掑叆骞惰繑鍥炰富閿?*/
  @Comment("鎵归噺鎵ц鎿嶄綔锛岃繑鍥炲彈褰卞搷鐨勮鏁?)
  public int batchUpdate(@Comment(name = "sqls", value = "`SQL`璇彞") List<String> sqls) {
    assertDatasourceNotNull();
    int[] values = dataSourceNode.getJdbcTemplate().batchUpdate(sqls.toArray(new String[0]));
    deleteCache(this.cacheName);
    return Arrays.stream(values).sum();
  }

  @Transient
  public Object insert(BoundSql boundSql, String primary) {
    return boundSql.execute(
        sqlInterceptors,
        () -> {
          MagicKeyHolder keyHolder = new MagicKeyHolder(primary);
          insert(boundSql, keyHolder);
          deleteCache(this.cacheName);
          return keyHolder.getObjectKey();
        },
        false);
  }

  /** 鍒嗛〉鏌ヨ */
  @Comment("鎵ц鍒嗛〉鏌ヨ锛屽垎椤垫潯浠惰嚜鍔ㄨ幏鍙?)
  public Object page(
      RuntimeContext runtimeContext,
      @Comment(name = "sqlOrXml", value = "`SQL`璇彞鎴朻xml`") String sqlOrXml,
      @Comment(name = "params", value = "鍙橀噺淇℃伅") Map<String, Object> params) {
    return page(new BoundSql(runtimeContext, sqlOrXml, params, this));
  }

  /** 鍒嗛〉鏌ヨ,骞朵紶鍏ュ彉閲忎俊鎭?*/
  @Comment("鎵ц鍒嗛〉鏌ヨ锛屽苟浼犲叆鍙橀噺淇℃伅锛屽垎椤垫潯浠惰嚜鍔ㄨ幏鍙?)
  public Object page(
      RuntimeContext runtimeContext,
      @Comment(name = "sqlOrXml", value = "`SQL`璇彞鎴朻xml`") String sqlOrXml) {
    return page(runtimeContext, sqlOrXml, (Map<String, Object>) null);
  }

  /** 鍒嗛〉鏌ヨ锛堟墜鍔ㄤ紶鍏imit鍜宱ffset鍙傛暟锛?*/
  @Comment("鎵ц鍒嗛〉鏌ヨ锛屽垎椤垫潯浠舵墜鍔ㄤ紶鍏?)
  public Object page(
      RuntimeContext runtimeContext,
      @Comment(name = "sqlOrXml", value = "`SQL`璇彞鎴朻xml`") String sqlOrXml,
      @Comment(name = "limit", value = "闄愬埗鏉℃暟") long limit,
      @Comment(name = "offset", value = "璺宠繃鏉℃暟") long offset) {
    return page(runtimeContext, sqlOrXml, limit, offset, null);
  }

  /** 鍒嗛〉鏌ヨ锛堟墜鍔ㄤ紶鍏imit鍜宱ffset鍙傛暟锛?*/
  @Comment("鎵ц鍒嗛〉鏌ヨ锛屽苟浼犲叆鍙橀噺淇℃伅锛屽垎椤垫潯浠舵墜鍔ㄤ紶鍏?)
  public Object page(
      RuntimeContext runtimeContext,
      @Comment(name = "sqlOrXml", value = "`SQL`璇彞鎴朻xml`") String sqlOrXml,
      @Comment(name = "limit", value = "闄愬埗鏉℃暟") long limit,
      @Comment(name = "offset", value = "璺宠繃鏉℃暟") long offset,
      @Comment(name = "params", value = "鍙橀噺淇℃伅") Map<String, Object> params) {
    BoundSql boundSql = new BoundSql(runtimeContext, sqlOrXml, params, this);
    return page(boundSql, new Page(limit, offset));
  }

  @Transient
  public Object page(BoundSql boundSql) {
    Page page = pageProvider.getPage(boundSql.getRuntimeContext());
    return page(boundSql, page);
  }

  @Transient
  public String getDataSourceName() {
    return this.dataSourceNode == null ? "unknown" : dataSourceNode.getName();
  }

  /** 鍒嗛〉鏌ヨ锛堟墜鍔ㄤ紶鍏ュ垎椤礢QL璇彞锛?*/
  @Comment("鎵ц鍒嗛〉鏌ヨ锛屽垎椤礰SQL`璇彞鎵嬪姩浼犲叆")
  public Object page(
      RuntimeContext runtimeContext,
      @Comment(name = "countSqlOrXml", value = "count璇彞") String countSqlOrXml,
      @Comment(name = "sqlOrXml", value = "鏌ヨ璇彞") String sqlOrXml) {
    return page(runtimeContext, countSqlOrXml, sqlOrXml, null);
  }

  /** 鍒嗛〉鏌ヨ锛堟墜鍔ㄤ紶鍏ュ垎椤礢QL璇彞锛?*/
  @Comment("鎵ц鍒嗛〉鏌ヨ锛屽苟浼犲叆鍙橀噺淇℃伅锛屽垎椤礰SQL`countSqlOrXml")
  public Object page(
      RuntimeContext runtimeContext,
      @Comment(name = "countSqlOrXml", value = "count璇彞") String countSqlOrXml,
      @Comment(name = "sqlOrXml", value = "鏌ヨ璇彞") String sqlOrXml,
      @Comment(name = "params", value = "鍙橀噺淇℃伅") Map<String, Object> params) {
    int count = selectInt(new BoundSql(runtimeContext, countSqlOrXml, params, this));
    Page page = pageProvider.getPage(runtimeContext);
    BoundSql boundSql = new BoundSql(runtimeContext, sqlOrXml, params, this);
    return page(count, boundSql, page, null);
  }

  /** 鍒嗛〉鏌ヨ锛堟墜鍔ㄤ紶鍏ount锛?*/
  @Comment("鎵ц鍒嗛〉鏌ヨ锛屽苟浼犲叆鍙橀噺淇℃伅锛屽垎椤礰SQL`count")
  public Object page(
      RuntimeContext runtimeContext,
      @Comment(name = "count", value = "鎬绘潯鏁?) int count,
      @Comment(name = "sqlOrXml", value = "鏌ヨ璇彞") String sqlOrXml,
      @Comment(name = "limit", value = "闄愬埗鏉℃暟") long limit,
      @Comment(name = "offset", value = "璺宠繃鏉℃暟") long offset,
      @Comment(name = "params", value = "鍙橀噺淇℃伅") Map<String, Object> params) {
    BoundSql boundSql = new BoundSql(runtimeContext, sqlOrXml, params, this);
    return page(count, boundSql, new Page(limit, offset), null);
  }

  private Object page(int count, BoundSql boundSql, Page page, Dialect dialect) {
    List<Map<String, Object>> list = null;
    if (count > 0) {
      if (dialect == null) {
        dialect = dataSourceNode.getDialect(dialectAdapter);
      }
      BoundSql pageBoundSql =
          buildPageBoundSql(dialect, boundSql, page.getOffset(), page.getLimit());
      list = pageBoundSql.execute(this.sqlInterceptors, () -> queryForList(pageBoundSql));
    }
    RequestEntity requestEntity = RequestContext.getRequestEntity();
    return resultProvider.buildPageResult(requestEntity, page, count, list);
  }

  @Transient
  public Object page(BoundSql boundSql, Page page) {
    assertDatasourceNotNull();
    Dialect dialect = dataSourceNode.getDialect(dialectAdapter);
    BoundSql countBoundSql = boundSql.copy(dialect.getCountSql(boundSql.getSql()));
    int count = selectInt(countBoundSql);
    return page(count, boundSql, page, dialect);
  }

  /** 鏌ヨ鎬绘潯鐩暟 */
  @Comment("鏌ヨ鎬绘潯鐩暟")
  public Integer count(
      RuntimeContext runtimeContext,
      @Comment(name = "sqlOrXml", value = "`SQL`璇彞鎴朻xml`") String sqlOrXml) {
    return count(runtimeContext, sqlOrXml, null);
  }

  /** 鏌ヨ鎬绘潯鐩暟 */
  @Comment("鏌ヨ鎬绘潯鐩暟锛屽苟浼犲叆鍙橀噺淇℃伅")
  public Integer count(
      RuntimeContext runtimeContext,
      @Comment(name = "sqlOrXml", value = "`SQL`璇彞鎴朻xml`") String sqlOrXml,
      @Comment(name = "params", value = "鍙橀噺淇℃伅") Map<String, Object> params) {
    BoundSql boundSql = new BoundSql(runtimeContext, sqlOrXml, params, this);
    Dialect dialect = dataSourceNode.getDialect(dialectAdapter);
    BoundSql countBoundSql = boundSql.copy(dialect.getCountSql(boundSql.getSql()));
    return selectInt(countBoundSql);
  }

  /** 鏌ヨint鍊?*/
  @Comment("鏌ヨint鍊硷紝閫傚悎鍗曡鍗曞垪int鐨勭粨鏋?)
  public Integer selectInt(
      RuntimeContext runtimeContext,
      @Comment(name = "sqlOrXml", value = "`SQL`璇彞鎴朻xml`") String sqlOrXml) {
    return selectInt(runtimeContext, sqlOrXml, null);
  }

  /** 鏌ヨint鍊?*/
  @Comment("鏌ヨint鍊硷紝骞朵紶鍏ュ彉閲忎俊鎭紝閫傚悎鍗曡鍗曞垪int鐨勭粨鏋?)
  public Integer selectInt(
      RuntimeContext runtimeContext,
      @Comment(name = "sqlOrXml", value = "`SQL`璇彞鎴朻xml`") String sqlOrXml,
      @Comment(name = "params", value = "鍙橀噺淇℃伅") Map<String, Object> params) {
    return selectInt(new BoundSql(runtimeContext, sqlOrXml, params, this));
  }

  @Transient
  public Integer selectInt(BoundSql boundSql) {
    assertDatasourceNotNull();
    return boundSql.execute(
        this.sqlInterceptors,
        () ->
            dataSourceNode
                .getJdbcTemplate()
                .query(
                    boundSql.getSql(),
                    new SingleRowResultSetExtractor<>(Integer.class),
                    boundSql.getParameters()));
  }

  /** 鏌ヨMap */
  @Comment("鏌ヨ鍗曟潯缁撴灉锛屾煡涓嶅埌杩斿洖null")
  public Map<String, Object> selectOne(
      RuntimeContext runtimeContext,
      @Comment(name = "sqlOrXml", value = "`SQL`璇彞鎴朻xml`") String sqlOrXml) {
    return selectOne(runtimeContext, sqlOrXml, null);
  }

  /** 鏌ヨMap,骞朵紶鍏ュ彉閲忎俊鎭?*/
  @Comment("鏌ヨ鍗曟潯缁撴灉锛屽苟浼犲叆鍙橀噺淇℃伅锛屾煡涓嶅埌杩斿洖null")
  public Map<String, Object> selectOne(
      RuntimeContext runtimeContext,
      @Comment(name = "sqlOrXml", value = "`SQL`璇彞鎴朻xml`") String sqlOrXml,
      @Comment(name = "params", value = "鍙橀噺淇℃伅") Map<String, Object> params) {
    return selectOne(new BoundSql(runtimeContext, sqlOrXml, params, this));
  }

  @Transient
  public Map<String, Object> selectOne(BoundSql boundSql) {
    assertDatasourceNotNull();
    return boundSql.execute(
        this.sqlInterceptors,
        () -> {
          Map<String, Object> row =
              dataSourceNode
                  .getJdbcTemplate()
                  .query(
                      boundSql.getSql(),
                      new SingleRowResultSetExtractor<>(this.columnMapRowMapper),
                      boundSql.getParameters());
          if (row != null && boundSql.getExcludeColumns() != null) {
            boundSql.getExcludeColumns().forEach(row::remove);
          }
          return row;
        });
  }

  /** 鏌ヨ鍗曡鍗曞垪鐨勫€?*/
  @Comment("鏌ヨ鍗曡鍗曞垪鐨勫€?)
  public Object selectValue(
      RuntimeContext runtimeContext,
      @Comment(name = "sqlOrXml", value = "`SQL`璇彞鎴朻xml`") String sqlOrXml) {
    return selectValue(runtimeContext, sqlOrXml, null);
  }

  /** 鏌ヨ鍗曡鍗曞垪鐨勫€硷紝骞朵紶鍏ュ彉閲忎俊鎭?*/
  @Comment("鏌ヨ鍗曡鍗曞垪鐨勫€硷紝骞朵紶鍏ュ彉閲忎俊鎭?)
  public Object selectValue(
      RuntimeContext runtimeContext,
      @Comment(name = "sqlOrXml", value = "`SQL`璇彞鎴朻xml`") String sqlOrXml,
      @Comment(name = "params", value = "鍙橀噺淇℃伅") Map<String, Object> params) {
    assertDatasourceNotNull();
    BoundSql boundSql = new BoundSql(runtimeContext, sqlOrXml, params, this);
    return boundSql.execute(
        this.sqlInterceptors,
        () ->
            dataSourceNode
                .getJdbcTemplate()
                .query(
                    boundSql.getSql(),
                    new SingleRowResultSetExtractor<>(Object.class),
                    boundSql.getParameters()));
  }

  @Comment("鎸囧畾table锛岃繘琛屽崟琛ㄦ搷浣?)
  public NamedTable table(@Comment(name = "tableName", value = "琛ㄥ悕") String tableName) {
    return new NamedTable(tableName, this, rowMapColumnMapper, namedTableInterceptors);
  }

  private BoundSql buildPageBoundSql(Dialect dialect, BoundSql boundSql, long offset, long limit) {
    String pageSql = dialect.getPageSql(boundSql.getSql(), boundSql, offset, limit);
    return boundSql.copy(pageSql);
  }

  @Transient
  @Override
  public SQLModule getDynamicModule(MagicScriptContext context) {
    String dataSourceKey = context.getString(Options.DEFAULT_DATA_SOURCE.getValue());
    if (StringUtils.isEmpty(dataSourceKey)) {
      return this;
    }
    SQLModule newSqlModule = cloneSQLModule();
    newSqlModule.setDataSourceNode(dynamicDataSource.getDataSource(dataSourceKey));
    return newSqlModule;
  }

  static class MagicKeyHolder extends GeneratedKeyHolder {

    private final boolean useGeneratedKeys;

    private final String primary;

    public MagicKeyHolder() {
      this(null);
    }

    public MagicKeyHolder(String primary) {
      this.primary = primary;
      this.useGeneratedKeys = StringUtils.isBlank(primary);
    }

    PreparedStatement createPrepareStatement(Connection connection, String sql)
        throws SQLException {
      if (useGeneratedKeys) {
        return connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
      }
      return connection.prepareStatement(sql, new String[] {primary});
    }

    public Object getObjectKey() {
      List<Map<String, Object>> keyList = getKeyList();
      if (keyList.isEmpty()) {
        return null;
      }
      Iterator<Object> keyIterator = keyList.get(0).values().iterator();
      Object key = keyIterator.hasNext() ? keyIterator.next() : null;
      if (key != null && "oracle.sql.ROWID".equals(key.getClass().getName())) {
        return ScriptManager.executeExpression(
            "row.stringValue()", Collections.singletonMap("row", key));
      }
      return key;
    }
  }

  @Comment("璋冪敤瀛樺偍杩囩▼")
  public Object call(
      RuntimeContext runtimeContext,
      @Comment(name = "sqlOrXml", value = "`SQL`璇彞鎴朻xml`") String sqlOrXml) {
    assertDatasourceNotNull();
    BoundSql boundSql = new BoundSql(runtimeContext, sqlOrXml, Collections.emptyMap(), this);
    return boundSql.execute(
        this.sqlInterceptors,
        () ->
            this.dataSourceNode
                .getJdbcTemplate()
                .call(
                    con -> {
                      CallableStatement statement = con.prepareCall(boundSql.getSql());
                      Object[] parameters = boundSql.getParameters();
                      for (int i = 0, size = parameters.length; i < size; i++) {
                        Object parameter = parameters[i];
                        if (parameter instanceof SqlOutParameter) {
                          SqlOutParameter sop = (SqlOutParameter) parameter;
                          statement.registerOutParameter(i + 1, sop.getSqlType());
                        } else if (parameter instanceof SqlParameterValue) {
                          SqlParameterValue spv = (SqlParameterValue) parameter;
                          if (spv.getName() != null) {
                            statement.registerOutParameter(i + 1, spv.getSqlType());
                          }
                          statement.setObject(i + 1, spv.getValue());
                        } else {
                          statement.setObject(i + 1, parameter);
                        }
                      }
                      return statement;
                    },
                    boundSql.getDeclareParameters()));
  }
}

