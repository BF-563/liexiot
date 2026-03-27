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

package cn.universal.rule.rulego.client;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpStatus;
import cn.hutool.json.JSONUtil;
import cn.universal.rule.rulego.model.RulegoApiResponse;
import cn.universal.rule.rulego.model.RulegoChainInfo;
import cn.universal.rule.rulego.model.RulegoChainListResponse;
import cn.universal.rule.rulego.model.RulegoChainResponse;
import cn.universal.rule.rulego.model.RulegoSaveRequest;
import cn.universal.rule.rulego.model.RulegoSuccessResponse;
import cn.universal.rule.rulego.model.RulegoTriggerRequest;
import cn.universal.rule.rulego.model.RulegoTriggerResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * rulego API瀹㈡埛绔?- 鍩轰簬Hutool瀹炵幇
 *
 * @author gitee.com/LiexIoT
 * @since 2025/01/15
 */
@Slf4j
@Component
public class RulegoApiClient {

  @Value("${rulego.api.base-url:http://localhost:9090}")
  private String baseUrl;

  @Value("${rulego.web.base-url:http://rule.192886.xyz:81/#}")
  private String webUrl;

  @Value("${rulego.api.token:}")
  private String token;

  /**
   * 淇濆瓨瑙勫垯閾惧熀纭€淇℃伅
   *
   * @param request 淇濆瓨璇锋眰
   * @return 鍝嶅簲缁撴灉
   */
  public RulegoApiResponse<RulegoSuccessResponse> saveChainInfo(RulegoSaveRequest request) {
    String url = baseUrl + "/api/v1/rules/" + request.getId() + "/base";
    return postRequest(url, request, RulegoSuccessResponse.class);
  }

  /**
   * 鑾峰彇瑙勫垯閾惧垪琛?   *
   * @return 瑙勫垯閾惧垪琛ㄥ搷搴?   */
  public RulegoApiResponse<RulegoChainListResponse> getChainList() {
    String url = baseUrl + "/api/v1/rules";
    return getRequest(url, RulegoChainListResponse.class);
  }

  /**
   * 鑾峰彇瑙勫垯閾捐鎯?   *
   * @param chainId 瑙勫垯閾綢D
   * @return 瑙勫垯閾捐鎯呭搷搴?   */
  public RulegoApiResponse<RulegoChainInfo> getChainDetail(String chainId) {
    String url = baseUrl + "/api/v1/rules/" + chainId;
    return getRequest(url, RulegoChainInfo.class);
  }

  /**
   * 淇濆瓨瑙勫垯閾綝SL
   *
   * @param chainId 瑙勫垯閾綢D
   * @param dsl DSL鍐呭
   * @return 鍝嶅簲缁撴灉
   */
  public RulegoApiResponse<RulegoChainResponse> saveChainDsl(String chainId, String dsl) {
    String url = baseUrl + "/api/v1/rules/" + chainId;
    return postRequest(url, dsl, RulegoChainResponse.class);
  }

  /**
   * 閮ㄧ讲瑙勫垯閾?   *
   * @param chainId 瑙勫垯閾綢D
   * @return 鍝嶅簲缁撴灉
   */
  public RulegoApiResponse<RulegoSuccessResponse> deployChain(String chainId) {
    String url = baseUrl + "/api/v1/rules/" + chainId + "/operate/start";
    return postRequest(url, null, RulegoSuccessResponse.class);
  }

  /**
   * 鍋滄瑙勫垯閾?   *
   * @param chainId 瑙勫垯閾綢D
   * @return 鍝嶅簲缁撴灉
   */
  public RulegoApiResponse<RulegoSuccessResponse> stopChain(String chainId) {
    String url = baseUrl + "/api/v1/rules/" + chainId + "/operate/stop";
    return postRequest(url, null, RulegoSuccessResponse.class);
  }

  /**
   * 鍒犻櫎瑙勫垯閾?   *
   * @param chainId 瑙勫垯閾綢D
   * @return 鍝嶅簲缁撴灉
   */
  public RulegoApiResponse<RulegoSuccessResponse> deleteChain(String chainId) {
    String url = baseUrl + "/api/v1/rules/" + chainId;
    return deleteRequest(url, RulegoSuccessResponse.class);
  }

  /**
   * 瑙﹀彂瑙勫垯閾炬墽琛岋紙鍚屾锛?   *
   * @param request 瑙﹀彂璇锋眰
   * @return 鎵ц缁撴灉
   */
  public RulegoApiResponse<RulegoTriggerResponse> triggerChainSync(RulegoTriggerRequest request) {
    String url = baseUrl + "/api/v1/rules/" + request.getChainId() + "/trigger";
    return postRequest(url, request, RulegoTriggerResponse.class);
  }

