/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: WVP璁惧鏈嶅姟娴嬭瘯绫? * @Author: gitee.com/LiexIoT
 *
 */
package cn.wvp.protocol.service;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.domain.R;
import cn.wvp.protocol.entity.WvpDownRequest;
import cn.wvp.protocol.service.impl.WvpDeviceServiceImpl;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * WVP璁惧鏈嶅姟鍗曞厓娴嬭瘯
 *
 * <p>浣跨敤璇存槑锛?1. 淇敼 WVP_BASE_URL 涓轰綘鐨?WVP 骞冲彴鍦板潃 2. 淇敼 DEVICE_ID 鍜?CHANNEL_ID 涓虹湡瀹炵殑璁惧涓庨€氶亾ID 3. 杩愯娴嬭瘯鏂规硶楠岃瘉鍚勯」鍔熻兘
 */
public class WvpDeviceServiceTest {

  private WvpDeviceServiceImpl wvpDeviceService;

  // ==================== 閰嶇疆鍖哄煙锛岃鏍规嵁瀹為檯鐜淇敼 ====================

  /** WVP骞冲彴鍦板潃 */
  private static final String WVP_BASE_URL = "http://192.168.31.100:18080";

  /** 娴嬭瘯璁惧ID锛堝浗鏍囩紪鍙凤級 */
  private static final String DEVICE_ID = "34020000001320000001";

  /** 娴嬭瘯閫氶亾ID锛堝浗鏍囩紪鍙凤級 */
  private static final String CHANNEL_ID = "34020000001310000001";

  /** WVP瀹炰緥鏍囪瘑 */
  private static final String INSTANCE_KEY = "wvp20250115ABC";

  /** WVP API Key锛堝鍚敤閴存潈鍒欏繀濉級 */
  private static final String API_KEY =
      "eyJhbGciOiJSUzI1NiIsImtpZCI6IjNlNzk2NDZjNGRiYzQwODM4M2E5ZWVkMDlmMmI4NWFlIn0.eyJqdGkiOiJMLUI4cXBqUDdWdlU4VzFjbVU4bWpBIiwiaWF0IjoxNzYyNDI2MzYxLCJleHAiOjEwNTc0NzM0NjkxNDgwOSwibmJmIjoxNzYyNDI2MzYxLCJzdWIiOiJsb2dpbiIsImF1ZCI6IkF1ZGllbmNlIiwidXNlck5hbWUiOiJhZG1pbiIsImFwaUtleUlkIjoxfQ.YK1dbexi66p8dbztPsTWpG2r5pb8gGebH59A-tYZKPqrLstLC6KhiYtPBoB_KItc-OBdlEQDpL5mZAtYgYY-ogS4JwTpOzgvOUh8mbEa68tdiughRrSohO5O43kUF67iwmEk9XalA0OpuOLTZPFcElApAiwUULtWz21AYOU17kFtkQ4AXvugDpOgRDmhHVpAvxW7bMbq70BroieO2iYNVtfCNS-qEWmA7zG0nDiQY3kk4mX7ftVg5IrCnS8xD5vg0GBq3mib06UaagWUFJ10I8vIe5smAQOe2s96aKuT88y_Ok43xVdsAkCS9pO9qjFKRz-aXHnb6zZmMBwaL3KcSQ"; // 璇蜂粠WVP鍚庡彴鑾峰彇

  // ====================================================================

  @BeforeEach
  public void setUp() {
    wvpDeviceService = new WvpDeviceServiceImpl();
    System.out.println("=".repeat(80));
    System.out.println("WVP骞冲彴鍦板潃: " + WVP_BASE_URL);
    System.out.println("娴嬭瘯璁惧ID: " + DEVICE_ID);
    System.out.println("娴嬭瘯閫氶亾ID: " + CHANNEL_ID);
    System.out.println("=".repeat(80));
  }

