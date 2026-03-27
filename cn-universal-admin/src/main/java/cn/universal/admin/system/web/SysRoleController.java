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

package cn.universal.admin.system.web;

import cn.hutool.core.util.ObjectUtil;
import cn.universal.admin.common.utils.ExcelUtil;
import cn.universal.admin.system.service.ISysRoleService;
import cn.universal.common.annotation.Log;
import cn.universal.common.constant.IoTUserConstants;
import cn.universal.common.enums.BusinessType;
import cn.universal.common.exception.IoTException;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.admin.SysRole;
import cn.universal.persistence.entity.admin.SysUserRole;
import cn.universal.persistence.entity.bo.IoTUserBO;
import cn.universal.persistence.page.TableDataInfo;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.security.BaseController;
import cn.universal.security.service.IoTUserService;
import cn.universal.security.utils.SecurityUtils;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 瑙掕壊淇℃伅 @Author ruoyi */
@RestController
@RequestMapping("admin/system/role")
public class SysRoleController extends BaseController {

  @Autowired private ISysRoleService roleService;

  @Autowired private IoTUserService ioTUserService;

  @GetMapping("/list")
  public TableDataInfo list(SysRole role) {
    if (!ioTUserService.selectUserByUnionId(SecurityUtils.getUnionId()).isAdmin()) {
      role.setCreateBy(SecurityUtils.getUnionId());
    }
    startPage();
    return getDataTable(roleService.selectPageRoleList(role));
  }

  @PostMapping("/export")
  public void export(HttpServletResponse response, SysRole role) {
    if (!ioTUserService.selectUserByUnionId(SecurityUtils.getUnionId()).isAdmin()) {
      role.setCreateBy(SecurityUtils.getUnionId());
    }
    List<SysRole> list = roleService.selectRoleList(role);
    ExcelUtil<SysRole> util = new ExcelUtil<SysRole>(SysRole.class);
    util.exportExcel(response, list, "瑙掕壊鏁版嵁");
  }

