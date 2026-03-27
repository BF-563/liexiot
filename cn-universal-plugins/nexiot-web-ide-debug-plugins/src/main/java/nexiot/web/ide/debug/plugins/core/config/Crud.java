package liexiot.web.ide.debug.plugins.core.config;

/**
 * CRUD 閰嶇疆
 *
 * @author 鍐扮偣
 * @date 2021-7-15 09:26:17
 * @since 1.3.4
 */
public class Crud {

  /** 閫昏緫鍒犻櫎鍒?*/
  private String logicDeleteColumn = "is_valid";

  /** 閫昏緫鍒犻櫎鍊?*/
  private String logicDeleteValue = "0";

  public String getLogicDeleteColumn() {
    return logicDeleteColumn;
  }

  public void setLogicDeleteColumn(String logicDeleteColumn) {
    this.logicDeleteColumn = logicDeleteColumn;
  }

  public String getLogicDeleteValue() {
    return logicDeleteValue;
  }

  public void setLogicDeleteValue(String logicDeleteValue) {
    this.logicDeleteValue = logicDeleteValue;
  }
}

