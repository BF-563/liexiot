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

package cn.universal.admin.network.config;

import java.util.Map;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * 缃戠粶缁勪欢閰嶇疆
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "network")
public class NetworkConfig {

  /** TCP閰嶇疆妯℃澘 */
  private Map<String, Object> tcpTemplate;

  /** MQTT閰嶇疆妯℃澘 */
  private Map<String, Object> mqttTemplate;

  /** 榛樿閰嶇疆 */
  private DefaultConfig defaults = new DefaultConfig();

  /** 閰嶇疆 RestTemplate Bean */
  @Bean
  public RestTemplate restTemplate() {
    SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
    factory.setConnectTimeout(5000); // 杩炴帴瓒呮椂5绉?    factory.setReadTimeout(10000); // 璇诲彇瓒呮椂10绉?    return new RestTemplate(factory);
  }

  @Data
  public static class DefaultConfig {

    /** 榛樿绔彛 */
    private int defaultPort = 8080;

    /** 榛樿瓒呮椂鏃堕棿 */
    private int defaultTimeout = 30;

    /** 榛樿蹇冭烦闂撮殧 */
    private int defaultKeepAlive = 60;
  }
}

