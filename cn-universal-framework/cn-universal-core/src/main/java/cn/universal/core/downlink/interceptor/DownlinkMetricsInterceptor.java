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

package cn.universal.core.downlink.interceptor;

import cn.universal.core.downlink.DownlinkContext;
import cn.universal.core.downlink.DownlinkInterceptor;
import cn.universal.core.downlink.InterceptorPhase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 涓嬭鐩戞帶鎷︽埅鍣?鏀堕泦涓嬭娑堟伅鐨勭洃鎺ф寚鏍囷紙鑰楁椂銆佹垚鍔熺巼绛夛級
 *
 * @version 1.0
 * @since 2025/10/24
 */
@Slf4j
@Component
@Order(10) // 鐩戞帶鎷︽埅鍣ㄤ紭鍏堢骇楂橈紝灏芥棭寮€濮嬭鏃?public class DownlinkMetricsInterceptor implements DownlinkInterceptor {

  @Override
  public String getName() {
    return "涓嬭鐩戞帶鎷︽埅鍣?;
  }

  @Override
  public int getOrder() {
    return 10;
  }

  @Override
  public InterceptorPhase getPhase() {
    return InterceptorPhase.PRE;
  }

  @Override
  public boolean preHandle(DownlinkContext<?> context) {
    // 璁板綍寮€濮嬫椂闂达紙鍦?context 涓凡缁忚缃紝杩欓噷鍙互鍋氶澶栫殑鐩戞帶鍒濆鍖栵級
    context.setAttribute("metrics.startTime", System.currentTimeMillis());
    context.setAttribute("metrics.protocol", context.getProtocolCode());

    log.debug("[鐩戞帶鎷︽埅鍣╙ 寮€濮嬬洃鎺т笅琛屾秷鎭? protocol={}", context.getProtocolCode());

    return true;
  }

  @Override
  public void postHandle(DownlinkContext<?> context) {
    long duration = context.getDuration();
    String protocol = context.getProtocolCode();

    // 杩欓噷鍙互闆嗘垚 Prometheus銆丮icrometer 绛夌洃鎺ф鏋?    log.debug("[鐩戞帶鎷︽埅鍣╙ 涓嬭娑堟伅鑰楁椂: protocol={}, duration={}ms", protocol, duration);

    // 绀轰緥锛氳褰曡€楁椂鍒板睘鎬т腑锛屼緵鍚庣画浣跨敤
    context.setAttribute("metrics.duration", duration);
  }

  @Override
  public void afterCompletion(DownlinkContext<?> context, Exception ex) {
    String protocol = context.getProtocolCode();
    String status = ex != null ? "error" : "success";
    long duration = context.getDuration();

    // 杩欓噷鍙互涓婃姤鐩戞帶鏁版嵁
    log.debug("[鐩戞帶鎷︽埅鍣╙ 涓嬭娑堟伅瀹屾垚: protocol={}, status={}, duration={}ms", protocol, status, duration);

    // 绀轰緥锛氬彲浠ュ湪杩欓噷闆嗘垚鐩戞帶绯荤粺
    // meterRegistry.counter("downlink.count", "protocol", protocol, "status", status).increment();
    // meterRegistry.timer("downlink.duration", "protocol", protocol).record(duration,
    // TimeUnit.MILLISECONDS);
  }
}

