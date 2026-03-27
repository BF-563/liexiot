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

package cn.universal.core.protocol.support;

import cn.universal.common.exception.CodecException;
import cn.universal.core.protocol.request.ProtocolDecodeRequest;
import cn.universal.core.protocol.request.ProtocolEncodeRequest;

/**
 * 缂栬В鐮佹帴鍙? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/8/9 19:08
 */
public interface ProtocolCodecSupport {

  default String preDecode(ProtocolDecodeRequest protocolDecodeRequest) throws CodecException {
    return null;
  }

  /**
   * 瑙ｇ爜
   *
   * @param decodeRequest 娑堟伅鍐呭
   * @return JSON瀛楃涓?   */
  String decode(ProtocolDecodeRequest decodeRequest) throws CodecException;

  /**
   * 缂栫爜
   *
   * @param encodeRequest 娑堟伅鍐呭
   */
  String encode(ProtocolEncodeRequest encodeRequest) throws CodecException;

  /**
   * IoT鍒扮涓夋柟鏁版嵁杞崲
   *
   * @param encodeRequest 娑堟伅鍐呭
   * @return 杞崲鍚庣殑鏁版嵁
   */
  default String iotToYour(ProtocolEncodeRequest encodeRequest) throws CodecException {
    return encode(encodeRequest);
  }

  /**
   * 绗笁鏂瑰埌IoT鏁版嵁杞崲
   *
   * @param decodeRequest 娑堟伅鍐呭
   * @return 杞崲鍚庣殑鏁版嵁
   */
  default String yourToIot(ProtocolDecodeRequest decodeRequest) throws CodecException {
    return decode(decodeRequest);
  }

  boolean isLoaded(String provider, CodecMethod codecMethod);

  static enum CodecMethod {
    /** 瑙ｇ爜 */
    decode,
    /** 缂栫爜 */
    encode,
    /** 棰勮В鐮?*/
    preDecode,
    codecAdd,
    codecDelete,
    codecUpdate,
    codecQuery,
    iotToYour,
    yourToIot,
    codecFunction,
    codecOther
  }
}

