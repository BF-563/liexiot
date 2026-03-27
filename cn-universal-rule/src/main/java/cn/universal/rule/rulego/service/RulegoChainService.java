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

package cn.universal.rule.rulego.service;

import cn.hutool.core.util.RandomUtil;
import cn.universal.common.exception.IoTException;
import cn.universal.persistence.entity.RulegoChain;
import cn.universal.persistence.entity.bo.RulegoChainBO;
import cn.universal.persistence.entity.vo.RulegoChainVO;
import cn.universal.persistence.mapper.RulegoChainMapper;
import cn.universal.rule.rulego.client.RulegoApiClient;
import cn.universal.rule.rulego.model.RulegoApiResponse;
import cn.universal.rule.rulego.model.RulegoChainInfo;
import cn.universal.rule.rulego.model.RulegoSaveRequest;
import cn.universal.rule.rulego.model.RulegoSuccessResponse;
import jakarta.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * rulego瑙勫垯閾炬湇鍔? *
 * @author gitee.com/LiexIoT
 * @since 2025/01/15
 */
@Service
@Slf4j
public class RulegoChainService {

  @Resource private RulegoChainMapper rulegoChainMapper;

  @Resource private RulegoApiClient rulegoApiClient;

  /**
   * 鏌ヨ瑙勫垯閾惧垪琛?   *
   * @param bo 鏌ヨ鏉′欢
   * @return 瑙勫垯閾惧垪琛?   */
  public List<RulegoChainVO> queryRulegoChainList(RulegoChainBO bo) {
    return rulegoChainMapper.selectRulegoChainListByBo(bo);
  }

  /**
   * 鏍规嵁ID鏌ヨ瑙勫垯閾捐鎯?   *
   * @param id 瑙勫垯閾綢D
   * @param creatorId 鍒涘缓浜篒D
   * @return 瑙勫垯閾捐鎯?   */
  public RulegoChainVO queryRulegoChainById(Long id, String creatorId) {
    RulegoChain rulegoChain = rulegoChainMapper.selectByPrimaryKey(id);
    if (rulegoChain == null || !creatorId.equals(rulegoChain.getCreatorId())) {
      throw new IoTException("瑙勫垯閾句笉瀛樺湪鎴栨棤鏉冮檺璁块棶");
    }
    return convertToVO(rulegoChain);
  }

  /**
   * 鏍规嵁rulegoId鏌ヨ瑙勫垯閾捐鎯?   *
   * @param rulegoId rulego瑙勫垯閾綢D
   * @return 瑙勫垯閾捐鎯?   */
  public RulegoChainVO queryRulegoChainByRulegoId(String rulegoId) {
    RulegoChain rulegoChain = rulegoChainMapper.selectByRulegoId(rulegoId);
    if (rulegoChain == null) {
      throw new IoTException("瑙勫垯閾句笉瀛樺湪");
    }
    return convertToVO(rulegoChain);
  }

