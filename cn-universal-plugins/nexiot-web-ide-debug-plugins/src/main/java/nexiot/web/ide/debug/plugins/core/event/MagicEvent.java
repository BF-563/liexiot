package liexiot.web.ide.debug.plugins.core.event;

public class MagicEvent {

  /** 娑堟伅绫诲瀷 */
  private final String type;

  /** 娑堟伅鍔ㄤ綔 */
  private final EventAction action;

  /** 娑堟伅鏉ユ簮 */
  private String source;

  public MagicEvent(String type, EventAction action, String source) {
    this.type = type;
    this.action = action;
    this.source = source;
  }

  public MagicEvent(String type, EventAction action) {
    this(type, action, null);
  }

  public String getType() {
    return type;
  }

  public EventAction getAction() {
    return action;
  }

  public String getSource() {
    return source;
  }

  public void setSource(String source) {
    this.source = source;
  }
}

