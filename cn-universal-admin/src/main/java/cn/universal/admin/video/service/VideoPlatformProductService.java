/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 瑙嗛骞冲彴浜у搧鑷姩鍒涘缓鏈嶅姟
 * @Author: gitee.com/LiexIoT
 *
 */
package cn.universal.admin.video.service;

import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.VideoPlatformInstance;

/**
 * 瑙嗛骞冲彴浜у搧鍒涘缓绛栫暐鏈嶅姟
 */
public interface VideoPlatformProductService {

  /**
   * 涓篧VP骞冲彴鑷姩鍒涘缓GB/绾ц仈涓や釜浜у搧锛堝鏋渁utoCreateProducts=1涓斿皻鏈垱寤猴級
   * @param instance 骞冲彴瀹炰緥
   */
  void autoCreateWvpProducts(VideoPlatformInstance instance);

  /**
   * 鎳掑垱寤哄钩鍙颁骇鍝侊紙HIK/ICC/WVP閫氱敤锛?   * @param instance 骞冲彴瀹炰緥
   * @param deviceNode 璁惧鑺傜偣绫诲瀷锛歏IDEO_GATEWAY/VIDEO_DEVICE绛?   * @return 骞冲彴浜у搧锛堢敤浜庡悗缁澶囪惤搴撴椂濉厖gwProductKey锛?   */
  IoTProduct ensurePlatformProduct(VideoPlatformInstance instance, String deviceNode);

  /**
   * 鏍规嵁instanceKey鑾峰彇鎴栧垱寤哄钩鍙颁骇鍝?   * @param instanceKey 骞冲彴瀹炰緥Key
   * @param deviceNode 璁惧鑺傜偣绫诲瀷
   * @return 骞冲彴浜у搧
   */
  IoTProduct getOrCreatePlatformProduct(String instanceKey, String deviceNode);
}

