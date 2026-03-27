package liexiot.web.ide.debug.plugins.core.interceptor;

import static liexiot.web.ide.debug.plugins.core.config.Constants.RESPONSE_CODE_EXCEPTION;
import static liexiot.web.ide.debug.plugins.core.config.Constants.RESPONSE_CODE_SUCCESS;
import static liexiot.web.ide.debug.plugins.core.config.Constants.RESPONSE_MESSAGE_SUCCESS;

import cn.universal.core.engine.exception.MagicScriptAssertException;
import cn.universal.core.engine.exception.MagicScriptException;
import cn.universal.core.engine.functions.ObjectConvertExtension;
import cn.universal.core.engine.runtime.ExitValue;
import liexiot.web.ide.debug.plugins.core.context.RequestEntity;
import liexiot.web.ide.debug.plugins.modules.db.model.Page;
import liexiot.web.ide.debug.plugins.modules.db.model.PageResult;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 缁撴灉鏋勫缓鎺ュ彛
 *
 * @author mxd
 */
public interface ResultProvider {

  Logger logger = LoggerFactory.getLogger(ResultProvider.class);

  /**
   * 鏍规嵁寮傚父鍐呭鏋勫缓缁撴灉
   *
   * @param requestEntity 璇锋眰淇℃伅
   * @param root 寮傚父瀵硅薄
   */
  default Object buildResult(RequestEntity requestEntity, Throwable root) {
    MagicScriptException se = null;
    Throwable parent = root;
    do {
      if (parent instanceof MagicScriptAssertException) {
        MagicScriptAssertException sae = (MagicScriptAssertException) parent;
        return buildResult(requestEntity, sae.getCode(), sae.getMessage());
      }
      if (parent instanceof MagicScriptException) {
        se = (MagicScriptException) parent;
      }
    } while ((parent = parent.getCause()) != null);
    logger.error("璋冪敤鎺ュ彛鍑洪敊", root);
    if (se != null) {
      return buildException(requestEntity, se);
    }
    return buildException(requestEntity, root);
  }

  /**
   * 鏋勫缓JSON杩斿洖缁撴灉锛宑ode鍜宮essage 榛樿涓?1 success
   *
   * @param requestEntity 璇锋眰鐩稿叧淇℃伅
   * @param data 杩斿洖鍐呭
   */
  default Object buildResult(RequestEntity requestEntity, Object data) {
    if (data instanceof ExitValue) {
      ExitValue exitValue = (ExitValue) data;
      Object[] values = exitValue.getValues();
      int code =
          values.length > 0
              ? ObjectConvertExtension.asInt(values[0], RESPONSE_CODE_SUCCESS)
              : RESPONSE_CODE_SUCCESS;
      String message =
          values.length > 1
              ? Objects.toString(values[1], RESPONSE_MESSAGE_SUCCESS)
              : RESPONSE_MESSAGE_SUCCESS;
      return buildResult(requestEntity, code, message, values.length > 2 ? values[2] : null);
    }
    return buildResult(requestEntity, RESPONSE_CODE_SUCCESS, RESPONSE_MESSAGE_SUCCESS, data);
  }

  /**
   * 鏋勫缓JSON杩斿洖缁撴灉
   *
   * @param requestEntity 璇锋眰鐩稿叧淇℃伅
   * @param code 鐘舵€佺爜
   * @param message 鐘舵€佽鏄?   */
  default Object buildResult(RequestEntity requestEntity, int code, String message) {
    return buildResult(requestEntity, code, message, null);
  }

  /**
   * 鏋勫缓寮傚父杩斿洖缁撴灉
   *
   * @param requestEntity 璇锋眰鐩稿叧淇℃伅
   * @param throwable 寮傚父淇℃伅
   * @since 1.2.2
   */
  default Object buildException(RequestEntity requestEntity, Throwable throwable) {
    return buildResult(requestEntity, RESPONSE_CODE_EXCEPTION, throwable.getMessage());
  }

  /**
   * 鏋勫缓JSON杩斿洖缁撴灉
   *
   * @param requestEntity 璇锋眰鐩稿叧淇℃伅
   * @param code 鐘舵€佺爜
   * @param message 鐘舵€佽鏄?   * @param data 鏁版嵁鍐呭锛屽彲浠ラ€氳繃data鐨勭被鍨嬪垽鏂槸鍚︽槸鍒嗛〉缁撴灉杩涜鍖哄垎鏅€氱粨鏋滈泦鍜屽垎椤电粨鏋滈泦
   */
  Object buildResult(RequestEntity requestEntity, int code, String message, Object data);

  /**
   * @param requestEntity 璇锋眰鐩稿叧淇℃伅
   * @param page 鍒嗛〉瀵硅薄
   * @param total 鎬绘暟
   * @param data 鏁版嵁鍐呭
   */
  default Object buildPageResult(
      RequestEntity requestEntity, Page page, long total, List<Map<String, Object>> data) {
    return new PageResult<>(total, data);
  }
}

