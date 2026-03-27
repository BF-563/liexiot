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

package cn.universal.core.protocol;

/**
 * 鍗忚妯″潡淇℃伅鎺ュ彛
 *
 * <p>瀹氫箟鍗忚妯″潡鐨勫熀鏈厓鏁版嵁淇℃伅锛屽寘鎷悕绉般€佷唬鐮併€佹弿杩扮瓑
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/2
 */
public interface ProtocolModuleInfo {

  /**
   * 鑾峰彇鍗忚浠ｇ爜
   *
   * @return 鍗忚浠ｇ爜 (濡? mqtt, tcp, http, ctwing, onenet, imoulife)
   */
  String getCode();

  /**
   * 鑾峰彇鍗忚鍚嶇О
   *
   * @return 鍗忚鍚嶇О (濡? MQTT, TCP, HTTP, CT-AIoT (鐢典俊), OneNet (绉诲姩), ImouLife (涔愭))
   */
  String getName();

  /**
   * 鑾峰彇鍗忚鎻忚堪
   *
   * @return 鍗忚鎻忚堪
   */
  String getDescription();

  /**
   * 鑾峰彇鍗忚鐗堟湰
   *
   * @return 鍗忚鐗堟湰
   */
  default String getVersion() {
    return "1.0";
  }

  /**
   * 鑾峰彇鍗忚鍘傚晢
   *
   * @return 鍗忚鍘傚晢
   */
  default String getVendor() {
    return "Universal IoT";
  }

  /**
   * 鏄惁涓烘牳蹇冨崗璁紙绯荤粺蹇呴』渚濊禆锛?   *
   * @return true-鏍稿績鍗忚锛宖alse-鍙€夊崗璁?   */
  default boolean isCore() {
    return false;
  }

  /**
   * 鏄惁鏀寔鎵嬪姩鍒涘缓浜у搧
   *
   * <p>瀵逛簬瑙嗛骞冲彴绫诲崗璁紙WVP銆佹捣搴稩SC銆佸ぇ鍗嶪CC锛夛紝浜у搧閲囩敤鎳掑垱寤虹瓥鐣ワ紝 涓嶅厑璁哥敤鎴锋墜鍔ㄥ垱寤轰骇鍝侊紝搴旇繑鍥瀎alse銆?鍏朵粬鍗忚榛樿鏀寔鎵嬪姩鍒涘缓銆?   *
   * @return true-鏀寔鎵嬪姩鍒涘缓锛宖alse-涓嶆敮鎸佹墜鍔ㄥ垱寤?   */
  default boolean isManualCreatable() {
    return true;
  }

  /**
   * 鑾峰彇涓嶅彲鎵嬪姩鍒涘缓鐨勫師鍥犳弿杩?   *
   * <p>褰搃sManualCreatable()杩斿洖false鏃讹紝姝ゆ柟娉曞簲杩斿洖鏄庣‘鐨勫師鍥犺鏄?   *
   * @return 涓嶅彲鍒涘缓鐨勫師鍥犳弿杩?   */
  default String getNotCreatableReason() {
    return "姝ゅ崗璁笉鏀寔鎵嬪姩鍒涘缓浜у搧";
  }

  /**
   * 鑾峰彇鍗忚鍒嗙被
   *
   * @return 鍗忚鍒嗙被 (濡? MESSAGING, TRANSPORT, PLATFORM)
   */
  default ProtocolCategory getCategory() {
    return ProtocolCategory.TRANSPORT;
  }

  /** 鍗忚鍒嗙被鏋氫妇 */
  enum ProtocolCategory {
    /** 娑堟伅浼犺緭鍗忚 */
    MESSAGING("娑堟伅浼犺緭"),
    /** 浼犺緭灞傚崗璁?*/
    TRANSPORT("浼犺緭灞?),
    /** 绗笁鏂瑰钩鍙板崗璁?*/
    PLATFORM("绗笁鏂瑰钩鍙?),
    /** 搴旂敤灞傚崗璁?*/
    APPLICATION("搴旂敤灞?);

    private final String description;

    ProtocolCategory(String description) {
      this.description = description;
    }

    public String getDescription() {
      return description;
    }
  }
}

