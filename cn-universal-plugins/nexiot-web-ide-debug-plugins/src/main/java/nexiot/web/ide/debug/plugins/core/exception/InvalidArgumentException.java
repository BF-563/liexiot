package liexiot.web.ide.debug.plugins.core.exception;

import liexiot.web.ide.debug.plugins.core.model.JsonCode;

/**
 * 鍙傛暟閿欒寮傚父
 *
 * @author mxd
 */
public class InvalidArgumentException extends RuntimeException {

  private final transient JsonCode jsonCode;

  public InvalidArgumentException(JsonCode jsonCode) {
    super(jsonCode.getMessage());
    this.jsonCode = jsonCode;
  }

  public int getCode() {
    return jsonCode.getCode();
  }
}

