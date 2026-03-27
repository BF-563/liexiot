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

package cn.universal.dm.device.service.action;

import cn.universal.dm.device.service.impl.IoTCacheRemoveService;
import cn.universal.dm.device.service.impl.IoTProductDeviceService;
import cn.universal.persistence.base.IoTProductAction;
import cn.universal.persistence.entity.IoTProduct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

/**
 * 浜у搧鐢熷懡鍛ㄦ湡锛岀敤浜庣粺涓€澶勭悊
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2023/6/8
 */
@Service("ioTProductActionService")
@Slf4j
public class IoTProductActionService implements IoTProductAction {

  @Resource private IoTProductDeviceService iotProductDeviceService;

  @Resource private IoTCacheRemoveService iotCacheRemoveService;

  @Override
  @CacheEvict(
      cacheNames = {
        "iot_dev_instance_bo",
        "iot_dev_metadata_bo",
        "iot_dev_shadow_bo",
        "iot_dev_action",
        "selectDevCount",
        "iot_dev_product_list",
        "selectDevProductV4List",
        "iot_product_device"
      },
      allEntries = true)
  public void create(String productKey, String unionId) {
    // TODO 浜у搧鍒涘缓锛屾竻闄ゅ垪琛ㄧ紦瀛?    log.info("浜у搧鍒涘缓,productKey={},鍒涘缓鐢ㄦ埛={}", productKey, unionId);
    iotCacheRemoveService.removeProductCache();
  }

  @Override
  @CacheEvict(
      cacheNames = {
        "iot_dev_instance_bo",
        "iot_dev_metadata_bo",
        "iot_dev_shadow_bo",
        "iot_dev_action",
        "selectDevCount",
        "iot_dev_product_list",
        "selectDevProductV4List",
        "iot_product_device"
      },
      allEntries = true)
  public void update(IoTProduct product) {}

  @Override
  @CacheEvict(
      cacheNames = {
        "iot_dev_instance_bo",
        "iot_dev_metadata_bo",
        "iot_dev_shadow_bo",
        "iot_dev_action",
        "selectDevCount",
        "iot_dev_product_list",
        "selectDevProductV4List",
        "iot_product_device"
      },
      allEntries = true)
  public void delete(String productKey) {}

  @Override
  public void enable(String productKey) {}

  @Override
  public void disable(String productKey) {}

  @Override
  public void publish(String productKey) {}

  @Override
  @CacheEvict(
      cacheNames = {
        "iot_dev_instance_bo",
        "iot_dev_metadata_bo",
        "iot_dev_shadow_bo",
        "iot_dev_action",
        "selectDevCount",
        "iot_dev_product_list",
        "selectDevProductV4List",
        "iot_product_device"
      },
      allEntries = true)
  public void metadataCreate(String productKey) {}

  @Override
  public void metadataUpdate(String productKey) {}

  @Override
  @CacheEvict(
      cacheNames = {
        "iot_dev_instance_bo",
        "iot_dev_metadata_bo",
        "iot_dev_shadow_bo",
        "iot_dev_action",
        "selectDevCount",
        "iot_dev_product_list",
        "selectDevProductV4List",
        "iot_product_device"
      },
      allEntries = true)
  public void metadataDelete(String productKey) {}
}

