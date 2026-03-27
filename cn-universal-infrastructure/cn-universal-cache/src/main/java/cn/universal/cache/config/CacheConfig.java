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

import cn.universal.cache.manager.MultiLevelCacheManager;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.interceptor.SimpleCacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.cache.BatchStrategies;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.SerializationException;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * 澶氱骇缂撳瓨閰嶇疆
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j
@Configuration
@EnableConfigurationProperties(MultiLevelCacheProperties.class)
@ConditionalOnProperty(
    prefix = "cache.multi-level",
    name = "enabled",
    havingValue = "true",
    matchIfMissing = true)
public class CacheConfig {

  private final MultiLevelCacheProperties properties;

  public CacheConfig(MultiLevelCacheProperties properties) {
    this.properties = properties;
  }

  /** 鍒涘缓鍏ㄥ眬Jackson閰嶇疆鐨凴edis搴忓垪鍖栧櫒锛屼笌RedisConfig淇濇寔涓€鑷?瑙ｅ喅搴忓垪鍖栭厤缃笉涓€鑷村鑷寸殑绫诲瀷鍐茬獊闂 */
  @Bean
  public GenericJackson2JsonRedisSerializer redisJsonSerializer(ObjectMapper objectMapper) {
    // 浣跨敤鍏ㄥ眬閰嶇疆鐨凮bjectMapper锛岀‘淇濅笌RedisConfig鐨勪竴鑷存€?    ObjectMapper cacheObjectMapper = objectMapper.copy();

    // 鍚敤绫诲瀷淇℃伅锛屼笌RedisConfig淇濇寔涓€鑷?    cacheObjectMapper.activateDefaultTyping(
        LaissezFaireSubTypeValidator.instance,
        ObjectMapper.DefaultTyping.NON_FINAL,
        JsonTypeInfo.As.PROPERTY);

    // 鍏ㄥ眬蹇界暐鏈煡瀛楁
    cacheObjectMapper.configure(
        com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    // 闃插尽寰幆寮曠敤
    cacheObjectMapper.disable(SerializationFeature.FAIL_ON_SELF_REFERENCES);

    // 閰嶇疆鏃堕棿妯″潡
    cacheObjectMapper.registerModule(new JavaTimeModule());
    cacheObjectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    // 鍏ㄥ眬閰嶇疆锛氬拷鐣ユ墍鏈夋湭鐭ュ瓧娈?    cacheObjectMapper.addMixIn(Object.class, IgnoreUnknownPropertiesMixin.class);

    // 澧炲己鍙嶅簭鍒楀寲鏀寔
    cacheObjectMapper.configure(
        com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES,
        false);
    cacheObjectMapper.configure(
        com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_NULL_CREATOR_PROPERTIES,
        false);
    cacheObjectMapper.configure(
        com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES, false);
    cacheObjectMapper.configure(
        com.fasterxml.jackson.databind.DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT,
        true);
    cacheObjectMapper.configure(
        com.fasterxml.jackson.databind.DeserializationFeature.ACCEPT_EMPTY_ARRAY_AS_NULL_OBJECT,
        true);

    // 鏀寔鍐呴儴绫诲弽搴忓垪鍖?    cacheObjectMapper.configure(
        com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_INVALID_SUBTYPE, false);

    // 閰嶇疆搴忓垪鍖栫壒鎬?    cacheObjectMapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
    cacheObjectMapper.configure(SerializationFeature.WRITE_NULL_MAP_VALUES, false);

    log.info("鉁?缁熶竴Redis搴忓垪鍖栧櫒宸查厤缃細涓嶳edisConfig淇濇寔涓€鑷达紝鍚敤绫诲瀷淇℃伅锛屽寮哄弽搴忓垪鍖栨敮鎸?);

    return new GenericJackson2JsonRedisSerializer(cacheObjectMapper);
  }