  /** 鍒涘缓WVP涓嬭璇锋眰瀵硅薄 */
  private WvpDownRequest createWvpRequest(String deviceId, JSONObject data) {
    WvpDownRequest request = new WvpDownRequest();
    request.setDeviceId(deviceId);
    request.setData(data);

    Map<String, Object> wvpRequestData = new HashMap<>();
    wvpRequestData.put("endpoint", WVP_BASE_URL);
    // 娣诲姞API Key閴存潈
    if (API_KEY != null && !API_KEY.equals("your_api_key_here")) {
      wvpRequestData.put("token", API_KEY);
    }
    request.setWvpRequestData(wvpRequestData);

    return request;
  }

  /** 鎵撳嵃娴嬭瘯缁撴灉 */
  private void printResult(String testName, R<?> result) {
    System.out.println("\n銆? + testName + "銆?);
    System.out.println("鎴愬姛: " + result.isSuccess());
    System.out.println("娑堟伅: " + result.getMsg());
    if (result.getData() != null) {
      System.out.println("鏁版嵁: " + JSONUtil.toJsonPrettyStr(result.getData()));
    }
    System.out.println("-".repeat(80));
  }

  @Test
  public void testListDevices() {
    System.out.println("\n>>> 娴嬭瘯璁惧鍒楄〃鏌ヨ");

    Map<String, Object> filters = new HashMap<>();
    filters.put("endpoint", WVP_BASE_URL);
    filters.put("page", 1);
    filters.put("count", 10);
    JSONObject set = new JSONObject();
    set.put("apiKey", API_KEY);
    Map<String, Object> auth = new HashMap<>();
    filters.put("auth", set);
    R<?> result = wvpDeviceService.listDevices(INSTANCE_KEY, filters);
    printResult("璁惧鍒楄〃鏌ヨ", result);
  }

  @Test
  public void testListChannels() {
    System.out.println("\n>>> 娴嬭瘯閫氶亾鍒楄〃鏌ヨ");

    Map<String, Object> filters = new HashMap<>();
    filters.put("endpoint", WVP_BASE_URL);
    filters.put("page", 1); // 褰撳墠椤?    filters.put("count", 20); // 姣忛〉鏌ヨ鏁伴噺
    //    filters.put("query", null);
    //    filters.put("online", true);
    filters.put("channelType", 0); // 0锛氬浗鏍囪澶囷紝1锛氭帹娴佽澶囷紝2锛氭媺娴佷唬鐞?
    //    filters.put("groupDeviceId", null);// 0锛氬浗鏍囪澶囷紝1锛氭帹娴佽澶囷紝2锛氭媺娴佷唬鐞?
    JSONObject set = new JSONObject();
    set.put("apiKey", API_KEY);
    Map<String, Object> auth = new HashMap<>();
    filters.put("auth", set);
    R<?> result = wvpDeviceService.listChannels(DEVICE_ID, filters);
    printResult("閫氶亾鍒楄〃鏌ヨ", result);
  }