  /**
   * 淇濆瓨瑙勫垯閾惧熀纭€淇℃伅
   *
   * @param bo 瑙勫垯閾句俊鎭?   * @return 瑙勫垯閾綢D
   */
  @Transactional(rollbackFor = Exception.class)
  public Long saveRulegoChain(RulegoChainBO bo) {
    // 鐢熸垚rulego瑙勫垯閾綢D
    String rulegoId = generateRulegoId(bo.getCreatorId());

    // 璋冪敤rulego API淇濆瓨鍩虹淇℃伅
    RulegoSaveRequest saveRequest = new RulegoSaveRequest();
    saveRequest.setId(rulegoId);
    saveRequest.setName(bo.getChainName());
    saveRequest.setRoot(true);
    saveRequest.setDescription(bo.getDescription());

    try {
      RulegoApiResponse<RulegoSuccessResponse> response =
          rulegoApiClient.saveChainInfo(saveRequest);
      if (response != null && !response.getSuccess()) {
        throw new IoTException("淇濆瓨瑙勫垯閾惧熀纭€淇℃伅澶辫触: " + response.getMessage());
      }
    } catch (Exception e) {
      log.error("璋冪敤rulego API淇濆瓨鍩虹淇℃伅澶辫触", e);
      throw new IoTException("淇濆瓨瑙勫垯閾惧熀纭€淇℃伅澶辫触: " + e.getMessage());
    }

    // 淇濆瓨鍒版暟鎹簱
    RulegoChain rulegoChain = new RulegoChain();
    // 鎵嬪姩澶嶅埗瀛楁锛岄伩鍏峉tring鍒癉ate鐨勭被鍨嬭浆鎹㈤棶棰?    rulegoChain.setId(bo.getId());
    rulegoChain.setRulegoId(rulegoId);
    rulegoChain.setChainName(bo.getChainName());
    rulegoChain.setDescription(bo.getDescription());
    rulegoChain.setCreatorId(bo.getCreatorId());
    rulegoChain.setCreatorName(bo.getCreatorName());
    rulegoChain.setStatus("draft");
    rulegoChain.setDslContent(bo.getDslContent());
    rulegoChain.setCreateTime(new Date());
    rulegoChain.setUpdateTime(new Date());
    rulegoChain.setDeleted(0);

    rulegoChainMapper.insert(rulegoChain);

    log.info("淇濆瓨瑙勫垯閾惧熀纭€淇℃伅鎴愬姛锛宺ulegoId: {}, chainName: {}", rulegoId, bo.getChainName());
    return rulegoChain.getId();
  }

  /**
   * 鏇存柊瑙勫垯閾句俊鎭?   *
   * @param bo 瑙勫垯閾句俊鎭?   * @return 鏄惁鎴愬姛
   */
  @Transactional(rollbackFor = Exception.class)
  public boolean updateRulegoChain(RulegoChainBO bo) {
    RulegoChain existingChain = rulegoChainMapper.selectByPrimaryKey(bo.getId());
    if (existingChain == null || !bo.getCreatorId().equals(existingChain.getCreatorId())) {
      throw new IoTException("瑙勫垯閾句笉瀛樺湪鎴栨棤鏉冮檺璁块棶");
    }

    // 鏇存柊鏁版嵁搴?    RulegoChain updateChain = new RulegoChain();
    // 鎵嬪姩澶嶅埗瀛楁锛岄伩鍏峉tring鍒癉ate鐨勭被鍨嬭浆鎹㈤棶棰?    updateChain.setId(bo.getId());
    updateChain.setRulegoId(bo.getRulegoId());
    updateChain.setChainName(bo.getChainName());
    updateChain.setDescription(bo.getDescription());
    updateChain.setCreatorId(bo.getCreatorId());
    updateChain.setCreatorName(bo.getCreatorName());
    updateChain.setStatus(bo.getStatus());
    updateChain.setDslContent(bo.getDslContent());
    updateChain.setUpdateTime(new Date());

    int result = rulegoChainMapper.updateByPrimaryKeySelective(updateChain);
    return result > 0;
  }

  /**
   * 鍒犻櫎瑙勫垯閾?   *
   * @param id 瑙勫垯閾綢D
   * @param creatorId 鍒涘缓浜篒D
   * @return 鏄惁鎴愬姛
   */
  @Transactional(rollbackFor = Exception.class)
  public boolean deleteRulegoChain(Long id, String creatorId) {
    RulegoChain rulegoChain = rulegoChainMapper.selectByPrimaryKey(id);
    if (rulegoChain == null || !creatorId.equals(rulegoChain.getCreatorId())) {
      throw new IoTException("瑙勫垯閾句笉瀛樺湪鎴栨棤鏉冮檺璁块棶");
    }

    // 璋冪敤rulego API鍒犻櫎瑙勫垯閾?    try {
      RulegoApiResponse<RulegoSuccessResponse> response =
          rulegoApiClient.deleteChain(rulegoChain.getRulegoId());
      if (response != null && !response.getSuccess()) {
        log.warn("璋冪敤rulego API鍒犻櫎瑙勫垯閾惧け璐? {}", response.getMessage());
      }
    } catch (Exception e) {
      log.error("璋冪敤rulego API鍒犻櫎瑙勫垯閾惧け璐?, e);
    }

    // 杞垹闄ゆ暟鎹簱璁板綍
    RulegoChain updateChain = new RulegoChain();
    updateChain.setId(id);
    updateChain.setDeleted(1);
    updateChain.setUpdateTime(new Date());

    int result = rulegoChainMapper.updateByPrimaryKeySelective(updateChain);
    return result > 0;
  }

