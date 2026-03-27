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

package cn.universal.http.protocol.processor.down;

import static cn.universal.http.protocol.config.HttpConstant.THIRD_DOWN_SUPPORT;
import static cn.universal.http.protocol.config.HttpConstant.THIRD_DOWN_URL;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.domain.R;
import cn.universal.dm.device.service.impl.IoTDeviceService;
import cn.universal.http.protocol.entity.HttpDownRequest;
import cn.universal.http.protocol.processor.HttpDownMessageProcessor;
import cn.universal.http.protocol.protocol.codec.HTTPCodecAction;
import cn.universal.persistence.base.CommonRequest;
import cn.universal.persistence.base.IoTDeviceLifeCycle;
import cn.universal.persistence.dto.IoTDeviceDTO;
import jakarta.annotation.Resource;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

/**
 * 缂栬В鐮佽楗板櫒澶勭悊鍣? *
 * <p>鍦ㄥ鐞嗗櫒閾句腑缁熶竴澶勭悊缂栬В鐮侊紝閬垮厤鍦ㄦ瘡涓鐞嗗櫒涓噸澶嶆坊鍔犵紪瑙ｇ爜閫昏緫 閫氳繃閰嶇疆鍐冲畾鏄惁鍚敤缂栬В鐮侊紝浠ュ強缂栬В鐮佺殑鏃舵満
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/01/20
 */
@Slf4j
@Component
public class NoCodecDecoratorProcessor implements HttpDownMessageProcessor {

  @Resource private IoTDeviceService iotDeviceService;

  @Resource(name = "ioTDeviceActionAfterService")
  private IoTDeviceLifeCycle ioTDeviceLifeCycle;

  @Resource private HTTPCodecAction httpCodecActionProcessor;

  @Override
  public String getName() {
    return "鏃犵紪瑙ｇ爜鎵ц鍣?;
  }

  @Override
  public int getOrder() {
    return 99; // 鍦ㄩ澶勭悊涔嬪墠鎵ц锛岀‘淇濈紪瑙ｇ爜缁撴灉鍙互琚悗缁鐞嗗櫒浣跨敤
  }

  @Override
  public R<?> process(HttpDownRequest downRequest) {
    log.debug("[{}] 寮€濮嬪鐞嗚姹? deviceId={}", getName(), downRequest.getDeviceId());
    try {
      String configuration = downRequest.getIoTProduct().getConfiguration();
      JSONObject config = null;
      if (StrUtil.isNotBlank(configuration)) {
        config = JSONUtil.parseObj(downRequest.getIoTProduct().getConfiguration());
      }
      // 绗笁鏂规敮鎸佸姛鑳?      if (config != null && config.getBool(THIRD_DOWN_SUPPORT, false)) {
        String downUrl = config.getStr(THIRD_DOWN_URL);
        Map<String, Object> function = downRequest.getFunction();
        if (StrUtil.isNotBlank(downUrl)) {
          String requestId = MDC.get(IoTConstant.TRACE_ID);
          function.put("deviceId", downRequest.getDeviceId());
          function.put("requestId", requestId);
          function.put("productKey", downRequest.getProductKey());
          String rs = CommonRequest.doRequest(downUrl, JSONUtil.toJsonStr(function), true);
          log.info(
              "[HTTP涓嬭][绗笁鏂瑰姛鑳絔 function={} 杩斿洖={} (鍓?00瀛?",
              function != null ? function.get("function") : null,
              rs);
          IoTDeviceDTO ioTDeviceDTO =
              iotDeviceService.selectDevInstanceBO(
                  downRequest.getProductKey(), downRequest.getDeviceId());
          ioTDeviceLifeCycle.command(ioTDeviceDTO, requestId, function);
          return R.ok("璁块棶鎴愬姛", rs);
        }
      }
      // 淇濆瓨鎸囦护涓嬪彂鏃ュ織---寮€濮?      IoTDeviceDTO ioTDeviceDTO =
          iotDeviceService.selectDevInstanceBO(
              downRequest.getProductKey(), downRequest.getDeviceId());
      ioTDeviceLifeCycle.command(ioTDeviceDTO, downRequest.getRequestId(), downRequest);
      // 淇濆瓨鎸囦护涓嬪彂鏃ュ織---缁撴潫
    } catch (Exception e) {
      log.error("[{}] 澶勭悊璇锋眰 {} 寮傚父", getName(), downRequest.getDeviceId(), e);
    }

    return R.ok();
  }

  /**
   * 鏄惁鏀寔澶勭悊璇ユ秷鎭紙鍩轰簬process鏂规硶鐨勫叆鍙傦級
   *
   * @param request 璇锋眰鍒楄〃
   * @return true琛ㄧず鏀寔锛宖alse琛ㄧず涓嶆敮鎸?   */
  @Override
  public boolean supports(HttpDownRequest request) {
    if (StrUtil.isBlank(request.getProductKey())) {
      return false;
    }
    if (httpCodecActionProcessor.support(request.getProductKey())) {
      return false;
    }
    String configuration = request.getIoTProduct().getConfiguration();
    JSONObject config = null;
    if (StrUtil.isNotBlank(configuration)) {
      config = JSONUtil.parseObj(request.getIoTProduct().getConfiguration());
    }
    // 绗笁鏂规敮鎸佸姛鑳?    return (config != null && config.getBool(THIRD_DOWN_SUPPORT, false));
  }
}

