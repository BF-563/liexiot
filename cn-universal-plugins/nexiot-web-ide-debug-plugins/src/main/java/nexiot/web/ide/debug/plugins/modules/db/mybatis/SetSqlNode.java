package liexiot.web.ide.debug.plugins.modules.db.mybatis;

/**
 * 瀵瑰簲XML涓?<set>
 *
 * @author zhangxu
 * @version : 2020-12-05
 */
public class SetSqlNode extends TrimSqlNode {

  public SetSqlNode() {
    this.prefix = "SET";
    this.suffixOverrides = ",";
  }
}

