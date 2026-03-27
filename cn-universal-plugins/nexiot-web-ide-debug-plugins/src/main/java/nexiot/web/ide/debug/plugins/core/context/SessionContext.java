package liexiot.web.ide.debug.plugins.core.context;

import liexiot.web.ide.debug.plugins.core.servlet.MagicHttpSession;
import java.util.HashMap;

/**
 * Session Context 鐢ㄤ簬鑴氭湰涓幏鍙朣ession淇℃伅
 *
 * @author mxd
 */
public class SessionContext extends HashMap<String, Object> {

  private final MagicHttpSession session;

  public SessionContext(MagicHttpSession session) {
    this.session = session;
  }

  @Override
  public Object get(Object key) {
    return session != null ? session.getAttribute(key.toString()) : null;
  }

  @Override
  public Object put(String key, Object value) {
    Object oldValue = session.getAttribute(key);
    session.setAttribute(key, value);
    return oldValue;
  }
}

