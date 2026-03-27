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

package cn.universal;

import cn.universal.cache.config.MultiLevelCacheProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * platform Universal 骞冲彴涓诲簲鐢ㄥ惎鍔ㄧ被
 *
 * <p>杩欐槸鏁翠釜IoT骞冲彴鐨勪富鍏ュ彛锛岄泦鎴愪簡浠ヤ笅鏍稿績鍔熻兘锛?- Spring Boot 鑷姩閰嶇疆 - 寮傛浠诲姟澶勭悊 - AOP 鍒囬潰缂栫▼鏀寔 - 缂撳瓨鍔熻兘 - 瀹氭椂浠诲姟璋冨害
 *
 * <p>璇ュ簲鐢ㄩ噰鐢ㄥ井鏈嶅姟鏋舵瀯锛屾暣鍚堜簡璁惧绠＄悊銆佽璇佹巿鏉冦€佹秷鎭槦鍒椼€?鏂囦欢瀛樺偍绛夋牳蹇冩ā鍧楋紝涓篒oT璁惧鎻愪緵缁熶竴鐨勭鐞嗗钩鍙般€? *
 * @version 1.4-SNAPSHOT @Author gitee.com/LiexIoT
 * @since 2025/1/1
 */
@Slf4j
@SpringBootApplication
@EnableAsync(proxyTargetClass = true)
@EnableAspectJAutoProxy(proxyTargetClass = true, exposeProxy = true)
@EnableCaching
@EnableScheduling
@EnableConfigurationProperties({MultiLevelCacheProperties.class})
public class CnUniversalIoTApplication {

  /**
   * 搴旂敤绋嬪簭涓诲叆鍙ｆ柟娉?   *
   * <p>鍚姩Spring Boot搴旂敤锛屽垵濮嬪寲鎵€鏈夐厤缃殑缁勪欢鍜屾湇鍔?鍖呮嫭锛歐eb鏈嶅姟鍣ㄣ€佹暟鎹簱杩炴帴銆佺紦瀛樸€佹秷鎭槦鍒楃瓑
   *
   * @param args 鍛戒护琛屽弬鏁?   */
  public static void main(String[] args) {
    log.info("Universal-IoT  骞冲彴姝ｅ湪鍚姩...");
    SpringApplication.run(CnUniversalIoTApplication.class, args);
  }
}

