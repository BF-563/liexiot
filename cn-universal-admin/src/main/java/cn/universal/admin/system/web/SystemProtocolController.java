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

package cn.universal.admin.system.web;

import cn.universal.core.protocol.ProtocolModuleInfo;
import cn.universal.core.protocol.ProtocolModuleRegistry;
import cn.universal.core.protocol.ProtocolModuleRuntimeRegistry;
import cn.universal.core.service.IoTDownlFactory;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.security.BaseController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 绯荤粺鍗忚妯″潡鐘舵€佹帶鍒跺櫒
 *
 * <p>鎻愪緵绯荤粺涓悇涓崗璁ā鍧楃殑鍚敤鐘舵€佹煡璇㈡帴鍙ｏ紝甯姪鍓嶇浜嗚В褰撳墠鍙敤鐨勫崗璁湇鍔? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/2
 */
@RestController
@Tag(name = "绯荤粺鍗忚妯″潡", description = "绯荤粺鍗忚妯″潡鐘舵€佺鐞?)
@RequestMapping("/admin/protocol")
@Slf4j
public class SystemProtocolController extends BaseController {

  @Resource private ProtocolModuleRegistry protocolModuleRegistry;

  @Resource private ProtocolModuleRuntimeRegistry protocolModuleRuntimeRegistry;

  /**
   * 鑾峰彇绯荤粺鍗忚妯″潡鐘舵€?   *
   * <p>鏌ヨ褰撳墠绯荤粺涓墍鏈夊崗璁ā鍧楃殑鍚敤鐘舵€侊紝鍖呮嫭锛?   *
   * <ul>
   *   <li>CT-AIoT (鐢典俊鐗╄仈缃戝钩鍙?
   *   <li>MQTT (娑堟伅闃熷垪閬ユ祴浼犺緭)
   *   <li>TCP (浼犺緭鎺у埗鍗忚)
   *   <li>HTTP (瓒呮枃鏈紶杈撳崗璁?
   *   <li>OneNet (涓浗绉诲姩鐗╄仈缃戝钩鍙?
   *   <li>ImouLife (涔愭浜?
   * </ul>
   *
   * @return 鍗忚妯″潡鐘舵€佷俊鎭?   */
  @Operation(summary = "鑾峰彇鍗忚妯″潡鐘舵€?, description = "鏌ヨ褰撳墠绯荤粺涓墍鏈夊崗璁ā鍧楃殑鍚敤鐘舵€?)
  @GetMapping("/status")
  public AjaxResult getProtocolModuleStatus() {
    log.info("鏌ヨ鍗忚妯″潡鐘舵€?);

    try {
      // 浣跨敤杩愯鏃舵敞鍐岃〃鑾峰彇瀹為檯杩愯鐨勫崗璁ā鍧?      Map<String, Map<String, Object>> runtimeProtocols = new HashMap<>();
      ProtocolModuleRuntimeRegistry.getAllRuntimeProtocols()
          .forEach(
              protocol -> {
                Map<String, Object> details = new HashMap<>();
                details.put("code", protocol.getCode());
                details.put("name", protocol.getName());
                details.put("description", protocol.getDescription());
                details.put("version", protocol.getVersion());
                details.put("vendor", protocol.getVendor());
                details.put("isCore", protocol.isCore());
                details.put("category", protocol.getCategory().name());
                details.put("available", true); // 杩愯鏃舵敞鍐岃〃涓殑閮芥槸鍙敤鐨?                details.put("status", "宸插惎鐢?);
                // 娣诲姞鏄惁鏀寔鎵嬪姩鍒涘缓浜у搧鐨勪俊鎭?                details.put("isManualCreatable", protocol.isManualCreatable());
                details.put("notCreatableReason", protocol.getNotCreatableReason());
                runtimeProtocols.put(protocol.getCode(), details);
              });

      // 鑾峰彇缁熻淇℃伅
      ProtocolModuleRuntimeRegistry.RuntimeStatistics stats =
          ProtocolModuleRuntimeRegistry.getStatistics();
      int totalRegistered = ProtocolModuleRegistry.getAllProtocolCodes().size();

      Map<String, Object> response = new HashMap<>();
      response.put("protocols", runtimeProtocols);
      response.put("totalEnabled", stats.getTotalRunning());
      response.put("totalRegistered", totalRegistered);
      response.put("coreModulesCount", stats.getCoreCount());
      response.put("optionalModulesCount", stats.getOptionalCount());
      response.put("categoryStats", stats.getCategoryStats());

      return AjaxResult.success("鏌ヨ鎴愬姛", response);

    } catch (Exception e) {
      log.error("鏌ヨ鍗忚妯″潡鐘舵€佸け璐?, e);
      return AjaxResult.error("鏌ヨ鍗忚妯″潡鐘舵€佸け璐? " + e.getMessage());
    }
  }

  /**
   * 妫€鏌ユ寚瀹氬崗璁ā鍧楁槸鍚﹀彲鐢?   *
   * @param protocolCode 鍗忚浠ｇ爜 (濡? ctwing, mqtt, tcp, http, onenet, imoulife)
   * @return 鍗忚妯″潡鍙敤鎬т俊鎭?   */
  @Operation(summary = "妫€鏌ュ崗璁ā鍧楀彲鐢ㄦ€?, description = "妫€鏌ユ寚瀹氬崗璁ā鍧楁槸鍚﹀彲鐢?)
  @GetMapping("/check")
  public AjaxResult checkProtocolAvailability(String protocolCode) {
    try {
      if (protocolCode == null || protocolCode.trim().isEmpty()) {
        return AjaxResult.error("鍗忚浠ｇ爜涓嶈兘涓虹┖");
      }

      // 浣跨敤杩愯鏃舵敞鍐岃〃妫€鏌ュ崗璁槸鍚﹀彲鐢?      boolean available = ProtocolModuleRuntimeRegistry.isProtocolRunning(protocolCode);
      ProtocolModuleInfo protocolInfo = ProtocolModuleRuntimeRegistry.getProtocolInfo(protocolCode);

      Map<String, Object> result = new HashMap<>();
      result.put("protocolCode", protocolCode);
      result.put("available", available);
      result.put("status", available ? "鍙敤" : "涓嶅彲鐢?);

      // 濡傛灉鍗忚鍙敤锛屾坊鍔犺缁嗕俊鎭?      if (available && protocolInfo != null) {
        result.put("name", protocolInfo.getName());
        result.put("description", protocolInfo.getDescription());
        result.put("version", protocolInfo.getVersion());
        result.put("vendor", protocolInfo.getVendor());
        result.put("isCore", protocolInfo.isCore());
        result.put("category", protocolInfo.getCategory().name());
      }
      result.put("timestamp", System.currentTimeMillis());

      if (available) {
        log.info("[鍗忚妯″潡妫€鏌 鍗忚 {} 鍙敤", protocolCode);
        return AjaxResult.success("鍗忚妯″潡鍙敤", result);
      } else {
        log.warn(
            "[鍗忚妯″潡妫€鏌 鍗忚 {} 涓嶅彲鐢紝鍙敤鍗忚: {}", protocolCode, IoTDownlFactory.getEnabledDownServices());
        result.put("availableProtocols", IoTDownlFactory.getEnabledDownServices());
        return AjaxResult.success("鍗忚妯″潡涓嶅彲鐢?, result);
      }

    } catch (Exception e) {
      log.error("[鍗忚妯″潡妫€鏌 妫€鏌ュ崗璁?{} 澶辫触", protocolCode, e);
      return AjaxResult.error("妫€鏌ュ崗璁ā鍧楀け璐? " + e.getMessage());
    }
  }

  /**
   * 鑾峰彇鍗忚妯″潡鍒嗙被缁熻
   *
   * @return 鍗忚妯″潡鍒嗙被缁熻淇℃伅
   */
  @Operation(summary = "鑾峰彇鍗忚鍒嗙被缁熻", description = "鎸夊垎绫荤粺璁″崗璁ā鍧楁暟閲?)
  @GetMapping("/categories")
  public AjaxResult getProtocolCategories() {
    try {
      Map<String, Object> result = new HashMap<>();

      // 鎸夊垎绫荤粺璁?      Map<String, Integer> categoryStats = new HashMap<>();
      Map<String, java.util.List<String>> categoryModules = new HashMap<>();

      for (ProtocolModuleInfo.ProtocolCategory category :
          ProtocolModuleInfo.ProtocolCategory.values()) {
        java.util.List<ProtocolModuleInfo> modules =
            ProtocolModuleRegistry.getModulesByCategory(category);
        categoryStats.put(category.name(), modules.size());

        java.util.List<String> moduleNames =
            modules.stream()
                .map(ProtocolModuleInfo::getName)
                .collect(java.util.stream.Collectors.toList());
        categoryModules.put(category.name(), moduleNames);
      }

      result.put("categoryStats", categoryStats);
      result.put("categoryModules", categoryModules);

      // 鏍稿績妯″潡缁熻
      java.util.List<ProtocolModuleInfo> coreModules = ProtocolModuleRegistry.getCoreModules();
      java.util.List<ProtocolModuleInfo> optionalModules =
          ProtocolModuleRegistry.getOptionalModules();

      result.put(
          "coreModules",
          coreModules.stream()
              .map(
                  m ->
                      Map.of(
                          "code",
                          m.getCode(),
                          "name",
                          m.getName(),
                          "category",
                          m.getCategory().name()))
              .collect(java.util.stream.Collectors.toList()));

      result.put(
          "optionalModules",
          optionalModules.stream()
              .map(
                  m ->
                      Map.of(
                          "code",
                          m.getCode(),
                          "name",
                          m.getName(),
                          "category",
                          m.getCategory().name()))
              .collect(java.util.stream.Collectors.toList()));

      result.put("timestamp", System.currentTimeMillis());

      return AjaxResult.success("鏌ヨ鎴愬姛", result);

    } catch (Exception e) {
      log.error("[鍗忚鍒嗙被缁熻] 鏌ヨ澶辫触", e);
      return AjaxResult.error("鏌ヨ鍗忚鍒嗙被澶辫触: " + e.getMessage());
    }
  }
}

