package liexiot.web.ide.debug.plugins.modules.db.table;

import cn.universal.core.engine.annotation.Comment;
import cn.universal.core.engine.functions.StreamExtension;
import cn.universal.core.engine.runtime.RuntimeContext;
import java.beans.Transient;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import org.apache.commons.lang3.StringUtils;

/**
 * 鍗曡〃API鐨刉here
 *
 * @author mxd
 */
public class Where {

  private final List<String> tokens = new ArrayList<>();

  private final List<Object> params = new ArrayList<>();

  private final NamedTable namedTable;

  private final boolean needWhere;

  private boolean notNull = false;

  private boolean notBlank = false;

  public Where(NamedTable namedTable) {
    this(namedTable, true);
  }

  public Where(NamedTable namedTable, boolean needWhere) {
    this.namedTable = namedTable;
    this.needWhere = needWhere;
  }

  @Override
  @Comment("鍏嬮殕")
  public Where clone() {
    Where where = new Where(this.namedTable, this.needWhere);
    where.tokens.addAll(this.tokens);
    where.params.addAll(this.params);
    where.notNull = this.notNull;
    where.notBlank = this.notBlank;
    return where;
  }

  @Comment("杩囨护`null`鐨勫弬鏁?)
  public Where notNull() {
    return notNull(true);
  }

  @Comment("杩囨护`blank`鐨勫弬鏁?)
  public Where notBlank() {
    return notBlank(true);
  }

  @Comment("鏄惁杩囨护`null`鐨勫弬鏁?)
  public Where notNull(boolean flag) {
    this.notNull = flag;
    return this;
  }

  @Comment("鏄惁杩囨护`blank`鐨勫弬鏁?)
  public Where notBlank(boolean flag) {
    this.notBlank = flag;
    return this;
  }

  @Comment("绛変簬`=`,濡傦細`eq('name', '鑰佺帇') ---> name = '鑰佺帇'`")
  public Where eq(
      @Comment(name = "column", value = "鏁版嵁搴撲腑鐨勫垪鍚?) String column,
      @Comment(name = "value", value = "鍊?) Object value) {
    return eq(true, column, value);
  }

  @Comment("绛変簬`=`,濡傦細`eq('name', '鑰佺帇') ---> name = '鑰佺帇'`")
  public Where eq(
      @Comment(name = "condition", value = "鍒ゆ柇琛ㄨ揪寮忥紝褰撲负true鏃舵嫾鎺ユ潯浠?) boolean condition,
      @Comment(name = "column", value = "鏁版嵁搴撲腑鐨勫垪鍚?) String column,
      @Comment(name = "value", value = "鍊?) Object value) {
    if (condition && filterNullAndBlank(value)) {
      tokens.add(namedTable.rowMapColumnMapper.apply(column));
      if (value == null) {
        append(" is null");
      } else {
        params.add(value);
        append(" = ?");
      }
      appendAnd();
    }
    return this;
  }

  @Comment("涓嶇瓑浜巂<>`,濡傦細`ne('name', '鑰佺帇') ---> name <> '鑰佺帇'`")
  public Where ne(
      @Comment(name = "column", value = "鏁版嵁搴撲腑鐨勫垪鍚?) String column,
      @Comment(name = "value", value = "鍊?) Object value) {
    return ne(true, column, value);
  }

  @Comment("涓嶇瓑浜巂<>`,濡傦細`ne('name', '鑰佺帇') ---> name <> '鑰佺帇'`")
  public Where ne(
      @Comment(name = "condition", value = "鍒ゆ柇琛ㄨ揪寮忥紝褰撲负true鏃舵嫾鎺ユ潯浠?) boolean condition,
      @Comment(name = "column", value = "鏁版嵁搴撲腑鐨勫垪鍚?) String column,
      @Comment(name = "value", value = "鍊?) Object value) {
    if (condition && filterNullAndBlank(value)) {
      append(namedTable.rowMapColumnMapper.apply(column));
      if (value == null) {
        append("is not null");
      } else {
        params.add(value);
        append("<> ?");
      }
      appendAnd();
    }
    return this;
  }

  @Comment("灏忎簬`<`,濡傦細`lt('age', 18) ---> age < 18")
  public Where lt(
      @Comment(name = "column", value = "鏁版嵁搴撲腑鐨勫垪鍚?) String column,
      @Comment(name = "value", value = "鍊?) Object value) {
    return lt(true, column, value);
  }

  @Comment("灏忎簬`<`,濡傦細`lt('age', 18) ---> age < 18")
  public Where lt(
      @Comment(name = "condition", value = "鍒ゆ柇琛ㄨ揪寮忥紝褰撲负true鏃舵嫾鎺ユ潯浠?) boolean condition,
      @Comment(name = "column", value = "鏁版嵁搴撲腑鐨勫垪鍚?) String column,
      @Comment(name = "value", value = "鍊?) Object value) {
    return append(condition, column, " < ?", value);
  }

  @Comment("灏忎簬绛変簬`<=`,濡傦細`lte('age', 18) ---> age <= 18")
  public Where lte(
      @Comment(name = "column", value = "鏁版嵁搴撲腑鐨勫垪鍚?) String column,
      @Comment(name = "value", value = "鍊?) Object value) {
    return lte(true, column, value);
  }

  @Comment("灏忎簬绛変簬`<=`,濡傦細`lte('age', 18) ---> age <= 18")
  public Where lte(
      @Comment(name = "condition", value = "鍒ゆ柇琛ㄨ揪寮忥紝褰撲负true鏃舵嫾鎺ユ潯浠?) boolean condition,
      @Comment(name = "column", value = "鏁版嵁搴撲腑鐨勫垪鍚?) String column,
      @Comment(name = "value", value = "鍊?) Object value) {
    return append(condition, column, " <= ?", value);
  }

  @Comment("澶т簬`>`,濡傦細`get('age', 18) ---> age > 18")
  public Where gt(
      @Comment(name = "column", value = "鏁版嵁搴撲腑鐨勫垪鍚?) String column,
      @Comment(name = "value", value = "鍊?) Object value) {
    return gt(true, column, value);
  }

  @Comment("澶т簬`>`,濡傦細`get('age', 18) ---> age > 18")
  public Where gt(
      @Comment(name = "condition", value = "鍒ゆ柇琛ㄨ揪寮忥紝褰撲负true鏃舵嫾鎺ユ潯浠?) boolean condition,
      @Comment(name = "column", value = "鏁版嵁搴撲腑鐨勫垪鍚?) String column,
      @Comment(name = "value", value = "鍊?) Object value) {
    return append(condition, column, " > ?", value);
  }

  @Comment("澶т簬绛変簬`>=`,濡傦細`get('age', 18) ---> age >= 18")
  public Where gte(
      @Comment(name = "column", value = "鏁版嵁搴撲腑鐨勫垪鍚?) String column,
      @Comment(name = "value", value = "鍊?) Object value) {
    return gte(true, column, value);
  }

  @Comment("澶т簬绛変簬`>=`,濡傦細`get('age', 18) ---> age >= 18")
  public Where gte(
      @Comment(name = "condition", value = "鍒ゆ柇琛ㄨ揪寮忥紝褰撲负true鏃舵嫾鎺ユ潯浠?) boolean condition,
      @Comment(name = "column", value = "鏁版嵁搴撲腑鐨勫垪鍚?) String column,
      @Comment(name = "value", value = "鍊?) Object value) {
    return append(condition, column, " >= ?", value);
  }

  @Comment("`in`,濡傦細`in('age', [1,2,3]) ---> age in (1,2,3)")
  public Where in(
      @Comment(name = "column", value = "鏁版嵁搴撲腑鐨勫垪鍚?) String column,
      @Comment(name = "value", value = "鍊?) Object value) {
    return in(true, column, value);
  }

  @Comment("`in`,濡傦細`in('age', [1,2,3]) ---> age in (1,2,3)")
  public Where in(
      @Comment(name = "condition", value = "鍒ゆ柇琛ㄨ揪寮忥紝褰撲负true鏃舵嫾鎺ユ潯浠?) boolean condition,
      @Comment(name = "column", value = "鏁版嵁搴撲腑鐨勫垪鍚?) String column,
      @Comment(name = "value", value = "鍊?) Object value) {
    if (condition && value != null) {
      List<Object> objects = StreamExtension.arrayLikeToList(value);
      if (objects.size() > 0) {
        append(namedTable.rowMapColumnMapper.apply(column));
        append(" in (");
        append(String.join(",", Collections.nCopies(objects.size(), "?")));
        append(")");
        appendAnd();
        params.addAll(objects);
      }
    }
    return this;
  }

  @Comment("`not in`,濡傦細`notIn('age', [1,2,3]) ---> age not in (1,2,3)")
  public Where notIn(
      @Comment(name = "column", value = "鏁版嵁搴撲腑鐨勫垪鍚?) String column,
      @Comment(name = "value", value = "鍊?) Object value) {
    return notIn(true, column, value);
  }

  @Comment("`not in`,濡傦細`notIn('age', [1,2,3]) ---> age not in (1,2,3)")
  public Where notIn(
      @Comment(name = "condition", value = "鍒ゆ柇琛ㄨ揪寮忥紝褰撲负true鏃舵嫾鎺ユ潯浠?) boolean condition,
      @Comment(name = "column", value = "鏁版嵁搴撲腑鐨勫垪鍚?) String column,
      @Comment(name = "value", value = "鍊?) Object value) {
    if (condition && value != null) {
      List<Object> objects = StreamExtension.arrayLikeToList(value);
      if (objects.size() > 0) {
        append(namedTable.rowMapColumnMapper.apply(column));
        append("not in (");
        append(String.join(",", Collections.nCopies(objects.size(), "?")));
        append(")");
        appendAnd();
        params.addAll(objects);
      }
    }
    return this;
  }

  @Comment("`like`,濡傦細`like('name', '%鐜?') ---> name like '%鐜?'")
  public Where like(
      @Comment(name = "column", value = "鏁版嵁搴撲腑鐨勫垪鍚?) String column,
      @Comment(name = "value", value = "鍊?) Object value) {
    return like(true, column, value);
  }

  @Comment("`like`,濡傦細`like('name', '%鐜?') ---> name like '%鐜?'")
  public Where like(
      @Comment(name = "condition", value = "鍒ゆ柇琛ㄨ揪寮忥紝褰撲负true鏃舵嫾鎺ユ潯浠?) boolean condition,
      @Comment(name = "column", value = "鏁版嵁搴撲腑鐨勫垪鍚?) String column,
      @Comment(name = "value", value = "鍊?) Object value) {
    return append(condition, column, "like ?", value);
  }

  @Comment("`not like`,濡傦細`notLike('name', '%鐜?') ---> name not like '%鐜?'")
  public Where notLike(
      @Comment(name = "column", value = "鏁版嵁搴撲腑鐨勫垪鍚?) String column,
      @Comment(name = "value", value = "鍊?) Object value) {
    return notLike(true, column, value);
  }

  @Comment("`not like` ,濡傦細`notLike('name', '%鐜?') ---> name not like '%鐜?'")
  public Where notLike(
      @Comment(name = "condition", value = "鍒ゆ柇琛ㄨ揪寮忥紝褰撲负true鏃舵嫾鎺ユ潯浠?) boolean condition,
      @Comment(name = "column", value = "鏁版嵁搴撲腑鐨勫垪鍚?) String column,
      @Comment(name = "value", value = "鍊?) Object value) {
    return append(condition, column, "not like ?", value);
  }

  @Comment("`is null`,濡傦細`isNull('name') ---> name is null")
  public Where isNull(@Comment(name = "column", value = "鏁版嵁搴撲腑鐨勫垪鍚?) String column) {
    return isNull(true, column);
  }

  @Comment("`is null`,濡傦細`isNull('name') ---> name is null")
  public Where isNull(
      @Comment(name = "condition", value = "鍒ゆ柇琛ㄨ揪寮忥紝褰撲负true鏃舵嫾鎺ユ潯浠?) boolean condition,
      @Comment(name = "column", value = "鏁版嵁搴撲腑鐨勫垪鍚?) String column) {
    if (condition) {
      append(namedTable.rowMapColumnMapper.apply(column));
      append("is null");
      appendAnd();
    }
    return this;
  }

  @Comment("`is not null`,濡傦細`isNotNull('name') ---> name is not null")
  public Where isNotNull(@Comment(name = "column", value = "鏁版嵁搴撲腑鐨勫垪鍚?) String column) {
    return isNotNull(true, column);
  }

  @Comment("`is not null`,濡傦細`isNotNull('name') ---> name is not null")
  public Where isNotNull(
      @Comment(name = "condition", value = "鍒ゆ柇琛ㄨ揪寮忥紝褰撲负true鏃舵嫾鎺ユ潯浠?) boolean condition,
      @Comment(name = "column", value = "鏁版嵁搴撲腑鐨勫垪鍚?) String column) {
    if (condition) {
      append(namedTable.rowMapColumnMapper.apply(column));
      append("is not null");
      appendAnd();
    }
    return this;
  }

  @Comment("鎷兼帴`or`")
  public Where or() {
    appendOr();
    return this;
  }

  @Comment("鎷兼帴`and`")
  public Where and() {
    appendAnd();
    return this;
  }

  @Comment(
      "`and`宓屽锛屽and(it => it.eq('name','鏉庣櫧').ne('status','姝ｅ父') --> and (name = '鏉庣櫧' and status <> '姝ｅ父')")
  public Where and(@Comment(name = "function", value = "鍥炶皟鍑芥暟") Function<Object[], Where> function) {
    return and(true, function);
  }

  @Comment(
      "`and`宓屽锛屽and(it => it.eq('name','鏉庣櫧').ne('status','姝ｅ父') --> and (name = '鏉庣櫧' and status <> '姝ｅ父')")
  public Where and(
      @Comment(name = "condition", value = "鍒ゆ柇琛ㄨ揪寮忥紝褰撲负true鏃舵嫾鎺ユ潯浠?) boolean condition,
      @Comment(name = "function", value = "鍥炶皟鍑芥暟") Function<Object[], Where> function) {
    if (condition) {
      Where expr = function.apply(new Object[] {new Where(this.namedTable, false)});
      this.params.addAll(expr.params);
      append("(");
      append(expr.getSql());
      append(")");
      appendAnd();
    }
    return this;
  }

  @Comment("鎷兼帴`order by xxx asc/desc`")
  public Where orderBy(
      @Comment(name = "column", value = "瑕佹帓搴忕殑鍒?) String column,
      @Comment(name = "sort", value = "`asc`鎴朻desc`") String sort) {
    this.namedTable.orderBy(column, sort);
    return this;
  }

  @Comment("鎷兼帴`order by xxx asc`")
  public Where orderBy(@Comment(name = "column", value = "瑕佹帓搴忕殑鍒?) String column) {
    return orderBy(column, "asc");
  }

  @Comment("鎷兼帴`order by xxx desc`")
  public Where orderByDesc(@Comment(name = "column", value = "瑕佹帓搴忕殑鍒?) String column) {
    return orderBy(column, "desc");
  }

  @Comment("鎷兼帴`group by`")
  public Where groupBy(@Comment("瑕佸垎缁勭殑鍒?) String... columns) {
    this.namedTable.groupBy(columns);
    return this;
  }

  @Comment("淇濆瓨鍒拌〃涓紝褰撲富閿湁鍊兼椂鍒欎慨鏀癸紝鍚﹀垯鎻掑叆")
  public Object save(RuntimeContext runtimeContext) {
    return namedTable.save(runtimeContext);
  }

  @Comment("淇濆瓨鍒拌〃涓紝褰撲富閿湁鍊兼椂鍒欎慨鏀癸紝鍚﹀垯鎻掑叆")
  public Object save(
      RuntimeContext runtimeContext,
      @Comment(name = "beforeQuery", value = "鏄惁鏍规嵁id鏌ヨ鏈夋病鏈夋暟鎹?) boolean beforeQuery) {
    return namedTable.save(runtimeContext, beforeQuery);
  }

  @Comment("淇濆瓨鍒拌〃涓紝褰撲富閿湁鍊兼椂鍒欎慨鏀癸紝鍚﹀垯鎻掑叆")
  public Object save(
      RuntimeContext runtimeContext,
      @Comment(name = "data", value = "鍚勯」鍒楀拰鍊?) Map<String, Object> data) {
    return namedTable.save(runtimeContext, data);
  }

  @Comment("淇濆瓨鍒拌〃涓紝褰撲富閿湁鍊兼椂鍒欎慨鏀癸紝鍚﹀垯鎻掑叆")
  public Object save(
      RuntimeContext runtimeContext,
      @Comment(name = "data", value = "鍚勯」鍒楀拰鍊?) Map<String, Object> data,
      @Comment(name = "beforeQuery", value = "鏄惁鏍规嵁id鏌ヨ鏈夋病鏈夋暟鎹?) boolean beforeQuery) {
    return namedTable.save(runtimeContext, data, beforeQuery);
  }

  @Comment("鎵ц鎻掑叆璇彞锛岃繑鍥炰富閿?)
  public Object insert(RuntimeContext runtimeContext) {
    return namedTable.insert(runtimeContext);
  }

  @Comment("鎵ц鎻掑叆璇彞锛岃繑鍥炰富閿?)
  public Object insert(
      RuntimeContext runtimeContext,
      @Comment(name = "data", value = "鍚勯」鍒楀拰鍊?) Map<String, Object> data) {
    return namedTable.insert(runtimeContext, data);
  }

  @Comment("鎵цupdate璇彞")
  public int update(RuntimeContext runtimeContext) {
    return namedTable.update(runtimeContext);
  }

  @Comment("鎵цdelete璇彞")
  public int delete(RuntimeContext runtimeContext) {
    return namedTable.delete(runtimeContext);
  }

  @Comment("鎵цupdate璇彞")
  public int update(
      RuntimeContext runtimeContext,
      @Comment(name = "data", value = "鍚勯」鍒楀拰鍊?) Map<String, Object> data) {
    return namedTable.update(runtimeContext, data);
  }

  @Comment("鎵цupdate璇彞")
  public int update(
      RuntimeContext runtimeContext,
      @Comment(name = "data", value = "鍚勯」鍒楀拰鍊?) Map<String, Object> data,
      @Comment(name = "isUpdateBlank", value = "鏄惁鏇存柊绌哄€煎瓧娈?) boolean isUpdateBlank) {
    return namedTable.update(runtimeContext, data, isUpdateBlank);
  }

  @Comment("鎵ц鍒嗛〉鏌ヨ")
  public Object page(RuntimeContext runtimeContext) {
    return namedTable.page(runtimeContext);
  }

  @Comment("鎵ц鍒嗛〉鏌ヨ锛屽垎椤垫潯浠舵墜鍔ㄤ紶鍏?)
  public Object page(
      RuntimeContext runtimeContext,
      @Comment(name = "limit", value = "闄愬埗鏉℃暟") long limit,
      @Comment(name = "offset", value = "璺宠繃鏉℃暟") long offset) {
    return namedTable.page(runtimeContext, limit, offset);
  }

  @Comment("鎵цselect鏌ヨ")
  public List<Map<String, Object>> select(RuntimeContext runtimeContext) {
    return namedTable.select(runtimeContext);
  }

  @Comment("鎵цselectOne鏌ヨ")
  public Map<String, Object> selectOne(RuntimeContext runtimeContext) {
    return namedTable.selectOne(runtimeContext);
  }

  @Comment("鏌ヨ鏉℃暟")
  public int count(RuntimeContext runtimeContext) {
    return namedTable.count(runtimeContext);
  }

  @Comment("鏌ヨ鏄惁瀛樺湪")
  public boolean exists(RuntimeContext runtimeContext) {
    return namedTable.exists(runtimeContext);
  }

  @Transient
  public void appendAnd() {
    remove();
    tokens.add("and");
  }

  @Transient
  public void appendOr() {
    remove();
    tokens.add("or");
  }

  List<Object> getParams() {
    return params;
  }

  void remove() {
    int size = tokens.size();
    while (size > 0) {
      String token = tokens.get(size - 1);
      if ("and".equalsIgnoreCase(token) || "or".equalsIgnoreCase(token)) {
        tokens.remove(size - 1);
        size--;
      } else {
        break;
      }
    }
    while (size > 0) {
      String token = tokens.get(0);
      if ("and".equalsIgnoreCase(token) || "or".equalsIgnoreCase(token)) {
        tokens.remove(0);
        size--;
      } else {
        break;
      }
    }
  }

  boolean isEmpty() {
    return tokens.isEmpty();
  }

  @Transient
  public void append(String value) {
    tokens.add(value);
  }

  @Transient
  public void append(String sql, Object value) {
    tokens.add(sql);
    params.add(value);
  }

  String getSql() {
    remove();
    if (isEmpty()) {
      return "";
    }
    return (needWhere ? " where " : "") + String.join(" ", tokens);
  }

  boolean filterNullAndBlank(Object value) {
    if (notNull && value == null) {
      return false;
    }
    return !notBlank || !StringUtils.isEmpty(Objects.toString(value, ""));
  }

  private Where append(boolean append, String column, String condition, Object value) {
    if (append && filterNullAndBlank(value)) {
      append(namedTable.rowMapColumnMapper.apply(column));
      append(condition);
      appendAnd();
      params.add(value);
    }
    return this;
  }
}

