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

import cn.hutool.json.JSONObject;
import cn.universal.common.annotation.Log;
import cn.universal.common.enums.BusinessType;
import cn.universal.persistence.entity.bo.RuleModelBO;
import cn.universal.persistence.entity.vo.RuleModelVO;
import cn.universal.persistence.page.TableDataInfo;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.rule.model.bo.RuleBo;
import cn.universal.rule.model.bo.RuleTargetTestBO;
import cn.universal.rule.service.RuleService;
import cn.universal.security.BaseController;
import cn.universal.security.service.IoTUserService;
import cn.universal.security.utils.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 瑙勫垯绠＄悊鎺у埗鍣? *
 * @since 2023/1/14 9:10
 */
@RestController
@Tag(name = "瑙勫垯寮曟搸", description = "瑙勫垯寮曟搸")
@RequestMapping("/admin/v1/")
public class RuleController extends BaseController {

  @Resource private RuleService ruleService;
  @Resource private IoTUserService ioTUserService;

  @Operation(summary = "鏌ヨ瑙勫垯鍒楄〃")
  @GetMapping("rule/list")
  public TableDataInfo<RuleModelVO> pageList(RuleModelBO ruleModelBo) {
    ruleModelBo.setCreatorId(loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId());
    startPage();
    List<RuleModelVO> userList = ruleService.queryRuleListByBo(ruleModelBo);
    return getDataTable(userList);
  }

  @Operation(summary = "鏌ヨ瑙勫垯")
  @GetMapping("rule")
  public AjaxResult<RuleModelVO> detail(@RequestParam @Parameter(description = "瑙勫垯id") Long id) {
    RuleModelVO ruleModel =
        ruleService.queryVoByIdAndCreator(
            id, loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId());
    return AjaxResult.success(ruleModel);
  }

  @Operation(summary = "鏂板瑙勫垯")
  @PostMapping("/rule")
  @Log(title = "鏂板瑙勫垯", businessType = BusinessType.INSERT)
  public AjaxResult<Long> addRule(@RequestBody RuleBo ruleModelBo) {
    ruleModelBo.setCreatorId(loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId());
    Long ruleId = ruleService.addRule(ruleModelBo);
    return AjaxResult.success(ruleId);
  }

  @Operation(summary = "鍒犻櫎瑙勫垯")
  @DeleteMapping("/rule/{id}")
  @Log(title = "鍒犻櫎瑙勫垯", businessType = BusinessType.DELETE)
  public AjaxResult<Void> deleteRule(@PathVariable @Parameter(description = "瑙勫垯id") Long id) {

    ruleService.deletedRule(id, loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId());
    return AjaxResult.success();
  }

  @Operation(summary = "鏇存柊瑙勫垯")
  @PutMapping("/rule")
  @Log(title = "鏇存柊瑙勫垯", businessType = BusinessType.UPDATE)
  public AjaxResult<Void> updateRule(@RequestBody RuleBo ruleModelBo) {
    ruleModelBo.setCreatorId(loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId());
    ruleService.updateRule(ruleModelBo);
    return AjaxResult.success();
  }

  @Operation(summary = "鏇存柊瑙勫垯璋冪敤鐩爣")
  @PutMapping("/rule/targets")
  @Log(title = "鏇存柊瑙勫垯璋冪敤鐩爣", businessType = BusinessType.UPDATE)
  public AjaxResult<Void> updateRuleTargets(@RequestBody RuleBo ruleModelBo) {
    ruleModelBo.setCreatorId(loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId());
    ruleService.updateRuleTargets(ruleModelBo);
    return AjaxResult.success();
  }

  @Operation(summary = "鏇存柊瑙勫垯鐘舵€?)
  @PostMapping("rule/status")
  @Log(title = "鏇存柊瑙勫垯鐘舵€?, businessType = BusinessType.UPDATE)
  public AjaxResult<Void> changeStatus(@RequestBody RuleModelBO ruleModelBo) {
    ruleModelBo.setCreatorId(loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId());
    ruleService.changeStatus(ruleModelBo);
    return AjaxResult.success();
  }

  @Operation(summary = "sql娴嬭瘯")
  @PostMapping("/rule/sql/test")
  @Log(title = "sql娴嬭瘯", businessType = BusinessType.OTHER)
  public AjaxResult<JSONObject> sqlTest(@RequestBody RuleBo sqlBo) {
    return AjaxResult.success(ruleService.testExecuteRule(sqlBo));
  }

  @Operation(summary = "璋冪敤鐩爣娴嬭瘯")
  @PostMapping("/rule/target/test")
  @Log(title = "璋冪敤鐩爣娴嬭瘯", businessType = BusinessType.OTHER)
  public AjaxResult<Object> targetTest(@RequestBody RuleTargetTestBO testBo) {
    Object result = ruleService.testRuleTarget(testBo);
    return AjaxResult.success(result);
  }
}

