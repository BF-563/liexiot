/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: WVP骞冲彴閫傞厤鍣ㄥ疄鐜? * @Author: gitee.com/LiexIoT
 *
 */
package cn.wvp.protocol.adapter;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.universal.common.domain.R;
import cn.universal.dm.device.service.action.IoTDeviceActionAfterService;
import cn.universal.dm.video.VideoPlatformAdapter;
import cn.universal.dm.video.VideoPlatformInstanceAdapter;
import cn.universal.persistence.entity.VideoPlatformInstance;
import cn.universal.persistence.mapper.VideoPlatformInstanceMapper;
import cn.wvp.protocol.entity.WvpDownRequest;
import cn.wvp.protocol.service.WvpDeviceService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

/** WVP骞冲彴閫傞厤鍣ㄥ疄鐜?灏哤vpDeviceService鐨勮兘鍔涢€傞厤鍒癡ideoPlatformAdapter缁熶竴鎺ュ彛 */
@Slf4j
@Component("wvpPlatformAdapter")
@RequiredArgsConstructor
public class WvpPlatformAdapter implements VideoPlatformAdapter, VideoPlatformInstanceAdapter {

  private final WvpDeviceService wvpDeviceService;

  private final IoTDeviceActionAfterService ioTDeviceActionAfterService;

  private final VideoPlatformInstanceMapper videoPlatformInstanceMapper;

  @Override
  public String getSupportedPlatformType() {
    return "wvp";
  }

  /** 鏋勫缓閫氱敤filters鍙傛暟 */
  private Map<String, Object> buildFilters(VideoPlatformInstance instance) {
    Map<String, Object> filters = new HashMap<>();
    filters.put("endpoint", instance.getEndpoint());

    // 浠巃uth瀛楁涓彁鍙杢oken
    if (instance.getAuth() != null && !instance.getAuth().isEmpty()) {
      try {
        JSONObject auth = new JSONObject(instance.getAuth());
        if (auth.containsKey("token")) {
          filters.put("token", auth.getStr("token"));
        } else if (auth.containsKey("apiKey")) {
          filters.put("token", auth.getStr("apiKey"));
        }
      } catch (Exception e) {
        log.warn("瑙ｆ瀽WVP auth閰嶇疆澶辫触: {}", e.getMessage());
      }
    }

    return filters;
  }

  /** 鏋勫缓WvpDownRequest */
  private WvpDownRequest buildDownRequest(
      VideoPlatformInstance instance, String deviceId, JSONObject data) {
    WvpDownRequest request = new WvpDownRequest();
    request.setDeviceId(deviceId);
    request.setData(data);
    request.setWvpRequestData(buildFilters(instance));
    return request;
  }

