package cn.universal.dm.device.service;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Linux绯荤粺鐩戞帶鏈嶅姟 鑾峰彇CPU銆佸唴瀛樸€佺鐩樸€佺綉缁滄祦閲忔暟鎹? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
@Slf4j
@Service
public class SystemMonitorService {

  // 绯荤粺鐩戞帶鏁版嵁缂撳瓨
  private final AtomicReference<Map<String, Object>> systemMetrics =
      new AtomicReference<>(new HashMap<>());

  // 涓婃CPU鏃堕棿
  private long lastCpuTime = 0;
  private long lastCpuIdleTime = 0;

  /** 瀹氭椂鏇存柊绯荤粺鐩戞帶鏁版嵁锛堟瘡5绉掓墽琛屼竴娆★級 */
  //  @Scheduled(fixedRate = 5000)
  public void updateSystemMetrics() {
    try {
      Map<String, Object> metrics = new HashMap<>();

      // 鑾峰彇CPU浣跨敤鐜?      double cpuUsage = getCpuUsage();
      metrics.put("cpuUsage", cpuUsage);

      // 鑾峰彇鍐呭瓨浣跨敤鐜?      double memoryUsage = getMemoryUsage();
      metrics.put("memoryUsage", memoryUsage);

      // 鑾峰彇纾佺洏浣跨敤鐜?      double diskUsage = getDiskUsage();
      metrics.put("diskUsage", diskUsage);

      // 鑾峰彇缃戠粶娴侀噺
      Map<String, Object> networkTraffic = getNetworkTraffic();
      metrics.put("networkTraffic", networkTraffic);

      // 鑾峰彇绯荤粺璐熻浇
      Map<String, Object> systemLoad = getSystemLoad();
      metrics.put("systemLoad", systemLoad);

      // 鏇存柊鏃堕棿鎴?      metrics.put("timestamp", System.currentTimeMillis());

      // 鏇存柊缂撳瓨
      systemMetrics.set(metrics);

      log.debug("[绯荤粺鐩戞帶] 绯荤粺鎸囨爣宸叉洿鏂? CPU={}%, Memory={}%, Disk={}%", cpuUsage, memoryUsage, diskUsage);

    } catch (Exception e) {
      log.error("[绯荤粺鐩戞帶] 鏇存柊绯荤粺鎸囨爣澶辫触", e);
    }
  }

