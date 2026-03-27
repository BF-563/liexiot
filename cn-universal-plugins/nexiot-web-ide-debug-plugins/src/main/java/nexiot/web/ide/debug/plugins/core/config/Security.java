package liexiot.web.ide.debug.plugins.core.config;

/**
 * 瀹夊叏閰嶇疆
 *
 * @author mxd
 * @since 0.4.0
 */
public class Security {

  /** 鐧诲綍鐢ㄧ殑鐢ㄦ埛鍚?*/
  private String username;

  /** 鐧诲綍鐢ㄧ殑瀵嗙爜 */
  private String password;

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }
}

