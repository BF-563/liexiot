package liexiot.web.ide.debug.plugins.modules.db;

import cn.universal.core.engine.runtime.RuntimeContext;
import liexiot.web.ide.debug.plugins.core.context.RequestContext;
import liexiot.web.ide.debug.plugins.core.context.RequestEntity;
import liexiot.web.ide.debug.plugins.modules.db.inteceptor.SQLInterceptor;
import liexiot.web.ide.debug.plugins.modules.db.mybatis.MybatisParser;
import liexiot.web.ide.debug.plugins.modules.db.mybatis.SqlNode;
import liexiot.web.ide.debug.plugins.modules.db.mybatis.TextSqlNode;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;

/**
 * SQL鍙傛暟澶勭悊
 *
 * @author mxd
 */
public class BoundSql {

  private static final Pattern REPLACE_MULTI_WHITE_LINE = Pattern.compile("(\r?\n(\\s*\r?\n)+)");

  private static final List<String> MYBATIS_TAGS =
      Arrays.asList("</where>", "</if>", "</trim>", "</set>", "</foreach>");

  private String sqlOrXml;

  private List<Object> parameters = new ArrayList<>();

  private Set<String> excludeColumns;

  private SQLModule sqlModule;

  private Map<String, Object> bindParameters;

  private RuntimeContext runtimeContext;

  public BoundSql(
      RuntimeContext runtimeContext,
      String sqlOrXml,
      List<Object> parameters,
      SQLModule sqlModule) {
    this.sqlOrXml = sqlOrXml;
    this.parameters = parameters;
    this.sqlModule = sqlModule;
    this.runtimeContext = runtimeContext;
  }

  public BoundSql(
      RuntimeContext runtimeContext,
      String sqlOrXml,
      Map<String, Object> parameters,
      SQLModule sqlModule) {
    this.sqlOrXml = sqlOrXml;
    this.bindParameters = parameters;
    this.sqlModule = sqlModule;
    this.runtimeContext = runtimeContext;
    this.init();
  }

  private BoundSql(RuntimeContext runtimeContext, String sqlOrXml) {
    this.sqlOrXml = sqlOrXml;
    this.runtimeContext = runtimeContext;
    this.init();
  }

  BoundSql(RuntimeContext runtimeContext, String sql, SQLModule sqlModule) {
    this(runtimeContext, sql);
    this.sqlModule = sqlModule;
  }

  private BoundSql() {}

  private void init() {
    Map<String, Object> varMap = new HashMap<>();
    if (this.bindParameters != null && !this.bindParameters.isEmpty()) {
      varMap.putAll(this.bindParameters);
    } else {
      varMap.putAll(runtimeContext.getVarMap());
    }
    if (MYBATIS_TAGS.stream().anyMatch(it -> this.sqlOrXml.contains(it))) {
      SqlNode sqlNode = MybatisParser.parse(this.sqlOrXml);
      this.sqlOrXml = sqlNode.getSql(varMap);
      this.parameters = sqlNode.getParameters();
    } else {
      normal(varMap);
    }
  }

  private void normal(Map<String, Object> varMap) {
    this.sqlOrXml = TextSqlNode.parseSql(this.sqlOrXml, varMap, parameters);
    this.sqlOrXml =
        this.sqlOrXml == null
            ? null
            : REPLACE_MULTI_WHITE_LINE.matcher(this.sqlOrXml.trim()).replaceAll("\r\n");
  }

  public SQLModule getSqlModule() {
    return sqlModule;
  }

  BoundSql copy(String newSqlOrXml) {
    BoundSql boundSql = new BoundSql();
    boundSql.parameters = this.parameters;
    boundSql.bindParameters = this.bindParameters;
    boundSql.sqlOrXml = newSqlOrXml;
    boundSql.excludeColumns = this.excludeColumns;
    boundSql.sqlModule = this.sqlModule;
    boundSql.runtimeContext = this.runtimeContext;
    return boundSql;
  }

  public Set<String> getExcludeColumns() {
    return excludeColumns;
  }

  public void setExcludeColumns(Set<String> excludeColumns) {
    this.excludeColumns = excludeColumns;
  }

  /** 娣诲姞SQL鍙傛暟 */
  public void addParameter(Object value) {
    parameters.add(value);
  }

  /** 鑾峰彇瑕佹墽琛岀殑SQL */
  public String getSql() {
    return sqlOrXml;
  }

  /** 璁剧疆瑕佹墽琛岀殑SQL */
  public void setSql(String sql) {
    this.sqlOrXml = sql;
  }

  /** 鑾峰彇瑕佹墽琛岀殑鍙傛暟 */
  public Object[] getParameters() {
    return parameters.toArray();
  }

  public List<Object[]> getBatchParameters() {
    List<Object[]> args = new ArrayList<>();
    parameters.forEach(parameter -> args.add((Object[]) parameter));
    return args;
  }

  public List<SqlParameter> getDeclareParameters() {
    return this.parameters.stream()
        .map(
            it -> {
              if (it instanceof SqlParameter) {
                SqlParameter p = (SqlParameter) it;
                if (p.getName() != null) {
                  return new SqlOutParameter(p.getName(), p.getSqlType());
                }
              }
              return new SqlParameter(Types.NULL);
            })
        .collect(Collectors.toList());
  }

  /** 璁剧疆瑕佹墽琛岀殑鍙傛暟 */
  public void setParameters(List<Object> parameters) {
    this.parameters = parameters;
  }

  public RuntimeContext getRuntimeContext() {
    return runtimeContext;
  }

  /** 鑾峰彇缂撳瓨鍊?*/
  @SuppressWarnings({"unchecked"})
  private <T> T getCacheValue(String sql, Object[] params, Supplier<T> supplier) {
    if (sqlModule.getCacheName() == null) {
      return supplier.get();
    }
    String cacheKey = sqlModule.getSqlCache().buildSqlCacheKey(sql, params);
    Object cacheValue = sqlModule.getSqlCache().get(sqlModule.getCacheName(), cacheKey);
    if (cacheValue != null) {
      return (T) cacheValue;
    }
    T value = supplier.get();
    sqlModule.getSqlCache().put(sqlModule.getCacheName(), cacheKey, value, sqlModule.getTtl());
    return value;
  }

  /** 鑾峰彇缂撳瓨鍊?*/
  @SuppressWarnings("unchecked")
  <T> T execute(List<SQLInterceptor> interceptors, Supplier<T> supplier, boolean cacheable) {
    RequestEntity requestEntity = RequestContext.getRequestEntity();
    interceptors.forEach(interceptor -> interceptor.preHandle(this, requestEntity));
    Supplier<T> newSupplier =
        () -> {
          Object result;
          try {
            result = supplier.get();
            for (SQLInterceptor interceptor : interceptors) {
              result = interceptor.postHandle(this, result, requestEntity);
            }
          } catch (Throwable e) {
            interceptors.forEach(
                interceptor -> interceptor.handleException(this, e, requestEntity));
            throw e;
          }
          return (T) result;
        };
    if (cacheable) {
      return getCacheValue(this.getSql(), this.getParameters(), newSupplier);
    }
    return newSupplier.get();
  }

  <T> T execute(List<SQLInterceptor> interceptors, Supplier<T> supplier) {
    return execute(interceptors, supplier, true);
  }
}

