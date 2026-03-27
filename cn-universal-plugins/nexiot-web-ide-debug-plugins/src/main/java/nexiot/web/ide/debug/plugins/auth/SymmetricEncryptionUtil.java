package liexiot.web.ide.debug.plugins.auth;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/** JDK 21 瀵圭О鍔犲瘑宸ュ叿绫伙紝鏀寔AES鍜孌ES绠楁硶 */
public class SymmetricEncryptionUtil {

  // 瀵嗛挜闀垮害甯搁噺
  public static final int AES_128_KEY_SIZE = 128;
  public static final int AES_192_KEY_SIZE = 192;
  public static final int AES_256_KEY_SIZE = 256;
  public static final int DES_KEY_SIZE = 64;

  // 鍔犲瘑绠楁硶
  private static final String AES_ALGORITHM = "AES";
  private static final String DES_ALGORITHM = "DES";
  private static final String AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding";
  private static final String DES_TRANSFORMATION = "DES/ECB/PKCS5Padding";

  // GCM鍙傛暟
  private static final int GCM_IV_LENGTH = 12;
  private static final int GCM_TAG_LENGTH = 128;

  // 鍐呯疆瀵嗛挜锛堝疄闄呭簲鐢ㄤ腑寤鸿浠庨厤缃枃浠舵垨鐜鍙橀噺璇诲彇锛?  private static final String BUILTIN_AES_KEY = "yourSecureAESKey1234567890123456"; // 32瀛楄妭(256浣?
  private static final String BUILTIN_DES_KEY = "ABX12JNS"; // 8瀛楄妭(64浣?

  // 鍐呯疆瀵嗛挜鐨凚ase64缂栫爜
  private static final String BUILTIN_AES_KEY_BASE64;
  private static final String BUILTIN_DES_KEY_BASE64;

  static {
    try {
      // 鍒濆鍖栧唴缃瘑閽ョ殑Base64缂栫爜
      BUILTIN_AES_KEY_BASE64 =
          Base64.getEncoder().encodeToString(BUILTIN_AES_KEY.getBytes(StandardCharsets.UTF_8));
      BUILTIN_DES_KEY_BASE64 =
          Base64.getEncoder().encodeToString(BUILTIN_DES_KEY.getBytes(StandardCharsets.UTF_8));
    } catch (Exception e) {
      throw new RuntimeException("鍒濆鍖栧唴缃瘑閽ュけ璐?, e);
    }
  }

  // 鍏朵粬鏂规硶淇濇寔涓嶅彉...

  /**
   * 浣跨敤鍐呯疆AES瀵嗛挜鍔犲瘑
   *
   * @param plaintext 鏄庢枃
   * @return 鍔犲瘑缁撴灉锛堟牸寮忥細IV:瀵嗘枃:鏍囩锛?   */
  public static String aesGcmEncryptWithBuiltinKey(String plaintext) throws Exception {
    return aesGcmEncrypt(plaintext, BUILTIN_AES_KEY_BASE64);
  }

  /**
   * 浣跨敤鍐呯疆AES瀵嗛挜瑙ｅ瘑
   *
   * @param ciphertext 瀵嗘枃锛堟牸寮忥細IV:瀵嗘枃:鏍囩锛?   * @return 鏄庢枃
   */
  public static String aesGcmDecryptWithBuiltinKey(String ciphertext) throws Exception {
    return aesGcmDecrypt(ciphertext, BUILTIN_AES_KEY_BASE64);
  }

  /**
   * 浣跨敤鍐呯疆DES瀵嗛挜鍔犲瘑
   *
   * @param plaintext 鏄庢枃
   * @return 鍔犲瘑缁撴灉鐨凚ase64缂栫爜
   */
  public static String desEncryptWithBuiltinKey(String plaintext) {
    return desEncrypt(plaintext, BUILTIN_DES_KEY_BASE64);
  }

  /**
   * 浣跨敤鍐呯疆DES瀵嗛挜瑙ｅ瘑
   *
   * @param ciphertext 瀵嗘枃鐨凚ase64缂栫爜
   * @return 鏄庢枃
   */
  public static String desDecryptWithBuiltinKey(String ciphertext) {
    return desDecrypt(ciphertext, BUILTIN_DES_KEY_BASE64);
  }

  /**
   * 浣跨敤AES/GCM鍔犲瘑
   *
   * @param plaintext 鏄庢枃
   * @param base64Key 瀵嗛挜鐨凚ase64缂栫爜
   * @return 鍔犲瘑缁撴灉锛堟牸寮忥細IV:瀵嗘枃:鏍囩锛?   */
  public static String aesGcmEncrypt(String plaintext, String base64Key) throws Exception {
    // 瑙ｇ爜瀵嗛挜
    byte[] keyBytes = Base64.getDecoder().decode(base64Key);
    SecretKeySpec secretKey = new SecretKeySpec(keyBytes, AES_ALGORITHM);

    // 鐢熸垚闅忔満IV
    SecureRandom secureRandom = new SecureRandom();
    byte[] iv = new byte[GCM_IV_LENGTH];
    secureRandom.nextBytes(iv);

    // 鍒濆鍖栧姞瀵嗗櫒
    Cipher cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION);
    GCMParameterSpec parameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
    cipher.init(Cipher.ENCRYPT_MODE, secretKey, parameterSpec);

    // 鍔犲瘑
    byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

    // 鎷兼帴IV銆佸瘑鏂囧拰鏍囩锛圙CM浼氳嚜鍔ㄥ鐞嗘爣绛撅級
    return Base64.getEncoder().encodeToString(iv)
        + ":"
        + Base64.getEncoder().encodeToString(ciphertext);
  }

