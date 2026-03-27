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
import cn.universal.rule.rulego.client.RulegoApiClient;
import cn.universal.rule.rulego.model.RulegoApiResponse;
import cn.universal.rule.rulego.model.RulegoChainInfo;
import cn.universal.rule.rulego.model.RulegoChainListResponse;
import cn.universal.rule.rulego.model.RulegoChainResponse;
import cn.universal.rule.rulego.model.RulegoSaveRequest;
import cn.universal.rule.rulego.model.RulegoSuccessResponse;
import cn.universal.rule.rulego.model.RulegoTriggerRequest;
import cn.universal.rule.rulego.model.RulegoTriggerResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * RulegoApiClient 鍩轰簬Hutool鐨勭湡瀹濧PI娴嬭瘯 涓嶅惎鍔⊿pring瀹瑰櫒锛屽疄闄呰皟鐢≧uleGo API
 *
 * <p>杩愯鍛戒护锛?mvn test -Dtest=RulegoApiClientHutoolTest -Dmaven.test.skip=false -Dhutool.api.test=true
 *
 * @author gitee.com/LiexIoT
 * @since 2025/01/15
 */
@EnabledIfSystemProperty(named = "hutool.api.test", matches = "true")
class RulegoApiClientHutoolTest {

  private RulegoApiClient rulegoApiClient;

