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

package cn.universal.http.protocol.processor.up;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.constant.IoTConstant.DownCmd;
import cn.universal.core.message.UnifiedDownlinkCommand;
import cn.universal.core.service.IoTDownlFactory;
import cn.universal.dm.device.service.AbstratIoTService;
import cn.universal.http.protocol.entity.HttpUPRequest;
import cn.universal.http.protocol.processor.HttpUPMessageProcessor;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.IoTProduct;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 鑷姩鏂板璁惧澶勭悊鍣? *
 * <p>璐熻矗澶勭悊璁惧鑷姩娉ㄥ唽鍜屽垵濮嬪寲閫昏緫 褰撴娴嬪埌鏂拌澶囨椂锛岃嚜鍔ㄥ畬鎴愯澶囨敞鍐屽拰鐩稿叧閰嶇疆
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/01/20
 */
@Slf4j
@Component
public class AutoInsertUPProcessorUP extends AbstratIoTService implements HttpUPMessageProcessor {

  @Value("${iot.register.auto.unionId}")
  private String unionId;

  @Value("${iot.register.auto.latitude}")
  private String latitude;

  @Value("${iot.register.auto.longitude}")
  private String longitude;

  @Override
  public String getName() {
    return "HttpAutoInsertUPProcessor";
  }

  @Override
  public String getDescription() {
    return "HTTP涓婅娑堟伅鑷姩鏂板璁惧澶勭悊鍣?;
  }

  @Override
  public int getOrder() {
    return 200;
  }

