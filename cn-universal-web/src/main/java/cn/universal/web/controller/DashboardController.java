package cn.universal.web.controller;

import cn.universal.dm.device.service.DashboardService;
import cn.universal.dm.device.service.DashboardStatisticsTask;
import cn.universal.security.BaseController;
import cn.universal.security.utils.SecurityUtils;
import java.time.LocalDate;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 浠〃鐩樻帶鍒跺櫒 鏍规嵁浠〃鐩樼晫闈㈠姛鑳借璁℃帴鍙? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
@Slf4j
@RestController
@RequestMapping("/dashboard")
public class DashboardController extends BaseController {

  @Autowired private DashboardService dashboardService;

  @Autowired private DashboardStatisticsTask dashboardStatisticsTask;

  /**
   * 鑾峰彇浠〃鐩橀椤垫暟鎹?鍖呭惈锛氳澶囨€绘暟銆佸湪绾胯澶囥€佷粖鏃ユ秷鎭€佹垚鍔熺巼绛夋瑙堟暟鎹?瀵瑰簲鍥剧墖涓殑4涓《閮ㄦ瑙堝崱鐗?   *
   * @return 浠〃鐩橀椤垫暟鎹?   */
  @GetMapping("/overview")
  public Map<String, Object> getDashboardOverview() {
    log.info("[浠〃鐩榏 鑾峰彇棣栭〉姒傝鏁版嵁");

    // 鑾峰彇褰撳墠鐢ㄦ埛淇℃伅
    String unionId = SecurityUtils.getUnionId();
    boolean isAdmin = isAdmin();

    return dashboardService.getTodayOverviewWithUserFilter(unionId, isAdmin);
  }

  /**
   * 鑾峰彇璁惧娑堟伅鍒嗙被鍥捐〃鏁版嵁 瀵瑰簲鍥剧墖涓殑"璁惧娑堟伅鍒嗙被"鍥捐〃 鏀寔锛氫粖鏃ャ€佹湰鍛ㄣ€佹湰鏈堟椂闂磋寖鍥?   *
   * @param timeRange 鏃堕棿鑼冨洿锛歵oday(浠婃棩)銆亀eek(鏈懆)銆乵onth(鏈湀)
   * @return 璁惧娑堟伅鍒嗙被鍥捐〃鏁版嵁
   */
  @GetMapping("/message-classification")
  public Map<String, Object> getMessageClassification(
      @RequestParam(value = "timeRange", defaultValue = "today") String timeRange) {

    log.info("[浠〃鐩榏 鑾峰彇璁惧娑堟伅鍒嗙被鏁版嵁锛屾椂闂磋寖鍥? {}", timeRange);
    LocalDate date = LocalDate.now();

    // 娑堟伅缁熻榛樿杩斿洖绠＄悊鍛樻暟鎹?    return dashboardService.getChartData(date, "message_classification", timeRange);
  }

