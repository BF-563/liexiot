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

package cn.universal.admin.system.service.impl;

import cn.hutool.core.lang.Validator;
import cn.universal.admin.system.service.ISysRoleService;
import cn.universal.common.annotation.DataScope;
import cn.universal.common.constant.IoTUserConstants;
import cn.universal.common.exception.IoTException;
import cn.universal.persistence.entity.admin.SysRole;
import cn.universal.persistence.entity.admin.SysRoleMenu;
import cn.universal.persistence.entity.admin.SysUserRole;
import cn.universal.persistence.mapper.admin.SysRoleMapper;
import cn.universal.persistence.mapper.admin.SysRoleMenuMapper;
import cn.universal.persistence.mapper.admin.SysUserRoleMapper;
import cn.universal.security.utils.SecurityUtils;
import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import tk.mybatis.mapper.entity.Example;

/** 瑙掕壊 涓氬姟灞傚鐞?@Author ruoyi */
@Service
public class SysRoleServiceImpl implements ISysRoleService {

  @Resource private SysRoleMenuMapper roleMenuMapper;

  @Resource private SysUserRoleMapper userRoleMapper;
  @Resource private SysRoleMapper roleMapper;

  @Override
  //  @DataScope(alias = "ur", created = "r.create_by")
  public List<SysRole> selectPageRoleList(SysRole role) {
    return roleMapper.selectRoleList(role);
  }

  /**
   * 鏍规嵁鏉′欢鍒嗛〉鏌ヨ瑙掕壊鏁版嵁
   *
   * @param role 瑙掕壊淇℃伅
   * @return 瑙掕壊鏁版嵁闆嗗悎淇℃伅
   */
  @Override
  @DataScope(alias = "ur", created = "r.create_by")
  public List<SysRole> selectRoleList(SysRole role) {
    return roleMapper.selectRoleList(role);
  }

  /**
   * 鏍规嵁鐢ㄦ埛ID鏌ヨ瑙掕壊
   *
   * @param unionId 鐢ㄦ埛unionId
   * @return 瑙掕壊鍒楄〃
   */
  @Override
  public List<SysRole> selectRolesByUnionId(String unionId) {
    List<SysRole> userRoles = roleMapper.selectRolePermissionByUnionId(unionId);
    List<SysRole> roles = roleMapper.selectRolePermissionByUnionId(SecurityUtils.getUnionId());
    if (CollectionUtils.isEmpty(roles) || roles.get(0).getRoleId() == 1) {
      roles = roleMapper.selectAll();
    }
    for (SysRole role : roles) {
      for (SysRole userRole : userRoles) {
        if (role.getRoleId().longValue() == userRole.getRoleId().longValue()) {
          role.setFlag(true);
        }
      }
    }
    return roles;
  }

  /**
   * 鏍规嵁鐢ㄦ埛ID鏌ヨ鏉冮檺
   *
   * @param unionId 鐢ㄦ埛unionId
   * @return 鏉冮檺鍒楄〃
   */
  @Override
  public Set<String> selectRolePermissionByUnionId(String unionId) {
    List<SysRole> perms = roleMapper.selectRolePermissionByUnionId(unionId);
    Set<String> permsSet = new HashSet<>();
    for (SysRole perm : perms) {
      if (Validator.isNotNull(perm)) {
        permsSet.addAll(Arrays.asList(perm.getRoleKey().trim().split(",")));
      }
    }
    return permsSet;
  }

  /**
   * 鏌ヨ鎵€鏈夎鑹?   *
   * @return 瑙掕壊鍒楄〃
   */
  @Override
  public List<SysRole> selectRoleAll() {
    return roleMapper.selectRoleList(new SysRole());
  }

  /**
   * 鏍规嵁鐢ㄦ埛ID鑾峰彇瑙掕壊閫夋嫨妗嗗垪琛?   *
   * @param unionId 鐢ㄦ埛unionId
   * @return 閫変腑瑙掕壊ID鍒楄〃
   */
  @Override
  public List<Long> selectRoleListByUnionId(String unionId) {
    return roleMapper.selectRoleListByUnionId(unionId);
  }

