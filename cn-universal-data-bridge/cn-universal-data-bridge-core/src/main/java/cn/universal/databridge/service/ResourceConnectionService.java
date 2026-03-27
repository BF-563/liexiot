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

package cn.universal.databridge.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.cache.annotation.MultiLevelCacheable;
import cn.universal.databridge.entity.DataBridgeConfig;
import cn.universal.databridge.entity.ResourceConnection;
import cn.universal.databridge.mapper.ResourceConnectionMapper;
import cn.universal.databridge.util.ConfigValidator;
import cn.universal.databridge.util.ConnectionTester;
import cn.universal.databridge.util.ConnectionTester.ConnectionTestResult;
import cn.universal.databridge.util.ResourceConnectionUtils;
import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 璧勬簮杩炴帴鏈嶅姟
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@Service
@Slf4j
public class ResourceConnectionService {

  @Resource private ResourceConnectionMapper resourceConnectionMapper;

  @Resource private DataBridgeConfigService dataBridgeConfigService;

  @Resource private ConnectionTester connectionTester;

  /** 鍒涘缓璧勬簮杩炴帴 */
  @Transactional(rollbackFor = Exception.class)
  public Long createResourceConnection(ResourceConnection connection) {
    // 1. 璁剧疆榛樿鎻掍欢绫诲瀷锛堝鏋滄湭璁剧疆锛?    ResourceConnectionUtils.setDefaultPluginTypeIfMissing(connection);

    // 2. 楠岃瘉杩炴帴锛堜娇鐢–onfigValidator杩涜鍩烘湰楠岃瘉锛?    ConfigValidator.validateResourceConnection(connection);

    // 3. 妫€鏌ラ噸鍚?    if (isNameExists(connection.getName(), null)) {
      throw new RuntimeException("璧勬簮杩炴帴鍚嶇О宸插瓨鍦?);
    }

    // 4. 璁剧疆榛樿鍊?    if (connection.getStatus() == null) {
      connection.setStatus(1); // 榛樿鍚敤
    }
    connection.setCreateTime(LocalDateTime.now());
    connection.setUpdateTime(LocalDateTime.now());
    if (StrUtil.isNotBlank(connection.getExtraConfig())
        && JSONUtil.isTypeJSON(connection.getExtraConfig())) {
      JSONObject extraConfig = JSONUtil.parseObj(connection.getExtraConfig());
      connection.setHost(extraConfig.getStr("host", ""));
      connection.setPort(extraConfig.getInt("port", 0));
      connection.setUsername(extraConfig.getStr("username", ""));
      String password = extraConfig.getStr("password", "");
      connection.setPassword(password);
      connection.setDatabaseName(extraConfig.getStr("databaseName", ""));
    }
    // 4. 淇濆瓨杩炴帴
    int result = resourceConnectionMapper.insertSelective(connection);
    if (result <= 0) {
      throw new RuntimeException("鍒涘缓璧勬簮杩炴帴澶辫触");
    }

