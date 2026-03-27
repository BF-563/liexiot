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

package cn.universal.admin.platform.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.universal.admin.common.service.BaseServiceImpl;
import cn.universal.admin.platform.service.IIoTDeviceGroupService;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.IoTDeviceGroup;
import cn.universal.persistence.entity.IoTDeviceTags;
import cn.universal.persistence.entity.bo.IoTDeviceGroupBO;
import cn.universal.persistence.entity.vo.IoTDeviceGroupVO;
import cn.universal.persistence.mapper.IoTDeviceGroupMapper;
import cn.universal.persistence.mapper.IoTDeviceMapper;
import cn.universal.persistence.mapper.IoTDeviceTagsMapper;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.security.utils.SecurityUtils;
import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 璁惧鍒嗙粍 */
@Service
@Slf4j
public class IoTDeviceGroupServiceImpl extends BaseServiceImpl implements IIoTDeviceGroupService {

  @Resource private IoTDeviceGroupMapper ioTDeviceGroupMapper;

  @Resource private IoTDeviceTagsMapper ioTDeviceTagsMapper;

  @Resource private IoTDeviceMapper ioTDeviceMapper;

  /**
   * 鏌ヨ璁惧鍒嗙粍
   *
   * @param id 璁惧鍒嗙粍ID
   * @return 璁惧鍒嗙粍
   */
  @Override
  public IoTDeviceGroupVO selectDevGroupById(Long id) {
    IoTDeviceGroup ioTDeviceGroup = ioTDeviceGroupMapper.selectDevGroupById(id);
    IoTDeviceGroupVO groupVo = BeanUtil.toBean(ioTDeviceGroup, IoTDeviceGroupVO.class);
    // to do 鑾峰彇褰撳墠鍒嗙粍涓嬬殑璁惧鍒楄〃
    return groupVo;
  }