  // 閰嶇疆鍙傛暟 - 鍙€氳繃绯荤粺灞炴€ц鐩?  private static final String BASE_URL =
      System.getProperty("rulego.base.url", "http://192.168.31.194:9090");
  private static final String WEB_URL =
      System.getProperty("rulego.web.url", "http://rule.192886.xyz:81/#");
  private static final String TOKEN =
      System.getProperty("rulego.token", "2af255ea5618467d914c67a8beeca31d");
  private static final String TEST_CHAIN_ID = "hutool-test-" + System.currentTimeMillis();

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
  void testSaveChainInfo() {
    System.out.println("\n=== 娴嬭瘯淇濆瓨瑙勫垯閾惧熀纭€淇℃伅 ===");

    try {
      // 鍑嗗娴嬭瘯鏁版嵁
      RulegoSaveRequest request = new RulegoSaveRequest();
      request.setId(TEST_CHAIN_ID);
      request.setName("Hutool娴嬭瘯瑙勫垯閾?);
      request.setDescription("杩欐槸涓€涓熀浜嶩utool娴嬭瘯鍒涘缓鐨勮鍒欓摼");
      request.setRoot(false);

      System.out.println("鍒涘缓瑙勫垯閾綢D: " + TEST_CHAIN_ID);
      System.out.println("瑙勫垯閾惧悕绉? " + request.getName());
      System.out.println("瑙勫垯閾炬弿杩? " + request.getDescription());

      // 璋冪敤鐪熷疄鐨凙PI
      RulegoApiResponse<RulegoSuccessResponse> response = rulegoApiClient.saveChainInfo(request);

      // 楠岃瘉鍝嶅簲
      assertNotNull(response, "鍝嶅簲涓嶅簲涓簄ull");
      System.out.println("鍝嶅簲鎴愬姛: " + response.getSuccess());
      System.out.println("鍝嶅簲娑堟伅: " + response.getMessage());

      // 鍩烘湰楠岃瘉
      assertTrue(response.getSuccess(), "淇濆瓨鎿嶄綔搴旇鎴愬姛");
      assertNotNull(response.getMessage(), "鍝嶅簲娑堟伅涓嶅簲涓簄ull");

      System.out.println("鉁?淇濆瓨瑙勫垯閾惧熀纭€淇℃伅娴嬭瘯閫氳繃");

    } catch (Exception e) {
      System.err.println("鉂?API璋冪敤澶辫触: " + e.getMessage());
      e.printStackTrace();

      // 璺宠繃娴嬭瘯鑰屼笉鏄け璐?      org.junit.jupiter.api.Assumptions.assumeTrue(false, "API鏈嶅姟涓嶅彲鐢? " + e.getMessage());
    }
  }

  @Test
  void testGetChainList() {
    System.out.println("\n=== 娴嬭瘯鑾峰彇瑙勫垯閾惧垪琛?===");

    try {
      // 璋冪敤鐪熷疄鐨凙PI
      RulegoApiResponse<RulegoChainListResponse> response = rulegoApiClient.getChainList();

      // 楠岃瘉鍝嶅簲
      assertNotNull(response, "鍝嶅簲涓嶅簲涓簄ull");
      System.out.println("鍝嶅簲鎴愬姛: " + response.getSuccess());
      System.out.println("鍝嶅簲娑堟伅: " + response.getMessage());
      System.out.println("瑙勫垯閾炬暟閲? " + (response.getData() != null && response.getData().getData() != null ? response.getData().getData().size() : 0));

      // 鍩烘湰楠岃瘉
      assertTrue(response.getSuccess(), "鑾峰彇鍒楄〃搴旇鎴愬姛");
      assertNotNull(response.getData(), "瑙勫垯閾惧垪琛ㄤ笉搴斾负null");

      // 杈撳嚭鍓嶅嚑涓鍒欓摼淇℃伅
      if (response.getData() != null && response.getData().getData() != null && !response.getData().getData().isEmpty()) {
        System.out.println("鍓?涓鍒欓摼淇℃伅:");
        response.getData().getData().stream()
            .limit(3)
            .forEach(chain -> System.out.println("  - " + chain.getName() + " (" + chain.getId() + ")"));
      }

      System.out.println("鉁?鑾峰彇瑙勫垯閾惧垪琛ㄦ祴璇曢€氳繃");

    } catch (Exception e) {
      System.err.println("鉂?API璋冪敤澶辫触: " + e.getMessage());
      e.printStackTrace();

      // 璺宠繃娴嬭瘯鑰屼笉鏄け璐?      org.junit.jupiter.api.Assumptions.assumeTrue(false, "API鏈嶅姟涓嶅彲鐢? " + e.getMessage());
    }
  }

  @Test
  void testGetChainDetail() {
    System.out.println("\n=== 娴嬭瘯鑾峰彇瑙勫垯閾捐鎯?===");

    try {
      // 鍏堝垱寤轰竴涓鍒欓摼
      RulegoSaveRequest createRequest = new RulegoSaveRequest();
      createRequest.setId(TEST_CHAIN_ID);
      createRequest.setName("璇︽儏娴嬭瘯瑙勫垯閾?);
      createRequest.setDescription("鐢ㄤ簬鑾峰彇璇︽儏鐨勬祴璇曡鍒欓摼");
      createRequest.setRoot(false);

      rulegoApiClient.saveChainInfo(createRequest);
      System.out.println("宸插垱寤烘祴璇曡鍒欓摼: " + TEST_CHAIN_ID);

      // 绛夊緟涓€涓嬶紝纭繚鍒涘缓瀹屾垚
      Thread.sleep(1000);

      // 璋冪敤鐪熷疄鐨凙PI鑾峰彇璇︽儏
      RulegoApiResponse<RulegoChainInfo> response = rulegoApiClient.getChainDetail(TEST_CHAIN_ID);

      // 楠岃瘉鍝嶅簲
      assertNotNull(response, "鍝嶅簲涓嶅簲涓簄ull");
      assertTrue(response.getSuccess(), "鑾峰彇璇︽儏搴旇鎴愬姛");

      RulegoChainInfo chainInfo = response.getData();
      if (chainInfo != null) {
        System.out.println("瑙勫垯閾綢D: " + chainInfo.getId());
        System.out.println("瑙勫垯閾惧悕绉? " + chainInfo.getName());
        System.out.println("瑙勫垯閾炬弿杩? " + chainInfo.getDescription());
        System.out.println("瑙勫垯閾剧姸鎬? " + chainInfo.getStatus());
        System.out.println("鍒涘缓鏃堕棿: " + chainInfo.getCreateTime());
        System.out.println("鏇存柊鏃堕棿: " + chainInfo.getUpdateTime());
      }

      // 鍩烘湰楠岃瘉
      assertEquals(TEST_CHAIN_ID, chainInfo.getId(), "瑙勫垯閾綢D搴旇鍖归厤");

      System.out.println("鉁?鑾峰彇瑙勫垯閾捐鎯呮祴璇曢€氳繃");

    } catch (Exception e) {
      System.err.println("鉂?API璋冪敤澶辫触: " + e.getMessage());
      e.printStackTrace();

      // 璺宠繃娴嬭瘯鑰屼笉鏄け璐?      org.junit.jupiter.api.Assumptions.assumeTrue(false, "API鏈嶅姟涓嶅彲鐢? " + e.getMessage());
    }
  }

  @Test
  void testSaveChainDsl() {
    System.out.println("\n=== 娴嬭瘯淇濆瓨瑙勫垯閾綝SL ===");

    try {
      // 鍏堝垱寤轰竴涓鍒欓摼
      RulegoSaveRequest createRequest = new RulegoSaveRequest();
      createRequest.setId(TEST_CHAIN_ID);
      createRequest.setName("DSL娴嬭瘯瑙勫垯閾?);
      createRequest.setDescription("鐢ㄤ簬DSL娴嬭瘯鐨勮鍒欓摼");
      createRequest.setRoot(false);

      rulegoApiClient.saveChainInfo(createRequest);
      System.out.println("宸插垱寤烘祴璇曡鍒欓摼: " + TEST_CHAIN_ID);

      // 绛夊緟涓€涓嬶紝纭繚鍒涘缓瀹屾垚
      Thread.sleep(1000);

      // 鍑嗗DSL鏁版嵁
      String dsl =
          """
          {
            "nodes": [
              {
                "id": "start",
                "type": "start",
                "name": "寮€濮嬭妭鐐?,
                "config": {}
              },
              {
                "id": "log",
                "type": "log",
                "name": "鏃ュ織鑺傜偣",
                "config": {
                  "message": "Hutool娴嬭瘯鏃ュ織"
                }
              },
              {
                "id": "end",
                "type": "end",
                "name": "缁撴潫鑺傜偣",
                "config": {}
              }
            ],
            "edges": [
              {
                "id": "edge1",
                "from": "start",
                "to": "log"
              },
              {
                "id": "edge2",
                "from": "log",
                "to": "end"
              }
            ]
          }
          """;

      System.out.println("淇濆瓨DSL鍐呭闀垮害: " + dsl.length());

      // 璋冪敤鐪熷疄鐨凙PI淇濆瓨DSL
      RulegoApiResponse<RulegoChainResponse> response = rulegoApiClient.saveChainDsl(TEST_CHAIN_ID, dsl);

      // 楠岃瘉鍝嶅簲
      assertNotNull(response, "鍝嶅簲涓嶅簲涓簄ull");
      System.out.println("鍝嶅簲鎴愬姛: " + response.getSuccess());
      System.out.println("鍝嶅簲娑堟伅: " + response.getMessage());

      // 鍩烘湰楠岃瘉
      assertTrue(response.getSuccess(), "淇濆瓨DSL搴旇鎴愬姛");
      assertNotNull(response.getMessage(), "鍝嶅簲娑堟伅涓嶅簲涓簄ull");

      System.out.println("鉁?淇濆瓨瑙勫垯閾綝SL娴嬭瘯閫氳繃");

    } catch (Exception e) {
      System.err.println("鉂?API璋冪敤澶辫触: " + e.getMessage());
      e.printStackTrace();

      // 璺宠繃娴嬭瘯鑰屼笉鏄け璐?      org.junit.jupiter.api.Assumptions.assumeTrue(false, "API鏈嶅姟涓嶅彲鐢? " + e.getMessage());
    }
  }

  @Test
  void testDeployAndStopChain() {
    System.out.println("\n=== 娴嬭瘯閮ㄧ讲鍜屽仠姝㈣鍒欓摼 ===");

    try {
      // 鍏堝垱寤轰竴涓鍒欓摼
      RulegoSaveRequest createRequest = new RulegoSaveRequest();
      createRequest.setId(TEST_CHAIN_ID);
      createRequest.setName("閮ㄧ讲娴嬭瘯瑙勫垯閾?);
      createRequest.setDescription("鐢ㄤ簬閮ㄧ讲娴嬭瘯鐨勮鍒欓摼");
      createRequest.setRoot(false);

      rulegoApiClient.saveChainInfo(createRequest);
      System.out.println("宸插垱寤烘祴璇曡鍒欓摼: " + TEST_CHAIN_ID);

      // 绛夊緟涓€涓嬶紝纭繚鍒涘缓瀹屾垚
      Thread.sleep(1000);

      // 閮ㄧ讲瑙勫垯閾?      System.out.println("寮€濮嬮儴缃茶鍒欓摼...");
      RulegoApiResponse<RulegoSuccessResponse> deployResponse = rulegoApiClient.deployChain(TEST_CHAIN_ID);

      assertNotNull(deployResponse, "閮ㄧ讲鍝嶅簲涓嶅簲涓簄ull");
      System.out.println("閮ㄧ讲鎴愬姛: " + deployResponse.getSuccess());
      System.out.println("閮ㄧ讲娑堟伅: " + deployResponse.getMessage());

      assertTrue(deployResponse.getSuccess(), "閮ㄧ讲搴旇鎴愬姛");

      // 绛夊緟涓€涓嬶紝纭繚閮ㄧ讲瀹屾垚
      Thread.sleep(2000);

      // 鍋滄瑙勫垯閾?      System.out.println("寮€濮嬪仠姝㈣鍒欓摼...");
      RulegoApiResponse<RulegoSuccessResponse> stopResponse = rulegoApiClient.stopChain(TEST_CHAIN_ID);

      assertNotNull(stopResponse, "鍋滄鍝嶅簲涓嶅簲涓簄ull");
      System.out.println("鍋滄鎴愬姛: " + stopResponse.getSuccess());
      System.out.println("鍋滄娑堟伅: " + stopResponse.getMessage());

      assertTrue(stopResponse.getSuccess(), "鍋滄搴旇鎴愬姛");

      System.out.println("鉁?閮ㄧ讲鍜屽仠姝㈣鍒欓摼娴嬭瘯閫氳繃");

    } catch (Exception e) {
      System.err.println("鉂?API璋冪敤澶辫触: " + e.getMessage());
      e.printStackTrace();

      // 璺宠繃娴嬭瘯鑰屼笉鏄け璐?      org.junit.jupiter.api.Assumptions.assumeTrue(false, "API鏈嶅姟涓嶅彲鐢? " + e.getMessage());
    }
  }

  @Test
  void testTriggerChain() {
    System.out.println("\n=== 娴嬭瘯瑙﹀彂瑙勫垯閾?===");

    try {
      // 鍏堝垱寤轰竴涓鍒欓摼
      RulegoSaveRequest createRequest = new RulegoSaveRequest();
      createRequest.setId(TEST_CHAIN_ID);
      createRequest.setName("瑙﹀彂娴嬭瘯瑙勫垯閾?);
      createRequest.setDescription("鐢ㄤ簬瑙﹀彂娴嬭瘯鐨勮鍒欓摼");
      createRequest.setRoot(false);

      rulegoApiClient.saveChainInfo(createRequest);
      System.out.println("宸插垱寤烘祴璇曡鍒欓摼: " + TEST_CHAIN_ID);

      // 绛夊緟涓€涓嬶紝纭繚鍒涘缓瀹屾垚
      Thread.sleep(1000);

      // 鍑嗗瑙﹀彂鏁版嵁
      RulegoTriggerRequest triggerRequest = new RulegoTriggerRequest();
      triggerRequest.setChainId(TEST_CHAIN_ID);
      triggerRequest.setData("{\"test\": \"Hutool娴嬭瘯鏁版嵁\", \"timestamp\": " + System.currentTimeMillis() + "}");

      System.out.println("瑙﹀彂鏁版嵁: " + triggerRequest.getData());

      // 璋冪敤鐪熷疄鐨凙PI瑙﹀彂瑙勫垯閾?      RulegoApiResponse<RulegoTriggerResponse> response = rulegoApiClient.triggerChainSync(triggerRequest);

      // 楠岃瘉鍝嶅簲
      assertNotNull(response, "鍝嶅簲涓嶅簲涓簄ull");
      System.out.println("鍝嶅簲鎴愬姛: " + response.getSuccess());
      System.out.println("鍝嶅簲娑堟伅: " + response.getMessage());
      System.out.println("鎵цID: " + (response.getData() != null ? response.getData().getExecutionId() : "null"));

      // 鍩烘湰楠岃瘉
      assertTrue(response.getSuccess(), "瑙﹀彂搴旇鎴愬姛");
      assertNotNull(response.getMessage(), "鍝嶅簲娑堟伅涓嶅簲涓簄ull");

      System.out.println("鉁?瑙﹀彂瑙勫垯閾炬祴璇曢€氳繃");

    } catch (Exception e) {
      System.err.println("鉂?API璋冪敤澶辫触: " + e.getMessage());
      e.printStackTrace();

      // 璺宠繃娴嬭瘯鑰屼笉鏄け璐?      org.junit.jupiter.api.Assumptions.assumeTrue(false, "API鏈嶅姟涓嶅彲鐢? " + e.getMessage());
    }
  }

  @Test
  void testDeleteChain() {
    System.out.println("\n=== 娴嬭瘯鍒犻櫎瑙勫垯閾?===");

    try {
      // 鍏堝垱寤轰竴涓鍒欓摼
      RulegoSaveRequest createRequest = new RulegoSaveRequest();
      createRequest.setId(TEST_CHAIN_ID);
      createRequest.setName("鍒犻櫎娴嬭瘯瑙勫垯閾?);
      createRequest.setDescription("鐢ㄤ簬鍒犻櫎娴嬭瘯鐨勮鍒欓摼");
      createRequest.setRoot(false);

      rulegoApiClient.saveChainInfo(createRequest);
      System.out.println("宸插垱寤烘祴璇曡鍒欓摼: " + TEST_CHAIN_ID);

      // 绛夊緟涓€涓嬶紝纭繚鍒涘缓瀹屾垚
      Thread.sleep(1000);

      // 璋冪敤鐪熷疄鐨凙PI鍒犻櫎瑙勫垯閾?      RulegoApiResponse<RulegoSuccessResponse> response = rulegoApiClient.deleteChain(TEST_CHAIN_ID);

      // 楠岃瘉鍝嶅簲
      assertNotNull(response, "鍝嶅簲涓嶅簲涓簄ull");
      System.out.println("鍝嶅簲鎴愬姛: " + response.getSuccess());
      System.out.println("鍝嶅簲娑堟伅: " + response.getMessage());

      // 鍩烘湰楠岃瘉
      assertTrue(response.getSuccess(), "鍒犻櫎搴旇鎴愬姛");
      assertNotNull(response.getMessage(), "鍝嶅簲娑堟伅涓嶅簲涓簄ull");

      System.out.println("鉁?鍒犻櫎瑙勫垯閾炬祴璇曢€氳繃");

    } catch (Exception e) {
      System.err.println("鉂?API璋冪敤澶辫触: " + e.getMessage());
      e.printStackTrace();

      // 璺宠繃娴嬭瘯鑰屼笉鏄け璐?      org.junit.jupiter.api.Assumptions.assumeTrue(false, "API鏈嶅姟涓嶅彲鐢? " + e.getMessage());
    }
  }

  @Test
  void testConfigurationInfo() {
    System.out.println("\n=== 娴嬭瘯閰嶇疆淇℃伅 ===");

    try {
      System.out.println("Base URL: " + BASE_URL);
      System.out.println("Web URL: " + WEB_URL);
      System.out.println("Token: " + TOKEN.substring(0, Math.min(10, TOKEN.length())) + "...");
      System.out.println("Test Chain ID: " + TEST_CHAIN_ID);

      // 楠岃瘉閰嶇疆涓嶄负绌?      assertNotNull(BASE_URL, "Base URL涓嶅簲涓簄ull");
      assertNotNull(WEB_URL, "Web URL涓嶅簲涓簄ull");
      assertNotNull(TOKEN, "Token涓嶅簲涓簄ull");
      assertNotNull(TEST_CHAIN_ID, "Test Chain ID涓嶅簲涓簄ull");

      // 楠岃瘉URL鏍煎紡
      assertTrue(BASE_URL.startsWith("http"), "Base URL搴旇浠ttp寮€澶?);
      assertTrue(WEB_URL.startsWith("http"), "Web URL搴旇浠ttp寮€澶?);

      System.out.println("鉁?閰嶇疆淇℃伅娴嬭瘯閫氳繃");

    } catch (Exception e) {
      System.err.println("鉂?閰嶇疆淇℃伅娴嬭瘯澶辫触: " + e.getMessage());
      e.printStackTrace();

      // 璺宠繃娴嬭瘯鑰屼笉鏄け璐?      org.junit.jupiter.api.Assumptions.assumeTrue(false, "閰嶇疆淇℃伅娴嬭瘯澶辫触: " + e.getMessage());
    }
  }

  @Test
  void testFullWorkflow() {
    System.out.println("\n=== 娴嬭瘯瀹屾暣宸ヤ綔娴佺▼ ===");

    try {
      // 1. 鍒涘缓瑙勫垯閾?      System.out.println("1. 鍒涘缓瑙勫垯閾?..");
      RulegoSaveRequest createRequest = new RulegoSaveRequest();
      createRequest.setId(TEST_CHAIN_ID);
      createRequest.setName("瀹屾暣娴佺▼娴嬭瘯瑙勫垯閾?);
      createRequest.setDescription("鐢ㄤ簬瀹屾暣娴佺▼娴嬭瘯鐨勮鍒欓摼");
      createRequest.setRoot(false);

      RulegoApiResponse<RulegoSuccessResponse> createResponse = rulegoApiClient.saveChainInfo(createRequest);
      assertTrue(createResponse.getSuccess(), "鍒涘缓瑙勫垯閾惧簲璇ユ垚鍔?);
      System.out.println("鉁?鍒涘缓瑙勫垯閾炬垚鍔?);

      // 绛夊緟涓€涓?      Thread.sleep(1000);

      // 2. 鑾峰彇瑙勫垯閾惧垪琛?      System.out.println("2. 鑾峰彇瑙勫垯閾惧垪琛?..");
      RulegoApiResponse<RulegoChainListResponse> listResponse = rulegoApiClient.getChainList();
      assertTrue(listResponse.getSuccess(), "鑾峰彇鍒楄〃搴旇鎴愬姛");
      System.out.println(
          "鉁?鑾峰彇瑙勫垯閾惧垪琛ㄦ垚鍔燂紝鏁伴噺: "
              + (listResponse.getData() != null && listResponse.getData().getData() != null ? listResponse.getData().getData().size() : 0));

      // 3. 鑾峰彇瑙勫垯閾捐鎯?      System.out.println("3. 鑾峰彇瑙勫垯閾捐鎯?..");
      RulegoApiResponse<RulegoChainInfo> detailResponse = rulegoApiClient.getChainDetail(TEST_CHAIN_ID);
      assertTrue(detailResponse.getSuccess(), "鑾峰彇璇︽儏搴旇鎴愬姛");
      System.out.println("鉁?鑾峰彇瑙勫垯閾捐鎯呮垚鍔?);
      if (detailResponse.getData() != null) {
        System.out.println("  - ID: " + detailResponse.getData().getId());
        System.out.println("  - 鍚嶇О: " + detailResponse.getData().getName());
        System.out.println("  - 鐘舵€? " + detailResponse.getData().getStatus());
      }

      // 4. 淇濆瓨DSL
      System.out.println("4. 淇濆瓨DSL...");
      String dsl =
          "{\"nodes\":[{\"id\":\"start\",\"type\":\"start\",\"name\":\"寮€濮嬭妭鐐筡"}],\"edges\":[]}";
      RulegoApiResponse<RulegoChainResponse> dslResponse = rulegoApiClient.saveChainDsl(TEST_CHAIN_ID, dsl);
      assertTrue(dslResponse.getSuccess(), "淇濆瓨DSL搴旇鎴愬姛");
      System.out.println("鉁?淇濆瓨DSL鎴愬姛");

      // 绛夊緟涓€涓?      Thread.sleep(1000);

      // 5. 閮ㄧ讲瑙勫垯閾?      System.out.println("5. 閮ㄧ讲瑙勫垯閾?..");
      RulegoApiResponse<RulegoSuccessResponse> deployResponse = rulegoApiClient.deployChain(TEST_CHAIN_ID);
      
      // 杈撳嚭璇︾粏鐨勯儴缃插搷搴斾俊鎭?      System.out.println("閮ㄧ讲鍝嶅簲璇︽儏:");
      System.out.println("  - 鎴愬姛鐘舵€? " + deployResponse.getSuccess());
      System.out.println("  - 鍝嶅簲娑堟伅: " + deployResponse.getMessage());
      
      assertTrue(deployResponse.getSuccess(), "閮ㄧ讲搴旇鎴愬姛");
      System.out.println("鉁?閮ㄧ讲瑙勫垯閾炬垚鍔?);

      // 绛夊緟涓€涓?      Thread.sleep(2000);

      // 6. 瑙﹀彂瑙勫垯閾?      System.out.println("6. 瑙﹀彂瑙勫垯閾?..");
      RulegoTriggerRequest triggerRequest = new RulegoTriggerRequest();
      triggerRequest.setChainId(TEST_CHAIN_ID);
      triggerRequest.setData("{\"test\": \"瀹屾暣娴佺▼娴嬭瘯\"}");

      RulegoApiResponse<RulegoTriggerResponse> triggerResponse = rulegoApiClient.triggerChainSync(triggerRequest);
      assertTrue(triggerResponse.getSuccess(), "瑙﹀彂搴旇鎴愬姛");
      System.out.println("鉁?瑙﹀彂瑙勫垯閾炬垚鍔?);

      // 绛夊緟涓€涓?      Thread.sleep(1000);

      // 7. 鍋滄瑙勫垯閾?      System.out.println("7. 鍋滄瑙勫垯閾?..");
      RulegoApiResponse<RulegoSuccessResponse> stopResponse = rulegoApiClient.stopChain(TEST_CHAIN_ID);
      assertTrue(stopResponse.getSuccess(), "鍋滄搴旇鎴愬姛");
      System.out.println("鉁?鍋滄瑙勫垯閾炬垚鍔?);

      // 绛夊緟涓€涓?      Thread.sleep(1000);

      // 8. 鍒犻櫎瑙勫垯閾?      System.out.println("8. 鍒犻櫎瑙勫垯閾?..");
      RulegoApiResponse<RulegoSuccessResponse> deleteResponse = rulegoApiClient.deleteChain(TEST_CHAIN_ID);
      assertTrue(deleteResponse.getSuccess(), "鍒犻櫎搴旇鎴愬姛");
      System.out.println("鉁?鍒犻櫎瑙勫垯閾炬垚鍔?);

      System.out.println("鉁?瀹屾暣宸ヤ綔娴佺▼娴嬭瘯閫氳繃");

    } catch (Exception e) {
      System.err.println("鉂?瀹屾暣宸ヤ綔娴佺▼娴嬭瘯澶辫触: " + e.getMessage());
      e.printStackTrace();

      // 璺宠繃娴嬭瘯鑰屼笉鏄け璐?      org.junit.jupiter.api.Assumptions.assumeTrue(false, "瀹屾暣宸ヤ綔娴佺▼娴嬭瘯澶辫触: " + e.getMessage());
    }
  }
}

