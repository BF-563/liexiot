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

import cn.universal.dm.device.service.plugin.ProcessorExecutor;
import cn.universal.http.protocol.entity.HttpDownRequest;
import java.util.List;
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
@Slf4j
@Component
public class HttpDownProcessorChain {

  @Autowired private ProcessorExecutor processorExecutor;

  @Autowired private List<HttpDownMessageProcessor> processors;

  /**
   * 澶勭悊HTTP涓嬭娑堟伅
   *
   * @param request HTTP涓嬭璇锋眰
   * @return 澶勭悊缁撴灉
   */
  public boolean process(HttpDownRequest request) {
    if (request == null) {
      log.warn("[HTTP_DOWN] 璇锋眰涓虹┖锛岃烦杩囧鐞?);
      return false;
    }

    log.info("[HTTP_DOWN] 寮€濮嬪鐞嗕笅琛屾秷鎭紝璇锋眰ID: {}", request.getRequestId());

    // 浣跨敤ProcessorExecutor鎵ц澶勭悊鍣ㄩ摼
    boolean success =
        processorExecutor.executeChain(
            processors,
            "HTTP_DOWN",
            processor -> {
              // 鎵ц鍓嶇疆妫€鏌?              if (!processor.preCheck(request)) {
                log.debug("[HTTP_DOWN] 澶勭悊鍣?{} 棰勬鏌ュけ璐?, processor.getName());
                return null; // 杩斿洖null琛ㄧず璺宠繃
              }

              // 鎵ц澶勭悊鍣?              var result = processor.process(request);

              // 鎵ц鍚庣疆澶勭悊
              processor.postProcess(request, result);

              return result;
            },
            result -> result != null, // 鎴愬姛妫€鏌ワ細缁撴灉涓嶄负null
            processor -> processor.supports(request) // 鏀寔鎬ф鏌?            );

    log.info("[HTTP_DOWN] 涓嬭娑堟伅澶勭悊瀹屾垚锛屾垚鍔? {}", success);
    return success;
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