  /**
   * 閫氳繃瑙掕壊ID鏌ヨ瑙掕壊
   *
   * @param roleId 瑙掕壊ID
   * @return 瑙掕壊瀵硅薄淇℃伅
   */
  @Override
  public SysRole selectRoleById(Long roleId) {
    return roleMapper.selectByPrimaryKey(roleId);
  }

  /**
   * 鏍￠獙瑙掕壊鍚嶇О鏄惁鍞竴
   *
   * @param role 瑙掕壊淇℃伅
   * @return 缁撴灉
   */
  @Override
  public String checkRoleNameUnique(SysRole role) {
    Long roleId = Validator.isNull(role.getRoleId()) ? -1L : role.getRoleId();
    Example ex = new Example(SysRole.class);
    ex.createCriteria().andEqualTo("roleName", role.getRoleName());
    List<SysRole> roles = roleMapper.selectByExample(ex);
    //    List<SysRole> roles = roleMapper
    //        .selectRoleList(SysRole.builder().roleName(role.getRoleName()).build());
    if (!CollectionUtils.isEmpty(roles)
        && roles.get(0).getRoleId().longValue() != roleId.longValue()) {
      return IoTUserConstants.NOT_UNIQUE;
    }
    return IoTUserConstants.UNIQUE;
  }

  /**
   * 鏍￠獙瑙掕壊鏉冮檺鏄惁鍞竴
   *
   * @param role 瑙掕壊淇℃伅
   * @return 缁撴灉
   */
  @Override
  public String checkRoleKeyUnique(SysRole role) {
    Long roleId = Validator.isNull(role.getRoleId()) ? -1L : role.getRoleId();
    Example ex = new Example(SysRole.class);
    ex.createCriteria().andEqualTo("roleKey", role.getRoleKey());
    List<SysRole> roles = roleMapper.selectByExample(ex);
    if (!CollectionUtils.isEmpty(roles)
        && roles.get(0).getRoleId().longValue() != roleId.longValue()) {
      return IoTUserConstants.NOT_UNIQUE;
    }
    return IoTUserConstants.UNIQUE;
  }

  /**
   * 鏍￠獙瑙掕壊鏄惁鍏佽鎿嶄綔
   *
   * @param role 瑙掕壊淇℃伅
   */
  @Override
  public void checkRoleAllowed(SysRole role) {
    if (Validator.isNotNull(role.getRoleId()) && role.isAdmin()) {
      throw new IoTException("涓嶅厑璁告搷浣滆秴绾х鐞嗗憳瑙掕壊");
    }
  }

  /**
   * 閫氳繃瑙掕壊ID鏌ヨ瑙掕壊浣跨敤鏁伴噺
   *
   * @param roleId 瑙掕壊ID
   * @return 缁撴灉
   */
  @Override
  public int countUserRoleByRoleId(Long roleId) {
    // 褰撳墠鐢ㄦ埛锛侊紒锛侊紒锛侊紒锛侊紒锛侊紒锛侊紒锛侊紒锛侊紒锛侊紒锛侊紒锛侊紒锛侊紒锛侊紒锛侊紒锛侊紒
    //    Long userId = SecurityUtils.getLoginUser().getUser().getUserId();
    Example ex = new Example(SysUserRole.class);
    ex.createCriteria().andEqualTo("roleId", roleId);
    return userRoleMapper.selectCountByExample(ex);
    //            .andNotEqualTo("userId", userId));
  }

  /**
   * 鏂板淇濆瓨瑙掕壊淇℃伅
   *
   * @param role 瑙掕壊淇℃伅
   * @return 缁撴灉
   */
  @Override
  @Transactional
  public int insertRole(SysRole role) {
    // 鏂板瑙掕壊淇℃伅
    role.setDataScope("4");
    role.setCreateTime(new Date());
    roleMapper.insertUseGeneratedKeys(role);
    return insertRoleMenu(role);
  }

