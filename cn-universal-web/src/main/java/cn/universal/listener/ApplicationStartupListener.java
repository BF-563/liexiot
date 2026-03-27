package cn.universal.listener;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/** 搴旂敤鍚姩瀹屾垚鐩戝惉鍣?鍦ㄥ簲鐢ㄥ畬鍏ㄥ惎鍔ㄥ悗锛堝寘鎷墍鏈塀ean鍒濆鍖栧畬鎴愶級鎵ц */
@Slf4j
@Component
public class ApplicationStartupListener implements ApplicationListener<ApplicationReadyEvent> {

  private static final long startTime = System.currentTimeMillis();
  private final Environment environment;

  public ApplicationStartupListener(Environment environment) {
    this.environment = environment;
  }

  @Override
  public void onApplicationEvent(ApplicationReadyEvent event) {
    long endTime = System.currentTimeMillis();
    long duration = endTime - startTime;

    // 璁＄畻鍚姩鑰楁椂
    String durationText = formatDuration(duration);

    // 鎵撳嵃鍚姩鎴愬姛淇℃伅
    printStartupSuccess(duration, durationText);
  }

  /** 鏍煎紡鍖栬€楁椂鏄剧ず */
  private String formatDuration(long duration) {
    if (duration < 1000) {
      return duration + " ms";
    } else if (duration < 60000) {
      return String.format("%.1f s", duration / 1000.0);
    } else {
      long minutes = duration / 60000;
      long seconds = (duration % 60000) / 1000;
      return String.format("%d鍒?d绉?, minutes, seconds);
    }
  }

  /** 鑾峰彇搴旂敤绔彛淇℃伅 */
  private String getPortInfo() {
    String serverPort = environment.getProperty("server.port", "8080");
    String contextPath = environment.getProperty("server.servlet.context-path", "");

    // 鑾峰彇鏈湴鍦板潃
    String localAddress = "http://localhost:" + serverPort;
    String contextUrl = localAddress + contextPath;

    return String.format("馃寪 璁块棶鍦板潃: %s", contextUrl);
  }

  /** 鎵撳嵃鍚姩鎴愬姛淇℃伅 */
  private void printStartupSuccess(long duration, String durationText) {
    String separator = "=".repeat(80);
    String successMessage = String.format("LiexIoT Run Success (鑰楁椂: %s)", durationText);
    String portInfo = getPortInfo();

    // 鏃ュ織杈撳嚭
    log.info(separator);
    log.info("馃帀 " + successMessage);
    log.info("馃殌 搴旂敤宸插畬鍏ㄥ惎鍔紝鎵€鏈夋湇鍔″氨缁?);
    log.info("馃搳 鍚姩鑰楁椂: {} ms", duration);
    log.info(portInfo);
    log.info(separator);

    // 鎺у埗鍙拌緭鍑?    System.out.println();
    System.out.println(separator);
    System.out.println("馃帀 " + successMessage);
    System.out.println("馃殌 搴旂敤宸插畬鍏ㄥ惎鍔紝鎵€鏈夋湇鍔″氨缁?);
    System.out.println("馃搳 鍚姩鑰楁椂: " + duration + " ms");
    System.out.println(portInfo);
    System.out.println(separator);
    System.out.println();
  }
}