  /**
   * 閮ㄧ讲瑙勫垯閾?   *
   * @param id 瑙勫垯閾綢D
   * @param creatorId 鍒涘缓浜篒D
   * @return 鏄惁鎴愬姛
   */
  @Transactional(rollbackFor = Exception.class)
  public boolean deployRulegoChain(Long id, String creatorId) {
    RulegoChain rulegoChain = rulegoChainMapper.selectByPrimaryKey(id);
    if (rulegoChain == null || !creatorId.equals(rulegoChain.getCreatorId())) {
      throw new IoTException("瑙勫垯閾句笉瀛樺湪鎴栨棤鏉冮檺璁块棶");
    }

    // 璋冪敤rulego API閮ㄧ讲瑙勫垯閾?    try {
      RulegoApiResponse<RulegoSuccessResponse> response =
          rulegoApiClient.deployChain(rulegoChain.getRulegoId());
      if (response != null && !response.getSuccess()) {
        throw new IoTException("閮ㄧ讲瑙勫垯閾惧け璐? " + response.getMessage());
      }
    } catch (Exception e) {
      log.error("璋冪敤rulego API閮ㄧ讲瑙勫垯閾惧け璐?, e);
      throw new IoTException("閮ㄧ讲瑙勫垯閾惧け璐? " + e.getMessage());
    }

    // 鏇存柊鐘舵€?    RulegoChain updateChain = new RulegoChain();
    updateChain.setId(id);
    updateChain.setStatus("deployed");
    updateChain.setUpdateTime(new Date());

    int result = rulegoChainMapper.updateByPrimaryKeySelective(updateChain);
    return result > 0;
  }

  /**
   * 鍋滄瑙勫垯閾?   *
   * @param id 瑙勫垯閾綢D
   * @param creatorId 鍒涘缓浜篒D
   * @return 鏄惁鎴愬姛
   */
  @Transactional(rollbackFor = Exception.class)
  public boolean stopRulegoChain(Long id, String creatorId) {
    RulegoChain rulegoChain = rulegoChainMapper.selectByPrimaryKey(id);
    if (rulegoChain == null || !creatorId.equals(rulegoChain.getCreatorId())) {
      throw new IoTException("瑙勫垯閾句笉瀛樺湪鎴栨棤鏉冮檺璁块棶");
    }

    // 璋冪敤rulego API鍋滄瑙勫垯閾?    try {
      RulegoApiResponse<RulegoSuccessResponse> response =
          rulegoApiClient.stopChain(rulegoChain.getRulegoId());
      if (response != null && !response.getSuccess()) {
        throw new IoTException("鍋滄瑙勫垯閾惧け璐? " + response.getMessage());
      }
    } catch (Exception e) {
      log.error("璋冪敤rulego API鍋滄瑙勫垯閾惧け璐?, e);
      throw new IoTException("鍋滄瑙勫垯閾惧け璐? " + e.getMessage());
    }

    // 鏇存柊鐘舵€?    RulegoChain updateChain = new RulegoChain();
    updateChain.setId(id);
    updateChain.setStatus("stopped");
    updateChain.setUpdateTime(new Date());

    int result = rulegoChainMapper.updateByPrimaryKeySelective(updateChain);
    return result > 0;
  }

