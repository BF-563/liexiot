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

package cn.universal.mqtt.protocol.processor.up.common;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.constant.IoTConstant.DownCmd;
import cn.universal.common.domain.R;
import cn.universal.core.message.UnifiedDownlinkCommand;
import cn.universal.core.service.IoTDownlFactory;
import cn.universal.dm.device.service.AbstratIoTService;
import cn.universal.mqtt.protocol.entity.MQTTUPRequest;
import cn.universal.mqtt.protocol.processor.MqttMessageProcessor;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.query.IoTDeviceQuery;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;

/**
 * 鍏叡鑷姩娉ㄥ唽澶勭悊鍣ㄥ熀绫? *
 * <p>姝ラTWO锛氭牴鎹畆equest.getIoTProduct().getConfiguration()鐨勯厤缃紝褰撹澶囦笉鍦ㄦ暟鎹簱锛屾槸鍚﹁嚜鍔ㄦ敞鍐岋紝 涔嬪悗鍐嶆槸鍚︽妸IoTDeviceDTO鍐嶅洖濉? *
 * <p>涓夌涓婚绫诲瀷鐨勫叕鍏卞鐞嗛€昏緫锛?- 妫€鏌ヨ澶囨槸鍚﹀瓨鍦?- 鏍规嵁浜у搧閰嶇疆鍐冲畾鏄惁鑷姩娉ㄥ唽 - 鑷姩娉ㄥ唽鏂拌澶?- 閲嶆柊鍥炲～璁惧淇℃伅
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/20
 */
