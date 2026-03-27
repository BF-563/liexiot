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

package cn.universal.core.downlink;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 涓嬭鎷︽埅鍣ㄩ摼绠＄悊鍣?璐熻矗绠＄悊鍜屾墽琛屾墍鏈変笅琛屾嫤鎴櫒
 *
 * @version 1.0
 * @since 2025/10/24
 */
@Slf4j
@Component
public class DownlinkInterceptorChain {

  @Autowired(required = false)
  private List<DownlinkInterceptor> interceptors = new ArrayList<>();

  /**
   * 鎵ц鍓嶇疆鎷︽埅鍣紙PRE闃舵锛?   *
   * @param context 涓嬭涓婁笅鏂?   * @return true-缁х画鎵ц锛宖alse-涓柇鎵ц
   */
  public boolean executePreInterceptors(DownlinkContext<?> context) {
    return executeInterceptors(context, InterceptorPhase.PRE, true);
  }

  /**
   * 鎵ц涓疆鎷︽埅鍣紙MID闃舵锛?   *
   * @param context 涓嬭涓婁笅鏂?   * @return true-缁х画鎵ц锛宖alse-涓柇鎵ц
   */
  public boolean executeMidInterceptors(DownlinkContext<?> context) {
    return executeInterceptors(context, InterceptorPhase.MID, true);
  }

  /**
   * 鎵ц鍚庣疆鎷︽埅鍣紙POST闃舵锛?   *
   * @param context 涓嬭涓婁笅鏂?   */
  public void executePostInterceptors(DownlinkContext<?> context) {
    executeInterceptors(context, InterceptorPhase.POST, false);
  }

  /**
   * 瑙﹀彂瀹屾垚鎷︽埅鍣紙afterCompletion锛?鎸塷rder鍊掑簭鎵ц锛岀‘淇濊祫婧愭纭噴鏀?   *
   * @param context 涓嬭涓婁笅鏂?   * @param ex 鎵ц杩囩▼涓殑寮傚父锛堝鏋滄湁锛?   */
  public void triggerAfterCompletion(DownlinkContext<?> context, Exception ex) {
    List<DownlinkInterceptor> sortedInterceptors =
        getSortedInterceptors().stream()
            .filter(i -> i.supports(context))
            .sorted(Comparator.comparingInt(DownlinkInterceptor::getOrder).reversed())
            .collect(Collectors.toList());

    for (DownlinkInterceptor interceptor : sortedInterceptors) {
      try {
        log.debug(
            "[鎷︽埅鍣ㄩ摼][AfterCompletion] 鎵ц鎷︽埅鍣? {} (order={})",
            interceptor.getName(),
            interceptor.getOrder());
        interceptor.afterCompletion(context, ex);
      } catch (Exception e) {
        log.error("[鎷︽埅鍣ㄩ摼][AfterCompletion] 鎷︽埅鍣?{} 鎵ц寮傚父", interceptor.getName(), e);
      }
    }
  }

