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

package cn.universal.http.protocol.service;

import cn.universal.core.protocol.support.ProtocolCodecSupport.CodecMethod;

/**
 * HTTP缂栬В鐮佹湇鍔℃帴鍙? *
 * <p>瀹氫箟HTTP鍗忚鐗规湁鐨勭紪瑙ｇ爜鏂规硶
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/01/20
 */
public interface IHTTPCodecService {

  /**
   * HTTP缂栬В鐮?- 鏀寔缁熶竴鐨凜odecMethod
   *
   * @param productKey 浜у搧Key
   * @param payload 鍘熷鏁版嵁
   * @param codecMethod 缂栬В鐮佹柟娉?   * @return 缂栬В鐮佺粨鏋?   */
  String httpCodec(String productKey, String payload, CodecMethod codecMethod);

  /**
   * 妫€鏌ユ槸鍚︽敮鎸丠TTP缂栬В鐮?   *
   * @param productKey 浜у搧Key
   * @return 鏄惁鏀寔
   */
  boolean support(String productKey);
}

