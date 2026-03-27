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

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.PhoneUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.admin.system.service.ISysRoleService;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.constant.IoTUserConstants;
import cn.universal.common.exception.IoTException;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.bo.IoTUserBO;
import cn.universal.persistence.entity.bo.PasswordBO;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.security.BaseController;
import cn.universal.security.service.IoTUserService;
import cn.universal.security.utils.SecurityUtils;
import jakarta.annotation.Resource;
import java.util.Date;
import java.util.Objects;
import java.util.regex.Matcher;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 涓汉淇℃伅 */
@RestController
@RequestMapping("/admin/system/user/profile")
public class SysProfileController extends BaseController {

  @Resource private IoTUserService ioTUserService;
  @Resource private ISysRoleService iSysRoleService;

  /** 鏌ヨ涓汉淇℃伅 */
  @GetMapping
  public AjaxResult<JSONObject> profile() {
    JSONObject jsonObject = new JSONObject();
    String unionId = SecurityUtils.getUnionId();

    IoTUser iotUser = ioTUserService.selectUserByUnionId(unionId);
    // 鎵嬫満鍙疯劚鏁?    if (StrUtil.isNotEmpty(iotUser.getMobile())) {
      iotUser.setMobile(PhoneUtil.hideBetween(iotUser.getMobile()).toString());
    }
    jsonObject.set("user", iotUser);
    jsonObject.set("roleGroup", iSysRoleService.selectRolesByUnionId(unionId));

    return AjaxResult.success(jsonObject);
  }

  /** 涓汉淇℃伅 */
  @PutMapping
  public AjaxResult<Void> profile(@RequestBody IoTUserBO iotUserBo) {
    String unionId = SecurityUtils.getUnionId();
    if (Validator.isEmpty(iotUserBo.getMobile())) {
      return error("淇敼涓汉淇℃伅澶辫触锛屾墜鏈哄彿鐮佷笉鑳戒负绌?);
    }
    IoTUser user = BeanUtil.toBean(iotUserBo, IoTUser.class);
    if (IoTUserConstants.NOT_UNIQUE.equals(ioTUserService.checkPhoneUnique(user))) {
      return error("淇敼涓汉淇℃伅澶辫触锛屾墜鏈哄彿鐮佸凡瀛樺湪");
    }
    IoTUser iotUser = ioTUserService.selectUserByUnionId(unionId);
    iotUser.setAlias(iotUserBo.getAlias());
    iotUser.setEmail(iotUserBo.getEmail());
    iotUser.setMobile(iotUserBo.getMobile());
    iotUser.setUpdateBy(unionId);
    iotUser.setUpdateDate(new Date());
    if (JSONUtil.isTypeJSON(iotUserBo.getCfg())) {
      JSONObject origin = JSONUtil.parseObj(iotUser.getCfg());
      JSONObject latest = JSONUtil.parseObj(iotUserBo.getCfg());
      origin.set(IoTConstant.EXCLUSIVE_FIRST_LOGIN, latest.get(IoTConstant.EXCLUSIVE_FIRST_LOGIN));
      iotUser.setCfg(JSONUtil.toJsonStr(origin));
    }
    ioTUserService.updateUserById(iotUser);
    return AjaxResult.success();
  }

  /** 閲嶇疆瀵嗙爜锛堜慨鏀瑰瘑鐮侊級 */
  @PutMapping("/updatePwd")
  public AjaxResult<Void> updatePwd(@RequestBody PasswordBO bo) {
    String unionId = SecurityUtils.getUnionId();
    IoTUser iotUser = ioTUserService.selectUserByUnionId(unionId);
    Matcher matcher = IoTConstant.pattern.matcher(bo.getNewPassword());
    if (!matcher.matches()) {
      throw new IoTException("瀵嗙爜涓繀椤诲寘鍚瓧姣嶃€佹暟瀛椼€佺壒娈婂瓧绗︼紝鑷冲皯8涓瓧绗︼紝鏈€澶?0涓瓧绗?);
    }
    if (!SecurityUtils.matchesPassword(bo.getOldPassword(), iotUser.getPassword())) {
      throw new IoTException("鏃у瘑鐮侀敊璇?);
    }
    iotUser.setPassword(SecurityUtils.encryptPassword(bo.getNewPassword()));
    iotUser.setUpdateBy(unionId);
    iotUser.setUpdateDate(new Date());
    ioTUserService.updateUserById(iotUser);
    return AjaxResult.success();
  }

  /** 淇敼鎵嬫満鍙?*/
  @RequestMapping("/updateMobile/{mobile}")
  public AjaxResult<Void> updatePwd(@PathVariable("mobile") String mobile) {
    String unionId = SecurityUtils.getUnionId();
    IoTUser iotUser = ioTUserService.selectUserByUnionId(unionId);
    IoTUser user = ioTUserService.selectUserByMobile(mobile);
    if (Objects.nonNull(user)) {
      throw new IoTException("鎵嬫満鍙风爜宸插瓨鍦?璇峰嬁閲嶅娣诲姞");
    } else {
      iotUser.setMobile(mobile);
      ioTUserService.updateUserById(iotUser);
      return AjaxResult.success();
    }
  }
}

