package liexiot.web.ide.debug.plugins.utils;

/**
 * 绛惧悕宸ュ叿绫? *
 * @author mxd
 */
public class SignUtils {

  public static String sign(Long timestamp, String secretKey, String mode, byte[] bytes) {
    return MD5Utils.encrypt(
        String.format("%s|%s|%s|%s", timestamp, mode, MD5Utils.encrypt(bytes), secretKey));
  }
}

