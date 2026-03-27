package liexiot.web.ide.debug.plugins.modules.db.mybatis;

import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;

/**
 * 瀵瑰簲XML涓?<trim>锛屾敞鎰弍refixOverrides鍜宻uffixOverrides澶у皬鍐欐晱鎰? *
 * @author zhangxu
 * @version : 2020-12-05
 */
public class TrimSqlNode extends SqlNode {

  /** 鍓嶇紑 prefix */
  protected String prefix;

  /** 鍚庣紑 suffix */
  protected String suffix;

  /** 鍓嶇紑 prefixOverrides */
  protected String prefixOverrides;

  /** 鍚庣紑 suffixOverrides */
  protected String suffixOverrides;

  public void setPrefix(String prefix) {
    this.prefix = prefix;
  }

  public void setSuffix(String suffix) {
    this.suffix = suffix;
  }

  public void setSuffixOverrides(String suffixOverrides) {
    this.suffixOverrides = suffixOverrides == null ? null : suffixOverrides.toUpperCase();
  }

  public void setPrefixOverrides(String prefixOverrides) {
    this.prefixOverrides = prefixOverrides == null ? null : prefixOverrides.toUpperCase();
  }

  @Override
  public String getSql(Map<String, Object> paramMap, List<Object> parameters) {
    StringBuilder sqlBuffer = new StringBuilder();
    String childrenSql = executeChildren(paramMap, parameters).trim();
    // 濡傛灉瀛愯妭鐐逛笉涓簄ull锛屽垯杞垚鏁扮粍
    if (StringUtils.isNotEmpty(childrenSql)) {
      String upperSql = childrenSql.toUpperCase();
      // 寮€濮嬫嫾鎺QL,
      sqlBuffer.append(StringUtils.defaultString(this.prefix)).append(" ");
      // 鍘绘帀prefixOverrides
      if (StringUtils.isNotEmpty(this.prefixOverrides)) {
        String[] overrideArray = this.prefixOverrides.split("\\|");
        for (String override : overrideArray) {
          if (upperSql.startsWith(override)) {
            childrenSql =
                childrenSql.substring(upperSql.indexOf(override) + override.length()).trim();
            upperSql = childrenSql.toUpperCase();
            break;
          }
        }
      }
      // 鍘绘帀suffixOverrides
      if (StringUtils.isNotBlank(this.suffixOverrides)) {
        String[] overrideArray = this.suffixOverrides.split("\\|");
        for (String override : overrideArray) {
          if (upperSql.endsWith(override)) {
            childrenSql = childrenSql.substring(0, upperSql.lastIndexOf(override));
            break;
          }
        }
      }
      sqlBuffer.append(childrenSql);
      // 鎷兼帴缁撴潫SQL
      sqlBuffer.append(" ").append(StringUtils.defaultString(this.suffix));
    }
    return sqlBuffer.toString();
  }
}

