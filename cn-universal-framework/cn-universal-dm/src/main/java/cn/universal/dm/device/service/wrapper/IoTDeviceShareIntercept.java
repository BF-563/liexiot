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

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant.MessageType;
import cn.universal.common.domain.R;
import cn.universal.common.exception.IoTErrorCode;
import cn.universal.core.message.DownRequest;
import cn.universal.dm.device.service.impl.IoTDeviceSubscribeService;
import cn.universal.persistence.base.IoTDownWrapper;
import cn.universal.persistence.dto.IoTDeviceSubscribeBO;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.IoTUserApplication;
import cn.universal.persistence.entity.SupportMapAreas;
import cn.universal.persistence.mapper.IoTDeviceMapper;
import cn.universal.persistence.mapper.IoTUserApplicationMapper;
import cn.universal.persistence.mapper.SupportMapAreasMapper;
import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/** 璁惧鍒嗕韩锛屽疄闄呬笂鏄粦瀹氫簡璁㈤槄 */
@Service("ioTDeviceShareIntercept")
@Slf4j
public class IoTDeviceShareIntercept implements IoTDownWrapper {

  @Resource private IoTDeviceSubscribeService iotDeviceSubscribeService;

  @Resource private IoTUserApplicationMapper iotUserApplicationMapper;

  @Resource private IoTDeviceMapper ioTDeviceMapper;

  @Resource private SupportMapAreasMapper supportMapAreasMapper;

  @Override
  public R beforeDownAction(IoTProduct product, Object data, DownRequest downRequest) {
    // 闈炶澶囧垎浜紝鐩存帴杩斿洖
    if (!downRequest.isDeviceReuse()) {
      return null;
    }
    IoTDevice ioTDevice =
        ioTDeviceMapper.selectOne(
            IoTDevice.builder()
                .productKey(downRequest.getProductKey())
                .deviceId(downRequest.getDeviceId())
                .build());
    switch (downRequest.getCmd()) {
      case DEV_ADD:
        if (Objects.isNull(ioTDevice)) {
          return R.error(
              IoTErrorCode.DEV_MASTER_NOT_EXIST_ERROR.getCode(),
              IoTErrorCode.DEV_MASTER_NOT_EXIST_ERROR.getName());
        }
        IoTUserApplication applicationAdd =
            iotUserApplicationMapper.selectIotUserApplicationById(downRequest.getApplicationId());
        if (applicationAdd == null
            || (StrUtil.isBlank(applicationAdd.getNotifyUrl())
                && StrUtil.isBlank(applicationAdd.getUpTopic()))) {
          return R.error(IoTErrorCode.DATA_CAN_NOT_NULL.getCode(), "娣诲姞澶辫触");
        }
        // 娣诲姞璁㈤槄
        R rAdd =
            iotDeviceSubscribeService.doSubscribe(
                ioTDevice.getIotId(),
                downRequest.getProductKey(),
                applicationAdd.getUnionId(),
                applicationAdd.getAppUniqueId(),
                IoTDeviceSubscribeBO.builder()
                    .msgType(MessageType.ALL.name())
                    .url(applicationAdd.getNotifyUrl())
                    .build());
        if (!R.SUCCESS.equals(rAdd.getCode())) {
          return rAdd;
        }
        // 缁勪欢杩斿洖瀛楁
        Map<String, Object> resultAdd = new HashMap<>();
        resultAdd.put("iotId", ioTDevice.getIotId());
        resultAdd.put("areasId", ioTDevice.getAreasId() == null ? "" : ioTDevice.getAreasId());
        if (StrUtil.isNotBlank(product.getMetadata())) {
          resultAdd.put("metadata", JSONUtil.parseObj(product.getMetadata()));
        }
        resultAdd.put("productKey", downRequest.getProductKey());
        resultAdd.put("deviceNode", product.getDeviceNode());
        return R.ok(resultAdd);
      case DEV_DEL:
        if (Objects.isNull(ioTDevice)) {
          return R.ok();
        }
        // 鍒犻櫎璁㈤槄
        IoTUserApplication applicationDel =
            iotUserApplicationMapper.selectIotUserApplicationById(downRequest.getApplicationId());
        if (applicationDel == null) {
          return R.error(IoTErrorCode.DATA_CAN_NOT_NULL.getCode(), "鎿嶄綔澶辫触");
        }
        R rDel =
            iotDeviceSubscribeService.deleteSubscribe(
                ioTDevice.getIotId(), applicationDel.getUnionId(), applicationDel.getAppUniqueId());
        if (!R.SUCCESS.equals(rDel.getCode())) {
          return rDel;
        }
        return R.ok();
      case DEV_UPDATE:
        if (Objects.isNull(ioTDevice)) {
          return R.error(IoTErrorCode.DEV_MASTER_NOT_EXIST_ERROR.getCode(), "涓昏澶囦笉瀛樺湪");
        }
        JSONObject location = JSONUtil.parseObj(data);
        SupportMapAreas supportMapAreas =
            supportMapAreasMapper.selectMapAreas(
                location.getStr("longitude"), location.getStr("latitude"));
        if (supportMapAreas == null) {
          log.info(
              "鏌ヨ鍖哄煙id涓虹┖,lot={},lat={}", location.getStr("longitude"), location.getStr("latitude"));
        } else {
          ioTDevice.setAreasId(supportMapAreas.getId());
        }
        // 缁勪欢杩斿洖瀛楁
        Map<String, Object> resultUp = new HashMap<>();
        resultUp.put("deviceId", ioTDevice.getDeviceId());
        resultUp.put("areasId", ioTDevice.getAreasId() == null ? "" : ioTDevice.getAreasId());
        return R.ok(resultUp);
      case DEV_FUNCTION:
        if (Objects.isNull(ioTDevice)) {
          return R.error(IoTErrorCode.DEV_MASTER_NOT_EXIST_ERROR.getCode(), "涓昏澶囦笉瀛樺湪");
        }
        // 鏉冮檺鍒ゆ柇
        IoTUserApplication applicationFun =
            iotUserApplicationMapper.selectIotUserApplicationById(downRequest.getApplicationId());
        if (applicationFun == null) {
          return R.error(IoTErrorCode.DATA_CAN_NOT_NULL.getCode(), "鎿嶄綔澶辫触");
        }
        if (StrUtil.isNotBlank(applicationFun.getScope())) {
          JSONObject scope = JSONUtil.parseObj(applicationFun.getScope());
          if (StrUtil.isNotBlank(scope.getStr("functionDown"))) {
            return null;
          }
        }
        return R.error("鏉冮檺涓嶈冻");
      default:
        log.debug("澶嶇敤璁惧澶勭悊涓嬭鏈尮閰嶅埌鏂规硶");
        return R.error("鎿嶄綔澶辫触");
    }
  }
}

