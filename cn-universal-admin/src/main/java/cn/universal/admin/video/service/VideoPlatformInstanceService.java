/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 瑙嗛骞冲彴瀹炰緥鏈嶅姟鎺ュ彛
 * @Author: gitee.com/LiexIoT
 *
 */
package cn.universal.admin.video.service;

import cn.universal.persistence.entity.VideoPlatformInstance;
import cn.universal.persistence.entity.VideoPlatformDevice;
import java.util.List;
import java.util.Map;

public interface VideoPlatformInstanceService {

  /**
   * 鏌ヨ鎵€鏈夊钩鍙板疄渚?   */
  List<VideoPlatformInstance> listAll();

  /**
   * 鏍规嵁骞冲彴绫诲瀷鏌ヨ
   */
  List<VideoPlatformInstance> listByType(String platformType);

  /**
   * 鏍规嵁instanceKey鏌ヨ
   */
  VideoPlatformInstance getByInstanceKey(String instanceKey);

  /** 鏍规嵁ID鏌ヨ */
  VideoPlatformInstance getById(Long id);

  /**
   * 鍒涘缓骞冲彴瀹炰緥
   */
  VideoPlatformInstance create(VideoPlatformInstance instance);

  /**
   * 鏇存柊骞冲彴瀹炰緥
   */
  VideoPlatformInstance update(VideoPlatformInstance instance);

  /**
   * 鍒犻櫎骞冲彴瀹炰緥
   */
  void delete(Long id);
  void delete(Long id, boolean force);

  /**
   * 娴嬭瘯杩炴帴锛堣皟鐢ㄩ€傞厤鍣ㄧ湡瀹炴祴璇曪級
   */
  Map<String, Object> testConnection(String instanceKey);

  /**
   * 瀹炴椂鎷夊彇璁惧鐩綍锛堣皟鐢ㄩ€傞厤鍣級
   */
  List<Map<String, Object>> listDevices(String instanceKey, Map<String, Object> filters);

  /**
   * 鑾峰彇缁勭粐鏍戯紙璋冪敤閫傞厤鍣紝閮ㄥ垎骞冲彴鏀寔锛?   */
  List<Map<String, Object>> listOrganizations(String instanceKey, Map<String, Object> filters);

  /**
   * 搴旂敤璁㈤槄锛堟牴鎹疄渚嬮厤缃級
   */
  void applySubscription(String instanceKey);

  /**
   * 鍙栨秷璁㈤槄锛堟牴鎹疄渚嬮厤缃級
   */
  void cancelSubscription(String instanceKey);

  /**
   * 鑾峰彇璁惧閫氶亾鍒楄〃锛堜粠涓棿琛級
   */
  List<Map<String, Object>> listDeviceChannels(String instanceKey, String deviceId);

  /**
   * 鏌ヨ閫氶亾鍒楄〃锛堜粠閫氶亾琛級
   * @param instanceKey 骞冲彴瀹炰緥Key
   * @param deviceId 璁惧ID锛堝彲閫夛級
   * @param filters 绛涢€夋潯浠? keyword(閫氶亾鍚嶇О), status(閫氶亾鐘舵€?, ptzType(PTZ绫诲瀷)
   */
  List<Map<String, Object>> listChannels(String instanceKey, String deviceId, Map<String, Object> filters);

  /**
   * 鑾峰彇閫氶亾鐨勬祦鍦板潃锛堥瑙堟祦锛?   */
  Map<String, String> getStreamUrl(String instanceKey, String deviceId, String channelId, String streamType);

  /**
   * 鑾峰彇閫氶亾鐨勫洖鏀炬祦鍦板潃
   */
  Map<String, Object> getPlaybackUrl(String instanceKey, String deviceId, String channelId, long startTime, long endTime);

  /**
   * PTZ鎺у埗
   */
  void controlPTZ(String instanceKey, String deviceId, String channelId, String command, int speed);

  /**
   * 鏌ヨ褰曞儚璁板綍
   */
  List<Map<String, Object>> queryRecords(String instanceKey, String deviceId, String channelId, long startTime, long endTime);

  // ==================== 鍥芥爣褰曞儚涓嬭浇 ====================

  /**
   * 寮€濮嬪浗鏍囧綍鍍忎笅杞?   */
  cn.universal.common.domain.R<Map<String, Object>> startGBRecordDownload(String instanceKey, String deviceId, String channelId, Map<String, Object> data);

  /**
   * 鍋滄鍥芥爣褰曞儚涓嬭浇
   */
  cn.universal.common.domain.R<Void> stopGBRecordDownload(String instanceKey, String deviceId, String channelId, Map<String, Object> data);

  /**
   * 鑾峰彇鍥芥爣褰曞儚涓嬭浇杩涘害
   */
  cn.universal.common.domain.R<Map<String, Object>> getGBRecordDownloadProgress(String instanceKey, String deviceId, String channelId, String stream);

  // ==================== 浜戠褰曞儚 ====================

  /**
   * 鏌ヨ浜戠褰曞儚鏃ユ湡鍒楄〃
   */
  cn.universal.common.domain.R<List<String>> queryCloudRecordDates(String instanceKey, String deviceId, String channelId, Map<String, String> params);

  /**
   * 鏌ヨ浜戠褰曞儚鍒楄〃
   */
  cn.universal.common.domain.R<Map<String, Object>> queryCloudRecords(String instanceKey, String deviceId, String channelId, Map<String, String> params);

  /**
   * 鍔犺浇浜戠褰曞儚鏂囦欢
   */
  cn.universal.common.domain.R<Map<String, Object>> loadCloudRecord(String instanceKey, String deviceId, String channelId, Map<String, Object> data);

  /**
   * 浜戠褰曞儚瀹氫綅
   */
  cn.universal.common.domain.R<Void> seekCloudRecord(String instanceKey, String deviceId, String channelId, Map<String, Object> data);

  /**
   * 璁剧疆浜戠褰曞儚鍊嶉€?   */
  cn.universal.common.domain.R<Void> setCloudRecordSpeed(String instanceKey, String deviceId, String channelId, Map<String, Object> data);

  /**
   * 鑾峰彇浜戠褰曞儚涓嬭浇鍦板潃
   */
  cn.universal.common.domain.R<Map<String, Object>> getCloudRecordPlayPath(String instanceKey, Integer recordId);

  /**
   * 鑾峰彇璁惧瀹屾暣淇℃伅锛堣法涓昏〃鍜屾墿灞曡〃鏌ヨ锛?   * @param instanceKey 骞冲彴瀹炰緥Key
   * @param deviceId 璁惧ID
   * @return 璁惧瀹屾暣淇℃伅锛堜富琛?鎵╁睍琛級
   */
  Map<String, Object> getDeviceDetail(String instanceKey, String deviceId);

  /**
   * 鏇存柊璁惧鍩烘湰淇℃伅锛坮emark/gps/org/enabled绛夛級
   */
  Map<String, Object> updateDevice(String instanceKey, String deviceId, Map<String, Object> updates);

  /** 鍒犻櫎璁惧锛堢骇鑱斿垹闄ゆ墿灞曚笌閫氶亾锛?*/
  void deleteDevice(String instanceKey, String deviceId);
}

