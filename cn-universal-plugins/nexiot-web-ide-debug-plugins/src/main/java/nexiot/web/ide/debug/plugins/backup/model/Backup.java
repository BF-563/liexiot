package liexiot.web.ide.debug.plugins.backup.model;

/**
 * 澶囦唤璁板綍
 *
 * @author mxd
 */
public class Backup {

  /** 璁板綍ID */
  private String id;

  /** 澶囦唤鏃堕棿 */
  private Long createDate = 0L;

  /** 鏍囩锛屽彧鍏佽鏈変竴涓?*/
  private String tag;

  /** 澶囦唤绫诲瀷锛宎pi function datasource */
  private String type;

  /** 鍘熷悕绉?*/
  private String name;

  /** 澶囦唤鍐呭 */
  private byte[] content;

  /** 鎿嶄綔浜猴紝鍙栫敤鎴峰悕锛岀┖涓虹郴缁熻褰?*/
  private String createBy;

  public Backup() {}

  public Backup(String id, String type, String name, byte[] content) {
    this.id = id;
    this.type = type;
    this.name = name;
    this.content = content;
  }

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  public Long getCreateDate() {
    return createDate;
  }

  public void setCreateDate(Long createDate) {
    this.createDate = createDate;
  }

  public String getTag() {
    return tag;
  }

  public void setTag(String tag) {
    this.tag = tag;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public byte[] getContent() {
    return content;
  }

  public void setContent(byte[] content) {
    this.content = content;
  }

  public String getCreateBy() {
    return createBy;
  }

  public void setCreateBy(String createBy) {
    this.createBy = createBy;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public Backup small() {
    setContent(null);
    return this;
  }
}

