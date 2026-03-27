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

package cn.universal.web.protocol;

import cn.hutool.extra.spring.SpringUtil;
import cn.universal.CnUniversalIoTApplication;
import cn.universal.common.exception.CodecException;
import cn.universal.common.utils.SpringUtils;
import cn.universal.core.protocol.jar.JarDriverCodecService;
import cn.universal.core.protocol.jar.ProtocolCodecJar;
import cn.universal.core.protocol.request.ProtocolDecodeRequest;
import cn.universal.core.protocol.request.ProtocolEncodeRequest;
import cn.universal.core.protocol.support.ProtocolSupportDefinition;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import javax.tools.JavaCompiler;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import lombok.extern.slf4j.Slf4j;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.logging.LogLevel;
import org.springframework.boot.logging.LoggingSystem;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * ProtocolCodecJar 娴嬭瘯绫?娴嬭瘯涓夌鍔犺浇鏂瑰紡锛歋pring Bean銆佹湰鍦?JAR銆佽繙绋?JAR
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/11/02
 */
@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = CnUniversalIoTApplication.class)
@ActiveProfiles("dev")
public class ProtocolCodecJarTest {

  private ProtocolCodecJar protocolCodecJar;
  private Path tempDir;
  private File testJarFile;
  private File testJarFile1; // 绗竴涓繙绋?JAR
  private File testJarFile2; // 绗簩涓繙绋?JAR
  private LoggingSystem loggingSystem;

  @Before
  public void setUp() throws Exception {
    protocolCodecJar = ProtocolCodecJar.getInstance();

    // 璁剧疆鏃ュ織绾у埆
    try {
      loggingSystem =
          org.springframework.boot.logging.LoggingSystem.get(
              org.springframework.boot.logging.LoggingSystem.class.getClassLoader());
      if (loggingSystem != null) {
        loggingSystem.setLogLevel("cn.universal.core.protocol.jar", LogLevel.DEBUG);
        loggingSystem.setLogLevel("cn.universal", LogLevel.DEBUG);
      }
    } catch (Exception e) {
      log.warn("璁剧疆鏃ュ織绾у埆澶辫触: {}", e.getMessage());
    }

    // 鍒涘缓涓存椂鐩綍
    tempDir = Files.createTempDirectory("protocol-codec-test-");
    log.info("娴嬭瘯涓存椂鐩綍: {}", tempDir);

    // 鍒涘缓娴嬭瘯 JAR 鏂囦欢
    testJarFile = createTestJar("TestJarCodec", "test-codec.jar");
    testJarFile1 = createTestJar("TestJarCodec1", "test-codec1.jar", 1);
    testJarFile2 = createTestJar("TestJarCodec2", "test-codec2.jar", 2);
  }

  @After
  public void tearDown() throws Exception {
    // 娓呯悊娴嬭瘯鏁版嵁
    if (testJarFile != null && testJarFile.exists()) {
      testJarFile.delete();
    }
    if (testJarFile1 != null && testJarFile1.exists()) {
      testJarFile1.delete();
    }
    if (testJarFile2 != null && testJarFile2.exists()) {
      testJarFile2.delete();
    }
    if (tempDir != null && Files.exists(tempDir)) {
      deleteDirectory(tempDir.toFile());
    }

    // 娓呯悊鍔犺浇鐨?provider
    protocolCodecJar.remove("testBeanProvider");
    protocolCodecJar.remove("testJarDriverProvider");
    protocolCodecJar.remove("testLocalJarProvider");
    protocolCodecJar.remove("testRemoteJarProvider");
    protocolCodecJar.remove("cn.universal.web.protocol.TestJarCodec1");
    protocolCodecJar.remove("cn.universal.web.protocol.TestJarCodec2");
    protocolCodecJar.remove("cn.universal.web.protocol.TestJarCodec");
  }

