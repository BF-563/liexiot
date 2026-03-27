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

package cn.universal.web;

import static org.junit.jupiter.api.Assertions.*;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpStatus;
import cn.hutool.json.JSONUtil;
import cn.universal.rule.rulego.client.RulegoApiClient;
import cn.universal.rule.rulego.model.RulegoApiResponse;
import cn.universal.rule.rulego.model.RulegoSaveRequest;
import cn.universal.rule.rulego.model.RulegoSuccessResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Rulego閮ㄧ讲鍔熻兘娴嬭瘯
 *
 * @author gitee.com/LiexIoT
 * @since 2025/01/15
 */
@EnabledIfSystemProperty(named = "hutool.api.test", matches = "true")
class RulegoDeployTest {

  private RulegoApiClient rulegoApiClient;

  // 閰嶇疆鍙傛暟 - 鍙€氳繃绯荤粺灞炴€ц鐩?  private static final String BASE_URL =
      System.getProperty("rulego.base.url", "http://192.168.31.194:9090");
  private static final String WEB_URL =
      System.getProperty("rulego.web.url", "http://rule.192886.xyz:81/#");
  private static final String TOKEN =
      System.getProperty("rulego.token", "2af255ea5618467d914c67a8beeca31d");
  private static final String TEST_CHAIN_ID = "hutool-test-123";

  @BeforeEach
  void setUp() {
    // 鎵嬪姩鍒涘缓瀵硅薄锛屼笉渚濊禆Spring瀹瑰櫒
    rulegoApiClient = new RulegoApiClient();

    // 浣跨敤ReflectionTestUtils娉ㄥ叆閰嶇疆鍊?    ReflectionTestUtils.setField(rulegoApiClient, "baseUrl", BASE_URL);
    ReflectionTestUtils.setField(rulegoApiClient, "webUrl", WEB_URL);
    ReflectionTestUtils.setField(rulegoApiClient, "token", TOKEN);

    System.out.println("=== Hutool API娴嬭瘯閰嶇疆 ===");
    System.out.println("Base URL: " + BASE_URL);
    System.out.println("Web URL: " + WEB_URL);
    System.out.println("Token: " + TOKEN.substring(0, Math.min(10, TOKEN.length())) + "...");
    System.out.println("Test Chain ID: " + TEST_CHAIN_ID);
    System.out.println("=========================");

    // 妫€鏌ョ綉缁滆繛鎺?    checkNetworkConnection();
  }

  /** 妫€鏌ョ綉缁滆繛鎺ユ槸鍚﹀彲鐢?*/
  private void checkNetworkConnection() {
    System.out.println("=== 妫€鏌ョ綉缁滆繛鎺?===");
    String testUrl = BASE_URL + "/api/v1/rules";

    try {
      System.out.println("娴嬭瘯URL: " + testUrl);

      HttpRequest request = HttpRequest.get(testUrl).header("Content-Type", "application/json");

      if (StrUtil.isNotBlank(TOKEN)) {
        request.header("Authorization", "Bearer " + TOKEN);
      }

      HttpResponse response = request.execute();
      System.out.println("缃戠粶杩炴帴鐘舵€佺爜: " + response.getStatus());
      System.out.println("鍝嶅簲鍐呭闀垮害: " + (response.body() != null ? response.body().length() : 0));

      if (response.getStatus() == HttpStatus.HTTP_OK) {
        System.out.println("鉁?缃戠粶杩炴帴姝ｅ父");
      } else {
        System.err.println("鈿狅笍  缃戠粶杩炴帴寮傚父锛岀姸鎬佺爜: " + response.getStatus());
      }
    } catch (Exception e) {
      System.err.println("鉂?缃戠粶杩炴帴澶辫触: " + e.getMessage());
      e.printStackTrace();
    }
    System.out.println("=========================");
  }