  /**
   * 鎵ц鎸囧畾闃舵鐨勬嫤鎴櫒
   *
   * @param context 涓嬭涓婁笅鏂?   * @param phase 鎵ц闃舵
   * @param preHandle 鏄惁鎵цpreHandle锛坱rue锛夋垨postHandle锛坒alse锛?   * @return 鏄惁缁х画鎵ц锛堜粎preHandle鏃舵湁鏁堬級
   */
  private boolean executeInterceptors(
      DownlinkContext<?> context, InterceptorPhase phase, boolean preHandle) {

    List<DownlinkInterceptor> phaseInterceptors =
        getSortedInterceptors().stream()
            .filter(i -> i.getPhase() == phase)
            .filter(DownlinkInterceptor::isEnabled)
            .filter(i -> i.supports(context))
            .collect(Collectors.toList());

    if (phaseInterceptors.isEmpty()) {
      log.debug("[鎷︽埅鍣ㄩ摼][{}] 娌℃湁鎵惧埌鍙墽琛岀殑鎷︽埅鍣?, phase);
      return true;
    }

    log.debug(
        "[鎷︽埅鍣ㄩ摼][{}] 鎵惧埌 {} 涓嫤鎴櫒: {}",
        phase,
        phaseInterceptors.size(),
        phaseInterceptors.stream()
            .map(i -> i.getName() + "(" + i.getOrder() + ")")
            .collect(Collectors.joining(", ")));

    for (DownlinkInterceptor interceptor : phaseInterceptors) {
      try {
        if (preHandle) {
          log.debug(
              "[鎷︽埅鍣ㄩ摼][{}][PreHandle] 鎵ц鎷︽埅鍣? {} (order={})",
              phase,
              interceptor.getName(),
              interceptor.getOrder());

          boolean continueChain = interceptor.preHandle(context);

          if (!continueChain) {
            log.warn("[鎷︽埅鍣ㄩ摼][{}] 鎷︽埅鍣?{} 涓柇浜嗘墽琛?, phase, interceptor.getName());
            context.markIntercepted(interceptor.getName());
            return false;
          }

          log.debug("[鎷︽埅鍣ㄩ摼][{}][PreHandle] 鎷︽埅鍣?{} 鎵ц鎴愬姛", phase, interceptor.getName());
        } else {
          log.debug(
              "[鎷︽埅鍣ㄩ摼][{}][PostHandle] 鎵ц鎷︽埅鍣? {} (order={})",
              phase,
              interceptor.getName(),
              interceptor.getOrder());

          interceptor.postHandle(context);

          log.debug("[鎷︽埅鍣ㄩ摼][{}][PostHandle] 鎷︽埅鍣?{} 鎵ц鎴愬姛", phase, interceptor.getName());
        }
      } catch (Exception e) {
        log.error("[鎷︽埅鍣ㄩ摼][{}] 鎷︽埅鍣?{} 鎵ц寮傚父", phase, interceptor.getName(), e);

        if (preHandle) {
          context.markIntercepted("鎷︽埅鍣ㄥ紓甯? " + e.getMessage());
          context.setException(e);
          return false;
        }
      }
    }

    return true;
  }

  /**
   * 鑾峰彇鎺掑簭鍚庣殑鎷︽埅鍣ㄥ垪琛?   *
   * @return 鎺掑簭鍚庣殑鎷︽埅鍣ㄥ垪琛?   */
  private List<DownlinkInterceptor> getSortedInterceptors() {
    if (interceptors == null) {
      return new ArrayList<>();
    }
    return interceptors.stream()
        .sorted(Comparator.comparingInt(DownlinkInterceptor::getOrder))
        .collect(Collectors.toList());
  }

  /**
   * 鑾峰彇鎵€鏈夋嫤鎴櫒鏁伴噺
   *
   * @return 鎷︽埅鍣ㄦ暟閲?   */
  public int getInterceptorCount() {
    return interceptors != null ? interceptors.size() : 0;
  }

  /**
   * 鑾峰彇鍚敤鐨勬嫤鎴櫒鏁伴噺
   *
   * @return 鍚敤鐨勬嫤鎴櫒鏁伴噺
   */
  public long getEnabledInterceptorCount() {
    if (interceptors == null) {
      return 0;
    }
    return interceptors.stream().filter(DownlinkInterceptor::isEnabled).count();
  }

  /**
   * 鑾峰彇鎸囧畾闃舵鐨勬嫤鎴櫒鏁伴噺
   *
   * @param phase 鎵ц闃舵
   * @return 鎷︽埅鍣ㄦ暟閲?   */
  public long getInterceptorCountByPhase(InterceptorPhase phase) {
    if (interceptors == null) {
      return 0;
    }
    return interceptors.stream()
        .filter(i -> i.getPhase() == phase)
        .filter(DownlinkInterceptor::isEnabled)
        .count();
  }

  /**
   * 鑾峰彇鎵€鏈夋嫤鎴櫒鍚嶇О鍒楄〃锛堢敤浜庤皟璇曪級
   *
   * @return 鎷︽埅鍣ㄥ悕绉板垪琛?   */
  public List<String> getInterceptorNames() {
    if (interceptors == null) {
      return new ArrayList<>();
    }
    return interceptors.stream()
        .map(i -> i.getName() + "(" + i.getPhase() + "," + i.getOrder() + ")")
        .collect(Collectors.toList());
  }
}