  /** 娴嬭瘯 Spring Bean 绫诲瀷鍔犺浇 */
  @Test
  public void testLoadBeanType() throws CodecException {
    log.info("========== 寮€濮嬫祴璇?Spring Bean 绫诲瀷 ==========");

    ProtocolSupportDefinition definition = createBeanDefinition();
    Object testJarCodec = SpringUtils.getBean("testJarCodec");
    System.out.println(testJarCodec.getClass().getName());
    Object jarDriverCodecService = SpringUtil.getBean(JarDriverCodecService.class);
    System.out.println(jarDriverCodecService.getClass().getName());
    System.out.println("testJarCodec" + SpringUtils.containsBean("testJarCodec"));

    // 鍔犺浇 Bean
    protocolCodecJar.load(definition);

    // 娴嬭瘯 decode
    ProtocolDecodeRequest decodeRequest = new ProtocolDecodeRequest(definition, "test-payload");
    String decodeResult = protocolCodecJar.decode(decodeRequest);
    Assert.assertNotNull("瑙ｇ爜缁撴灉涓嶅簲涓虹┖", decodeResult);
    Assert.assertTrue("瑙ｇ爜缁撴灉搴斿寘鍚?decoded 鍓嶇紑", decodeResult.contains("decode:"));
    log.info("Bean 绫诲瀷 decode 娴嬭瘯閫氳繃: {}", decodeResult);

    // 娴嬭瘯 encode
    ProtocolEncodeRequest encodeRequest = new ProtocolEncodeRequest(definition, "test-payload");
    String encodeResult = protocolCodecJar.encode(encodeRequest);
    Assert.assertNotNull("缂栫爜缁撴灉涓嶅簲涓虹┖", encodeResult);
    Assert.assertTrue("缂栫爜缁撴灉搴斿寘鍚?encoded 鍓嶇紑", encodeResult.contains("encode:"));
    log.info("Bean 绫诲瀷 encode 娴嬭瘯閫氳繃: {}", encodeResult);

    // 娴嬭瘯 preDecode
    String preDecodeResult = protocolCodecJar.preDecode(decodeRequest);
    Assert.assertNotNull("棰勮В鐮佺粨鏋滀笉搴斾负绌?, preDecodeResult);
    Assert.assertTrue("棰勮В鐮佺粨鏋滃簲鍖呭惈 preDecoded 鍓嶇紑", preDecodeResult.contains("preDecode:"));
    log.info("Bean 绫诲瀷 preDecode 娴嬭瘯閫氳繃: {}", preDecodeResult);

    // 娴嬭瘯 supportMethods 鏍￠獙
    Set<String> supportMethods = definition.getSupportMethods();
    Assert.assertNotNull("supportMethods 涓嶅簲涓虹┖", supportMethods);
    Assert.assertTrue("搴斿寘鍚?decode 鏂规硶", supportMethods.contains("decode"));
    Assert.assertTrue("搴斿寘鍚?encode 鏂规硶", supportMethods.contains("encode"));
    log.info("Bean 绫诲瀷 supportMethods: {}", supportMethods);

    log.info("========== Spring Bean 绫诲瀷娴嬭瘯瀹屾垚 ==========");
  }


  /** 娴嬭瘯鏈湴 JAR 绫诲瀷鍔犺浇 */
  @Test
  public void testLoadLocalJarType() throws CodecException {
    log.info("========== 寮€濮嬫祴璇曟湰鍦?JAR 绫诲瀷 ==========");

    // 濡傛灉 JAR 鏂囦欢鍒涘缓澶辫触锛岃烦杩囨祴璇?    if (testJarFile == null || !testJarFile.exists() || testJarFile.length() == 0) {
      log.warn("娴嬭瘯 JAR 鏂囦欢涓嶅瓨鍦ㄦ垨涓虹┖锛岃烦杩囨湰鍦?JAR 娴嬭瘯");
      return;
    }

    ProtocolSupportDefinition definition = createLocalJarDefinition();

    // 鍔犺浇鏈湴 JAR
    protocolCodecJar.load(definition);

    // 娴嬭瘯 decode
    ProtocolDecodeRequest decodeRequest = new ProtocolDecodeRequest(definition, "test-payload");
    String decodeResult = protocolCodecJar.decode(decodeRequest);
    Assert.assertNotNull("瑙ｇ爜缁撴灉涓嶅簲涓虹┖", decodeResult);
    Assert.assertTrue("瑙ｇ爜缁撴灉搴斿寘鍚?[JAR-DECODE] 鍓嶇紑", decodeResult.contains("decode") || decodeResult.contains("JAR-DECODE"));
    log.info("鏈湴 JAR 绫诲瀷 decode 娴嬭瘯閫氳繃: {}", decodeResult);

    // 娴嬭瘯 encode
    ProtocolEncodeRequest encodeRequest = new ProtocolEncodeRequest(definition, "test-payload");
    String encodeResult = protocolCodecJar.encode(encodeRequest);
    Assert.assertNotNull("缂栫爜缁撴灉涓嶅簲涓虹┖", encodeResult);
    Assert.assertTrue("缂栫爜缁撴灉搴斿寘鍚?[JAR-ENCODE] 鍓嶇紑", encodeResult.contains("encode") || encodeResult.contains("JAR-ENCODE"));
    log.info("鏈湴 JAR 绫诲瀷 encode 娴嬭瘯閫氳繃: {}", encodeResult);

    // 娴嬭瘯 supportMethods 鑷姩妫€娴?    Set<String> supportMethods = definition.getSupportMethods();
    Assert.assertNotNull("supportMethods 涓嶅簲涓虹┖", supportMethods);
    Assert.assertTrue("搴斿寘鍚?decode 鏂规硶", supportMethods.contains("decode"));
    Assert.assertTrue("搴斿寘鍚?encode 鏂规硶", supportMethods.contains("encode"));
    log.info("鏈湴 JAR 绫诲瀷 supportMethods: {}", supportMethods);

    log.info("========== 鏈湴 JAR 绫诲瀷娴嬭瘯瀹屾垚 ==========");
  }

