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
import cn.universal.core.protocol.support.ProtocolCodecSupport;
import cn.universal.core.protocol.support.ProtocolCodecSupport.CodecMethod;
import lombok.extern.slf4j.Slf4j;

/**
 * 鎶借薄鍗忚缂栬В鐮佸姞杞藉櫒鍩虹被
 *
 * <p>鎻愪緵鍏叡鐨勫崗璁姞杞藉櫒瀹炵幇锛屽瓙绫诲彲浠ラ噸鍐欑壒瀹氭柟娉? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/01/20
 */
@Slf4j
public abstract class AbstractProtocolCodecLoader implements IProtocolCodecLoader {

  /** 鍔犺浇鍗忚缂栬В鐮佸櫒 */
  @Override
  public void load(String productKey, CodecMethod codecMethod) throws CodecException {
    log.debug("鍔犺浇鍗忚缂栬В鐮佸櫒: productKey={}, method={}", productKey, codecMethod);
    doLoad(productKey, codecMethod);
  }

  /** 绉婚櫎鍗忚缂栬В鐮佸櫒 */
  @Override
  public void remove(String productKey) {
    log.debug("绉婚櫎鍗忚缂栬В鐮佸櫒: productKey={}", productKey);
    doRemove(productKey);
  }

  /** 鎵ц缂栬В鐮佹搷浣?*/
  @Override
  public String execute(String productKey, String payload, CodecMethod codecMethod)
      throws CodecException {
    if (!isLoaded(productKey)) {
      load(productKey, codecMethod);
    }
    return doExecute(productKey, payload, codecMethod);
  }

  /**
   * 鑾峰彇鍗忚缂栬В鐮佹敮鎸佸疄渚?   *
   * @return 鍗忚缂栬В鐮佹敮鎸佸疄渚?   */
  protected abstract ProtocolCodecSupport getProtocolCodecSupport();

  /**
   * 鎵ц鍏蜂綋鐨勫姞杞介€昏緫 - 闇€瑕佸瓙绫诲疄鐜?   *
   * @param productKey 浜у搧Key
   * @param codecMethod 缂栬В鐮佹柟娉?   * @throws CodecException 缂栬В鐮佸紓甯?   */
  protected abstract void doLoad(String productKey, CodecMethod codecMethod) throws CodecException;

  /**
   * 鎵ц鍏蜂綋鐨勭Щ闄ら€昏緫 - 闇€瑕佸瓙绫诲疄鐜?   *
   * @param productKey 浜у搧Key
   */
  protected abstract void doRemove(String productKey);

  /**
   * 鎵ц鍏蜂綋鐨勭紪瑙ｇ爜閫昏緫 - 闇€瑕佸瓙绫诲疄鐜?   *
   * @param productKey 浜у搧Key
   * @param payload 鍘熷鏁版嵁
   * @param codecMethod 缂栬В鐮佹柟娉?   * @return 缂栬В鐮佺粨鏋?   * @throws CodecException 缂栬В鐮佸紓甯?   */
  protected abstract String doExecute(String productKey, String payload, CodecMethod codecMethod)
      throws CodecException;
}