  /** 鑾峰彇CPU浣跨敤鐜?*/
  private double getCpuUsage() {
    try {
      // 璇诲彇/proc/stat鏂囦欢鑾峰彇CPU淇℃伅
      BufferedReader reader =
          new BufferedReader(
              new InputStreamReader(
                  new ProcessBuilder("cat", "/proc/stat").start().getInputStream()));

      String line = reader.readLine();
      if (line != null && line.startsWith("cpu ")) {
        String[] parts = line.split("\\s+");

        if (parts.length >= 8) {
          try {
            long user = Long.parseLong(parts[1]);
            long nice = Long.parseLong(parts[2]);
            long system = Long.parseLong(parts[3]);
            long idle = Long.parseLong(parts[4]);
            long iowait = Long.parseLong(parts[5]);
            long irq = Long.parseLong(parts[6]);
            long softirq = Long.parseLong(parts[7]);

            long totalCpuTime = user + nice + system + idle + iowait + irq + softirq;
            long totalCpuIdleTime = idle + iowait;

            if (lastCpuTime > 0) {
              long totalDiff = totalCpuTime - lastCpuTime;
              long idleDiff = totalCpuIdleTime - lastCpuIdleTime;

              if (totalDiff > 0) {
                double cpuUsage = 100.0 * (1.0 - (double) idleDiff / totalDiff);
                lastCpuTime = totalCpuTime;
                lastCpuIdleTime = totalCpuIdleTime;
                return Math.min(100.0, Math.max(0.0, cpuUsage));
              }
            } else {
              lastCpuTime = totalCpuTime;
              lastCpuIdleTime = totalCpuIdleTime;
            }
          } catch (NumberFormatException e) {
            log.error("[绯荤粺鐩戞帶] 瑙ｆ瀽CPU鏁版嵁澶辫触: {}", line, e);
          }
        }
      }
      reader.close();
    } catch (Exception e) {
      log.error("[绯荤粺鐩戞帶] 鑾峰彇CPU浣跨敤鐜囧け璐?, e);
    }
    return 0.0;
  }

  /** 鑾峰彇鍐呭瓨浣跨敤鐜?*/
  private double getMemoryUsage() {
    try {
      // 璇诲彇/proc/meminfo鏂囦欢鑾峰彇鍐呭瓨淇℃伅
      BufferedReader reader =
          new BufferedReader(
              new InputStreamReader(
                  new ProcessBuilder("cat", "/proc/meminfo").start().getInputStream()));

      long totalMemory = 0;
      long availableMemory = 0;

      String line;
      while ((line = reader.readLine()) != null) {
        try {
          if (line.startsWith("MemTotal:")) {
            // 瑙ｆ瀽鏍煎紡: "MemTotal:        8131912 kB"
            String[] parts = line.split("\\s+");
            if (parts.length >= 3) {
              totalMemory = Long.parseLong(parts[1]);
              log.debug("[绯荤粺鐩戞帶] 鎬诲唴瀛? {} kB", totalMemory);
            }
          } else if (line.startsWith("MemAvailable:")) {
            // 瑙ｆ瀽鏍煎紡: "MemAvailable:    4029336 kB"
            String[] parts = line.split("\\s+");
            if (parts.length >= 3) {
              availableMemory = Long.parseLong(parts[1]);
              log.debug("[绯荤粺鐩戞帶] 鍙敤鍐呭瓨: {} kB", availableMemory);
              break;
            }
          }
        } catch (NumberFormatException e) {
          log.debug("[绯荤粺鐩戞帶] 璺宠繃鏃犳硶瑙ｆ瀽鐨勫唴瀛樹俊鎭: {}", line);
        }
      }
      reader.close();

      if (totalMemory > 0) {
        double usage = 100.0 * (1.0 - (double) availableMemory / totalMemory);
        log.debug(
            "[绯荤粺鐩戞帶] 鍐呭瓨浣跨敤鐜囪绠? 鎬诲唴瀛?{} kB, 鍙敤鍐呭瓨={} kB, 浣跨敤鐜?{}%", totalMemory, availableMemory, usage);
        return Math.min(100.0, Math.max(0.0, usage));
      }
    } catch (Exception e) {
      log.error("[绯荤粺鐩戞帶] 鑾峰彇鍐呭瓨浣跨敤鐜囧け璐?, e);
    }
    return 0.0;
  }

  /** 鑾峰彇纾佺洏浣跨敤鐜?*/
  private double getDiskUsage() {
    try {
      // 浣跨敤df鍛戒护鑾峰彇纾佺洏浣跨敤鎯呭喌
      Process process = new ProcessBuilder("df", "/").start();
      BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));

      // 璺宠繃鏍囬琛?      reader.readLine();

      String line = reader.readLine();
      if (line != null) {
        String[] parts = line.split("\\s+");
        if (parts.length >= 5) {
          try {
            String usageStr = parts[4].replace("%", "");
            return Double.parseDouble(usageStr);
          } catch (NumberFormatException e) {
            log.error("[绯荤粺鐩戞帶] 瑙ｆ瀽纾佺洏浣跨敤鐜囧け璐? {}", parts[4], e);
          }
        }
      }
      reader.close();
    } catch (Exception e) {
      log.error("[绯荤粺鐩戞帶] 鑾峰彇纾佺洏浣跨敤鐜囧け璐?, e);
    }
    return 0.0;
  }

  /** 鑾峰彇缃戠粶娴侀噺 */
  private Map<String, Object> getNetworkTraffic() {
    Map<String, Object> networkData = new HashMap<>();

    try {
      // 璇诲彇/proc/net/dev鏂囦欢鑾峰彇缃戠粶缁熻
      BufferedReader reader =
          new BufferedReader(
              new InputStreamReader(
                  new ProcessBuilder("cat", "/proc/net/dev").start().getInputStream()));

      String line;
      long totalRxBytes = 0;
      long totalTxBytes = 0;

      while ((line = reader.readLine()) != null) {
        // 璺宠繃鏍囬琛?        if (line.contains("Inter-|") || line.trim().isEmpty()) {
          continue;
        }

        // 瑙ｆ瀽缃戠粶鎺ュ彛琛?        if (line.contains(":")) {
          String[] parts = line.split("\\s+");
          if (parts.length >= 10) {
            try {
              // 鑾峰彇鎺ュ彛鍚嶇О锛堝幓鎺夊啋鍙凤級
              String interfaceName = parts[0].replace(":", "");

              // 璺宠繃lo鎺ュ彛锛堟湰鍦板洖鐜級鍜岃櫄鎷熸帴鍙?              if (!interfaceName.equals("lo")
                  && !interfaceName.startsWith("docker")
                  && !interfaceName.startsWith("veth")
                  && !interfaceName.startsWith("br-")) {

                // 瑙ｆ瀽鎺ユ敹瀛楄妭鏁帮紙绗?涓暟瀛楋級
                long rxBytes = Long.parseLong(parts[1]);
                // 瑙ｆ瀽鍙戦€佸瓧鑺傛暟锛堢10涓暟瀛楋級
                long txBytes = Long.parseLong(parts[9]);

                totalRxBytes += rxBytes;
                totalTxBytes += txBytes;

                log.debug(
                    "[绯荤粺鐩戞帶] 缃戠粶鎺ュ彛: {}, 鎺ユ敹: {} bytes, 鍙戦€? {} bytes", interfaceName, rxBytes, txBytes);
              }
            } catch (NumberFormatException e) {
              // 璺宠繃鏃犳硶瑙ｆ瀽鐨勮
              log.debug("[绯荤粺鐩戞帶] 璺宠繃鏃犳硶瑙ｆ瀽鐨勭綉缁滄帴鍙ｈ: {}", line);
            }
          }
        }
      }
      reader.close();

