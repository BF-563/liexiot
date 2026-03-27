/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 鏈枃浠剁敱 gitee.com/LiexIoT 寮€鍙戝苟鎷ユ湁鐗堟潈锛屾湭缁忔巿鏉冧弗绂佹搮鑷晢鐢ㄣ€佸鍒舵垨浼犳挱銆? *
 * @Author: gitee.com/LiexIoT
 *
 * @Email: wo8335224@gmail.com
 *
 * @Wechat: outlookFil
 *
 *
 */

package cn.universal.security.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.IdUtil;
import cn.universal.common.constant.IoTUserConstants;
import cn.universal.common.exception.IoTException;
import cn.universal.common.utils.StringUtils;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.admin.SysUserRole;
import cn.universal.persistence.entity.bo.IoTUserBO;
import cn.universal.persistence.mapper.IoTDeviceMapper;
import cn.universal.persistence.mapper.IoTUserMapper;
import cn.universal.persistence.mapper.admin.SysUserRoleMapper;
import cn.universal.security.service.IoTUserService;
import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import tk.mybatis.mapper.entity.Example;

/** 鐢ㄦ埛 涓氬姟灞傚鐞?@Author ruoyi */
@Slf4j
@Service
public class IoTUserServiceImpl implements IoTUserService {

  @Resource private IoTUserMapper iotUserMapper;
  @Resource private SysUserRoleMapper userRoleMapper;
  // @Resource
  // private OauthClientDetailsMapper oauthClientDetailsMapper;
  @Resource private IoTDeviceMapper ioTDeviceMapper;

  @Override
  // @DataScope(alias = "", created = "u.create_by")
  public List<IoTUser> selectUserList(IoTUser user) {
    return iotUserMapper.selectList(user);
  }

  @Override
  public IoTUser selectUserById(Long userId) {
    return iotUserMapper.selectByPrimaryKey(userId);
  }

  @Override
  public IoTUser selectUserByMobile(String mobile) {
    return iotUserMapper.selectUserByMobile(mobile);
  }

  @Override
  @Cacheable(cacheNames = "iot_user_info", key = "#unionId", unless = "#result == null")
  public IoTUser selectUserByUnionId(String unionId) {
    Example ex = new Example(IoTUser.class);
    ex.createCriteria().andEqualTo("unionId", unionId).andEqualTo("deleted", 0);
    return iotUserMapper.selectOneByExample(ex);
  }

  /**
   * 鏍规嵁鏉′欢鍒嗛〉鏌ヨ宸插垎閰嶇敤鎴疯鑹插垪琛?   *
   * @param user 鐢ㄦ埛淇℃伅
   * @return 鐢ㄦ埛淇℃伅闆嗗悎淇℃伅
   */
  @Override
  public List<IoTUser> selectAllocatedList(IoTUserBO user) {
    return iotUserMapper.selectAllocatedList(user);
  }

  /**
   * 鏍规嵁鏉′欢鍒嗛〉鏌ヨ鏈垎閰嶇敤鎴疯鑹插垪琛?   *
   * @param user 鐢ㄦ埛淇℃伅
   * @return 鐢ㄦ埛淇℃伅闆嗗悎淇℃伅
   */
  @Override
  public List<IoTUser> selectUnallocatedList(IoTUserBO user) {
    return iotUserMapper.selectUnallocatedList(user);
  }

  @Override
  public IoTUser queryOne(IoTUser iotUser) {
    return iotUserMapper.selectOne(iotUser);
  }

  @Override
  @Cacheable(cacheNames = "selectUserByUserName", key = "#userName", unless = "#result == null")
  public IoTUser selectUserByUserName(String userName) {
    Example ex = new Example(IoTUser.class);
    ex.createCriteria().andEqualTo("username", userName).andEqualTo("deleted", 0);
    return iotUserMapper.selectOneByExample(ex);
  }

  @Override
  public String checkUserNameUnique(IoTUser user) {
    Long userId = StringUtils.isNull(user.getId()) ? -1L : user.getId();
    // unionId蹇呴』鍞竴 鏂板鏄痷nionId涓簎srname
    List<IoTUser> users =
        iotUserMapper.selectList(IoTUser.builder().unionId(user.getUsername()).build());
    if (!CollectionUtils.isEmpty(users) && users.get(0).getId().longValue() != userId.longValue()) {
      return IoTUserConstants.NOT_UNIQUE;
    }
    return IoTUserConstants.UNIQUE;
  }

  @Override
  public String checkPhoneUnique(IoTUser user) {
    Long userId = StringUtils.isNull(user.getId()) ? -1L : user.getId();
    List<IoTUser> users =
        iotUserMapper.selectList(IoTUser.builder().mobile(user.getMobile()).build());
    if (!CollectionUtils.isEmpty(users) && users.get(0).getId().longValue() != userId.longValue()) {
      return IoTUserConstants.NOT_UNIQUE;
    }
    return IoTUserConstants.UNIQUE;
  }

