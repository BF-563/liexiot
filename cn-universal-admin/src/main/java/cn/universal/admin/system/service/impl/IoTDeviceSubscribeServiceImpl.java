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

package cn.universal.admin.system.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.universal.admin.common.service.BaseServiceImpl;
import cn.universal.admin.system.service.IoTDeviceSubscribeService;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.constant.IoTConstant.DeviceSubscribe;
import cn.universal.common.domain.R;
import cn.universal.common.exception.IoTErrorCode;
import cn.universal.dm.device.service.impl.IoTCacheRemoveService;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.IoTDeviceSubscribe;
import cn.universal.persistence.mapper.IoTDeviceMapper;
import cn.universal.persistence.mapper.IoTDeviceSubscribeMapper;
import cn.universal.security.utils.SecurityUtils;
import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;

/**
 * subscribe @Author ruoyi
 *
 * @since 2023-01-06
 */
@Service
public class IoTDeviceSubscribeServiceImpl extends BaseServiceImpl
    implements IoTDeviceSubscribeService {

  @Resource private IoTDeviceSubscribeMapper ioTDeviceSubscribeMapper;

  @Resource private IoTDeviceMapper ioTDeviceMapper;

  @Resource private IoTCacheRemoveService iotCacheRemoveService;

  @Override
  public List<IoTDeviceSubscribe> selectDevSubscribeList(IoTDeviceSubscribe sub) {
    List<IoTDeviceSubscribe> subscribes = ioTDeviceSubscribeMapper.selectSubscribesBO(sub);
    subscribes.forEach(
        (item) -> {
          if (StrUtil.isNotBlank(item.getUrl()) && StrUtil.isNotBlank(item.getTopic())) {
            item.setUrl(item.getUrl() + "," + item.getTopic());
          } else if (StrUtil.isNotBlank(item.getUrl())) {
            item.setUrl(item.getUrl());
          } else if (StrUtil.isNotBlank(item.getTopic())) {
            item.setUrl(item.getTopic());
          }
        });
    return subscribes;
  }

  @Override
  public IoTDeviceSubscribe selectDevInstanceById(String id) {
    return ioTDeviceSubscribeMapper.selectByPrimaryKey(id);
  }

  @Override
  public R updateDevSubscribe(IoTDeviceSubscribe sub) {
    int update = ioTDeviceSubscribeMapper.updateByPrimaryKey(sub);
    if (update >= 1) {
      return R.ok();
    }
    return R.error("鏇存柊澶辫触");
  }

  @Override
  public R insertDevSubscribe(IoTDeviceSubscribe sub) {
    IoTDeviceSubscribe build =
        IoTDeviceSubscribe.builder()
            .subType(DeviceSubscribe.DEVICE.name())
            .iotId(sub.getIotId())
            .productKey(sub.getProductKey())
            .build();
    int i = ioTDeviceSubscribeMapper.selectCount(build);
    if (i > IoTConstant.MAX_DEV_MSG_SUBSCRIBE_NUM) {
      return R.error(
          IoTErrorCode.DEV_SUBSCRIBE_REPEAT_ERROR.getCode(),
          IoTErrorCode.DEV_SUBSCRIBE_REPEAT_ERROR.getName());
    }
    IoTDevice ioTDevice =
        ioTDeviceMapper.selectOne(IoTDevice.builder().iotId(sub.getIotId()).build());
    if (ioTDevice != null) {
      sub.setDeviceId(ioTDevice.getDeviceId());
    }
    sub.setCreater(SecurityUtils.getUnionId());
    sub.setInstance("0");

    sub.setCreateDate(new Date());
    sub.setEnabled(true);
    int insert = ioTDeviceSubscribeMapper.insert(sub);
    if (insert >= 1) {
      iotCacheRemoveService.removeIotDeviceSubscribeCache();
      return R.ok();
    }
    return R.error("娣诲姞澶辫触");
  }

  @Override
  public R deleteDevSubscribe(String productKey, String iotId, Long[] ids) {
    IoTDevice ioTDevice =
        ioTDeviceMapper.selectOne(IoTDevice.builder().iotId(iotId).productKey(productKey).build());
    if (Objects.isNull(ioTDevice)) {
      return R.error("鍒犻櫎澶辫触,璁惧涓嶅瓨鍦?);
    }
    if (!SecurityUtils.getUnionId().equals(ioTDevice.getCreatorId())) {
      return R.error("鏉冮檺涓嶈冻");
    }
    StringBuffer str = new StringBuffer();
    for (int i = 0; i < ids.length; i++) {
      str.append(ids[i]);
      if ((i + 1) < ids.length) {
        str.append(",");
      }
    }
    int delete = ioTDeviceSubscribeMapper.deleteByIds(str.toString());
    if (delete >= 1) {
      iotCacheRemoveService.removeIotDeviceSubscribeCache();
      return R.ok();
    }
    return R.error("鍒犻櫎澶辫触");
  }
}

