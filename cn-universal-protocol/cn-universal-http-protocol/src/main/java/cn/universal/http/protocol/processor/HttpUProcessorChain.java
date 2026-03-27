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

package cn.universal.http.protocol.processor;

import cn.hutool.json.JSONObject;
import cn.universal.dm.device.service.plugin.ProcessorExecutor;
import cn.universal.http.protocol.entity.HttpUPRequest;
import cn.universal.persistence.dto.IoTDeviceDTO;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * HTTP涓婅娑堟伅澶勭悊鍣ㄩ摼
 *
 * <p>浣跨敤閫氱敤鐨凱rocessorExecutor鎵ц澶勭悊鍣ㄩ€昏緫 涓撴敞浜嶩TTP涓氬姟閫昏緫锛岄€氱敤閫昏緫鐢盤rocessorExecutor澶勭悊
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/01/20
 */
@Slf4j
@Component
public class HttpUProcessorChain {

  @Autowired private ProcessorExecutor processorExecutor;

  @Autowired private List<HttpUPMessageProcessor> processors;

  /**
   * 澶勭悊HTTP娑堟伅
   *
   * @param source 鍘熷JSON鏁版嵁
   * @param ioTDeviceDTO 璁惧瀹炰緥淇℃伅
   * @param requests 璇锋眰鍒楄〃
   * @return 澶勭悊鍚庣殑璇锋眰鍒楄〃
   */
  public List<HttpUPRequest> process(
      JSONObject source, IoTDeviceDTO ioTDeviceDTO, List<HttpUPRequest> requests) {
    if (source == null || requests == null) {
      log.warn("[HTTP_UP] 娑堟伅payload鎴杛equests涓虹┖锛岃烦杩囧鐞?);
      return requests;
    }

    log.info("[HTTP_UP] 寮€濮嬪鐞嗘秷鎭紝璇锋眰鏁伴噺: {}", requests.size());

    // 浣跨敤ProcessorExecutor鎵ц澶勭悊鍣ㄩ摼
    processorExecutor.executeChain(
        processors,
        "HTTP_UP",
        processor -> {
          // 鎵ц鍓嶇疆妫€鏌?          if (!processor.preCheck(source, ioTDeviceDTO, requests)) {
            log.debug("[HTTP_UP] 澶勭悊鍣?{} 棰勬鏌ュけ璐?, processor.getName());
            return requests; // 杩斿洖鍘焤equests琛ㄧず璺宠繃
          }

          // 鎵ц澶勭悊鍣?          List<HttpUPRequest> result = processor.process(source, ioTDeviceDTO, requests);

          // 鎵ц鍚庣疆澶勭悊
          processor.postProcess(source, ioTDeviceDTO, requests, result);

          return result;
        },
        result -> result != null, // 鎴愬姛妫€鏌ワ細缁撴灉涓嶄负null
        processor -> processor.supports(source, ioTDeviceDTO, requests) // 鏀寔鎬ф鏌?        );

    log.info("[HTTP_UP] 娑堟伅澶勭悊瀹屾垚锛屾渶缁堣姹傛暟閲? {}", requests.size());
    return requests;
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

