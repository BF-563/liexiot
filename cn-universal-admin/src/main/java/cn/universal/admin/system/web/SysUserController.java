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

import cn.hutool.core.util.StrUtil;
import cn.universal.admin.system.permission.SysPermissionService;
import cn.universal.admin.system.service.ISysMenuService;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.domain.R;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.admin.SysMenu;
import cn.universal.persistence.entity.admin.vo.RouterVo;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.security.service.IoTUserService;
import cn.universal.security.utils.SecurityUtils;
import io.netty.util.internal.StringUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 鐧诲綍楠岃瘉 @Author ruoyi */
@RestController
@RequestMapping("admin")
public class SysUserController {

  @Resource private IoTUserService ioTUserService;

  @Resource private ISysMenuService menuService;

  @Resource private SysPermissionService permissionService;
  @Resource private StringRedisTemplate stringRedisTemplate;

  /**
   * 鑾峰彇鐢ㄦ埛淇℃伅
   *
   * @return 鐢ㄦ埛淇℃伅
   */
  @GetMapping("getInfo")
  public R getInfo(HttpServletRequest request) {
    final String unionId = SecurityUtils.getUnionId();
    IoTUser iotUser = ioTUserService.selectUserByUnionId(unionId);
    // 鏇存柊鐧诲綍鏃堕棿
    // 瑙掕壊闆嗗悎
    Set<String> roles = permissionService.getRolePermission(iotUser);
    // 鏉冮檺闆嗗悎
    Set<String> permissions = permissionService.getMenuPermission(iotUser);
    Map<String, Object> map = new HashMap<>();
    map.put("user", iotUser);
    map.put("roles", roles);
    map.put("permissions", permissions);
    return R.ok(map);
  }

  /**
   * 鑾峰彇璺敱淇℃伅
   *
   * @return 璺敱淇℃伅
   */
  @GetMapping("getRouters")
  public AjaxResult<List<RouterVo>> getRouters() {
    List<SysMenu> menus = menuService.selectMenuTreeByUnionId(SecurityUtils.getUnionId());
    return AjaxResult.success(menuService.buildMenus(menus));
  }

  @GetMapping("logout")
  public AjaxResult<Void> logout(HttpServletRequest request) {
    String token = StringUtil.substringAfter(request.getHeader("Authorization"), ' ');
    String unionId = SecurityUtils.getUnionId();
    String key = IoTConstant.EXCLUSIVE_LOGIN + ":" + unionId;
    String tokenKey = IoTConstant.EXCLUSIVE_LOGIN_TOKEN + ":" + unionId;
    if (StrUtil.isNotBlank(token) && Boolean.TRUE.equals(stringRedisTemplate.hasKey(tokenKey))) {
      String origin = stringRedisTemplate.opsForValue().get(tokenKey);
      if (token.equals(origin)) {
        stringRedisTemplate.delete(key);
        stringRedisTemplate.delete(tokenKey);
      }
    }
    return AjaxResult.success();
  }
}

