package liexiot.web.ide.debug.plugins.core.annotation;

import liexiot.web.ide.debug.plugins.core.interceptor.Authorization;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 鎺ュ彛楠岃瘉淇℃伅
 *
 * @author mxd
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Valid {

  /** 楠岃瘉鏄惁鏈夎鏉冮檺 */
  Authorization authorization() default Authorization.NONE;

  /** 楠岃瘉鏄惁鏄彧璇绘ā寮?*/
  boolean readonly() default true;

  /** 楠岃瘉鏄惁闇€瑕佺櫥褰?*/
  boolean requireLogin() default true;
}

