package liexiot.web.ide.debug.plugins.core.service;

import liexiot.web.ide.debug.plugins.core.model.JsonBean;
import liexiot.web.ide.debug.plugins.core.model.MagicNotify;
import liexiot.web.ide.debug.plugins.core.model.SelectedResource;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.Map;

/** API璋冪敤鎺ュ彛 */
public interface MagicAPIService {

  /**
   * 鎵цMagicAPI涓殑鎺ュ彛,鍘熷鍐呭锛屼笉鍖呭惈code浠ュ強message淇℃伅
   *
   * @param method 璇锋眰鏂规硶
   * @param path 璇锋眰璺緞
   * @param context 鍙橀噺淇℃伅
   */
  <T> T execute(String method, String path, Map<String, Object> context);

  /**
   * 鎵цMagicAPI涓殑鎺ュ彛,甯ode鍜宮essage淇℃伅
   *
   * @param method 璇锋眰鏂规硶
   * @param path 璇锋眰璺緞
   * @param context 鍙橀噺淇℃伅
   */
  <T> T call(String method, String path, Map<String, Object> context);

  /**
   * 鎵цMagicAPI涓殑鍑芥暟
   *
   * @param path 鍑芥暟璺緞
   * @param context 鍙橀噺淇℃伅
   */
  <T> T invoke(String path, Map<String, Object> context);

  /** 涓婁紶 */
  boolean upload(InputStream inputStream, String mode) throws IOException;

  /** 涓嬭浇 */
  void download(String groupId, List<SelectedResource> resources, OutputStream os)
      throws IOException;

  JsonBean<?> push(String target, String secretKey, String mode, List<SelectedResource> resources);

  /** 澶勭悊鍒锋柊閫氱煡 */
  boolean processNotify(MagicNotify magicNotify);
}

