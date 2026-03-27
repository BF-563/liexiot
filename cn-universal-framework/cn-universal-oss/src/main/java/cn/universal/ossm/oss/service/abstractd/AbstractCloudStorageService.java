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

package cn.universal.ossm.oss.service.abstractd;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.universal.ossm.oss.entity.UploadResult;
import cn.universal.ossm.oss.service.ICloudStorageService;
import java.io.InputStream;
import java.util.Date;
import org.springframework.beans.factory.InitializingBean;

/** 浜戝瓨鍌?鏀寔涓冪墰銆侀樋閲屼簯銆佽吘璁簯銆乵inio) @Author Lion Li */
public abstract class AbstractCloudStorageService
    implements ICloudStorageService, InitializingBean {

  @Override
  public abstract void createBucket();

  @Override
  public abstract String getServiceType();

  @Override
  public String getPath(String prefix, String suffix) {
    // 鐢熸垚uuid
    String uuid = IdUtil.fastSimpleUUID();
    // 鏂囦欢璺緞
    String path = DateUtil.format(new Date(), "yyyyMMdd") + "/" + uuid;
    if (StrUtil.isNotBlank(prefix)) {
      path = prefix + "/" + path;
    }
    return path + suffix;
  }

  @Override
  public abstract UploadResult upload(byte[] data, String path, String contentType);

  @Override
  public abstract void delete(String path);

  @Override
  public UploadResult upload(InputStream inputStream, String path, String contentType) {
    byte[] data = IoUtil.readBytes(inputStream);
    return this.upload(data, path, contentType);
  }

  @Override
  public abstract UploadResult uploadSuffix(byte[] data, String suffix, String contentType);

  @Override
  public abstract UploadResult uploadSuffix(
      InputStream inputStream, String suffix, String contentType);

  @Override
  public abstract void afterPropertiesSet() throws Exception;

  @Override
  public abstract String getEndpointLink();
}

