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

import cn.hutool.json.JSONUtil;
import cn.universal.databridge.entity.DataBridgeConfig;
import cn.universal.databridge.entity.ResourceConnection;
import cn.universal.databridge.exception.DataBridgeException;
import cn.universal.databridge.logger.DataBridgeLogger;
import cn.universal.databridge.mapper.DataBridgeConfigMapper;
import cn.universal.databridge.plugin.DataBridgePlugin;
import cn.universal.databridge.util.ConfigValidator;
import cn.universal.databridge.vo.DataBridgeConfigVO;
import cn.universal.persistence.entity.IoTUserApplication;
import cn.universal.persistence.entity.bo.IoTProductBO;
import cn.universal.persistence.mapper.IoTProductMapper;
import cn.universal.persistence.mapper.IoTUserApplicationMapper;
import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 鏁版嵁妗ユ帴閰嶇疆鏈嶅姟
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@Service
@Slf4j
public class DataBridgeConfigService {

  @Resource private Map<String, DataBridgePlugin> bridgePlugins;

  @Resource private DataBridgeLogger dataBridgeLogger;

  @Resource private DataBridgeConfigMapper dataBridgeConfigMapper;

  @Resource private IoTProductMapper ioTProductMapper;

  @Resource private IoTUserApplicationMapper ioTUserApplicationMapper;

  @Resource private ResourceConnectionService resourceConnectionService;

  /** 鍒涘缓妗ユ帴閰嶇疆 */
  @Transactional(rollbackFor = Exception.class)
  public Long createDataBridgeConfig(DataBridgeConfig config) {
    // 1. 楠岃瘉閰嶇疆
    ConfigValidator.validateDataBridgeConfig(config);
    if (!validateConfig(config)) {
      throw new DataBridgeException("CONFIG_VALIDATION_FAILED", "妗ユ帴閰嶇疆楠岃瘉澶辫触");
    }

    // 2. 妫€鏌ラ噸鍚?    if (isNameExists(config.getName(), null)) {
      throw new RuntimeException("妗ユ帴閰嶇疆鍚嶇О宸插瓨鍦?);
    }

    // 3. 璁剧疆榛樿鍊?    if (config.getStatus() == null) {
      config.setStatus(1); // 榛樿鍚敤
    }
    config.setCreateTime(LocalDateTime.now());
    config.setUpdateTime(LocalDateTime.now());

    // 4. 淇濆瓨閰嶇疆
    int result = dataBridgeConfigMapper.insertSelective(config);
    if (result <= 0) {
      throw new RuntimeException("鍒涘缓妗ユ帴閰嶇疆澶辫触");
    }

