/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 鏈枃浠剁敱 gitee.com/LiexIoT 寮€鍙戝苟鎷ユ湁鐗堟潈锛屾湭缁忔巿鏉冧弗绂佹搮鑷晢鐢ㄣ€佸鍒舵垨浼犳挱銆? * @Author: gitee.com/LiexIoT
 * @Email: wo8335224@gmail.com
 * @Wechat: outlookFil
 *
 *
 */

package cn.universal.common.utils;

import cn.hutool.core.codec.Base64;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.SecureRandom;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.Cipher;

public class RSAUtils {

  /** 瀵嗛挜闀垮害 浜庡師鏂囬暱搴﹀搴?浠ュ強瓒婇暱閫熷害瓒婃參 */
  private static final int KEY_SIZE = 1024;

  /** 鐢ㄤ簬灏佽闅忔満浜х敓鐨勫叕閽ヤ笌绉侀挜 */
  public static Map<Integer, String> keyMap = new HashMap<Integer, String>();

  /** 闅忔満鐢熸垚瀵嗛挜瀵?*/
  public static void genKeyPair() throws Exception {
    // KeyPairGenerator绫荤敤浜庣敓鎴愬叕閽ュ拰绉侀挜瀵癸紝鍩轰簬RSA绠楁硶鐢熸垚瀵硅薄
    KeyPairGenerator keyPairGen = KeyPairGenerator.getInstance("RSA");
    // 鍒濆鍖栧瘑閽ュ鐢熸垚鍣?    keyPairGen.initialize(KEY_SIZE, new SecureRandom());
    // 鐢熸垚涓€涓瘑閽ュ锛屼繚瀛樺湪keyPair涓?    KeyPair keyPair = keyPairGen.generateKeyPair();
    // 寰楀埌绉侀挜
    RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();
    // 寰楀埌鍏挜
    RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
    String publicKeyString = encryptBASE64(publicKey.getEncoded());
    // 寰楀埌绉侀挜瀛楃涓?    String privateKeyString = encryptBASE64(privateKey.getEncoded());
    // 灏嗗叕閽ュ拰绉侀挜淇濆瓨鍒癕ap
    // 0琛ㄧず鍏挜
    keyMap.put(0, publicKeyString);
    // 1琛ㄧず绉侀挜
    keyMap.put(1, privateKeyString);
  }

  // 缂栫爜杩斿洖瀛楃涓?  public static String encryptBASE64(byte[] key) throws Exception {
    return Base64.encode(key);
  }

  // 瑙ｇ爜杩斿洖byte
  public static byte[] decryptBASE64(String key) throws Exception {
    return Base64.decode(key);
  }

  /**
   * RSA鍏挜鍔犲瘑
   *
   * @param str 鍔犲瘑瀛楃涓?   * @param publicKey 鍏挜
   * @return 瀵嗘枃
   * @throws Exception 鍔犲瘑杩囩▼涓殑寮傚父淇℃伅
   */
  public static String encrypt(String str, String publicKey) throws Exception {
    // base64缂栫爜鐨勫叕閽?    byte[] decoded = decryptBASE64(publicKey);
    RSAPublicKey pubKey =
        (RSAPublicKey)
            KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(decoded));
    // RSA鍔犲瘑
    Cipher cipher = Cipher.getInstance("RSA");
    cipher.init(Cipher.ENCRYPT_MODE, pubKey);
    String outStr = encryptBASE64(cipher.doFinal(str.getBytes("UTF-8")));
    return outStr;
  }

  /**
   * RSA绉侀挜瑙ｅ瘑
   *
   * @param str 鍔犲瘑瀛楃涓?   * @param privateKey 绉侀挜
   * @return 鏄庢枃
   * @throws Exception 瑙ｅ瘑杩囩▼涓殑寮傚父淇℃伅
   */
  public static String decrypt(String str, String privateKey) throws Exception {
    // 64浣嶈В鐮佸姞瀵嗗悗鐨勫瓧绗︿覆
    byte[] inputByte = decryptBASE64(str);
    // base64缂栫爜鐨勭閽?    byte[] decoded = decryptBASE64(privateKey);
    RSAPrivateKey priKey =
        (RSAPrivateKey)
            KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(decoded));
    // RSA瑙ｅ瘑
    Cipher cipher = Cipher.getInstance("RSA");
    cipher.init(Cipher.DECRYPT_MODE, priKey);
    String outStr = new String(cipher.doFinal(inputByte));
    return outStr;
  }
}

