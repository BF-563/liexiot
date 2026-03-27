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
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * @ClassName: AESUtil @Description 鍙傛暟瀵圭О鍔犲瘑 @Author Administrator
 *
 * @since 2025/4/1 20:34
 */
public class AESUtil {

  // 鍙傛暟鍒嗗埆浠ｈ〃 绠楁硶鍚嶇О/鍔犲瘑妯″紡/鏁版嵁濉厖鏂瑰紡
  private static final String ALGORITHMSTR = "AES/ECB/PKCS5Padding";
  private static final String AES = "AES";

  /**
   * AES鍔犲瘑
   *
   * @param data 鍔犲瘑涓?   * @param aesKey
   * @return
   * @throws Exception
   */
  public static String encrypt(String data, String aesKey) {
    try {
      KeyGenerator kg = KeyGenerator.getInstance(AES);
      kg.init(128); // 绉橀挜闀垮害
      Cipher cipher = Cipher.getInstance(ALGORITHMSTR);
      cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(aesKey.getBytes(), AES));
      byte[] b = cipher.doFinal(data.getBytes("UTF-8"));
      // 閲囩敤base64绠楁硶杩涜杞爜,閬垮厤鍑虹幇涓枃涔辩爜
      return Base64.encode(b);
    } catch (Exception e) {
      throw new RuntimeException("鍔犲瘑澶辫触");
    }
  }

  /**
   * 瑙ｅ瘑
   *
   * @param data 瑙ｅ瘑鐨勫瓧绗︿覆
   * @param aesKey 瑙ｅ瘑鐨刱ey鍊?   * @return
   * @throws Exception
   */
  public static String decrypt(String data, String aesKey) {
    try {
      KeyGenerator kgen = KeyGenerator.getInstance(AES);
      kgen.init(128);
      Cipher cipher = Cipher.getInstance(ALGORITHMSTR);
      cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(aesKey.getBytes(), AES));
      // 閲囩敤base64绠楁硶杩涜杞爜,閬垮厤鍑虹幇涓枃涔辩爜
      byte[] encryptBytes = Base64.decode(data);
      byte[] decryptBytes = cipher.doFinal(encryptBytes);
      return new String(decryptBytes);
    } catch (Exception e) {
      throw new RuntimeException("涓氬姟鍙傛暟瑙ｅ瘑澶辫触");
    }
  }

  /** 绌烘牸杞?鍙?*/
  public static String SpaceTurnPlus(String str) {
    char[] chars = str.toCharArray();
    StringBuffer returnStr = new StringBuffer();
    for (char s : chars) {
      if (s == ' ') {
        returnStr = returnStr.append("+");
      } else {
        returnStr = returnStr.append(s);
      }
    }
    return returnStr.toString();
  }

  public static void main(String[] args) throws Exception {}

  // 鍔犲瘑
  public static String Encrypt(String content, String key) throws Exception {
    byte[] raw = key.getBytes("utf-8");
    SecretKeySpec skeySpec = new SecretKeySpec(raw, "AES");
    Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding"); // "绠楁硶/妯″紡/琛ョ爜鏂瑰紡"
    // 浣跨敤CBC妯″紡锛岄渶瑕佷竴涓悜閲廼v锛屽彲澧炲姞鍔犲瘑绠楁硶鐨勫己搴?    IvParameterSpec ips = new IvParameterSpec(key.substring(16).getBytes());
    cipher.init(Cipher.ENCRYPT_MODE, skeySpec, ips);
    byte[] encrypted = cipher.doFinal(content.getBytes());
    return cn.hutool.core.codec.Base64.encode(encrypted);
  }

  // 瑙ｅ瘑
  public static String Decrypt(String content, String key) {
    try {
      byte[] raw = key.getBytes("utf-8");
      SecretKeySpec skeySpec = new SecretKeySpec(raw, "AES");
      Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
      IvParameterSpec ips = new IvParameterSpec(key.substring(16).getBytes());
      cipher.init(Cipher.DECRYPT_MODE, skeySpec, ips);
      // 閲囩敤base64绠楁硶杩涜杞爜,閬垮厤鍑虹幇涓枃涔辩爜
      byte[] encryptBytes = Base64.decode(content);
      byte[] decryptBytes = cipher.doFinal(encryptBytes);
      return new String(decryptBytes);
      //			byte[] encrypted1 = new BASE64Decoder().decodeBuffer(content);
      //			try {
      //				byte[] original = cipher.doFinal(encrypted1);
      //				String originalString = new String(original);
      //				return originalString;
      //			} catch (Exception e) {
      //				System.out.println(e.toString());
      //				return null;
      //			}
    } catch (Exception ex) {
      System.out.println(ex.toString());
      return null;
    }
  }
}

