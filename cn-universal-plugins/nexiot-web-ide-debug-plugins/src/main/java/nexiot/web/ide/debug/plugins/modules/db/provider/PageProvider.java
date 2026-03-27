package liexiot.web.ide.debug.plugins.modules.db.provider;

import cn.universal.core.engine.runtime.RuntimeContext;
import liexiot.web.ide.debug.plugins.modules.db.model.Page;

/**
 * 鍒嗛〉瀵硅薄鎻愬彇鎺ュ彛
 *
 * @author mxd
 */
public interface PageProvider {

  /**
   * 浠庤姹備腑鑾峰彇鍒嗛〉瀵硅薄
   *
   * @param context 鑴氭湰涓婁笅鏂?   * @return 杩斿洖鍒嗛〉瀵硅薄
   */
  public Page getPage(RuntimeContext context);
}

