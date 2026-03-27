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

package cn.universal.core.service;

import cn.universal.core.message.UPRequest;
import cn.universal.core.protocol.support.ProtocolCodecSupport.CodecMethod;
import java.util.List;

/**
 * 缂栬В鐮佹湇鍔℃帴鍙? *
 * <p>瀹氫箟缁熶竴鐨勭紪瑙ｇ爜鏂规硶锛屾敮鎸侀潰鍚戞帴鍙ｇ紪绋? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/01/20
 */
public interface ICodecService {

  /**
   * 瑙ｇ爜 - 鏈€瀹屽杽鐨勬柟娉曪紝鏀寔鎵€鏈夊崗璁被鍨?   *
   * @param productKey 浜у搧Key
   * @param payload 鍘熷鏁版嵁
   * @param context 涓婁笅鏂囧璞?   * @param elementType 鐩爣绫诲瀷
   * @param <R> 娉涘瀷绫诲瀷
   * @return 瑙ｇ爜鍚庣殑瀵硅薄鍒楄〃
   */
  <R> List<R> decode(String productKey, String payload, Object context, Class<R> elementType);

  /**
   * 瑙ｇ爜 - 绠€鍖栫増鏈?   *
   * @param productKey 浜у搧Key
   * @param payload 鍘熷鏁版嵁
   * @param elementType 鐩爣绫诲瀷
   * @param <R> 娉涘瀷绫诲瀷
   * @return 瑙ｇ爜鍚庣殑瀵硅薄鍒楄〃
   */
  <R> List<R> decode(String productKey, String payload, Class<R> elementType);

  /**
   * 瑙ｇ爜涓篣PRequest鍒楄〃
   *
   * @param productKey 浜у搧Key
   * @param payload 鍘熷鏁版嵁
   * @return UPRequest鍒楄〃
   */
  List<UPRequest> decode(String productKey, String payload);

  /**
   * 缂栫爜
   *
   * @param productKey 浜у搧Key
   * @param payload 鍘熷鏁版嵁
   * @return 缂栫爜鍚庣殑瀛楃涓?   */
  String encode(String productKey, String payload);

  /**
   * 缂栫爜
   *
   * @param productKey 浜у搧Key
   * @param payload 鍘熷鏁版嵁
   * @return 缂栫爜鍚庣殑瀛楃涓?   */
  String encode(String productKey, String payload, Object context);

  /**
   * 棰勮В鐮?   *
   * @param productKey 浜у搧Key
   * @param payload 鍘熷鏁版嵁
   * @return 棰勮В鐮佸悗鐨刄PRequest
   */
  UPRequest preDecode(String productKey, String payload, Object context);

  /**
   * 閫氱敤缂栬В鐮佹柟娉?- 鏀寔鎵€鏈塁odecMethod绫诲瀷
   *
   * @param productKey 浜у搧Key
   * @param payload 鍘熷鏁版嵁
   * @param codecMethod 缂栬В鐮佹柟娉曠被鍨?   * @return 缂栬В鐮佺粨鏋?   */
  String codec(String productKey, String payload, CodecMethod codecMethod);

  /**
   * IoT鍒扮涓夋柟鏁版嵁杞崲缂栬В鐮?   *
   * @param productKey 浜у搧Key
   * @param payload 鍘熷鏁版嵁
   * @return 杞崲鍚庣殑鏁版嵁
   */
  String iotToYour(String productKey, String payload);

  /**
   * 绗笁鏂瑰埌IoT鏁版嵁杞崲缂栬В鐮?   *
   * @param productKey 浜у搧Key
   * @param payload 鍘熷鏁版嵁
   * @return 杞崲鍚庣殑鏁版嵁
   */
  String yourToIot(String productKey, String payload);

  /**
   * 妫€鏌ユ槸鍚︽敮鎸佹寚瀹氱殑缂栬В鐮佹柟娉?   *
   * @param productKey 浜у搧Key
   * @param codecMethod 缂栬В鐮佹柟娉曠被鍨?   * @return 鏄惁鏀寔
   */
  boolean isSupported(String productKey, CodecMethod codecMethod);
}

