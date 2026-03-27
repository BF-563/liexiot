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

package cn.universal.http.protocol.config;

import cn.universal.core.protocol.ProtocolModuleRuntimeRegistry;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * HTTP 鍗忚妯″潡鑷姩閰嶇疆绫? *
 * <p>褰?http.protocol.enabled=true 鏃讹紝鑷姩鎵弿鍖呭苟鍒涘缓鎵€鏈塇TTP鐩稿叧鐨凚ean
 *
 * <p>閫氳繃 META-INF/spring.factories 瀹炵幇 Spring Boot 鑷姩閰嶇疆
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/2
 */
@Configuration
@ConditionalOnProperty(name = "http.protocol.enabled", havingValue = "true", matchIfMissing = true)
@ComponentScan(basePackages = "cn.universal.http.protocol")
@EnableConfigurationProperties(HttpProperties.class)
@Slf4j
public class HttpAutoConfiguration {

  @Autowired(required = false)
  private HttpModuleInfo moduleInfo;

  public HttpAutoConfiguration() {
    log.info("[HTTP鍗忚] HTTP鍗忚妯″潡鑷姩閰嶇疆宸插惎鐢?);
  }

  @PostConstruct
  public void registerProtocol() {
    if (moduleInfo != null) {
      ProtocolModuleRuntimeRegistry.registerProtocol(moduleInfo);
      log.info("[HTTP鑷姩閰嶇疆] 鍗忚妯″潡宸叉敞鍐屽埌杩愯鏃舵敞鍐岃〃");
    }
  }

  @PreDestroy
  public void unregisterProtocol() {
    if (moduleInfo != null) {
      ProtocolModuleRuntimeRegistry.unregisterProtocol(moduleInfo.getCode());
      log.info("[HTTP鑷姩閰嶇疆] 鍗忚妯″潡宸蹭粠杩愯鏃舵敞鍐岃〃娉ㄩ攢");
    }
  }
}