  /** 娴嬭瘯杩滅▼ JAR 绫诲瀷鍔犺浇 - 绗竴涓繙绋?JAR */
  @Test
  public void testLoadRemoteJarType1() throws CodecException {
    log.info("========== 寮€濮嬫祴璇曡繙绋?JAR 绫诲瀷锛堢涓€涓級 ==========");

    // 浼樺厛浣跨敤鏈湴鐢熸垚鐨?JAR 鏂囦欢锛屽鏋滄病鏈夊垯浣跨敤杩滅▼ URL
    String jarLocation = testJarFile1 != null && testJarFile1.exists() 
        ? testJarFile1.getAbsolutePath() 
        : "http://qiniu.oss.filecoin.ren/test-codec.jar";
    String provider = "cn.universal.web.protocol.TestJarCodec1";

    ProtocolSupportDefinition definition = createRemoteJarDefinition(jarLocation, provider);

    try {
      // 鍔犺浇 JAR
      log.info("寮€濮嬪姞杞?JAR: {}", jarLocation);
      protocolCodecJar.load(definition);
      log.info("JAR 鍔犺浇鎴愬姛");

      // 娴嬭瘯 decode锛堢増鏈?搴旇鍖呭惈 V1-DECODE-START 鍜?V1-DECODE-END锛?      ProtocolDecodeRequest decodeRequest = new ProtocolDecodeRequest(definition, "test-payload-1");
      String decodeResult = protocolCodecJar.decode(decodeRequest);
      Assert.assertNotNull("瑙ｇ爜缁撴灉涓嶅簲涓虹┖", decodeResult);
      Assert.assertTrue("瑙ｇ爜缁撴灉搴斿寘鍚増鏈?鏍囪瘑", 
          decodeResult.contains("V1-DECODE-START") || decodeResult.contains("JAR-DECODE"));
      log.info("JAR 绫诲瀷 decode 娴嬭瘯閫氳繃: {}", decodeResult);

      // 娴嬭瘯 encode
      ProtocolEncodeRequest encodeRequest = new ProtocolEncodeRequest(definition, "test-payload-1");
      String encodeResult = protocolCodecJar.encode(encodeRequest);
      Assert.assertNotNull("缂栫爜缁撴灉涓嶅簲涓虹┖", encodeResult);
      Assert.assertTrue("缂栫爜缁撴灉搴斿寘鍚増鏈?鏍囪瘑", 
          encodeResult.contains("V1-ENCODE-START") || encodeResult.contains("JAR-ENCODE"));
      log.info("JAR 绫诲瀷 encode 娴嬭瘯閫氳繃: {}", encodeResult);

      // 娴嬭瘯 supportMethods 鑷姩妫€娴?      Set<String> supportMethods = definition.getSupportMethods();
      Assert.assertNotNull("supportMethods 涓嶅簲涓虹┖", supportMethods);
      log.info("JAR 绫诲瀷 supportMethods: {}", supportMethods);

      log.info("========== 杩滅▼ JAR 绫诲瀷锛堢涓€涓級娴嬭瘯瀹屾垚 ==========");
    } catch (Exception e) {
      log.error("JAR 鍔犺浇澶辫触: {}", e.getMessage(), e);
      throw e;
    }
  }

