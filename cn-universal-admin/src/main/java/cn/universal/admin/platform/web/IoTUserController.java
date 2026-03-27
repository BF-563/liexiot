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

package cn.universal.admin.platform.web;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.admin.common.utils.ExcelUtil;
import cn.universal.admin.system.service.IIoTUserApplicationService;
import cn.universal.admin.system.service.ISysRoleService;
import cn.universal.common.annotation.Log;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.constant.IoTUserConstants;
import cn.universal.common.enums.BusinessType;
import cn.universal.common.exception.IoTException;
import cn.universal.common.utils.StringUtils;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.admin.SysRole;
import cn.universal.persistence.entity.bo.IoTUserBO;
import cn.universal.persistence.entity.vo.IoTUserVO;
import cn.universal.persistence.page.TableDataInfo;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.security.BaseController;
import cn.universal.security.service.IoTUserService;
import cn.universal.security.utils.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * IoT鐢ㄦ埛绠＄悊鎺у埗鍣? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/8/12 19:11
 */
@RestController
@RequestMapping("admin/system/user")
@Slf4j
public class IoTUserController extends BaseController {

  @Resource private IoTUserService ioTUserService;
  @Resource private ISysRoleService iSysRoleService;

  @Resource private IIoTUserApplicationService iotUserApplicationService;

  /** 鍒嗛〉鏌ヨ鐢ㄦ埛鍒楄〃 */
  @GetMapping("/list")
  public TableDataInfo<IoTUser> pageList(IoTUser user) {
    log.info("褰撳墠鐢ㄦ埛={}", SecurityUtils.getUnionId());
    if (ioTUserService.selectUserByUnionId(SecurityUtils.getUnionId()).isAdmin()) {
      user.setCreateBy(null);
    } else {
      user.setCreateBy(SecurityUtils.getUnionId());
    }
    startPage();
    List<IoTUser> userList = ioTUserService.selectUserList(user);
    return getDataTable(userList);
  }

  @Operation(summary = "瀵煎嚭鐢ㄦ埛搴旂敤淇℃伅鍒楄〃")
  @PostMapping("/export")
  @Log(title = "瀵煎嚭鐢ㄦ埛搴旂敤淇℃伅鍒楄〃", businessType = BusinessType.EXPORT)
  public void export(HttpServletResponse response, IoTUser iotUser) {
    log.info("瀵煎嚭鐢ㄦ埛,鎿嶄綔浜?{},鍙傛暟={}", SecurityUtils.getUnionId(), JSONUtil.toJsonStr(iotUser));
    if (ioTUserService.selectUserByUnionId(SecurityUtils.getUnionId()).isAdmin()) {
      iotUser.setCreateBy(null);
    } else {
      iotUser.setCreateBy(SecurityUtils.getUnionId());
    }
    List<IoTUser> list = ioTUserService.selectUserList(iotUser);
    ExcelUtil<IoTUser> util = new ExcelUtil<IoTUser>(IoTUser.class);
    util.exportExcel(response, list, "鐢ㄦ埛淇℃伅鏁版嵁");
  }

