/*
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 */
package cn.wvp.protocol.util;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

/**
 * 瑙嗛骞冲彴HTTP璇锋眰宸ュ叿绫? */
@Slf4j
public class VideoPlatformHttpUtil {

  private static final int DEFAULT_TIMEOUT = 10000; // 10绉掕秴鏃?
  /**
   * 鎵цGET璇锋眰骞惰繑鍥濲SON缁撴灉锛堣嚜鍔ㄤ粠filters鎻愬彇token锛?   *
   * @param baseUrl 鍩虹URL
   * @param path 鎺ュ彛璺緞
   * @param filters 杩囨护鍙傛暟锛堝寘鍚玹oken锛?   * @return JSON鍝嶅簲瀵硅薄
   */
  public static JSONObject httpGetJson(
      String baseUrl, String path, Map<String, Object> filters) {
    return httpGetJson(baseUrl, path, filters, DEFAULT_TIMEOUT);
  }

  /**
   * 鎵цGET璇锋眰骞惰繑鍥濲SON缁撴灉锛堟敮鎸佽嚜瀹氫箟瓒呮椂锛?   *
   * @param baseUrl 鍩虹URL
   * @param path 鎺ュ彛璺緞
   * @param filters 杩囨护鍙傛暟锛堝寘鍚玹oken鍜屽叾浠栨煡璇㈠弬鏁帮級
   * @param timeout 瓒呮椂鏃堕棿锛堟绉掞級
   * @return JSON鍝嶅簲瀵硅薄
   */
  public static JSONObject httpGetJson(
      String baseUrl,
      String path,
      Map<String, Object> filters,
      int timeout) {
    String url = buildUrl(baseUrl, path);
    HttpRequest request = HttpRequest.get(url).timeout(timeout);

    // 鎻愬彇骞惰缃畉oken
    String token = extractToken(filters);
    if (token != null && !token.isEmpty()) {
      request.header("Access-Token", token);
    }

    // 娣诲姞鏌ヨ鍙傛暟锛堟帓闄oken鍜宔ndpoint/auth绛夊厓鏁版嵁锛?    Map<String, Object> params = buildQueryParams(filters);
    if (!params.isEmpty()) {
      request.form(params);
    }

    try {
      log.info("HTTP GET璇锋眰: URL={}, params={}", url, filters);
      HttpResponse response = request.execute();
      String body = response.body();
      log.info("x`HTTP GET鍝嶅簲: status={}, body={}", response.getStatus(), body);

      if (body == null || body.isEmpty()) {
        return buildErrorResponse("鍝嶅簲浣撲负绌?);
      }
      return JSONUtil.parseObj(body);
    } catch (Exception e) {
      log.error("HTTP GET璇锋眰澶辫触: URL={}, error={}", url, e.getMessage(), e);
      return buildErrorResponse(e.getMessage());
    }
  }

  /**
   * 鎵цPOST璇锋眰骞惰繑鍥濲SON缁撴灉锛堣嚜鍔ㄤ粠filters鎻愬彇token锛?   *
   * @param baseUrl 鍩虹URL
   * @param path 鎺ュ彛璺緞
   * @param body 璇锋眰浣擄紙JSON锛?   * @param filters 杩囨护鍙傛暟锛堝寘鍚玹oken锛?   * @return JSON鍝嶅簲瀵硅薄
   */
  public static JSONObject httpPostJson(
      String baseUrl, String path, JSONObject body, Map<String, Object> filters) {
    return httpPostJson(baseUrl, path, body, filters, DEFAULT_TIMEOUT);
  }

  /**
   * 鎵цPOST璇锋眰骞惰繑鍥濲SON缁撴灉锛堟敮鎸佽嚜瀹氫箟瓒呮椂锛?   *
   * @param baseUrl 鍩虹URL
   * @param path 鎺ュ彛璺緞
   * @param body 璇锋眰浣擄紙JSON锛?   * @param filters 杩囨护鍙傛暟锛堝寘鍚玹oken锛?   * @param timeout 瓒呮椂鏃堕棿锛堟绉掞級
   * @return JSON鍝嶅簲瀵硅薄
   */
  public static JSONObject httpPostJson(
      String baseUrl, String path, JSONObject body, Map<String, Object> filters, int timeout) {
    String url = buildUrl(baseUrl, path);
    HttpRequest request = HttpRequest.post(url).timeout(timeout);

    // 鎻愬彇骞惰缃畉oken
    String token = extractToken(filters);
    if (token != null && !token.isEmpty()) {
      request.header("Access-Token", token);
    }

    // 璁剧疆璇锋眰浣?    if (body != null) {
      request.body(body.toString()).contentType("application/json");
    }

    try {
      log.debug("HTTP POST璇锋眰: URL={}, body={}", url, body);
      HttpResponse response = request.execute();
      String responseBody = response.body();
      log.debug("HTTP POST鍝嶅簲: status={}, body={}", response.getStatus(), responseBody);

      if (responseBody == null || responseBody.isEmpty()) {
        return buildErrorResponse("鍝嶅簲浣撲负绌?);
      }
      return JSONUtil.parseObj(responseBody);
    } catch (Exception e) {
      log.error("HTTP POST璇锋眰澶辫触: URL={}, error={}", url, e.getMessage(), e);
      return buildErrorResponse(e.getMessage());
    }
  }

  /**
   * 鏋勫缓瀹屾暣URL
   */
  private static String buildUrl(String baseUrl, String path) {
    String url = baseUrl;
    if (!url.endsWith("/")) {
      url += "/";
    }
    if (path.startsWith("/")) {
      path = path.substring(1);
    }
    return url + path;
  }

  /**
   * 鏋勫缓閿欒鍝嶅簲
   */
  private static JSONObject buildErrorResponse(String errorMsg) {
    JSONObject error = new JSONObject();
    error.set("error", errorMsg);
    error.set("success", false);
    return error;
  }

  /**
   * 妫€鏌ュ搷搴旀槸鍚﹀寘鍚敊璇?   */
  public static boolean hasError(JSONObject response) {
    if (response == null) {
      return true;
    }
    // 妫€鏌rror瀛楁
    if (response.containsKey("error")) {
      return true;
    }
    // 妫€鏌ode瀛楁锛堥潪0琛ㄧず閿欒锛?    if (response.containsKey("code")) {
      Integer code = response.getInt("code");
      return code != null && code != 0;
    }
    // 妫€鏌uccess瀛楁
    if (response.containsKey("success")) {
      Boolean success = response.getBool("success");
      return success == null || !success;
    }
    return false;
  }