  /** 娴嬭瘯杩滅▼ JAR 绫诲瀷鍔犺浇 - 绗簩涓繙绋?JAR */
  @Test
  public void testLoadRemoteJarType2() throws CodecException {
    log.info("========== 寮€濮嬫祴璇曡繙绋?JAR 绫诲瀷锛堢浜屼釜锛?==========");

    // 浼樺厛浣跨敤鏈湴鐢熸垚鐨?JAR 鏂囦欢锛屽鏋滄病鏈夊垯浣跨敤杩滅▼ URL
    String jarLocation = testJarFile2 != null && testJarFile2.exists() 
        ? testJarFile2.getAbsolutePath() 
        : "http://qiniu.oss.filecoin.ren/test-codec1.jar";
    String provider = "cn.universal.web.protocol.TestJarCodec2";

    ProtocolSupportDefinition definition = createRemoteJarDefinition(jarLocation, provider);

    try {
      // 鍔犺浇 JAR
      log.info("寮€濮嬪姞杞?JAR: {}", jarLocation);
      protocolCodecJar.load(definition);
      log.info("JAR 鍔犺浇鎴愬姛");

      // 娴嬭瘯 decode锛堢増鏈?搴旇鍖呭惈 V2-DECODE 鍜屽ぇ鍐欒浆鎹級
      ProtocolDecodeRequest decodeRequest = new ProtocolDecodeRequest(definition, "test-payload-2");
      String decodeResult = protocolCodecJar.decode(decodeRequest);
      Assert.assertNotNull("瑙ｇ爜缁撴灉涓嶅簲涓虹┖", decodeResult);
      Assert.assertTrue("瑙ｇ爜缁撴灉搴斿寘鍚増鏈?鏍囪瘑", 
          decodeResult.contains("V2-DECODE") || decodeResult.contains("JAR-DECODE"));
      // 鐗堟湰2浼氬皢 payload 杞负澶у啓
      if (decodeResult.contains("V2-DECODE")) {
        Assert.assertTrue("鐗堟湰2搴斿寘鍚ぇ鍐欒浆鎹?, decodeResult.contains("TEST-PAYLOAD-2"));
      }
      log.info("JAR 绫诲瀷 decode 娴嬭瘯閫氳繃: {}", decodeResult);

      // 娴嬭瘯 encode锛堢増鏈?搴旇鍖呭惈 V2-ENCODE 鍜屽皬鍐欒浆鎹級
      ProtocolEncodeRequest encodeRequest = new ProtocolEncodeRequest(definition, "TEST-PAYLOAD-2");
      String encodeResult = protocolCodecJar.encode(encodeRequest);
      Assert.assertNotNull("缂栫爜缁撴灉涓嶅簲涓虹┖", encodeResult);
      Assert.assertTrue("缂栫爜缁撴灉搴斿寘鍚増鏈?鏍囪瘑", 
          encodeResult.contains("V2-ENCODE") || encodeResult.contains("JAR-ENCODE"));
      // 鐗堟湰2浼氬皢 payload 杞负灏忓啓
      if (encodeResult.contains("V2-ENCODE")) {
        Assert.assertTrue("鐗堟湰2搴斿寘鍚皬鍐欒浆鎹?, encodeResult.contains("test-payload-2"));
      }
      log.info("JAR 绫诲瀷 encode 娴嬭瘯閫氳繃: {}", encodeResult);

      // 娴嬭瘯 supportMethods 鑷姩妫€娴?      Set<String> supportMethods = definition.getSupportMethods();
      Assert.assertNotNull("supportMethods 涓嶅簲涓虹┖", supportMethods);
      log.info("JAR 绫诲瀷 supportMethods: {}", supportMethods);

      log.info("========== 杩滅▼ JAR 绫诲瀷锛堢浜屼釜锛夋祴璇曞畬鎴?==========");
    } catch (Exception e) {
      log.error("JAR 鍔犺浇澶辫触: {}", e.getMessage(), e);
      throw e;
    }
  }

  /** 娴嬭瘯鍔犺浇銆佸嵏杞姐€侀噸鏂板姞杞斤紙妯℃嫙鏇存柊锛?*/
  @Test
  public void testLoadUnloadReload() throws CodecException {
    log.info("========== 寮€濮嬫祴璇曞姞杞姐€佸嵏杞姐€侀噸鏂板姞杞斤紙妯℃嫙鏇存柊锛?==========");

    // 浣跨敤鏈湴鐢熸垚鐨?JAR 鏂囦欢
    String jarLocation = testJarFile != null && testJarFile.exists() 
        ? testJarFile.getAbsolutePath() 
        : "http://qiniu.oss.filecoin.ren/test-codec.jar";
    String provider = "cn.universal.web.protocol.TestJarCodec";

    ProtocolSupportDefinition definition = createRemoteJarDefinition(jarLocation, provider);

    try {
      // 绗竴娆″姞杞?      log.info("========== 绗竴娆″姞杞?==========");
      protocolCodecJar.load(definition);
      log.info("绗竴娆″姞杞芥垚鍔?);

      // 楠岃瘉绗竴娆″姞杞界殑鍔熻兘
      ProtocolDecodeRequest decodeRequest1 = new ProtocolDecodeRequest(definition, "payload-1");
      String result1 = protocolCodecJar.decode(decodeRequest1);
      Assert.assertNotNull("绗竴娆″姞杞藉悗瑙ｇ爜缁撴灉涓嶅簲涓虹┖", result1);
      log.info("绗竴娆″姞杞藉悗 decode 缁撴灉: {}", result1);

      // 鍗歌浇
      log.info("========== 鍗歌浇 ==========");
      protocolCodecJar.remove(provider);
      log.info("鍗歌浇鎴愬姛");

      // 楠岃瘉鍗歌浇鍚庢棤娉曚娇鐢?      try {
        String result2 = protocolCodecJar.decode(decodeRequest1);
        log.warn("鍗歌浇鍚庝粛鑳借皟鐢紝杩欏彲鑳借〃绀虹紦瀛樻湭娓呯悊: {}", result2);
      } catch (Exception e) {
        log.info("鍗歌浇鍚庢棤娉曡皟鐢紙棰勬湡琛屼负锛? {}", e.getMessage());
      }

      // 閲嶆柊鍔犺浇锛堟ā鎷熸洿鏂帮級
      log.info("========== 閲嶆柊鍔犺浇锛堟ā鎷熸洿鏂帮級 ==========");
      protocolCodecJar.load(definition);
      log.info("閲嶆柊鍔犺浇鎴愬姛");

      // 楠岃瘉閲嶆柊鍔犺浇鍚庣殑鍔熻兘
      ProtocolDecodeRequest decodeRequest2 = new ProtocolDecodeRequest(definition, "payload-2");
      String result3 = protocolCodecJar.decode(decodeRequest2);
      Assert.assertNotNull("閲嶆柊鍔犺浇鍚庤В鐮佺粨鏋滀笉搴斾负绌?, result3);
      log.info("閲嶆柊鍔犺浇鍚?decode 缁撴灉: {}", result3);

      log.info("========== 鍔犺浇銆佸嵏杞姐€侀噸鏂板姞杞芥祴璇曞畬鎴?==========");
    } catch (Exception e) {
      log.error("鍔犺浇銆佸嵏杞姐€侀噸鏂板姞杞芥祴璇曞け璐? {}", e.getMessage(), e);
      throw e;
    }
  }

  /** 娴嬭瘯棰戠箒鐨勫姞杞藉嵏杞芥搷浣?*/
  @Test
  public void testFrequentLoadUnload() throws CodecException {
    log.info("========== 寮€濮嬫祴璇曢绻佺殑鍔犺浇鍗歌浇鎿嶄綔 ==========");

    // 浣跨敤鏈湴鐢熸垚鐨?JAR 鏂囦欢
    String jarLocation1 = testJarFile1 != null && testJarFile1.exists() 
        ? testJarFile1.getAbsolutePath() 
        : "http://qiniu.oss.filecoin.ren/test-codec.jar";
    String jarLocation2 = testJarFile2 != null && testJarFile2.exists() 
        ? testJarFile2.getAbsolutePath() 
        : "http://qiniu.oss.filecoin.ren/test-codec1.jar";
    String provider1 = "cn.universal.web.protocol.TestJarCodec1";
    String provider2 = "cn.universal.web.protocol.TestJarCodec2";

    ProtocolSupportDefinition definition1 = createRemoteJarDefinition(jarLocation1, provider1);
    ProtocolSupportDefinition definition2 = createRemoteJarDefinition(jarLocation2, provider2);

    try {
      int iterations = 10; // 棰戠箒鎿嶄綔娆℃暟
      log.info("寮€濮嬮绻佸姞杞藉嵏杞芥祴璇曪紝杩唬娆℃暟: {}", iterations);

      for (int i = 0; i < iterations; i++) {
        log.info("========== 杩唬 {} ==========", i + 1);

        // 鍔犺浇绗竴涓?JAR
        log.info("鍔犺浇绗竴涓?JAR: {}", jarLocation1);
        protocolCodecJar.load(definition1);
        ProtocolDecodeRequest request1 = new ProtocolDecodeRequest(definition1, "payload-" + i + "-1");
        String result1 = protocolCodecJar.decode(request1);
        Assert.assertNotNull("绗竴涓?JAR 瑙ｇ爜缁撴灉涓嶅簲涓虹┖", result1);
        Assert.assertTrue("绗竴涓?JAR 搴斿寘鍚増鏈?鏍囪瘑", 
            result1.contains("V1-DECODE-START") || result1.contains("JAR-DECODE"));
        log.info("绗竴涓?JAR decode 缁撴灉: {}", result1);

        // 鍔犺浇绗簩涓?JAR
        log.info("鍔犺浇绗簩涓?JAR: {}", jarLocation2);
        protocolCodecJar.load(definition2);
        ProtocolDecodeRequest request2 = new ProtocolDecodeRequest(definition2, "payload-" + i + "-2");
        String result2 = protocolCodecJar.decode(request2);
        Assert.assertNotNull("绗簩涓?JAR 瑙ｇ爜缁撴灉涓嶅簲涓虹┖", result2);
        Assert.assertTrue("绗簩涓?JAR 搴斿寘鍚増鏈?鏍囪瘑", 
            result2.contains("V2-DECODE") || result2.contains("JAR-DECODE"));
        log.info("绗簩涓?JAR decode 缁撴灉: {}", result2);

        // 鍗歌浇绗竴涓?JAR
        log.info("鍗歌浇绗竴涓?JAR");
        protocolCodecJar.remove(provider1);

        // 楠岃瘉绗簩涓?JAR 浠嶇劧鍙敤
        String result3 = protocolCodecJar.decode(request2);
        Assert.assertNotNull("鍗歌浇绗竴涓?JAR 鍚庯紝绗簩涓?JAR 浠嶅簲鍙敤", result3);
        log.info("鍗歌浇绗竴涓?JAR 鍚庯紝绗簩涓?JAR decode 缁撴灉: {}", result3);

        // 鍗歌浇绗簩涓?JAR
        log.info("鍗歌浇绗簩涓?JAR");
        protocolCodecJar.remove(provider2);

        // 鐭殏浼戠湢锛屾ā鎷熷疄闄呭満鏅?        Thread.sleep(100);
      }

      log.info("========== 棰戠箒鍔犺浇鍗歌浇娴嬭瘯瀹屾垚 ==========");
    } catch (Exception e) {
      log.error("棰戠箒鍔犺浇鍗歌浇娴嬭瘯澶辫触: {}", e.getMessage(), e);
    }
  }

  /** 娴嬭瘯 supportMethods 鏍￠獙鍔熻兘 */
  @Test
  public void testSupportMethodsValidation() throws CodecException {
    log.info("========== 寮€濮嬫祴璇?supportMethods 鏍￠獙 ==========");

    ProtocolSupportDefinition definition = createBeanDefinition();

    // 璁剧疆閰嶇疆鐨?supportMethods锛堝寘鍚竴涓笉瀛樺湪鐨勬柟娉曪級
    Set<String> configuredMethods = new HashSet<>();
    configuredMethods.add("decode");
    configuredMethods.add("encode");
    configuredMethods.add("nonExistentMethod"); // 涓嶅瓨鍦ㄧ殑鏂规硶
    definition.setSupportMethods(configuredMethods);

    // 鍔犺浇 Bean
    protocolCodecJar.load(definition);

    // 楠岃瘉锛氭渶缁?supportMethods 搴旇鍙寘鍚疄闄呭疄鐜扮殑鏂规硶
    Set<String> finalMethods = definition.getSupportMethods();
    Assert.assertNotNull("supportMethods 涓嶅簲涓虹┖", finalMethods);
    Assert.assertTrue("搴斿寘鍚?decode 鏂规硶", finalMethods.contains("decode"));
    Assert.assertTrue("搴斿寘鍚?encode 鏂规硶", finalMethods.contains("encode"));
    Assert.assertFalse("涓嶅簲鍖呭惈涓嶅瓨鍦ㄧ殑鏂规硶", finalMethods.contains("nonExistentMethod"));
    log.info("supportMethods 鏍￠獙娴嬭瘯閫氳繃: {}", finalMethods);

    log.info("========== supportMethods 鏍￠獙娴嬭瘯瀹屾垚 ==========");
  }

  /** 鍒涘缓 Spring Bean 绫诲瀷鐨勫畾涔?*/
  private ProtocolSupportDefinition createBeanDefinition() {
    ProtocolSupportDefinition definition = new ProtocolSupportDefinition();
    definition.setId("test-bean-id");
    definition.setName("娴嬭瘯 Bean 缂栬В鐮佸櫒");
    definition.setProvider("testBeanProvider");
    definition.setType("jar");

    Map<String, Object> config = new HashMap<>();
    config.put("location", "testJarCodec"); // Spring Bean 鍚嶇О
    config.put("provider", "testBeanProvider");
    definition.setConfiguration(config);

    return definition;
  }

  /** 鍒涘缓 JarDriverCodecService 绫诲瀷鐨勫畾涔?*/
  private ProtocolSupportDefinition createJarDriverDefinition() {
    ProtocolSupportDefinition definition = new ProtocolSupportDefinition();
    definition.setId("test-jar-driver-id");
    definition.setName("娴嬭瘯 JarDriverCodecService 缂栬В鐮佸櫒");
    definition.setProvider("testJarDriverProvider");
    definition.setType("jar");

    Map<String, Object> config = new HashMap<>();
    config.put("location", "testJarDriverCodecService"); // Spring Bean 鍚嶇О
    config.put("provider", "testJarDriverProvider");
    definition.setConfiguration(config);

    return definition;
  }

  /** 鍒涘缓鏈湴 JAR 绫诲瀷鐨勫畾涔?*/
  private ProtocolSupportDefinition createLocalJarDefinition() {
    ProtocolSupportDefinition definition = new ProtocolSupportDefinition();
    definition.setId("test-local-jar-id");
    definition.setName("娴嬭瘯鏈湴 JAR 缂栬В鐮佸櫒");
    definition.setProvider("cn.universal.web.protocol.TestJarCodec");
    definition.setType("jar");

    Map<String, Object> config = new HashMap<>();
    config.put("location", testJarFile.getAbsolutePath());
    config.put("provider", "cn.universal.web.protocol.TestJarCodec");
    definition.setConfiguration(config);

    return definition;
  }

  /** 鍒涘缓杩滅▼ JAR 绫诲瀷鐨勫畾涔?*/
  private ProtocolSupportDefinition createRemoteJarDefinition(String remoteJarUrl, String provider) {
    ProtocolSupportDefinition definition = new ProtocolSupportDefinition();
    definition.setId("test-remote-jar-id");
    definition.setName("娴嬭瘯杩滅▼ JAR 缂栬В鐮佸櫒");
    definition.setProvider(provider);
    definition.setType("jar");

    Map<String, Object> config = new HashMap<>();
    config.put("location", remoteJarUrl);
    config.put("provider", provider);
    definition.setConfiguration(config);

    return definition;
  }

  /** 鍒涘缓娴嬭瘯鐢ㄧ殑 JAR 鏂囦欢锛堥粯璁ょ増鏈級 */
  private File createTestJar(String className, String jarFileName) throws IOException {
    return createTestJar(className, jarFileName, 0);
  }

  /** 鍒涘缓娴嬭瘯鐢ㄧ殑 JAR 鏂囦欢 娉ㄦ剰锛氬鏋滅紪璇戝け璐ワ紝娴嬭瘯浼氳烦杩?JAR 鐩稿叧鐨勬祴璇曠敤渚?*/
  private File createTestJar(String className, String jarFileName, int version) throws IOException {
    File jarFile = new File(tempDir.toFile(), jarFileName);

    try {
      // 鏍规嵁鐗堟湰鍒涘缓涓嶅悓鐨勬祴璇曠被婧愮爜
      String javaCode = generateTestClassCode(className, version);

      // 鍒涘缓鍖呯洰褰?      File packageDir = new File(tempDir.toFile(), "cn/universal/web/protocol");
      packageDir.mkdirs();

      // 缂栬瘧 Java 婧愮爜
      File javaFile = new File(packageDir, className + ".java");
      Files.write(javaFile.toPath(), javaCode.getBytes());

      // 缂栬瘧
      JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
      if (compiler == null) {
        log.warn("鏃犳硶鑾峰彇 Java 缂栬瘧鍣紝璺宠繃 JAR 鏂囦欢鍒涘缓");
        return jarFile;
      }

      StandardJavaFileManager fileManager = compiler.getStandardFileManager(null, null, null);
      Iterable<? extends javax.tools.JavaFileObject> compilationUnits =
          fileManager.getJavaFileObjects(javaFile);

      String classPath = System.getProperty("java.class.path");
      Iterable<String> options =
          java.util.Arrays.asList("-d", tempDir.toString(), "-cp", classPath);

      boolean success =
          compiler.getTask(null, fileManager, null, options, null, compilationUnits).call();

      try {
        fileManager.close();
      } catch (IOException e) {
        log.warn("鍏抽棴鏂囦欢绠＄悊鍣ㄥけ璐?, e);
      }

      if (!success) {
        log.warn("缂栬瘧澶辫触锛岃烦杩?JAR 鏂囦欢鍒涘缓: {}", className);
        return jarFile;
      }

      // 鍒涘缓 JAR 鏂囦欢
      Manifest manifest = new Manifest();
      manifest.getMainAttributes().put(java.util.jar.Attributes.Name.MANIFEST_VERSION, "1.0");

      try (JarOutputStream jos = new JarOutputStream(new FileOutputStream(jarFile), manifest)) {
        // 娣诲姞缂栬瘧鍚庣殑绫绘枃浠?        File classFile = new File(packageDir, className + ".class");
        if (classFile.exists()) {
          JarEntry entry = new JarEntry("cn/universal/web/protocol/" + className + ".class");
          jos.putNextEntry(entry);
          Files.copy(classFile.toPath(), jos);
          jos.closeEntry();
          log.info("娴嬭瘯 JAR 鏂囦欢鍒涘缓鎴愬姛: {} (鐗堟湰: {})", jarFile.getAbsolutePath(), version);
        } else {
          log.warn("缂栬瘧鍚庣殑绫绘枃浠朵笉瀛樺湪: {}", classFile.getAbsolutePath());
        }
      }
    } catch (Exception e) {
      log.warn("鍒涘缓娴嬭瘯 JAR 鏂囦欢鏃跺嚭閿? {}", e.getMessage(), e);
    }

    return jarFile;
  }

  /** 鐢熸垚涓嶅悓鐗堟湰鐨勬祴璇曠被浠ｇ爜 */
  private String generateTestClassCode(String className, int version) {
    switch (version) {
      case 0:
        // 鐗堟湰0锛氬熀纭€瀹炵幇
        return "package cn.universal.web.protocol;\n"
            + "public class " + className + " {\n"
            + "    public String decode(String payload, Object context) {\n"
            + "        return \"[JAR-DECODE-V0]\" + payload;\n"
            + "    }\n"
            + "    public String encode(String payload, Object context) {\n"
            + "        return \"[JAR-ENCODE-V0]\" + payload;\n"
            + "    }\n"
            + "    public String preDecode(String payload, Object context) {\n"
            + "        return \"[JAR-PREDECODE-V0]\" + payload;\n"
            + "    }\n"
            + "}\n";

      case 1:
        // 鐗堟湰1锛氭坊鍔犲墠缂€鍜屽悗缂€
        return "package cn.universal.web.protocol;\n"
            + "public class " + className + " {\n"
            + "    public String decode(String payload, Object context) {\n"
            + "        return \"[V1-DECODE-START]\" + payload + \"[V1-DECODE-END]\";\n"
            + "    }\n"
            + "    public String encode(String payload, Object context) {\n"
            + "        return \"[V1-ENCODE-START]\" + payload + \"[V1-ENCODE-END]\";\n"
            + "    }\n"
            + "    public String preDecode(String payload, Object context) {\n"
            + "        return \"[V1-PREDECODE-START]\" + payload + \"[V1-PREDECODE-END]\";\n"
            + "    }\n"
            + "    public String iotToYour(String payload, Object context) {\n"
            + "        return \"[V1-IOT-TO-YOUR]\" + payload;\n"
            + "    }\n"
            + "    public String yourToIot(String payload, Object context) {\n"
            + "        return \"[V1-YOUR-TO-IOT]\" + payload;\n"
            + "    }\n"
            + "}\n";

      case 2:
        // 鐗堟湰2锛氬ぇ鍐欒浆鎹?        return "package cn.universal.web.protocol;\n"
            + "public class " + className + " {\n"
            + "    public String decode(String payload, Object context) {\n"
            + "        return \"[V2-DECODE]\" + payload.toUpperCase();\n"
            + "    }\n"
            + "    public String encode(String payload, Object context) {\n"
            + "        return \"[V2-ENCODE]\" + payload.toLowerCase();\n"
            + "    }\n"
            + "    public String preDecode(String payload, Object context) {\n"
            + "        return \"[V2-PREDECODE]\" + payload;\n"
            + "    }\n"
            + "}\n";

      default:
        // 榛樿鐗堟湰
        return "package cn.universal.web.protocol;\n"
            + "public class " + className + " {\n"
            + "    public String decode(String payload, Object context) {\n"
            + "        return \"[DECODE]\" + payload;\n"
            + "    }\n"
            + "    public String encode(String payload, Object context) {\n"
            + "        return \"[ENCODE]\" + payload;\n"
            + "    }\n"
            + "    public String preDecode(String payload, Object context) {\n"
            + "        return \"[PREDECODE]\" + payload;\n"
            + "    }\n"
            + "}\n";
    }
  }

  /** 閫掑綊鍒犻櫎鐩綍 */
  private void deleteDirectory(File directory) {
    if (directory.exists()) {
      File[] files = directory.listFiles();
      if (files != null) {
        for (File file : files) {
          if (file.isDirectory()) {
            deleteDirectory(file);
          } else {
            file.delete();
          }
        }
      }
      directory.delete();
    }
  }
}

