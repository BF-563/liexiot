package cn.universal.mqtt.protocol.processor.down;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant.DeviceStatus;
import cn.universal.common.constant.IoTConstant.DownCmd;
import cn.universal.common.constant.IoTConstant.ERROR_CODE;
import cn.universal.common.domain.R;
import cn.universal.dm.device.service.impl.IoTProductDeviceService;
import cn.universal.mqtt.protocol.entity.MQTTDownRequest;
import cn.universal.mqtt.protocol.processor.MQTTDownMessageProcessor;
import cn.universal.persistence.base.IoTDeviceLifeCycle;
import cn.universal.persistence.base.IoTDownAdapter;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.SupportMapAreas;
import cn.universal.persistence.mapper.IoTDeviceMapper;
import cn.universal.persistence.mapper.SupportMapAreasMapper;
import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * mqtt 璁惧澧炲姞
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/7/10 10:40
 */
@Component
@Slf4j(topic = "mqtt")
public class MQTTDownAdd extends IoTDownAdapter<MQTTDownRequest>
    implements MQTTDownMessageProcessor {

  private String CUSTOM_FIELD = "customField";

  @Resource(name = "ioTDeviceActionAfterService")
  private IoTDeviceLifeCycle ioTDeviceLifeCycle;

  @Resource private SupportMapAreasMapper supportMapAreasMapper;
  @Resource private IoTDeviceMapper ioTDeviceMapper;
  @Autowired private IoTProductDeviceService iotProductDeviceService;

  @Override
  public R<?> process(MQTTDownRequest downRequest) {
    /** 褰撶紪瑙ｇ爜璇锋眰缁撴灉涓虹┖ 鎴栬€?缂栬В鐮佽姹傜粨鏋滀笉涓虹┖涓旂姸鎬佺爜绛変簬0鏃讹紝娣诲姞璁惧鍒版湰鍦?*/
    log.info(
        "娣诲姞mqtt璁惧,deviceId={},productKey={}",
        downRequest.getDeviceId(),
        downRequest.getProductKey());
    R preR =
        beforeDownAction(downRequest.getIoTProduct(), downRequest.getDownCommonData(), downRequest);
    if (Objects.nonNull(preR)) {
      return preR;
    }
    IoTDevice ioTDevice =
        IoTDevice.builder()
            .productKey(downRequest.getProductKey())
            .deviceId(downRequest.getDeviceId())
            .build();
    int size = ioTDeviceMapper.selectCount(ioTDevice);
    if (size > 0) {
      // 璁惧宸茬粡瀛樺湪
      return R.error(
          ERROR_CODE.DEV_ADD_DEVICE_ID_EXIST.getCode(),
          ERROR_CODE.DEV_ADD_DEVICE_ID_EXIST.getName());
    }
    // 鎿嶄綔鏁版嵁搴?    R<?> rs = saveIoTDevice(downRequest);
    return rs;
  }

  private R<?> saveIoTDevice(MQTTDownRequest downRequest) {
    IoTDevice ioTDevice =
        IoTDevice.builder()
            .deviceId(downRequest.getDeviceId())
            .createTime(System.currentTimeMillis() / 1000)
            .deviceName(downRequest.getDownCommonData().getDeviceName())
            .state(DeviceStatus.offline.getCode())
            .iotId(downRequest.getProductKey()+downRequest.getDeviceId())
            .application(downRequest.getApplicationId())
            .creatorId(downRequest.getAppUnionId())
            .productName(downRequest.getIoTProduct().getName())
            .detail(downRequest.getDetail())
            .gwProductKey(downRequest.getGwProductKey())
            .extDeviceId(downRequest.getGwDeviceId())
            .productKey(downRequest.getProductKey())
            .build();

    if (StrUtil.isNotBlank(downRequest.getDownCommonData().getExtDeviceId())) {
      ioTDevice.setExtDeviceId(downRequest.getDownCommonData().getExtDeviceId());
    }

    if (StrUtil.isNotBlank(downRequest.getDownCommonData().getLatitude())
        && StrUtil.isNotBlank(downRequest.getDownCommonData().getLongitude())) {
      ioTDevice.setCoordinate(
          StrUtil.join(
              ",",
              downRequest.getDownCommonData().getLongitude(),
              downRequest.getDownCommonData().getLatitude()));

      SupportMapAreas supportMapAreas =
          supportMapAreasMapper.selectMapAreas(
              downRequest.getDownCommonData().getLongitude(),
              downRequest.getDownCommonData().getLatitude());
      if (supportMapAreas == null) {
        log.info(
            "鏌ヨ鍖哄煙id涓虹┖,lot={},lat={}",
            downRequest.getDownCommonData().getLongitude(),
            downRequest.getDownCommonData().getLatitude());
      } else {
        ioTDevice.setAreasId(supportMapAreas.getId());
      }
    }
    Map<String, Object> config = new HashMap<>();
    finalDown_Add(config, downRequest.getIoTProduct(), downRequest, downRequest.getData());
    ioTDevice.setConfiguration(JSONUtil.toJsonStr(config));
    int success = ioTDeviceMapper.insertUseGeneratedKeys(ioTDevice);
    if (success > 0) {
      // 鎺ㄩ€佽澶囧垱寤烘秷鎭?      ioTDeviceLifeCycle.create(
          downRequest.getProductKey(), downRequest.getDeviceId(), downRequest);
      // 缁勪欢杩斿洖瀛楁
      Map<String, Object> result = new HashMap<>();
      result.put("iotId", ioTDevice.getIotId());
      result.put("areasId", ioTDevice.getAreasId() == null ? "" : ioTDevice.getAreasId());
      if (StrUtil.isNotBlank(downRequest.getIoTProduct().getMetadata())) {
        result.put("metadata", JSONUtil.parseObj(downRequest.getIoTProduct().getMetadata()));
      }
      result.put("productKey", downRequest.getProductKey());
      result.put("deviceNode", downRequest.getIoTProduct().getDeviceNode());
      return R.ok(result);
    } else {
      return R.error("璁惧澧炲姞澶辫触");
    }
  }



  @Override
  public boolean supports(MQTTDownRequest request) {
    if (!DownCmd.DEV_ADD.equals(request.getCmd())) {
      return false;
    }
    return true;
  }

  @Override
  public String getName() {
    return "";
  }

  @Override
  public int getOrder() {
    return 0;
  }
}

