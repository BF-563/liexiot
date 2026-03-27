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

package cn.universal.mqtt.protocol.processor;

import cn.universal.dm.device.service.plugin.BaseMessageProcessor;
import cn.universal.mqtt.protocol.entity.MQTTUPRequest;

/**
 * MQTT娑堟伅澶勭悊鍣ㄦ帴鍙? *
 * <p>缁ф壙閫氱敤鐨凚aseMessageProcessor锛屽畾涔塎QTT妯″潡鐗规湁鐨勫鐞嗘柟娉?鍚凪QTT澶勭悊鍣ㄥ疄鐜版鎺ュ彛锛屾彁渚涘叿浣撶殑澶勭悊閫昏緫
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/20
 */
public interface MqttMessageProcessor extends BaseMessageProcessor {

  /**
   * 澶勭悊MQTT娑堟伅
   *
   * @param request MQTT涓婅璇锋眰瀵硅薄
   * @return 澶勭悊缁撴灉
   */
  ProcessorResult process(MQTTUPRequest request);

  /**
   * 鏄惁鏀寔澶勭悊璇ユ秷鎭?   *
   * @param request MQTT涓婅璇锋眰瀵硅薄
   * @return true琛ㄧず鏀寔锛宖alse琛ㄧず涓嶆敮鎸?   */
  boolean supports(MQTTUPRequest request);

  /** 澶勭悊鍣ㄦ弿杩帮紙鍙€夛級 */
  default String getDescription() {
    return getName();
  }

  /** 澶勭悊鍣ㄤ紭鍏堢骇锛堝彲閫夛紝鐢ㄤ簬缁嗙矑搴︽帓搴忥級 */
  default int getPriority() {
    return 0;
  }

  /** 鏄惁蹇呴』鎵ц锛堝彲閫夛級 */
  default boolean isRequired() {
    return false;
  }

  /** 澶勭悊鍓嶇殑棰勬鏌ワ紙鍙€夛級 */
  default boolean preCheck(MQTTUPRequest request) {
    return true;
  }

  /** 澶勭悊鍚庣殑鍚庣疆鎿嶄綔锛堝彲閫夛級 */
  default void postProcess(MQTTUPRequest request, ProcessorResult result) {
    // 榛樿涓嶅仛浠讳綍鎿嶄綔
  }

  /** 寮傚父澶勭悊锛堝彲閫夛級 */
  default void onError(MQTTUPRequest request, Exception e) {
    request.setError("澶勭悊鍣?[" + getName() + "] 寮傚父: " + e.getMessage());
  }

  /** 澶勭悊缁撴灉鏋氫妇 */
  enum ProcessorResult {
    /** 缁х画澶勭悊 - 浼犻€掔粰涓嬩竴涓鐞嗗櫒 */
    CONTINUE,

    /** 鍋滄澶勭悊 - 鎴愬姛瀹屾垚锛屼笉鍐嶄紶閫掔粰鍚庣画澶勭悊鍣?*/
    STOP,

    /** 璺宠繃褰撳墠娑堟伅 - 蹇界暐璇ユ秷鎭紝涓嶈繘琛屽悗缁鐞?*/
    SKIP,

    /** 澶勭悊澶辫触 - 鍙戠敓閿欒锛屽仠姝㈠鐞嗛摼 */
    ERROR
  }
}

