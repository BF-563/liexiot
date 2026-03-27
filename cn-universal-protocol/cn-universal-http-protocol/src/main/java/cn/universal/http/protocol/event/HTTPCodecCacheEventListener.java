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

package cn.universal.http.protocol.event;

import cn.universal.common.event.ProtocolUpdatedEvent;
import cn.universal.core.protocol.jar.ProtocolCodecJar;
import cn.universal.core.protocol.jscrtipt.ProtocolCodecJscript;
import cn.universal.core.protocol.magic.ProtocolCodecMagic;
import cn.universal.http.protocol.protocol.codec.HTTPAbstractCodec;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * HTTP缂栬В鐮佺紦瀛樹簨浠剁洃鍚櫒
 *
 * <p>鐩戝惉鍗忚鏇存柊浜嬩欢锛岃嚜鍔ㄦ竻鐞嗙浉鍏崇殑缂栬В鐮佺紦瀛? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/01/20
 */
@Slf4j
@Component
public class HTTPCodecCacheEventListener extends HTTPAbstractCodec {

  /**
   * 鐩戝惉鍗忚鏇存柊浜嬩欢
   *
   * <p>褰撳崗璁厤缃洿鏂版椂锛岃嚜鍔ㄦ竻鐞嗙浉鍏崇殑缂栬В鐮佺紦瀛?   *
   * @param event 鍗忚鏇存柊浜嬩欢
   */
  @EventListener
  public void handleProtocolUpdatedEvent(ProtocolUpdatedEvent event) {
    try {
      String productKey = event.getProductKey();
      String protocolType = event.getProtocolType();

      removeCodec(protocolType, productKey);

      log.info("[HTTP缂栬В鐮佺紦瀛樼洃鍚櫒] 鏀跺埌鍗忚鏇存柊浜嬩欢: productKey={}, protocolType={}", productKey, protocolType);

      // 鍙鐞咹TTP鐩稿叧鐨勫崗璁被鍨?      if (isHttpProtocol(protocolType)) {
        // 娓呯悊HTTP缂栬В鐮佺紦瀛?        removeCodec(productKey);
        log.info("[HTTP缂栬В鐮佺紦瀛樼洃鍚櫒] 宸叉竻鐞咹TTP缂栬В鐮佺紦瀛? productKey={}", productKey);
      } else {
        log.debug(
            "[HTTP缂栬В鐮佺紦瀛樼洃鍚櫒] 璺宠繃闈濰TTP鍗忚: productKey={}, protocolType={}", productKey, protocolType);
      }

    } catch (Exception e) {
      log.error("[HTTP缂栬В鐮佺紦瀛樼洃鍚櫒] 澶勭悊鍗忚鏇存柊浜嬩欢寮傚父: productKey={}", event.getProductKey(), e);
    }
  }

  private void removeCodec(String protocolType, String productKey) {
    if ("jscript".equals(protocolType)) {
      ProtocolCodecJscript.getInstance().remove(productKey);
    } else if ("magic".equals(protocolType)) {
      ProtocolCodecMagic.getInstance().remove(productKey);
    } else {
      ProtocolCodecJar.getInstance().remove(productKey);
    }
  }

  /**
   * 鍒ゆ柇鏄惁涓篐TTP鍗忚绫诲瀷
   *
   * @param protocolType 鍗忚绫诲瀷
   * @return 鏄惁涓篐TTP鍗忚
   */
  private boolean isHttpProtocol(String protocolType) {
    // 鏍规嵁瀹為檯涓氬姟閫昏緫鍒ゆ柇鏄惁涓篐TTP鍗忚
    // 杩欓噷鍙互鏍规嵁鍗忚绫诲瀷銆侀厤缃瓑鏉ュ垽鏂?    return "magic".equals(protocolType) || "jscript".equals(protocolType);
  }
}

