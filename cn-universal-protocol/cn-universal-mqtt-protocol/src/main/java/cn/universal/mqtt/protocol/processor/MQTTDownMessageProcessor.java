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

import cn.universal.common.domain.R;
import cn.universal.dm.device.service.plugin.BaseMessageProcessor;
import cn.universal.mqtt.protocol.entity.MQTTDownRequest;

/**
 * MQTT娑堟伅涓嬭澶勭悊鍣ㄦ帴鍙? *
 * <p>缁ф壙閫氱敤鐨凚aseMessageProcessor锛屽畾涔塎QTT妯″潡鐗规湁鐨勫鐞嗘柟娉?鍚凪QTT澶勭悊鍣ㄥ疄鐜版鎺ュ彛锛屾彁渚涘叿浣撶殑澶勭悊閫昏緫
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/20
 */
public interface MQTTDownMessageProcessor extends BaseMessageProcessor {

  /**
   * 澶勭悊MQTT娑堟伅
   *
   * @param request MQTT涓婅璇锋眰瀵硅薄
   * @return 澶勭悊缁撴灉
   */
  R<?> process(MQTTDownRequest request);

  /**
   * 鏄惁鏀寔澶勭悊璇ユ秷鎭?   *
   * @param request MQTT涓婅璇锋眰瀵硅薄
   * @return true琛ㄧず鏀寔锛宖alse琛ㄧず涓嶆敮鎸?   */
  boolean supports(MQTTDownRequest request);

  /** 澶勭悊鍓嶇殑棰勬鏌ワ紙鍙€夛級 */
  default boolean preCheck(MQTTDownRequest request) {
    return true;
  }

  /** 澶勭悊鍚庣殑鍚庣疆鎿嶄綔锛堝彲閫夛級 */
  default void postProcess(MQTTDownRequest request, R<?> result) {
    // 榛樿涓嶅仛浠讳綍鎿嶄綔
  }
}

