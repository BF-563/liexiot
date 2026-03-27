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

package cn.universal.dm.device.service.plugin;

import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 閫氱敤澶勭悊鍣ㄦ墽琛屽櫒
 *
 * <p>鐙珛鍑哄鐞嗗櫒閾剧殑閫氱敤閫昏緫锛氳幏鍙栧鐞嗗櫒銆佹帓搴忋€佸惊鐜墽琛?鎻愪緵缁熶竴鐨勫鐞嗗櫒鎵ц妯″紡锛屽悇妯″潡鍙互澶嶇敤杩欎簺閫氱敤閫昏緫
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/20
 */
@Slf4j
@Component
public class ProcessorExecutor {

  /**
   * 鎵ц澶勭悊鍣ㄩ摼
   *
   * @param processors 澶勭悊鍣ㄥ垪琛?   * @param chainName 澶勭悊鍣ㄩ摼鍚嶇О锛堢敤浜庢棩蹇楋級
   * @param executor 鍗曚釜澶勭悊鍣ㄦ墽琛屽嚱鏁?   * @param <T> 澶勭悊鍣ㄧ被鍨?   * @param <R> 澶勭悊缁撴灉绫诲瀷
   * @return 鏄惁鍏ㄩ儴鎵ц鎴愬姛
   */
  public <T extends BaseMessageProcessor, R> boolean executeChain(
      List<T> processors, String chainName, Function<T, R> executor, Predicate<R> successChecker) {

    return executeChain(processors, chainName, executor, successChecker, null);
  }

  /**
   * 鎵ц澶勭悊鍣ㄩ摼锛堝甫鏀寔鎬ф鏌ワ級
   *
   * @param processors 澶勭悊鍣ㄥ垪琛?   * @param chainName 澶勭悊鍣ㄩ摼鍚嶇О锛堢敤浜庢棩蹇楋級
   * @param executor 鍗曚釜澶勭悊鍣ㄦ墽琛屽嚱鏁?   * @param successChecker 鎴愬姛妫€鏌ュ嚱鏁?   * @param supportChecker 鏀寔鎬ф鏌ュ嚱鏁帮紙鍙€夛級
   * @param <T> 澶勭悊鍣ㄧ被鍨?   * @param <R> 澶勭悊缁撴灉绫诲瀷
   * @return 鏄惁鍏ㄩ儴鎵ц鎴愬姛
   */
  public <T extends BaseMessageProcessor, R> boolean executeChain(
      List<T> processors,
      String chainName,
      Function<T, R> executor,
      Predicate<R> successChecker,
      Function<T, Boolean> supportChecker) {

    if (processors == null || processors.isEmpty()) {
      log.warn("[{}] 娌℃湁鎵惧埌浠讳綍澶勭悊鍣?, chainName);
      return true; // 娌℃湁澶勭悊鍣ㄤ篃绠楁垚鍔?    }

    // 1. 杩囨护鍚敤鐨勫鐞嗗櫒骞舵帓搴?    List<T> sortedProcessors = getSortedProcessors(processors);

    if (sortedProcessors.isEmpty()) {
      log.warn("[{}] 娌℃湁鍚敤鐨勫鐞嗗櫒", chainName);
      return true;
    }

    log.debug(
        "[{}] 鎵惧埌 {} 涓鐞嗗櫒: {}",
        chainName,
        sortedProcessors.size(),
        sortedProcessors.stream().map(p -> p.getName() + "(" + p.getOrder() + ")").toList());

    // 2. 寰幆鎵ц澶勭悊鍣?    for (T processor : sortedProcessors) {
      if (!executeProcessor(processor, chainName, executor, successChecker, supportChecker)) {
        return false;
      }
    }

    log.debug("[{}] 澶勭悊鍣ㄩ摼鎵ц瀹屾垚", chainName);
    return true;
  }

  /** 鎵ц鍗曚釜澶勭悊鍣?*/
  private <T extends BaseMessageProcessor, R> boolean executeProcessor(
      T processor,
      String chainName,
      Function<T, R> executor,
      Predicate<R> successChecker,
      Function<T, Boolean> supportChecker) {

    try {
      // 1. 鏀寔鎬ф鏌?      if (supportChecker != null && !supportChecker.apply(processor)) {
        log.debug("[{}] 澶勭悊鍣?{} 涓嶆敮鎸佸綋鍓嶈姹傦紝璺宠繃鎵ц", chainName, processor.getName());
        return true;
      }

      log.debug("[{}] 鎵ц澶勭悊鍣? {} (order={})", chainName, processor.getName(), processor.getOrder());

      // 2. 鎵ц澶勭悊鍣?      R result = executor.apply(processor);

      // 3. 妫€鏌ユ墽琛岀粨鏋?      boolean success = successChecker.test(result);

      if (success) {
        log.debug("[{}] 澶勭悊鍣?{} 鎵ц鎴愬姛", chainName, processor.getName());
      } else {
        log.error("[{}] 澶勭悊鍣?{} 鎵ц澶辫触", chainName, processor.getName());
      }

      return success;

    } catch (Exception e) {
      log.error("[{}] 澶勭悊鍣?{} 鎵ц寮傚父: {}", chainName, processor.getName(), e.getMessage(), e);
      return false;
    }
  }