  /**
   * 淇敼淇濆瓨瑙掕壊淇℃伅
   *
   * @param role 瑙掕壊淇℃伅
   * @return 缁撴灉
   */
  @Override
  @Transactional
  public int updateRole(SysRole role) {
    // 淇敼瑙掕壊淇℃伅
    role.setUpdateTime(new Date());
    roleMapper.updateByPrimaryKey(role);
    // 鍒犻櫎瑙掕壊涓庤彍鍗曞叧鑱?    Example ex = new Example(SysRoleMenu.class);
    ex.createCriteria().andEqualTo("roleId", role.getRoleId());
    roleMenuMapper.deleteByExample(ex);
    return insertRoleMenu(role);
  }

  /**
   * 淇敼瑙掕壊鐘舵€?   *
   * @param role 瑙掕壊淇℃伅
   * @return 缁撴灉
   */
  @Override
  public int updateRoleStatus(SysRole role) {
    return roleMapper.updateByPrimaryKey(role);
  }

  /**
   * 淇敼鏁版嵁鏉冮檺淇℃伅
   *
   * @param role 瑙掕壊淇℃伅
   * @return 缁撴灉
   */
  //  @Override
  //  @Transactional
  //  public int authDataScope(SysRole role) {
  //    // 淇敼瑙掕壊淇℃伅
  //    roleMapper.updateByPrimaryKey(role);
  //    // 鍒犻櫎瑙掕壊涓庨儴闂ㄥ叧鑱?  //    roleDeptMapper
  //        .delete(new LambdaQueryWrapper<SysRoleDept>().eq(SysRoleDept::getRoleId,
  // role.getRoleId()));
  //    // 鏂板瑙掕壊鍜岄儴闂ㄤ俊鎭紙鏁版嵁鏉冮檺锛?  //    return insertRoleDept(role);
  //  }

  /**
   * 鏂板瑙掕壊鑿滃崟淇℃伅
   *
   * @param role 瑙掕壊瀵硅薄
   */
  public int insertRoleMenu(SysRole role) {
    int rows = 1;
    // 鏂板鐢ㄦ埛涓庤鑹茬鐞?    List<SysRoleMenu> list = new ArrayList<SysRoleMenu>();
    for (Long menuId : role.getMenuIds()) {
      SysRoleMenu rm = new SysRoleMenu();
      rm.setRoleId(role.getRoleId());
      rm.setMenuId(menuId);
      list.add(rm);
    }
    if (list.size() > 0) {
      rows = roleMenuMapper.insertList(list);
    }
    return rows;
  }

  /**
   * 鏂板瑙掕壊閮ㄩ棬淇℃伅(鏁版嵁鏉冮檺)
   *
   * @param role 瑙掕壊瀵硅薄
   */
  //  public int insertRoleDept(SysRole role) {
  //    int rows = 1;
  //    // 鏂板瑙掕壊涓庨儴闂紙鏁版嵁鏉冮檺锛夌鐞?  //    List<SysRoleDept> list = new ArrayList<SysRoleDept>();
  //    for (Long deptId : role.getDeptIds()) {
  //      SysRoleDept rd = new SysRoleDept();
  //      rd.setRoleId(role.getRoleId());
  //      rd.setDeptId(deptId);
  //      list.add(rd);
  //    }
  //    if (list.size() > 0) {
  //      rows = roleDeptMapper.insertAll(list);
  //    }
  //    return rows;
  //  }

  /**
   * 閫氳繃瑙掕壊ID鍒犻櫎瑙掕壊
   *
   * @param roleId 瑙掕壊ID
   * @return 缁撴灉
   */
  @Override
  @Transactional
  public int deleteRoleById(Long roleId) {
    // 鍒犻櫎瑙掕壊涓庤彍鍗曞叧鑱?    roleMenuMapper.deleteByPrimaryKey(roleId);
    // 鍒犻櫎瑙掕壊涓庨儴闂ㄥ叧鑱?    //    roleDeptMapper.delete(new LambdaQueryWrapper<SysRoleDept>().eq(SysRoleDept::getRoleId,
    // roleId));
    return roleMapper.deleteByPrimaryKey(roleId);
  }

