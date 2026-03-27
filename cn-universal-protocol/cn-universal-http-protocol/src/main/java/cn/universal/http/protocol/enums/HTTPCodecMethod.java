package cn.universal.http.protocol.enums;

import cn.universal.core.protocol.support.ProtocolCodecSupport.CodecMethod;

/**
 * HTTP缂栬В鐮佹柟娉曟灇涓? *
 * <p>涓庣粺涓€鐨凜odecMethod淇濇寔涓€鑷达紝渚夸簬缁熶竴绠＄悊
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/01/20
 */
public enum HTTPCodecMethod {
  /** 瑙ｇ爜 */
  decode,
  /** 缂栫爜 */
  encode,
  /** 棰勮В鐮?*/
  preDecode,
  /** 娣诲姞 */
  codecAdd,
  /** 鍒犻櫎 */
  codecDelete,
  /** 鏇存柊 */
  codecUpdate,
  /** 鏌ヨ */
  codecQuery,
  /** IoT鍒扮涓夋柟 */
  iotToYour,
  /** 绗笁鏂瑰埌IoT */
  yourToIot,
  /** 缂栬В鐮佸姛鑳芥柟娉?*/
  codecFunction,
  /** 缂栬В鐮佸叾浠栨柟娉?*/
  codecOther;

  /** 杞崲涓虹粺涓€鐨凜odecMethod */
  public CodecMethod toUnifiedMethod() {
    return switch (this) {
      case decode -> CodecMethod.decode;
      case encode -> CodecMethod.encode;
      case preDecode -> CodecMethod.preDecode;
      case codecAdd -> CodecMethod.codecAdd;
      case codecDelete -> CodecMethod.codecDelete;
      case codecUpdate -> CodecMethod.codecUpdate;
      case codecQuery -> CodecMethod.codecQuery;
      case iotToYour -> CodecMethod.iotToYour;
      case yourToIot -> CodecMethod.yourToIot;
      case codecFunction -> CodecMethod.iotToYour; // 鏄犲皠鍒癷otToYour
      case codecOther -> CodecMethod.yourToIot; // 鏄犲皠鍒皔ourToIot
    };
  }
}

