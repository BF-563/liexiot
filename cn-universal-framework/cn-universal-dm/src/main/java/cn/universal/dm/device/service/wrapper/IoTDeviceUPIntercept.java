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

package cn.universal.dm.device.service.wrapper;

import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.constant.IoTConstant.MessageType;
import cn.universal.dm.device.constant.DeviceManagerConstant;
import cn.universal.persistence.base.BaseUPRequest;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.SupportMapAreas;
import cn.universal.persistence.mapper.IoTDeviceMapper;
import cn.universal.persistence.mapper.SupportMapAreasMapper;
import jakarta.annotation.Resource;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

/**
 * 璁惧涓婅娑堟伅鍗曠嫭澶勭悊
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2023/9/21
 */
@Service("ioTDeviceUPIntercept")
@Slf4j
public class IoTDeviceUPIntercept {

  @Resource private IoTDeviceMapper ioTDeviceMapper;
  @Resource private SupportMapAreasMapper supportMapAreasMapper;

  @Async
  public void messageProcess(BaseUPRequest upRequest) {
    if (upRequest == null || upRequest.getMessageType() == null) {
      return;
    }
    MessageType messageType = upRequest.getMessageType();
    switch (messageType) {
      case PROPERTIES:
        properties(upRequest);
        break;
      case EVENT:
        event(upRequest);
        break;
      default:
        break;
    }
  }

  private void event(BaseUPRequest baseUPRequest) {
    try {
    } catch (Exception e) {
      log.error("device UP messageProcess [event] error={}", ExceptionUtil.getRootCauseMessage(e));
    }
  }

  private void properties(BaseUPRequest baseUPRequest) {
    Map<String, Object> properties = baseUPRequest.getProperties();
    if (MapUtil.isEmpty(properties)) {
      return;
    }
    try {
      propertiesGeoPoint(baseUPRequest, properties);
      propertiesICCID(baseUPRequest, properties);
    } catch (Exception e) {
      log.error(
          "device UP messageProcess [properties] error={}", ExceptionUtil.getRootCauseMessage(e));
    }
  }

  /** 澶勭悊瀹氫綅璁惧缁忕含搴?*/
  private void propertiesGeoPoint(BaseUPRequest baseUPRequest, Map<String, Object> properties) {
    JSONObject cfg = baseUPRequest.getIoTDeviceDTO().getProductConfig();
    if (cfg != null
        && cfg.containsKey(IoTConstant.IS_GPS_PRODUCT)
        && cfg.getBool(IoTConstant.IS_GPS_PRODUCT)
        && properties.containsKey(DeviceManagerConstant.COORDINATES)) {
      String geoPoint = (String) properties.get(DeviceManagerConstant.COORDINATES);
      log.info("澶勭悊瀹氫綅绫荤粡绾害鏁版嵁澶勭悊锛宒eviceId={},coordinate={}", baseUPRequest.getDeviceId(), geoPoint);
      if (StrUtil.isNotBlank(geoPoint)) {
        IoTDevice ioTDevice = new IoTDevice();
        ioTDevice.setIotId(baseUPRequest.getIotId());
        ioTDevice.setCoordinate(geoPoint);
        String[] coors = geoPoint.split(",");
        SupportMapAreas supportMapAreas = supportMapAreasMapper.selectMapAreas(coors[0], coors[1]);
        if (supportMapAreas == null) {
          log.info("鏌ヨ鍖哄煙id涓虹┖,longitude={},latitude={}", coors[0], coors[1]);
        } else {
          ioTDevice.setAreasId(supportMapAreas.getId());
        }
        Example example = new Example(IoTDevice.class);
        example.createCriteria().andEqualTo("iotId", baseUPRequest.getIotId());
        ioTDeviceMapper.updateByExampleSelective(ioTDevice, example);
      }
    }
  }

  /** 淇濆瓨璁惧瑙ｆ瀽鍑烘潵鐨刬ccid鍒拌澶囪〃 */
  private void propertiesICCID(BaseUPRequest baseUPRequest, Map<String, Object> properties) {
    if (properties.containsKey("iccid") || properties.containsKey("ICCID")) {
      String iccid = (String) properties.get("iccid");
      if (StrUtil.isBlank(iccid)) {
        iccid = (String) properties.get("ICCID");
      }
      if (StrUtil.isBlank(iccid)) {
        return;
      }
      Example example = new Example(IoTDevice.class);
      example.createCriteria().andEqualTo("iotId", baseUPRequest.getIotId());
      IoTDevice ioTDevice = ioTDeviceMapper.selectOneByExample(example);
      JSONObject object = new JSONObject();
      if (StrUtil.isNotBlank(ioTDevice.getConfiguration())) {
        object = JSONUtil.parseObj(ioTDevice.getConfiguration());
      }
      object.set("iccid", iccid);
      ioTDevice.setConfiguration(JSONUtil.toJsonStr(object));
      ioTDeviceMapper.updateDevInstance(ioTDevice);
    }
  }
}