  /**
   * 鍚屾瑙勫垯閾綝SL
   *
   * @param rulegoId rulego瑙勫垯閾綢D
   * @return 鏄惁鎴愬姛
   */
  @Transactional(rollbackFor = Exception.class)
  public boolean syncRulegoChainDsl(String rulegoId) {
    try {
      // 璋冪敤rulego API鑾峰彇瑙勫垯閾捐鎯?      RulegoApiResponse<RulegoChainInfo> response = rulegoApiClient.getChainDetail(rulegoId);
      if (response == null || !response.getSuccess() || response.getData() == null) {
        throw new IoTException("瑙勫垯閾捐鎯呬负绌? " + (response != null ? response.getMessage() : "鍝嶅簲涓虹┖"));
      }

      RulegoChainInfo chainInfo = response.getData();

      // 鏇存柊鏁版嵁搴撲腑鐨凞SL鍐呭
      int result = rulegoChainMapper.updateDslContent(rulegoId, chainInfo.getDsl());
      return result > 0;
    } catch (Exception e) {
      log.error("鍚屾瑙勫垯閾綝SL澶辫触锛宺ulegoId: {}", rulegoId, e);
      throw new IoTException("鍚屾瑙勫垯閾綝SL澶辫触: " + e.getMessage());
    }
  }

  /**
   * 鑾峰彇璁捐鍣║RL
   *
   * @param rulegoId rulego瑙勫垯閾綢D
   * @return 璁捐鍣║RL
   */
  public String getDesignerUrl(String rulegoId) {
    return rulegoApiClient.getDesignerUrl(rulegoId);
  }

  /**
   * 鐢熸垚rulego瑙勫垯閾綢D
   *
   * @return 瑙勫垯閾綢D
   */
  private String generateRulegoId(String userId) {
    return userId + "_" + RandomUtil.randomString(6);
  }

  /**
   * 杞崲涓篤O
   *
   * @param rulegoChain 瀹炰綋瀵硅薄
   * @return VO瀵硅薄
   */
  private RulegoChainVO convertToVO(RulegoChain rulegoChain) {
    RulegoChainVO vo = new RulegoChainVO();

    // 鎵嬪姩澶嶅埗瀛楁锛岄伩鍏岲ate鍒癝tring鐨勭被鍨嬭浆鎹㈤棶棰?    vo.setId(rulegoChain.getId());
    vo.setRulegoId(rulegoChain.getRulegoId());
    vo.setChainName(rulegoChain.getChainName());
    vo.setDescription(rulegoChain.getDescription());
    vo.setCreatorId(rulegoChain.getCreatorId());
    vo.setCreatorName(rulegoChain.getCreatorName());
    vo.setStatus(rulegoChain.getStatus());
    vo.setDslContent(rulegoChain.getDslContent());

    // 鏍煎紡鍖栨棩鏈熷瓧娈?    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    if (rulegoChain.getCreateTime() != null) {
      vo.setCreateTime(sdf.format(rulegoChain.getCreateTime()));
    }
    if (rulegoChain.getUpdateTime() != null) {
      vo.setUpdateTime(sdf.format(rulegoChain.getUpdateTime()));
    }
    if (rulegoChain.getLastSyncTime() != null) {
      vo.setLastSyncTime(sdf.format(rulegoChain.getLastSyncTime()));
    }

    // 璁剧疆鐘舵€佹弿杩?    switch (rulegoChain.getStatus()) {
      case "draft":
        vo.setStatusDesc("鑽夌");
        break;
      case "deployed":
        vo.setStatusDesc("宸查儴缃?);
        break;
      case "stopped":
        vo.setStatusDesc("宸插仠姝?);
        break;
      default:
        vo.setStatusDesc(rulegoChain.getStatus());
    }

    // 璁剧疆璁捐鍣║RL
    vo.setDesignerUrl(getDesignerUrl(rulegoChain.getRulegoId()));

    return vo;
  }
}

