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

package cn.universal.cache.annotation;

import cn.universal.cache.strategy.CacheStrategy;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.annotation.AliasFor;

/**
 * 澶氱骇缂撳瓨娉ㄨВ 鏀寔L1鏈湴缂撳瓨鍜孡2鍒嗗竷寮忕紦瀛樼殑澶氱骇缂撳瓨绛栫暐
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Cacheable
public @interface MultiLevelCacheable {

  /** 缂撳瓨鍚嶇О */
  @AliasFor(annotation = Cacheable.class, attribute = "cacheNames")
  String[] cacheNames() default {};

  /** 缂撳瓨閿?*/
  @AliasFor(annotation = Cacheable.class, attribute = "key")
  String key() default "";

  /** 閿敓鎴愬櫒 */
  @AliasFor(annotation = Cacheable.class, attribute = "keyGenerator")
  String keyGenerator() default "";

  /** 缂撳瓨绠＄悊鍣?*/
  @AliasFor(annotation = Cacheable.class, attribute = "cacheManager")
  String cacheManager() default "multiLevelCacheManager";

  /** 鏉′欢琛ㄨ揪寮?*/
  @AliasFor(annotation = Cacheable.class, attribute = "condition")
  String condition() default "";

  /** 鎺掗櫎鏉′欢 */
  @AliasFor(annotation = Cacheable.class, attribute = "unless")
  String unless() default "";

  /** L1缂撳瓨杩囨湡鏃堕棿锛堢锛?*/
  long l1Expire() default 300;

  /** L2缂撳瓨杩囨湡鏃堕棿锛堢锛?*/
  long l2Expire() default 3600;

  /** 鏄惁鍚敤澶氱骇缂撳瓨 */
  boolean multiLevel() default true;

  /** 缂撳瓨绛栫暐 */
  CacheStrategy strategy() default CacheStrategy.WRITE_THROUGH;
}

