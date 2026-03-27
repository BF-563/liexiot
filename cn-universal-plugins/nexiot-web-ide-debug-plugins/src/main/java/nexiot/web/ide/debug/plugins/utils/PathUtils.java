package liexiot.web.ide.debug.plugins.utils;

import java.util.regex.Pattern;

/**
 * 璺緞澶勭悊宸ュ叿鍖? *
 * @author mxd
 */
public class PathUtils {

  private static final Pattern REPLACE_SLASH_REGX = Pattern.compile("/+");

  /** 灏嗗涓?鏇挎崲涓轰竴涓? */
  public static String replaceSlash(String path) {
    return REPLACE_SLASH_REGX.matcher(path).replaceAll("/");
  }
}

