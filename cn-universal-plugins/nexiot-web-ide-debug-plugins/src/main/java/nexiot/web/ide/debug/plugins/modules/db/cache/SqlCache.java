package liexiot.web.ide.debug.plugins.modules.db.cache;

import liexiot.web.ide.debug.plugins.utils.MD5Utils;
import java.util.Arrays;

/**
 * SQL缂撳瓨鎺ュ彛
 *
 * @author mxd
 */
public interface SqlCache {

  /** 璁＄畻key */
  default String buildSqlCacheKey(String sql, Object[] params) {
    return MD5Utils.encrypt(sql + ":" + Arrays.toString(params));
  }

  /**
   * 瀛樺叆缂撳瓨
   *
   * @param name 鍚嶅瓧
   * @param key key
   * @param value 鍊?   */
  void put(String name, String key, Object value);

  /**
   * 瀛樺叆缂撳瓨
   *
   * @param name 鍚嶅瓧
   * @param key key
   * @param value 鍊?   * @param ttl 鏈夋晥鏈?   */
  void put(String name, String key, Object value, long ttl);

  /**
   * 鑾峰彇缂撳瓨
   *
   * @param name 鍚嶅瓧
   * @param key key
   */
  <T> T get(String name, String key);

  /**
   * 鍒犻櫎缂撳瓨
   *
   * @param name 鍚嶅瓧
   */
  void delete(String name);
}

