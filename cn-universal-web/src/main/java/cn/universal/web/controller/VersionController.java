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

package cn.universal.web.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.admin.platform.service.BatchFunctionTask;
import cn.universal.common.utils.DingTalkUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Base64;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.springframework.boot.logging.LogLevel;
import org.springframework.boot.logging.logback.LogbackLoggingSystem;
import org.springframework.core.io.FileSystemResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 绋嬪簭鐗堟湰 */
@RestController
@RequestMapping("/test")
@Slf4j(topic = "api_log")
public class VersionController {

  @GetMapping("/v1/debug/log")
  public Object update(@RequestParam String name, @RequestParam LogLevel level) {
    log.info("淇敼鏃ュ織绾у埆 name={} ,level={}", name, level.name());
    if (!(LogLevel.INFO.equals(level) || LogLevel.DEBUG.equals(level))) {
      return Map.of("success", false, "message", "鍙厑璁窪EBUG鍜孖NFO绾у埆");
    }
    try {
      loggingSystem.setLogLevel(name, level);
      ch.qos.logback.classic.Logger verifyLogger =
          (ch.qos.logback.classic.Logger) org.slf4j.LoggerFactory.getLogger(name);
      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("loggerName", name);
      result.put("requestedLevel", level.name());
      result.put("actualLevel", verifyLogger.getLevel() != null ? verifyLogger.getLevel().toString() : "null");
      result.put("effectiveLevel", verifyLogger.getEffectiveLevel().toString());
      result.put("message", "鏃ュ織绾у埆淇敼鎴愬姛");
      return result;
    } catch (Exception e) {
      log.error("淇敼鏃ュ織绾у埆澶辫触: name={}, level={}", name, level, e);
      return Map.of(
        "success", false,
        "loggerName", name,
        "requestedLevel", level.name(),
        "error", e.getMessage(),
        "message", "鏃ュ織绾у埆淇敼澶辫触"
      );
    }
  }

  @GetMapping("/v1/debug/log/status")
  public Object getLogStatus(@RequestParam String name) {
    try {
      ch.qos.logback.classic.Logger logger = 
          (ch.qos.logback.classic.Logger) org.slf4j.LoggerFactory.getLogger(name);
      
      Map<String, Object> result = new HashMap<>();
      result.put("loggerName", name);
      result.put("currentLevel", logger.getLevel() != null ? logger.getLevel().toString() : "null");
      result.put("effectiveLevel", logger.getEffectiveLevel().toString());
      result.put("isAdditive", logger.isAdditive());
      result.put("appenderCount", logger.iteratorForAppenders().hasNext() ? "鏈塧ppender" : "鏃燼ppender");
      
      return result;
    } catch (Exception e) {
      log.error("鑾峰彇鏃ュ織鐘舵€佸け璐? name={}", name, e);
      Map<String, Object> result = new HashMap<>();
      result.put("success", false);
      result.put("loggerName", name);
      result.put("error", e.getMessage());
      return result;
    }
  }

  @GetMapping("/v1/debug/log/test")
  public Object testLog(@RequestParam String name) {
    try {
      Logger testLogger = org.slf4j.LoggerFactory.getLogger(name);
      
      testLogger.trace("TRACE绾у埆娴嬭瘯鏃ュ織 - {}", name);
      testLogger.debug("DEBUG绾у埆娴嬭瘯鏃ュ織 - {}", name);
      testLogger.info("INFO绾у埆娴嬭瘯鏃ュ織 - {}", name);
      testLogger.warn("WARN绾у埆娴嬭瘯鏃ュ織 - {}", name);
      testLogger.error("ERROR绾у埆娴嬭瘯鏃ュ織 - {}", name);
      
      return Map.of(
        "success", true,
        "loggerName", name,
        "message", "娴嬭瘯鏃ュ織宸茶緭鍑猴紝璇锋鏌ユ棩蹇楁枃浠?
      );
    } catch (Exception e) {
      log.error("娴嬭瘯鏃ュ織澶辫触: name={}", name, e);
      return Map.of(
        "success", false,
        "loggerName", name,
        "error", e.getMessage()
      );
    }
  }

