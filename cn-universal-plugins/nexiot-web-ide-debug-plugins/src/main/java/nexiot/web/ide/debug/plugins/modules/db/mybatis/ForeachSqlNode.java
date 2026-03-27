package liexiot.web.ide.debug.plugins.modules.db.mybatis;

import liexiot.web.ide.debug.plugins.utils.ScriptManager;
import java.lang.reflect.Array;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;

/**
 * 瀵瑰簲XML涓?<foreach>
 *
 * @author jmxd
 * @version : 2020-05-18
 */
public class ForeachSqlNode extends SqlNode {

  /** 鏁版嵁闆嗗悎锛屾敮鎸丆ollection銆佹暟缁?*/
  private String collection;

  /** item 鍙橀噺鍚?*/
  private String item;

  /** 鎷兼帴璧峰SQL */
  private String open;

  /** 鎷兼帴缁撴潫SQL */
  private String close;

  /** 鍒嗛殧绗?*/
  private String separator;

  /** 搴忓彿 */
  private String index;

  public void setCollection(String collection) {
    this.collection = collection;
  }

  public void setItem(String item) {
    this.item = item;
  }

  public void setOpen(String open) {
    this.open = open;
  }

  public void setClose(String close) {
    this.close = close;
  }

  public void setSeparator(String separator) {
    this.separator = separator;
  }

  public void setIndex(String index) {
    this.index = index;
  }

  @Override
  public String getSql(Map<String, Object> paramMap, List<Object> parameters) {
    // 鎻愬彇闆嗗悎
    Object value = ScriptManager.executeExpression(this.collection, paramMap);
    // 濡傛灉闆嗗悎涓虹┖锛屽垯杩囨护璇ヨ妭鐐?    if (value == null) {
      return "";
    }
    // 濡傛灉闆嗗悎鏄疌ollection瀵硅薄鎴栧叾瀛愮被锛屽垯杞垚鏁扮粍
    if (value instanceof Collection) {
      value = ((Collection) value).toArray();
    }
    // 鍒ゆ柇涓嶆槸鏁扮粍锛屽垯杩囨护瀛愯妭鐐瑰苟杩斿洖
    if (!value.getClass().isArray()) {
      return "";
    }
    // 寮€濮嬫嫾鎺QL,
    StringBuilder sqlBuilder = new StringBuilder(StringUtils.defaultString(this.open));
    boolean hasIndex = index != null && index.length() > 0;
    // 鑾峰彇鏁扮粍闀垮害
    int len = Array.getLength(value);
    for (int i = 0; i < len; i++) {
      // 瀛樺叆item瀵硅薄
      paramMap.put(this.item, Array.get(value, i));
      if (hasIndex) {
        paramMap.put(this.index, i);
      }
      // 鎷兼帴瀛愯妭鐐?      sqlBuilder.append(executeChildren(paramMap, parameters));
      // 鎷兼帴鍒嗛殧绗?      if (i + 1 < len) {
        sqlBuilder.append(StringUtils.defaultString(this.separator));
      }
    }
    // 鎷兼帴缁撴潫SQL
    sqlBuilder.append(StringUtils.defaultString(this.close));
    return sqlBuilder.toString();
  }
}

