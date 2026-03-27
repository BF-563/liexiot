package liexiot.web.ide.debug.plugins.utils;

import java.util.Base64;

public class ROT13Utils {

  /**
   * ROT13 鍑芥暟锛氬缁欏畾瀛楃涓叉墽琛?ROT13 缂栫爜銆?   *
   * @param str - 瑕佺紪鐮佺殑瀛楃涓层€?   * @return 缂栫爜鍚庣殑瀛楃涓层€?   */
  public static String rot13(String str) {
    StringBuilder result = new StringBuilder();

    for (char c : str.toCharArray()) {
      if (c >= 'a' && c <= 'z') {
        // 灏忓啓瀛楁瘝澶勭悊
        c = (char) (((c - 'a' + 13) % 26) + 'a');
      } else if (c >= 'A' && c <= 'Z') {
        // 澶у啓瀛楁瘝澶勭悊
        c = (char) (((c - 'A' + 13) % 26) + 'A');
      }
      // 闈炲瓧姣嶅瓧绗︿繚鎸佷笉鍙?      result.append(c);
    }

    return result.toString();
  }

  /**
   * 鍔犲瘑娴佺▼锛?鏁版嵁 -> Base64 缂栫爜 -> ROT13 鏇挎崲
   *
   * @param str 瑕佸姞瀵嗙殑瀛楃涓层€?   * @return 鍔犲瘑鍚庣殑瀛楃涓层€?   */
  public static String encrypt(String str) {
    try {
      String encode = encode(str);
      return rot13(encode);
    } catch (Exception e) {
      return str;
    }
  }

  /**
   * 瑙ｅ瘑娴佺▼锛?ROT13 -> Base64 -> 鏁版嵁瀵硅薄
   *
   * @param encrypted 瑕佽В瀵嗙殑瀛楃涓?   * @return 瑙ｅ瘑鍚庣殑瀛楃涓?   */
  public static String decrypt(String encrypted) {
    try {
      String encrypt = rot13(encrypted.replaceFirst("^\"", "").replaceAll("\"$", ""));
      return decode(encrypt);
    } catch (Exception e) {
      return encrypted;
    }
  }

  /**
   * 瀵硅緭鍏ュ瓧绗︿覆杩涜 Base64 缂栫爜
   *
   * @param input 杈撳叆瀛楃涓?   * @return 缂栫爜鍚庣殑瀛楃涓?   */
  public static String encode(String input) {
    // 灏嗗瓧绗︿覆杞崲涓哄瓧鑺傛暟缁?    byte[] encodedBytes = Base64.getEncoder().encode(input.getBytes());
    // 杞崲鍥炲瓧绗︿覆骞惰繑鍥?    return new String(encodedBytes);
  }

  /**
   * 瀵?Base64 缂栫爜鐨勫瓧绗︿覆杩涜瑙ｇ爜
   *
   * @param encodedString 宸茬紪鐮佺殑瀛楃涓?   * @return 瑙ｇ爜鍚庣殑鍘熷瀛楃涓?   */
  public static String decode(String encodedString) {
    // 灏嗗瓧绗︿覆杞崲涓哄瓧鑺傛暟缁?    byte[] decodedBytes = Base64.getDecoder().decode(encodedString.getBytes());
    // 杞崲鍥炲瓧绗︿覆骞惰繑鍥?    return new String(decodedBytes);
  }
}

