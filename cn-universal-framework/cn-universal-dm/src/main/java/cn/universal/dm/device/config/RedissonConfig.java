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
package cn.universal.dm.device.config;

import java.util.Arrays;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Redisson 閰嶇疆绫?鐢ㄤ簬閰嶇疆鍒嗗竷寮忛攣鍜?Redis 杩炴帴 鏀寔鍗曟満妯″紡銆侀泦缇ゆā寮忋€佸摠鍏垫ā寮忋€佷富浠庢ā寮? *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/20
 */
@Slf4j
@Configuration
public class RedissonConfig {

  // ================================
  // 鍩虹閰嶇疆
  // ================================
  @Value("${spring.data.redis.host:localhost}")
  private String redisHost;

  @Value("${spring.data.redis.port:6379}")
  private int redisPort;

  @Value("${spring.data.redis.password:}")
  private String redisPassword;

  @Value("${spring.data.redis.database:0}")
  private int redisDatabase;

  @Value("${spring.data.redis.timeout:3000}")
  private int redisTimeout;

  // ================================
  // 杩炴帴姹犻厤缃?  // ================================
  @Value("${spring.data.redis.lettuce.pool.max-active:8}")
  private int maxActive;

  @Value("${spring.data.redis.lettuce.pool.max-idle:8}")
  private int maxIdle;

  @Value("${spring.data.redis.lettuce.pool.min-idle:0}")
  private int minIdle;

  @Value("${spring.data.redis.lettuce.pool.max-wait:-1}")
  private long maxWait;

  // ================================
  // Redisson 鐗瑰畾閰嶇疆
  // ================================
  @Value("${redisson.mode:single}")
  private String redissonMode;

  @Value("${redisson.lock.watchdog-timeout:30000}")
  private int lockWatchdogTimeout;

  @Value("${redisson.lock.wait-time:100}")
  private int lockWaitTime;

  @Value("${redisson.lock.lease-time:30}")
  private int lockLeaseTime;

  @Value("${redisson.connection-pool.size:8}")
  private int redissonPoolSize;

  @Value("${redisson.connection-pool.min-idle:0}")
  private int redissonMinIdle;

  @Value("${redisson.connection.timeout:3000}")
  private int redissonTimeout;

  @Value("${redisson.connection.retry-attempts:3}")
  private int redissonRetryAttempts;

  @Value("${redisson.connection.retry-interval:1500}")
  private int redissonRetryInterval;

  // ================================
  // 闆嗙兢妯″紡閰嶇疆
  // ================================
  @Value("${redisson.cluster.nodes:}")
  private String clusterNodes;

  @Value("${redisson.cluster.scan-interval:2000}")
  private int clusterScanInterval;

  @Value("${redisson.cluster.slave-connection-minimum-idle-size:1}")
  private int clusterSlaveMinIdle;

  @Value("${redisson.cluster.slave-connection-pool-size:64}")
  private int clusterSlavePoolSize;

  @Value("${redisson.cluster.master-connection-minimum-idle-size:1}")
  private int clusterMasterMinIdle;

  @Value("${redisson.cluster.master-connection-pool-size:64}")
  private int clusterMasterPoolSize;

  // ================================
  // 鍝ㄥ叺妯″紡閰嶇疆
  // ================================
  @Value("${redisson.sentinel.master-name:mymaster}")
  private String sentinelMasterName;

  @Value("${redisson.sentinel.nodes:}")
  private String sentinelNodes;

  @Value("${redisson.sentinel.password:}")
  private String sentinelPassword;

  @Value("${redisson.sentinel.database:0}")
  private int sentinelDatabase;

  // ================================
  // 涓讳粠妯″紡閰嶇疆
  // ================================
  @Value("${redisson.master-slave.master-address:}")
  private String masterAddress;

  @Value("${redisson.master-slave.slave-addresses:}")
  private String slaveAddresses;

  @Value("${redisson.master-slave.database:0}")
  private int masterSlaveDatabase;

  /** 閰嶇疆 Redisson 瀹㈡埛绔?*/
  @Bean
  @Primary
  public RedissonClient redissonClient() {
    try {
      Config config = new Config();

      // 鏍规嵁閰嶇疆妯″紡閫夋嫨涓嶅悓鐨勮繛鎺ユ柟寮?      switch (redissonMode.toLowerCase()) {
        case "cluster":
          configClusterMode(config);
          break;
        case "sentinel":
          configSentinelMode(config);
          break;
        case "master-slave":
          configMasterSlaveMode(config);
          break;
        case "single":
        default:
          configSingleMode(config);
          break;
      }

      // 鍒嗗竷寮忛攣閰嶇疆
      config.setLockWatchdogTimeout(lockWatchdogTimeout);

      RedissonClient redissonClient = Redisson.create(config);
      log.info("Redisson 瀹㈡埛绔垵濮嬪寲鎴愬姛: mode={}, host={}:{}", redissonMode, redisHost, redisPort);

      return redissonClient;

    } catch (Exception e) {
      log.error(
          "Redisson 瀹㈡埛绔垵濮嬪寲澶辫触: mode={}, host={}:{}, error={}",
          redissonMode,
          redisHost,
          redisPort,
          e.getMessage(),
          e);
      throw new RuntimeException("Redisson 鍒濆鍖栧け璐?, e);
    }
  }

