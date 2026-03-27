package liexiot.web.ide.debug.plugins.core.exception;

import liexiot.web.ide.debug.plugins.core.model.JsonCode;

/**
 * 鎺ュ彛楠岃瘉寮傚父
 *
 * @author mxd
 */
public class ValidateException extends RuntimeException {

  private final JsonCode jsonCode;

  public ValidateException(JsonCode jsonCode, String message) {
    super(message);
    this.jsonCode = jsonCode;
  }

  public JsonCode getJsonCode() {
    return jsonCode;
  }
}

