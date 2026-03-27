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

package cn.universal.ossm.oss.service;

import cn.universal.ossm.oss.entity.UploadResult;
import java.io.InputStream;

/** 浜戝瓨鍌ㄦ湇鍔℃帴鍙?@Author Lion Li */
public interface ICloudStorageService {

  void createBucket();

  /** 鑾峰彇鏈嶅姟鍟嗙被鍨?*/
  String getServiceType();

  /**
   * 鏂囦欢璺緞
   *
   * @param prefix 鍓嶇紑
   * @param suffix 鍚庣紑
   * @return 杩斿洖涓婁紶璺緞
   */
  String getPath(String prefix, String suffix);

  /**
   * 鏂囦欢涓婁紶
   *
   * @param data 鏂囦欢瀛楄妭鏁扮粍
   * @param path 鏂囦欢璺緞锛屽寘鍚枃浠跺悕
   * @return 杩斿洖http鍦板潃
   */
  UploadResult upload(byte[] data, String path, String contentType);

  /**
   * 鏂囦欢鍒犻櫎
   *
   * @param path 鏂囦欢璺緞锛屽寘鍚枃浠跺悕
   */
  void delete(String path);

  /**
   * 鏂囦欢涓婁紶
   *
   * @param data 鏂囦欢瀛楄妭鏁扮粍
   * @param suffix 鍚庣紑
   * @return 杩斿洖http鍦板潃
   */
  UploadResult uploadSuffix(byte[] data, String suffix, String contentType);

  /**
   * 鏂囦欢涓婁紶
   *
   * @param inputStream 瀛楄妭娴?   * @param path 鏂囦欢璺緞锛屽寘鍚枃浠跺悕
   * @return 杩斿洖http鍦板潃
   */
  UploadResult upload(InputStream inputStream, String path, String contentType);

  /**
   * 鏂囦欢涓婁紶
   *
   * @param inputStream 瀛楄妭娴?   * @param suffix 鍚庣紑
   * @return 杩斿洖http鍦板潃
   */
  UploadResult uploadSuffix(InputStream inputStream, String suffix, String contentType);

  String getEndpointLink();
}

