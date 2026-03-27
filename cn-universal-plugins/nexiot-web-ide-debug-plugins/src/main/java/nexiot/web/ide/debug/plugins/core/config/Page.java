package liexiot.web.ide.debug.plugins.core.config;

/**
 * 鍒嗛〉閰嶇疆
 *
 * @author mxd
 */
public class Page {

  /** 榛樿page琛ㄨ揪寮?*/
  private String page = "page";

  /** 榛樿size琛ㄨ揪寮?*/
  private String size = "size";

  /** 榛樿棣栭〉 */
  private long defaultPage = 1;

  /** 榛樿椤靛ぇ灏?*/
  private long defaultSize = 10;

  /** 鏈€澶ч〉澶у皬锛?-1 涓轰笉闄愬埗 */
  private long maxPageSize = -1;

  public String getPage() {
    return page;
  }

  public void setPage(String page) {
    this.page = page;
  }

  public String getSize() {
    return size;
  }

  public void setSize(String size) {
    this.size = size;
  }

  public long getDefaultPage() {
    return defaultPage;
  }

  public void setDefaultPage(long defaultPage) {
    this.defaultPage = defaultPage;
  }

  public long getDefaultSize() {
    return defaultSize;
  }

  public void setDefaultSize(long defaultSize) {
    this.defaultSize = defaultSize;
  }

  public long getMaxPageSize() {
    return maxPageSize;
  }

  public void setMaxPageSize(long maxPageSize) {
    this.maxPageSize = maxPageSize;
  }
}

