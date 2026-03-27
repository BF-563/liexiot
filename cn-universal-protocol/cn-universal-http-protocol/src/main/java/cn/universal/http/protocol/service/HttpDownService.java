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

package cn.universal.http.protocol.service;

import cn.hutool.json.JSONUtil;
import cn.universal.common.domain.R;
import cn.universal.core.service.IDown;
import cn.universal.dm.device.service.AbstractDownService;
import cn.universal.http.protocol.config.HttpModuleInfo;
import cn.universal.http.protocol.entity.HttpDownRequest;
import cn.universal.http.protocol.handle.HttpDownHandle;
import cn.universal.http.protocol.processor.HttpDownProcessorChain;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * http涓嬭瀹炵幇绫? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2023/02/24 11:19
 */
@Service("httpDownService")
@Slf4j
public class HttpDownService extends AbstractDownService<HttpDownRequest> implements IDown {

  @Resource private HttpModuleInfo httpModuleInfo;
  @Resource private HttpDownHandle httpDownHandle;
  @Resource private HttpDownProcessorChain httpDownProcessorChain;
  // 鈫?娉ㄥ叆鎷︽埅鍣ㄩ摼绠＄悊鍣紙鍖呭惈鎵€鏈夋嫤鎴櫒锛?  @Resource private cn.universal.core.downlink.DownlinkInterceptorChain downlinkInterceptorChain;

  @Override
  public cn.universal.core.downlink.DownlinkInterceptorChain getInterceptorChain() {
    return downlinkInterceptorChain; // 鈫?杩斿洖缁?IDown 鎺ュ彛浣跨敤
  }

  /**
   * @deprecated 璇ユ柟娉曞凡搴熷純锛岃浣跨敤HttpDownRequestConverter杩涜杞崲
   * 淇濈暀姝ゆ柟娉曚粎涓轰簡鍏煎閬楃暀浠ｇ爜
   */
  @Deprecated
  @Override
  protected HttpDownRequest convert(String request) {
    return JSONUtil.toBean(request, HttpDownRequest.class);
  }

  @Override
  public String code() {
    return httpModuleInfo.getCode();
  }

  @Override
  public String name() {
    return httpModuleInfo.getName();
  }

  @Override
  @SuppressWarnings("unchecked")
  public R doProcess(cn.universal.core.downlink.DownlinkContext<?> context) {
    try {
      // 浠庝笂涓嬫枃鑾峰彇宸茶浆鎹㈠ソ鐨勮姹傚璞★紙鐢盋onverter鑷姩杞崲锛?      HttpDownRequest downRequest = (HttpDownRequest) context.getDownRequest();
      
      if (downRequest == null) {
        return R.error("璇锋眰瀵硅薄涓虹┖锛岃妫€鏌onverter閰嶇疆");
      }

      log.info(
          "[HTTP涓嬭] deviceId={} productKey={} cmd={}",
          downRequest.getDeviceId(),
          downRequest.getProductKey(),
          downRequest.getCmd() != null ? downRequest.getCmd().getValue() : null);

      // 鎵ц澶勭悊閾?      httpDownProcessorChain.process(downRequest);
      return httpDownHandle.httpDown(downRequest);

    } catch (Exception e) {
      log.error("[HTTP涓嬭] 澶勭悊寮傚父", e);
      return R.error("澶勭悊寮傚父: " + e.getMessage());
    }
  }
}

