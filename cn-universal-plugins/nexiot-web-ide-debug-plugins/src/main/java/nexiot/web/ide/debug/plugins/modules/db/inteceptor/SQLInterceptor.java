package liexiot.web.ide.debug.plugins.modules.db.inteceptor;

import liexiot.web.ide.debug.plugins.core.context.RequestEntity;
import liexiot.web.ide.debug.plugins.modules.db.BoundSql;

/**
 * SQL 鎷︽埅鍣? *
 * @author mxd
 */
public interface SQLInterceptor {

  /**
   * 1.1.1 鏂板
   *
   * @param boundSql SQL淇℃伅
   * @param requestEntity 璇锋眰淇℃伅
   * @since 1.1.1
   */
  default void preHandle(BoundSql boundSql, RequestEntity requestEntity) {}

  /**
   * @param boundSql SQL淇℃伅
   * @param result 鎵ц缁撴灉
   * @param requestEntity 璇锋眰淇℃伅
   * @since 1.7.2
   */
  default Object postHandle(BoundSql boundSql, Object result, RequestEntity requestEntity) {
    return result;
  }

  /**
   * @param boundSql SQL淇℃伅
   * @param throwable 寮傚父淇℃伅
   * @param requestEntity 璇锋眰淇℃伅
   * @since 2.1.0
   */
  default void handleException(
      BoundSql boundSql, Throwable throwable, RequestEntity requestEntity) {}
}

