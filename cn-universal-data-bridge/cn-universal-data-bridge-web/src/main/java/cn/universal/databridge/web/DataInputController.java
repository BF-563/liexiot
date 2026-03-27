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

package cn.universal.databridge.web;

import cn.universal.databridge.entity.DataBridgeConfig;
import cn.universal.databridge.entity.DataInputLog;
import cn.universal.databridge.manager.DataInputManager;
import cn.universal.databridge.service.DataBridgeConfigService;
import cn.universal.databridge.service.DataInputLogService;
import cn.universal.persistence.page.PageUtils;
import cn.universal.persistence.page.TableDataInfo;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.security.BaseController;
import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 鏁版嵁杈撳叆鎺у埗鍣? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@RestController
@RequestMapping("/databridge/input")
@Slf4j
public class DataInputController extends BaseController {

  @Resource private DataInputManager dataInputManager;

  @Resource private DataBridgeConfigService dataBridgeConfigService;

  @Resource private DataInputLogService dataInputLogService;

  /** 鍚姩鏁版嵁杈撳叆浠诲姟 */
  @PostMapping("/start/{configId}")
  @PreAuthorize("@ss.hasPermi('databridge:input:start')")
  public AjaxResult<Void> startInputTask(@PathVariable Long configId) {
    try {
      dataInputManager.startInputTask(configId);
      return success("鏁版嵁杈撳叆浠诲姟鍚姩鎴愬姛");
    } catch (Exception e) {
      log.error("鍚姩鏁版嵁杈撳叆浠诲姟澶辫触: {}", e.getMessage(), e);
      return error("鍚姩鏁版嵁杈撳叆浠诲姟澶辫触: " + e.getMessage());
    }
  }

  /** 鍋滄鏁版嵁杈撳叆浠诲姟 */
  @PostMapping("/stop/{configId}")
  @PreAuthorize("@ss.hasPermi('databridge:input:stop')")
  public AjaxResult<Void> stopInputTask(@PathVariable Long configId) {
    try {
      dataInputManager.stopInputTask(configId);
      return success("鏁版嵁杈撳叆浠诲姟鍋滄鎴愬姛");
    } catch (Exception e) {
      log.error("鍋滄鏁版嵁杈撳叆浠诲姟澶辫触: {}", e.getMessage(), e);
      return error("鍋滄鏁版嵁杈撳叆浠诲姟澶辫触: " + e.getMessage());
    }
  }

  /** 妫€鏌ヤ换鍔¤繍琛岀姸鎬?*/
  @GetMapping("/status/{configId}")
  @PreAuthorize("@ss.hasPermi('databridge:input:query')")
  public AjaxResult<Boolean> getTaskStatus(@PathVariable Long configId) {
    try {
      Boolean isRunning = dataInputManager.isTaskRunning(configId);
      return AjaxResult.success(isRunning);
    } catch (Exception e) {
      log.error("鏌ヨ浠诲姟鐘舵€佸け璐? {}", e.getMessage(), e);
      return AjaxResult.error("鏌ヨ浠诲姟鐘舵€佸け璐? " + e.getMessage(), (Boolean) null);
    }
  }

  /** 鑾峰彇杈撳叆閰嶇疆鍒楄〃 */
  @GetMapping("/configs")
  @PreAuthorize("@ss.hasPermi('databridge:input:list')")
  public TableDataInfo<DataBridgeConfig> getInputConfigs(DataBridgeConfig config) {
    try {
      PageUtils.startPage();
      // TODO: 闇€瑕侀噸鏂板疄鐜拌緭鍏ラ厤缃煡璇㈤€昏緫锛屽洜涓篋irection鏋氫妇宸茶绉婚櫎
      List<DataBridgeConfig> list = dataBridgeConfigService.getAllConfigs();
      return PageUtils.<DataBridgeConfig>getDataTable(list);
    } catch (Exception e) {
      log.error("鏌ヨ杈撳叆閰嶇疆鍒楄〃澶辫触: {}", e.getMessage(), e);
      return PageUtils.getDataTable(List.of());
    }
  }

  /** 鑾峰彇杈撳叆鏃ュ織鍒楄〃 */
  @GetMapping("/logs")
  @PreAuthorize("@ss.hasPermi('databridge:input:log')")
  public TableDataInfo<DataInputLog> getInputLogs(@RequestParam(required = false) Long configId) {
    try {
      PageUtils.startPage();
      List<DataInputLog> logs;
      if (configId != null) {
        logs = dataInputLogService.getByConfigId(configId);
      } else {
        // TODO: 瀹炵幇鏌ヨ鎵€鏈夋棩蹇楃殑鏂规硶
        logs = List.of();
      }
      return getDataTable(logs);
    } catch (Exception e) {
      log.error("鏌ヨ杈撳叆鏃ュ織澶辫触: {}", e.getMessage(), e);
      return PageUtils.getDataTable(List.of());
    }
  }

