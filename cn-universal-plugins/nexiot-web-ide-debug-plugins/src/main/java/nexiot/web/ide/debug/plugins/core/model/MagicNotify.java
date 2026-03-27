package liexiot.web.ide.debug.plugins.core.model;

import liexiot.web.ide.debug.plugins.core.event.EventAction;

/**
 * 娑堟伅閫氱煡瀵硅薄
 *
 * @author mxd
 */
public class MagicNotify {

  /** 娑堟伅鏉ユ簮(instanceId) */
  private String from;

  /** 鏂囦欢鎴栨枃浠跺すid */
  private String id;

  /** 鍔ㄤ綔 */
  private EventAction action = null;

  /** 鎿嶄綔瀵硅薄锛屽鎺ュ彛銆佸嚱鏁般€佸垎缁勩€佹暟鎹簮 */
  private String type = null;

  /** WebSocket clientId */
  private String clientId;

  /** WebSocket娑堟伅鍐呭 */
  private String content;

  public MagicNotify() {}

  public MagicNotify(String from) {
    this.from = from;
  }

  public MagicNotify(String from, EventAction action, String clientId, String content) {
    this.from = from;
    this.clientId = clientId;
    this.action = action;
    this.content = content;
  }

  public MagicNotify(String from, String id, EventAction action, String type) {
    this.from = from;
    this.id = id;
    this.action = action;
    this.type = type;
  }

  public String getFrom() {
    return from;
  }

  public void setFrom(String from) {
    this.from = from;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public EventAction getAction() {
    return action;
  }

  public void setAction(EventAction action) {
    this.action = action;
  }

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  public String getClientId() {
    return clientId;
  }

  public void setClientId(String clientId) {
    this.clientId = clientId;
  }

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }

  @Override
  public String toString() {
    return "MagicNotify{"
        + "from='"
        + from
        + '\''
        + ", id='"
        + id
        + '\''
        + ", action="
        + action
        + ", type='"
        + type
        + '\''
        + ", clientId='"
        + clientId
        + '\''
        + ", content='"
        + content
        + '\''
        + '}';
  }
}

