package liexiot.web.ide.debug.plugins.core.context;

/**
 * magic 鐢ㄦ埛瀵硅薄
 *
 * @author mxd
 */
public class MagicUser {

  private String id;

  private String username;

  private String token;

  /** token 鏈夋晥鏈燂紝<=0 涓烘案涓嶈繃鏈?*/
  private long timeout = -1;

  public MagicUser() {}

  public MagicUser(String id, String username, String token) {
    this.id = id;
    this.username = username;
    this.token = token;
  }

  public MagicUser(String id, String username, String token, long timeout) {
    this.id = id;
    this.username = username;
    this.token = token;
    this.timeout = timeout;
  }

  public static MagicUser guest() {
    return new MagicUser(null, "guest", null);
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getToken() {
    return token;
  }

  public void setToken(String token) {
    this.token = token;
  }

  public long getTimeout() {
    return timeout;
  }

  public void setTimeout(long timeout) {
    this.timeout = timeout;
  }
}

