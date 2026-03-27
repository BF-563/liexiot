package liexiot.web.ide.debug.plugins.servlet;

import cn.universal.core.engine.annotation.Comment;
import cn.universal.core.engine.functions.ExtensionMethod;
import cn.universal.core.engine.functions.ObjectConvertExtension;
import liexiot.web.ide.debug.plugins.core.context.RequestContext;
import liexiot.web.ide.debug.plugins.core.servlet.MagicHttpServletResponse;
import liexiot.web.ide.debug.plugins.modules.servlet.ResponseModule;
import jakarta.servlet.http.Cookie;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;

public class MagicJakartaResponseExtension implements ExtensionMethod {

  /** 娣诲姞cookie */
  @Comment("娣诲姞Cookie")
  public ResponseModule addCookie(
      ResponseModule module, @Comment(name = "cookie", value = "Cookie瀵硅薄") Cookie cookie) {
    if (cookie != null) {
      MagicHttpServletResponse response = RequestContext.getHttpServletResponse();
      if (response != null) {
        response.addCookie(new MagicJakartaCookie(cookie));
      }
    }
    return module;
  }

  /** 鎵归噺娣诲姞cookie */
  @Comment("鎵归噺娣诲姞Cookie")
  public ResponseModule addCookies(
      ResponseModule module,
      @Comment(name = "cookies", value = "Cookies") Map<String, String> cookies) {
    return addCookies(module, cookies, null);
  }

  /** 娣诲姞cookie */
  @Comment("娣诲姞Cookie")
  public ResponseModule addCookie(
      ResponseModule module,
      @Comment(name = "name", value = "Cookie鍚?) String name,
      @Comment(name = "value", value = "Cookie鍊?) String value,
      @Comment(name = "options", value = "Cookie閫夐」锛屽`path`銆乣httpOnly`銆乣domain`銆乣maxAge`")
          Map<String, Object> options) {
    if (StringUtils.isNotBlank(name)) {
      Cookie cookie = new Cookie(name, value);
      if (options != null) {
        Object path = options.get("path");
        if (path != null) {
          cookie.setPath(path.toString());
        }
        Object httpOnly = options.get("httpOnly");
        if (httpOnly != null) {
          cookie.setHttpOnly("true".equalsIgnoreCase(httpOnly.toString()));
        }
        Object domain = options.get("domain");
        if (domain != null) {
          cookie.setDomain(domain.toString());
        }
        Object maxAge = options.get("maxAge");
        int age;
        if (maxAge != null
            && (age = ObjectConvertExtension.asInt(maxAge, Integer.MIN_VALUE))
                != Integer.MIN_VALUE) {
          cookie.setMaxAge(age);
        }
      }
      addCookie(module, cookie);
    }
    return module;
  }

  /** 娣诲姞cookie */
  @Comment("娣诲姞Cookie")
  public ResponseModule addCookie(
      ResponseModule module,
      @Comment(name = "name", value = "cookie鍚?) String name,
      @Comment(name = "value", value = "cookie鍊?) String value) {
    if (StringUtils.isNotBlank(name)) {
      addCookie(module, new Cookie(name, value));
    }
    return module;
  }

  /** 鎵归噺娣诲姞cookie */
  @Comment("鎵归噺娣诲姞Cookie")
  public ResponseModule addCookies(
      ResponseModule module,
      @Comment(name = "cookies", value = "Cookies") Map<String, String> cookies,
      @Comment(name = "options", value = "Cookie閫夐」锛屽`path`銆乣httpOnly`銆乣domain`銆乣maxAge`")
          Map<String, Object> options) {
    if (cookies != null) {
      for (Map.Entry<String, String> entry : cookies.entrySet()) {
        addCookie(module, entry.getKey(), entry.getValue(), options);
      }
    }
    return module;
  }

  @Override
  public Class<?> support() {
    return ResponseModule.class;
  }
}