  /** 鑾峰彇鎺掑簭鍚庣殑澶勭悊鍣ㄥ垪琛?*/
  public <T extends BaseMessageProcessor> List<T> getSortedProcessors(List<T> processors) {
    return processors.stream()
        .filter(BaseMessageProcessor::isEnabled)
        .sorted(getProcessorComparator())
        .toList();
  }

  /** 鑾峰彇澶勭悊鍣ㄦ瘮杈冨櫒 */
  public Comparator<BaseMessageProcessor> getProcessorComparator() {
    return Comparator.comparingInt(BaseMessageProcessor::getOrder)
        .thenComparingInt(BaseMessageProcessor::getPriority)
        .thenComparing(BaseMessageProcessor::getName);
  }

  /** 鑾峰彇澶勭悊鍣ㄥ悕绉板垪琛紙鐢ㄤ簬璋冭瘯锛?*/
  public List<String> getProcessorNames(List<? extends BaseMessageProcessor> processors) {
    return getSortedProcessors((List<BaseMessageProcessor>) processors).stream()
        .map(BaseMessageProcessor::getName)
        .toList();
  }

  /**
   * 鑾峰彇鍚敤鐨勫鐞嗗櫒鏁伴噺
   *
   * @param processors 澶勭悊鍣ㄥ垪琛?   * @param <T> 澶勭悊鍣ㄧ被鍨?   * @return 鍚敤鐨勫鐞嗗櫒鏁伴噺
   */
  public <T extends BaseMessageProcessor> long getEnabledProcessorCount(List<T> processors) {
    if (processors == null) {
      return 0;
    }

    return processors.stream().filter(BaseMessageProcessor::isEnabled).count();
  }

  /**
   * 妫€鏌ユ寚瀹氬悕绉扮殑澶勭悊鍣ㄦ槸鍚﹀瓨鍦ㄤ笖鍚敤
   *
   * @param processors 澶勭悊鍣ㄥ垪琛?   * @param name 澶勭悊鍣ㄥ悕绉?   * @param <T> 澶勭悊鍣ㄧ被鍨?   * @return 鏄惁瀛樺湪涓斿惎鐢?   */
  public <T extends BaseMessageProcessor> boolean isProcessorEnabled(
      List<T> processors, String name) {
    if (processors == null || name == null) {
      return false;
    }

    return processors.stream().anyMatch(p -> name.equals(p.getName()) && p.isEnabled());
  }

  /** 鏀寔杩斿洖澶勭悊鍣ㄩ摼鐨勭涓€涓潪null缁撴灉锛堟瘮濡俁<?>锛夛紝涓嶅奖鍝嶅師鏈塨oolean閾惧紡鎵ц */
  public <T extends BaseMessageProcessor, R> R executeChainWithResult(
      List<T> processors,
      String chainName,
      Function<T, R> executor,
      Predicate<R> successChecker,
      Function<T, Boolean> supportChecker) {
    if (processors == null || processors.isEmpty()) {
      log.warn("[{}] 娌℃湁鎵惧埌浠讳綍澶勭悊鍣?, chainName);
      return null;
    }
    List<T> sortedProcessors = getSortedProcessors(processors);
    if (sortedProcessors.isEmpty()) {
      log.warn("[{}] 娌℃湁鍚敤鐨勫鐞嗗櫒", chainName);
      return null;
    }
    for (T processor : sortedProcessors) {
      if (supportChecker != null && !supportChecker.apply(processor)) {
        continue;
      }
      R result = executor.apply(processor);
      if (successChecker.test(result)) {
        return result; // 杩斿洖绗竴涓垚鍔熺殑缁撴灉
      }
    }
    return null;
  }
}