  /** L1缂撳瓨绠＄悊鍣紙Caffeine锛?*/
  @Bean("l1CacheManager")
  @ConditionalOnProperty(prefix = "cache.multi-level", name = "enabled", havingValue = "true")
  public CacheManager l1CacheManager() {
    if (!properties.getL1().isEnabled()) {
      log.warn("L1缂撳瓨宸茬鐢?);
      return null;
    }
    CaffeineCacheManager cacheManager = new CaffeineCacheManager();
    cacheManager.setCaffeine(
        Caffeine.newBuilder()
            .expireAfterWrite(properties.getL1().getExpireAfterWrite(), TimeUnit.SECONDS)
            .expireAfterAccess(properties.getL1().getExpireAfterAccess(), TimeUnit.SECONDS)
            .initialCapacity(properties.getL1().getInitialCapacity())
            .maximumSize(properties.getL1().getMaximumSize()));

    log.info(
        "L1缂撳瓨绠＄悊鍣ㄥ垵濮嬪寲瀹屾垚锛岃繃鏈熸椂闂达細{}绉掞紝鏈€澶у閲忥細{}",
        properties.getL1().getExpireAfterWrite(),
        properties.getL1().getMaximumSize());

    return cacheManager;
  }

  /** 淇 L2 缂撳瓨绠＄悊鍣細寮哄埗鍚敤 SCAN 绛栫暐锛屼娇鐢ㄧ粺涓€鐨勫簭鍒楀寲閰嶇疆 */
  @Bean("l2CacheManager")
  @ConditionalOnProperty(prefix = "cache.multi-level", name = "enabled", havingValue = "true")
  public CacheManager l2CacheManager(
      RedisConnectionFactory redisConnectionFactory,
      GenericJackson2JsonRedisSerializer redisJsonSerializer) {
    if (!properties.getL2().isEnabled()) {
      log.warn("L2缂撳瓨宸茬鐢?);
      return null;
    }

    RedisCacheConfiguration config =
        RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofSeconds(properties.getL2().getExpireAfterWrite()))
            .serializeKeysWith(
                RedisSerializationContext.SerializationPair.fromSerializer(
                    new StringRedisSerializer()))
            .serializeValuesWith(
                RedisSerializationContext.SerializationPair.fromSerializer(redisJsonSerializer))
            .disableCachingNullValues();

    // 鍏抽敭淇锛氭敞鍏?SCAN 绛栫暐鐨?RedisCacheWriter [1,6](@ref)
    RedisCacheWriter cacheWriter =
        RedisCacheWriter.lockingRedisCacheWriter(
            redisConnectionFactory, BatchStrategies.scan(1000) // 姣忔壒鎵弿 1000 涓敭
            );

    RedisCacheManager cacheManager =
        RedisCacheManager.builder(cacheWriter) // 浣跨敤鑷畾涔?CacheWriter
            .cacheDefaults(config)
            .transactionAware()
            .build();

    log.info("鉁?L2缂撳瓨绠＄悊鍣ㄥ凡鍚敤SCAN绛栫暐锛屾壒娆″ぇ灏忥細1000锛岃繃鏈熸椂闂达細{}绉?, properties.getL2().getExpireAfterWrite());
    return cacheManager;
  }

  //  /**
  //   * L2缂撳瓨绠＄悊鍣紙Redis锛?  //   */
  //  @Bean("l2CacheManager")
  //  @ConditionalOnProperty(prefix = "cache.multi-level", name = "enabled", havingValue = "true")
  //  public CacheManager l2CacheManager(RedisConnectionFactory redisConnectionFactory) {
  //    if (!properties.getL2().isEnabled()) {
  //      log.warn("L2缂撳瓨宸茬鐢?);
  //      return null;
  //    }
  //
  //    RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
  //        .entryTtl(Duration.ofSeconds(properties.getL2().getExpireAfterWrite()))
  //        .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new
  // StringRedisSerializer()))
  //        .serializeValuesWith(
  //            RedisSerializationContext.SerializationPair.fromSerializer(new
  // GenericJackson2JsonRedisSerializer()))
  //        .disableCachingNullValues();
  //
  //    // 寮哄埗浣跨敤 SCAN 绛栫暐锛岄伩鍏?KEYS 鍛戒护
  //    RedisCacheManager cacheManager = RedisCacheManager.builder(redisConnectionFactory)
  //        .cacheDefaults(config)
  //        .transactionAware()
  //        .withInitialCacheConfigurations(java.util.Map.of(
  //            "default", config
  //        ))
  //        .build();
  //
  //    log.info("L2缂撳瓨绠＄悊鍣ㄥ垵濮嬪寲瀹屾垚锛岃繃鏈熸椂闂达細{}绉掞紝閿墠缂€锛歿}锛屼娇鐢⊿CAN绛栫暐",
  //        properties.getL2().getExpireAfterWrite(), properties.getL2().getKeyPrefix());
  //
  //    return cacheManager;
  //  }

  /** 澶氱骇缂撳瓨绠＄悊鍣紙涓荤紦瀛樼鐞嗗櫒锛?鍙湁褰撳绾х紦瀛樺惎鐢ㄦ椂鎵嶅垱寤?*/
  @Bean("multiLevelCacheManager")
  @Primary
  @ConditionalOnProperty(prefix = "cache.multi-level", name = "enabled", havingValue = "true")
  public CacheManager multiLevelCacheManager() {
    MultiLevelCacheManager cacheManager = new MultiLevelCacheManager();
    cacheManager.setProperties(properties);
    log.info("澶氱骇缂撳瓨绠＄悊鍣ㄥ垵濮嬪寲瀹屾垚");
    return cacheManager;
  }

  /** 榛樿缂撳瓨绠＄悊鍣紙褰撳绾х紦瀛樼鐢ㄦ椂浣跨敤锛?浣跨敤缁熶竴鐨勫簭鍒楀寲閰嶇疆 */
  @Bean("defaultCacheManager")
  @Primary
  @ConditionalOnProperty(prefix = "cache.multi-level", name = "enabled", havingValue = "false")
  public CacheManager defaultCacheManager(
      RedisConnectionFactory redisConnectionFactory,
      GenericJackson2JsonRedisSerializer redisJsonSerializer) {
    RedisCacheConfiguration config =
        RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofSeconds(3600)) // 榛樿1灏忔椂
            .serializeKeysWith(
                RedisSerializationContext.SerializationPair.fromSerializer(
                    new StringRedisSerializer()))
            .serializeValuesWith(
                RedisSerializationContext.SerializationPair.fromSerializer(redisJsonSerializer))
            .disableCachingNullValues();

    RedisCacheManager cacheManager =
        RedisCacheManager.builder(redisConnectionFactory)
            .cacheDefaults(config)
            .transactionAware()
            .build();

    log.info("榛樿缂撳瓨绠＄悊鍣ㄥ垵濮嬪寲瀹屾垚锛堝绾х紦瀛樺凡绂佺敤锛?);
    return cacheManager;
  }

  /** 鍏ㄥ眬缂撳瓨寮傚父澶勭悊鍣紝闃叉缂撳瓨寮傚父褰卞搷涓讳笟鍔?*/
  @Bean
  public CacheErrorHandler errorHandler() {
    return new SimpleCacheErrorHandler() {
      @Override
      public void handleCacheGetError(RuntimeException exception, Cache cache, Object key) {
        // 1. 鍖哄垎鍙嶅簭鍒楀寲閿欒鍜屽叾浠栭敊璇?        if (exception instanceof SerializationException) {
          log.error("[Cache] 鍙嶅簭鍒楀寲澶辫触 鈫?瑙﹀彂闄嶇骇鏌ヨ. Key={}, Cache={}", key, cache.getName(), exception);
          // 鍏抽敭闄嶇骇锛氳繑鍥瀗ull浣縎pring Cache璋冪敤鍘熸柟娉?        }
        // 鍏朵粬閿欒浠呰褰曟棩蹇?        log.warn("[Cache] Get鎿嶄綔澶辫触: {} Key={}", exception.getMessage(), key);
      }

      @Override
      public void handleCachePutError(
          RuntimeException exception, Cache cache, Object key, Object value) {
        // 鍐欏叆澶辫触鏃朵粎鍛婅锛堥槻姝㈠潖鏁版嵁姹℃煋缂撳瓨锛?        log.warn("[Cache] Put鎿嶄綔澶辫触: {} Key={}", exception.getMessage(), key);
      }

      @Override
      public void handleCacheEvictError(RuntimeException exception, Cache cache, Object key) {
        // 娓呴櫎澶辫触涓嶅奖鍝嶄富娴佺▼
        log.warn("[Cache] Evict鎿嶄綔澶辫触: {} Key={}", exception.getMessage(), key);
      }

      @Override
      public void handleCacheClearError(RuntimeException exception, Cache cache) {
        log.warn("[Cache] Clear鎿嶄綔澶辫触: {}", exception.getMessage());
        // 璇嗗埆KEYS鍛戒护闃诲闂锛堝Redis闆嗙兢闄愬埗锛?        if (exception.getMessage().contains("KEYS")) {
          log.error("Redis绂佹KEYS鍛戒护! 璇锋敼鐢⊿CAN绛栫暐[8](@ref)");
        }
      }
    };
  }
}

/** 鍏ㄥ眬蹇界暐鏈煡瀛楁鐨凪ixin */
@JsonIgnoreProperties(ignoreUnknown = true)
abstract class IgnoreUnknownPropertiesMixin {}

/** 瀹夊叏鐨勫璞″弽搴忓垪鍖栧櫒锛屽鐞嗗弽搴忓垪鍖栧紓甯?*/
@Slf4j
class SafeObjectDeserializer extends StdDeserializer<Object> {

  public SafeObjectDeserializer() {
    super(Object.class);
  }

  @Override
  public Object deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
    try {
      // 灏濊瘯姝ｅ父鍙嶅簭鍒楀寲
      return ctxt.readValue(p, Object.class);
    } catch (Exception e) {
      log.warn("鍙嶅簭鍒楀寲澶辫触锛岃繑鍥瀗ull: {}", e.getMessage());
      // 鍙嶅簭鍒楀寲澶辫触鏃惰繑鍥瀗ull锛岃€屼笉鏄姏鍑哄紓甯?      return null;
    }
  }
}

