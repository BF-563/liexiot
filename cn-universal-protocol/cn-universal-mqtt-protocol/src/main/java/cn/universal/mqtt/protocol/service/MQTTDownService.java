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

package cn.universal.mqtt.protocol.service;

import cn.hutool.json.JSONUtil;
import cn.universal.common.domain.R;
import cn.universal.core.downlink.DownlinkInterceptorChain;
import cn.universal.core.service.IDown;
import cn.universal.dm.device.service.AbstractDownService;
import cn.universal.mqtt.protocol.config.MqttModuleInfo;
import cn.universal.mqtt.protocol.entity.MQTTDownRequest;
import cn.universal.mqtt.protocol.processor.MQTTDownProcessorChain;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 绯荤粺鍐呯疆MQTT涓嬭澶勭悊绫? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/07/09 22:19
 */
@Service("mqttDownService")
@Slf4j(topic = "mqtt")
public class MQTTDownService extends AbstractDownService<MQTTDownRequest> implements IDown {

  @Resource private MqttModuleInfo mqttModuleInfo;
  @Resource private MQTTDownProcessorChain mqttDownProcessorChain;
  // 鈫?娉ㄥ叆鎷︽埅鍣ㄩ摼绠＄悊鍣紙鍖呭惈鎵€鏈夋嫤鎴櫒锛?  @Resource private DownlinkInterceptorChain downlinkInterceptorChain;

  @Override
  public DownlinkInterceptorChain getInterceptorChain() {
    return downlinkInterceptorChain; // 鈫?杩斿洖缁?IDown 鎺ュ彛浣跨敤
  }

  /**
   * @deprecated 璇ユ柟娉曞凡搴熷純锛岃浣跨敤MQTTDownRequestConverter杩涜杞崲
   * 淇濈暀姝ゆ柟娉曚粎涓轰簡鍏煎閬楃暀浠ｇ爜
   */
  @Deprecated
  @Override
  protected MQTTDownRequest convert(String request) {
    // 鏃х殑杞崲閫昏緫宸茬Щ鑷矼QTTDownRequestConverter
    // 杩欓噷鍙仛鍩烘湰鐨凧SON瑙ｆ瀽
    return JSONUtil.toBean(request, MQTTDownRequest.class);
  }

  @Override
  public String code() {
    return mqttModuleInfo.getCode();
  }

  @Override
  public String name() {
    return mqttModuleInfo.getName();
  }

  @Override
  @SuppressWarnings("unchecked")
  public R doProcess(cn.universal.core.downlink.DownlinkContext<?> context) {
    try {
      // 浠庝笂涓嬫枃鑾峰彇宸茶浆鎹㈠ソ鐨勮姹傚璞★紙鐢盋onverter鑷姩杞崲锛?      MQTTDownRequest downRequest = (MQTTDownRequest) context.getDownRequest();
      
      if (downRequest == null) {
        return R.error("璇锋眰瀵硅薄涓虹┖锛岃妫€鏌onverter閰嶇疆");
      }

      log.info("[MQTT涓嬭] deviceId={} productKey={} cmd={}", 
          downRequest.getDeviceId(),
          downRequest.getProductKey(),
          downRequest.getCmd() != null ? downRequest.getCmd().getValue() : null);

      // 鎵ц澶勭悊閾?      return mqttDownProcessorChain.process(downRequest);

    } catch (Exception e) {
      log.error("[MQTT涓嬭] 澶勭悊寮傚父", e);
      return R.error("澶勭悊寮傚父: " + e.getMessage());
    }
  }
}

