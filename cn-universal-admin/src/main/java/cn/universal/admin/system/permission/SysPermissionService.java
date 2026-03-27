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

package cn.universal.admin.system.permission;

import cn.universal.admin.system.service.ISysMenuService;
import cn.universal.admin.system.service.ISysRoleService;
import cn.universal.persistence.entity.IoTUser;
import java.util.HashSet;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/** 鐢ㄦ埛鏉冮檺澶勭悊鏈嶅姟 */
@Component
public class SysPermissionService {

  @Autowired private ISysRoleService roleService;

  @Autowired private ISysMenuService menuService;

  /** 鑾峰彇瑙掕壊鏁版嵁鏉冮檺 */
  public Set<String> getRolePermission(IoTUser user) {
    Set<String> roles = new HashSet<String>();
    // 绠＄悊鍛樻嫢鏈夋墍鏈夋潈闄?    if (user.isAdmin()) {
      roles.add("admin");
    } else {
      roles.addAll(roleService.selectRolePermissionByUnionId(user.getUnionId()));
    }
    return roles;
  }

  /**
   * 鑾峰彇鑿滃崟鏁版嵁鏉冮檺
   *
   * @param user 鐢ㄦ埛淇℃伅
   * @return 鑿滃崟鏉冮檺淇℃伅
   */
  public Set<String> getMenuPermission(IoTUser user) {
    Set<String> perms = new HashSet<String>();
    if (user.isAdmin()) {
      perms.add("*:*:*");
    } else {
      perms.addAll(menuService.selectMenuPermsByUserId(user.getUnionId()));
    }
    return perms;
  }
}