  /**
   * 鏌ヨ璁惧鍒嗙粍鍒楄〃
   *
   * @return 璁惧鍒嗙粍
   */
  @Override
  public List<IoTDeviceGroupVO> selectDevGroupList() {
    // 鏌ヨ鎵€鏈夎澶囧垎缁?    List<IoTDeviceGroupVO> ioTDeviceGroupVOS =
        ioTDeviceGroupMapper.selectDevGroupList(
            queryIotUser(SecurityUtils.getUnionId()).getUnionId());
    // 鎸夌収鐖秈d鍒嗙粍
    Map<Long, List<IoTDeviceGroupVO>> collect =
        ioTDeviceGroupVOS.stream().collect(Collectors.groupingBy(IoTDeviceGroupVO::getParentId));
    // 鍒涘缓鏍硅妭鐐?    ArrayList<IoTDeviceGroupVO> groupVos = new ArrayList<>();
    IoTDeviceGroupVO ioTDeviceGroupVO =
        IoTDeviceGroupVO.builder().id(0L).groupName("鎵€鏈夌兢缁?).groupLevel(0).build();
    groupVos.add(ioTDeviceGroupVO);
    // 鐢熸垚璁惧鍒嗙粍鏍?    List<IoTDeviceGroupVO> roots = collect.get(0L);
    ioTDeviceGroupVO.setChildren(roots);
    groupTree(roots, collect);
    return groupVos;
  }

  /**
   * 鏂板璁惧鍒嗙粍
   *
   * @param devGroup 璁惧鍒嗙粍
   * @return 缁撴灉
   */
  @Override
  @Transactional
  public AjaxResult<Void> insertDevGroup(IoTDeviceGroupBO devGroup) {
    // 鐖惰妭鐐逛负0
    if (devGroup.getParentId() == 0) {
      IoTDeviceGroup group = BeanUtil.toBean(devGroup, IoTDeviceGroup.class);
      // 鏄惁鏈夊瓙鑺傜偣
      group.setHasChild(0);
      // 灞傜骇
      group.setGroupLevel(1);
      // 鍒涘缓鑰?      group.setCreatorId(queryIotUser(SecurityUtils.getUnionId()).getUnionId());
      // 娣诲姞
      int result = ioTDeviceGroupMapper.insert(group);
      if (result >= 1) {
        return AjaxResult.success();
      }
      return AjaxResult.error("娣诲姞澶辫触");
    }
    // 鑾峰彇鐖朵翰id
    IoTDeviceGroup parentGroup = ioTDeviceGroupMapper.selectDevGroupById(devGroup.getParentId());
    if (parentGroup == null) {
      return AjaxResult.error("鏈幏鍙栧埌鐖剁兢缁?);
    }
    if (parentGroup.getGroupLevel() >= 5) {
      return AjaxResult.error("缇ょ粍灞傜骇宸插埌杈句笂闄?);
    }
    IoTDeviceGroup group = BeanUtil.toBean(devGroup, IoTDeviceGroup.class);
    // 鏄惁鏈夊瓙鑺傜偣
    group.setHasChild(0);
    // 灞傜骇
    group.setGroupLevel(parentGroup.getGroupLevel() + 1);
    // 鍒涘缓鑰?    group.setCreatorId(queryIotUser(SecurityUtils.getUnionId()).getUnionId());
    // 娣诲姞
    int result = ioTDeviceGroupMapper.insert(group);
    if (result >= 1) {
      // 鏇存柊鐖惰妭鐐?      if (parentGroup.getHasChild() == 0) {
        parentGroup.setHasChild(1);
        ioTDeviceGroupMapper.updateDevGroup(parentGroup);
      }
      return AjaxResult.success();
    }
    return AjaxResult.error("娣诲姞澶辫触");
  }

  /**
   * 淇敼璁惧鍒嗙粍
   *
   * @param devGroup 璁惧鍒嗙粍
   * @return 缁撴灉
   */
  @Override
  public int updateDevGroup(IoTDeviceGroupBO devGroup) {
    IoTDeviceGroup group = BeanUtil.toBean(devGroup, IoTDeviceGroup.class);
    return ioTDeviceGroupMapper.updateDevGroup(group);
  }

  /**
   * 鍒犻櫎璁惧鍒嗙粍淇℃伅
   *
   * @param id 璁惧鍒嗙粍ID
   * @return 缁撴灉
   */
  @Override
  @Transactional
  public AjaxResult<Void> deleteDevGroupById(Long id) {
    // 鏌ヨ鍒嗙粍鐨勫瓙闆?    int total = ioTDeviceGroupMapper.queryChildrenCountById(id);
    if (total >= 1) {
      return AjaxResult.error("瀛樺湪瀛愬垎缁勶紝鏃犳硶鍒犻櫎");
    }
    // 鍒嗙粍褰撳墠鏈夎澶囨棤娉曡鍒犻櫎
    int devCount = ioTDeviceTagsMapper.selectDevIds(String.valueOf(id));
    if (devCount > 0) {
      return AjaxResult.error("鍒嗙粍涓嬬粦瀹氭湁璁惧锛屾棤娉曞垹闄?);
    }
    // 鑾峰彇褰撳墠鍒嗙粍瀹炰緥
    IoTDeviceGroup ioTDeviceGroup = ioTDeviceGroupMapper.selectDevGroupById(id);
    // 鍒犻櫎褰撳墠鍒嗙粍
    int result = ioTDeviceGroupMapper.deleteDevGroupById(id);
    if (result >= 1) {
      // 浜у嚭褰撳墠鍒嗙粍
      int count = ioTDeviceGroupMapper.queryChildrenCountById(ioTDeviceGroup.getParentId());
      // 娓呴櫎鍒嗙粍涓凡鍒犻櫎鐨勮澶?      ioTDeviceTagsMapper.deleteByValueId(String.valueOf(id));
      // 濡傛灉鐖跺瓙闆嗕负0锛屾洿鏀圭姸鎬?      if (count == 0) {
        ioTDeviceGroupMapper.updateDevGroup(
            IoTDeviceGroup.builder().id(ioTDeviceGroup.getParentId()).hasChild(0).build());
      }
      return AjaxResult.success();
    }
    return AjaxResult.error("娣诲姞澶辫触");
  }

  /**
   * 缁戝畾璁惧鍒板垎缁?iot_dev_action
   *
   * @param devGroup
   * @return
   */
  @Override
  @CacheEvict(
      cacheNames = {
        "iot_dev_instance_bo",
        "iot_dev_metadata_bo",
        "iot_dev_shadow_bo",
        "iot_dev_action",
        "selectDevCount",
        "iot_dev_product_list",
        "iot_product_device"
      },
      allEntries = true)
  public AjaxResult<Void> bindDevToGroup(IoTDeviceGroupBO devGroup) {
    // 鍒ゆ柇鍒嗙粍鏄惁瀛樺湪
    Long groupId = devGroup.getId();
    if (groupId == null) {
      return AjaxResult.error("鍒嗙粍搴忓彿涓嶈兘涓虹┖");
    }
    IoTDeviceGroup group = ioTDeviceGroupMapper.selectDevGroupById(groupId);
    if (group == null) {
      return AjaxResult.error("瑕佺粦瀹氱殑鍒嗙粍涓嶅瓨鍦?);
    }
    // 鑾峰彇璁惧id闆嗗悎; 娓呴櫎宸茬粡娣诲姞鍒版鍒嗙粍鐨勮澶噄d
    ArrayList<String> devIdsNewOne = new ArrayList<>();
    ArrayList<IoTDeviceTags> ioTDeviceTags = new ArrayList<>();
    StringBuffer successMsg = new StringBuffer();
    StringBuffer errorMsg = new StringBuffer();
    errorMsg.append("璁惧缁戝畾鍒嗙粍鏁拌秴杩?0涓紝");
    successMsg.append("缁戝畾鎴愬姛; 璁惧缁戝畾鍒嗙粍鏁拌秴杩?0涓紝");
    List<String> oldIotIds = Arrays.asList(devGroup.getDevIds());
    for (String iotId : oldIotIds) {
      IoTDeviceTags one =
          ioTDeviceTagsMapper.selectOne(
              IoTDeviceTags.builder().iotId(iotId).value(String.valueOf(groupId)).build());
      if (one == null) {
        devIdsNewOne.add(iotId);
      }
    }
    if (devIdsNewOne.size() == 0) {
      return AjaxResult.success("璁惧宸茬粦瀹氬湪璇ュ垎缁勪笅");
    }
    // 娓呴櫎瓒呰繃鎴栫瓑浜?0涓垎缁勭殑璁惧
    for (String iotId : devIdsNewOne) {
      int count = ioTDeviceGroupMapper.queryDevCountBindGroup(iotId, SecurityUtils.getUnionId());
      HashMap<String, Object> map = new HashMap<>();
      map.put("iot_id", iotId);
      IoTDeviceDTO deviceDTO = ioTDeviceMapper.selectIoTDeviceBO(map);
      if (deviceDTO == null) {
        log.warn("璁惧涓嶅瓨鍦?璺宠繃缂栫粍");
        continue;
      }
      if (count < 10) {
        ioTDeviceTags.add(
            IoTDeviceTags.builder()
                .iotId(iotId)
                .name(group.getGroupName())
                .productKey(deviceDTO.getProductKey())
                .deviceId(deviceDTO.getDeviceId())
                .type("devGroup")
                .key("devGroup")
                .value(String.valueOf(groupId))
                .build());
      } else {
        successMsg.append(deviceDTO.getDeviceName() + "銆?);
        errorMsg.append(deviceDTO.getDeviceName() + "銆?);
      }
    }
    if (ioTDeviceTags.size() == 0) {
      errorMsg.append("璁惧鏃犳硶琚粦瀹?);
      return AjaxResult.error(errorMsg.toString());
    }
    // 娣诲姞
    int i = ioTDeviceTagsMapper.insertList(ioTDeviceTags);
    if (i >= 1) {
      if (devIdsNewOne.size() == ioTDeviceTags.size()) {
        return AjaxResult.success("缁戝畾鎴愬姛");
      } else {
        successMsg.append("璁惧鏃犳硶琚粦瀹?);
        return AjaxResult.success(successMsg.toString());
      }
    }

    return AjaxResult.error("缁戝畾澶辫触");
  }

  /**
   * 鏍规嵁鍒嗙粍id鏌ヨ鍒嗙粍涓嬬殑鎵€鏈夎澶?   *
   * @param groupId
   * @return
   */
  @Override
  public List<IoTDevice> selectDevInstanceListByGroupId(String groupId) {
    List<IoTDevice> ioTDevices = ioTDeviceMapper.selectDevListByIds(groupId);
    return ioTDevices;
  }

  /**
   * 璁惧瑙ｇ粦
   *
   * @param groupId 鍒嗙粍id
   * @param devId 璁惧id
   * @return
   */
  @Override
  @Transactional
  @CacheEvict(
      cacheNames = {
        "iot_dev_instance_bo",
        "iot_dev_metadata_bo",
        "iot_dev_shadow_bo",
        "iot_dev_action",
        "selectDevCount",
        "iot_dev_product_list",
        "iot_product_device"
      },
      allEntries = true)
  public AjaxResult<Void> unBindDevByGroupId(String groupId, String[] devId) {
    for (int i = 0; i < devId.length; i++) {
      ioTDeviceTagsMapper.delete(IoTDeviceTags.builder().iotId(devId[i]).value(groupId).build());
    }
    return AjaxResult.success();
  }

  /** 鐢熸垚璁惧鍒嗙粍鍒楄〃 */
  private void groupTree(
      List<IoTDeviceGroupVO> ioTDeviceGroupVO, Map<Long, List<IoTDeviceGroupVO>> groups) {
    if (ioTDeviceGroupVO == null) {
      return;
    }
    for (int i = 0; i < ioTDeviceGroupVO.size(); i++) {
      if (ioTDeviceGroupVO.get(i).getHasChild() == 1) {
        List<IoTDeviceGroupVO> devGroups = groups.get(ioTDeviceGroupVO.get(i).getId());
        ioTDeviceGroupVO.get(i).setChildren(devGroups);
        groupTree(devGroups, groups);
      }
    }
    return;
  }
}

