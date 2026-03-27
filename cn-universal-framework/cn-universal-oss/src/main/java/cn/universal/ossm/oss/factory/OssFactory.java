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

package cn.universal.ossm.oss.factory;

import cn.hutool.core.lang.Assert;
import cn.universal.common.utils.SpringUtils;
import cn.universal.ossm.oss.enumd.CloudServiceEnumd;
import cn.universal.ossm.oss.service.ICloudStorageService;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** 鏂囦欢涓婁紶Factory @Author Lion Li */
public class OssFactory {
//
//    private static ISysConfigService sysConfigService;
//
//    static {
//      OssFactory.sysConfigService = SpringUtils.getBean(ISysConfigService.class);
//    }

  private static final Map<String, ICloudStorageService> SERVICES = new ConcurrentHashMap<>();

  public static ICloudStorageService instance() {
//        String type = sysConfigService.selectConfigByKey(CloudConstant.CLOUD_STORAGE_CONFIG_KEY);
    return instance("qiniu");
  }

  public static ICloudStorageService instance(String type) {
    ICloudStorageService service = SERVICES.get(type);
    if (service == null) {
      service = (ICloudStorageService) SpringUtils.getBean(CloudServiceEnumd.getServiceClass(type));
    }
    return service;
  }

  public static void register(String type, ICloudStorageService iCloudStorageService) {
    Assert.notNull(type, "type can't be null");
    SERVICES.put(type, iCloudStorageService);
  }
}

