/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: WVP璁惧鏈嶅姟娴嬭瘯绫? * @Author: gitee.com/LiexIoT
 *
 */
package cn.wvp.protocol.service;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.domain.R;
import cn.wvp.protocol.entity.WvpDownRequest;
import cn.wvp.protocol.service.impl.WvpDeviceServiceImpl;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * WVP璁惧鏈嶅姟鍗曞厓娴嬭瘯
 *
 * <p>浣跨敤璇存槑锛?1. 淇敼 WVP_BASE_URL 涓轰綘鐨?WVP 骞冲彴鍦板潃 2. 淇敼 DEVICE_ID 鍜?CHANNEL_ID 涓虹湡瀹炵殑璁惧涓庨€氶亾ID 3. 杩愯娴嬭瘯鏂规硶楠岃瘉鍚勯」鍔熻兘
 */
public class WvpDeviceServiceTest2 {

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
    // 娣诲姞token閴存潈
    if (API_KEY != null && !API_KEY.isEmpty()) {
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

  /** 鎵撳嵃娴嬭瘯缁撴灉 */
  private void printResult(String testName, String body) {
    System.out.println("\n銆? + testName + "銆?);
    System.out.println("鎴愬姛: " + body);
  }

  @Test
  public void testListDevices() {
    System.out.println("\n>>> 娴嬭瘯璁惧鍒楄〃鏌ヨ");

    Map<String, Object> filters = new HashMap<>();
    filters.put("endpoint", WVP_BASE_URL);
    filters.put("token", API_KEY);
    filters.put("page", 1);
    filters.put("count", 10);

    R<?> result = wvpDeviceService.listDevices(INSTANCE_KEY, filters);
    printResult("璁惧鍒楄〃鏌ヨ", result);
  }

  @Test
  public void testListOrgs() {
    System.out.println("\n>>> 娴嬭瘯缁勭粐鍒楄〃鏌ヨ");

    Map<String, Object> filters = new HashMap<>();
    filters.put("endpoint", WVP_BASE_URL);
    filters.put("token", API_KEY);

    R<?> result = wvpDeviceService.listOrgs(INSTANCE_KEY, filters);
    printResult("缁勭粐鍒楄〃鏌ヨ", result);
  }

  @Test
  public void testListChannels() {
    System.out.println("\n>>> 娴嬭瘯閫氶亾鍒楄〃鏌ヨ");

    Map<String, Object> filters = new HashMap<>();
    filters.put("endpoint", WVP_BASE_URL);
    filters.put("token", API_KEY);
    filters.put("page", 1);
    filters.put("count", 20);

    R<?> result = wvpDeviceService.listChannels(DEVICE_ID, filters);
    printResult("閫氶亾鍒楄〃鏌ヨ", result);
  }

  @Test
  public void testStartPreview() {
    System.out.println("\n>>> 娴嬭瘯鐩存挱寮€濮?);

    JSONObject data = new JSONObject();
    data.set("channelId", CHANNEL_ID);
    data.set("protocol", "flv"); // 浼樺厛鍗忚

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
    long startTime = endTime - 13600; // 1灏忔椂鍓?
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

  @Test
  public void testStopPlayback() {
    System.out.println("\n>>> 娴嬭瘯鍋滄鍥炴斁");

    JSONObject data = new JSONObject();
    data.set("channelId", CHANNEL_ID);

    WvpDownRequest request = createWvpRequest(DEVICE_ID, data);
    R<?> result = wvpDeviceService.stopPlayback(request);
    printResult("鍋滄鍥炴斁", result);
  }

  @Test
  public void testQueryGBRecords() {
    System.out.println("\n>>> 娴嬭瘯鍥芥爣褰曞儚鏌ヨ");

    // 鏌ヨ鏈€杩?4灏忔椂鐨勫浗鏍囧綍鍍?    long endTime = System.currentTimeMillis() / 1000;
    long startTime = endTime - 86400; // 24灏忔椂鍓?
    JSONObject data = new JSONObject();
    data.set("channelId", CHANNEL_ID);
    data.set("startTime",DateUtil.formatDateTime(DateUtil.offset(new Date(), DateField.HOUR,-78)));
    data.set("endTime",  DateUtil.now());

    WvpDownRequest request = createWvpRequest(DEVICE_ID, data);
    R<?> result = wvpDeviceService.queryGBRecords(request);
    printResult("鍥芥爣褰曞儚鏌ヨ", result);
  }

  @Test
  public void testStartGBRecordDownload() {
    System.out.println("\n>>> 娴嬭瘯寮€濮嬩笅杞藉浗鏍囧綍鍍?);

    // 鏌ヨ鏈€杩?灏忔椂鐨勫綍鍍?    long endTime = System.currentTimeMillis() / 1000;
    long startTime = endTime - 3600; // 1灏忔椂鍓?
    JSONObject data = new JSONObject();
    data.set("channelId", CHANNEL_ID);
    data.set("startTime", startTime);
    data.set("endTime", endTime);

    WvpDownRequest request = createWvpRequest(DEVICE_ID, data);
    R<?> result = wvpDeviceService.startGBRecordDownload(request);
    printResult("寮€濮嬩笅杞藉浗鏍囧綍鍍?, result);

    if (result.isSuccess()) {
      JSONObject resultData = JSONUtil.parseObj(result.getData());
      String downloadId = resultData.getStr("downloadId");
      System.out.println("\n涓嬭浇ID: " + downloadId);
      System.out.println("鍙娇鐢ㄦID鏌ヨ涓嬭浇杩涘害鎴栧仠姝笅杞?);
    }
  }

  @Test
  public void testStopGBRecordDownload() {
    System.out.println("\n>>> 娴嬭瘯鍋滄涓嬭浇鍥芥爣褰曞儚");

    JSONObject data = new JSONObject();
    data.set("channelId", CHANNEL_ID);
    data.set("stream", "your_stream_id"); // 闇€瑕佷粠寮€濮嬩笅杞芥帴鍙ｈ幏鍙?
    WvpDownRequest request = createWvpRequest(DEVICE_ID, data);
    R<?> result = wvpDeviceService.stopGBRecordDownload(request);
    printResult("鍋滄涓嬭浇鍥芥爣褰曞儚", result);
  }

  @Test
  public void testGetGBRecordDownloadProgress() {
    System.out.println("\n>>> 娴嬭瘯鏌ヨ鍥芥爣褰曞儚涓嬭浇杩涘害");

    JSONObject data = new JSONObject();
    data.set("channelId", CHANNEL_ID);
    data.set("stream", "your_stream_id"); // 闇€瑕佷粠寮€濮嬩笅杞芥帴鍙ｈ幏鍙?
    WvpDownRequest request = createWvpRequest(DEVICE_ID, data);
    R<?> result = wvpDeviceService.getGBRecordDownloadProgress(request);
    printResult("鏌ヨ鍥芥爣褰曞儚涓嬭浇杩涘害", result);

    if (result.isSuccess()) {
      JSONObject resultData = JSONUtil.parseObj(result.getData());
      System.out.println("\n涓嬭浇杩涘害: " + resultData.getInt("progress") + "%");
    }
  }

  @Test
  public void testQueryCloudRecordDates() {
    System.out.println("\n>>> 娴嬭瘯鏌ヨ浜戠褰曞儚鏃ユ湡鍒楄〃");

    JSONObject data = new JSONObject();
    data.set("app", "rtp");
    data.set("stream", DEVICE_ID + "_" + CHANNEL_ID);

    WvpDownRequest request = createWvpRequest(DEVICE_ID, data);
    R<?> result = wvpDeviceService.queryCloudRecordDates(request);
    printResult("鏌ヨ浜戠褰曞儚鏃ユ湡鍒楄〃", result);
  }

  @Test
  public void testQueryCloudRecords() {
    System.out.println("\n>>> 娴嬭瘯鏌ヨ浜戠褰曞儚鍒楄〃");

    JSONObject data = new JSONObject();
    data.set("app", "rtp");
    data.set("stream", DEVICE_ID + "_" + CHANNEL_ID);
    data.set("page", 1);
    data.set("count", 20);
    data.set("startTime", "2025-11-01 00:00:00");
    data.set("endTime", "2025-11-31 23:59:59");

    WvpDownRequest request = createWvpRequest(DEVICE_ID, data);
    R<?> result = wvpDeviceService.queryCloudRecords(request);
    printResult("鏌ヨ浜戠褰曞儚鍒楄〃", result);
  }

  @Test
  public void testLoadCloudRecord() {
    System.out.println("\n>>> 娴嬭瘯鍔犺浇浜戠褰曞儚鏂囦欢");

    JSONObject data = new JSONObject();
    data.set("app", "rtp");
    data.set("stream", DEVICE_ID + "_" + CHANNEL_ID);
    data.set("cloudRecordId", 64);
    WvpDownRequest request = createWvpRequest(DEVICE_ID, data);
    R<?> result = wvpDeviceService.loadCloudRecord(request);
    printResult("鍔犺浇浜戠褰曞儚鏂囦欢", result);
  }

  @Test
  public void testSeekCloudRecord() {
    System.out.println("\n>>> 娴嬭瘯瀹氫綅浜戠褰曞儚杩涘害");

    JSONObject data = new JSONObject();
    data.set("app", "rtp");
    data.set("stream", DEVICE_ID + "_" + CHANNEL_ID);
    data.set("seek", 60000); // 瀹氫綅鍒?0绉掑

    WvpDownRequest request = createWvpRequest(DEVICE_ID, data);
    R<?> result = wvpDeviceService.seekCloudRecord(request);
    printResult("瀹氫綅浜戠褰曞儚杩涘害", result);
  }

  @Test
  public void testSetCloudRecordSpeed() {
    System.out.println("\n>>> 娴嬭瘯璁剧疆浜戠褰曞儚鍊嶉€?);

    JSONObject data = new JSONObject();
    data.set("app", "rtp");
    data.set("stream", DEVICE_ID + "_" + CHANNEL_ID);
    data.set("speed", 2.0); // 2鍊嶉€熸挱鏀?
    WvpDownRequest request = createWvpRequest(DEVICE_ID, data);
    R<?> result = wvpDeviceService.setCloudRecordSpeed(request);
    printResult("璁剧疆浜戠褰曞儚鍊嶉€?, result);
  }

  /** 瀹屾暣娴佺▼娴嬭瘯锛氳澶囧垪琛?-> 閫氶亾鍒楄〃 -> 鐩存挱 -> 浜戝彴 -> 鍋滄 */
  @Test
  public void testCompleteFlow() {
    System.out.println("\n========== 瀹屾暣娴佺▼娴嬭瘯 ==========");

    // 1. 鏌ヨ璁惧鍒楄〃
    System.out.println("\n姝ラ1: 鏌ヨ璁惧鍒楄〃");
    Map<String, Object> filters = new HashMap<>();
    filters.put("endpoint", WVP_BASE_URL);
    filters.put("token", API_KEY);
    filters.put("page", 1);
    filters.put("count", 5);
    R<?> devicesResult = wvpDeviceService.listDevices(INSTANCE_KEY, filters);
    printResult("璁惧鍒楄〃", devicesResult);

    // 2. 鏌ヨ閫氶亾鍒楄〃
    System.out.println("\n姝ラ2: 鏌ヨ閫氶亾鍒楄〃");
    Map<String, Object> channelFilters = new HashMap<>();
    channelFilters.put("endpoint", WVP_BASE_URL);
    channelFilters.put("token", API_KEY);
    channelFilters.put("page", 1);
    channelFilters.put("count", 5);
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

  /** 瀹屾暣褰曞儚娴佺▼娴嬭瘯锛氬浗鏍囧綍鍍忔煡璇?-> 褰曞儚鍥炴斁 -> 鍋滄鍥炴斁 */
  @Test
  public void testRecordCompleteFlow() {
    System.out.println("\n========== 瀹屾暣褰曞儚娴佺▼娴嬭瘯 ==========");

    long endTime = System.currentTimeMillis() / 1000;
    long startTime = endTime - 86400; // 24灏忔椂鍓?
    // 1. 鏌ヨ鍥芥爣褰曞儚
    System.out.println("\n姝ラ1: 鏌ヨ鍥芥爣褰曞儚");
    JSONObject queryData = new JSONObject();
    queryData.set("channelId", CHANNEL_ID);
    queryData.set("startTime", startTime);
    queryData.set("endTime", endTime);
    WvpDownRequest queryRequest = createWvpRequest(DEVICE_ID, queryData);
    R<?> queryResult = wvpDeviceService.queryGBRecords(queryRequest);
    printResult("鍥芥爣褰曞儚鏌ヨ", queryResult);

    // 2. 寮€濮嬪綍鍍忓洖鏀?    System.out.println("\n姝ラ2: 寮€濮嬪綍鍍忓洖鏀?);
    JSONObject playbackData = new JSONObject();
    playbackData.set("channelId", CHANNEL_ID);
    playbackData.set("startTime", startTime);
    playbackData.set("endTime", endTime);
    WvpDownRequest playbackRequest = createWvpRequest(DEVICE_ID, playbackData);
    R<?> playbackResult = wvpDeviceService.startPlayback(playbackRequest);
    printResult("寮€濮嬪綍鍍忓洖鏀?, playbackResult);

    if (playbackResult.isSuccess()) {
      // 3. 绛夊緟5绉?      try {
        System.out.println("\n绛夊緟5绉?..");
        Thread.sleep(5000);
      } catch (InterruptedException e) {
      }

      // 4. 鍋滄鍥炴斁
      System.out.println("\n姝ラ3: 鍋滄褰曞儚鍥炴斁");
      JSONObject stopData = new JSONObject();
      stopData.set("channelId", CHANNEL_ID);
      WvpDownRequest stopRequest = createWvpRequest(DEVICE_ID, stopData);
      R<?> stopResult = wvpDeviceService.stopPlayback(stopRequest);
      printResult("鍋滄褰曞儚鍥炴斁", stopResult);
    }

    System.out.println("\n========== 褰曞儚娴佺▼娴嬭瘯瀹屾垚 ==========");
  }

  /** 浜戠褰曞儚瀹屾暣娴佺▼娴嬭瘯 */
  @Test
  public void testCloudRecordCompleteFlow() {
    System.out.println("\n========== 浜戠褰曞儚瀹屾暣娴佺▼娴嬭瘯 ==========");

    String app = "rtp";
    String stream = DEVICE_ID + "_" + CHANNEL_ID;

    // 1. 鏌ヨ浜戠褰曞儚鏃ユ湡鍒楄〃
    System.out.println("\n姝ラ1: 鏌ヨ浜戠褰曞儚鏃ユ湡鍒楄〃");
    JSONObject dateData = new JSONObject();
    dateData.set("app", app);
    dateData.set("stream", stream);
    WvpDownRequest dateRequest = createWvpRequest(DEVICE_ID, dateData);
    R<?> dateResult = wvpDeviceService.queryCloudRecordDates(dateRequest);
    printResult("浜戠褰曞儚鏃ユ湡鍒楄〃", dateResult);

    // 2. 鏌ヨ浜戠褰曞儚鍒楄〃
    System.out.println("\n姝ラ2: 鏌ヨ浜戠褰曞儚鍒楄〃");
    JSONObject listData = new JSONObject();
    listData.set("app", app);
    listData.set("stream", stream);
    listData.set("page", 1);
    listData.set("count", 20);
    WvpDownRequest listRequest = createWvpRequest(DEVICE_ID, listData);
    R<?> listResult = wvpDeviceService.queryCloudRecords(listRequest);
    printResult("浜戠褰曞儚鍒楄〃", listResult);

    // 3. 鍔犺浇浜戠褰曞儚鏂囦欢
    System.out.println("\n姝ラ3: 鍔犺浇浜戠褰曞儚鏂囦欢");
    long endTime = System.currentTimeMillis();
    long startTime = endTime - 3600000; // 1灏忔椂鍓?    JSONObject loadData = new JSONObject();
    loadData.set("app", app);
    loadData.set("stream", stream);
    loadData.set("startTime", startTime);
    loadData.set("endTime", endTime);
    WvpDownRequest loadRequest = createWvpRequest(DEVICE_ID, loadData);
    R<?> loadResult = wvpDeviceService.loadCloudRecord(loadRequest);
    printResult("鍔犺浇浜戠褰曞儚鏂囦欢", loadResult);

    if (loadResult.isSuccess()) {
      // 4. 璁剧疆鍊嶉€熸挱鏀?      System.out.println("\n姝ラ4: 璁剧疆2鍊嶉€熸挱鏀?);
      JSONObject speedData = new JSONObject();
      speedData.set("app", app);
      speedData.set("stream", stream);
      speedData.set("speed", 2.0);
      WvpDownRequest speedRequest = createWvpRequest(DEVICE_ID, speedData);
      R<?> speedResult = wvpDeviceService.setCloudRecordSpeed(speedRequest);
      printResult("璁剧疆鍊嶉€熸挱鏀?, speedResult);

      // 5. 瀹氫綅褰曞儚杩涘害
      System.out.println("\n姝ラ5: 瀹氫綅鍒?0绉掑");
      JSONObject seekData = new JSONObject();
      seekData.set("app", app);
      seekData.set("stream", stream);
      seekData.set("seek", 60000); // 60绉?      WvpDownRequest seekRequest = createWvpRequest(DEVICE_ID, seekData);
      R<?> seekResult = wvpDeviceService.seekCloudRecord(seekRequest);
      printResult("瀹氫綅褰曞儚杩涘害", seekResult);
    }

    System.out.println("\n========== 浜戠褰曞儚娴佺▼娴嬭瘯瀹屾垚 ==========");
  }
}

