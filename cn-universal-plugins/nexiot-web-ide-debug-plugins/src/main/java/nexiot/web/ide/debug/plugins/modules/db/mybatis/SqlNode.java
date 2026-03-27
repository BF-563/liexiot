package liexiot.web.ide.debug.plugins.modules.db.mybatis;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;

/**
 * sql鑺傜偣
 *
 * @author jmxd
 * @version : 2020-05-18
 */
public abstract class SqlNode {

  /** 瀛愯妭鐐?*/
  List<SqlNode> nodes = new ArrayList<>();

  /** SQL鍙傛暟 */
  List<Object> parameters;

  /** 杩藉姞瀛愯妭鐐?*/
  public void addChildNode(SqlNode node) {
    this.nodes.add(node);
  }

  /** 鑾峰彇璇ヨ妭鐐圭殑SQL */
  public String getSql(Map<String, Object> paramMap) {
    this.parameters = new ArrayList<>();
    return getSql(paramMap, parameters);
  }

  /** 鑾峰彇璇ヨ妭鐐圭殑SQL */
  public abstract String getSql(Map<String, Object> paramMap, List<Object> parameters);

  /** 鑾峰彇瀛愯妭鐐筍QL */
  public String executeChildren(Map<String, Object> paramMap, List<Object> parameters) {
    StringBuilder sqlBuilder = new StringBuilder();
    for (SqlNode node : nodes) {
      sqlBuilder.append(StringUtils.defaultString(node.getSql(paramMap, parameters)));
      sqlBuilder.append(" ");
    }
    return sqlBuilder.toString();
  }

  public List<Object> getParameters() {
    return parameters;
  }
}

