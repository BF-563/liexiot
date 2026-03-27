package liexiot.web.ide.debug.plugins.core.model;

import java.util.HashMap;
import java.util.Map;

/**
 * 灞炴€т俊鎭? *
 * @param <T>
 * @author mxd
 */
public class Attributes<T> {

  protected Map<String, T> properties = new HashMap<>();

  /**
   * 璁剧疆灞炴€?   *
   * @param key key
   * @param value value
   */
  public void setAttribute(String key, T value) {
    properties.put(key, value);
  }

  /**
   * 鑾峰彇灞炴€?   *
   * @param key key
   */
  public Object getAttribute(String key) {
    return properties.get(key);
  }

  public Map<String, T> getProperties() {
    return properties;
  }

  public void setProperties(Map<String, T> properties) {
    this.properties = properties;
  }
}