  /** 鏍规嵁鐢ㄦ埛缂栧彿鑾峰彇璇︾粏淇℃伅 */
  @GetMapping(value = {"/", "/{id}"})
  public AjaxResult<JSONObject> getInfo(@PathVariable(value = "id", required = false) Long id) {

    JSONObject jsonObject = new JSONObject();
    List<SysRole> roles = iSysRoleService.selectRoleAll();
    IoTUser currentUser = ioTUserService.selectUserByUnionId(SecurityUtils.getUnionId());
    jsonObject.set(
        "roles",
        currentUser.isAdmin()
            ? roles
            : roles.stream()
                .filter(r -> SecurityUtils.getUnionId().equals(r.getCreateBy()))
                .collect(Collectors.toList()));
    if (StringUtils.isNotNull(id)) {
      IoTUser iotUser = ioTUserService.selectUserById(id);
      if (!SecurityUtils.getUnionId().equalsIgnoreCase(iotUser.getParentUnionId())
          && !currentUser.isAdmin()) {
        throw new IoTException("浣犳棤鏉冩煡璇㈢敤鎴?);
      }
      IoTUserVO iotUserVO = BeanUtil.toBean(iotUser, IoTUserVO.class);
      iotUserVO.setRoleIds(iSysRoleService.selectRoleListByUnionId(iotUser.getUnionId()));
      jsonObject.set("data", iotUserVO);
    }

    return AjaxResult.success(jsonObject);
  }

  /** 鏂板鐢ㄦ埛 */
  @Operation(summary = "鏂板鐢ㄦ埛")
  @PostMapping
  @Log(title = "鏂板鐢ㄦ埛", businessType = BusinessType.INSERT)
  public AjaxResult<Void> add(@Validated @RequestBody IoTUserBO userbo) {
    log.info("鏂板鐢ㄦ埛,鎿嶄綔浜?{},鍙傛暟={}", SecurityUtils.getUnionId(), JSONUtil.toJsonStr(userbo));
    String unionId = SecurityUtils.getUnionId();
    IoTUser parentUser = ioTUserService.selectUserByUnionId(unionId);
    if (!parentUser.isAdmin()) {
      throw new IoTException("浣犳棤鏉冩搷浣?);
    }
    IoTUser user = BeanUtil.toBean(userbo, IoTUser.class);
    if (Objects.isNull(user.getMobile())) {
      return AjaxResult.error("鏂板鐢ㄦ埛'" + user.getUsername() + "'澶辫触锛屾墜鏈哄彿鐮佷笉寰椾负绌?);
    }
    if (IoTUserConstants.NOT_UNIQUE.equals(ioTUserService.checkUserNameUnique(user))) {
      return AjaxResult.error("鏂板鐢ㄦ埛'" + user.getUsername() + "'澶辫触锛岀敤鎴峰悕宸插瓨鍦?);
    } else if (Validator.isNotEmpty(user.getMobile())
        && IoTUserConstants.NOT_UNIQUE.equals(ioTUserService.checkPhoneUnique(user))) {
      return AjaxResult.error("鏂板鐢ㄦ埛'" + user.getUsername() + "'澶辫触锛屾墜鏈哄彿鐮佸凡瀛樺湪");
    }
    if (StrUtil.isNotEmpty(user.getPassword())) {
      Matcher matcher = IoTConstant.pattern.matcher(user.getPassword());
      if (!matcher.matches()) {
        throw new IoTException("瀵嗙爜涓繀椤诲寘鍚瓧姣嶃€佹暟瀛椼€佺壒娈婂瓧绗︼紝鑷冲皯8涓瓧绗︼紝鏈€澶?0涓瓧绗?);
      }
    }

    userbo.setCreateBy(unionId);
    if (!parentUser.isAdmin()) {
      userbo.setParentUnionId(unionId);
    }
    userbo.setIdentity(parentUser.getIdentity() + 1);
    userbo.setCreateDate(new Date());
    userbo.setPassword(SecurityUtils.encryptPassword(user.getPassword()));
    // userbo.setPassword(user.getPassword());
    userbo.setUnionId(userbo.getUsername());
    userbo.setDeleted(0);
    
    return toAjax(ioTUserService.insertUser(userbo));
  }

  /** 淇敼鐢ㄦ埛 */
  @Operation(summary = "淇敼鐢ㄦ埛")
  @PutMapping
  @Log(title = "淇敼鐢ㄦ埛", businessType = BusinessType.UPDATE)
  public AjaxResult<Void> edit(@Validated @RequestBody IoTUserBO userbo) {
    log.info("淇敼鐢ㄦ埛,鎿嶄綔浜?{},鍙傛暟={}", SecurityUtils.getUnionId(), JSONUtil.toJsonStr(userbo));
    IoTUser user = BeanUtil.toBean(userbo, IoTUser.class);
    ioTUserService.checkUserAllowed(user);
    IoTUser updateUser = ioTUserService.selectUserById(userbo.getId());
    IoTUser iotUser = ioTUserService.selectUserByUnionId(SecurityUtils.getUnionId());
    // 闈炶秴绠¤韩浠藉彧鑳芥搷浣滆嚜宸卞拰瀛愯处鎴?    if (!SecurityUtils.getUnionId().equalsIgnoreCase(updateUser.getParentUnionId())
        && (iotUser == null || !user.getId().equals(iotUser.getId()))
        && !iotUser.isAdmin()) {
      return error("浣犳棤鏉冩搷浣?);
    }
    if (Validator.isEmpty(user.getMobile())) {
      return error("淇敼鐢ㄦ埛'" + user.getUsername() + "'澶辫触锛屾墜鏈哄彿鐮佷笉鑳戒负绌?);
    }
    if (IoTUserConstants.NOT_UNIQUE.equals(ioTUserService.checkPhoneUnique(user))) {
      return error("淇敼鐢ㄦ埛'" + user.getUsername() + "'澶辫触锛屾墜鏈哄彿鐮佸凡瀛樺湪");
    }

    if ("".equals(userbo.getPassword())) {
      userbo.setPassword(null);
    } else if (userbo.getPassword() != null) {
      // Pattern pattern = Pattern.compile(
      // "^(?=.*[0-9])(?=.*[a-zA-Z])(?=.*[@#$%^&+=])[0-9a-zA-Z@#$%^&+=]{8,30}$");
      Matcher matcher = IoTConstant.pattern.matcher(user.getPassword());
      if (!matcher.matches()) {
        throw new IoTException("瀵嗙爜涓繀椤诲寘鍚瓧姣嶃€佹暟瀛椼€佺壒娈婂瓧绗︼紝鑷冲皯8涓瓧绗︼紝鏈€澶?0涓瓧绗?);
      }
      userbo.setPassword(SecurityUtils.encryptPassword(userbo.getPassword()));
    }
    userbo.setUpdateBy(SecurityUtils.getUnionId());
    userbo.setUpdateDate(new Date());
    int count = ioTUserService.updateUser(userbo);
    if (count > 0) {
      iotUserApplicationService.EnDisableIoTUser(
          userbo.getUnionId(), IoTConstant.NORMAL.toString().equals(iotUser.getStatus()));
    }
    return toAjax(count);
  }

  /** 鍒犻櫎鐢ㄦ埛 */
  @Operation(summary = "鍒犻櫎鐢ㄦ埛")
  @DeleteMapping("/{userIds}")
  @Log(title = "鍒犻櫎鐢ㄦ埛", businessType = BusinessType.DELETE)
  public AjaxResult<Void> remove(@PathVariable Long[] userIds) {
    if (userIds != null && userIds.length > 1) {
      return error("涓嶅厑璁告壒閲忓垹闄?);
    }
    boolean isAdmin = ioTUserService.selectUserByUnionId(SecurityUtils.getUnionId()).isAdmin();
    IoTUser deleteUser = ioTUserService.selectUserById(userIds[0]);
    if (!SecurityUtils.getUnionId().equalsIgnoreCase(deleteUser.getParentUnionId()) && !isAdmin) {
      return error("浣犳棤鏉冨垹闄ょ敤鎴?);
    }
    return toAjax(ioTUserService.deleteUserByIds(userIds));
  }

  /** 鏍规嵁鐢ㄦ埛缂栧彿鑾峰彇鎺堟潈瑙掕壊 */
  @GetMapping("/authRole/{id}")
  public AjaxResult authRole(@PathVariable("id") Long id) {
    log.info("鎺堟潈鐢ㄦ埛,鎿嶄綔浜?{},鍙傛暟={}", SecurityUtils.getUnionId(), id);

    JSONObject object = new JSONObject();
    IoTUser currentUser = ioTUserService.selectUserByUnionId(SecurityUtils.getUnionId());
    IoTUser user = ioTUserService.selectUserById(id);
    if (!SecurityUtils.getUnionId().equalsIgnoreCase(user.getParentUnionId())
        && !currentUser.isAdmin()) {
      return error("浣犳棤鏉冩搷浣滅敤鎴?);
    }
    List<SysRole> roles = iSysRoleService.selectRolesByUnionId(user.getUnionId());
    object.set("user", user);
    object.set(
        "roles",
        user.isAdmin()
            ? roles
            : roles.stream().filter(r -> !r.isAdmin()).collect(Collectors.toList()));
    return AjaxResult.success(object);
  }

  /** 鐢ㄦ埛鎺堟潈瑙掕壊 */
  @PutMapping("/authRole")
  public AjaxResult<Void> insertAuthRole(String unionId, Long[] roleIds) {
    IoTUser currentUser = ioTUserService.selectUserByUnionId(SecurityUtils.getUnionId());
    IoTUser user = ioTUserService.selectUserByUnionId(unionId);
    if (!SecurityUtils.getUnionId().equalsIgnoreCase(user.getParentUnionId())
        && !currentUser.isAdmin()) {
      return error("浣犳棤鏉冩搷浣滅敤鎴?);
    }
    ioTUserService.insertUserAuth(unionId, roleIds);
    return success();
  }
}