  /**
   * 浣跨敤AES/GCM瑙ｅ瘑
   *
   * @param ciphertext 瀵嗘枃锛堟牸寮忥細IV:瀵嗘枃:鏍囩锛?   * @param base64Key 瀵嗛挜鐨凚ase64缂栫爜
   * @return 鏄庢枃
   */
  public static String aesGcmDecrypt(String ciphertext, String base64Key) throws Exception {
    // 鍒嗗壊IV鍜屽瘑鏂?    String[] parts = ciphertext.split(":");
    byte[] iv = Base64.getDecoder().decode(parts[0]);
    byte[] encrypted = Base64.getDecoder().decode(parts[1]);

    // 瑙ｇ爜瀵嗛挜
    byte[] keyBytes = Base64.getDecoder().decode(base64Key);
    SecretKeySpec secretKey = new SecretKeySpec(keyBytes, AES_ALGORITHM);

    // 鍒濆鍖栬В瀵嗗櫒
    Cipher cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION);
    GCMParameterSpec parameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
    cipher.init(Cipher.DECRYPT_MODE, secretKey, parameterSpec);

    // 瑙ｅ瘑
    byte[] decrypted = cipher.doFinal(encrypted);
    return new String(decrypted, StandardCharsets.UTF_8);
  }

  /**
   * 浣跨敤DES鍔犲瘑
   *
   * @param plaintext 鏄庢枃
   * @param base64Key 瀵嗛挜鐨凚ase64缂栫爜
   * @return 鍔犲瘑缁撴灉鐨凚ase64缂栫爜
   */
  public static String desEncrypt(String plaintext, String base64Key) {
    // 瑙ｇ爜瀵嗛挜
    byte[] keyBytes = Base64.getDecoder().decode(base64Key);
    SecretKeySpec secretKey = new SecretKeySpec(keyBytes, DES_ALGORITHM);

    // 鍒濆鍖栧姞瀵嗗櫒
    Cipher cipher = null;
    try {
      cipher = Cipher.getInstance(DES_TRANSFORMATION);
      cipher.init(Cipher.ENCRYPT_MODE, secretKey);
      byte[] encrypted = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
      return Base64.getEncoder().encodeToString(encrypted);
    } catch (Exception e) {
    }
    return null;
  }

  /**
   * 浣跨敤DES瑙ｅ瘑
   *
   * @param ciphertext 瀵嗘枃鐨凚ase64缂栫爜
   * @param base64Key 瀵嗛挜鐨凚ase64缂栫爜
   * @return 鏄庢枃
   */
  public static String desDecrypt(String ciphertext, String base64Key) {
    // 瑙ｇ爜瀵嗛挜
    byte[] keyBytes = Base64.getDecoder().decode(base64Key);
    SecretKeySpec secretKey = new SecretKeySpec(keyBytes, DES_ALGORITHM);
    // 鍒濆鍖栬В瀵嗗櫒
    Cipher cipher = null;
    try {
      cipher = Cipher.getInstance(DES_TRANSFORMATION);
      cipher.init(Cipher.DECRYPT_MODE, secretKey);
      // 瑙ｅ瘑
      byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(ciphertext));
      return new String(decrypted, StandardCharsets.UTF_8);
    } catch (Exception e) {
    }
    return null;
  }

  // 鍏朵粬鏂规硶淇濇寔涓嶅彉...

  public static void main(String[] args) {
    try {
      // 鍐呯疆瀵嗛挜绀轰緥
      String plaintext = "Hello, 鍐呯疆瀵嗛挜鍔犲瘑!";

      System.out.println("\n=== 浣跨敤鍐呯疆AES瀵嗛挜 ===");
      String aesCiphertext = aesGcmEncryptWithBuiltinKey(plaintext);
      String aesDecrypted = aesGcmDecryptWithBuiltinKey(aesCiphertext);
      System.out.println("AES瀵嗘枃: " + aesCiphertext);
      System.out.println("AES瑙ｅ瘑缁撴灉: " + aesDecrypted);

      System.out.println("\n=== 浣跨敤鍐呯疆DES瀵嗛挜 ===");
      String desCiphertext = desEncryptWithBuiltinKey(plaintext);
      String desDecrypted = desDecryptWithBuiltinKey(desCiphertext);
      System.out.println("DES瀵嗘枃: " + desCiphertext);
      System.out.println("DES瑙ｅ瘑缁撴灉: " + desDecrypted);

    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}