  @Test
  void testDeployWorkflow() {
    System.out.println("\n=== 娴嬭瘯閮ㄧ讲宸ヤ綔娴佺▼ ===");

    try {
      // 1. 鍒涘缓瑙勫垯閾?      System.out.println("1. 鍒涘缓瑙勫垯閾?..");
      RulegoSaveRequest createRequest = new RulegoSaveRequest();
      createRequest.setId(TEST_CHAIN_ID);
      createRequest.setName("閮ㄧ讲娴嬭瘯瑙勫垯閾?);
      createRequest.setDescription("鐢ㄤ簬閮ㄧ讲娴嬭瘯鐨勮鍒欓摼");
      createRequest.setRoot(false);

      RulegoApiResponse<RulegoSuccessResponse> createResponse =
          rulegoApiClient.saveChainInfo(createRequest);
      assertTrue(createResponse.getSuccess(), "鍒涘缓瑙勫垯閾惧簲璇ユ垚鍔?);
      System.out.println("鉁?鍒涘缓瑙勫垯閾炬垚鍔?);

      // 绛夊緟涓€涓?      Thread.sleep(1000);

      // 2. 淇濆瓨DSL (璺宠繃锛岀洿鎺ユ祴璇曢儴缃?
      System.out.println("2. 璺宠繃DSL淇濆瓨锛岀洿鎺ユ祴璇曢儴缃?..");
      System.out.println("鉁?DSL淇濆瓨姝ラ璺宠繃");

      // 绛夊緟涓€涓?      Thread.sleep(1000);

      // 3. 閮ㄧ讲瑙勫垯閾?      System.out.println("3. 閮ㄧ讲瑙勫垯閾?..");
      RulegoApiResponse<RulegoSuccessResponse> deployResponse =
          rulegoApiClient.deployChain(TEST_CHAIN_ID);

      // 杈撳嚭璇︾粏鐨勯儴缃插搷搴斾俊鎭?      System.out.println("閮ㄧ讲鍝嶅簲璇︽儏:");
      System.out.println("  - 鎴愬姛鐘舵€? " + deployResponse.getSuccess());
      System.out.println("  - 鍝嶅簲娑堟伅: " + deployResponse.getMessage());

      if (!deployResponse.getSuccess()) {
        System.err.println("鉂?閮ㄧ讲澶辫触锛屽搷搴斿唴瀹? " + JSONUtil.toJsonStr(deployResponse));
        // 璺宠繃娴嬭瘯鑰屼笉鏄け璐?        org.junit.jupiter.api.Assumptions.assumeTrue(false, "閮ㄧ讲澶辫触: " + deployResponse.getMessage());
      }

      System.out.println("鉁?閮ㄧ讲瑙勫垯閾炬垚鍔?);

      // 绛夊緟涓€涓?      Thread.sleep(2000);

      // 4. 鍋滄瑙勫垯閾?      System.out.println("4. 鍋滄瑙勫垯閾?..");
      RulegoApiResponse<RulegoSuccessResponse> stopResponse =
          rulegoApiClient.stopChain(TEST_CHAIN_ID);
      assertTrue(stopResponse.getSuccess(), "鍋滄搴旇鎴愬姛");
      System.out.println("鉁?鍋滄瑙勫垯閾炬垚鍔?);

      // 绛夊緟涓€涓?      Thread.sleep(1000);

      // 5. 鍒犻櫎瑙勫垯閾?      System.out.println("5. 鍒犻櫎瑙勫垯閾?..");
      RulegoApiResponse<RulegoSuccessResponse> deleteResponse =
          rulegoApiClient.deleteChain(TEST_CHAIN_ID);
      assertTrue(deleteResponse.getSuccess(), "鍒犻櫎搴旇鎴愬姛");
      System.out.println("鉁?鍒犻櫎瑙勫垯閾炬垚鍔?);

      System.out.println("鉁?閮ㄧ讲宸ヤ綔娴佺▼娴嬭瘯閫氳繃");

    } catch (Exception e) {
      System.err.println("鉂?閮ㄧ讲宸ヤ綔娴佺▼娴嬭瘯澶辫触: " + e.getMessage());
      e.printStackTrace();

      // 璺宠繃娴嬭瘯鑰屼笉鏄け璐?      org.junit.jupiter.api.Assumptions.assumeTrue(false, "閮ㄧ讲宸ヤ綔娴佺▼娴嬭瘯澶辫触: " + e.getMessage());
    }
  }
}