  @Override
  public Map<String, Object> testConnection(VideoPlatformInstance instance) {
    Map<String, Object> result = new HashMap<>();
    long start = System.currentTimeMillis();

    try {
      Map<String, Object> filters = buildFilters(instance);
      filters.put("page", 1);
      filters.put("count", 1);

      R<?> response = wvpDeviceService.listDevices(instance.getInstanceKey(), filters);
      long latency = System.currentTimeMillis() - start;

      if (response.isSuccess()) {
        result.put("reachable", true);
        result.put("latencyMs", latency);
        result.put("message", "WVP杩炴帴姝ｅ父");
      } else {
        result.put("reachable", false);
        result.put("latencyMs", latency);
        result.put("message", "WVP鍝嶅簲寮傚父锛? + response.getMsg());
      }
    } catch (Exception e) {
      long latency = System.currentTimeMillis() - start;
      log.error("WVP杩炴帴娴嬭瘯澶辫触锛歿}", e.getMessage());
      result.put("reachable", false);
      result.put("latencyMs", latency);
      result.put("message", "杩炴帴澶辫触锛? + e.getMessage());
    }

    return result;
  }

  @Override
  public List<Map<String, Object>> listDevices(
      VideoPlatformInstance instance, Map<String, Object> filters) {
    List<Map<String, Object>> devices = new ArrayList<>();

    try {
      Map<String, Object> mergedFilters = buildFilters(instance);
      if (filters != null) {
        mergedFilters.putAll(filters);
      }

      // 濡傛灉娌℃湁鎸囧畾鍒嗛〉鍙傛暟锛屼娇鐢ㄩ粯璁ゅ€?      if (!mergedFilters.containsKey("page")) {
        mergedFilters.put("page", 1);
      }
      if (!mergedFilters.containsKey("count")) {
        mergedFilters.put("count", 100);
      }

      R<?> response = wvpDeviceService.listDevices(instance.getInstanceKey(), mergedFilters);

      if (response.isSuccess() && response.getData() != null) {

        // 杞崲鍝嶅簲鏁版嵁鏍煎紡
        Object data = response.getData();
        if (data instanceof Map) {
          JSONObject dataJson = new JSONObject(data);
          if (dataJson.containsKey("list")) {
            JSONArray list = dataJson.getJSONArray("list");
            for (int i = 0; i < list.size(); i++) {
              JSONObject item = list.getJSONObject(i);
              Map<String, Object> device = new HashMap<>();
              // 涓昏〃鍏叡瀛楁
              String deviceId = item.getStr("deviceId");
              device.put("deviceId", deviceId);
              device.put("name", item.getStr("name", ""));
              device.put("manufacturer", item.getStr("manufacturer", ""));
              device.put("model", item.getStr("model", ""));
              // 鏍规嵁onLine瀛楁璁剧疆鐘舵€?              Boolean onLine = item.getBool("onLine", false);
              String status = onLine ? "online" : "offline";
              device.put("status", status);
              device.put("channelCount", item.getInt("channelCount", 0));
              device.put("ip", item.getStr("ip", ""));
              device.put("port", item.getInt("port", 0));
              // WVP鎵╁睍琛ㄧ壒鏈夊瓧娈?              device.put("charset", item.getStr("charset", ""));
              device.put("transport", item.getStr("transport", ""));
              device.put("streamMode", item.getStr("streamMode", ""));
              device.put("hostAddress", item.getStr("hostAddress", ""));
              device.put("registerTime", item.getStr("registerTime", ""));
              device.put("keepaliveTime", item.getStr("keepaliveTime", ""));
              device.put("expires", item.getInt("expires", 3600));
              device.put("mediaServerId", item.getStr("mediaServerId", ""));

              // 鍙湪forceSync鏃舵煡璇㈤€氶亾鍒楄〃锛堢敤浜庡悓姝ュ啓鍏ユ暟鎹簱锛?              // 甯歌鏌ヨ搴旇浠巚ideo_platform_channel琛ㄨ鍙?              boolean isForceSync =
                  mergedFilters.containsKey("forceSync")
                      && "true".equalsIgnoreCase(String.valueOf(mergedFilters.get("forceSync")));
              if (isForceSync) {
                List<Map<String, Object>> channelList = getDeviceChannels(instance, deviceId);
                device.put("channelList", channelList);
              }

              devices.add(device);
            }
          }
        }
      } else {
        log.warn("WVP璁惧鍒楄〃鏌ヨ澶辫触锛歿}", response.getMsg());
      }
    } catch (Exception e) {
      log.error("WVP璁惧鍒楄〃鏌ヨ寮傚父锛歿}", e.getMessage(), e);
    }

    return devices;
  }

  @Override
  public Map<String, String> getStreamUrl(
      VideoPlatformInstance instance, String deviceId, String channelId, String streamType) {
    Map<String, String> urls = new HashMap<>();

    try {
      JSONObject data = new JSONObject();
      data.set("channelId", channelId != null ? channelId : deviceId);
      data.set("protocol", "flv"); // 榛樿FLV

      WvpDownRequest request = buildDownRequest(instance, deviceId, data);
      R<?> response = wvpDeviceService.startPreview(request);

      log.info("WVP棰勮鍝嶅簲: success={}, data={}", response.isSuccess(), response.getData());

      if (response.isSuccess() && response.getData() != null) {
        JSONObject result = new JSONObject(response.getData());
        log.info("WVP棰勮缁撴灉: {}", result.toString());

        if (result.containsKey("urls")) {
          JSONObject urlsObj = result.getJSONObject("urls");
          // 閬嶅巻鎵€鏈夎繑鍥炵殑娴佸湴鍧€
          for (String key : urlsObj.keySet()) {
            Object value = urlsObj.get(key);
            // 杩囨护鎺塶ull鍊?            if (value != null && !"null".equals(String.valueOf(value))) {
              urls.put(key, String.valueOf(value));
            }
          }
        } else {
          // 濡傛灉娌℃湁urls瀛楁锛岀洿鎺ヤ娇鐢ㄦ牴瀵硅薄鐨勬墍鏈夋祦鍦板潃瀛楁
          // 甯歌鐨勬祦鍦板潃瀛楁
          String[] streamKeys = {
            "flv",
            "https_flv",
            "ws_flv",
            "wss_flv",
            "fmp4",
            "https_fmp4",
            "ws_fmp4",
            "wss_fmp4",
            "hls",
            "https_hls",
            "ws_hls",
            "wss_hls",
            "ts",
            "https_ts",
            "ws_ts",
            "wss_ts",
            "rtmp",
            "rtmps",
            "rtsp",
            "rtsps",
            "rtc",
            "rtcs",
            "webrtc"
          };

          for (String key : streamKeys) {
            if (result.containsKey(key)) {
              Object value = result.get(key);
              // 杩囨护鎺塶ull鍊?              if (value != null && !"null".equals(String.valueOf(value))) {
                urls.put(key, String.valueOf(value));
              }
            }
          }
        }
        log.info("WVP瑙ｆ瀽鍚庣殑URLs: {}", urls);
      }
    } catch (Exception e) {
      log.error("WVP鎾斁鍦板潃鑾峰彇寮傚父锛歿}", e.getMessage(), e);
    }
    ioTDeviceActionAfterService.online(instance.getInstanceKey(), deviceId);
    return urls;
  }

  @Override
  public void controlPTZ(
      VideoPlatformInstance instance,
      String extDeviceId,
      String channelId,
      String command,
      int speed) {
    try {
      JSONObject data = new JSONObject();
      data.set("channelId", channelId);
      data.set("command", command);
      data.set("speed", speed);

      WvpDownRequest request = buildDownRequest(instance, extDeviceId, data);
      R<?> response = wvpDeviceService.ptzControl(request);

      if (!response.isSuccess()) {
        log.error("WVP PTZ鎺у埗澶辫触锛歿}", response.getMsg());
      }
    } catch (Exception e) {
      log.error("WVP PTZ鎺у埗寮傚父锛歿}", e.getMessage(), e);
    }
  }

  @Override
  public List<Map<String, Object>> queryRecords(
      VideoPlatformInstance instance,
      String extDeviceId,
      String channelId,
      long startTime,
      long endTime) {
    List<Map<String, Object>> records = new ArrayList<>();

    try {
      // WVP瑕佹眰鏃堕棿鏍煎紡涓?yyyy-MM-dd HH:mm:ss
      java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
      String reqStartTime = sdf.format(new java.util.Date(startTime));
      String reqEndTime = sdf.format(new java.util.Date(endTime));

      JSONObject data = new JSONObject();
      data.set("channelId", channelId);
      data.set("startTime", reqStartTime);
      data.set("endTime", reqEndTime);

      WvpDownRequest request = buildDownRequest(instance, extDeviceId, data);
      R<?> response = wvpDeviceService.queryGBRecords(request);

      if (response.isSuccess() && response.getData() != null) {
        // 杞崲鍝嶅簲鏁版嵁鏍煎紡
        Object dataObj = response.getData();
        if (dataObj instanceof Map) {
          JSONObject dataJson = new JSONObject(dataObj);
          if (dataJson.containsKey("recordList")) {
            // WVP杩斿洖鐨勫綍鍍忓垪琛ㄥ湪recordList瀛楁涓?            JSONArray list = dataJson.getJSONArray("recordList");

            for (int i = 0; i < list.size(); i++) {
              JSONObject item = list.getJSONObject(i);
              Map<String, Object> record = new HashMap<>();

              // 鐢熸垚鍞竴ID
              record.put("id", i + 1);

              // 灏哤VP鐨勬椂闂村瓧绗︿覆杞负鏃堕棿鎴?姣)
              try {
                String respStartTime = item.getStr("startTime", "");
                String respEndTime = item.getStr("endTime", "");
                if (!respStartTime.isEmpty()) {
                  record.put("startTime", sdf.parse(respStartTime).getTime());
                }
                if (!respEndTime.isEmpty()) {
                  record.put("endTime", sdf.parse(respEndTime).getTime());
                }
              } catch (Exception e) {
                log.warn("褰曞儚鏃堕棿瑙ｆ瀽澶辫触: {}", e.getMessage());
              }

              // 鏂囦欢澶у皬杞崲涓哄彲璇绘牸寮?              long fileSize = item.getLong("fileSize", 0L);
              record.put("fileSize", formatFileSize(fileSize));
              record.put("fileSizeBytes", fileSize);

              // 鍏朵粬瀛楁
              record.put("name", item.getStr("name", ""));
              record.put("filePath", item.getStr("filePath", ""));
              record.put("address", item.getStr("address", ""));
              record.put("secrecy", item.getInt("secrecy", 0));
              record.put("type", item.getStr("type", "time"));

              records.add(record);
            }
          }
        }
      }
    } catch (Exception e) {
      log.error("WVP褰曞儚鏌ヨ寮傚父锛歿}", e.getMessage(), e);
    }

    return records;
  }

  @Override
  public List<Map<String, Object>> listOrganizations(
      VideoPlatformInstance instance, Map<String, Object> filters) {
    // WVP鏃犵粍缁囦綋绯伙紝杩斿洖绌哄垪琛?    return List.of();
  }

  @Override
  public void subscribe(VideoPlatformInstance instance, List<String> topics, String callback) {
    // WVP璁㈤槄鏆備笉瀹炵幇锛岄€氬父閫氳繃Webhook閰嶇疆
    log.info(
        "WVP璁㈤槄锛歩nstanceKey={}, topics={}, callback={}",
        instance.getInstanceKey(),
        topics,
        callback);
  }

  @Override
  public void unsubscribe(VideoPlatformInstance instance, List<String> topics) {
    log.info("WVP鍙栨秷璁㈤槄锛歩nstanceKey={}, topics={}", instance.getInstanceKey(), topics);
  }

  @Override
  public Map<String, Object> getPlaybackUrl(
      VideoPlatformInstance instance,
      String deviceId,
      String channelId,
      long startTime,
      long endTime) {
    Map<String, Object> result = new HashMap<>();

    try {
      JSONObject data = new JSONObject();
      data.set("channelId", channelId != null ? channelId : deviceId);
      data.set("startTime", startTime);
      data.set("endTime", endTime);

      WvpDownRequest request = buildDownRequest(instance, deviceId, data);
      R<?> response = wvpDeviceService.startPlayback(request);

      log.info("WVP鍥炴斁鍝嶅簲: success={}, data={}", response.isSuccess(), response.getData());

      if (response.isSuccess() && response.getData() != null) {
        // 瑙ｆ瀽鍝嶅簲鏁版嵁
        Object responseData = response.getData();
        if (responseData instanceof Map) {
          @SuppressWarnings("unchecked")
          Map<String, Object> dataMap = (Map<String, Object>) responseData;

          // 鐩存帴浣跨敤杩斿洖鐨勬墍鏈夊瓧娈碉紙鍖呮嫭娴佸湴鍧€鍜屽叾浠栧瓧娈碉級
          result.putAll(dataMap);

          log.info("WVP瑙ｆ瀽鍚庣殑鍥炴斁鏁版嵁: {}", result);
        } else {
          log.warn("WVP鍥炴斁鍝嶅簲鏁版嵁鏍煎紡寮傚父: {}", responseData);
        }
      } else {
        log.error("WVP鍥炴斁澶辫触: {}", response.getMsg());
        throw new RuntimeException("WVP鍥炴斁澶辫触: " + response.getMsg());
      }
    } catch (Exception e) {
      log.error("WVP鍥炴斁鍦板潃鑾峰彇寮傚父锛歿}", e.getMessage(), e);
      throw new RuntimeException("鑾峰彇鍥炴斁鍦板潃澶辫触: " + e.getMessage(), e);
    }

    return result;
  }

  /** 鑾峰彇璁惧鐨勯€氶亾鍒楄〃 */
  private List<Map<String, Object>> getDeviceChannels(
      VideoPlatformInstance instance, String deviceId) {
    List<Map<String, Object>> channels = new ArrayList<>();

    try {
      Map<String, Object> channelFilters = buildFilters(instance);
      channelFilters.put("page", 1);
      channelFilters.put("count", 100); // 閫氶亾涓€鑸笉浼氬お澶?
      R<?> response = wvpDeviceService.listChannels(deviceId, channelFilters);

      if (response.isSuccess() && response.getData() != null) {
        Object data = response.getData();
        if (data instanceof Map) {
          JSONObject dataJson = new JSONObject(data);
          if (dataJson.containsKey("list")) {
            JSONArray list = dataJson.getJSONArray("list");
            for (int i = 0; i < list.size(); i++) {
              JSONObject item = list.getJSONObject(i);
              Map<String, Object> channel = new HashMap<>();

              // 閫氶亾鍏叡瀛楁
              channel.put("channelId", item.getStr("deviceId")); // WVP涓€氶亾鐨刣eviceId灏辨槸閫氶亾ID
              channel.put("name", item.getStr("name", ""));
              channel.put("manufacturer", item.getStr("manufacturer", ""));
              channel.put("model", item.getStr("model", ""));
              channel.put("owner", item.getStr("owner", ""));
              channel.put("civilCode", item.getStr("civilCode", ""));
              channel.put("address", item.getStr("address", ""));
              channel.put("parental", item.getInt("parental", 0));
              channel.put("parentId", item.getStr("parentId", ""));
              channel.put("safetyWay", item.getInt("safetyWay"));
              channel.put("registerWay", item.getInt("registerWay"));
              channel.put("secrecy", item.getInt("secrecy", 0));
              channel.put("ipAddress", item.getStr("ipAddress", ""));
              channel.put("port", item.getInt("port"));
              channel.put("status", item.getStr("status", "OFF"));
              channel.put("longitude", item.getStr("longitude"));
              channel.put("latitude", item.getStr("latitude"));
              channel.put("ptzType", item.getInt("ptzType", 0));
              channel.put("positionType", item.getInt("positionType"));

              // WVP閫氶亾绾х壒鏈夊瓧娈?              channel.put("streamId", item.getStr("streamId", ""));
              channel.put("hasAudio", item.getBool("hasAudio", false));
              channel.put("subCount", item.getInt("subCount", 0));
              channel.put("streamIdentification", item.getStr("streamIdentification", ""));
              channel.put("channelType", item.getInt("channelType", 0));

              channels.add(channel);
            }
          }
        }
      }
    } catch (Exception e) {
      log.error("WVP閫氶亾鍒楄〃鏌ヨ寮傚父锛歞eviceId={}, error={}", deviceId, e.getMessage());
    }

    return channels;
  }

  /** 鏍煎紡鍖栨枃浠跺ぇ灏?*/
  private String formatFileSize(long bytes) {
    if (bytes < 1024) {
      return bytes + " B";
    } else if (bytes < 1024 * 1024) {
      return String.format("%.2f KB", bytes / 1024.0);
    } else if (bytes < 1024 * 1024 * 1024) {
      return String.format("%.2f MB", bytes / (1024.0 * 1024));
    } else {
      return String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024));
    }
  }

  // ==================== 鍥芥爣褰曞儚涓嬭浇鍏紑鏂规硶 ====================

  /** 寮€濮嬪浗鏍囧綍鍍忎笅杞?*/
  public R<Map<String, Object>> startGBRecordDownload(
      VideoPlatformInstance instance, String deviceId, String channelId, Map<String, Object> data) {
    try {
      JSONObject requestData = new JSONObject();
      requestData.set("channelId", channelId);

      //  浠?data 涓幏鍙栧弬鏁?      if (data.containsKey("startTime")) {
        requestData.set("startTime", String.valueOf(data.get("startTime")));
      }
      if (data.containsKey("endTime")) {
        requestData.set("endTime", String.valueOf(data.get("endTime")));
      }
      if (data.containsKey("downloadSpeed")) {
        requestData.set("downloadSpeed", data.get("downloadSpeed"));
      }

      WvpDownRequest request = buildDownRequest(instance, deviceId, requestData);
      R<?> response = wvpDeviceService.startGBRecordDownload(request);

      if (response.isSuccess() && response.getData() != null) {
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) response.getData();
        return R.ok(result);
      }
      return R.error(response.getMsg(), null);
    } catch (Exception e) {
      log.error("WVP鍥芥爣褰曞儚涓嬭浇澶辫触锛歿}", e.getMessage(), e);
      return R.error("涓嬭浇澶辫触锛? + e.getMessage(), null);
    }
  }

  /** 鍋滄鍥芥爣褰曞儚涓嬭浇 */
  public R<Void> stopGBRecordDownload(
      VideoPlatformInstance instance, String deviceId, String channelId, Map<String, Object> data) {
    try {
      JSONObject requestData = new JSONObject();
      requestData.set("channelId", channelId);
      if (data.containsKey("stream")) {
        requestData.set("stream", String.valueOf(data.get("stream")));
      }

      WvpDownRequest request = buildDownRequest(instance, deviceId, requestData);
      R<?> response = wvpDeviceService.stopGBRecordDownload(request);

      if (response.isSuccess()) {
        return R.ok();
      }
      return R.error(response.getMsg());
    } catch (Exception e) {
      log.error("WVP鍋滄褰曞儚涓嬭浇澶辫触锛歿}", e.getMessage(), e);
      return R.error("鍋滄涓嬭浇澶辫触锛? + e.getMessage());
    }
  }

  /** 鑾峰彇鍥芥爣褰曞儚涓嬭浇杩涘害 */
  public R<Map<String, Object>> getGBRecordDownloadProgress(
      VideoPlatformInstance instance, String deviceId, String channelId, String stream) {
    try {
      JSONObject requestData = new JSONObject();
      requestData.set("channelId", channelId);
      requestData.set("stream", stream);

      WvpDownRequest request = buildDownRequest(instance, deviceId, requestData);
      R<?> response = wvpDeviceService.getGBRecordDownloadProgress(request);

      if (response.isSuccess() && response.getData() != null) {
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) response.getData();
        return R.ok(result);
      }
      return R.error(response.getMsg(), null);
    } catch (Exception e) {
      log.error("WVP鑾峰彇涓嬭浇杩涘害澶辫触锛歿}", e.getMessage(), e);
      return R.error("鑾峰彇杩涘害澶辫触锛? + e.getMessage(), null);
    }
  }

  // ==================== 浜戠褰曞儚鍏紑鏂规硶 ====================

  /** 鏌ヨ浜戠褰曞儚鏃ユ湡鍒楄〃 */
  public R<List<String>> queryCloudRecordDates(
      VideoPlatformInstance instance,
      String deviceId,
      String channelId,
      Map<String, String> params) {
    try {
      JSONObject requestData = new JSONObject();
      requestData.set("app", params.getOrDefault("app", "rtp"));
      requestData.set("stream", deviceId + "_" + channelId);
      if (params.containsKey("year")) {
        requestData.set("year", Integer.parseInt(params.get("year")));
      }
      if (params.containsKey("month")) {
        requestData.set("month", Integer.parseInt(params.get("month")));
      }

      WvpDownRequest request = buildDownRequest(instance, deviceId, requestData);
      R<?> response = wvpDeviceService.queryCloudRecordDates(request);

      if (response.isSuccess() && response.getData() != null) {
        @SuppressWarnings("unchecked")
        List<String> dates = (List<String>) response.getData();
        return R.ok(dates);
      }
      return R.error(response.getMsg(), null);
    } catch (Exception e) {
      log.error("WVP浜戠褰曞儚鏃ユ湡鏌ヨ澶辫触锛歿}", e.getMessage(), e);
      return R.error("鏌ヨ澶辫触锛? + e.getMessage(), null);
    }
  }

  /** 鏌ヨ浜戠褰曞儚鍒楄〃 */
  public R<Map<String, Object>> queryCloudRecords(
      VideoPlatformInstance instance,
      String deviceId,
      String channelId,
      Map<String, String> params) {
    try {
      JSONObject requestData = new JSONObject();
      requestData.set("app", params.getOrDefault("app", "rtp"));
      requestData.set("stream", deviceId + "_" + channelId);
      requestData.set("page", Integer.parseInt(params.getOrDefault("page", "1")));
      requestData.set("count", Integer.parseInt(params.getOrDefault("count", "20")));
      if (params.containsKey("startTime")) {
        requestData.set("startTime", params.get("startTime"));
      }
      if (params.containsKey("endTime")) {
        requestData.set("endTime", params.get("endTime"));
      }

      WvpDownRequest request = buildDownRequest(instance, deviceId, requestData);
      R<?> response = wvpDeviceService.queryCloudRecords(request);

      if (response.isSuccess() && response.getData() != null) {
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) response.getData();
        return R.ok(result);
      }
      return R.error(response.getMsg(), null);
    } catch (Exception e) {
      log.error("WVP浜戠褰曞儚鏌ヨ澶辫触锛歿}", e.getMessage(), e);
      return R.error("鏌ヨ澶辫触锛? + e.getMessage(), null);
    }
  }

  /** 鍔犺浇浜戠褰曞儚鏂囦欢 */
  public R<Map<String, Object>> loadCloudRecord(
      VideoPlatformInstance instance, String deviceId, String channelId, Map<String, Object> data) {
    try {
      JSONObject requestData = new JSONObject();
      requestData.set("app", data.getOrDefault("app", "rtp"));
      requestData.set("stream", deviceId + "_" + channelId);
      if (data.containsKey("cloudRecordId")) {
        requestData.set("cloudRecordId", data.get("cloudRecordId"));
      }

      WvpDownRequest request = buildDownRequest(instance, deviceId, requestData);
      R<?> response = wvpDeviceService.loadCloudRecord(request);

      if (response.isSuccess() && response.getData() != null) {
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) response.getData();
        return R.ok(result);
      }
      return R.error(response.getMsg(), null);
    } catch (Exception e) {
      log.error("WVP浜戠褰曞儚鍔犺浇澶辫触锛歿}", e.getMessage(), e);
      return R.error("鍔犺浇澶辫触锛? + e.getMessage(), null);
    }
  }

  /** 浜戠褰曞儚瀹氫綅 */
  public R<Void> seekCloudRecord(
      VideoPlatformInstance instance, String deviceId, String channelId, Map<String, Object> data) {
    try {
      JSONObject requestData = new JSONObject();
      requestData.putAll(data);

      WvpDownRequest request = buildDownRequest(instance, deviceId, requestData);
      R<?> response = wvpDeviceService.seekCloudRecord(request);

      if (response.isSuccess()) {
        return R.ok();
      }
      return R.error(response.getMsg());
    } catch (Exception e) {
      log.error("WVP浜戠褰曞儚瀹氫綅澶辫触锛歿}", e.getMessage(), e);
      return R.error("瀹氫綅澶辫触锛? + e.getMessage());
    }
  }

  /** 璁剧疆浜戠褰曞儚鍊嶉€?*/
  public R<Void> setCloudRecordSpeed(
      VideoPlatformInstance instance, String deviceId, String channelId, Map<String, Object> data) {
    try {
      JSONObject requestData = new JSONObject();
      requestData.putAll(data);

      WvpDownRequest request = buildDownRequest(instance, deviceId, requestData);
      R<?> response = wvpDeviceService.setCloudRecordSpeed(request);

      if (response.isSuccess()) {
        return R.ok();
      }
      return R.error(response.getMsg());
    } catch (Exception e) {
      log.error("WVP浜戠褰曞儚鍊嶉€熻缃け璐ワ細{}", e.getMessage(), e);
      return R.error("璁剧疆鍊嶉€熷け璐ワ細" + e.getMessage());
    }
  }

  /** 鑾峰彇浜戠褰曞儚涓嬭浇鍦板潃 */
  public R<Map<String, Object>> getCloudRecordPlayPath(
      VideoPlatformInstance instance, Integer recordId) {
    try {
      JSONObject requestData = new JSONObject();
      requestData.set("recordId", recordId);

      WvpDownRequest request = buildDownRequest(instance, null, requestData);
      R<?> response = wvpDeviceService.getCloudRecordPlayPath(request);

      if (response.isSuccess() && response.getData() != null) {
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) response.getData();
        return R.ok(result);
      }
      return R.error(response.getMsg(), null);
    } catch (Exception e) {
      log.error("WVP鑾峰彇浜戠褰曞儚涓嬭浇鍦板潃澶辫触锛歿}", e.getMessage(), e);
      return R.error("鑾峰彇涓嬭浇鍦板潃澶辫触锛? + e.getMessage(), null);
    }
  }

  @Override
  @Cacheable(
      cacheNames = "getVideoPlatformInstance",
      key = "#p0",
      unless = "#result == null")
  public VideoPlatformInstance getVideoPlatformInstance(String instanceKey) {
    if (StrUtil.isBlank(instanceKey)) {
      log.warn("wvp query instanceKey is blank");
      return null;
    }
    VideoPlatformInstance instance = new VideoPlatformInstance();
    instance.setInstanceKey(instanceKey);
    instance = videoPlatformInstanceMapper.selectOne(instance);
    return instance;
  }
}

