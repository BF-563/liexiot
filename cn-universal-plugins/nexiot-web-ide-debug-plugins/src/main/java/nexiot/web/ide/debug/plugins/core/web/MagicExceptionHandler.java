package liexiot.web.ide.debug.plugins.core.web;

import liexiot.web.ide.debug.plugins.core.exception.InvalidArgumentException;
import liexiot.web.ide.debug.plugins.core.model.JsonBean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * magic-api鎺ュ彛寮傚父澶勭悊鍣? *
 * @author mxd
 */
public interface MagicExceptionHandler {

  Logger logger = LoggerFactory.getLogger(MagicExceptionHandler.class);

  /**
   * magic-api涓殑鎺ュ彛寮傚父澶勭悊
   *
   * @param e 寮傚父瀵硅薄
   * @return 杩斿洖json瀵硅薄
   */
  @ExceptionHandler(Exception.class)
  @ResponseBody
  default Object exceptionHandler(Exception e) {
    logger.error("magic-api璋冪敤鎺ュ彛鍑洪敊", e);
    return new JsonBean<>(-1, e.getMessage());
  }

  /**
   * magic-api涓殑鎺ュ彛寮傚父澶勭悊
   *
   * @param e 寮傚父瀵硅薄
   * @return 杩斿洖json瀵硅薄
   */
  @ExceptionHandler(InvalidArgumentException.class)
  @ResponseBody
  default Object exceptionHandler(InvalidArgumentException e) {
    return new JsonBean<>(e.getCode(), e.getMessage());
  }
}