  /** 鏍规嵁瑙掕壊缂栧彿鑾峰彇璇︾粏淇℃伅 */
  @GetMapping(value = "/{roleId}")
  public AjaxResult getInfo(@PathVariable Long roleId) {
    SysRole sysRole = roleService.selectRoleById(roleId);
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    if (!iotUser.isAdmin()
        && ObjectUtil.isNotEmpty(sysRole)
        && !sysRole.getCreateBy().equals(iotUser.getUnionId())) {
      throw new IoTException("浣犳棤鏉冩搷浣?);
    }
    return AjaxResult.success(sysRole);
  }

  /** 鏂板瑙掕壊 */
  @PostMapping
  @Log(title = "鏂板瑙掕壊", businessType = BusinessType.INSERT)
  public AjaxResult add(@Validated @RequestBody SysRole role) {
    String unionId = SecurityUtils.getUnionId();
    IoTUser parentUser = ioTUserService.selectUserByUnionId(unionId);
    if (!parentUser.isAdmin()) {
      throw new IoTException("浣犳棤鏉冩搷浣?);
    }
    if (IoTUserConstants.NOT_UNIQUE.equals(roleService.checkRoleNameUnique(role))) {
      return error("鏂板瑙掕壊'" + role.getRoleName() + "'澶辫触锛岃鑹插悕绉板凡瀛樺湪");
    } else if (IoTUserConstants.NOT_UNIQUE.equals(roleService.checkRoleKeyUnique(role))) {
      return error("鏂板瑙掕壊'" + role.getRoleName() + "'澶辫触锛岃鑹叉潈闄愬凡瀛樺湪");
    }
    role.setCreateBy(SecurityUtils.getUnionId());
    role.setCreateTime(new Date());
    return toAjax(roleService.insertRole(role));
  }

  /** 淇敼淇濆瓨瑙掕壊 */
  @PutMapping
  @Log(title = "淇敼淇濆瓨瑙掕壊", businessType = BusinessType.UPDATE)
  public AjaxResult edit(@Validated @RequestBody SysRole role) {
    SysRole sysRole = roleService.selectRoleById(role.getRoleId());
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    if (!iotUser.isAdmin()
        && ObjectUtil.isNotEmpty(sysRole)
        && !sysRole.getCreateBy().equals(iotUser.getUnionId())) {
      throw new IoTException("浣犳棤鏉冩搷浣?);
    }
    roleService.checkRoleAllowed(role);
    if (IoTUserConstants.NOT_UNIQUE.equals(roleService.checkRoleNameUnique(role))) {
      return error("淇敼瑙掕壊'" + role.getRoleName() + "'澶辫触锛岃鑹插悕绉板凡瀛樺湪");
    } else if (IoTUserConstants.NOT_UNIQUE.equals(roleService.checkRoleKeyUnique(role))) {
      return error("淇敼瑙掕壊'" + role.getRoleName() + "'澶辫触锛岃鑹叉潈闄愬凡瀛樺湪");
    }
    role.setUpdateBy(SecurityUtils.getUnionId());

    if (roleService.updateRole(role) > 0) {
      // 鏇存柊缂撳瓨鐢ㄦ埛鏉冮檺
      //      LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
      //      if (Validator.isNotNull(loginUser.getUser()) && !loginUser.getUser().isAdmin()) {
      //        loginUser.setPermissions(permissionService.getMenuPermission(loginUser.getUser()));
      //
      // loginUser.setUser(userService.selectUserByUserName(loginUser.getUser().getUserName()));
      //        tokenService.setLoginUser(loginUser);
      //      }
      return success();
    }
    return error("淇敼瑙掕壊'" + role.getRoleName() + "'澶辫触锛岃鑱旂郴绠＄悊鍛?);
  }

  /** 淇敼淇濆瓨鏁版嵁鏉冮檺 */
  //  @PreAuthorize("@ss.hasPermi('system:role:edit')")
  ////  @Log(title = "瑙掕壊绠＄悊", businessType = BusinessType.UPDATE)
  //  @PutMapping("/dataScope")
  //  public AjaxResult dataScope(@RequestBody SysRole role) {
  //    roleService.checkRoleAllowed(role);
  //    return AjaxResult.toAjax(roleService.authDataScope(role));
  //  }

  /** 鐘舵€佷慨鏀?*/
  @PutMapping("/changeStatus")
  public AjaxResult changeStatus(@RequestBody SysRole role) {
    SysRole sysRole = roleService.selectRoleById(role.getRoleId());
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    if (!iotUser.isAdmin()
        && ObjectUtil.isNotEmpty(sysRole)
        && !sysRole.getCreateBy().equals(iotUser.getUnionId())) {
      throw new IoTException("浣犳棤鏉冩搷浣?);
    }
    roleService.checkRoleAllowed(role);
    role.setUpdateBy(SecurityUtils.getUnionId());
    return toAjax(roleService.updateRoleStatus(role));
  }

  /** 鍒犻櫎瑙掕壊 */
  @DeleteMapping("/{roleIds}")
  @Log(title = "鍒犻櫎瑙掕壊", businessType = BusinessType.DELETE)
  public AjaxResult remove(@PathVariable Long[] roleIds) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    Arrays.stream(roleIds)
        .forEach(
            id -> {
              SysRole sysRole = roleService.selectRoleById(id);
              if (!iotUser.isAdmin()
                  && ObjectUtil.isNotEmpty(sysRole)
                  && !sysRole.getCreateBy().equals(iotUser.getUnionId())) {
                throw new IoTException("浣犳棤鏉冩搷浣?);
              }
            });

    return toAjax(roleService.deleteRoleByIds(roleIds));
  }

  /** 鑾峰彇瑙掕壊閫夋嫨妗嗗垪琛?*/

  //  @GetMapping("/optionselect")
  //  public AjaxResult optionselect() {
  //    return AjaxResult.success(roleService.selectRoleAll());
  //  }

  /** 鏌ヨ宸插垎閰嶇敤鎴疯鑹插垪琛?*/
  @GetMapping("/authUser/allocatedList")
  public TableDataInfo allocatedList(IoTUserBO iotUserBo) {
    SysRole sysRole = roleService.selectRoleById(iotUserBo.getRoleId());
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    if (!iotUser.isAdmin()
        && ObjectUtil.isNotEmpty(sysRole)
        && !sysRole.getCreateBy().equals(iotUser.getUnionId())) {
      throw new IoTException("浣犳棤鏉冩搷浣?);
    }
    startPage();
    return getDataTable(ioTUserService.selectAllocatedList(iotUserBo));
  }

  /** 鏌ヨ鏈垎閰嶇敤鎴疯鑹插垪琛?*/
  @GetMapping("/authUser/unallocatedList")
  public TableDataInfo unallocatedList(IoTUserBO user) {
    SysRole sysRole = roleService.selectRoleById(user.getRoleId());
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    if (!iotUser.isAdmin()
        && ObjectUtil.isNotEmpty(sysRole)
        && !sysRole.getCreateBy().equals(iotUser.getUnionId())) {
      throw new IoTException("浣犳棤鏉冩搷浣?);
    }
    startPage();
    user.setCreateBy(SecurityUtils.getUnionId());
    return getDataTable(ioTUserService.selectUnallocatedList(user));
  }

  /** 鍙栨秷鎺堟潈鐢ㄦ埛 */
  @PutMapping("/authUser/cancel")
  public AjaxResult cancelAuthUser(@RequestBody SysUserRole userRole) {
    SysRole sysRole = roleService.selectRoleById(userRole.getRoleId());
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    if (!iotUser.isAdmin()
        && ObjectUtil.isNotEmpty(sysRole)
        && !sysRole.getCreateBy().equals(iotUser.getUnionId())) {
      throw new IoTException("浣犳棤鏉冩搷浣?);
    }
    return toAjax(roleService.deleteAuthUser(userRole));
  }

  /** 鎵归噺鍙栨秷鎺堟潈鐢ㄦ埛 */
  @PutMapping("/authUser/cancelAll")
  public AjaxResult cancelAuthUserAll(Long roleId, String[] unionIds) {
    SysRole sysRole = roleService.selectRoleById(roleId);
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    if (!iotUser.isAdmin()
        && ObjectUtil.isNotEmpty(sysRole)
        && !sysRole.getCreateBy().equals(iotUser.getUnionId())) {
      throw new IoTException("浣犳棤鏉冩搷浣?);
    }
    return toAjax(roleService.deleteAuthUsers(roleId, unionIds));
  }

  /** 鎵归噺閫夋嫨鐢ㄦ埛鎺堟潈 */
  @PutMapping("/authUser/selectAll")
  public AjaxResult selectAuthUserAll(Long roleId, String[] unionIds) {
    SysRole sysRole = roleService.selectRoleById(roleId);
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    if (!iotUser.isAdmin()
        && ObjectUtil.isNotEmpty(sysRole)
        && !sysRole.getCreateBy().equals(iotUser.getUnionId())) {
      throw new IoTException("浣犳棤鏉冩搷浣?);
    }
    return toAjax(roleService.insertAuthUsers(roleId, unionIds));
  }
}

