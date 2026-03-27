package liexiot.web.ide.debug.plugins.utils;

import liexiot.web.ide.debug.plugins.core.exception.MagicAPIException;
import org.apache.commons.lang3.StringUtils;

/**
 * 鏂█杈呭姪绫? *
 * @author mxd
 */
public class Assert {

  /** 鏂█鍊间笉鑳戒负绌?*/
  public static void isNotNull(Object value, String message) {
    if (value == null) {
      throw new MagicAPIException(message);
    }
  }

  /** 楠岃瘉鍊煎繀椤绘槸true */
  public static void isTrue(boolean value, String message) {
    if (!value) {
      throw new MagicAPIException(message);
    }
  }

  /** 鏂█鍊间笉鑳戒负绌哄瓧绗︿覆 */
  public static void isNotBlank(String value, String message) {
    if (StringUtils.isBlank(value)) {
      throw new MagicAPIException(message);
    }
  }

  /** 鏂█鍊间笉鑳戒负绌哄瓧绗︿覆 */
  public static void isNotBlanks(String message, String... values) {
    if (values != null) {
      for (String value : values) {
        isNotBlank(value, message);
      }
    }
  }
}

