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
 * 涓嬭鏃ュ織鎷︽埅鍣? * 璁板綍涓嬭娑堟伅鐨勮缁嗘棩蹇椾俊鎭? *
 * @version 1.0
 * @since 2025/10/24
 */
@Slf4j
@Component
@Order(1000) // 鏃ュ織鎷︽埅鍣ㄤ紭鍏堢骇杈冧綆
public class DownlinkLoggingInterceptor implements DownlinkInterceptor {

  @Override
  public String getName() {
    return "涓嬭鏃ュ織鎷︽埅鍣?;
  }

  @Override
  public int getOrder() {
    return 1000;
  }

  @Override
  public InterceptorPhase getPhase() {
    return InterceptorPhase.PRE;
  }

  @Override
  public boolean preHandle(DownlinkContext<?> context) {
    log.info(
        "[涓嬭鏃ュ織] 寮€濮嬪鐞嗕笅琛屾秷鎭? protocol={}, productKey={}, deviceId={}, iotId={}",
        context.getProtocolCode(),
        context.getProductKey(),
        context.getDeviceId(),
        context.getIotId());

    if (log.isDebugEnabled()) {
      log.debug("[涓嬭鏃ュ織] 鍘熷娑堟伅: {}", context.getRawMessage());
    }

    return true;
  }

  @Override
  public void postHandle(DownlinkContext<?> context) {
    long duration = context.getDuration();
    boolean success = context.getResult() != null && context.getResult().isSuccess();

    log.info(
        "[涓嬭鏃ュ織] 涓嬭娑堟伅澶勭悊瀹屾垚: protocol={}, productKey={}, deviceId={}, "
            + "success={}, duration={}ms",
        context.getProtocolCode(),
        context.getProductKey(),
        context.getDeviceId(),
        success,
        duration);

    if (log.isDebugEnabled() && context.getResult() != null) {
      log.debug("[涓嬭鏃ュ織] 澶勭悊缁撴灉: {}", context.getResult());
    }
  }

  @Override
  public void afterCompletion(DownlinkContext<?> context, Exception ex) {
    if (ex != null) {
      log.error(
          "[涓嬭鏃ュ織] 涓嬭娑堟伅澶勭悊寮傚父: protocol={}, productKey={}, deviceId={}, error={}",
          context.getProtocolCode(),
          context.getProductKey(),
          context.getDeviceId(),
          ex.getMessage(),
          ex);
    }
  }
}

