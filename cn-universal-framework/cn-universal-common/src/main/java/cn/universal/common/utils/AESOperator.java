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

import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import lombok.extern.slf4j.Slf4j;

/** AES CBC鍔犲瘑 */
@Slf4j
public class AESOperator {
  /*
   * 鍔犲瘑鐢ㄧ殑Key 鍙互鐢?6涓瓧姣嶅拰鏁板瓧缁勬垚 姝ゅ浣跨敤AES-128-CBC鍔犲瘑妯″紡锛宬ey闇€瑕佷负16浣嶃€?   */
  // private String VECTOR = "!WFNZFU_{H%M(S|a";
  // private String KEY = "1234567812345678";
  // private String VECTOR = "1234567812345678";

  private AESOperator() {}

  public static AESOperator getInstance() {
    return Nested.instance;
  }

  // 浜庡唴閮ㄩ潤鎬佺被鍙細琚姞杞戒竴娆★紝鏁呰瀹炵幇鏂瑰紡鏃剁嚎绋嬪畨鍏ㄧ殑锛?  static class Nested {

    private static AESOperator instance = new AESOperator();
  }

  /**
   * 鍔犲瘑
   *
   * @param content 鍔犲瘑娑堟伅浣?   * @param appId APPID
   * @param appSecret APPSECRET
   */
  public String encrypt(String content, String appId, String appSecret) {
    try {
      SecretKeySpec skeySpec = new SecretKeySpec(appSecret.getBytes("UTF-8"), "AES");
      IvParameterSpec iv = new IvParameterSpec(appId.getBytes()); // 浣跨敤CBC妯″紡锛岄渶瑕佷竴涓悜閲廼v锛屽彲澧炲姞鍔犲瘑绠楁硶鐨勫己搴?      Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
      cipher.init(Cipher.ENCRYPT_MODE, skeySpec, iv);
      byte[] encrypted = cipher.doFinal(content.getBytes("UTF-8"));
      return Base64.getEncoder().encodeToString(encrypted); // 姝ゅ浣跨敤BASE64鍋氳浆鐮併€?    } catch (Exception e) {
      log.error("aes鍔犲瘑澶辫触");
    }
    return "";
  }

  /**
   * 瑙ｅ瘑
   *
   * @param content 瑙ｅ瘑娑堟伅浣?   * @param appId APPID
   * @param appSecret APPSECRET
   */
  public String decrypt(String content, String appId, String appSecret) {
    try {
      SecretKeySpec skeySpec = new SecretKeySpec(appSecret.getBytes("UTF-8"), "AES");
      IvParameterSpec iv = new IvParameterSpec(appId.getBytes());
      Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
      cipher.init(Cipher.DECRYPT_MODE, skeySpec, iv);
      byte[] encrypted1 = Base64.getDecoder().decode(content); // 鍏堢敤base64瑙ｅ瘑
      byte[] original = cipher.doFinal(encrypted1);
      String originalString = new String(original, "UTF-8");
      return originalString;
    } catch (Exception ex) {
      log.error("aes鍔犲瘑澶辫触", ex);
      return null;
    }
  }
}

