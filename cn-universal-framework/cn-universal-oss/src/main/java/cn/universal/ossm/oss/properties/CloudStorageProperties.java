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

package cn.universal.ossm.oss.properties;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/** OSS浜戝瓨鍌?閰嶇疆灞炴€?@Author Lion Li */
@Data
@Component
@ConfigurationProperties(prefix = "cloud-storage")
public class CloudStorageProperties {

  private Boolean previewListImage;

  private QiniuProperties qiniu;

  private AliyunProperties aliyun;

  private QcloudProperties qcloud;

  private MinioProperties minio;

  /** 闃块噷浜?閰嶇疆灞炴€?@Author Lion Li */
  @Data
  @NoArgsConstructor
  public static class AliyunProperties {

    /** 闃块噷浜戠粦瀹氱殑鍩熷悕 */
    private String endpoint;

    /** 闃块噷浜戣矾寰勫墠缂€ */
    private String prefix;

    /** 闃块噷浜慉ccessKeyId */
    private String accessKeyId;

    /** 闃块噷浜慉ccessKeySecret */
    private String accessKeySecret;

    /** 闃块噷浜態ucketName */
    private String bucketName;
  }

  /** Minio 閰嶇疆灞炴€?@Author Lion Li */
  @Data
  @NoArgsConstructor
  public static class MinioProperties {

    /** minio鍩熷悕 */
    private String endpoint;

    /** minio ACCESS_KEY */
    private String accessKey;

    /** minio SECRET_KEY */
    private String secretKey;

    /** minio 瀛樺偍绌洪棿鍚?*/
    private String bucketName;
  }

  /** 鑵捐浜慍OS 閰嶇疆灞炴€?@Author Lion Li */
  @Data
  @NoArgsConstructor
  public static class QcloudProperties {

    /** 鑵捐浜戠粦瀹氱殑鍩熷悕 */
    private String endpoint;

    /** 鑵捐浜戣矾寰勫墠缂€ */
    private String prefix;

    /** 鑵捐浜慡ecretId */
    private String secretId;

    /** 鑵捐浜慡ecretKey */
    private String secretKey;

    /** 鑵捐浜態ucketName */
    private String bucketName;

    /** 涓冪墰鏄惁浣跨敤https */
    private Boolean isHttps;

    /** 鑵捐浜慍OS鎵€灞炲湴鍖?*/
    private String region;
  }

  /** 涓冪墰浜?閰嶇疆灞炴€?@Author Lion Li */
  @Data
  @NoArgsConstructor
  public static class QiniuProperties {

    /** 涓冪墰缁戝畾鐨勫煙鍚?*/
    private String domain;

    /** 涓冪墰璺緞鍓嶇紑 */
    private String prefix;

    /** 涓冪墰ACCESS_KEY */
    private String accessKey;

    /** 涓冪墰SECRET_KEY */
    private String secretKey;

    /** 涓冪墰瀛樺偍绌洪棿鍚?*/
    private String bucketName;

    /** 涓冪墰瀛樺偍鍖哄煙 */
    private String region;

    /** 涓冪墰鏄惁浣跨敤https */
    private Boolean isHttps;
  }
}

