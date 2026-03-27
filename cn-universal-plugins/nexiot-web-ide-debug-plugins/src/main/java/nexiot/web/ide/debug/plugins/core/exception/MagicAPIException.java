package liexiot.web.ide.debug.plugins.core.exception;

/**
 * magic-api寮傚父瀵硅薄
 *
 * @author mxd
 */
public class MagicAPIException extends RuntimeException {

  public MagicAPIException(String message) {
    super(message);
  }

  public MagicAPIException(String message, Throwable cause) {
    super(message, cause);
  }
}