  /** 閰嶇疆鍗曟満妯″紡 */
  private void configSingleMode(Config config) {
    log.info("閰嶇疆 Redisson 鍗曟満妯″紡: {}:{}", redisHost, redisPort);

    config
        .useSingleServer()
        .setAddress("redis://" + redisHost + ":" + redisPort)
        .setDatabase(redisDatabase)
        .setConnectionPoolSize(redissonPoolSize)
        .setConnectionMinimumIdleSize(redissonMinIdle)
        .setConnectTimeout(redissonTimeout)
        .setIdleConnectionTimeout(redissonTimeout)
        .setRetryAttempts(redissonRetryAttempts)
        .setRetryInterval(redissonRetryInterval)
        .setKeepAlive(true)
        .setTcpNoDelay(true);

    // 濡傛灉璁剧疆浜嗗瘑鐮?    if (redisPassword != null && !redisPassword.trim().isEmpty()) {
      config.useSingleServer().setPassword(redisPassword);
    }
  }

  /** 閰嶇疆闆嗙兢妯″紡 */
  private void configClusterMode(Config config) {
    if (clusterNodes == null || clusterNodes.trim().isEmpty()) {
      throw new IllegalArgumentException("闆嗙兢妯″紡闇€瑕侀厤缃?redisson.cluster.nodes");
    }

    log.info("閰嶇疆 Redisson 闆嗙兢妯″紡: {}", clusterNodes);

    List<String> nodes = Arrays.asList(clusterNodes.split(","));
    config
        .useClusterServers()
        .setScanInterval(clusterScanInterval)
        .setMasterConnectionMinimumIdleSize(clusterMasterMinIdle)
        .setMasterConnectionPoolSize(clusterMasterPoolSize)
        .setSlaveConnectionMinimumIdleSize(clusterSlaveMinIdle)
        .setSlaveConnectionPoolSize(clusterSlavePoolSize)
        .setConnectTimeout(redissonTimeout)
        .setIdleConnectionTimeout(redissonTimeout)
        .setRetryAttempts(redissonRetryAttempts)
        .setRetryInterval(redissonRetryInterval)
        .setKeepAlive(true)
        .setTcpNoDelay(true);

    // 娣诲姞闆嗙兢鑺傜偣
    for (String node : nodes) {
      config.useClusterServers().addNodeAddress("redis://" + node.trim());
    }

    // 濡傛灉璁剧疆浜嗗瘑鐮?    if (redisPassword != null && !redisPassword.trim().isEmpty()) {
      config.useClusterServers().setPassword(redisPassword);
    }
  }

  /** 閰嶇疆鍝ㄥ叺妯″紡 */
  private void configSentinelMode(Config config) {
    if (sentinelNodes == null || sentinelNodes.trim().isEmpty()) {
      throw new IllegalArgumentException("鍝ㄥ叺妯″紡闇€瑕侀厤缃?redisson.sentinel.nodes");
    }

    log.info("閰嶇疆 Redisson 鍝ㄥ叺妯″紡: master={}, sentinels={}", sentinelMasterName, sentinelNodes);

    List<String> sentinels = Arrays.asList(sentinelNodes.split(","));
    config
        .useSentinelServers()
        .setMasterName(sentinelMasterName)
        .setDatabase(sentinelDatabase)
        .setConnectTimeout(redissonTimeout)
        .setIdleConnectionTimeout(redissonTimeout)
        .setRetryAttempts(redissonRetryAttempts)
        .setRetryInterval(redissonRetryInterval)
        .setKeepAlive(true)
        .setTcpNoDelay(true);

    // 娣诲姞鍝ㄥ叺鑺傜偣
    for (String sentinel : sentinels) {
      config.useSentinelServers().addSentinelAddress("redis://" + sentinel.trim());
    }

    // 濡傛灉璁剧疆浜嗗瘑鐮?    if (redisPassword != null && !redisPassword.trim().isEmpty()) {
      config.useSentinelServers().setPassword(redisPassword);
    }

    // 濡傛灉璁剧疆浜嗗摠鍏靛瘑鐮?    if (sentinelPassword != null && !sentinelPassword.trim().isEmpty()) {
      config.useSentinelServers().setSentinelPassword(sentinelPassword);
    }
  }

  /** 閰嶇疆涓讳粠妯″紡 */
  private void configMasterSlaveMode(Config config) {
    if (masterAddress == null || masterAddress.trim().isEmpty()) {
      throw new IllegalArgumentException("涓讳粠妯″紡闇€瑕侀厤缃?redisson.master-slave.master-address");
    }

    log.info("閰嶇疆 Redisson 涓讳粠妯″紡: master={}, slaves={}", masterAddress, slaveAddresses);

    config
        .useMasterSlaveServers()
        .setMasterAddress("redis://" + masterAddress.trim())
        .setDatabase(masterSlaveDatabase)
        .setConnectTimeout(redissonTimeout)
        .setIdleConnectionTimeout(redissonTimeout)
        .setRetryAttempts(redissonRetryAttempts)
        .setRetryInterval(redissonRetryInterval)
        .setKeepAlive(true)
        .setTcpNoDelay(true);

    // 娣诲姞浠庤妭鐐?    if (slaveAddresses != null && !slaveAddresses.trim().isEmpty()) {
      List<String> slaves = Arrays.asList(slaveAddresses.split(","));
      for (String slave : slaves) {
        config.useMasterSlaveServers().addSlaveAddress("redis://" + slave.trim());
      }
    }

    // 濡傛灉璁剧疆浜嗗瘑鐮?    if (redisPassword != null && !redisPassword.trim().isEmpty()) {
      config.useMasterSlaveServers().setPassword(redisPassword);
    }
  }
}

