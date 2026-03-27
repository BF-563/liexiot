package liexiot.web.ide.debug.plugins.core.config;

/**
 * 鎺ュ彛瀛樺偍閰嶇疆
 *
 * @author mxd
 */
public class Resource {

  /** 瀛樺偍绫诲瀷锛岄粯璁ゆ槸鏂囦欢 */
  private String type = "file";

  /** 鏂囦欢瀛樺偍浣嶇疆 */
  private String location = "/data/magic-api/";

  /** 鏄惁鏄彧璇绘ā寮?*/
  private boolean readonly = false;

  /** 鍓嶇紑 */
  private String prefix = "magic-api";

  /** 浣跨敤鏁版嵁搴撳瓨鍌ㄦ椂鐨勮〃鍚?*/
  private String tableName = "magic_api_file";

  /** 浣跨敤鏁版嵁搴撳瓨鍌ㄦ椂浣跨敤鐨勬暟鎹簮 */
  private String datasource;

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  public String getLocation() {
    return location;
  }

  public void setLocation(String location) {
    this.location = location;
  }

  public boolean isReadonly() {
    return readonly;
  }

  public void setReadonly(boolean readonly) {
    this.readonly = readonly;
  }

  public String getPrefix() {
    return prefix;
  }

  public void setPrefix(String prefix) {
    this.prefix = prefix;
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
}

