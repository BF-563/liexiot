package liexiot.web.ide.debug.plugins.core.context;

import liexiot.web.ide.debug.plugins.core.servlet.MagicCookie;
import liexiot.web.ide.debug.plugins.core.servlet.MagicHttpServletRequest;
import java.util.HashMap;

/**
 * Cookie Context 鐢ㄤ簬鑴氭湰涓幏鍙朿ookie淇℃伅
 *
 * @author mxd
 */
public class CookieContext extends HashMap<String, String> {

  private final MagicCookie[] cookies;

  public CookieContext(MagicHttpServletRequest request) {
    this.cookies = request.getCookies();
  }

  @Override
  public String get(Object key) {
    if (cookies != null) {
      for (MagicCookie cookie : cookies) {
        if (cookie.getName().equalsIgnoreCase("" + key)) {
          return cookie.getValue();
        }
      }
    }
    return null;
  }
}

