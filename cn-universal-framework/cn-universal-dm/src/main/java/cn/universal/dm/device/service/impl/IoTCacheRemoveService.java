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

import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Component;

/**
 * 缂撳瓨鎿嶄綔绫? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/8/12 16:10
 */
@Component
@Slf4j
public class IoTCacheRemoveService {

  @CacheEvict(
      cacheNames = {
        "iot_dev_instance_bo",
        "iot_dev_metadata_bo",
        "iot_dev_shadow_bo",
        "iot_dev_action",
        "selectDevCount"
      },
      allEntries = true)
  public void removeDevInstanceBOCache() {}

  @CacheEvict(
      cacheNames = {
        "iot_dev_metadata_bo",
        "iot_dev_shadow_bo",
        "iot_dev_action",
        "iot_dev_product_list",
        "selectDevProductV4List",
        "selectDevCount"
      },
      allEntries = true)
  public void removeProductCache() {}

  @CacheEvict(
      cacheNames = {"iot_protocol_def", "selectProtocolDefNoScript"},
      allEntries = true)
  public void removeDevProtocolCache() {}

  @CacheEvict(
      cacheNames = {"iot_dev_subscribe"},
      allEntries = true)
  public void removeIotDeviceSubscribeCache() {}
}

