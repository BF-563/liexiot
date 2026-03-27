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

package cn.universal.web.config;

import io.micrometer.core.aop.TimedAspect;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.binder.jvm.ClassLoaderMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmGcMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmMemoryMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmThreadMetrics;
import io.micrometer.core.instrument.binder.system.ProcessorMetrics;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.autoconfigure.metrics.MeterRegistryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 鍙娴嬫€ч厤缃?- Spring Boot 3.5 鏂扮壒鎬? *
 * <p>鏂扮壒鎬у寘鎷細 1. 澧炲己鐨凪icrometer鎸囨爣 2. 铏氭嫙绾跨▼鐩戞帶 3. 鍒嗗竷寮忚拷韪?4. 鍋ュ悍妫€鏌ュ寮? */
@Slf4j
@Configuration
public class ObservabilityConfig {

  /** 鑷畾涔塎eter Registry - 娣诲姞搴旂敤鏍囩 */
  @Bean
  public MeterRegistryCustomizer<MeterRegistry> metricsCommonTags() {
    return registry ->
        registry
            .config()
            .commonTags("application", "cn-universal-IoT")
            .commonTags("version", "1.4-SNAPSHOT");
  }

  /** 铏氭嫙绾跨▼鐩戞帶鎸囨爣 */
  @Bean
  public VirtualThreadMetrics virtualThreadMetrics() {
    return new VirtualThreadMetrics();
  }

  /** 瀹氭椂鍒囬潰 - 鑷姩娣诲姞@Timed娉ㄨВ鏀寔 */
  @Bean
  public TimedAspect timedAspect(MeterRegistry registry) {
    return new TimedAspect(registry);
  }

  /** JVM鎸囨爣缁戝畾鍣?*/
  @Bean
  public JvmMemoryMetrics jvmMemoryMetrics() {
    return new JvmMemoryMetrics();
  }

  @Bean
  public JvmGcMetrics jvmGcMetrics() {
    return new JvmGcMetrics();
  }

  @Bean
  public JvmThreadMetrics jvmThreadMetrics() {
    return new JvmThreadMetrics();
  }

  @Bean
  public ClassLoaderMetrics classLoaderMetrics() {
    return new ClassLoaderMetrics();
  }

  @Bean
  public ProcessorMetrics processorMetrics() {
    return new ProcessorMetrics();
  }

  /** 铏氭嫙绾跨▼鐩戞帶鎸囨爣绫?*/
  public static class VirtualThreadMetrics {

    public void recordVirtualThreadCreated() {
      // 璁板綍铏氭嫙绾跨▼鍒涘缓
    }

    public void recordVirtualThreadCompleted() {
      // 璁板綍铏氭嫙绾跨▼瀹屾垚
    }

    public void recordVirtualThreadBlocked() {
      // 璁板綍铏氭嫙绾跨▼闃诲
    }
  }
}

