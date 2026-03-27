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

package cn.universal.ossm.oss.enumd;

import cn.universal.ossm.oss.service.impl.AliyunCloudStorageServiceImpl;
import cn.universal.ossm.oss.service.impl.QiniuCloudStorageServiceImpl;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** 浜戝瓨鍌ㄦ湇鍔″晢鏋氫妇 @Author Lion Li */
@Getter
@AllArgsConstructor
public enum CloudServiceEnumd {

  /** 涓冪墰浜?*/
  QINIU("qiniu", QiniuCloudStorageServiceImpl.class),

  /** 闃块噷浜?*/
  ALIYUN("aliyun", AliyunCloudStorageServiceImpl.class);

  /** 鑵捐浜?*/
  //  QCLOUD("qcloud", QcloudCloudStorageServiceImpl.class),

  /** minio */
  //  MINIO("minio", MinioCloudStorageServiceImpl.class);

  private final String value;

  private final Class<?> serviceClass;

  public static Class<?> getServiceClass(String value) {
    for (CloudServiceEnumd clazz : values()) {
      if (clazz.getValue().equals(value)) {
        return clazz.getServiceClass();
      }
    }
    return null;
  }
}

