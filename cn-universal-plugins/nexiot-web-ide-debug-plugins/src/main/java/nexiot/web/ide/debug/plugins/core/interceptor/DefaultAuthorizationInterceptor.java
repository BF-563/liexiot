package liexiot.web.ide.debug.plugins.core.interceptor;

import liexiot.web.ide.debug.plugins.core.context.MagicUser;
import liexiot.web.ide.debug.plugins.core.exception.MagicLoginException;
import liexiot.web.ide.debug.plugins.utils.MD5Utils;
import java.util.Objects;

/**
 * 榛樿UI閴存潈瀹炵幇
 *
 * @author mxd
 */
public class DefaultAuthorizationInterceptor implements AuthorizationInterceptor {

  private final boolean requireLogin;
  private String validToken;
  private MagicUser configMagicUser;

  public DefaultAuthorizationInterceptor(String username, String password) {
    if (this.requireLogin = username != null && password != null) {
      this.validToken = MD5Utils.encrypt(String.format("%s||%s", username, password));
      this.configMagicUser = new MagicUser(username, username, this.validToken);
    }
  }

  @Override
  public boolean requireLogin() {
    return this.requireLogin;
  }

  @Override
  public MagicUser getUserByToken(String token) throws MagicLoginException {
    if (requireLogin && Objects.equals(validToken, token)) {
      return configMagicUser;
    }
    throw new MagicLoginException("token鏃犳晥");
  }

  @Override
  public MagicUser login(String username, String password) throws MagicLoginException {
    if (requireLogin
        && Objects.equals(
            MD5Utils.encrypt(String.format("%s||%s", username, password)), this.validToken)) {
      return configMagicUser;
    }
    throw new MagicLoginException("鐢ㄦ埛鍚嶆垨瀵嗙爜涓嶆纭?);
  }
}

