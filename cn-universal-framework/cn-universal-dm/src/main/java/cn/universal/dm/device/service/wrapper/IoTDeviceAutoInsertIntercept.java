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

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.constant.IoTConstant.ERROR_CODE;
import cn.universal.common.domain.R;
import cn.universal.core.message.DownRequest;
import cn.universal.persistence.base.IoTDownWrapper;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.mapper.IoTDeviceMapper;
import cn.universal.persistence.mapper.SupportMapAreasMapper;
import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** 璁惧鑷姩娉ㄥ唽 */
@Service("ioTDeviceAutoInsertIntercept")
@Slf4j
public class IoTDeviceAutoInsertIntercept implements IoTDownWrapper {

  @Resource private IoTDeviceMapper ioTDeviceMapper;
  @Resource private SupportMapAreasMapper supportMapAreasMapper;

  @Value("${iot.register.auto.unionId:auto_register}")
  private String autoRegister;

  @Value("${iot.register.auto.latitude:31.081598}")
  private String latitude;

  @Value("${iot.register.auto.longitude:81.314141}")
  private String longitude;

  @Override
  public R beforeDownAction(IoTProduct product, Object data, DownRequest downRequest) {
    // 浜у搧涓虹┖鎴栬€呮病鏈夊紑鍚嚜鍔ㄦ敞鍐岀洿鎺ョ暐杩?    if (ObjectUtil.isEmpty(product)
        || (JSONUtil.isTypeJSON(product.getConfiguration())
            && !JSONUtil.parseObj(product.getConfiguration())
                .getBool(IoTConstant.ALLOW_INSERT, false))) {
      return null;
    }
    R r = null;
    switch (downRequest.getCmd()) {
      case DEV_ADD:
        r = updateIoTDevice(product, downRequest, data);
        break;
      case DEV_DEL:
        //        r = devRestore(downRequest, data);
        break;
    }
    return r;
  }

  // 鎭㈠璁惧鎷ユ湁鑰?  private R devRestore(DownRequest downRequest, Object data) {
    IoTDevice ioTDevice =
        IoTDevice.builder()
            .productKey(downRequest.getProductKey())
            .deviceId(downRequest.getDeviceId())
            .build();
    // 璁块棶鏁版嵁搴撹幏鍙栬澶囦俊鎭?    IoTDevice dev = ioTDeviceMapper.selectOne(ioTDevice);
    ioTDevice.setId(dev.getId());
    ioTDevice.setDeviceName(downRequest.getDeviceId());
    ioTDevice.setCreatorId(autoRegister);
    ioTDevice.setCoordinate(StrUtil.join(",", longitude, latitude));
    ioTDevice.setApplication("");
    int row = ioTDeviceMapper.updateDevInstance(ioTDevice);
    if (row == 0) {
      return R.error(ERROR_CODE.DEV_DEL_ERROR.getCode(), ERROR_CODE.DEV_DEL_ERROR.getName());
    }
    return R.ok("鍒犻櫎鎴愬姛");
  }

  // 鏇存柊璁惧鎷ユ湁鑰?  private R updateIoTDevice(IoTProduct product, DownRequest downRequest, Object data) {
    JSONObject object = JSONUtil.parseObj(data);
    IoTDevice ioTDevice =
        IoTDevice.builder()
            .productKey(downRequest.getProductKey())
            .creatorId(autoRegister)
            .deviceId(downRequest.getDeviceId())
            .build();
    // 璁块棶鏁版嵁搴撹幏鍙栬澶囦俊鎭?    IoTDevice dev = ioTDeviceMapper.selectOne(ioTDevice);
    if (ObjectUtil.isEmpty(dev)) {
      return null;
    }
    // 淇敼璁惧淇℃伅
    ioTDevice.setId(dev.getId());
    ioTDevice.setCreatorId(downRequest.getAppUnionId());
    ioTDevice.setCreateTime(System.currentTimeMillis() / 1000);
    ioTDevice.setDeviceName(object.getStr("deviceName"));
    ioTDevice.setApplication(downRequest.getApplicationId());
    ioTDevice.setDetail(downRequest.getDetail());
    ioTDevice.setExtDeviceId(object.getStr("extDeviceId"));
    if (StrUtil.isNotBlank(object.getStr("latitude"))
        && StrUtil.isNotBlank(object.getStr("longitude"))) {
      String latitude = object.getStr("latitude");
      String longitude = object.getStr("longitude");
      ioTDevice.setCoordinate(StrUtil.join(",", longitude, latitude));
    }
    int row = ioTDeviceMapper.updateDevInstance(ioTDevice);
    // 缁勪欢杩斿洖瀛楁
    if (row <= 0) {
      return R.error(ERROR_CODE.DEV_ADD_ERROR.getCode(), ERROR_CODE.DEV_ADD_ERROR.getName());
    }
    Map<String, Object> result = new HashMap<>();
    result.put("iotId", dev.getIotId());
    result.put("areasId", ioTDevice.getAreasId() == null ? "" : ioTDevice.getAreasId());
    if (StrUtil.isNotBlank(product.getMetadata())) {
      result.put("metadata", JSONUtil.parseObj(product.getMetadata()));
    }
    result.put("productKey", downRequest.getProductKey());
    result.put("deviceNode", product.getDeviceNode());
    return R.ok(result);
  }
}

