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

package cn.universal.cache.config;

import cn.universal.cache.strategy.CacheStrategy;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 澶氱骇缂撳瓨閰嶇疆灞炴€? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Data
@ConfigurationProperties(prefix = "cache.multi-level")
public class MultiLevelCacheProperties {

  /** 澶氱骇缂撳瓨鎬诲紑鍏?true: 鍚敤澶氱骇缂撳瓨锛圠1 + L2锛?false: 绂佺敤澶氱骇缂撳瓨锛屼娇鐢ㄩ粯璁ょ殑 Spring Cache 绛栫暐 */
  private boolean enabled = true;

  /** L1缂撳瓨閰嶇疆锛堟湰鍦扮紦瀛橈級 */
  private L1Config l1 = new L1Config();

  /** L2缂撳瓨閰嶇疆锛堝垎甯冨紡缂撳瓨锛?*/
  private L2Config l2 = new L2Config();

  /** 榛樿閰嶇疆 */
  private DefaultConfig defaults = new DefaultConfig();

  /** L1缂撳瓨閰嶇疆 */
  @Data
  public static class L1Config {

    /** 鍐欏叆鍚庤繃鏈熸椂闂达紙绉掞級 */
    private long expireAfterWrite = 300;

    /** 璁块棶鍚庤繃鏈熸椂闂达紙绉掞級 */
    private long expireAfterAccess = 300;

    /** 鍒濆瀹归噺 */
    private int initialCapacity = 100;

    /** 鏈€澶у閲?*/
    private int maximumSize = 5000;

    /** 鏄惁鍚敤L1缂撳瓨 */
    private boolean enabled = true;
  }

  /** L2缂撳瓨閰嶇疆 */
  @Data
  public static class L2Config {

    /** 鍐欏叆鍚庤繃鏈熸椂闂达紙绉掞級 */
    private long expireAfterWrite = 3600;

    /** 閿墠缂€ */
    private String keyPrefix = "mlc:";

    /** 鏄惁鍚敤L2缂撳瓨 */
    private boolean enabled = true;
  }

  /** 榛樿閰嶇疆 */
  @Data
  public static class DefaultConfig {

    /** 榛樿缂撳瓨绛栫暐 */
    private CacheStrategy strategy = CacheStrategy.WRITE_THROUGH;

    /** 鏄惁鍚敤澶氱骇缂撳瓨 */
    private boolean enableMultiLevel = true;

    /** 榛樿L1杩囨湡鏃堕棿锛堢锛?*/
    private long defaultL1Expire = 300;

    /** 榛樿L2杩囨湡鏃堕棿锛堢锛?*/
    private long defaultL2Expire = 3600;
  }
}

