package liexiot.web.ide.debug.plugins.jsr223;

import java.util.Map;

/**
 * 鑷畾涔夎瑷€鎺ュ彛
 *
 * @author mxd
 */
public interface LanguageProvider {

  /**
   * 鏄惁鏀寔璇ヨ瑷€
   *
   * @param languageName 璇█鍚?   * @return 鏄惁鏀寔
   */
  boolean support(String languageName);

  /**
   * 鎵ц鍏蜂綋鑴氭湰
   *
   * @param languageName 璇█绫诲瀷
   * @param script 鑴氭湰鍐呭
   * @param context 褰撳墠鐜涓殑鍙橀噺淇℃伅
   * @return 鎵ц缁撴灉
   * @throws Exception 鎵ц杩囩▼涓姏鍑虹殑寮傚父
   */
  Object execute(String languageName, String script, Map<String, Object> context) throws Exception;
}