  /**
   * 鏍￠獙鐢ㄦ埛鏄惁鍏佽鎿嶄綔
   *
   * @param user 鐢ㄦ埛淇℃伅
   */
  @Override
  public void checkUserAllowed(IoTUser user) {
    if (Validator.isNotNull(user.getId()) && user.isAdmin()) {
      throw new IoTException("涓嶅厑璁告搷浣滆秴绾х鐞嗗憳鐢ㄦ埛");
    }
  }

  @Override
  @Transactional
  public int insertUser(IoTUserBO userbo) {
    userbo.setId(IdUtil.getSnowflake().nextId());
    IoTUser iotUser = BeanUtil.toBean(userbo, IoTUser.class);
    int rows = iotUserMapper.insert(iotUser);
    insertUserRole(userbo);
    return rows;
  }

  @Override
  @CacheEvict(
      cacheNames = {"iot_user_info"},
      key = "#userbo.unionId",allEntries = true)
  @Transactional
  public int updateUser(IoTUserBO userbo) {
    IoTUser iotUser = BeanUtil.toBean(userbo, IoTUser.class);
    if (iotUser.getPassword() == null || "".equals(iotUser.getPassword())) {
      iotUser.setPassword(null);
      deleteUserRoleByUnionId(userbo);
      insertUserRole(userbo);
    }
    return iotUserMapper.updateByPrimaryKeySelective(iotUser);
  }

  @Override
  @CacheEvict(
      cacheNames = {"iot_user_info"},
      key = "#iotUser.unionId",allEntries = true)
  public void updateUserById(IoTUser iotUser) {
    iotUserMapper.updateByPrimaryKeySelective(iotUser);
  }

  @Override
  public int deleteUserById(Long userId) {
    return iotUserMapper.deleteByPrimaryKey(userId);
  }

  @Override
  public int deleteUserByIds(Long[] userIds) {
    String ids = "";
    for (int i = 0; i < userIds.length; i++) {
      checkUserAllowed(new IoTUser(userIds[i]));
      if (i == 0) {
        ids = ids + userIds[i];
      } else {
        ids = ids + "," + userIds[i];
      }
    }

    List<IoTUser> list = iotUserMapper.selectByIds(ids);
    String[] unionIds =
        list.stream()
            .map(IoTUser::getUnionId)
            .collect(Collectors.toList())
            .toArray(new String[list.size()]);
    Example ex = new Example(IoTDevice.class);
    ex.createCriteria().andIn("creatorId", Arrays.asList(unionIds));
    int count = ioTDeviceMapper.selectCountByExample(ex);
    if (count > 0) {
      throw new IoTException("璇ヨ处鍙蜂笅瀛樺湪璁惧锛屼笉鍏佽鍒犻櫎锛?);
    }
    userRoleMapper.deleteUserRoleByUserIds(unionIds);
    return iotUserMapper.deleteByIds(ids);
  }

  /**
   * 鏂板鐢ㄦ埛瑙掕壊淇℃伅
   *
   * @param user 鐢ㄦ埛瀵硅薄
   */
  public void insertUserRole(IoTUserBO user) {
    Long[] roles = user.getRoleIds();
    if (StringUtils.isNotNull(roles)) {
      // 澧炲姞鐢ㄦ埛涓庤鑹?      List<SysUserRole> list = new ArrayList<SysUserRole>();
      for (Long roleId : roles) {
        SysUserRole ur = new SysUserRole();
        ur.setUnionId(user.getUnionId());
        ur.setRoleId(roleId);
        list.add(ur);
      }
      if (list.size() > 0) {
        userRoleMapper.insertList(list);
      }
    }
  }

  /**
   * 鍒犻櫎鐢ㄦ埛瑙掕壊淇℃伅
   *
   * @param ioTUserBO 鐢ㄦ埛瀵硅薄
   */
  public void deleteUserRoleByUnionId(IoTUserBO ioTUserBO) {
    if (ioTUserBO.getRoleIds() != null) {
      Example ex = new Example(SysUserRole.class);
      ex.createCriteria().andEqualTo("unionId", ioTUserBO.getUnionId());
      userRoleMapper.deleteByExample(ex);
    }
  }

  /**
   * 鐢ㄦ埛鎺堟潈瑙掕壊
   *
   * @param unionId 鐢ㄦ埛ID
   * @param roleIds 瑙掕壊缁?   */
  @Override
  @Transactional
  public void insertUserAuth(String unionId, Long[] roleIds) {
    Example ex = new Example(SysUserRole.class);
    ex.createCriteria().andEqualTo("unionId", unionId);
    userRoleMapper.deleteByExample(ex);
    insertUserRole(IoTUserBO.builder().unionId(unionId).roleIds(roleIds).build());
  }
}