      // 杞崲涓篗B/s锛堣繖閲岀畝鍖栧鐞嗭紝瀹為檯搴旇璁＄畻閫熺巼锛?      double rxMBps = totalRxBytes / (1024.0 * 1024.0);
      double txMBps = totalTxBytes / (1024.0 * 1024.0);

      networkData.put("rxMBps", rxMBps);
      networkData.put("txMBps", txMBps);
      networkData.put("totalRxBytes", totalRxBytes);
      networkData.put("totalTxBytes", totalTxBytes);

      log.debug("[绯荤粺鐩戞帶] 缃戠粶娴侀噺缁熻: 鎺ユ敹 {} MB, 鍙戦€?{} MB", rxMBps, txMBps);

      // 濡傛灉娌℃湁妫€娴嬪埌缃戠粶娴侀噺锛岃褰曡皟璇曚俊鎭?      if (totalRxBytes == 0 && totalTxBytes == 0) {
        log.debug("[绯荤粺鐩戞帶] 鏈娴嬪埌缃戠粶娴侀噺锛屽彲鑳介渶瑕佹鏌ョ綉缁滄帴鍙ｉ厤缃?);
      }

    } catch (Exception e) {
      log.error("[绯荤粺鐩戞帶] 鑾峰彇缃戠粶娴侀噺澶辫触", e);
      // 杩斿洖榛樿鍊?      networkData.put("rxMBps", 0.0);
      networkData.put("txMBps", 0.0);
      networkData.put("totalRxBytes", 0L);
      networkData.put("totalTxBytes", 0L);
    }

    return networkData;
  }

  /** 鑾峰彇绯荤粺璐熻浇 */
  private Map<String, Object> getSystemLoad() {
    Map<String, Object> loadData = new HashMap<>();

    try {
      // 璇诲彇/proc/loadavg鏂囦欢鑾峰彇绯荤粺璐熻浇
      BufferedReader reader =
          new BufferedReader(
              new InputStreamReader(
                  new ProcessBuilder("cat", "/proc/loadavg").start().getInputStream()));

      String line = reader.readLine();
      if (line != null) {
        String[] parts = line.split("\\s+");
        if (parts.length >= 3) {
          try {
            loadData.put("load1min", Double.parseDouble(parts[0]));
            loadData.put("load5min", Double.parseDouble(parts[1]));
            loadData.put("load15min", Double.parseDouble(parts[2]));
          } catch (NumberFormatException e) {
            log.error("[绯荤粺鐩戞帶] 瑙ｆ瀽绯荤粺璐熻浇澶辫触: {}", line, e);
          }
        }
      }
      reader.close();

    } catch (Exception e) {
      log.error("[绯荤粺鐩戞帶] 鑾峰彇绯荤粺璐熻浇澶辫触", e);
    }

    return loadData;
  }

  /** 鑾峰彇绯荤粺鐩戞帶鏁版嵁 */
  public Map<String, Object> getSystemMetrics() {
    return systemMetrics.get();
  }

  /** 鑾峰彇CPU浣跨敤鐜?*/
  public double getCpuUsageRate() {
    Map<String, Object> metrics = systemMetrics.get();
    return (Double) metrics.getOrDefault("cpuUsage", 0.0);
  }

  /** 鑾峰彇鍐呭瓨浣跨敤鐜?*/
  public double getMemoryUsageRate() {
    Map<String, Object> metrics = systemMetrics.get();
    return (Double) metrics.getOrDefault("memoryUsage", 0.0);
  }

  /** 鑾峰彇纾佺洏浣跨敤鐜?*/
  public double getDiskUsageRate() {
    Map<String, Object> metrics = systemMetrics.get();
    return (Double) metrics.getOrDefault("diskUsage", 0.0);
  }

  /** 鑾峰彇缃戠粶娴侀噺锛圡B/s锛?*/
  public double getNetworkTrafficMBps() {
    Map<String, Object> metrics = systemMetrics.get();
    Map<String, Object> networkData =
        (Map<String, Object>) metrics.getOrDefault("networkTraffic", new HashMap<>());
    return (Double) networkData.getOrDefault("rxMBps", 0.0);
  }

  /** 妫€鏌ユ槸鍚︿负Linux绯荤粺 */
  public boolean isLinuxSystem() {
    String os = System.getProperty("os.name").toLowerCase();
    return os.contains("linux");
  }

  /** 鑾峰彇绯荤粺淇℃伅 */
  public Map<String, Object> getSystemInfo() {
    Map<String, Object> systemInfo = new HashMap<>();

    try {
      systemInfo.put("osName", System.getProperty("os.name"));
      systemInfo.put("osVersion", System.getProperty("os.version"));
      systemInfo.put("osArch", System.getProperty("os.arch"));
      systemInfo.put("javaVersion", System.getProperty("java.version"));
      systemInfo.put("javaVendor", System.getProperty("java.vendor"));
      systemInfo.put("userHome", System.getProperty("user.home"));
      systemInfo.put("userDir", System.getProperty("user.dir"));

      // 鑾峰彇澶勭悊鍣ㄤ俊鎭?      int processors = Runtime.getRuntime().availableProcessors();
      systemInfo.put("processors", processors);

      // 鑾峰彇JVM鍐呭瓨淇℃伅
      Runtime runtime = Runtime.getRuntime();
      long totalMemory = runtime.totalMemory();
      long freeMemory = runtime.freeMemory();
      long usedMemory = totalMemory - freeMemory;

      systemInfo.put("jvmTotalMemory", totalMemory);
      systemInfo.put("jvmFreeMemory", freeMemory);
      systemInfo.put("jvmUsedMemory", usedMemory);
      systemInfo.put(
          "jvmMemoryUsage", totalMemory > 0 ? (double) usedMemory / totalMemory * 100 : 0.0);

      // 娣诲姞璋冭瘯淇℃伅
      systemInfo.put("isLinuxSystem", isLinuxSystem());

    } catch (Exception e) {
      log.error("[绯荤粺鐩戞帶] 鑾峰彇绯荤粺淇℃伅澶辫触", e);
    }

    return systemInfo;
  }

  /** 鑾峰彇璋冭瘯淇℃伅 */
  public Map<String, Object> getDebugInfo() {
    Map<String, Object> debugInfo = new HashMap<>();

    try {
      // 妫€鏌ュ叧閿枃浠舵槸鍚﹀瓨鍦?      debugInfo.put("procStatExists", new File("/proc/stat").exists());
      debugInfo.put("procMeminfoExists", new File("/proc/meminfo").exists());
      debugInfo.put("procNetDevExists", new File("/proc/net/dev").exists());
      debugInfo.put("procLoadavgExists", new File("/proc/loadavg").exists());

      // 鑾峰彇缃戠粶鎺ュ彛淇℃伅
      try {
        Process process = new ProcessBuilder("ip", "link", "show").start();
        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        List<String> interfaces = new ArrayList<>();
        String line;
        while ((line = reader.readLine()) != null) {
          if (line.contains(":") && !line.contains("lo:")) {
            interfaces.add(line.trim());
          }
        }
        reader.close();
        debugInfo.put("networkInterfaces", interfaces);
      } catch (Exception e) {
        debugInfo.put("networkInterfacesError", e.getMessage());
      }

    } catch (Exception e) {
      log.error("[绯荤粺鐩戞帶] 鑾峰彇璋冭瘯淇℃伅澶辫触", e);
    }

    return debugInfo;
  }
}