    log.info("鍒涘缓璧勬簮杩炴帴鎴愬姛: {}", connection.getName());
    return connection.getId();
  }

  /** 鏇存柊璧勬簮杩炴帴 */
  @Transactional(rollbackFor = Exception.class)
  @CacheEvict(cacheNames = {"data_bridage_resource_connection"},allEntries = true)
  public void updateResourceConnection(ResourceConnection connection) {
    // 1. 楠岃瘉杩炴帴锛堜娇鐢–onfigValidator杩涜鍩烘湰楠岃瘉锛?    ConfigValidator.validateResourceConnection(connection);

    // 2. 妫€鏌ラ噸鍚?    if (isNameExists(connection.getName(), connection.getId())) {
      throw new RuntimeException("璧勬簮杩炴帴鍚嶇О宸插瓨鍦?);
    }

    // 3. 璁剧疆鏇存柊鏃堕棿
    connection.setUpdateTime(LocalDateTime.now());
    if (StrUtil.isNotBlank(connection.getExtraConfig())
        && JSONUtil.isTypeJSON(connection.getExtraConfig())) {
      JSONObject extraConfig = JSONUtil.parseObj(connection.getExtraConfig());
      connection.setHost(extraConfig.getStr("host", ""));
      connection.setPort(extraConfig.getInt("port", 0));
      connection.setUsername(extraConfig.getStr("username", ""));
      String password = extraConfig.getStr("password", "");
      connection.setPassword(password);
      connection.setDatabaseName(extraConfig.getStr("databaseName", ""));
    }
    // 4. 鏇存柊杩炴帴
    int result = resourceConnectionMapper.updateByPrimaryKeySelective(connection);
    if (result <= 0) {
      throw new RuntimeException("鏇存柊璧勬簮杩炴帴澶辫触");
    }

    log.info("鏇存柊璧勬簮杩炴帴鎴愬姛: {}", connection.getName());
  }

  public ResourceConnection getById(Long id) {
    return resourceConnectionMapper.selectByPrimaryKey(id);
  }

  /** 鏍规嵁ID鑾峰彇杩炴帴 */
  @MultiLevelCacheable(
      cacheNames = "data_bridage_resource_connection",
      key = "#id",
      l1Expire = 900,
      l2Expire = 3600)
  public ResourceConnection getResouceForRunning(Long id) {
    return resourceConnectionMapper.selectByPrimaryKey(id);
  }

  /** 鑾峰彇鎵€鏈夎繛鎺?*/
  public List<ResourceConnection> getAllConnections() {
    return resourceConnectionMapper.selectAll();
  }

  /** 鏍规嵁绫诲瀷鑾峰彇娲昏穬杩炴帴 */
  public List<ResourceConnection> getActiveConnectionsByType(ResourceConnection.ResourceType type) {
    return resourceConnectionMapper.selectActiveConnectionsByType(type.name());
  }

  /** 鏍规嵁鏂瑰悜鑾峰彇璧勬簮杩炴帴鍒楄〃 */
  public List<ResourceConnection> getConnectionsByDirection(
      ResourceConnection.Direction direction) {
    ResourceConnection condition = new ResourceConnection();
    condition.setDirection(direction);
    condition.setStatus(1); // 鍙煡璇㈠惎鐢ㄧ殑杩炴帴
    return resourceConnectionMapper.select(condition);
  }

  /** 鏇存柊杩炴帴鐘舵€?*/
  @Transactional(rollbackFor = Exception.class)
  public void updateConnectionStatus(Long id, Integer status, String updateBy) {
    ResourceConnection connection = new ResourceConnection();
    connection.setId(id);
    connection.setStatus(status);
    connection.setUpdateBy(updateBy);
    connection.setUpdateTime(LocalDateTime.now());

    int result = resourceConnectionMapper.updateByPrimaryKeySelective(connection);
    if (result <= 0) {
      throw new RuntimeException("鏇存柊杩炴帴鐘舵€佸け璐?);
    }

    log.info("鏇存柊璧勬簮杩炴帴鐘舵€? ID={}, 鐘舵€?{}", id, status);
  }

  /** 鍒犻櫎杩炴帴 */
  @Transactional(rollbackFor = Exception.class)
  @CacheEvict(cacheNames = {"data_bridage_resource_connection"},allEntries = true)
  public void deleteConnection(Long id) {
    // 妫€鏌ユ槸鍚﹁妗ユ帴閰嶇疆浣跨敤
    List<DataBridgeConfig> configs = dataBridgeConfigService.getConfigsByTargetResourceId(id);
    if (!configs.isEmpty()) {
      StringBuilder configNames = new StringBuilder();
      for (DataBridgeConfig config : configs) {
        if (configNames.length() > 0) {
          configNames.append(", ");
        }
        configNames.append(config.getName());
      }
      throw new RuntimeException("鏃犳硶鍒犻櫎璧勬簮杩炴帴锛岃杩炴帴姝ｅ湪琚互涓嬫ˉ鎺ラ厤缃娇鐢? " + configNames.toString());
    }

    int result = resourceConnectionMapper.deleteByPrimaryKey(id);
    if (result <= 0) {
      throw new RuntimeException("鍒犻櫎璧勬簮杩炴帴澶辫触");
    }

    log.info("鍒犻櫎璧勬簮杩炴帴: ID={}", id);
  }

  /** 娴嬭瘯杩炴帴 */
  public ConnectionTestResult testConnection(Long id) {
    try {
      ResourceConnection connection = getById(id);
      if (connection == null) {
        log.error("璧勬簮杩炴帴涓嶅瓨鍦紝ID: {}", id);
        return ConnectionTestResult.failure("璧勬簮杩炴帴涓嶅瓨鍦?);
      }

      ConnectionTester.ConnectionTestResult result = connectionTester.testConnection(connection);
      if (result.isSuccess()) {
        log.info("杩炴帴娴嬭瘯鎴愬姛: {}", connection.getName());
        return result;
      } else {
        log.error("杩炴帴娴嬭瘯澶辫触: {} - {}", connection.getName(), result.getMessage());
        return result;
      }
    } catch (Exception e) {
      log.error("娴嬭瘯杩炴帴寮傚父: ID={} - {}", id, e.getMessage());
      return ConnectionTestResult.failure("娴嬭瘯杩炴帴澶辫触");
    }
  }

  /** 妫€鏌ュ悕绉版槸鍚﹀瓨鍦?*/
  private boolean isNameExists(String name, Long excludeId) {
    ResourceConnection existing = resourceConnectionMapper.selectByName(name, excludeId);
    return existing != null;
  }
}

