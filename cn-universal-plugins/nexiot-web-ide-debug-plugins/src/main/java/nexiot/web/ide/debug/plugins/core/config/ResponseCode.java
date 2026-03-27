package liexiot.web.ide.debug.plugins.core.config;

/**
 * json缁撴灉code閰嶇疆
 *
 * @author mxd
 * @since 1.1.2
 */
public class ResponseCode {

  /** 鎵ц鎴愬姛鐨刢ode鍊?*/
  private int success = 1;

  /** 鍙傛暟楠岃瘉鏈€氳繃鐨刢ode鍊?*/
  private int invalid = 0;

  /** 鎵ц鍑虹幇寮傚父鐨刢ode鍊?*/
  private int exception = -1;

  public int getSuccess() {
    return success;
  }

  public void setSuccess(int success) {
    this.success = success;
  }

  public int getInvalid() {
    return invalid;
  }

  public void setInvalid(int invalid) {
    this.invalid = invalid;
  }

  public int getException() {
    return exception;
  }

  public void setException(int exception) {
    this.exception = exception;
  }
}

