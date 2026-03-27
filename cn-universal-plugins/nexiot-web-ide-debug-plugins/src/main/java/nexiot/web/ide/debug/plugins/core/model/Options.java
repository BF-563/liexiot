package liexiot.web.ide.debug.plugins.core.model;

/**
 * 鎺ュ彛閫夐」淇℃伅
 *
 * @author mxd
 */
public enum Options {

  /** 鍖呰璇锋眰鍙傛暟鍒颁竴涓彉閲忎腑 */
  WRAP_REQUEST_PARAMETERS("鍖呰璇锋眰鍙傛暟鍒颁竴涓彉閲忎腑", "wrap_request_parameter"),

  /** 閰嶇疆榛樿鏁版嵁婧愮殑key */
  DEFAULT_DATA_SOURCE("閰嶇疆榛樿鏁版嵁婧愮殑key", "default_data_source"),

  /** 鍏佽鎷ユ湁璇ユ潈闄愮殑璁块棶 */
  PERMISSION("鍏佽鎷ユ湁璇ユ潈闄愮殑璁块棶", "permission"),

  /** 鍏佽鎷ユ湁璇ユ潈闄愮殑鏌ョ湅 */
  PERMISSION_VISIBLE("鍏佽鎷ユ湁璇ユ潈闄愮殑鏌ョ湅", "permission_visible"),

  /** 鍏佽鎷ユ湁璇ヨ鑹茬殑璁块棶 */
  ROLE("鍏佽鎷ユ湁璇ヨ鑹茬殑璁块棶", "role"),

  /** 鍏佽鎷ユ湁璇ヨ鑹茬殑鍙煡鐪?*/
  ROLE_VISIBLE("鍏佽鎷ユ湁璇ヨ鑹茬殑鏌ョ湅", "role_visible"),

  /** 璇ユ帴鍙ｉ渶瑕佺櫥褰曟墠鍏佽璁块棶 */
  REQUIRE_LOGIN("璇ユ帴鍙ｉ渶瑕佺櫥褰曟墠鍏佽璁块棶", "require_login", "true"),

  /** 璇ユ帴鍙ｄ笉闇€瑕佺櫥褰曚篃鍙闂?*/
  ANONYMOUS("璇ユ帴鍙ｄ笉闇€瑕佺櫥褰曚篃鍙闂?, "anonymous", "true"),

  /** 涓嶆帴鏀舵湭缁忓畾涔夌殑鍙傛暟 */
  DISABLED_UNKNOWN_PARAMETER("涓嶆帴鏀舵湭缁忓畾涔夌殑鍙傛暟", "disabled_unknown_parameter", "true"),

  /** 绂佹楠岃瘉requestBody */
  DISABLED_VALIDATE_REQUEST_BODY("绂佹楠岃瘉RequestBody", "disabled_validate_request_body", "false");

  private final String name;
  private final String value;
  private final String defaultValue;

  Options(String name, String value) {
    this(name, value, null);
  }

  Options(String name, String value, String defaultValue) {
    this.name = name;
    this.value = value;
    this.defaultValue = defaultValue;
  }

  public String getName() {
    return name;
  }

  public String getValue() {
    return value;
  }

  public String getDefaultValue() {
    return defaultValue;
  }
}

