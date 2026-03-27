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

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant.DownCmd;
import cn.universal.common.domain.R;
import cn.universal.http.protocol.entity.HttpDownRequest;
import cn.universal.http.protocol.processor.HttpDownMessageProcessor;
import cn.universal.http.protocol.protocol.codec.HTTPCodecAction;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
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
public class CodecDecoratorProcessor implements HttpDownMessageProcessor {

  @Resource private HTTPCodecAction httpCodecActionProcessor;

  @Override
  public String getName() {
    return "缂栬В鐮佽楗板櫒澶勭悊鍣?;
  }

  @Override
  public int getOrder() {
    return 1; // 鍦ㄩ澶勭悊涔嬪墠鎵ц锛岀‘淇濈紪瑙ｇ爜缁撴灉鍙互琚悗缁鐞嗗櫒浣跨敤
  }

  @Override
  public R<?> process(HttpDownRequest httpDownRequest) {
    log.debug("[缂栬В鐮佽楗板櫒] 寮€濮嬪鐞嗚姹? deviceId={}", httpDownRequest.getDeviceId());

    try {
      // 妫€鏌ユ槸鍚﹂渶瑕佺紪瑙ｇ爜
      if (shouldApplyCodec(httpDownRequest)) {
        applyCodec(httpDownRequest);
      }
    } catch (Exception e) {
      log.error("[缂栬В鐮佽楗板櫒] 澶勭悊璇锋眰 {} 寮傚父", httpDownRequest.getDeviceId(), e);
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
    return httpCodecActionProcessor.support(request.getProductKey());
  }

  /**
   * 鍒ゆ柇鏄惁闇€瑕佸璇锋眰搴旂敤缂栬В鐮?   *
   * @param request 涓嬭璇锋眰
   * @return 鏄惁闇€瑕佺紪瑙ｇ爜
   */
  private boolean shouldApplyCodec(HttpDownRequest request) {
    // 1. 妫€鏌ユ槸鍚﹀凡缁忔湁缂栬В鐮佺粨鏋?    if (StrUtil.isNotBlank(request.getDownResult())) {
      log.debug("[缂栬В鐮佽楗板櫒] 璇锋眰 {} 宸叉湁缂栬В鐮佺粨鏋滐紝璺宠繃", request.getDeviceId());
      return false;
    }

    // 2. 妫€鏌ユ槸鍚︽敮鎸佺紪瑙ｇ爜鐨勫懡浠ょ被鍨?    if (!isCodecSupported(request.getCmd())) {
      log.debug("[缂栬В鐮佽楗板櫒] 璇锋眰 {} 鐨勫懡浠ょ被鍨?{} 涓嶆敮鎸佺紪瑙ｇ爜", request.getDeviceId(), request.getCmd());
      return false;
    }

    // 3. 妫€鏌ユ槸鍚︽湁缂栬В鐮佹墍闇€鐨勫弬鏁?    if (!hasCodecParameters(request)) {
      log.debug("[缂栬В鐮佽楗板櫒] 璇锋眰 {} 缂哄皯缂栬В鐮佸弬鏁?, request.getDeviceId());
      return false;
    }

    // 4. 妫€鏌ヤ骇鍝侀厤缃槸鍚﹀惎鐢ㄧ紪瑙ｇ爜
    if (!isCodecEnabled(request)) {
      log.debug("[缂栬В鐮佽楗板櫒] 璇锋眰 {} 鐨勪骇鍝佹湭鍚敤缂栬В鐮?, request.getDeviceId());
      return false;
    }
    return true;
  }

  /**
   * 搴旂敤缂栬В鐮佸鐞?   *
   * @param request 涓嬭璇锋眰
   */
  private void applyCodec(HttpDownRequest request) {
    try {
      // 鑾峰彇缂栬В鐮佸弬鏁?      String payload = getCodecPayload(request);
      String productKey = request.getProductKey();

      log.info(
          "[缂栬В鐮佽楗板櫒] 寮€濮嬬紪瑙ｇ爜: deviceId={}, cmd={}, productKey={}",
          request.getDeviceId(),
          request.getCmd(),
          productKey);

      // 鎵ц缂栬В鐮?      R<?> codecResult = executeCodec(request.getCmd(), payload, productKey);

      if (codecResult != null) {
        // 灏嗙紪瑙ｇ爜缁撴灉璁剧疆鍒拌姹備腑
        request.setDownResult(JSONUtil.toJsonStr(codecResult));

        log.info(
            "[缂栬В鐮佽楗板櫒] 缂栬В鐮佸畬鎴? deviceId={}, success={}",
            request.getDeviceId(),
            R.SUCCESS.equals(codecResult.getCode()));
      }

    } catch (Exception e) {
      log.error("[缂栬В鐮佽楗板櫒] 缂栬В鐮佸鐞嗗紓甯? deviceId={}", request.getDeviceId(), e);
    }
  }