  /**
   * 鎵归噺鍒犻櫎瑙掕壊淇℃伅
   *
   * @param roleIds 闇€瑕佸垹闄ょ殑瑙掕壊ID
   * @return 缁撴灉
   */
  @Override
  @Transactional
  public int deleteRoleByIds(Long[] roleIds) {
    for (Long roleId : roleIds) {
      checkRoleAllowed(new SysRole(roleId));
      SysRole role = selectRoleById(roleId);
      if (countUserRoleByRoleId(roleId) > 0) {
        throw new IoTException(String.format("%1$s宸插垎閰?涓嶈兘鍒犻櫎", role.getRoleName()));
      }
    }
    List<Long> ids = Arrays.asList(roleIds);
    String ids1 = ids.stream().map(Object::toString).collect(Collectors.joining(","));
    // 鍒犻櫎瑙掕壊涓庤彍鍗曞叧鑱?    Example ex = new Example(SysRoleMenu.class);
    ex.createCriteria().andIn("roleId", ids);
    roleMenuMapper.deleteByExample(ex);
    // 鍒犻櫎瑙掕壊涓庨儴闂ㄥ叧鑱?    //    roleDeptMapper.delete(new LambdaQueryWrapper<SysRoleDept>().in(SysRoleDept::getRoleId,
    // ids));
    return roleMapper.deleteByIds(ids1);
  }

  /**
   * 鍙栨秷鎺堟潈鐢ㄦ埛瑙掕壊
   *
   * @param userRole 鐢ㄦ埛鍜岃鑹插叧鑱斾俊鎭?   * @return 缁撴灉
   */
  @Override
  public int deleteAuthUser(SysUserRole userRole) {
    return userRoleMapper.delete(
        SysUserRole.builder().unionId(userRole.getUnionId()).roleId(userRole.getRoleId()).build());
  }

  /**
   * 鎵归噺鍙栨秷鎺堟潈鐢ㄦ埛瑙掕壊
   *
   * @param roleId 瑙掕壊ID
   * @param unionIds 闇€瑕佸彇娑堟巿鏉冪殑鐢ㄦ埛鏁版嵁ID
   * @return 缁撴灉
   */
  @Override
  public int deleteAuthUsers(Long roleId, String[] unionIds) {
    Example ex = new Example(SysUserRole.class);
    ex.createCriteria().andEqualTo("roleId", roleId).andIn("unionId", Arrays.asList(unionIds));
    return userRoleMapper.deleteByExample(ex);
  }

  /**
   * 鎵归噺閫夋嫨鎺堟潈鐢ㄦ埛瑙掕壊
   *
   * @param roleId 瑙掕壊ID
   * @param unionIds 闇€瑕佸垹闄ょ殑鐢ㄦ埛鏁版嵁ID
   * @return 缁撴灉
   */
  @Override
  public int insertAuthUsers(Long roleId, String[] unionIds) {
    // 鏂板鐢ㄦ埛涓庤鑹茬鐞?    int rows = 1;
    List<SysUserRole> list = new ArrayList<SysUserRole>();
    for (String unionId : unionIds) {
      SysUserRole ur = new SysUserRole();
      ur.setUnionId(unionId);
      ur.setRoleId(roleId);
      list.add(ur);
    }
    if (list.size() > 0) {
      rows = userRoleMapper.insertList(list);
    }
    return rows;
  }

  @Override
  public String selectUserRoleGroup(String unionId) {
    List<SysRole> list = roleMapper.selectRolePermissionByUnionId(unionId);
    if (CollectionUtils.isEmpty(list)) {
      return "";
    }
    return list.stream().map(SysRole::getRoleName).collect(Collectors.joining(","));
  }
}

