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

package cn.universal.admin.generator.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

/** 璇诲彇浠ｇ爜鐢熸垚鐩稿叧閰嶇疆 @Author ruoyi */
@Component
@ConfigurationProperties(prefix = "gen")
@PropertySource(value = {"classpath:generator.yml"})
@Profile({"beta"})
public class GenConfig {

  /** 浣滆€?*/
  public static String Author;

  /** 鐢熸垚鍖呰矾寰?*/
  public static String packageName;

  /** 鑷姩鍘婚櫎琛ㄥ墠缂€锛岄粯璁ゆ槸false */
  public static boolean autoRemovePre;

  /** 琛ㄥ墠缂€(绫诲悕涓嶄細鍖呭惈琛ㄥ墠缂€) */
  public static String tablePrefix;

  public static String getAuthor() {
    return Author;
  }

  @Value("${Author}")
  public void setAuthor(String Author) {
    GenConfig.Author = Author;
  }

  public static String getPackageName() {
    return packageName;
  }

  @Value("${packageName}")
  public void setPackageName(String packageName) {
    GenConfig.packageName = packageName;
  }

  public static boolean getAutoRemovePre() {
    return autoRemovePre;
  }

  @Value("${autoRemovePre}")
  public void setAutoRemovePre(boolean autoRemovePre) {
    GenConfig.autoRemovePre = autoRemovePre;
  }

  public static String getTablePrefix() {
    return tablePrefix;
  }

  @Value("${tablePrefix}")
  public void setTablePrefix(String tablePrefix) {
    GenConfig.tablePrefix = tablePrefix;
  }
}