@Slf4j(topic = "mqtt")
public abstract class BaseAutoRegisterProcessor extends AbstratIoTService
    implements MqttMessageProcessor {

  @Value("${iot.register.auto.unionId:defaultUnionId}")
  private String unionId;

  @Value("${iot.register.auto.latitude:0.0}")
  private String latitude;

  @Value("${iot.register.auto.longitude:0.0}")
  private String longitude;

  @Override
  public String getName() {
    return "鑷姩娉ㄥ唽澶勭悊鍣?" + getTopicType();
  }

  @Override
  public String getDescription() {
    return "澶勭悊" + getTopicType() + "涓婚鐨勮澶囪嚜鍔ㄦ敞鍐?;
  }

  @Override
  public int getOrder() {
    return 200; // 鑷姩娉ㄥ唽澶勭悊鏄浜屾
  }

  @Override
  public ProcessorResult process(MQTTUPRequest request) {
    try {
      log.debug(
          "[{}] 寮€濮嬪鐞嗚嚜鍔ㄦ敞鍐岋紝璁惧: {}, 浜у搧: {}",
          getName(),
          request.getDeviceId(),
          request.getProductKey());

      // 1. 妫€鏌ヨ澶囨槸鍚﹀瓨鍦?      if (request.getIoTDeviceDTO() != null) {
        log.debug("[{}] 璁惧宸插瓨鍦紝璺宠繃鑷姩娉ㄥ唽: {}", getName(), request.getDeviceId());
        return ProcessorResult.CONTINUE;
      }

      // 2. 妫€鏌ヤ骇鍝侀厤缃槸鍚︽敮鎸佽嚜鍔ㄦ敞鍐?      if (!isAutoRegisterEnabled(request)) {
        log.info("[{}] 浜у搧鏈紑鍚嚜鍔ㄦ敞鍐屽姛鑳斤紝鍋滄澶勭悊: {}", getName(), request.getProductKey());
        return ProcessorResult.STOP;
      }

      // 3. 鎵ц鑷姩娉ㄥ唽
      if (!performAutoRegister(request)) {
        log.error("[{}] 鑷姩娉ㄥ唽澶辫触: {}", getName(), request.getDeviceId());
        return ProcessorResult.ERROR;
      }

      // 4. 閲嶆柊鏌ヨ鍜屽洖濉澶囦俊鎭?      if (!refillDeviceInfo(request)) {
        log.error("[{}] 璁惧淇℃伅閲嶆柊鍥炲～澶辫触: {}", getName(), request.getDeviceId());
        return ProcessorResult.ERROR;
      }

      // 5. 涓婚绫诲瀷鐗瑰畾鐨勮嚜鍔ㄦ敞鍐屽鐞?      if (!processTopicSpecificAutoRegister(request)) {
        log.error("[{}] 涓婚鐗瑰畾鑷姩娉ㄥ唽澶勭悊澶辫触", getName());
        return ProcessorResult.ERROR;
      }

      log.info("[{}] 璁惧鑷姩娉ㄥ唽鎴愬姛: {}", getName(), request.getDeviceId());
      return ProcessorResult.CONTINUE;

    } catch (Exception e) {
      log.error("[{}] 鑷姩娉ㄥ唽澶勭悊寮傚父锛岃澶? {}, 寮傚父: ", getName(), request.getDeviceId(), e);
      return ProcessorResult.ERROR;
    }
  }

  @Override
  public boolean supports(MQTTUPRequest request) {
    // 妫€鏌ユ槸鍚﹂渶瑕佽嚜鍔ㄦ敞鍐?    return request.getIoTDeviceDTO() == null && isAutoRegisterEnabled(request);
  }

  /** 妫€鏌ユ槸鍚﹀惎鐢ㄨ嚜鍔ㄦ敞鍐?*/
  protected boolean isAutoRegisterEnabled(MQTTUPRequest request) {
    try {
      IoTProduct ioTProduct = request.getIoTProduct();
      if (ioTProduct == null) {
        log.warn("[{}] 浜у搧淇℃伅涓虹┖锛屾棤娉曟鏌ヨ嚜鍔ㄦ敞鍐岄厤缃?, getName());
        return false;
      }

      String configuration = ioTProduct.getConfiguration();
      if (StrUtil.isBlank(configuration)) {
        log.debug("[{}] 浜у搧閰嶇疆涓虹┖锛岄粯璁や笉鍚敤鑷姩娉ㄥ唽", getName());
        return false;
      }

      JSONObject config = JSONUtil.parseObj(configuration);
      boolean allowInsert = config.getBool(IoTConstant.ALLOW_INSERT, false);

      log.debug("[{}] 浜у搧鑷姩娉ㄥ唽閰嶇疆: {}", getName(), allowInsert);
      return allowInsert;

    } catch (Exception e) {
      log.error("[{}] 妫€鏌ヨ嚜鍔ㄦ敞鍐岄厤缃紓甯? ", getName(), e);
      return false;
    }
  }

  /** 鎵ц鑷姩娉ㄥ唽 */
  protected boolean performAutoRegister(MQTTUPRequest request) {
    try {
      String deviceId = request.getDeviceId();
      IoTProduct ioTProduct = request.getIoTProduct();

      log.info("[{}] 寮€濮嬭嚜鍔ㄦ敞鍐岃澶? {}, 浜у搧: {}", getName(), deviceId, ioTProduct.getProductKey());

      // 鏋勫缓娉ㄥ唽璇锋眰
      JSONObject downRequest = buildAutoRegisterRequest(request, deviceId, ioTProduct);

      // 杞崲涓篣nifiedDownlinkCommand锛堜繚鎸佹墍鏈夊弬鏁帮級
      UnifiedDownlinkCommand command = UnifiedDownlinkCommand.fromJson(downRequest);
      
      // 璋冪敤绗笁鏂瑰钩鍙拌繘琛屾敞鍐?      R result = IoTDownlFactory.getIDown(ioTProduct.getThirdPlatform()).doAction(command);

      if (result.isSuccess()) {
        log.info("[{}] 璁惧鑷姩娉ㄥ唽鎴愬姛: {}", getName(), deviceId);

        // 璁板綍娉ㄥ唽淇℃伅鍒颁笂涓嬫枃
        request.setContextValue("autoRegistered", true);
        request.setContextValue("registerTime", System.currentTimeMillis());
        request.setContextValue("registerRequest", downRequest);

        return true;
      } else {
        log.error("[{}] 璁惧鑷姩娉ㄥ唽澶辫触: {}, 閿欒: {}", getName(), deviceId, result.getMsg());
        request.setContextValue("registerError", result.getMsg());
        return false;
      }

    } catch (Exception e) {
      log.error("[{}] 璁惧鑷姩娉ㄥ唽寮傚父: ", getName(), e);
      return false;
    }
  }

  /** 鏋勫缓鑷姩娉ㄥ唽璇锋眰 */
  protected JSONObject buildAutoRegisterRequest(
      MQTTUPRequest request, String deviceId, IoTProduct ioTProduct) {
    JSONObject downRequest = new JSONObject();
    downRequest.set("appUnionId", unionId);
    downRequest.set("productKey", ioTProduct.getProductKey());
    downRequest.set("deviceId", deviceId);
    downRequest.set("cmd", DownCmd.DEV_ADD.name());

    JSONObject deviceData = new JSONObject();
    deviceData.set("deviceName", deviceId);
    deviceData.set("imei", deviceId);
    deviceData.set("latitude", latitude);
    deviceData.set("longitude", longitude);

    // 涓婚绫诲瀷鐗瑰畾鐨勬敞鍐屾暟鎹?    enhanceRegisterRequest(request, deviceData);

    downRequest.set("data", deviceData);

    log.debug("[{}] 鑷姩娉ㄥ唽璇锋眰鏋勫缓瀹屾垚: {}", getName(), downRequest);
    return downRequest;
  }

  /** 閲嶆柊鍥炲～璁惧淇℃伅 */
  protected boolean refillDeviceInfo(MQTTUPRequest request) {
    try {
      // 閲嶆柊鏌ヨ璁惧淇℃伅
      IoTDeviceDTO ioTDeviceDTO =
          lifeCycleDevInstance(
              IoTDeviceQuery.builder()
                  .deviceId(request.getDeviceId())
                  .productKey(request.getProductKey())
                  .build());

      if (ioTDeviceDTO == null) {
        log.warn("[{}] 鑷姩娉ㄥ唽鍚庤澶囦俊鎭粛鐒朵负绌? {}", getName(), request.getDeviceId());
        return false;
      }

      // 鏇存柊璇锋眰涓殑璁惧淇℃伅
      request.setIoTDeviceDTO(ioTDeviceDTO);
      request.setContextValue("deviceInfo", ioTDeviceDTO);

      log.debug("[{}] 璁惧淇℃伅閲嶆柊鍥炲～鎴愬姛: {}", getName(), request.getDeviceId());
      return true;

    } catch (Exception e) {
      log.error("[{}] 璁惧淇℃伅閲嶆柊鍥炲～寮傚父: ", getName(), e);
      return false;
    }
  }

  // ==================== 鎶借薄鏂规硶锛岀敱瀛愮被瀹炵幇 ====================

  /** 鑾峰彇涓婚绫诲瀷鍚嶇О */
  protected abstract String getTopicType();

  /** 澧炲己娉ㄥ唽璇锋眰锛堟坊鍔犱富棰樼被鍨嬬壒瀹氱殑鏁版嵁锛?*/
  protected abstract void enhanceRegisterRequest(MQTTUPRequest request, JSONObject deviceData);

  /** 澶勭悊涓婚绫诲瀷鐗瑰畾鐨勮嚜鍔ㄦ敞鍐岄€昏緫 */
  protected abstract boolean processTopicSpecificAutoRegister(MQTTUPRequest request);

  // ==================== 鐢熷懡鍛ㄦ湡鏂规硶 ====================

  @Override
  public boolean preCheck(MQTTUPRequest request) {
    // 妫€鏌ュ繀瑕佺殑鏁版嵁
    return request.getProductKey() != null
        && request.getDeviceId() != null
        && request.getIoTProduct() != null;
  }

  @Override
  public void postProcess(MQTTUPRequest request, ProcessorResult result) {
    if (result == ProcessorResult.CONTINUE) {
      Boolean autoRegisteredObj = (Boolean) request.getContextValue("autoRegistered");
      boolean autoRegistered = autoRegisteredObj != null ? autoRegisteredObj : false;
      if (autoRegistered) {
        log.info("[{}] 璁惧鑷姩娉ㄥ唽澶勭悊鎴愬姛 - 璁惧: {}", getName(), request.getDeviceId());
      } else {
        log.debug("[{}] 璁惧鏃犻渶鑷姩娉ㄥ唽 - 璁惧: {}", getName(), request.getDeviceId());
      }
    } else if (result == ProcessorResult.STOP) {
      log.info("[{}] 浜у搧鏈惎鐢ㄨ嚜鍔ㄦ敞鍐岋紝鍋滄澶勭悊 - 浜у搧: {}", getName(), request.getProductKey());
    } else {
      log.warn("[{}] 鑷姩娉ㄥ唽澶勭悊澶辫触 - 璁惧: {}, 缁撴灉: {}", getName(), request.getDeviceId(), result);
    }
  }

  @Override
  public void onError(MQTTUPRequest request, Exception e) {
    log.error("[{}] 鑷姩娉ㄥ唽澶勭悊寮傚父锛岃澶? {}, 寮傚父: ", getName(), request.getDeviceId(), e);
    request.setError("鑷姩娉ㄥ唽澶勭悊澶辫触: " + e.getMessage());
  }
}