  /**
   * 瑙﹀彂瑙勫垯閾炬墽琛岋紙寮傛锛?   *
   * @param request 瑙﹀彂璇锋眰
   * @return 鍝嶅簲缁撴灉
   */
  public RulegoApiResponse<RulegoChainResponse> triggerChainAsync(RulegoTriggerRequest request) {
    String url = baseUrl + "/api/v1/rules/" + request.getChainId() + "/trigger/async";
    return postRequest(url, request, RulegoChainResponse.class);
  }

  /**
   * 鑾峰彇璁捐鍣║RL
   *
   * @param chainId 瑙勫垯閾綢D
   * @return 璁捐鍣║RL
   */
  public String getDesignerUrl(String chainId) {
    return webUrl + chainId;
  }

  /**
   * GET璇锋眰 - 鍩轰簬Hutool瀹炵幇
   *
   * @param url 璇锋眰URL
   * @param dataType 鏁版嵁绫诲瀷
   * @param <T> 鏁版嵁绫诲瀷娉涘瀷
   * @return 缁熶竴鍝嶅簲缁撴灉
   */
  private <T> RulegoApiResponse<T> getRequest(String url, Class<T> dataType) {
    log.debug("鍙戦€丟ET璇锋眰: {}", url);

    try {
      HttpRequest request = HttpRequest.get(url).header("Content-Type", "application/json");

      // 娣诲姞璁よ瘉澶?      if (StrUtil.isNotBlank(token)) {
        request.header("Authorization", "Bearer " + token);
      }

      HttpResponse response = request.execute();
      log.debug("GET璇锋眰鍝嶅簲鐘舵€佺爜: {}", response.getStatus());

      return handleResponse(response, dataType);
    } catch (Exception e) {
      log.error("GET璇锋眰澶辫触: {}, 閿欒: {}", url, e.getMessage(), e);
      return RulegoApiResponse.error(e.getMessage());
    }
  }

  /**
   * POST璇锋眰 - 鍩轰簬Hutool瀹炵幇
   *
   * @param url 璇锋眰URL
   * @param requestBody 璇锋眰浣?   * @param dataType 鏁版嵁绫诲瀷
   * @param <T> 鏁版嵁绫诲瀷娉涘瀷
   * @return 缁熶竴鍝嶅簲缁撴灉
   */
  private <T> RulegoApiResponse<T> postRequest(String url, Object requestBody, Class<T> dataType) {
    log.debug("鍙戦€丳OST璇锋眰: {}, 璇锋眰浣? {}", url, requestBody);

    try {
      HttpRequest request = HttpRequest.post(url).header("Content-Type", "application/json");

      // 娣诲姞璁よ瘉澶?      if (StrUtil.isNotBlank(token)) {
        request.header("Authorization", "Bearer " + token);
      }

      // 璁剧疆璇锋眰浣?      if (requestBody != null) {
        if (requestBody instanceof String) {
          request.body((String) requestBody);
        } else {
          request.body(JSONUtil.toJsonStr(requestBody));
        }
      }

      HttpResponse response = request.execute();
      log.debug("POST璇锋眰鍝嶅簲鐘舵€佺爜: {}", response.getStatus());

      return handleResponse(response, dataType);
    } catch (Exception e) {
      log.error("POST璇锋眰澶辫触: {}, 閿欒: {}", url, e.getMessage(), e);
      return RulegoApiResponse.error(e.getMessage());
    }
  }

  /**
   * DELETE璇锋眰 - 鍩轰簬Hutool瀹炵幇
   *
   * @param url 璇锋眰URL
   * @param dataType 鏁版嵁绫诲瀷
   * @param <T> 鏁版嵁绫诲瀷娉涘瀷
   * @return 缁熶竴鍝嶅簲缁撴灉
   */
  private <T> RulegoApiResponse<T> deleteRequest(String url, Class<T> dataType) {
    log.debug("鍙戦€丏ELETE璇锋眰: {}", url);

    try {
      HttpRequest request = HttpRequest.delete(url).header("Content-Type", "application/json");

      // 娣诲姞璁よ瘉澶?      if (StrUtil.isNotBlank(token)) {
        request.header("Authorization", "Bearer " + token);
      }

      HttpResponse response = request.execute();
      log.debug("DELETE璇锋眰鍝嶅簲鐘舵€佺爜: {}", response.getStatus());

      return handleResponse(response, dataType);
    } catch (Exception e) {
      log.error("DELETE璇锋眰澶辫触: {}, 閿欒: {}", url, e.getMessage(), e);
      return RulegoApiResponse.error(e.getMessage());
    }
  }

  /**
   * 澶勭悊HTTP鍝嶅簲
   *
   * @param response HTTP鍝嶅簲
   * @param <T> 鍝嶅簲绫诲瀷娉涘瀷
   * @return 澶勭悊鍚庣殑鍝嶅簲瀵硅薄
   */
  @SuppressWarnings("unchecked")
  private <T> RulegoApiResponse<T> handleResponse(HttpResponse response, Class<T> dataType) {
    int statusCode = response.getStatus();
    String responseBody = response.body();

    log.debug("鍝嶅簲鐘舵€佺爜: {}, 鍝嶅簲浣? {}", statusCode, responseBody);

    // HTTP 200琛ㄧず鎴愬姛
    if (statusCode == HttpStatus.HTTP_OK) {
      // 鏈夊搷搴斾綋锛岀洿鎺ヨВ鏋?      if (StrUtil.isNotBlank(responseBody)) {
        try {
          T data;
          // 鏍规嵁涓嶅悓鐨勬暟鎹被鍨嬭繘琛岀壒娈婂鐞?          if (RulegoChainListResponse.class.equals(dataType)) {
            data = (T) handleChainListResponse(responseBody);
          } else if (RulegoChainInfo.class.equals(dataType)) {
            data = (T) handleChainInfoResponse(responseBody);
          } else {
            // 鍏朵粬绫诲瀷鐩存帴瑙ｆ瀽JSON
            data = JSONUtil.toBean(responseBody, dataType);
          }
          return RulegoApiResponse.success(data, "鎿嶄綔鎴愬姛");
        } catch (Exception e) {
          log.warn("鍝嶅簲浣撹В鏋愬け璐? {}, 閿欒: {}", responseBody, e.getMessage());
          return RulegoApiResponse.error("鍝嶅簲瑙ｆ瀽澶辫触: " + e.getMessage());
        }
      } else {
        // 娌℃湁鍝嶅簲浣擄紝鍒涘缓榛樿鎴愬姛鍝嶅簲
        log.debug("鍝嶅簲浣撲负绌猴紝鍒涘缓榛樿鎴愬姛鍝嶅簲");
        return RulegoApiResponse.success(null, "鎿嶄綔鎴愬姛");
      }
    } else {
      // 闈?00鐘舵€佺爜锛屽垱寤洪敊璇搷搴?      String errorMessage =
          StrUtil.isNotBlank(responseBody) ? responseBody : "HTTP閿欒: " + statusCode;
      log.warn("HTTP閿欒: 鐘舵€佺爜={}, 閿欒淇℃伅={}", statusCode, errorMessage);
      return RulegoApiResponse.error(errorMessage);
    }
  }

  /**
   * 澶勭悊瑙勫垯閾捐鎯呭搷搴?   *
   * @param responseBody 鍝嶅簲浣?   * @return 杞崲鍚庣殑鍝嶅簲瀵硅薄
   */
  private RulegoChainInfo handleChainInfoResponse(String responseBody) {
    try {
      log.debug("寮€濮嬪鐞嗚鍒欓摼璇︽儏鍝嶅簲: {}", responseBody);

      // 瑙ｆ瀽鍘熷鍝嶅簲
      var jsonObject = JSONUtil.parseObj(responseBody);

      // RuleGo杩斿洖鏈変袱绉嶅彲鑳界粨鏋勶細
      // 1) 鎵佸钩缁撴瀯: { id, name, root, disabled, additionalInfo, dsl? }
      // 2) 宓屽缁撴瀯: { ruleChain: { id, name, root, disabled, additionalInfo }, metadata: {...} }
      var hasNestedRuleChain = jsonObject.containsKey("ruleChain");
      var ruleChainObj = hasNestedRuleChain ? jsonObject.getJSONObject("ruleChain") : jsonObject;

      log.debug("瑙ｆ瀽瑙勫垯閾捐鎯? {}", ruleChainObj.getStr("id"));

      // 鑾峰彇additionalInfo瀵硅薄锛屽鏋滀笉瀛樺湪鍒欏垱寤虹┖瀵硅薄
      var additionalInfo = ruleChainObj.getJSONObject("additionalInfo");
      if (additionalInfo == null) {
        additionalInfo = JSONUtil.createObj();
      }

      // dsl锛氫负淇濊瘉鍚屾DSL瀹屾暣鎬э紝杩欓噷灏嗘暣涓繑鍥炰綋浣滀负DSL淇濆瓨
      // 杩欐牱鑳藉淇濈暀 ruleChain + metadata 鐨勫畬鏁寸粨鏋?      String dsl = JSONUtil.toJsonStr(jsonObject);

      // 鍒涘缓RulegoChainInfo瀵硅薄
      var chainInfo =
          cn.universal.rule.rulego.model.RulegoChainInfo.builder()
              .id(ruleChainObj.getStr("id"))
              .name(ruleChainObj.getStr("name"))
              .root(ruleChainObj.getBool("root", false))
              .description(additionalInfo.getStr("description", ""))
              .status(ruleChainObj.getBool("disabled", false) ? "disabled" : "enabled")
              .createTime(additionalInfo.getStr("createTime", ""))
              .updateTime(additionalInfo.getStr("updateTime", ""))
              .dsl(dsl)
              .build();

      log.debug("鎴愬姛杞崲瑙勫垯閾捐鎯? {}", chainInfo.getId());

      return chainInfo;
    } catch (Exception e) {
      log.error("澶勭悊瑙勫垯閾捐鎯呭搷搴斿け璐? {}", e.getMessage(), e);
      throw new RuntimeException("澶勭悊瑙勫垯閾捐鎯呭搷搴斿け璐? " + e.getMessage());
    }
  }

  /**
   * 澶勭悊瑙勫垯閾惧垪琛ㄥ搷搴?RuleGo API杩斿洖鐨勬牸寮忔槸: {"items": [{"ruleChain": {...}}, ...], "page": 1, "size": 20,
   * "total": 2} 鎴戜滑闇€瑕佽浆鎹负: {"success": true, "message": "success", "code": "200", "data": [...]}
   *
   * @param responseBody 鍝嶅簲浣?   * @return 杞崲鍚庣殑鍝嶅簲瀵硅薄
   */
  private RulegoChainListResponse handleChainListResponse(String responseBody) {
    try {
      log.debug("寮€濮嬪鐞嗚鍒欓摼鍒楄〃鍝嶅簲: {}", responseBody);

      // 瑙ｆ瀽鍘熷鍝嶅簲
      var jsonObject = JSONUtil.parseObj(responseBody);
      var items = jsonObject.getJSONArray("items");

      log.debug("瑙ｆ瀽鍒癷tems鏁扮粍锛岄暱搴? {}", items.size());

      // 杞崲items涓篟ulegoChainInfo鍒楄〃
      var chainInfoList = new java.util.ArrayList<cn.universal.rule.rulego.model.RulegoChainInfo>();

      for (int i = 0; i < items.size(); i++) {
        var item = items.getJSONObject(i);
        var ruleChain = item.getJSONObject("ruleChain");

        log.debug("澶勭悊绗瑊}涓鍒欓摼: {}", i, ruleChain.getStr("id"));

        // 鍒涘缓RulegoChainInfo瀵硅薄
        var chainInfo =
            cn.universal.rule.rulego.model.RulegoChainInfo.builder()
                .id(ruleChain.getStr("id"))
                .name(ruleChain.getStr("name"))
                .root(ruleChain.getBool("root", false))
                .description(ruleChain.getJSONObject("additionalInfo").getStr("description", ""))
                .status(ruleChain.getBool("disabled", false) ? "disabled" : "enabled")
                .createTime(ruleChain.getJSONObject("additionalInfo").getStr("createTime", ""))
                .updateTime(ruleChain.getJSONObject("additionalInfo").getStr("updateTime", ""))
                .build();

        chainInfoList.add(chainInfo);
      }

      log.debug("鎴愬姛杞崲{}涓鍒欓摼淇℃伅", chainInfoList.size());

      // 鍒涘缓鏍囧噯鍝嶅簲鏍煎紡
      var result =
          RulegoChainListResponse.builder()
              .success(true)
              .message("鑾峰彇瑙勫垯閾惧垪琛ㄦ垚鍔?)
              .code("200")
              .data(chainInfoList)
              .build();

      log.debug(
          "鍒涘缓鍝嶅簲瀵硅薄: success={}, message={}, dataSize={}",
          result.isSuccess(),
          result.getMessage(),
          result.getData() != null ? result.getData().size() : 0);

      return result;
    } catch (Exception e) {
      log.error("澶勭悊瑙勫垯閾惧垪琛ㄥ搷搴斿け璐? {}", e.getMessage(), e);
      return RulegoChainListResponse.builder()
          .success(false)
          .message("澶勭悊鍝嶅簲澶辫触: " + e.getMessage())
          .code("500")
          .build();
    }
  }
}

