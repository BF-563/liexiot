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
import cn.universal.dm.device.service.plugin.ProcessorExecutor;
import cn.universal.mqtt.protocol.entity.MQTTDownRequest;
import java.util.List;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * HTTP涓嬭娑堟伅澶勭悊鍣ㄩ摼
 *
 * <p>浣跨敤閫氱敤鐨凱rocessorExecutor鎵ц澶勭悊鍣ㄩ€昏緫 涓撴敞浜嶩TTP涓嬭涓氬姟閫昏緫锛岄€氱敤閫昏緫鐢盤rocessorExecutor澶勭悊
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/01/20
 */
@Slf4j(topic = "mqtt")
@Component
public class MQTTDownProcessorChain {

  @Autowired private ProcessorExecutor processorExecutor;

  @Autowired private List<MQTTDownMessageProcessor> processors;

  /**
   * 澶勭悊HTTP涓嬭娑堟伅
   *
   * @param request HTTP涓嬭璇锋眰
   * @return 澶勭悊缁撴灉
   */
  public R<?> process(MQTTDownRequest request) {
    if (request == null) {
      log.warn("[MQTT_DOWN] 璇锋眰涓虹┖锛岃烦杩囧鐞?);
      return R.error("璇锋眰涓虹┖");
    }

    log.info("[MQTT_DOWN] 寮€濮嬪鐞嗕笅琛屾秷鎭紝璇锋眰ID: {}", request.getRequestId());

    R<?> result =
        processorExecutor.executeChainWithResult(
            processors,
            "MQTT_DOWN",
            processor -> {
              if (!processor.preCheck(request)) {
                log.debug("[MQTT_DOWN] 澶勭悊鍣?{} 棰勬鏌ュけ璐?, processor.getName());
                return null;
              }
              var r = processor.process(request);
              processor.postProcess(request, r);
              return r;
            },
            Objects::nonNull, // 鎴愬姛妫€鏌?            processor -> processor.supports(request));

    log.info("[MQTT_DOWN] 涓嬭娑堟伅澶勭悊瀹屾垚锛岀粨鏋? {}", result);
    return result != null ? result : R.error("鏃犲鐞嗗櫒鎴愬姛澶勭悊璇ヨ姹?);
  }

  /** 鑾峰彇澶勭悊鍣ㄦ暟閲?*/
  public int getProcessorCount() {
    return processors.size();
  }

  /** 鑾峰彇澶勭悊鍣ㄥ悕绉板垪琛紙鐢ㄤ簬璋冭瘯锛?*/
  public List<String> getProcessorNames() {
    return processorExecutor.getProcessorNames(processors);
  }

  /** 妫€鏌ユ槸鍚︽湁鎸囧畾鍚嶇О鐨勫鐞嗗櫒 */
  public boolean hasProcessor(String name) {
    return processors.stream().anyMatch(p -> p.getName().equals(name));
  }
}

