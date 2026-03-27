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

import cn.hutool.core.util.StrUtil;
import cn.universal.core.downlink.DownlinkContext;
import cn.universal.core.downlink.DownlinkInterceptor;
import cn.universal.core.downlink.InterceptorPhase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 涓嬭鏁版嵁鏍￠獙鎷︽埅鍣? * 鏍￠獙涓嬭娑堟伅鐨勫繀瑕佸弬鏁? *
 * @version 1.0
 * @since 2025/10/24
 */
@Slf4j
@Component
@Order(50) // 鏍￠獙鎷︽埅鍣ㄤ紭鍏堢骇杈冮珮锛屽湪涓氬姟澶勭悊鍓嶆墽琛?public class DownlinkValidationInterceptor implements DownlinkInterceptor {

  @Override
  public String getName() {
    return "涓嬭鏁版嵁鏍￠獙鎷︽埅鍣?;
  }

  @Override
  public int getOrder() {
    return 50;
  }

  @Override
  public InterceptorPhase getPhase() {
    return InterceptorPhase.PRE;
  }

  @Override
  public boolean preHandle(DownlinkContext<?> context) {
    // 鏍￠獙鍗忚浠ｇ爜
    if (StrUtil.isBlank(context.getProtocolCode())) {
      log.warn("[鏍￠獙鎷︽埅鍣╙ 鍗忚浠ｇ爜涓虹┖");
      return false;
    }

    // 鏍￠獙鍘熷娑堟伅
    if (context.getRawMessage() == null && context.getJsonMessage() == null) {
      log.warn("[鏍￠獙鎷︽埅鍣╙ 鍘熷娑堟伅涓虹┖");
      return false;
    }

    log.debug("[鏍￠獙鎷︽埅鍣╙ 鏁版嵁鏍￠獙閫氳繃: protocol={}", context.getProtocolCode());

    return true;
  }

  @Override
  public void postHandle(DownlinkContext<?> context) {
    // 鍚庣疆澶勭悊锛氬彲浠ユ牎楠屽鐞嗙粨鏋?    if (context.getResult() == null) {
      log.warn("[鏍￠獙鎷︽埅鍣╙ 澶勭悊缁撴灉涓虹┖: protocol={}", context.getProtocolCode());
    }
  }
}

