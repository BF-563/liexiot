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

package cn.universal.core.protocol.loader;

import cn.universal.common.exception.CodecException;
import cn.universal.core.protocol.support.ProtocolCodecSupport.CodecMethod;

/**
 * 鍗忚缂栬В鐮佸姞杞藉櫒鎺ュ彛
 *
 * <p>瀹氫箟鍗忚缂栬В鐮佸櫒鐨勫姞杞藉拰绠＄悊鏂规硶
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/01/20
 */
public interface IProtocolCodecLoader {

  /**
   * 鍔犺浇鍗忚缂栬В鐮佸櫒
   *
   * @param productKey 浜у搧Key
   * @param codecMethod 缂栬В鐮佹柟娉?   * @throws CodecException 缂栬В鐮佸紓甯?   */
  void load(String productKey, CodecMethod codecMethod) throws CodecException;

  /**
   * 绉婚櫎鍗忚缂栬В鐮佸櫒
   *
   * @param productKey 浜у搧Key
   */
  void remove(String productKey);

  /**
   * 妫€鏌ユ槸鍚﹀凡鍔犺浇
   *
   * @param productKey 浜у搧Key
   * @return 鏄惁宸插姞杞?   */
  boolean isLoaded(String productKey);

  /**
   * 鎵ц缂栬В鐮佹搷浣?   *
   * @param productKey 浜у搧Key
   * @param payload 鍘熷鏁版嵁
   * @param codecMethod 缂栬В鐮佹柟娉?   * @return 缂栬В鐮佺粨鏋?   * @throws CodecException 缂栬В鐮佸紓甯?   */
  String execute(String productKey, String payload, CodecMethod codecMethod) throws CodecException;
}

