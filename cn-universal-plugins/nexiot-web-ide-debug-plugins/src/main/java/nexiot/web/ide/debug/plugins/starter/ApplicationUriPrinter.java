package liexiot.web.ide.debug.plugins.starter;

import liexiot.web.ide.debug.plugins.core.config.MagicAPIProperties;
import liexiot.web.ide.debug.plugins.utils.PathUtils;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 杈撳嚭鏈嶅姟璁块棶鍦板潃
 *
 * @author 鍐扮偣
 * @date 2021-6-3 12:08:59
 * @since 1.2.1
 */
@Component
@ConditionalOnProperty(name = "liexiot.ide.debug.show-url", havingValue = "true", matchIfMissing = true)
@Order
@Slf4j
public class ApplicationUriPrinter implements CommandLineRunner {

  @Value("${server.port:8080}")
  private int port;

  @Value("${server.servlet.context-path:}")
  private String contextPath;

  @Autowired private MagicAPIProperties properties;

  @Override
  public void run(String... args) throws Exception {
    log.info(
        "********************************************褰撳墠鏈嶅姟鐩稿叧鍦板潃********************************************");
    String ip = "IP";
    try {
      ip = InetAddress.getLocalHost().getHostAddress();
    } catch (UnknownHostException e) {
      System.out.println("褰撳墠鏈嶅姟鍦板潃鑾峰彇澶辫触");
    }
    String magicWebPath = properties.getWeb();
    String schema = "http://";
    String localUrl =
        schema
            + PathUtils.replaceSlash(
                String.format(
                    "localhost:%s/%s/%s/",
                    port, contextPath, Objects.toString(properties.getPrefix(), "")));
    String externUrl =
        schema
            + PathUtils.replaceSlash(
                String.format(
                    "%s:%s/%s/%s/",
                    ip, port, contextPath, Objects.toString(properties.getPrefix(), "")));
    log.info(
        "鏈嶅姟鍚姩鎴愬姛锛宯exiot.ide.debug宸插唴缃惎鍔? Access URLs:" + "\n\t鎺ュ彛鏈湴鍦板潃: \t\t%s" + "\n\t鎺ュ彛澶栭儴鍦板潃: \t\t%s\n",
        localUrl, externUrl);
    if (!StringUtils.isEmpty(magicWebPath)) {
      String webPath =
          schema
              + PathUtils.replaceSlash(
                  String.format("%s:%s/%s/%s/index.html", ip, port, contextPath, magicWebPath));
      log.info("\t鍗忚璋冭瘯鍣ㄥ湴鍧€: \t\t" + webPath);
    }
    log.info("\t鍙€氳繃閰嶇疆鍏抽棴杈撳嚭: \tliexiot.ide.debug.show-url=false");
    log.info(
        "********************************************褰撳墠鏈嶅姟鐩稿叧鍦板潃********************************************");
  }
}

