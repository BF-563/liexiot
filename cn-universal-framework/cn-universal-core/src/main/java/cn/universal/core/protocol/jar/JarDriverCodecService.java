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

package cn.universal.core.protocol.jar;

import cn.universal.common.exception.CodecException;

/**
 * JAR 缂栬В鐮佹湇鍔＄粺涓€鎺ュ彛
 * 
 * <p>瀹氫箟鏍囧噯鐨勭紪瑙ｇ爜鏂规硶绛惧悕锛岀粺涓€浣跨敤涓や釜鍙傛暟锛歱ayload, context
 * <p>productKey 閫氳繃 productKey() 鏂规硶鑾峰彇锛屼笉闇€瑕佷綔涓哄弬鏁颁紶閫? * 
 * <p>瀵逛簬鏈湴 Spring Bean锛? * <ul>
 *   <li>鍙互瀹炵幇姝ゆ帴鍙ｏ紝鐒跺悗鐩存帴绫诲瀷杞崲璋冪敤锛屾€ц兘鏈€浼?/li>
 *   <li>渚嬪锛歩f (codecInstance instanceof JarDriverCodecService) { ((JarDriverCodecService) codecInstance).decode(payload, context); }</li>
 * </ul>
 * 
 * <p>瀵逛簬涓婁紶鐨?JAR 鍖咃細
 * <ul>
 *   <li>濡傛灉瀹炵幇浜嗘鎺ュ彛锛屽彲浠ヨ皟鐢?productKey() 鏂规硶鑾峰彇 productKey</li>
 *   <li>濡傛灉鏈疄鐜版帴鍙ｏ紝浣嗘柟娉曠鍚嶆槸涓変釜鍙傛暟鐨勶紙鍚戝悗鍏煎锛夛紝浠嶇劧鍙互閫氳繃鍙嶅皠璋冪敤</li>
 *   <li>鍙嶅皠涓嶄緷璧栨帴鍙ｇ被鍨嬶紝鍙鏂规硶绛惧悕鍖归厤灏辫兘姝ｅ父璋冪敤</li>
 * </ul>
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/11/02
 */
public interface JarDriverCodecService {
  
  /**
   * 浜у搧鏍囪瘑
   * 
   * @return 浜у搧鏍囪瘑
   */
  String productKey();

  /** 娣诲姞 */
  default String codecAdd(String payload, Object context) throws CodecException {
    return null;
  }

  /** 鍒犻櫎 */
  default String codecDelete(String payload, Object context)
      throws CodecException {
    return null;
  }

  /** 鏇存柊 */
  default String codecUpdate(String payload, Object context)
      throws CodecException {
    return null;
  }

  /** 鏌ヨ */
  default String codecQuery(String payload, Object context)
      throws CodecException {
    return null;
  }

  /** 鍔熻兘璋冪敤 */
  default String codecFunction(String payload, Object context)
      throws CodecException {
    return null;
  }

  /** 鍏朵粬璋冪敤 */
  default String codecOther(String payload, Object context)
      throws CodecException {
    return null;
  }

  /** 棰勮В鐮侊紝瑙ｅ喅鍚勭璁惧鏍囪瘑鐨勫鐞嗭紝蹇呴』瀹炵幇 */
  String preDecode(String payload, Object context);

  /** IoT->璁惧锛屽繀椤诲疄鐜?*/
  String encode(String payload, Object context);

  /** 璁惧-IoT锛屽繀椤诲疄鐜?*/
  String decode(String payload, Object context);
}


