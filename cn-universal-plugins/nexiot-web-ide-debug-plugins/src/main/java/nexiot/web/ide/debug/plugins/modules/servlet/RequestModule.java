package liexiot.web.ide.debug.plugins.modules.servlet;

import cn.universal.core.engine.annotation.Comment;
import liexiot.web.ide.debug.plugins.core.annotation.MagicModule;
import liexiot.web.ide.debug.plugins.core.servlet.MagicHttpServletRequest;
import liexiot.web.ide.debug.plugins.core.servlet.MagicRequestContextHolder;
import liexiot.web.ide.debug.plugins.utils.IpUtils;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartRequest;

/**
 * request 妯″潡
 *
 * @author mxd
 */
@MagicModule("request")
public class RequestModule {

  private static MagicRequestContextHolder magicRequestContextHolder;

  public RequestModule(MagicRequestContextHolder magicRequestContextHolder) {
    RequestModule.magicRequestContextHolder = magicRequestContextHolder;
  }

  /**
   * 鑾峰彇鏂囦欢淇℃伅
   *
   * @param name 鍙傛暟鍚?   */
  @Comment("鑾峰彇鏂囦欢")
  public static MultipartFile getFile(@Comment(name = "name", value = "鍙傛暟鍚?) String name) {
    MultipartRequest request = getMultipartHttpServletRequest();
    if (request == null) {
      return null;
    }
    MultipartFile file = request.getFile(name);
    return file == null || file.isEmpty() ? null : file;
  }

  /**
   * 鑾峰彇鏂囦欢淇℃伅
   *
   * @param name 鍙傛暟鍚?   */
  @Comment("鑾峰彇澶氫釜鏂囦欢")
  public static List<MultipartFile> getFiles(@Comment(name = "name", value = "鍙傛暟鍚?) String name) {
    MultipartRequest request = getMultipartHttpServletRequest();
    if (request == null) {
      return null;
    }
    return request.getFiles(name).stream().filter(it -> !it.isEmpty()).collect(Collectors.toList());
  }

  /** 鑾峰彇鍘熺敓HttpServletRequest瀵硅薄 */
  @Comment("鑾峰彇鍘熺敓HttpServletRequest瀵硅薄")
  public static MagicHttpServletRequest get() {
    return magicRequestContextHolder.getRequest();
  }

  private static MultipartRequest getMultipartHttpServletRequest() {
    MagicHttpServletRequest request = get();
    if (request != null && request.isMultipart()) {
      return request.resolveMultipart();
    }
    return null;
  }

  /**
   * 鏍规嵁鍙傛暟鍚嶈幏鍙栧弬鏁板€奸泦鍚?   *
   * @param name 鍙傛暟鍚?   */
  @Comment("鏍规嵁璇锋眰鍙傛暟鍚嶈幏鍙栧€?)
  public List<String> getValues(@Comment(name = "name", value = "鍙傛暟鍚?) String name) {
    MagicHttpServletRequest request = get();
    if (request != null) {
      String[] values = request.getParameterValues(name);
      return values == null ? null : Arrays.asList(values);
    }
    return null;
  }

  /**
   * 鏍规嵁header鍚嶈幏鍙杊eader闆嗗悎
   *
   * @param name 鍙傛暟鍚?   */
  @Comment("鏍规嵁header鍚嶈幏鍙栧€?)
  public List<String> getHeaders(@Comment(name = "name", value = "header鍚?) String name) {
    MagicHttpServletRequest request = get();
    if (request != null) {
      Enumeration<String> headers = request.getHeaders(name);
      return headers == null ? null : Collections.list(headers);
    }
    return null;
  }

  @Comment("鑾峰彇瀹㈡埛绔疘P")
  public String getClientIP(String... otherHeaderNames) {
    MagicHttpServletRequest request = get();
    if (request == null) {
      return null;
    }
    return IpUtils.getRealIP(request.getRemoteAddr(), request::getHeader, otherHeaderNames);
  }
}

