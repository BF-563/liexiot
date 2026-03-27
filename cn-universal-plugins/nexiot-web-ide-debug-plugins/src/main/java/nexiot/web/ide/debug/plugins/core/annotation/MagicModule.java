package liexiot.web.ide.debug.plugins.core.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 妯″潡锛屼富瑕佺敤浜巌mport鎸囦护锛宨mport鏃舵牴鎹ā鍧楀悕鑾峰彇褰撳墠绫诲锛?code>import assert</code>;
 *
 * @author mxd
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface MagicModule {

  /** 妯″潡鍚?*/
  String value();
}