  @Override
  public List<HttpUPRequest> process(
      JSONObject jsonObject, IoTDeviceDTO ioTDeviceDTO, List<HttpUPRequest> requests) {
    log.debug("[HttpAutoInsertUPProcessor] 寮€濮嬪鐞嗚嚜鍔ㄦ柊澧炶澶囷紝璁惧ID: {}", ioTDeviceDTO.getDeviceId());
    // 杩欓噷瀹炵幇鏁版嵁棰勫鐞嗛€昏緫
    log.debug("[{}}] 澶勭悊 {} 涓姹?, getName(), requests.size());
    if (ioTDeviceDTO == null) {
      String productKey = jsonObject.getStr("productKey");
      if (StrUtil.isNotBlank(productKey)) {
        IoTProduct ioTProduct = getProduct(productKey);
        JSONObject config = JSONUtil.parseObj(ioTProduct.getConfiguration());
        if (!config.getBool(IoTConstant.ALLOW_INSERT, false)) {
          log.info(
              "[HTTP涓婅][璁惧涓嶅瓨鍦?涓嶅鐞哴 deviceId={} productKey={} content={}",
              jsonObject.getStr("deviceId"),
              productKey,
              jsonObject);
          return null;
        }
        log.info(
            "[HTTP涓婅][璁惧涓嶅瓨鍦?鍏佽鏂板] deviceId={} productKey={} content={}",
            jsonObject.getStr("deviceId"),
            productKey,
            jsonObject);
        insertDevice(jsonObject.getStr("deviceId"), ioTProduct);
      } else {
        log.info(
            "[HTTP涓婅][璁惧涓嶅瓨鍦?涓嶅鐞哴 deviceId={} content={}",
            jsonObject.getStr("deviceId"),
            jsonObject);
        return null;
      }
    }
    log.debug("[HttpAutoInsertUPProcessor] 鑷姩鏂板璁惧澶勭悊瀹屾垚锛屽鐞嗚姹傛暟: {}", requests.size());
    return requests;
  }

  @Override
  public boolean supports(
      JSONObject source, IoTDeviceDTO ioTDeviceDTO, List<HttpUPRequest> requests) {
    // 妫€鏌ユ槸鍚﹂渶瑕佽嚜鍔ㄦ敞鍐屽姛鑳?    return ioTDeviceDTO != null && isAutoRegistrationEnabled(ioTDeviceDTO);
  }

  @Override
  public boolean preCheck(
      JSONObject source, IoTDeviceDTO ioTDeviceDTO, List<HttpUPRequest> requests) {
    if (requests == null || requests.isEmpty()) {
      log.debug("[HttpAutoInsertUPProcessor] 璇锋眰鍒楄〃涓虹┖锛岃烦杩囪嚜鍔ㄦ柊澧炶澶囧鐞?);
      return false;
    }
    return true;
  }

  @Override
  public void onError(
      JSONObject source, IoTDeviceDTO ioTDeviceDTO, List<HttpUPRequest> requests, Exception e) {
    log.error("[HttpAutoInsertUPProcessor] 澶勭悊寮傚父锛岃澶嘔D: {}, 寮傚父: ", ioTDeviceDTO.getDeviceId(), e);
  }

  /** 妫€鏌ユ槸鍚﹀簲璇ヨ嚜鍔ㄦ敞鍐岃澶?*/
  private boolean shouldAutoRegister(
      HttpUPRequest request, JSONObject source, IoTDeviceDTO ioTDeviceDTO) {
    // 妫€鏌ヨ澶囨槸鍚﹀凡瀛樺湪
    if (ioTDeviceDTO.getDeviceId() != null) {
      return false; // 璁惧宸插瓨鍦紝涓嶉渶瑕佽嚜鍔ㄦ敞鍐?    }

    // 妫€鏌ユ槸鍚﹀寘鍚繀瑕佺殑娉ㄥ唽淇℃伅
    return source.containsKey("deviceId") || source.containsKey("deviceName");
  }

  /** 澶勭悊璁惧鑷姩娉ㄥ唽 */
  private void handleAutoRegistration(
      HttpUPRequest request, JSONObject source, IoTDeviceDTO ioTDeviceDTO) {
    log.info(
        "[HttpAutoInsertUPProcessor] 寮€濮嬭嚜鍔ㄦ敞鍐岃澶囷紝璁惧鍚? {}", source.getStr("deviceName", "unknown"));

    try {
      // 杩欓噷搴旇璋冪敤璁惧娉ㄥ唽鏈嶅姟
      // deviceRegistrationService.autoRegister(ioTDeviceDTO, source);

      // 璁剧疆娉ㄥ唽鏍囪
      //      request.setAutoRegistered(true);

      log.info("[HttpAutoInsertUPProcessor] 璁惧鑷姩娉ㄥ唽瀹屾垚");
    } catch (Exception e) {
      log.error("[HttpAutoInsertUPProcessor] 璁惧鑷姩娉ㄥ唽澶辫触: ", e);
      throw e;
    }
  }

  /** 璁惧鍒濆鍖栧鐞?*/
  private void initializeDevice(
      HttpUPRequest request, JSONObject source, IoTDeviceDTO ioTDeviceDTO) {
    // 璁剧疆璁惧鍩虹淇℃伅
    if (request.getDeviceId() == null && source.containsKey("deviceId")) {
      request.setDeviceId(source.getStr("deviceId"));
    }

    if (request.getDeviceName() == null && source.containsKey("deviceName")) {
      request.setDeviceName(source.getStr("deviceName"));
    }

    // 璁剧疆浜у搧淇℃伅
    //    if (ioTDeviceDTO.getIoTProductDTO() != null) {
    //      request.setProductKey(ioTDeviceDTO.getIoTProductDTO().getProductKey());
    //    }

    log.debug("[HttpAutoInsertUPProcessor] 璁惧鍒濆鍖栧畬鎴愶紝璁惧: {}", request.getDeviceId());
  }

  /** 妫€鏌ユ槸鍚﹀惎鐢ㄤ簡鑷姩娉ㄥ唽鍔熻兘 */
  private boolean isAutoRegistrationEnabled(IoTDeviceDTO ioTDeviceDTO) {
    return true;
  }

  private void insertDevice(String deviceId, IoTProduct ioTProduct) {
    JSONObject downRequest = new JSONObject();
    downRequest.set("appUnionId", unionId);
    downRequest.set("productKey", ioTProduct.getProductKey());
    downRequest.set("deviceId", deviceId);
    downRequest.set("cmd", DownCmd.DEV_ADD.name());
    JSONObject ob = new JSONObject();
    ob.set("deviceName", deviceId);
    ob.set("imei", deviceId);
    ob.set("latitude", latitude);
    ob.set("longitude", longitude);
    downRequest.set("data", ob);
    // 杞崲涓篣nifiedDownlinkCommand锛堜繚鎸佹墍鏈夊弬鏁帮級
    UnifiedDownlinkCommand command = UnifiedDownlinkCommand.fromJson(downRequest);
    IoTDownlFactory.getIDown(ioTProduct.getThirdPlatform()).doAction(command);
  }
}

