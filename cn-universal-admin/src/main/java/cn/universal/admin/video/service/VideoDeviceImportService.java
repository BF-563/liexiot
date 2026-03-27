/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 瑙嗛璁惧瀵煎叆鏈嶅姟
 * @Author: gitee.com/LiexIoT
 *
 */
package cn.universal.admin.video.service;

import java.util.List;
import java.util.Map;

/**
 * 瑙嗛璁惧瀵煎叆鏈嶅姟
 * 浠庝笁鏂瑰钩鍙版媺鍙栬澶囧悗锛屽嬀閫変娇鐢ㄦ椂钀藉簱鍒癐oTDevice
 */
public interface VideoDeviceImportService {

  /**
   * 鎵归噺瀵煎叆璁惧锛堝嬀閫変娇鐢ㄦ祦绋嬶級
   * @param instanceKey 骞冲彴瀹炰緥Key
   * @param devices 璁惧鍒楄〃锛堜粠閫傞厤鍣ㄨ繑鍥炵殑鍘熷璁惧鏁版嵁锛?   * @param productKey 鎸囧畾浜у搧Key锛堝彲閫夛紝涓虹┖鍒欒嚜鍔ㄥ垱寤?閫夋嫨骞冲彴浜у搧锛?   * @return 瀵煎叆缁撴灉 {success: 鎴愬姛鏁? failed: 澶辫触鏁? exists: 宸插瓨鍦ㄦ暟}
   */
  Map<String, Integer> importDevices(
      String instanceKey, List<Map<String, Object>> devices, String productKey);

  /**
   * 鍗曚釜璁惧瀵煎叆
   * @param instanceKey 骞冲彴瀹炰緥Key
   * @param device 璁惧鏁版嵁
   * @param productKey 鎸囧畾浜у搧Key
   * @return 瀵煎叆鎴愬姛鐨勮澶嘔D
   */
  String importDevice(String instanceKey, Map<String, Object> device, String productKey);
}

