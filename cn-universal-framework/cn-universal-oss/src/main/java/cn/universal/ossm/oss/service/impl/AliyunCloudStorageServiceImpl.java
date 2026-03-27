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

package cn.universal.ossm.oss.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.universal.ossm.oss.entity.UploadResult;
import cn.universal.ossm.oss.enumd.CloudServiceEnumd;
import cn.universal.ossm.oss.exception.OssException;
import cn.universal.ossm.oss.factory.OssFactory;
import cn.universal.ossm.oss.properties.CloudStorageProperties;
import cn.universal.ossm.oss.service.abstractd.AbstractCloudStorageService;
import com.aliyun.oss.ClientConfiguration;
import com.aliyun.oss.OSSClient;
import com.aliyun.oss.common.auth.DefaultCredentialProvider;
import com.aliyun.oss.model.CannedAccessControlList;
import com.aliyun.oss.model.CreateBucketRequest;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectRequest;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

/** 闃块噷浜戝瓨鍌?@Author Lion Li */
@Lazy
@Service
public class AliyunCloudStorageServiceImpl extends AbstractCloudStorageService
    implements InitializingBean {

  private final OSSClient client;
  private final CloudStorageProperties.AliyunProperties properties;

  @Autowired
  public AliyunCloudStorageServiceImpl(CloudStorageProperties properties) {
    this.properties = properties.getAliyun();
    try {
      ClientConfiguration configuration = new ClientConfiguration();
      DefaultCredentialProvider credentialProvider =
          new DefaultCredentialProvider(
              this.properties.getAccessKeyId(), this.properties.getAccessKeySecret());
      client = new OSSClient(this.properties.getEndpoint(), credentialProvider, configuration);
      createBucket();
    } catch (Exception e) {
      throw new IllegalArgumentException("闃块噷浜戝瓨鍌ㄩ厤缃敊璇? 璇锋鏌ョ郴缁熼厤缃?");
    }
  }

  @Override
  public void createBucket() {
    try {
      String bucketName = properties.getBucketName();
      if (client.doesBucketExist(bucketName)) {
        return;
      }
      CreateBucketRequest createBucketRequest = new CreateBucketRequest(bucketName);
      createBucketRequest.setCannedACL(CannedAccessControlList.PublicRead);
      client.createBucket(createBucketRequest);
    } catch (Exception e) {
      throw new OssException("鍒涘缓Bucket澶辫触, 璇锋牳瀵归樋閲屼簯閰嶇疆淇℃伅");
    }
  }

  @Override
  public String getServiceType() {
    return CloudServiceEnumd.ALIYUN.getValue();
  }

  @Override
  public UploadResult upload(byte[] data, String path, String contentType) {
    return upload(new ByteArrayInputStream(data), path, contentType);
  }

  @Override
  public UploadResult upload(InputStream inputStream, String path, String contentType) {
    try {
      ObjectMetadata metadata = new ObjectMetadata();
      metadata.setContentType(contentType);
      client.putObject(
          new PutObjectRequest(properties.getBucketName(), path, inputStream, metadata));
    } catch (Exception e) {
      throw new OssException("涓婁紶鏂囦欢澶辫触锛岃妫€鏌ラ樋閲屼簯閰嶇疆淇℃伅");
    }
    return new UploadResult().setUrl(getEndpointLink() + "/" + path).setFilename(path);
  }

  @Override
  public void delete(String path) {
    path = path.replace(getEndpointLink() + "/", "");
    try {
      client.deleteObject(properties.getBucketName(), path);
    } catch (Exception e) {
      throw new OssException("涓婁紶鏂囦欢澶辫触锛岃妫€鏌ラ樋閲屼簯閰嶇疆淇℃伅");
    }
  }

  @Override
  public UploadResult uploadSuffix(byte[] data, String suffix, String contentType) {
    return upload(data, getPath(properties.getPrefix(), suffix), contentType);
  }

  @Override
  public UploadResult uploadSuffix(InputStream inputStream, String suffix, String contentType) {
    return upload(inputStream, getPath(properties.getPrefix(), suffix), contentType);
  }

  @Override
  public void afterPropertiesSet() throws Exception {
    OssFactory.register(getServiceType(), this);
  }

  @Override
  public String getEndpointLink() {
    String endpoint = properties.getEndpoint();
    StringBuilder sb = new StringBuilder(endpoint);
    if (StrUtil.containsAnyIgnoreCase(endpoint, "http://")) {
      sb.insert(7, properties.getBucketName() + ".");
    } else if (StrUtil.containsAnyIgnoreCase(endpoint, "https://")) {
      sb.insert(8, properties.getBucketName() + ".");
    } else {
      throw new OssException("Endpoint閰嶇疆閿欒");
    }
    return sb.toString();
  }
}

