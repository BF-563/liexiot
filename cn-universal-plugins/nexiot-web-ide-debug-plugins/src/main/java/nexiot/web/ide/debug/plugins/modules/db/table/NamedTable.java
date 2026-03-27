package liexiot.web.ide.debug.plugins.modules.db.table;

import cn.universal.core.engine.annotation.Comment;
import cn.universal.core.engine.runtime.RuntimeContext;
import liexiot.web.ide.debug.plugins.core.context.RequestContext;
import liexiot.web.ide.debug.plugins.core.context.RequestEntity;
import liexiot.web.ide.debug.plugins.core.exception.MagicAPIException;
import liexiot.web.ide.debug.plugins.core.model.Attributes;
import liexiot.web.ide.debug.plugins.modules.db.BoundSql;
import liexiot.web.ide.debug.plugins.modules.db.SQLModule;
import liexiot.web.ide.debug.plugins.modules.db.inteceptor.NamedTableInterceptor;
import liexiot.web.ide.debug.plugins.modules.db.model.Page;
import liexiot.web.ide.debug.plugins.modules.db.model.SqlMode;
import java.beans.Transient;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;

/**
 * 鍗曡〃鎿嶄綔API
 *
 * @author mxd
 */
public class NamedTable extends Attributes<Object> {

  String tableName;

  SQLModule sqlModule;

  String primary;

  String logicDeleteColumn;

  Object logicDeleteValue;

  Map<String, Object> columns = new HashMap<>();

  List<String> fields = new ArrayList<>();

  List<String> groups = new ArrayList<>();

  List<String> orders = new ArrayList<>();

  Set<String> excludeColumns = new HashSet<>();

  Function<String, String> rowMapColumnMapper;

  Object defaultPrimaryValue;

  boolean useLogic = false;

  boolean withBlank = false;

  List<NamedTableInterceptor> namedTableInterceptors;

  Where where = new Where(this);

  public NamedTable(
      String tableName,
      SQLModule sqlModule,
      Function<String, String> rowMapColumnMapper,
      List<NamedTableInterceptor> namedTableInterceptors) {
    this.tableName = tableName;
    this.sqlModule = sqlModule;
    this.rowMapColumnMapper = rowMapColumnMapper;
    this.namedTableInterceptors = namedTableInterceptors;
    this.logicDeleteColumn = sqlModule.getLogicDeleteColumn();
    String deleteValue = sqlModule.getLogicDeleteValue();
    this.logicDeleteValue = deleteValue;
    if (deleteValue != null) {
      boolean isString = deleteValue.startsWith("'") || deleteValue.startsWith("\"");
      if (isString && deleteValue.length() > 2) {
        this.logicDeleteValue = deleteValue.substring(1, deleteValue.length() - 1);
      } else {
        try {
          this.logicDeleteValue = Integer.parseInt(deleteValue);
        } catch (NumberFormatException e) {
          this.logicDeleteValue = deleteValue;
        }
      }
    }
  }

  private NamedTable() {}

  @Override
  @Comment("鍏嬮殕")
  public NamedTable clone() {
    NamedTable namedTable = new NamedTable();
    namedTable.tableName = this.tableName;
    namedTable.sqlModule = this.sqlModule;
    namedTable.primary = this.primary;
    namedTable.logicDeleteValue = this.logicDeleteValue;
    namedTable.logicDeleteColumn = this.logicDeleteColumn;
    namedTable.columns = new HashMap<>(this.columns);
    namedTable.fields = new ArrayList<>(fields);
    namedTable.groups = new ArrayList<>(groups);
    namedTable.orders = new ArrayList<>(orders);
    namedTable.excludeColumns = new HashSet<>(excludeColumns);
    namedTable.rowMapColumnMapper = this.rowMapColumnMapper;
    namedTable.defaultPrimaryValue = this.defaultPrimaryValue;
    namedTable.useLogic = this.useLogic;
    namedTable.withBlank = this.withBlank;
    namedTable.where = this.where == null ? null : this.where.clone();
    namedTable.namedTableInterceptors = this.namedTableInterceptors;
    namedTable.properties = this.properties;
    return namedTable;
  }

  @Comment("浣跨敤閫昏緫鍒犻櫎")
  public NamedTable logic() {
    this.useLogic = true;
    return this;
  }

