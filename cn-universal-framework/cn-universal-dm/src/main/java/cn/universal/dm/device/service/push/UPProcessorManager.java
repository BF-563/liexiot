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

package cn.universal.dm.device.service.push;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.universal.dm.device.entity.IoTPushResult;
import cn.universal.persistence.base.BaseUPRequest;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 涓婅娑堟伅澶勭悊鍣ㄧ鐞嗗櫒
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
@Slf4j
@Component
public class UPProcessorManager {

  /**
   * 鑾峰彇鎵€鏈夊鐞嗗櫒骞舵寜浼樺厛绾ф帓搴?   *
   * @param <T> 璇锋眰绫诲瀷
   * @return 澶勭悊鍣ㄥ垪琛?   */
  @SuppressWarnings("unchecked")
  public <T extends BaseUPRequest> List<UPProcessor<T>> getProcessors() {
    Map<String, UPProcessor> processorMap = SpringUtil.getBeansOfType(UPProcessor.class);
    if (processorMap.isEmpty()) {
      return new ArrayList<>();
    }

    return processorMap.values().stream()
        .map(processor -> (UPProcessor<T>) processor)
        .sorted(Comparator.comparingInt(UPProcessor::getOrder))
        .collect(Collectors.toList());
  }

  /**
   * 鎵ц鎺ㄩ€佸墠澶勭悊
   *
   * @param upRequests 涓婅璇锋眰鍒楄〃
   * @param <T> 璇锋眰绫诲瀷
   * @return 澶勭悊鍚庣殑璇锋眰鍒楄〃
   */
  public <T extends BaseUPRequest> List<T> executeBeforePush(List<T> upRequests) {
    if (CollectionUtil.isEmpty(upRequests)) {
      return upRequests;
    }

    List<UPProcessor<T>> processors = getProcessors();
    if (processors.isEmpty()) {
      return upRequests;
    }

    List<T> processedRequests = upRequests;
    for (UPProcessor<T> processor : processors) {
      try {
        // 杩囨护鍑烘敮鎸佺殑璇锋眰
        List<T> supportedRequests =
            processedRequests.stream().filter(processor::supports).collect(Collectors.toList());

        if (!supportedRequests.isEmpty()) {
          log.debug(
              "[UP澶勭悊鍣╙[鎺ㄩ€佸墠] 鎵ц澶勭悊鍣? {}, 澶勭悊 {} 鏉℃秷鎭?, processor.getName(), supportedRequests.size());

          List<T> result = processor.beforePush(supportedRequests);
          if (result != null) {
            processedRequests = result;
          }
        }
      } catch (Exception e) {
        log.error("[UP澶勭悊鍣╙[鎺ㄩ€佸墠] 澶勭悊鍣?{} 鎵ц寮傚父", processor.getName(), e);
      }
    }

    return processedRequests;
  }

  /**
   * 鎵ц鎺ㄩ€佸悗澶勭悊锛堝甫鎺ㄩ€佺粨鏋滐級
   *
   * @param upRequests 涓婅璇锋眰鍒楄〃
   * @param pushResults 鎺ㄩ€佺粨鏋滃垪琛?   * @param <T> 璇锋眰绫诲瀷
   */
  public <T extends BaseUPRequest> void executeAfterPush(
      List<T> upRequests, List<IoTPushResult> pushResults) {
    if (CollectionUtil.isEmpty(upRequests)) {
      return;
    }

    List<UPProcessor<T>> processors = getProcessors();
    if (processors.isEmpty()) {
      return;
    }

    for (UPProcessor<T> processor : processors) {
      try {
        // 杩囨护鍑烘敮鎸佺殑璇锋眰
        List<T> supportedRequests =
            upRequests.stream().filter(processor::supports).collect(Collectors.toList());

        if (!supportedRequests.isEmpty()) {
          log.debug(
              "[UP澶勭悊鍣╙[鎺ㄩ€佸悗] 鎵ц澶勭悊鍣? {}, 澶勭悊 {} 鏉℃秷鎭? 缁撴灉鏁伴噺: {}",
              processor.getName(),
              supportedRequests.size(),
              pushResults != null ? pushResults.size() : 0);

          processor.afterPush(supportedRequests, pushResults);
        }
      } catch (Exception e) {
        log.error("[UP澶勭悊鍣╙[鎺ㄩ€佸悗] 澶勭悊鍣?{} 鎵ц寮傚父", processor.getName(), e);
      }
    }
  }
}

