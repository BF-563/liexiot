package liexiot.web.ide.debug.plugins.core.context;

import liexiot.web.ide.debug.plugins.core.servlet.MagicHttpServletRequest;
import liexiot.web.ide.debug.plugins.core.servlet.MagicHttpServletResponse;

/**
 * 璇锋眰涓婁笅鏂? *
 * @author mxd
 */
public class RequestContext {

  private static final ThreadLocal<RequestEntity> REQUEST_ENTITY_THREAD_LOCAL =
      new InheritableThreadLocal<>();

  public static MagicHttpServletRequest getHttpServletRequest() {
    RequestEntity requestEntity = REQUEST_ENTITY_THREAD_LOCAL.get();
    return requestEntity == null ? null : requestEntity.getRequest();
  }

  public static MagicHttpServletResponse getHttpServletResponse() {
    RequestEntity requestEntity = REQUEST_ENTITY_THREAD_LOCAL.get();
    return requestEntity == null ? null : requestEntity.getResponse();
  }

  public static RequestEntity getRequestEntity() {
    return REQUEST_ENTITY_THREAD_LOCAL.get();
  }

  public static void setRequestEntity(RequestEntity requestEntity) {
    REQUEST_ENTITY_THREAD_LOCAL.set(requestEntity);
  }

  public static void remove() {
    REQUEST_ENTITY_THREAD_LOCAL.remove();
  }
}