    log.info("鍒涘缓鏁版嵁妗ユ帴閰嶇疆鎴愬姛锛屽悕绉? {}, ID: {}", config.getName(), config.getId());
    return config.getId();
  }

  /** 楠岃瘉閰嶇疆 */
  public Boolean validateConfig(DataBridgeConfig config) {
    DataBridgePlugin plugin = bridgePlugins.get(config.getBridgeType().name());
    if (plugin == null) {
      return false;
    }

    return plugin.validateConfig(config);
  }

  /** 鏍规嵁婧愯寖鍥磋幏鍙栭厤缃垪琛?*/
  public List<DataBridgeConfig> getConfigsBySourceScope(DataBridgeConfig.SourceScope sourceScope) {
    DataBridgeConfig condition = new DataBridgeConfig();
    condition.setSourceScope(sourceScope);
    condition.setStatus(1); // 鍙煡璇㈠惎鐢ㄧ殑閰嶇疆
    return dataBridgeConfigMapper.select(condition);
  }

  /** 鑾峰彇浜у搧鐨勬椿璺冮厤缃?*/
  public List<DataBridgeConfig> getActiveConfigsByProductKey(String productKey) {
    if (productKey == null || productKey.trim().isEmpty()) {
      throw new IllegalArgumentException("浜у搧KEY涓嶈兘涓虹┖");
    }
    return dataBridgeConfigMapper.selectActiveConfigsByProductKey(productKey);
  }

  /** 鑾峰彇鎵€鏈夐厤缃?*/
  public List<DataBridgeConfig> getAllConfigs() {
    return dataBridgeConfigMapper.selectAll();
  }

  /** 鏍规嵁鍒涘缓鑰呰幏鍙栭厤缃垪琛?*/
  public List<DataBridgeConfig> getConfigsByCreateBy(String createBy) {
    if (createBy == null || createBy.trim().isEmpty()) {
      throw new IllegalArgumentException("鍒涘缓鑰呬笉鑳戒负绌?);
    }
    return dataBridgeConfigMapper.selectByCreateBy(createBy);
  }

  /** 鑾峰彇鎵€鏈夐厤缃殑VO鍒楄〃 */
  public List<DataBridgeConfigVO> getAllConfigVOs() {
    List<DataBridgeConfig> configs = dataBridgeConfigMapper.selectAll();
    return convertToVOs(configs);
  }

  /** 鏍规嵁鍒涘缓鑰呰幏鍙栭厤缃甐O鍒楄〃 */
  public List<DataBridgeConfigVO> getConfigVOsByCreateBy(String createBy) {
    if (createBy == null || createBy.trim().isEmpty()) {
      throw new IllegalArgumentException("鍒涘缓鑰呬笉鑳戒负绌?);
    }
    List<DataBridgeConfig> configs = dataBridgeConfigMapper.selectByCreateBy(createBy);
    return convertToVOs(configs);
  }

  /** 灏咵ntity杞崲涓篤O */
  private List<DataBridgeConfigVO> convertToVOs(List<DataBridgeConfig> configs) {
    return configs.stream().map(this::convertToVO).collect(Collectors.toList());
  }

  /** 灏嗗崟涓狤ntity杞崲涓篤O */
  private DataBridgeConfigVO convertToVO(DataBridgeConfig config) {
    return DataBridgeConfigVO.builder()
        .id(config.getId())
        .name(config.getName())
        .sourceScope(config.getSourceScope())
        .sourceProductKeys(config.getSourceProductKeys())
        .sourceProductNames(parseSourceProductNames(config.getSourceProductKeys()))
        .sourceApplicationId(config.getSourceApplicationId())
        .sourceApplicationName(getSourceApplicationName(config.getSourceApplicationId()))
        .targetResourceId(config.getTargetResourceId())
        .targetResourceName(getTargetResourceName(config.getTargetResourceId()))
        .bridgeType(config.getBridgeType())
        .template(config.getTemplate())
        .magicScript(config.getMagicScript())
        .config(config.getConfig())
        .status(config.getStatus())
        .description(config.getDescription())
        .createBy(config.getCreateBy())
        .createTime(config.getCreateTime())
        .updateBy(config.getUpdateBy())
        .updateTime(config.getUpdateTime())
        .build();
  }

  /** 瑙ｆ瀽婧愪骇鍝佸悕绉板垪琛?*/
  private List<IoTProductBO> parseSourceProductNames(String sourceProductKeys) {
    if (sourceProductKeys == null || sourceProductKeys.trim().isEmpty()) {
      return List.of();
    }
    try {
      List<String> cleanProductKeys = new ArrayList<>();
      // 灏濊瘯瑙ｆ瀽JSON鏁扮粍鏍煎紡
      if (JSONUtil.isTypeJSONArray(sourceProductKeys.trim())) {
        // 浣跨敤Hutool瑙ｆ瀽JSON鏁扮粍
        List<String> productKeys = JSONUtil.toList(sourceProductKeys, String.class);
        for (String productKey : productKeys) {
          if (productKey != null && !productKey.trim().isEmpty()) {
            cleanProductKeys.add(productKey.trim());
          }
        }
      } else {
        // 鍏煎鏃х殑閫楀彿鍒嗛殧鏍煎紡
        String[] productKeys = sourceProductKeys.split(",");
        for (String productKey : productKeys) {
          String trimmedKey = productKey.trim();
          if (!trimmedKey.isEmpty()) {
            cleanProductKeys.add(trimmedKey);
          }
        }
      }

      if (cleanProductKeys.isEmpty()) {
        return List.of();
      }
      // 鎵归噺鏌ヨ浜у搧淇℃伅
      List<IoTProductBO> products =
          ioTProductMapper.selectProductNameByProductKeys(cleanProductKeys);
      return products;
    } catch (Exception e) {
      log.warn("瑙ｆ瀽婧愪骇鍝佸悕绉板け璐? {}", e.getMessage());
      return List.of();
    }
  }

  /** 鑾峰彇婧愬簲鐢ㄥ悕绉?*/
  private String getSourceApplicationName(Long sourceApplicationId) {
    if (sourceApplicationId == null) {
      return null;
    }
    try {
      // 灏哃ong绫诲瀷鐨処D杞崲涓篠tring绫诲瀷
      String appUniqueId = String.valueOf(sourceApplicationId);
      IoTUserApplication application =
          ioTUserApplicationMapper.selectIotUserApplicationById(appUniqueId);
      if (application != null && application.getAppName() != null) {
        return application.getAppName();
      } else {
        // 濡傛灉鏌ヨ涓嶅埌搴旂敤鍚嶇О锛屼娇鐢↖D浣滀负闄嶇骇鏂规
        return "搴旂敤" + sourceApplicationId;
      }
    } catch (Exception e) {
      log.warn("鏌ヨ搴旂敤鍚嶇О澶辫触锛孉pplicationId: {}, 閿欒: {}", sourceApplicationId, e.getMessage());
      // 鏌ヨ澶辫触鏃朵娇鐢↖D浣滀负闄嶇骇鏂规
      return "搴旂敤" + sourceApplicationId;
    }
  }

  /** 鑾峰彇鐩爣璧勬簮鍚嶇О */
  private String getTargetResourceName(Long targetResourceId) {
    if (targetResourceId == null) {
      return null;
    }
    try {
      // 浣跨敤ResourceConnectionService鏌ヨ璧勬簮鍚嶇О
      ResourceConnection resource = resourceConnectionService.getById(targetResourceId);
      if (resource != null && resource.getName() != null) {
        return resource.getName();
      } else {
        // 濡傛灉鏌ヨ涓嶅埌璧勬簮鍚嶇О锛屼娇鐢↖D浣滀负闄嶇骇鏂规
        return "璧勬簮" + targetResourceId;
      }
    } catch (Exception e) {
      log.warn("鏌ヨ璧勬簮鍚嶇О澶辫触锛孯esourceId: {}, 閿欒: {}", targetResourceId, e.getMessage());
      // 鏌ヨ澶辫触鏃朵娇鐢↖D浣滀负闄嶇骇鏂规
      return "璧勬簮" + targetResourceId;
    }
  }

  /** 鏇存柊閰嶇疆鐘舵€?*/
  @Transactional(rollbackFor = Exception.class)
  public void updateConfigStatus(Long id, Integer status, String updateBy) {
    if (id == null) {
      throw new IllegalArgumentException("閰嶇疆ID涓嶈兘涓虹┖");
    }
    if (status == null || (status != 0 && status != 1)) {
      throw new IllegalArgumentException("鐘舵€佸€兼棤鏁堬紝鍙兘涓?鎴?");
    }

    DataBridgeConfig config = new DataBridgeConfig();
    config.setId(id);
    config.setStatus(status);
    config.setUpdateBy(updateBy);
    config.setUpdateTime(LocalDateTime.now());

    int result = dataBridgeConfigMapper.updateByPrimaryKeySelective(config);
    if (result <= 0) {
      throw new RuntimeException("鏇存柊妗ユ帴閰嶇疆鐘舵€佸け璐?);
    }

    log.info("鏇存柊妗ユ帴閰嶇疆鐘舵€侊紝ID: {}, 鐘舵€? {}", id, status);
  }

  /** 鍒犻櫎閰嶇疆 */
  @Transactional(rollbackFor = Exception.class)
  public void deleteConfig(Long id) {
    if (id == null) {
      throw new IllegalArgumentException("閰嶇疆ID涓嶈兘涓虹┖");
    }

    // 妫€鏌ラ厤缃槸鍚﹀瓨鍦?    DataBridgeConfig existing = dataBridgeConfigMapper.selectByPrimaryKey(id);
    if (existing == null) {
      throw new RuntimeException("妗ユ帴閰嶇疆涓嶅瓨鍦?);
    }

    int result = dataBridgeConfigMapper.deleteByPrimaryKey(id);
    if (result <= 0) {
      throw new RuntimeException("鍒犻櫎妗ユ帴閰嶇疆澶辫触");
    }

    log.info("鍒犻櫎妗ユ帴閰嶇疆锛孖D: {}", id);
  }

  /** 鏍规嵁ID鑾峰彇閰嶇疆 */
  public DataBridgeConfig getById(Long id) {
    if (id == null) {
      throw new IllegalArgumentException("閰嶇疆ID涓嶈兘涓虹┖");
    }
    return dataBridgeConfigMapper.selectByPrimaryKey(id);
  }

  /** 鏇存柊妗ユ帴閰嶇疆 */
  @Transactional(rollbackFor = Exception.class)
  public void updateDataBridgeConfig(DataBridgeConfig config) {
    // 1. 楠岃瘉閰嶇疆
    if (!validateConfig(config)) {
      throw new RuntimeException("妗ユ帴閰嶇疆楠岃瘉澶辫触");
    }

    // 2. 妫€鏌ラ噸鍚?    if (isNameExists(config.getName(), config.getId())) {
      throw new RuntimeException("妗ユ帴閰嶇疆鍚嶇О宸插瓨鍦?);
    }

    // 3. 璁剧疆鏇存柊鏃堕棿
    config.setUpdateTime(LocalDateTime.now());

    // 4. 鏇存柊閰嶇疆
    int result = dataBridgeConfigMapper.updateByPrimaryKeySelective(config);
    if (result <= 0) {
      throw new RuntimeException("鏇存柊妗ユ帴閰嶇疆澶辫触");
    }

    log.info("鏇存柊鏁版嵁妗ユ帴閰嶇疆鎴愬姛锛孖D: {}", config.getId());
  }

  /** 鏍规嵁妗ユ帴绫诲瀷鑾峰彇閰嶇疆 */
  public List<DataBridgeConfig> getConfigsByBridgeType(DataBridgeConfig.BridgeType bridgeType) {
    if (bridgeType == null) {
      throw new IllegalArgumentException("妗ユ帴绫诲瀷涓嶈兘涓虹┖");
    }
    return dataBridgeConfigMapper.selectConfigsByBridgeType(bridgeType.name());
  }

  /** 鏍规嵁鐩爣璧勬簮ID鑾峰彇閰嶇疆 */
  public List<DataBridgeConfig> getConfigsByTargetResourceId(Long targetResourceId) {
    if (targetResourceId == null) {
      throw new IllegalArgumentException("鐩爣璧勬簮ID涓嶈兘涓虹┖");
    }
    return dataBridgeConfigMapper.selectConfigsByTargetResourceId(targetResourceId);
  }

  /** 鎵归噺鏇存柊閰嶇疆鐘舵€?*/
  @Transactional(rollbackFor = Exception.class)
  public void batchUpdateConfigStatus(List<Long> ids, Integer status, String updateBy) {
    if (ids == null || ids.isEmpty()) {
      throw new IllegalArgumentException("閰嶇疆ID鍒楄〃涓嶈兘涓虹┖");
    }
    if (status == null || (status != 0 && status != 1)) {
      throw new IllegalArgumentException("鐘舵€佸€兼棤鏁堬紝鍙兘涓?鎴?");
    }

    int result = dataBridgeConfigMapper.batchUpdateStatus(ids, status, updateBy);
    if (result <= 0) {
      throw new RuntimeException("鎵归噺鏇存柊妗ユ帴閰嶇疆鐘舵€佸け璐?);
    }

    log.info("鎵归噺鏇存柊妗ユ帴閰嶇疆鐘舵€侊紝鏁伴噺: {}, 鐘舵€? {}", result, status);
  }

  /** 妫€鏌ュ悕绉版槸鍚﹀瓨鍦?*/
  private boolean isNameExists(String name, Long excludeId) {
    DataBridgeConfig existing = dataBridgeConfigMapper.selectByName(name, excludeId);
    return existing != null;
  }

  /** 楠岃瘉閰嶇疆鐨勫熀鏈瓧娈?*/
  public boolean validateBasicFields(DataBridgeConfig config) {
    if (config == null) {
      return false;
    }

    // 鍩烘湰瀛楁楠岃瘉
    if (config.getName() == null || config.getName().trim().isEmpty()) {
      return false;
    }

    if (config.getSourceScope() == null) {
      return false;
    }

    if (config.getTargetResourceId() == null) {
      return false;
    }

    if (config.getBridgeType() == null) {
      return false;
    }

    if (config.getTemplate() == null || config.getTemplate().trim().isEmpty()) {
      return false;
    }

    return true;
  }
}

