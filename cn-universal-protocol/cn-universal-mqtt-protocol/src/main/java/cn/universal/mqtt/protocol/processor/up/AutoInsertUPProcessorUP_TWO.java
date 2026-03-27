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

package cn.universal.mqtt.protocol.processor.up;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.constant.IoTConstant.DownCmd;
import cn.universal.common.domain.R;
import cn.universal.core.message.UnifiedDownlinkCommand;
import cn.universal.core.service.IoTDownlFactory;
import cn.universal.mqtt.protocol.entity.MQTTUPRequest;
import cn.universal.mqtt.protocol.processor.up.common.BaseAutoRegisterProcessor;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.query.IoTDeviceQuery;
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
@Slf4j(topic = "mqtt")
@Component
public class AutoInsertUPProcessorUP_TWO extends BaseAutoRegisterProcessor {

  @Value("${iot.register.auto.unionId}")
  private String unionId;

  @Value("${iot.register.auto.latitude}")
  private String latitude;

  @Value("${iot.register.auto.longitude}")
  private String longitude;

  @Override
  public ProcessorResult process(MQTTUPRequest request) {
    if (request.getIoTDeviceDTO() == null) {
      String productKey = request.getProductKey();
      if (StrUtil.isNotBlank(productKey)) {
        JSONObject config = JSONUtil.parseObj(request.getIoTProduct().getConfiguration());
        if (!config.getBool(IoTConstant.ALLOW_INSERT, false)) {
          log.info(
              "[{}] [鏈紑鍚富鍔ㄦ敞鍐宂 deviceId={} productKey={} content={}",
              request.getDeviceId(),
              productKey);
          return ProcessorResult.STOP;
        }
        log.info("[{}] [寮€鍚?鍏佽鏂板] deviceId={} productKey={}", request.getDeviceId(), productKey);
        boolean flag = insertDevice(request.getDeviceId(), request.getIoTProduct());
        if (!flag) {
          log.info("[{}] [鑷姩鏂板] 澧炲姞澶辫触 deviceId={},productKey={}", request.getDeviceId(), productKey);
          return ProcessorResult.ERROR;
        }
      } else {
        log.info("[{}] [涓诲姩娉ㄥ唽] deviceId={} ProductKey 涓虹┖", request.getDeviceId());
        return ProcessorResult.ERROR;
      }
    }
    IoTDeviceDTO ioTDeviceDTO =
        lifeCycleDevInstance(
            IoTDeviceQuery.builder()
                .deviceId(request.getDeviceId())
                .productKey(request.getProductKey())
                .build());
    // 鏌ュ嚭鏉ョ殑缁撴灉璧嬪€艰繘鍘?    request.setIoTDeviceDTO(ioTDeviceDTO);
    return ProcessorResult.CONTINUE;
  }

  @Override
  public boolean supports(MQTTUPRequest request) {
    IoTProduct ioTProduct = getProduct(request.getProductKey());
    JSONObject config = JSONUtil.parseObj(ioTProduct.getConfiguration());
    if (ioTProduct != null && config != null && config.getBool(IoTConstant.ALLOW_INSERT, false)) {
      return true;
    }
    return false;
  }

  @Override
  protected String getTopicType() {
    return "";
  }

  @Override
  protected void enhanceRegisterRequest(MQTTUPRequest request, JSONObject deviceData) {}

  @Override
  protected boolean processTopicSpecificAutoRegister(MQTTUPRequest request) {
    return false;
  }

  private boolean insertDevice(String deviceId, IoTProduct ioTProduct) {
    JSONObject downRequest = new JSONObject();
    downRequest.set("appUnionId", unionId);
    downRequest.set("productKey", ioTProduct.getProductKey());
    downRequest.set("deviceId", deviceId);
    downRequest.set(IoTConstant.ALLOW_INSERT, true);
    downRequest.set("cmd", DownCmd.DEV_ADD.name());
    JSONObject ob = new JSONObject();
    ob.set("deviceName", deviceId);
    ob.set("imei", deviceId);
    ob.set("latitude", latitude);
    ob.set("longitude", longitude);
    downRequest.set("data", ob);
    // 杞崲涓篣nifiedDownlinkCommand锛堜繚鎸佹墍鏈夊弬鏁帮級
    UnifiedDownlinkCommand command = UnifiedDownlinkCommand.fromJson(downRequest);
    R ok = IoTDownlFactory.getIDown(ioTProduct.getThirdPlatform()).doAction(command);
    log.info("鏂板杩斿洖={}", ok);
    return ok.isSuccess();
  }
}

