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

package cn.universal.dm.device.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.constant.IoTConstant.DeviceSubscribe;
import cn.universal.common.constant.IoTConstant.MessageType;
import cn.universal.common.domain.R;
import cn.universal.common.exception.IoTErrorCode;
import cn.universal.persistence.dto.IoTDeviceSubscribeBO;
import cn.universal.persistence.entity.IoTDeviceSubscribe;
import cn.universal.persistence.mapper.IoTDeviceSubscribeMapper;
import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

/**
 * 璁惧娑堟伅璁㈤槄
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/8/12 16:10
 */
@Component
@Slf4j
public class IoTDeviceSubscribeService {

  /** 璁㈤槄鎵€鏈?*/
  private final String MSG_TYPE_ALL = "ALL";

  @Resource private IoTDeviceSubscribeMapper ioTDeviceSubscribeMapper;

  @Resource private IoTCacheRemoveService iotCacheRemoveService;

  public R doSubscribe(
      String iotId,
      String productKey,
      String creater,
      String instance,
      IoTDeviceSubscribeBO ioTDeviceSubscribeBO) {
    IoTDeviceSubscribe build =
        IoTDeviceSubscribe.builder()
            .subType(DeviceSubscribe.DEVICE.name())
            .iotId(iotId)
            .productKey(productKey)
            .build();
    int i = ioTDeviceSubscribeMapper.selectCount(build);
    if (i > IoTConstant.MAX_DEV_MSG_SUBSCRIBE_NUM) {
      return R.error(
          IoTErrorCode.DEV_SUBSCRIBE_REPEAT_ERROR.getCode(),
          IoTErrorCode.DEV_SUBSCRIBE_REPEAT_ERROR.getName());
    }
    if (ioTDeviceSubscribeBO == null
        || (StrUtil.isBlank(ioTDeviceSubscribeBO.getUrl())
            && StrUtil.isBlank(ioTDeviceSubscribeBO.getTopic()))) {
      return R.error(IoTErrorCode.DATA_CAN_NOT_NULL.getCode(), "璁㈤槄url鍜宼opic瑕佹眰鑷冲皯鏈変竴涓?);
    }
    build.setUrl(ioTDeviceSubscribeBO.getUrl());
    build.setTopic(ioTDeviceSubscribeBO.getTopic());
    build.setCreater(creater);
    build.setInstance(StrUtil.isBlank(instance) ? "0" : instance);
    build.setCreateDate(new Date());
    build.setSubType(DeviceSubscribe.DEVICE.name());
    build.setEnabled(true);
    MessageType messageType = MessageType.find(ioTDeviceSubscribeBO.getMsgType());
    if (messageType == null) {
      build.setMsgType(MessageType.ALL.getValue());
    } else {
      build.setMsgType(messageType.getValue().toUpperCase());
    }
    ioTDeviceSubscribeMapper.insertSelective(build);
    iotCacheRemoveService.removeIotDeviceSubscribeCache();
    return R.ok("璁㈤槄鎴愬姛");
  }

  public R deleteSubscribe(String iotId, String creater, String instance) {
    IoTDeviceSubscribe build =
        IoTDeviceSubscribe.builder()
            .iotId(iotId)
            .creater(creater)
            .instance(StrUtil.isBlank(instance) ? "0" : instance)
            .build();
    ioTDeviceSubscribeMapper.delete(build);
    iotCacheRemoveService.removeIotDeviceSubscribeCache();
    return R.ok("鍒犻櫎鎴愬姛");
  }

  @Cacheable(
      cacheNames = "iot_dev_subscribe",
      unless = "#result == null",
      keyGenerator = "redisKeyGenerate")
  public List<IoTDeviceSubscribe> selectByProductKeyAndMsgType(
      String productkey, String iotId, MessageType messageType) {
    if (StrUtil.isBlank(productkey)) {
      log.error("productId or iotId can not be null");
      return null;
    }
    IoTDeviceSubscribe query =
        IoTDeviceSubscribe.builder().enabled(Boolean.TRUE).productKey(productkey).build();
    List<IoTDeviceSubscribe> ioTDeviceSubscribeList = ioTDeviceSubscribeMapper.select(query);
    List<IoTDeviceSubscribe> subscribes = new ArrayList<>();
    if (CollectionUtil.isNotEmpty(ioTDeviceSubscribeList)) {
      for (IoTDeviceSubscribe sub : ioTDeviceSubscribeList) {
        // 浜у搧绾у埆
        if (DeviceSubscribe.PRODUCT.name().equalsIgnoreCase(sub.getSubType())) {
          if (checkMsg(messageType, sub)) {
            subscribes.add(sub);
          }
        }
        // 璁惧绾у埆
        else if (DeviceSubscribe.DEVICE.name().equalsIgnoreCase(sub.getSubType())) {
          // 浠讳竴璁惧iotId涓虹┖,鐩存帴蹇界暐
          if (StrUtil.isBlank(iotId) || StrUtil.isBlank(sub.getIotId())) {
            log.warn("璁惧璁㈤槄涓虹┖锛岃烦杩? iotId={} subIotId={}", iotId, sub.getIotId());
            continue;
          }
          // 璁惧涓嶅尮閰嶇洿鎺ュ拷鐣?          if (!sub.getIotId().equalsIgnoreCase(iotId)) {
            continue;
          }
          if (checkMsg(messageType, sub)) {
            subscribes.add(sub);
          }
        }
      }
    }
    return subscribes;
  }

  private boolean checkMsg(MessageType messageType, IoTDeviceSubscribe sub) {
    if (MSG_TYPE_ALL.equalsIgnoreCase(sub.getMsgType())) {
      return true;
    }
    if (messageType.name().equalsIgnoreCase(sub.getMsgType())) {
      return true;
    }
    return false;
  }
}