  /**
   * 鑾峰彇閿欒娑堟伅
   */
  public static String getErrorMessage(JSONObject response) {
    if (response == null) {
      return "鍝嶅簲涓虹┖";
    }
    if (response.containsKey("error")) {
      return response.getStr("error");
    }
    if (response.containsKey("msg")) {
      return response.getStr("msg");
    }
    if (response.containsKey("message")) {
      return response.getStr("message");
    }
    if (response.containsKey("errMsg")) {
      return response.getStr("errMsg");
    }
    return "鏈煡閿欒";
  }

  /**
   * 浠巉ilters涓彁鍙杢oken
   * 浼樺厛浠巘oken瀛楁鑾峰彇锛屽叾娆′粠auth瀛楁瑙ｆ瀽
   */
  private static String extractToken(Map<String, Object> filters) {
    if (filters == null) {
      return null;
    }
    
    // 浼樺厛浣跨敤token瀛楁
    Object tokenObj = filters.get("token");
    if (tokenObj != null) {
      return String.valueOf(tokenObj);
    }
    
    // 鍏煎鏃х殑auth瀛楁锛圝SON鏍煎紡锛?    Object authObj = filters.get("auth");
    if (authObj != null) {
      try {
        String authStr = String.valueOf(authObj);
        if (authStr.startsWith("{")) {
          JSONObject authJson = JSONUtil.parseObj(authStr);
          if (authJson.containsKey("apiKey")) {
            return authJson.getStr("apiKey");
          }
          if (authJson.containsKey("token")) {
            return authJson.getStr("token");
          }
        } else {
          // 鐩存帴鏄痶oken瀛楃涓?          return authStr;
        }
      } catch (Exception e) {
        log.warn("瑙ｆ瀽auth瀛楁澶辫触: {}", e.getMessage());
      }
    }
    
    return null;
  }

  /**
   * 鏋勫缓鏌ヨ鍙傛暟锛堟帓闄ゅ厓鏁版嵁瀛楁锛?   */
  private static Map<String, Object> buildQueryParams(Map<String, Object> filters) {
    Map<String, Object> params = new java.util.HashMap<>();
    if (filters == null) {
      return params;
    }
    
    // 鎺掗櫎鐨勫厓鏁版嵁瀛楁
    java.util.Set<String> excludeKeys = new java.util.HashSet<>();
    excludeKeys.add("endpoint");
    excludeKeys.add("auth");
    excludeKeys.add("token");
    excludeKeys.add("baseUrl");
    excludeKeys.add("apiKey");
    
    for (Map.Entry<String, Object> entry : filters.entrySet()) {
      if (!excludeKeys.contains(entry.getKey()) && entry.getValue() != null) {
        params.put(entry.getKey(), entry.getValue());
      }
    }
    
    return params;
  }
}

