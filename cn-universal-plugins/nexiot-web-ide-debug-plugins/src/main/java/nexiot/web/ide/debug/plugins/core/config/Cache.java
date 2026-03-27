package liexiot.web.ide.debug.plugins.core.config;

/**
 * 缂撳瓨閰嶇疆
 *
 * @author mxd
 */
public class Cache {

  /** 鏄惁鍚敤缂撳瓨 */
  private boolean enable = false;

  /** 榛樿缂撳瓨瀹归噺 */
  private int capacity = 10000;

  /** 榛樿杩囨湡鏃堕棿,鍗曚綅涓烘绉掞紝-1涓轰笉杩囨湡 */
  private long ttl = -1;

  public int getCapacity() {
    return capacity;
  }

  public void setCapacity(int capacity) {
    this.capacity = capacity;
  }

  public long getTtl() {
    return ttl;
  }

  public void setTtl(long ttl) {
    this.ttl = ttl;
  }

  public boolean isEnable() {
    return enable;
  }

  public void setEnable(boolean enable) {
    this.enable = enable;
  }
}

