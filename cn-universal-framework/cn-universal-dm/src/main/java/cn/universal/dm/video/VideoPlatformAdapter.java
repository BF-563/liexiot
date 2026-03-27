/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 瑙嗛骞冲彴閫傞厤鍣ㄦ帴鍙? * @Author: gitee.com/LiexIoT
 *
 */
package cn.universal.dm.video;

import cn.universal.persistence.entity.VideoPlatformInstance;
import java.util.List;
import java.util.Map;

/**
 * 瑙嗛骞冲彴閫傞厤鍣ㄧ粺涓€鎺ュ彛
 * 鐢ㄤ簬灞忚斀涓嶅悓骞冲彴锛圵VP/HIK/ICC锛夌殑API宸紓
 */
public interface VideoPlatformAdapter {

  /**
   * 鑾峰彇鏀寔鐨勫钩鍙扮被鍨?   */
  String getSupportedPlatformType();

  /**
   * 娴嬭瘯骞冲彴杩炴帴
   * @param instance 骞冲彴瀹炰緥閰嶇疆
   * @return 娴嬭瘯缁撴灉 {reachable: boolean, latencyMs: int, message: string}
   */
  Map<String, Object> testConnection(VideoPlatformInstance instance);

  /**
   * 瀹炴椂鎷夊彇璁惧鐩綍锛堜笉钀藉簱锛?   * @param instance 骞冲彴瀹炰緥
   * @param filters 杩囨护鏉′欢 {deviceType, keyword, page, pageSize}
   * @return 璁惧鍒楄〃锛屾瘡涓澶囧寘鍚細extDeviceId, name, manufacturer, model, status, channels绛?   */
  List<Map<String, Object>> listDevices(VideoPlatformInstance instance, Map<String, Object> filters);

  /**
   * 鑾峰彇璁惧瀹炴椂娴佸湴鍧€
   * @param instance 骞冲彴瀹炰緥
   * @param extDeviceId 涓夋柟璁惧ID
   * @param channelId 閫氶亾ID锛堝彲閫夛級
   * @param streamType 鐮佹祦绫诲瀷锛歮ain涓荤爜娴?sub瀛愮爜娴?   * @return {rtsp, rtmp, flv, hls, webrtc}
   */
  Map<String, String> getStreamUrl(
      VideoPlatformInstance instance, String extDeviceId, String channelId, String streamType);

  /**
   * 鑾峰彇璁惧鍥炴斁娴佸湴鍧€
   * @param instance 骞冲彴瀹炰緥
   * @param extDeviceId 涓夋柟璁惧ID
   * @param channelId 閫氶亾ID
   * @param startTime 寮€濮嬫椂闂达紙鏃堕棿鎴筹紝姣锛?   * @param endTime 缁撴潫鏃堕棿锛堟椂闂存埑锛屾绉掞級
   * @return {flv, ws_flv, wss_flv, hls, rtmp, rtsp, app, stream, mediaServerId, key, ...}
   */
  Map<String, Object> getPlaybackUrl(
      VideoPlatformInstance instance, String extDeviceId, String channelId, long startTime, long endTime);

  /**
   * PTZ鎺у埗
   * @param instance 骞冲彴瀹炰緥
   * @param extDeviceId 涓夋柟璁惧ID
   * @param channelId 閫氶亾ID
   * @param command PTZ鎸囦护锛歶p/down/left/right/zoomIn/zoomOut/stop
   * @param speed 閫熷害锛?-255
   */
  void controlPTZ(
      VideoPlatformInstance instance,
      String extDeviceId,
      String channelId,
      String command,
      int speed);

  /**
   * 鏌ヨ褰曞儚璁板綍
   * @param instance 骞冲彴瀹炰緥
   * @param extDeviceId 涓夋柟璁惧ID
   * @param channelId 閫氶亾ID
   * @param startTime 寮€濮嬫椂闂存埑锛堢锛?   * @param endTime 缁撴潫鏃堕棿鎴筹紙绉掞級
   * @return 褰曞儚鐗囨鍒楄〃 [{startTime, endTime, fileSize, fileUrl}]
   */
  List<Map<String, Object>> queryRecords(
      VideoPlatformInstance instance,
      String extDeviceId,
      String channelId,
      long startTime,
      long endTime);

  /**
   * 鑾峰彇缁勭粐鏍戯紙鎸夐渶瀹炵幇锛?   * @param instance 骞冲彴瀹炰緥
   * @param filters 杩囨护鏉′欢 {keyword}
   * @return 缁勭粐鑺傜偣鍒楄〃 [{id, name, parentId, path}]
   */
  List<Map<String, Object>> listOrganizations(VideoPlatformInstance instance, Map<String, Object> filters);

  /**
   * 璁㈤槄骞冲彴浜嬩欢
   * @param instance 骞冲彴瀹炰緥
   * @param topics 璁㈤槄浜嬩欢绫诲瀷闆嗗悎
   * @param callback 鍥炶皟鍦板潃鎴栧鐞嗗櫒鏍囪瘑
   */
  void subscribe(VideoPlatformInstance instance, java.util.List<String> topics, String callback);

  /**
   * 鍙栨秷璁㈤槄
   * @param instance 骞冲彴瀹炰緥
   * @param topics 鍙栨秷鐨勪簨浠剁被鍨嬮泦鍚堬紙涓虹┖鍒欏彇娑堝叏閮級
   */
  void unsubscribe(VideoPlatformInstance instance, java.util.List<String> topics);
}

