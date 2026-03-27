package liexiot.web.ide.debug.plugins.datasource.model;

import liexiot.web.ide.debug.plugins.core.model.MagicEntity;

public class DataSourceInfo extends MagicEntity {

  /** URL */
  private String url;

  /** 鐢ㄦ埛鍚?*/
  private String username;

  /** 瀵嗙爜 */
  private String password;

  /** 鏁版嵁婧恔ey */
  private String key;

  /** 鏈€澶氳繑鍥炴潯鏁?*/
  private int maxRows = -1;

  /** 椹卞姩绫?*/
  private String driverClassName;

  /** 杩炴帴姹犵被鍨?*/
  private String type;

  public String getUrl() {
    return url;
  }

  public void setUrl(String url) {
    this.url = url;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }

  public String getKey() {
    return key;
  }

  public void setKey(String key) {
    this.key = key;
  }

  public int getMaxRows() {
    return maxRows;
  }

  public void setMaxRows(int maxRows) {
    this.maxRows = maxRows;
  }

  public String getDriverClassName() {
    return driverClassName;
  }

  public void setDriverClassName(String driverClassName) {
    this.driverClassName = driverClassName;
  }

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  @Override
  public MagicEntity simple() {
    DataSourceInfo dataSourceInfo = new DataSourceInfo();
    super.simple(dataSourceInfo);
    dataSourceInfo.setKey(this.key);
    return dataSourceInfo;
  }

  @Override
  public MagicEntity copy() {
    DataSourceInfo dataSourceInfo = new DataSourceInfo();
    super.copyTo(dataSourceInfo);
    dataSourceInfo.setUsername(this.username);
    dataSourceInfo.setPassword(this.password);
    dataSourceInfo.setUrl(this.url);
    dataSourceInfo.setDriverClassName(this.driverClassName);
    dataSourceInfo.setType(this.type);
    dataSourceInfo.setMaxRows(this.maxRows);
    dataSourceInfo.setKey(this.key);
    return dataSourceInfo;
  }
}