  @Comment("鏇存柊绌哄€?)
  public NamedTable withBlank() {
    this.withBlank = true;
    return this;
  }

  @Comment("璁剧疆涓婚敭鍚嶏紝update鏃朵娇鐢?)
  public NamedTable primary(@Comment(name = "primary", value = "涓婚敭鍒?) String primary) {
    this.primary = rowMapColumnMapper.apply(primary);
    return this;
  }

  @Comment("璁剧疆涓婚敭鍚嶏紝骞惰缃粯璁や富閿€?涓昏鐢ㄤ簬insert)")
  public NamedTable primary(
      @Comment(name = "primary", value = "涓婚敭鍒?) String primary,
      @Comment(name = "defaultPrimaryValue", value = "榛樿鍊?) Serializable defaultPrimaryValue) {
    this.primary = rowMapColumnMapper.apply(primary);
    this.defaultPrimaryValue = defaultPrimaryValue;
    return this;
  }

  @Comment("璁剧疆涓婚敭鍚嶏紝骞惰缃粯璁や富閿€?涓昏鐢ㄤ簬insert)")
  public NamedTable primary(
      @Comment(name = "primary", value = "涓婚敭鍒?) String primary,
      @Comment(name = "defaultPrimaryValue", value = "榛樿鍊?) Supplier<Object> defaultPrimaryValue) {
    this.primary = rowMapColumnMapper.apply(primary);
    this.defaultPrimaryValue = defaultPrimaryValue;
    return this;
  }

  @Comment("鎷兼帴where")
  public Where where() {
    return where;
  }

  @Comment("璁剧疆鍗曞垪鐨勫€?)
  public NamedTable column(
      @Comment(name = "property", value = "鍒楀悕") String property,
      @Comment(name = "value", value = "鍊?) Object value) {
    this.columns.put(rowMapColumnMapper.apply(property), value);
    return this;
  }

  @Comment("璁剧疆鏌ヨ鐨勫垪锛屽`columns('a','b','c')`")
  public NamedTable columns(@Comment(name = "properties", value = "鍚勯」鍒?) String... properties) {
    if (properties != null) {
      for (String property : properties) {
        column(property);
      }
    }
    return this;
  }

  @Comment("璁剧疆瑕佹帓闄ょ殑鍒?)
  public NamedTable exclude(@Comment(name = "property", value = "鎺掗櫎鐨勫垪") String property) {
    if (property != null) {
      excludeColumns.add(property);
    }
    return this;
  }

  @Comment("璁剧疆瑕佹帓闄ょ殑鍒?)
  public NamedTable excludes(@Comment(name = "properties", value = "鎺掗櫎鐨勫垪") String... properties) {
    if (columns != null) {
      excludeColumns.addAll(Arrays.asList(properties));
    }
    return this;
  }

  @Comment("璁剧疆瑕佹帓闄ょ殑鍒?)
  public NamedTable excludes(
      @Comment(name = "properties", value = "鎺掗櫎鐨勫垪") List<String> properties) {
    if (columns != null) {
      excludeColumns.addAll(properties);
    }
    return this;
  }

  @Comment("璁剧疆鏌ヨ鐨勫垪锛屽`columns(['a','b','c'])`")
  public NamedTable columns(
      @Comment(name = "properties", value = "鏌ヨ鐨勫垪") Collection<String> properties) {
    if (properties != null) {
      properties.stream()
          .filter(StringUtils::isNotBlank)
          .map(rowMapColumnMapper)
          .forEach(this.fields::add);
    }
    return this;
  }

  @Comment("璁剧疆鏌ヨ鐨勫垪锛屽`column('a')`")
  public NamedTable column(@Comment(name = "property", value = "鏌ヨ鐨勫垪") String property) {
    if (StringUtils.isNotBlank(property)) {
      this.fields.add(this.rowMapColumnMapper.apply(property));
    }
    return this;
  }

  @Comment("鎷兼帴`order by xxx asc/desc`")
  public NamedTable orderBy(
      @Comment(name = "property", value = "瑕佹帓搴忕殑鍒?) String property,
      @Comment(name = "sort", value = "`asc`鎴朻desc`") String sort) {
    this.orders.add(rowMapColumnMapper.apply(property) + " " + sort);
    return this;
  }

  @Comment("鎷兼帴`order by xxx asc`")
  public NamedTable orderBy(@Comment(name = "property", value = "瑕佹帓搴忕殑鍒?) String property) {
    return orderBy(property, "asc");
  }

  @Comment("鎷兼帴`order by xxx desc`")
  public NamedTable orderByDesc(@Comment(name = "property", value = "瑕佹帓搴忕殑鍒?) String property) {
    return orderBy(property, "desc");
  }

  @Comment("鎷兼帴`group by`")
  public NamedTable groupBy(@Comment(name = "properties", value = "瑕佸垎缁勭殑鍒?) String... properties) {
    this.groups.addAll(
        Arrays.stream(properties).map(rowMapColumnMapper).collect(Collectors.toList()));
    return this;
  }

  @Comment("鎵ц鎻掑叆,杩斿洖涓婚敭")
  public Object insert(RuntimeContext runtimeContext) {
    return insert(runtimeContext, null);
  }

  @Comment("鎵ц鎻掑叆,杩斿洖涓婚敭")
  public Object insert(
      RuntimeContext runtimeContext,
      @Comment(name = "data", value = "鍚勯」鍒楀拰鍊?) Map<String, Object> data) {
    if (data != null) {
      data.forEach((key, value) -> this.columns.put(rowMapColumnMapper.apply(key), value));
    }
    if (this.defaultPrimaryValue != null
        && StringUtils.isBlank(Objects.toString(this.columns.getOrDefault(this.primary, "")))) {
      if (this.defaultPrimaryValue instanceof Supplier) {
        this.columns.put(this.primary, ((Supplier<?>) this.defaultPrimaryValue).get());
      } else {
        this.columns.put(this.primary, this.defaultPrimaryValue);
      }
    }
    preHandle(SqlMode.INSERT);
    Collection<Map.Entry<String, Object>> entries = filterNotBlanks();
    if (entries.isEmpty()) {
      throw new MagicAPIException("鍙傛暟涓嶈兘涓虹┖");
    }
    StringBuilder builder = new StringBuilder();
    builder.append("insert into ");
    builder.append(tableName);
    builder.append("(");
    builder.append(StringUtils.join(entries.stream().map(Map.Entry::getKey).toArray(), ","));
    builder.append(") values (");
    builder.append(StringUtils.join(Collections.nCopies(entries.size(), "?"), ","));
    builder.append(")");
    Object value =
        sqlModule.insert(
            new BoundSql(
                runtimeContext,
                builder.toString(),
                entries.stream().map(Map.Entry::getValue).collect(Collectors.toList()),
                sqlModule),
            this.primary);
    if (value == null && StringUtils.isNotBlank(this.primary)) {
      return this.columns.get(this.primary);
    }
    return value;
  }

  @Comment("鎵цdelete璇彞")
  public int delete(RuntimeContext runtimeContext) {
    preHandle(SqlMode.DELETE);
    if (useLogic) {
      Map<String, Object> dataMap = new HashMap<>();
      dataMap.put(logicDeleteColumn, logicDeleteValue);
      return update(runtimeContext, dataMap);
    }
    if (where.isEmpty()) {
      throw new MagicAPIException("delete璇彞涓嶈兘娌℃湁鏉′欢");
    }
    StringBuilder builder = new StringBuilder();
    builder.append("delete from ");
    builder.append(tableName);
    builder.append(where.getSql());
    return sqlModule.update(
        new BoundSql(runtimeContext, builder.toString(), where.getParams(), sqlModule));
  }

  @Comment("淇濆瓨鍒拌〃涓紝褰撲富閿湁鍊兼椂鍒欎慨鏀癸紝鍚﹀垯鎻掑叆")
  public Object save(RuntimeContext runtimeContext) {
    return this.save(runtimeContext, null, false);
  }

  @Comment("淇濆瓨鍒拌〃涓紝褰撲富閿湁鍊兼椂鍒欎慨鏀癸紝鍚﹀垯鎻掑叆")
  public Object save(
      RuntimeContext runtimeContext,
      @Comment(name = "data", value = "鍚勯」鍒楀拰鍊?) Map<String, Object> data,
      @Comment(name = "beforeQuery", value = "鏄惁鏍规嵁id鏌ヨ鏈夋病鏈夋暟鎹?) boolean beforeQuery) {
    if (StringUtils.isBlank(this.primary)) {
      throw new MagicAPIException("璇疯缃富閿?);
    }
    if (data != null) {
      data.forEach((key, value) -> this.columns.put(rowMapColumnMapper.apply(key), value));
    }
    Object primaryValue = this.columns.get(this.primary);
    if (data != null && StringUtils.isBlank(Objects.toString(primaryValue, ""))) {
      primaryValue = data.get(this.primary);
    }
    if (beforeQuery) {
      if (primaryValue != null && StringUtils.isNotBlank(Objects.toString(primaryValue))) {
        List<Object> params = new ArrayList<>();
        params.add(primaryValue);
        Integer count =
            sqlModule.selectInt(
                new BoundSql(
                    runtimeContext,
                    "select count(*) count from "
                        + this.tableName
                        + " where "
                        + this.primary
                        + " = ?",
                    params,
                    sqlModule));
        if (count == 0) {
          return insert(runtimeContext, data);
        }
        return update(runtimeContext, data);
      } else {
        return insert(runtimeContext, data);
      }
    }

    if (primaryValue != null && StringUtils.isNotBlank(Objects.toString(primaryValue, ""))) {
      return update(runtimeContext, data);
    }
    return insert(runtimeContext, data);
  }

  @Comment("淇濆瓨鍒拌〃涓紝褰撲富閿湁鍊兼椂鍒欎慨鏀癸紝鍚﹀垯鎻掑叆")
  public Object save(
      RuntimeContext runtimeContext,
      @Comment(name = "beforeQuery", value = "鏄惁鏍规嵁id鏌ヨ鏈夋病鏈夋暟鎹?) boolean beforeQuery) {
    return this.save(runtimeContext, null, beforeQuery);
  }

  @Comment("淇濆瓨鍒拌〃涓紝褰撲富閿湁鍊兼椂鍒欎慨鏀癸紝鍚﹀垯鎻掑叆")
  public Object save(
      RuntimeContext runtimeContext,
      @Comment(name = "data", value = "鍚勯」鍒楀拰鍊?) Map<String, Object> data) {
    return this.save(runtimeContext, data, false);
  }

  @Comment("鎵归噺鎻掑叆")
  public int batchInsert(
      RuntimeContext runtimeContext,
      @Comment(name = "collection", value = "鍚勯」鍒楀拰鍊?) Collection<Map<String, Object>> collection,
      @Comment("batchSize") int batchSize) {
    Set<String> keys =
        collection.stream().flatMap(it -> it.keySet().stream()).collect(Collectors.toSet());
    if (keys.isEmpty()) {
      throw new MagicAPIException("瑕佹彃鍏ョ殑鍒椾笉鑳戒负绌?);
    }
    StringBuilder builder = new StringBuilder();
    builder.append("insert into ");
    builder.append(tableName);
    builder.append("(");
    builder.append(
        StringUtils.join(keys.stream().map(rowMapColumnMapper).collect(Collectors.toList()), ","));
    builder.append(") values (");
    builder.append(StringUtils.join(Collections.nCopies(keys.size(), "?"), ","));
    builder.append(")");
    return this.sqlModule.batchUpdate(
        runtimeContext,
        builder.toString(),
        batchSize,
        collection.stream()
            .map(it -> keys.stream().map(it::get).toArray())
            .collect(Collectors.toList()));
  }

  @Comment("鎵归噺鎻掑叆")
  public int batchInsert(
      RuntimeContext runtimeContext,
      @Comment(name = "collection", value = "鍚勯」鍒楀拰鍊?) Collection<Map<String, Object>> collection) {
    return batchInsert(runtimeContext, collection, 100);
  }

  @Comment("鎵ц`select`鏌ヨ")
  public List<Map<String, Object>> select(RuntimeContext runtimeContext) {
    preHandle(SqlMode.SELECT);
    return sqlModule.select(buildSelect(runtimeContext));
  }

  @Comment("鎵ц`selectOne`鏌ヨ")
  public Map<String, Object> selectOne(RuntimeContext runtimeContext) {
    preHandle(SqlMode.SELECT_ONE);
    return sqlModule.selectOne(buildSelect(runtimeContext));
  }

  @Comment("鎵ц鍒嗛〉鏌ヨ")
  public Object page(RuntimeContext runtimeContext) {
    preHandle(SqlMode.PAGE);
    return sqlModule.page(buildSelect(runtimeContext));
  }

  @Comment("鎵ц鍒嗛〉鏌ヨ锛屽垎椤垫潯浠舵墜鍔ㄤ紶鍏?)
  public Object page(
      RuntimeContext runtimeContext,
      @Comment(name = "limit", value = "闄愬埗鏉℃暟") long limit,
      @Comment(name = "offset", value = "璺宠繃鏉℃暟") long offset) {
    preHandle(SqlMode.PAGE);
    return sqlModule.page(buildSelect(runtimeContext), new Page(limit, offset));
  }

  @Comment("鎵цupdate璇彞")
  public int update(RuntimeContext runtimeContext) {
    return update(runtimeContext, null);
  }

  @Comment("鎵цupdate璇彞")
  public int update(
      RuntimeContext runtimeContext,
      @Comment(name = "data", value = "鍚勯」鍒楀拰鍊?) Map<String, Object> data,
      @Comment(name = "isUpdateBlank", value = "鏄惁鏇存柊绌哄€煎瓧娈?) boolean isUpdateBlank) {
    if (null != data) {
      data.forEach((key, value) -> this.columns.put(rowMapColumnMapper.apply(key), value));
    }
    preHandle(SqlMode.UPDATE);
    Object primaryValue = null;
    if (StringUtils.isNotBlank(this.primary)) {
      primaryValue = this.columns.remove(this.primary);
    }
    this.withBlank = isUpdateBlank;
    List<Map.Entry<String, Object>> entries = new ArrayList<>(filterNotBlanks());
    if (entries.isEmpty()) {
      throw new MagicAPIException("瑕佷慨鏀圭殑鍒椾笉鑳戒负绌?);
    }
    StringBuilder builder = new StringBuilder();
    builder.append("update ");
    builder.append(tableName);
    builder.append(" set ");
    List<Object> params = new ArrayList<>();
    for (int i = 0, size = entries.size(); i < size; i++) {
      Map.Entry<String, Object> entry = entries.get(i);
      builder.append(entry.getKey()).append(" = ?");
      params.add(entry.getValue());
      if (i + 1 < size) {
        builder.append(",");
      }
    }
    if (!where.isEmpty()) {
      builder.append(where.getSql());
      params.addAll(where.getParams());
    } else if (primaryValue != null) {
      builder.append(" where ").append(this.primary).append(" = ?");
      params.add(primaryValue);
    } else {
      throw new MagicAPIException("涓婚敭鍊间笉鑳戒负绌?);
    }
    return sqlModule.update(new BoundSql(runtimeContext, builder.toString(), params, sqlModule));
  }

  @Comment("鎵цupdate璇彞")
  public int update(
      RuntimeContext runtimeContext,
      @Comment(name = "data", value = "鍚勯」鍒楀拰鍊?) Map<String, Object> data) {
    return update(runtimeContext, data, this.withBlank);
  }

  @Comment("鏌ヨ鏉℃暟")
  public int count(RuntimeContext runtimeContext) {
    preHandle(SqlMode.COUNT);
    StringBuilder builder = new StringBuilder();
    builder.append("select count(1) from ").append(tableName);
    List<Object> params = buildWhere(builder);
    return sqlModule.selectInt(new BoundSql(runtimeContext, builder.toString(), params, sqlModule));
  }

  @Comment("鍒ゆ柇鏄惁瀛樺湪")
  public boolean exists(RuntimeContext runtimeContext) {
    return count(runtimeContext) > 0;
  }

  private Collection<Map.Entry<String, Object>> filterNotBlanks() {
    if (this.withBlank) {
      return this.columns.entrySet().stream()
          .filter(it -> !excludeColumns.contains(it.getKey()))
          .collect(Collectors.toList());
    }
    return this.columns.entrySet().stream()
        .filter(it -> StringUtils.isNotBlank(Objects.toString(it.getValue(), "")))
        .filter(it -> !excludeColumns.contains(it.getKey()))
        .collect(Collectors.toList());
  }

  private void preHandle(SqlMode sqlMode) {
    if (this.namedTableInterceptors != null) {
      this.namedTableInterceptors.forEach(interceptor -> interceptor.preHandle(sqlMode, this));
    }
  }

  private BoundSql buildSelect(RuntimeContext runtimeContext) {
    StringBuilder builder = new StringBuilder();
    builder.append("select ");
    List<String> fields =
        this.fields.stream()
            .filter(it -> !excludeColumns.contains(it))
            .collect(Collectors.toList());
    if (fields.isEmpty()) {
      builder.append("*");
    } else {
      builder.append(StringUtils.join(fields, ","));
    }
    builder.append(" from ").append(tableName);
    List<Object> params = buildWhere(builder);
    if (!groups.isEmpty()) {
      builder.append(" group by ");
      builder.append(String.join(",", groups));
    }
    if (!orders.isEmpty()) {
      builder.append(" order by ");
      builder.append(String.join(",", orders));
    }
    BoundSql boundSql = new BoundSql(runtimeContext, builder.toString(), params, sqlModule);
    boundSql.setExcludeColumns(excludeColumns);
    return boundSql;
  }

  private List<Object> buildWhere(StringBuilder builder) {
    List<Object> params = new ArrayList<>();
    if (!where.isEmpty()) {
      where.and();
      where.ne(useLogic, logicDeleteColumn, logicDeleteValue);
      builder.append(where.getSql());
      params.addAll(where.getParams());
    } else if (useLogic) {
      where.ne(logicDeleteColumn, logicDeleteValue);
      builder.append(where.getSql());
      params.addAll(where.getParams());
    }
    return params;
  }

  /**
   * 鑾峰彇鏌ヨ鐨勮〃鍚?   *
   * @return 琛ㄥ悕
   */
  @Transient
  public String getTableName() {
    return tableName;
  }

  /**
   * 璁剧疆琛ㄥ悕
   *
   * @param tableName 琛ㄥ悕
   */
  @Transient
  public void setTableName(String tableName) {
    this.tableName = tableName;
  }

  /** 鑾峰彇SQL妯″潡 */
  @Transient
  public SQLModule getSqlModule() {
    return sqlModule;
  }

  /** 鑾峰彇涓婚敭鍒?*/
  @Transient
  public String getPrimary() {
    return primary;
  }

  /** 鑾峰彇閫昏緫鍒犻櫎鍒?*/
  @Transient
  public String getLogicDeleteColumn() {
    return logicDeleteColumn;
  }

  /** 鑾峰彇閫昏緫鍒犻櫎鍊?*/
  @Transient
  public Object getLogicDeleteValue() {
    return logicDeleteValue;
  }

  /** 鑾峰彇璁剧疆鐨刢olumns */
  @Transient
  public Map<String, Object> getColumns() {
    return columns;
  }

  /** 璁剧疆columns */
  @Transient
  public void setColumns(Map<String, Object> columns) {
    this.columns = columns;
  }

  /** 鑾峰彇璁剧疆鐨刦ields */
  @Transient
  public List<String> getFields() {
    return fields;
  }

  /** 璁剧疆 fields */
  @Transient
  public void setFields(List<String> fields) {
    this.fields = fields;
  }

  /** 鑾峰彇璁剧疆鐨刧roup */
  @Transient
  public List<String> getGroups() {
    return groups;
  }

  /** 璁剧疆 group */
  @Transient
  public void setGroups(List<String> groups) {
    this.groups = groups;
  }

  /** 鑾峰彇璁剧疆鐨刼rder */
  @Transient
  public List<String> getOrders() {
    return orders;
  }

  /** 璁剧疆 order */
  @Transient
  public void setOrders(List<String> orders) {
    this.orders = orders;
  }

  /** 鑾峰彇璁剧疆鐨勬帓闄ょ殑鍒?*/
  @Transient
  public Set<String> getExcludeColumns() {
    return excludeColumns;
  }

  /** 璁剧疆鎺掗櫎鐨勫垪 */
  @Transient
  public void setExcludeColumns(Set<String> excludeColumns) {
    this.excludeColumns = excludeColumns;
  }

  /**
   * 涓婚敭榛樿鍊?   *
   * @return
   */
  @Transient
  public Object getDefaultPrimaryValue() {
    return defaultPrimaryValue;
  }

  /** 鏄惁璁鹃€昏緫浜嗛€昏緫鍒犻櫎 */
  @Transient
  public boolean isUseLogic() {
    return useLogic;
  }

  /** 璁剧疆鏄惁浣跨敤閫昏緫鍒犻櫎 */
  @Transient
  public void setUseLogic(boolean useLogic) {
    this.useLogic = useLogic;
  }

  /** 鑾峰彇鏄惁涓嶈繃婊ょ┖鍙傛暟 */
  @Transient
  public boolean isWithBlank() {
    return withBlank;
  }

  /** 璁剧疆鏄惁涓嶈繃婊ょ┖鍙傛暟 */
  @Transient
  public void setWithBlank(boolean withBlank) {
    this.withBlank = withBlank;
  }

  /** 鑾峰彇where */
  @Transient
  public Where getWhere() {
    return where;
  }

  /** 鑾峰彇RequestEntity */
  @Transient
  public RequestEntity getRequestEntity() {
    return RequestContext.getRequestEntity();
  }
}