  /** 鑾峰彇鏈€杩戠殑杈撳叆鏃ュ織 */
  @GetMapping("/logs/recent/{configId}")
  @PreAuthorize("@ss.hasPermi('databridge:input:log')")
  public AjaxResult<List<DataInputLog>> getRecentLogs(
      @PathVariable Long configId, @RequestParam(defaultValue = "10") int limit) {
    try {
      List<DataInputLog> logs = dataInputLogService.getRecentLogs(configId, limit);
      return AjaxResult.success(logs);
    } catch (Exception e) {
      log.error("鏌ヨ鏈€杩戞棩蹇楀け璐? {}", e.getMessage(), e);
      return AjaxResult.error("鏌ヨ鏈€杩戞棩蹇楀け璐? " + e.getMessage(), (List<DataInputLog>) null);
    }
  }

  /** 鑾峰彇鎴愬姛鐜囩粺璁?*/
  @GetMapping("/stats/success-rate/{configId}")
  @PreAuthorize("@ss.hasPermi('databridge:input:stats')")
  public AjaxResult<Double> getSuccessRate(
      @PathVariable Long configId,
      @RequestParam(required = false) LocalDateTime startTime,
      @RequestParam(required = false) LocalDateTime endTime) {
    try {
      if (startTime == null) {
        startTime = LocalDateTime.now().minusDays(7); // 榛樿鏌ヨ鏈€杩?澶?      }
      if (endTime == null) {
        endTime = LocalDateTime.now();
      }

      Double successRate = dataInputLogService.getSuccessRate(configId, startTime, endTime);
      return AjaxResult.success(successRate != null ? successRate : 0.0);
    } catch (Exception e) {
      log.error("鏌ヨ鎴愬姛鐜囧け璐? {}", e.getMessage(), e);
      return AjaxResult.error("鏌ヨ鎴愬姛鐜囧け璐? " + e.getMessage(), (Double) null);
    }
  }

  /** 鎵归噺鍚姩杈撳叆浠诲姟 */
  @PostMapping("/batch/start")
  @PreAuthorize("@ss.hasPermi('databridge:input:start')")
  public AjaxResult<Void> batchStartInputTasks(@RequestBody List<Long> configIds) {
    try {
      int successCount = 0;
      int failCount = 0;

      for (Long configId : configIds) {
        try {
          dataInputManager.startInputTask(configId);
          successCount++;
        } catch (Exception e) {
          failCount++;
          log.error("鍚姩杈撳叆浠诲姟澶辫触锛岄厤缃甀D: {}, 閿欒: {}", configId, e.getMessage());
        }
      }

      return success(String.format("鎵归噺鍚姩瀹屾垚锛屾垚鍔? %d, 澶辫触: %d", successCount, failCount));
    } catch (Exception e) {
      log.error("鎵归噺鍚姩杈撳叆浠诲姟澶辫触: {}", e.getMessage(), e);
      return error("鎵归噺鍚姩杈撳叆浠诲姟澶辫触: " + e.getMessage());
    }
  }

  /** 鎵归噺鍋滄杈撳叆浠诲姟 */
  @PostMapping("/batch/stop")
  @PreAuthorize("@ss.hasPermi('databridge:input:stop')")
  public AjaxResult<Void> batchStopInputTasks(@RequestBody List<Long> configIds) {
    try {
      int successCount = 0;
      int failCount = 0;

      for (Long configId : configIds) {
        try {
          dataInputManager.stopInputTask(configId);
          successCount++;
        } catch (Exception e) {
          failCount++;
          log.error("鍋滄杈撳叆浠诲姟澶辫触锛岄厤缃甀D: {}, 閿欒: {}", configId, e.getMessage());
        }
      }

      return success(String.format("鎵归噺鍋滄瀹屾垚锛屾垚鍔? %d, 澶辫触: %d", successCount, failCount));
    } catch (Exception e) {
      log.error("鎵归噺鍋滄杈撳叆浠诲姟澶辫触: {}", e.getMessage(), e);
      return error("鎵归噺鍋滄杈撳叆浠诲姟澶辫触: " + e.getMessage());
    }
  }

  /** 鑾峰彇杈撳叆浠诲姟姒傝缁熻 */
  @GetMapping("/overview")
  @PreAuthorize("@ss.hasPermi('databridge:input:overview')")
  public AjaxResult<Object> getInputOverview() {
    try {
      // TODO: 瀹炵幇杈撳叆浠诲姟姒傝缁熻
      // 鍖呮嫭锛氭€讳换鍔℃暟銆佽繍琛屼腑浠诲姟鏁般€佷粖鏃ュ鐞嗘秷鎭暟銆佹垚鍔熺巼绛?
      Map<String, Object> overview = new HashMap<>();
      overview.put("totalTasks", 0);
      overview.put("runningTasks", 0);
      overview.put("todayMessages", 0);
      overview.put("successRate", 0.0);

      return AjaxResult.success(overview);
    } catch (Exception e) {
      log.error("鏌ヨ杈撳叆浠诲姟姒傝澶辫触: {}", e.getMessage(), e);
      return AjaxResult.error("鏌ヨ杈撳叆浠诲姟姒傝澶辫触: " + e.getMessage(), (Object) null);
    }
  }
}

