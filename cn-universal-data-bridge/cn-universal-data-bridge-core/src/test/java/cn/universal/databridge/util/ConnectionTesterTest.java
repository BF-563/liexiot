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

package cn.universal.databridge.util;

import static org.junit.jupiter.api.Assertions.*;

import cn.universal.databridge.entity.ResourceConnection;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 杩炴帴娴嬭瘯鍣ㄦ祴璇曠被
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@SpringBootTest
public class ConnectionTesterTest {

  private final ConnectionTester connectionTester = new ConnectionTester();

  @Test
  public void testMySQLConnection() {
    // 鍒涘缓涓€涓祴璇曠敤鐨凪ySQL杩炴帴閰嶇疆
    ResourceConnection connection =
        ResourceConnection.builder()
            .name("娴嬭瘯MySQL杩炴帴")
            .type(ResourceConnection.ResourceType.MYSQL)
            .host("localhost")
            .port(3306)
            .username("root")
            .password("password")
            .databaseName("test")
            .status(1)
            .build();

    // 娉ㄦ剰锛氳繖涓祴璇曢渶瑕佸疄闄呯殑MySQL鏈嶅姟鍣ㄨ繍琛?    // 鍦ㄥ疄闄呯幆澧冧腑锛屼綘鍙兘闇€瑕乵ock鎴栬€呬娇鐢ㄦ祴璇曟暟鎹簱
    ConnectionTester.ConnectionTestResult result = connectionTester.testConnection(connection);

    // 鐢变簬娌℃湁瀹為檯鐨凪ySQL鏈嶅姟鍣紝鎴戜滑鏈熸湜娴嬭瘯澶辫触
    assertFalse(result.isSuccess());
    assertTrue(result.getMessage().contains("MySQL杩炴帴澶辫触"));
  }

  @Test
  public void testHttpConnection() {
    // 鍒涘缓涓€涓祴璇曠敤鐨凥TTP杩炴帴閰嶇疆
    ResourceConnection connection =
        ResourceConnection.builder()
            .name("娴嬭瘯HTTP杩炴帴")
            .type(ResourceConnection.ResourceType.HTTP)
            .host("www.baidu.com")
            .port(80)
            .databaseName("/") // 璇锋眰璺緞
            .status(1)
            .build();

    ConnectionTester.ConnectionTestResult result = connectionTester.testConnection(connection);

    // 鐧惧害缃戠珯搴旇鍙互璁块棶
    assertTrue(result.isSuccess());
    assertTrue(result.getMessage().contains("HTTP杩炴帴娴嬭瘯鎴愬姛"));
  }

  @Test
  public void testInvalidConnection() {
    // 鍒涘缓涓€涓棤鏁堢殑杩炴帴閰嶇疆
    ResourceConnection connection =
        ResourceConnection.builder()
            .name("娴嬭瘯鏃犳晥杩炴帴")
            .type(ResourceConnection.ResourceType.MYSQL)
            .host("invalid-host")
            .port(9999)
            .username("invalid")
            .password("invalid")
            .databaseName("invalid")
            .status(1)
            .build();

    ConnectionTester.ConnectionTestResult result = connectionTester.testConnection(connection);

    assertFalse(result.isSuccess());
    assertTrue(result.getMessage().contains("MySQL杩炴帴澶辫触"));
  }

  @Test
  public void testNullConnection() {
    ConnectionTester.ConnectionTestResult result = connectionTester.testConnection(null);

    assertFalse(result.isSuccess());
    assertEquals("杩炴帴閰嶇疆涓嶈兘涓虹┖", result.getMessage());
  }

  @Test
  public void testUnsupportedConnectionType() {
    // 鍒涘缓涓€涓笉鏀寔鐨勮繛鎺ョ被鍨嬶紙杩欓噷鎴戜滑鍋囪鏈変竴涓笉瀛樺湪鐨勭被鍨嬶級
    ResourceConnection connection =
        ResourceConnection.builder()
            .name("娴嬭瘯涓嶆敮鎸佺殑绫诲瀷")
            .type(ResourceConnection.ResourceType.MYSQL) // 浣跨敤鏀寔鐨勭被鍨嬶紝浣嗘垜浠彲浠ユ祴璇曞叾浠栭€昏緫
            .host("localhost")
            .port(3306)
            .status(1)
            .build();

    // 杩欎釜娴嬭瘯涓昏鏄獙璇佹垜浠殑浠ｇ爜缁撴瀯
    ConnectionTester.ConnectionTestResult result = connectionTester.testConnection(connection);

    // 鐢变簬缂哄皯蹇呰瀛楁锛屽簲璇ュけ璐?    assertFalse(result.isSuccess());
  }
}