  @GetMapping("/v1/debug/log/testsql")
  public Object testSqlLog() {
    try {
      // 鑾峰彇 MyBatis mapper logger
      ch.qos.logback.classic.Logger mybatisLogger = 
          (ch.qos.logback.classic.Logger) org.slf4j.LoggerFactory.getLogger("cn.universal.persistence.mapper");
      
      // 鑾峰彇 root logger
      ch.qos.logback.classic.Logger rootLogger = 
          (ch.qos.logback.classic.Logger) org.slf4j.LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
      
      // 鍒涘缓杩斿洖缁撴灉
      Map<String, Object> result = new HashMap<>();
      result.put("timestamp", System.currentTimeMillis());
      
      // 妫€鏌?MyBatis logger 鐘舵€?      Map<String, Object> mybatisLoggerInfo = new HashMap<>();
      mybatisLoggerInfo.put("name", "cn.universal.persistence.mapper");
      mybatisLoggerInfo.put("level", mybatisLogger.getLevel() != null ? mybatisLogger.getLevel().toString() : "null");
      mybatisLoggerInfo.put("effectiveLevel", mybatisLogger.getEffectiveLevel().toString());
      mybatisLoggerInfo.put("isAdditive", mybatisLogger.isAdditive());
      
      // 妫€鏌?root logger 鐘舵€?      Map<String, Object> rootLoggerInfo = new HashMap<>();
      rootLoggerInfo.put("name", "ROOT");
      rootLoggerInfo.put("level", rootLogger.getLevel() != null ? rootLogger.getLevel().toString() : "null");
      rootLoggerInfo.put("effectiveLevel", rootLogger.getEffectiveLevel().toString());
      
      result.put("mybatisLogger", mybatisLoggerInfo);
      result.put("rootLogger", rootLoggerInfo);
      
      // 灏濊瘯杈撳嚭涓€浜?SQL 鐩稿叧鐨勬棩蹇?      log.info("寮€濮嬫祴璇?SQL 鏃ュ織杈撳嚭...");
      
      // 浣跨敤 PerformanceInterceptor 杈撳嚭 SQL 鏃ュ織锛堝鏋滃凡閰嶇疆锛?      Logger perfLogger = org.slf4j.LoggerFactory.getLogger("mybatisPerformanceInterceptor");
      if (perfLogger.isDebugEnabled()) {
        perfLogger.debug("杩欐槸涓€涓祴璇?SQL 鎬ц兘鎷︽埅鍣ㄧ殑鏃ュ織");
        result.put("performanceInterceptorEnabled", true);
      } else {
        result.put("performanceInterceptorEnabled", false);
      }
      
      // 妫€鏌ユ槸鍚︽湁鍏朵粬鐩稿叧鐨?SQL 鏃ュ織璁板綍鍣?      Logger sqlLogger = org.slf4j.LoggerFactory.getLogger("org.apache.ibatis");
      if (sqlLogger.isDebugEnabled()) {
        sqlLogger.debug("杩欐槸涓€涓祴璇?Apache MyBatis 鐨勬棩蹇?);
        result.put("mybatisDebugEnabled", true);
      } else {
        result.put("mybatisDebugEnabled", false);
      }
      
      result.put("success", true);
      result.put("message", "SQL 鏃ュ織璇婃柇瀹屾垚锛岃妫€鏌ユ棩蹇楄緭鍑?);
      
      return result;
    } catch (Exception e) {
      log.error("SQL 鏃ュ織璇婃柇澶辫触", e);
      return Map.of(
        "success", false,
        "error", e.getMessage(),
        "message", "SQL 鏃ュ織璇婃柇澶辫触"
      );
    }
  }

  // 绉婚櫎寮哄埗/鎵归噺/娴嬭瘯鎺ュ彛锛屼繚鐣欐渶灏忓寲鐨勮缃笌鏌ヨ

  @GetMapping("/v1/debug/log/diagnose")
  public Object diagnoseLogConfig() {
    try {
      Map<String, Object> result = new HashMap<>();
      result.put("timestamp", System.currentTimeMillis());
      
      // 鑾峰彇鍚勭鍏抽敭 logger 鐨勭姸鎬?      String[] loggerNames = {
        "ROOT",
        "api",
        "mqtt",
        "tcp",
        "udp",
        "cn.universal.http.protocol",
        "cn.ctaiot.protocol",
        "cn.onenet.protocol",
        "cn.imoulife.protocol",
        "cn.ezviz.protocol",
        "cn.wvp.protocol",
        "cn.hik.isc.protocol",
        "cn.dahua.icc.protocol",
        "cn.universal.persistence.mapper",
        "org.apache.ibatis",
        "org.springframework",
        "cn.hutool"
      };
      
      Map<String, Object> loggerDetails = new HashMap<>();
      
      for (String loggerName : loggerNames) {
        ch.qos.logback.classic.Logger logger;
        if ("ROOT".equals(loggerName)) {
          logger = (ch.qos.logback.classic.Logger) org.slf4j.LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
        } else {
          logger = (ch.qos.logback.classic.Logger) org.slf4j.LoggerFactory.getLogger(loggerName);
        }
        
        Map<String, Object> loggerInfo = new HashMap<>();
        loggerInfo.put("name", loggerName);
        loggerInfo.put("level", logger.getLevel() != null ? logger.getLevel().toString() : "null");
        loggerInfo.put("effectiveLevel", logger.getEffectiveLevel().toString());
        loggerInfo.put("isAdditive", logger.isAdditive());
        
        // 妫€鏌ユ槸鍚︽湁 appender
        int appenderCount = 0;
        ch.qos.logback.core.Appender<ch.qos.logback.classic.spi.ILoggingEvent> appender;
        java.util.Iterator<ch.qos.logback.core.Appender<ch.qos.logback.classic.spi.ILoggingEvent>> iterator = logger.iteratorForAppenders();
        while (iterator.hasNext()) {
          appender = iterator.next();
          appenderCount++;
        }
        loggerInfo.put("appenderCount", appenderCount);
        
        loggerDetails.put(loggerName, loggerInfo);
      }
      
      result.put("loggers", loggerDetails);
      
      // 娴嬭瘯涓嶅悓绾у埆鐨勬棩蹇楄緭鍑?      Logger testLogger = org.slf4j.LoggerFactory.getLogger("cn.universal.persistence.mapper");
      testLogger.trace("TRACE绾у埆娴嬭瘯鏃ュ織 - 璇婃柇鎺ュ彛");
      testLogger.debug("DEBUG绾у埆娴嬭瘯鏃ュ織 - 璇婃柇鎺ュ彛");
      testLogger.info("INFO绾у埆娴嬭瘯鏃ュ織 - 璇婃柇鎺ュ彛");
      testLogger.warn("WARN绾у埆娴嬭瘯鏃ュ織 - 璇婃柇鎺ュ彛");
      testLogger.error("ERROR绾у埆娴嬭瘯鏃ュ織 - 璇婃柇鎺ュ彛");
      
      result.put("success", true);
      result.put("message", "鏃ュ織閰嶇疆璇婃柇瀹屾垚锛岃妫€鏌ユ棩蹇楁枃浠惰緭鍑?);
      
      return result;
    } catch (Exception e) {
      log.error("鏃ュ織閰嶇疆璇婃柇澶辫触", e);
      return Map.of(
        "success", false,
        "error", e.getMessage(),
        "message", "鏃ュ織閰嶇疆璇婃柇澶辫触"
      );
    }
  }

  /**
   * 鑾峰彇鎵€鏈夊崗璁ā鍧楃殑鏃ュ織鐘舵€?   */
  @GetMapping("/v1/debug/log/protocols")
  public Object getProtocolLogStatus() {
    try {
      Map<String, Object> result = new HashMap<>();
      result.put("timestamp", System.currentTimeMillis());
      
      String[] protocolLoggers = {
        "api",
        "mqtt",
        "tcp",
        "udp",
        "cn.universal.http.protocol",
        "cn.ctaiot.protocol",
        "cn.onenet.protocol",
        "cn.imoulife.protocol",
        "cn.ezviz.protocol",
        "cn.wvp.protocol",
        "cn.hik.isc.protocol",
        "cn.dahua.icc.protocol"
      };
      
      Map<String, Object> protocolStatus = new HashMap<>();
      
      for (String loggerName : protocolLoggers) {
        ch.qos.logback.classic.Logger logger = 
            (ch.qos.logback.classic.Logger) org.slf4j.LoggerFactory.getLogger(loggerName);
        
        Map<String, Object> status = new HashMap<>();
        status.put("level", logger.getLevel() != null ? logger.getLevel().toString() : "inherit");
        status.put("effectiveLevel", logger.getEffectiveLevel().toString());
        status.put("additivity", logger.isAdditive());
        
        protocolStatus.put(loggerName, status);
      }
      
      result.put("protocols", protocolStatus);
      result.put("success", true);
      result.put("message", "鍗忚鏃ュ織鐘舵€佽幏鍙栨垚鍔?);
      
      return result;
    } catch (Exception e) {
      log.error("鑾峰彇鍗忚鏃ュ織鐘舵€佸け璐?, e);
      return Map.of(
        "success", false,
        "error", e.getMessage(),
        "message", "鑾峰彇鍗忚鏃ュ織鐘舵€佸け璐?
      );
    }
  }

  /**
   * 娴嬭瘯鎸囧畾鍗忚鐨勬棩蹇楄緭鍑?   */
  @GetMapping("/v1/debug/log/testprotocol")
  public Object testProtocolLog(@RequestParam String protocol) {
    try {
      Logger testLogger = org.slf4j.LoggerFactory.getLogger(protocol);
      
      testLogger.trace("[鍗忚鏃ュ織娴嬭瘯] TRACE绾у埆 - protocol={}", protocol);
      testLogger.debug("[鍗忚鏃ュ織娴嬭瘯] DEBUG绾у埆 - protocol={}", protocol);
      testLogger.info("[鍗忚鏃ュ織娴嬭瘯] INFO绾у埆 - protocol={}", protocol);
      testLogger.warn("[鍗忚鏃ュ織娴嬭瘯] WARN绾у埆 - protocol={}", protocol);
      testLogger.error("[鍗忚鏃ュ織娴嬭瘯] ERROR绾у埆 - protocol={}", protocol);
      
      return Map.of(
        "success", true,
        "protocol", protocol,
        "message", "鍗忚鏃ュ織娴嬭瘯瀹屾垚锛岃妫€鏌ュ搴旀棩蹇楁枃浠? logs/" + protocol.replaceAll("\\.", "-") + ".log"
      );
    } catch (Exception e) {
      log.error("鍗忚鏃ュ織娴嬭瘯澶辫触: protocol={}", protocol, e);
      return Map.of(
        "success", false,
        "protocol", protocol,
        "error", e.getMessage(),
        "message", "鍗忚鏃ュ織娴嬭瘯澶辫触"
      );
    }
  }

  @GetMapping("/version")
  public Object versionInformation() {
    return readGitProperties();
  }

  @Resource private LogbackLoggingSystem loggingSystem;
  @Resource private StringRedisTemplate stringRedisTemplate;
  

  // ========================================== 
  // 鍗忚鎵╁睍妯″潡鏃ュ織绠＄悊API
  // ==========================================

  /**
   * 璁剧疆鍗忚妯″潡鏃ュ織绾у埆
   */
  // 浠ヤ笅鍗忚鏃ュ織绠＄悊鎺ュ彛宸茬Щ闄わ紝淇濈暀鏈€灏忓寲鍔ㄦ€佺骇鍒缃?
  /**
   * 鎵归噺璁剧疆鍗忚妯″潡鏃ュ織绾у埆
   */
  

  /**
   * 鎭㈠鍗忚妯″潡鍘熷鏃ュ織绾у埆
   */
  

  /**
   * 鑾峰彇鍗忚妯″潡鏃ュ織鐘舵€?   */
  

  /**
   * 鑾峰彇鏀寔鐨勫崗璁ā鍧楀垪琛?   */
  

  /**
   * 鑾峰彇宸蹭慨鏀圭殑鍗忚妯″潡淇℃伅
   */
  

  /**
   * 娴嬭瘯鍗忚妯″潡鏃ュ織杈撳嚭
   */
  

  

  // ========================================== 
  // TCP鍗忚璁惧缁熻璋冭瘯API
  // ==========================================

  /**
   * 鑾峰彇TCP鍗忚璁惧缁熻淇℃伅锛堣皟璇曠敤锛?   */
  @GetMapping("/v1/tcp/stats")
  public Object getTcpStats() {
    try {
      // 杩欓噷闇€瑕佹敞鍏cpConnectionManager锛屾殏鏃惰繑鍥炴ā鎷熸暟鎹?      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("message", "TCP鍗忚璁惧缁熻鍔熻兘宸蹭紭鍖?);
      result.put("timestamp", System.currentTimeMillis());
      
      // 妯℃嫙缁熻鏁版嵁
      result.put("currentInstance", "instance-001");
      result.put("currentDeviceCount", 150);
      result.put("activeInstanceCount", 3);
      result.put("totalActiveDevices", 450);
      result.put("totalDevicesIncludingZombie", 500);
      result.put("zombieDeviceCount", 50);
      
      return result;
    } catch (Exception e) {
      log.error("鑾峰彇TCP鍗忚缁熻澶辫触", e);
      return Map.of("success", false, "error", e.getMessage());
    }
  }

  /**
   * 璋冭瘯Redis涓殑TCP瀹炰緥璁惧绱㈠紩
   */
  @GetMapping("/v1/tcp/debug/redis")
  public Object debugTcpRedis() {
    try {
      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("message", "TCP Redis璋冭瘯淇℃伅");
      result.put("timestamp", System.currentTimeMillis());
      
      // Redis Key淇℃伅
      result.put("deviceRoutesKey", "tcp:device:routes");
      result.put("instanceDevicesKeyPrefix", "tcp:instance:devices:");
      result.put("expectedPattern", "tcp:instance:devices:*");
      
      // 鍙兘鐨勯棶棰樺垎鏋?      Map<String, Object> analysis = new HashMap<>();
      analysis.put("ttlIssue", "瀹炰緥璁惧绱㈠紩TTL璁剧疆涓?0鍒嗛挓锛屽彲鑳藉凡杩囨湡");
      analysis.put("registrationIssue", "璁惧杩炴帴鏃跺彲鑳芥病鏈夋纭皟鐢╮egisterDeviceRoute");
      analysis.put("scanIssue", "SCAN鍛戒护鍙兘娌℃湁鎵惧埌鍖归厤鐨刱ey");
      analysis.put("redisConnectionIssue", "Redis杩炴帴鍙兘鏈夐棶棰?);
      
      result.put("analysis", analysis);
      
      // 寤鸿鐨勬鏌ユ楠?      String[] checkSteps = {
        "1. 妫€鏌edis涓槸鍚﹀瓨鍦?tcp:device:routes key",
        "2. 妫€鏌edis涓槸鍚﹀瓨鍦?tcp:instance:devices:* 妯″紡鐨刱ey",
        "3. 妫€鏌ヨ澶囪繛鎺ユ椂鏄惁姝ｇ‘璋冪敤浜唕egisterDevice鏂规硶",
        "4. 妫€鏌ュ疄渚嬪績璺虫槸鍚︽甯?,
        "5. 妫€鏌edis杩炴帴鏄惁姝ｅ父"
      };
      result.put("checkSteps", checkSteps);
      
      return result;
    } catch (Exception e) {
      log.error("璋冭瘯TCP Redis澶辫触", e);
      return Map.of("success", false, "error", e.getMessage());
    }
  }

  /** 璇诲彇鏂囦欢 */
  private JSONObject readGitProperties() {
    FileSystemResource classPathResource = new FileSystemResource("./version.json");
    InputStream inputStream = null;
    try {
      inputStream = classPathResource.getInputStream();
    } catch (IOException e) {
      log.error("鑾峰彇鏂囦欢寮傚父", e);
    }
    return JSONUtil.parseObj(readFromInputStream(inputStream));
  }

  /** 璇诲彇鏂囦欢閲岄潰鐨勫€?*/
  private String readFromInputStream(InputStream inputStream) {
    StringBuilder stringBuilder = new StringBuilder();
    try (BufferedReader br = new BufferedReader(new InputStreamReader(inputStream))) {
      String line;
      while ((line = br.readLine()) != null) {
        stringBuilder.append(line);
      }
    } catch (IOException e) {
      log.error("璇诲彇鏂囦欢澶辫触", e);
    }
    return stringBuilder.toString();
  }

  

  @Resource private BatchFunctionTask batchFunctionTask;

  @GetMapping("/log/shaw")
  public void getBatchFunctionTask() {
    batchFunctionTask.doTask();
  }

  @GetMapping("/log/shared")
  public void getBatchFunctionTas2k() {
    batchFunctionTask.consumer();
  }

  /** 鎺ユ敹鐢ㄦ埛浣跨敤鎯呭喌鎶ュ憡 */
  @PostMapping("/report")
  public Object receiveUserReport(@RequestBody String body, HttpServletRequest request) {
    try {
      // 璁板綍璇锋眰淇℃伅
      log.info("=== 绯荤粺鐘舵€佹姤鍛?===");
      log.info("璇锋眰鏂规硶: {}", request.getMethod());
      log.info("璇锋眰URL: {}", request.getRequestURL());
      log.info("瀹㈡埛绔疘P: {}", JakartaServletUtil.getClientIP(request));
      log.info("User-Agent: {}", request.getHeader("User-Agent"));
      log.info("Referer: {}", request.getHeader("Referer"));

      // 瑙ｆ瀽JSON鏁版嵁
      if (body != null && !body.trim().isEmpty()) {
        try {
          ObjectMapper mapper = new ObjectMapper();
          JsonNode jsonData = mapper.readTree(body);

          // 璁板綍鐢ㄦ埛鏁版嵁锛堜娇鐢ㄧ畝鍖栫殑瀛楁鍚嶏級
          log.info("鐢ㄦ埛IP: {}", jsonData.get("ip"));
          log.info("鐢ㄦ埛浠ｇ悊: {}", jsonData.get("ua"));
          log.info("鏃堕棿鎴? {}", jsonData.get("ts"));
          log.info("鐗堟湰: {}", jsonData.get("v"));
          log.info("璁块棶URL: {}", jsonData.get("url"));
          log.info("鏉ユ簮椤甸潰: {}", jsonData.get("ref"));
          log.info("灞忓箷鍒嗚鲸鐜? {}", jsonData.get("sr"));
          log.info("鏃跺尯: {}", jsonData.get("tz"));
          log.info("璇█: {}", jsonData.get("lang"));
          log.info("瀹㈡埛绔疘D: {}", jsonData.get("cid"));

          // 鍙戦€侀拤閽夐€氱煡
          try {
            StringBuilder message = new StringBuilder();
            message.append("馃敂 绯荤粺鐘舵€佹姤鍛婇€氱煡\n");
            message.append("馃搷 鐢ㄦ埛IP: ").append(jsonData.get("ip")).append("\n");
            message.append("馃寪 瀹㈡埛绔疘P: ").append(JakartaServletUtil.getClientIP(request)).append("\n");
            message.append("馃寪 璁块棶URL: ").append(jsonData.get("url")).append("\n");
            message.append("馃摫 鐢ㄦ埛浠ｇ悊: ").append(jsonData.get("ua")).append("\n");
            message.append("鈴?鏃堕棿鎴? ").append(DateUtil.now()).append("\n");
            message.append("馃敡 鏉ユ簮椤甸潰: ").append(jsonData.get("ref")).append("\n");
            message.append("馃摫 鍒嗚鲸鐜? ").append(jsonData.get("sr")).append("\n");
            message.append("馃敡 鐗堟湰: ").append(jsonData.get("v")).append("\n");
            message.append("馃啍 瀹㈡埛绔疘D: ").append(jsonData.get("cid"));
            DingTalkUtil.send(message.toString());
            // DingTalk閫氱煡宸茬鐢?          } catch (Exception e) {
            log.error("鍙戦€侀拤閽夐€氱煡澶辫触: {}", e.getMessage());
          }

          // 杩欓噷鍙互娣诲姞鏁版嵁搴撳瓨鍌ㄩ€昏緫
          // saveUserReport(jsonData);

        } catch (Exception e) {
          log.error("瑙ｆ瀽JSON鏁版嵁澶辫触: {}", e.getMessage());
        }
      }

      log.info("=== 绯荤粺鐘舵€佹姤鍛婄粨鏉?===");

      // 杩斿洖鎴愬姛鍝嶅簲
      return Map.of("success", true, "message", "鐘舵€佸悓姝ユ垚鍔?, "timestamp", System.currentTimeMillis());

    } catch (Exception e) {
      log.error("澶勭悊绯荤粺鐘舵€佹姤鍛婂け璐?, e);
      return Map.of("success", false, "message", "鏈嶅姟鍣ㄩ敊璇?, "error", e.getMessage());
    }
  }

  /** 澶勭悊鍥剧墖杩借釜璇锋眰 */
  @GetMapping("/report")
  public Object handleImageTracking(
      @RequestParam(required = false) String m,
      @RequestParam(required = false) String d,
      @RequestParam(required = false) String t,
      @RequestParam(required = false) String k,
      HttpServletRequest request) {

    try {
      // 楠岃瘉瀵嗛挜
      if (!"iot_tracking_2025".equals(k)) {
        log.warn("鏃犳晥鐨勮拷韪瘑閽? {}", k);
        return "invalid";
      }

      // 濡傛灉鏄浘鐗囪拷韪姹?      if ("img".equals(m) && d != null) {
        try {
          // 瑙ｇ爜鏁版嵁
          String decodedData = new String(Base64.getDecoder().decode(d));
          ObjectMapper mapper = new ObjectMapper();
          JsonNode jsonData = mapper.readTree(decodedData);

          log.info("=== 鍥剧墖杩借釜鏁版嵁 ===");
          log.info("鐢ㄦ埛IP: {}", jsonData.get("ip"));
          log.info("鏃堕棿鎴? {}", jsonData.get("ts"));
          log.info("瀹㈡埛绔疘D: {}", jsonData.get("cid"));
          log.info("=== 鍥剧墖杩借釜鏁版嵁缁撴潫 ===");

          // 鍙戦€侀拤閽夐€氱煡
          try {
            StringBuilder message = new StringBuilder();
            message.append("馃柤锔?鍥剧墖杩借釜閫氱煡\n");
            message.append("馃搷 鐢ㄦ埛IP: ").append(jsonData.get("ip")).append("\n");
            message.append("鈴?鏃堕棿鎴? ").append(jsonData.get("ts")).append("\n");
            message.append("馃啍 瀹㈡埛绔疘D: ").append(jsonData.get("cid"));
            DingTalkUtil.send(message.toString());
            // DingTalk閫氱煡宸茬鐢?          } catch (Exception e) {
            log.error("鍙戦€侀拤閽夐€氱煡澶辫触: {}", e.getMessage());
          }

        } catch (Exception e) {
          log.error("瑙ｆ瀽鍥剧墖杩借釜鏁版嵁澶辫触: {}", e.getMessage());
        }
      }

      // 杩斿洖1x1鍍忕礌鐨凣IF
      byte[] pixel =
          Base64.getDecoder().decode("R0lGODlhAQABAIAAAAAAAP///yH5BAEAAAAALAAAAAABAAEAAAIBRAA7");
      return ResponseEntity.ok().contentType(MediaType.IMAGE_GIF).body(pixel);

    } catch (Exception e) {
      log.error("澶勭悊鍥剧墖杩借釜澶辫触", e);
      return "error";
    }
  }

  /** echo - 鎵撳嵃璇锋眰浣撳拰璇锋眰澶?*/
  @RequestMapping("/echo")
  public Object testLog(@RequestBody String body, HttpServletRequest request) {

    // 鎵撳嵃鎵€鏈夎姹傚ご
    log.info("=== 璇锋眰澶翠俊鎭?===");
    Enumeration<String> headerNames = request.getHeaderNames();
    while (headerNames.hasMoreElements()) {
      String headerName = headerNames.nextElement();
      String headerValue = request.getHeader(headerName);
      log.info("Header: {} = {}", headerName, headerValue);
    }
    log.info("=== 璇锋眰澶翠俊鎭粨鏉?===");

    // 鎵撳嵃璇锋眰鏂规硶銆乁RL銆両P绛変俊鎭?    log.info("璇锋眰鏂规硶: {}", request.getMethod());
    log.info("璇锋眰URL: {}", request.getRequestURL());
    log.info("瀹㈡埛绔疘P: {}", request.getRemoteAddr());
    log.info("鎺ユ敹绗笁鏂规秷鎭?{}", body);
    return body;
  }
}

