package liexiot.web.ide.debug.plugins.core.interceptor;

import cn.universal.core.engine.MagicScriptContext;
import liexiot.web.ide.debug.plugins.core.context.RequestEntity;
import liexiot.web.ide.debug.plugins.core.model.ApiInfo;
import liexiot.web.ide.debug.plugins.core.servlet.MagicHttpServletRequest;
import liexiot.web.ide.debug.plugins.core.servlet.MagicHttpServletResponse;

/**
 * 璇锋眰鎷︽埅鍣? *
 * @author mxd
 */
public interface RequestInterceptor {

  /**
   * 璇锋眰涔嬪墠鎵ц
   *
   * @param requestEntity 璇锋眰瀵硅薄
   * @return 褰撹繑鍥炲璞℃椂锛岀洿鎺ュ皢姝ゅ璞¤繑鍥炲埌椤甸潰锛岃繑鍥瀗ull鏃讹紝缁х画鎵ц鍚庣画鎿嶄綔
   */
  default Object preHandle(RequestEntity requestEntity) throws Exception {
    return preHandle(
        requestEntity.getApiInfo(),
        requestEntity.getMagicScriptContext(),
        requestEntity.getRequest(),
        requestEntity.getResponse());
  }

  /**
   * 璇锋眰涔嬪墠鎵ц
   *
   * @param info 鎺ュ彛淇℃伅
   * @param context 鑴氭湰涓婁笅鏂?   * @param request HttpServletRequest
   * @param response HttpServletResponse
   * @return 褰撹繑鍥炲璞℃椂锛岀洿鎺ュ皢姝ゅ璞¤繑鍥炲埌椤甸潰锛岃繑鍥瀗ull鏃讹紝缁х画鎵ц鍚庣画鎿嶄綔
   * @throws Exception 澶勭悊澶辫触鏃舵姏鍑虹殑寮傚父
   */
  default Object preHandle(
      ApiInfo info,
      MagicScriptContext context,
      MagicHttpServletRequest request,
      MagicHttpServletResponse response)
      throws Exception {
    return null;
  }

  /**
   * 鎵ц瀹屾瘯涔嬪悗鎵ц
   *
   * @param info 鎺ュ彛淇℃伅
   * @param context 鑴氭湰涓婁笅鏂?   * @param returnValue 鍗冲皢瑕佽繑鍥炲埌椤甸潰鐨勫€?   * @param request HttpServletRequest
   * @param response HttpServletResponse
   * @return 杩斿洖鍒伴〉闈㈢殑瀵硅薄, 褰撹繑鍥瀗ull鏃舵墽琛屽悗缁嫤鎴櫒锛屽惁鍒欑洿鎺ヨ繑鍥炶鍊硷紝涓嶆墽琛屽悗缁嫤鎴櫒
   * @throws Exception 澶勭悊澶辫触鏃舵姏鍑虹殑寮傚父
   */
  default Object postHandle(
      ApiInfo info,
      MagicScriptContext context,
      Object returnValue,
      MagicHttpServletRequest request,
      MagicHttpServletResponse response)
      throws Exception {
    return null;
  }

  /**
   * 鎵ц瀹屾瘯涔嬪悗鎵ц
   *
   * @param requestEntity 璇锋眰瀵硅薄
   * @param returnValue 鍗冲皢瑕佽繑鍥炲埌椤甸潰鐨勫€?   * @return 杩斿洖鍒伴〉闈㈢殑瀵硅薄, 褰撹繑鍥瀗ull鏃舵墽琛屽悗缁嫤鎴櫒锛屽惁鍒欑洿鎺ヨ繑鍥炶鍊硷紝涓嶆墽琛屽悗缁嫤鎴櫒
   */
  default Object postHandle(RequestEntity requestEntity, Object returnValue) throws Exception {
    return postHandle(
        requestEntity.getApiInfo(),
        requestEntity.getMagicScriptContext(),
        returnValue,
        requestEntity.getRequest(),
        requestEntity.getResponse());
  }

  /**
   * 鎺ュ彛鎵ц瀹屾瘯涔嬪悗鎵ц
   *
   * @param requestEntity 璇锋眰瀵硅薄
   * @param returnValue 鍗冲皢瑕佽繑鍥炲埌椤甸潰鐨勫€?   * @param throwable 寮傚父瀵硅薄
   */
  default void afterCompletion(
      RequestEntity requestEntity, Object returnValue, Throwable throwable) {
    afterCompletion(
        requestEntity.getApiInfo(),
        requestEntity.getMagicScriptContext(),
        returnValue,
        requestEntity.getRequest(),
        requestEntity.getResponse(),
        throwable);
  }

  /**
   * 鎺ュ彛鎵ц瀹屾瘯涔嬪悗鎵ц
   *
   * @param info 鎺ュ彛淇℃伅
   * @param context 鑴氭湰涓婁笅鏂?   * @param returnValue 鍗冲皢瑕佽繑鍥炲埌椤甸潰鐨勫€?   * @param request HttpServletRequest
   * @param response HttpServletResponse
   * @param throwable 寮傚父瀵硅薄
   */
  default void afterCompletion(
      ApiInfo info,
      MagicScriptContext context,
      Object returnValue,
      MagicHttpServletRequest request,
      MagicHttpServletResponse response,
      Throwable throwable) {}
}