  @Test
  public void testStartPreview() {
    System.out.println("\n>>> 娴嬭瘯鐩存挱寮€濮?);

    JSONObject data = new JSONObject();
    data.put("endpoint", WVP_BASE_URL);
    data.set("channelId", CHANNEL_ID);
    data.set("protocol", "flv"); // 浼樺厛鍗忚
    data.set("token", API_KEY);
    WvpDownRequest request = createWvpRequest(DEVICE_ID, data);
    R<?> result = wvpDeviceService.startPreview(request);
    printResult("鐩存挱寮€濮?, result);

    if (result.isSuccess()) {
      System.out.println("\n鎾斁鍦板潃宸茶幏鍙栵紝鍙敤浜?jessibuca 鎾斁鍣細");
      JSONObject resultData = JSONUtil.parseObj(result.getData());
      JSONObject urls = resultData.getJSONObject("urls");
      if (urls != null) {
        System.out.println("FLV: " + urls.getStr("flv"));
        System.out.println("HLS: " + urls.getStr("hls"));
        System.out.println("浼樺厛鍗忚: " + resultData.getStr("prefer"));
      }
    }
  }

  @Test
  public void testStopPreview() {
    System.out.println("\n>>> 娴嬭瘯鐩存挱鍋滄");

    JSONObject data = new JSONObject();
    data.set("channelId", CHANNEL_ID);

    WvpDownRequest request = createWvpRequest(DEVICE_ID, data);
    R<?> result = wvpDeviceService.stopPreview(request);
    printResult("鐩存挱鍋滄", result);
  }

  @Test
  public void testPtzControl() {
    System.out.println("\n>>> 娴嬭瘯浜戝彴鎺у埗");

    // 娴嬭瘯鍚戝乏杞?    JSONObject dataLeft = new JSONObject();
    dataLeft.set("channelId", CHANNEL_ID);
    dataLeft.set("command", "left");
    dataLeft.set("speed", 50);

    WvpDownRequest requestLeft = createWvpRequest(DEVICE_ID, dataLeft);
    R<?> resultLeft = wvpDeviceService.ptzControl(requestLeft);
    printResult("浜戝彴鎺у埗-宸﹁浆", resultLeft);

    // 寤舵椂
    try {
      Thread.sleep(2000);
    } catch (InterruptedException e) {
    }

    // 娴嬭瘯鍋滄
    JSONObject dataStop = new JSONObject();
    dataStop.set("channelId", CHANNEL_ID);
    dataStop.set("command", "stop");
    dataStop.set("speed", 0);

    WvpDownRequest requestStop = createWvpRequest(DEVICE_ID, dataStop);
    R<?> resultStop = wvpDeviceService.ptzControl(requestStop);
    printResult("浜戝彴鎺у埗-鍋滄", resultStop);
  }

  @Test
  public void testQueryPresets() {
    System.out.println("\n>>> 娴嬭瘯棰勭疆浣嶆煡璇?);

    JSONObject data = new JSONObject();
    data.set("channelId", CHANNEL_ID);
    data.set("timeout", 15);

    WvpDownRequest request = createWvpRequest(DEVICE_ID, data);
    R<?> result = wvpDeviceService.queryPresets(request);
    printResult("棰勭疆浣嶆煡璇?, result);
  }

  @Test
  public void testSnapshot() {
    System.out.println("\n>>> 娴嬭瘯鎶撴媿");

    JSONObject data = new JSONObject();
    data.set("channelId", CHANNEL_ID);
    data.set("mark", "abc" + RandomUtil.randomString(3));

    WvpDownRequest request = createWvpRequest(DEVICE_ID, data);
    R<?> result = wvpDeviceService.snapshot(request);
    printResult("鎶撴媿", result);

    if (result.isSuccess()) {
      JSONObject resultData = JSONUtil.parseObj(result.getData());
      System.out.println("\n鎶撴媿鍥剧墖URL: " + resultData.getStr("snapshotUrl"));
    }
  }

  @Test
  public void testStartPlayback() {
    System.out.println("\n>>> 娴嬭瘯鍘嗗彶鍥炴斁");

    // 鏌ヨ鏈€杩?灏忔椂鐨勫綍鍍?    long endTime = System.currentTimeMillis() / 1000;
    long startTime = endTime - 3600; // 1灏忔椂鍓?
    JSONObject data = new JSONObject();
    data.set("channelId", CHANNEL_ID);
    data.set("startTime", startTime);
    data.set("endTime", endTime);

    WvpDownRequest request = createWvpRequest(DEVICE_ID, data);
    R<?> result = wvpDeviceService.startPlayback(request);
    printResult("鍘嗗彶鍥炴斁", result);

    if (result.isSuccess()) {
      System.out.println("\n鍥炴斁鍦板潃宸茶幏鍙栵細");
      JSONObject resultData = JSONUtil.parseObj(result.getData());
      JSONObject urls = resultData.getJSONObject("urls");
      if (urls != null) {
        System.out.println("FLV: " + urls.getStr("flv"));
        System.out.println("HLS: " + urls.getStr("hls"));
      }
    }
  }

  /** 瀹屾暣娴佺▼娴嬭瘯锛氳澶囧垪琛?-> 閫氶亾鍒楄〃 -> 鐩存挱 -> 浜戝彴 -> 鍋滄 */
  @Test
  public void testCompleteFlow() {
    System.out.println("\n========== 瀹屾暣娴佺▼娴嬭瘯 ==========");

    // 1. 鏌ヨ璁惧鍒楄〃
    System.out.println("\n姝ラ1: 鏌ヨ璁惧鍒楄〃");
    Map<String, Object> filters = new HashMap<>();
    filters.put("endpoint", WVP_BASE_URL);
    filters.put("limit", 5);
    R<?> devicesResult = wvpDeviceService.listDevices(INSTANCE_KEY, filters);
    printResult("璁惧鍒楄〃", devicesResult);

    // 2. 鏌ヨ閫氶亾鍒楄〃
    System.out.println("\n姝ラ2: 鏌ヨ閫氶亾鍒楄〃");
    Map<String, Object> channelFilters = new HashMap<>();
    channelFilters.put("endpoint", WVP_BASE_URL);
    channelFilters.put("limit", 5);
    R<?> channelsResult = wvpDeviceService.listChannels(DEVICE_ID, channelFilters);
    printResult("閫氶亾鍒楄〃", channelsResult);

    // 3. 寮€濮嬬洿鎾?    System.out.println("\n姝ラ3: 寮€濮嬬洿鎾?);
    JSONObject previewData = new JSONObject();
    previewData.set("channelId", CHANNEL_ID);
    previewData.set("protocol", "flv");
    WvpDownRequest previewRequest = createWvpRequest(DEVICE_ID, previewData);
    R<?> previewResult = wvpDeviceService.startPreview(previewRequest);
    printResult("寮€濮嬬洿鎾?, previewResult);

    if (previewResult.isSuccess()) {
      // 4. 浜戝彴鎺у埗
      System.out.println("\n姝ラ4: 浜戝彴鎺у埗锛堝悜鍙宠浆2绉掞級");
      JSONObject ptzData = new JSONObject();
      ptzData.set("channelId", CHANNEL_ID);
      ptzData.set("command", "right");
      ptzData.set("speed", 50);
      WvpDownRequest ptzRequest = createWvpRequest(DEVICE_ID, ptzData);
      R<?> ptzResult = wvpDeviceService.ptzControl(ptzRequest);
      printResult("浜戝彴鎺у埗", ptzResult);

      try {
        Thread.sleep(2000);
      } catch (InterruptedException e) {
      }

      // 5. 鍋滄浜戝彴
      System.out.println("\n姝ラ5: 鍋滄浜戝彴");
      JSONObject stopPtzData = new JSONObject();
      stopPtzData.set("channelId", CHANNEL_ID);
      stopPtzData.set("command", "stop");
      stopPtzData.set("speed", 0);
      WvpDownRequest stopPtzRequest = createWvpRequest(DEVICE_ID, stopPtzData);
      wvpDeviceService.ptzControl(stopPtzRequest);

      // 6. 鍋滄鐩存挱
      System.out.println("\n姝ラ6: 鍋滄鐩存挱");
      JSONObject stopData = new JSONObject();
      stopData.set("channelId", CHANNEL_ID);
      WvpDownRequest stopRequest = createWvpRequest(DEVICE_ID, stopData);
      R<?> stopResult = wvpDeviceService.stopPreview(stopRequest);
      printResult("鍋滄鐩存挱", stopResult);
    }

    System.out.println("\n========== 娴佺▼娴嬭瘯瀹屾垚 ==========");
  }
}