  /**
   * 鑾峰彇绯荤粺鎬ц兘鐩戞帶鏁版嵁 瀵瑰簲鍥剧墖涓殑"绯荤粺鎬ц兘鐩戞帶"閮ㄥ垎 鍖呭惈锛欳PU浣跨敤鐜囥€佸唴瀛樹娇鐢ㄧ巼銆佺鐩樹娇鐢ㄧ巼銆佺綉缁滄祦閲?鏀寔锛?绉掋€?0绉掋€?0绉掑埛鏂伴棿闅?   *
   * @param refreshInterval 鍒锋柊闂撮殧锛?銆?0銆?0锛堢锛?   * @return 绯荤粺鎬ц兘鐩戞帶鏁版嵁
   */
  @GetMapping("/system-monitor")
  public Map<String, Object> getSystemMonitor(
      @RequestParam(value = "refreshInterval", defaultValue = "5") Integer refreshInterval) {

    log.info("[浠〃鐩榏 鑾峰彇绯荤粺鎬ц兘鐩戞帶鏁版嵁锛屽埛鏂伴棿闅? {}绉?, refreshInterval);
    return dashboardService.getSystemMonitorData();
  }

  /**
   * 鑾峰彇瀹炴椂缁熻鏁版嵁 鐢ㄤ簬瀹炴椂鏇存柊浠〃鐩樻暟鎹?   *
   * @return 瀹炴椂缁熻鏁版嵁
   */
  @GetMapping("/realtime")
  public Map<String, Object> getRealtimeData() {
    log.info("[浠〃鐩榏 鑾峰彇瀹炴椂鏁版嵁");

    // 鑾峰彇褰撳墠鐢ㄦ埛淇℃伅
    String unionId = SecurityUtils.getUnionId();
    boolean isAdmin = isAdmin();

    return dashboardService.getTodayOverviewWithUserFilter(unionId, isAdmin);
  }

  /**
   * 妫€鏌ョ粺璁℃暟鎹姸鎬?   *
   * @return 缁熻鏁版嵁鐘舵€?   */
  @GetMapping("/statistics-status")
  public Map<String, Object> getStatisticsStatus() {
    log.info("[浠〃鐩榏 鑾峰彇缁熻鏁版嵁鐘舵€?);
    return dashboardService.getStatisticsManagerStatus();
  }

  /**
   * 寮哄埗鍒锋柊缁熻鏁版嵁鍒癛edis
   *
   * @return 鍒锋柊缁撴灉
   */
  @PostMapping("/flush-statistics")
  public Map<String, Object> flushStatistics() {
    log.info("[浠〃鐩榏 寮哄埗鍒锋柊缁熻鏁版嵁鍒癛edis");
    dashboardService.forceFlushStatistics();
    return Map.of("success", true, "message", "缁熻鏁版嵁宸插己鍒跺埛鏂板埌Redis");
  }

  /**
   * 鎵嬪姩鍒锋柊缁熻鏁版嵁
   *
   * @return 鍒锋柊缁撴灉
   */
  @PostMapping("/statistics/refresh")
  public Map<String, Object> refreshStatistics() {
    log.info("[浠〃鐩榏 鎵嬪姩鍒锋柊缁熻鏁版嵁");
    dashboardStatisticsTask.manualRefreshStatistics();
    return Map.of("success", true, "message", "缁熻鏁版嵁鍒锋柊瀹屾垚");
  }

  /**
   * 妫€鏌ョ粺璁℃暟鎹槸鍚﹀瓨鍦?   *
   * @param date 鏃ユ湡锛堝彲閫夛紝榛樿涓轰粖澶╋級
   * @return 妫€鏌ョ粨鏋?   */
  @GetMapping("/statistics/check")
  public Map<String, Object> checkStatistics(@RequestParam(required = false) String date) {
    LocalDate checkDate;
    if (date != null && !date.isEmpty()) {
      checkDate = LocalDate.parse(date);
    } else {
      checkDate = LocalDate.now();
    }

    log.info("[浠〃鐩榏 妫€鏌ョ粺璁℃暟鎹槸鍚﹀瓨鍦紝鏃ユ湡: {}", checkDate);
    boolean exists = dashboardStatisticsTask.checkStatisticsExists(checkDate);
    return Map.of("date", checkDate.toString(), "exists", exists);
  }

  /**
   * 娓呯悊閲嶅鐨勭粺璁℃暟鎹?   *
   * @param date 鏃ユ湡锛堝彲閫夛紝榛樿涓轰粖澶╋級
   * @return 娓呯悊缁撴灉
   */
  @PostMapping("/statistics/cleanup")
  public Map<String, Object> cleanupDuplicateStatistics(
      @RequestParam(required = false) String date) {
    LocalDate cleanupDate;
    if (date != null && !date.isEmpty()) {
      cleanupDate = LocalDate.parse(date);
    } else {
      cleanupDate = LocalDate.now();
    }

    log.info("[浠〃鐩榏 娓呯悊閲嶅缁熻鏁版嵁锛屾棩鏈? {}", cleanupDate);
    dashboardStatisticsTask.cleanupDuplicateStatistics(cleanupDate);
    return Map.of("success", true, "message", "閲嶅缁熻鏁版嵁娓呯悊瀹屾垚", "date", cleanupDate.toString());
  }

  /**
   * 鑾峰彇绯荤粺鐩戞帶璋冭瘯淇℃伅 鐢ㄤ簬鎺掓煡绯荤粺鐩戞帶闂
   *
   * @return 璋冭瘯淇℃伅
   */
  @GetMapping("/system-debug")
  public Map<String, Object> getSystemDebugInfo() {
    log.info("[浠〃鐩榏 鑾峰彇绯荤粺鐩戞帶璋冭瘯淇℃伅");
    return dashboardService.getSystemMonitorService().getDebugInfo();
  }

  /**
   * 鑾峰彇鍥捐〃鏁版嵁 鏀寔澶氱鍥捐〃绫诲瀷
   *
   * @param date 缁熻鏃ユ湡
   * @param type 鍥捐〃绫诲瀷锛歞evice_trend(璁惧瓒嬪娍)銆乵essage_trend(娑堟伅瓒嬪娍)銆?   *     channel_distribution(娓犻亾鍒嗗竷)銆乸erformance_metrics(鎬ц兘鎸囨爣)
   * @param channel 娓犻亾锛堝彲閫夛級
   * @return 鍥捐〃鏁版嵁
   */
  @GetMapping("/chart-data")
  public Map<String, Object> getChartData(
      @RequestParam(value = "date", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd")
          LocalDate date,
      @RequestParam("type") String type,
      @RequestParam(value = "channel", required = false) String channel) {

    if (date == null) {
      date = LocalDate.now();
    }

    log.info("[浠〃鐩榏 鑾峰彇鍥捐〃鏁版嵁锛岀被鍨? {}, 鏃ユ湡: {}, 娓犻亾: {}", type, date, channel);

    // 鏍规嵁鍥捐〃绫诲瀷鍐冲畾鏄惁浣跨敤鐢ㄦ埛鏉冮檺杩囨护
    if ("device_trend".equals(type)) {
      // 璁惧瓒嬪娍鍥句娇鐢ㄧ敤鎴锋潈闄愯繃婊?      String unionId = SecurityUtils.getUnionId();
      boolean isAdmin = isAdmin();
      return dashboardService.getDeviceStatsFromDB(unionId, isAdmin);
    } else {
      // 鍏朵粬鍥捐〃榛樿杩斿洖绠＄悊鍛樻暟鎹?      return dashboardService.getChartData(date, type, channel);
    }
  }
}

