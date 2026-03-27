package liexiot.web.ide.debug.plugins.core.config;

/**
 * 澶囦唤閰嶇疆
 *
 * @author mxd
 * @since 2.0.0
 */
public class Backup {

  /** 鏄惁鍚敤澶囦唤閰嶇疆锛岄粯璁や笉鍚敤 */
  private boolean enable = false;

  /** 淇濈暀澶╂暟锛?=0 涓轰笉闄愬埗 */
  private int maxHistory = -1;

  /** 浣跨敤鏁版嵁搴撳瓨鍌ㄦ椂鐨勮〃鍚?*/
  private String tableName;

  /** 浣跨敤鏁版嵁搴撳瓨鍌ㄦ椂浣跨敤鐨勬暟鎹簮 */
  private String datasource;

  public int getMaxHistory() {
    return maxHistory;
  }

  public void setMaxHistory(int maxHistory) {
    this.maxHistory = maxHistory;
  }

  public String getTableName() {
    return tableName;
  }

  public void setTableName(String tableName) {
    this.tableName = tableName;
  }

  public String getDatasource() {
    return datasource;
  }

  public void setDatasource(String datasource) {
    this.datasource = datasource;
  }

  public boolean isEnable() {
    return enable;
  }

  public void setEnable(boolean enable) {
    this.enable = enable;
  }
}

