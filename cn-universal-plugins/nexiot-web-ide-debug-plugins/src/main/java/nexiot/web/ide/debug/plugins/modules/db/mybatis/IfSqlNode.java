package liexiot.web.ide.debug.plugins.modules.db.mybatis;

import cn.universal.core.engine.parsing.ast.literal.BooleanLiteral;
import liexiot.web.ide.debug.plugins.utils.ScriptManager;
import java.util.List;
import java.util.Map;

/**
 * 瀵瑰簲XML涓?<if>銆?elseif>
 *
 * @author jmxd
 * @version : 2020-05-18
 */
public class IfSqlNode extends SqlNode {

  /** 鍒ゆ柇琛ㄨ揪寮?*/
  private final String test;

  private final SqlNode nextNode;

  public IfSqlNode(String test, SqlNode nextNode) {
    this.test = test;
    this.nextNode = nextNode;
  }

  @Override
  public String getSql(Map<String, Object> paramMap, List<Object> parameters) {
    // 鎵ц琛ㄨ揪寮?    Object value = ScriptManager.executeExpression(test, paramMap);
    // 鍒ゆ柇琛ㄨ揪寮忚繑鍥炵粨鏋滄槸鍚︽槸true锛屽鏋滀笉鏄垯杩囨护瀛愯妭鐐?    if (BooleanLiteral.isTrue(value)) {
      return executeChildren(paramMap, parameters);
    }
    if (nextNode != null) {
      return nextNode.getSql(paramMap, parameters);
    }
    return "";
  }
}