  private String getCodecPayload(HttpDownRequest request) {
    return JSONUtil.toJsonStr(request);
  }

  /**
   * 鎵ц缂栬В鐮?   *
   * @param cmd 鍛戒护绫诲瀷
   * @param payload 鏁版嵁
   * @param productKey 浜у搧鏍囪瘑
   * @return 缂栬В鐮佺粨鏋?   */
  private R<?> executeCodec(DownCmd cmd, String payload, String productKey) {
    String result =
        switch (cmd) {
          case DEV_ADD -> httpCodecActionProcessor.executeAddCodec(productKey, payload);
          case DEV_DEL -> httpCodecActionProcessor.executeDeleteCodec(productKey, payload);
          case DEV_UPDATE -> httpCodecActionProcessor.executeUpdateCodec(productKey, payload);
          //      case DEV_SELECT -> httpCodecActionProcessor.executeSelectCodec(productKey,
          // payload);
          case DEV_FUNCTION -> httpCodecActionProcessor.executeFunctionCodec(productKey, payload);
          default -> httpCodecActionProcessor.executeOtherCodec(productKey, payload);
        };

    // 澶勭悊缂栬В鐮佺粨鏋?    if (result == null || result.trim().isEmpty()) {
      return R.error("缂栬В鐮佺粨鏋滀负绌?);
    }

    // 濡傛灉缁撴灉鏄疛SON鏍煎紡锛屽皾璇曡В鏋愪负R瀵硅薄
    if (JSONUtil.isTypeJSON(result)) {
      try {
        return JSONUtil.toBean(result, R.class);
      } catch (Exception e) {
        log.warn("[缂栬В鐮佽楗板櫒] JSON瑙ｆ瀽澶辫触锛岃繑鍥炲師濮嬬粨鏋? {}", result);
        return R.error(result);
      }
    }

    // 濡傛灉缁撴灉鍖呭惈閿欒淇℃伅锛岃繑鍥為敊璇?    if (result.startsWith("缂栬В鐮佸け璐?")) {
      return R.error(result);
    }

    // 杩斿洖鎴愬姛缁撴灉
    return R.ok(result);
  }

  /**
   * 妫€鏌ュ懡浠ょ被鍨嬫槸鍚︽敮鎸佺紪瑙ｇ爜
   *
   * @param cmd 鍛戒护绫诲瀷
   * @return 鏄惁鏀寔
   */
  private boolean isCodecSupported(DownCmd cmd) {
    return cmd != null
        && (cmd == DownCmd.DEV_ADD
            || cmd == DownCmd.DEV_DEL
            || cmd == DownCmd.DEV_UPDATE
            || cmd == DownCmd.DEV_FUNCTION);
  }

  /**
   * 妫€鏌ユ槸鍚︽湁缂栬В鐮佹墍闇€鐨勫弬鏁?   *
   * @param request 涓嬭璇锋眰
   * @return 鏄惁鏈夊弬鏁?   */
  private boolean hasCodecParameters(HttpDownRequest request) {
    // 妫€鏌ュ熀鏈弬鏁?    if (StrUtil.isBlank(request.getDeviceId()) || StrUtil.isBlank(request.getProductKey())) {
      return false;
    }
    // 妫€鏌ユ暟鎹弬鏁?    if (request.getData() == null) {
      return false;
    }
    return true;
  }

  /**
   * 妫€鏌ヤ骇鍝佹槸鍚﹀惎鐢ㄧ紪瑙ｇ爜
   *
   * @param request 涓嬭璇锋眰
   * @return 鏄惁鍚敤
   */
  private boolean isCodecEnabled(HttpDownRequest request) {
    // 榛樿鍚敤缂栬В鐮?    return true;
  }
}

