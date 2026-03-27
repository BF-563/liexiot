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

import cn.hutool.core.lang.Validator;
import cn.universal.admin.system.service.ISysMenuService;
import cn.universal.common.annotation.Log;
import cn.universal.common.constant.IoTUserConstants;
import cn.universal.common.enums.BusinessType;
import cn.universal.common.exception.IoTException;
import cn.universal.persistence.entity.admin.SysMenu;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.security.BaseController;
import cn.universal.security.utils.SecurityUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 鑿滃崟淇℃伅 @Author ruoyi */
@RestController
@RequestMapping("admin/system/menu")
public class SysMenuController extends BaseController {

  @Autowired private ISysMenuService menuService;

  /** 鑾峰彇鑿滃崟鍒楄〃 */
  @GetMapping("/list")
  public AjaxResult list(SysMenu menu) {
    List<SysMenu> menus = menuService.selectMenuList(menu, SecurityUtils.getUnionId());
    return AjaxResult.success(menus);
  }

  /** 鏍规嵁鑿滃崟缂栧彿鑾峰彇璇︾粏淇℃伅 */
  @GetMapping(value = "/{menuId}")
  public AjaxResult getInfo(@PathVariable Long menuId) {
    if (!isAdmin()) {
      throw new IoTException("浣犳棤鏉冩搷浣?);
    }
    return AjaxResult.success(menuService.selectMenuById(menuId));
  }

  /** 鑾峰彇鑿滃崟涓嬫媺鏍戝垪琛?*/
  @GetMapping("/treeselect")
  public AjaxResult treeselect(SysMenu menu) {
    List<SysMenu> menus = menuService.selectMenuList(menu, SecurityUtils.getUnionId());
    return AjaxResult.success(menuService.buildMenuTreeSelect(menus));
  }

  /** 鍔犺浇瀵瑰簲瑙掕壊鑿滃崟鍒楄〃鏍?*/
  @GetMapping(value = "/roleMenuTreeselect/{roleId}")
  public AjaxResult roleMenuTreeselect(@PathVariable("roleId") Long roleId) {
    List<SysMenu> menus = menuService.selectMenuList(SecurityUtils.getUnionId());
    Map<String, Object> ajax = new HashMap<>();
    ajax.put("checkedKeys", menuService.selectMenuListByRoleId(roleId));
    ajax.put("menus", menuService.buildMenuTreeSelect(menus));
    return AjaxResult.success(ajax);
  }

  /** 鏂板鑿滃崟 */

  //  @Log(title = "鑿滃崟绠＄悊", businessType = BusinessType.INSERT)
  @PostMapping
  @Log(title = "鏂板鑿滃崟", businessType = BusinessType.INSERT)
  public AjaxResult add(@Validated @RequestBody SysMenu menu) {
    if (!isAdmin()) {
      throw new IoTException("浣犳棤鏉冩搷浣?);
    }
    if (IoTUserConstants.NOT_UNIQUE.equals(menuService.checkMenuNameUnique(menu))) {
      return error("鏂板鑿滃崟'" + menu.getMenuName() + "'澶辫触锛岃彍鍗曞悕绉板凡瀛樺湪");
    } else if (IoTUserConstants.YES_FRAME.equals(menu.getIsFrame())
        && !Validator.isUrl(menu.getPath())) {
      return error("鏂板鑿滃崟'" + menu.getMenuName() + "'澶辫触锛屽湴鍧€蹇呴』浠ttp(s)://寮€澶?);
    }
    menu.setCreateBy(SecurityUtils.getUnionId());
    return toAjax(menuService.insertMenu(menu));
  }

  /** 淇敼鑿滃崟 */

  //  @Log(title = "鑿滃崟绠＄悊", businessType = BusinessType.UPDATE)
  @PutMapping
  @Log(title = "淇敼鑿滃崟", businessType = BusinessType.UPDATE)
  public AjaxResult edit(@Validated @RequestBody SysMenu menu) {
    if (IoTUserConstants.NOT_UNIQUE.equals(menuService.checkMenuNameUnique(menu))) {
      return error("淇敼鑿滃崟'" + menu.getMenuName() + "'澶辫触锛岃彍鍗曞悕绉板凡瀛樺湪");
    } else if (IoTUserConstants.YES_FRAME.equals(menu.getIsFrame())
        && !Validator.isUrl(menu.getPath())) {
      return error("淇敼鑿滃崟'" + menu.getMenuName() + "'澶辫触锛屽湴鍧€蹇呴』浠ttp(s)://寮€澶?);
    } else if (menu.getMenuId().equals(menu.getParentId())) {
      return error("淇敼鑿滃崟'" + menu.getMenuName() + "'澶辫触锛屼笂绾ц彍鍗曚笉鑳介€夋嫨鑷繁");
    }
    menu.setUpdateBy(SecurityUtils.getUnionId());
    return toAjax(menuService.updateMenu(menu));
  }

  /** 鍒犻櫎鑿滃崟 */
  @PreAuthorize("@ss.hasPermi('system:menu:remove')")
  //  @Log(title = "鑿滃崟绠＄悊", businessType = BusinessType.DELETE)
  @DeleteMapping("/{menuId}")
  @Log(title = "鍒犻櫎鑿滃崟", businessType = BusinessType.DELETE)
  public AjaxResult remove(@PathVariable("menuId") Long menuId) {
    if (menuService.hasChildByMenuId(menuId)) {
      return error("瀛樺湪瀛愯彍鍗?涓嶅厑璁稿垹闄?);
    }
    if (menuService.checkMenuExistRole(menuId)) {
      return error("鑿滃崟宸插垎閰?涓嶅厑璁稿垹闄?);
    }
    return toAjax(menuService.deleteMenuById(menuId));
  }
}

