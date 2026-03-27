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

import cn.universal.common.annotation.Log;
import cn.universal.common.enums.BusinessType;
import cn.universal.persistence.entity.bo.RulegoChainBO;
import cn.universal.persistence.entity.vo.RulegoChainVO;
import cn.universal.persistence.page.TableDataInfo;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.rule.rulego.service.RulegoChainService;
import cn.universal.security.BaseController;
import cn.universal.security.utils.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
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
 * rulego瑙勫垯閾剧鐞嗘帶鍒跺櫒
 *
 * @author gitee.com/LiexIoT
 * @since 2025/01/15
 */
@RestController
@Tag(name = "rulego瑙勫垯閾剧鐞?, description = "rulego瑙勫垯閾剧鐞?)
@RequestMapping("/admin/v1/rulego")
public class RulegoChainController extends BaseController {

  @Resource private RulegoChainService rulegoChainService;

  @Operation(summary = "鏌ヨ瑙勫垯閾惧垪琛?)
  @GetMapping("/chain/list")
  public TableDataInfo<RulegoChainVO> pageList(RulegoChainBO bo) {
    bo.setCreatorId(loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId());
    startPage();
    return getDataTable(rulegoChainService.queryRulegoChainList(bo));
  }

  @Operation(summary = "鏌ヨ瑙勫垯閾捐鎯?)
  @GetMapping("/chain/{id}")
  public AjaxResult<RulegoChainVO> detail(@PathVariable @Parameter(description = "瑙勫垯閾綢D") Long id) {
    String creatorId = loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId();
    RulegoChainVO rulegoChain = rulegoChainService.queryRulegoChainById(id, creatorId);
    return AjaxResult.success(rulegoChain);
  }

  @Operation(summary = "鏍规嵁rulegoId鏌ヨ瑙勫垯閾捐鎯?)
  @GetMapping("/chain/detail")
  public AjaxResult<RulegoChainVO> detailByRulegoId(
      @RequestParam @Parameter(description = "rulego瑙勫垯閾綢D") String rulegoId) {
    RulegoChainVO rulegoChain = rulegoChainService.queryRulegoChainByRulegoId(rulegoId);
    return AjaxResult.success(rulegoChain);
  }

  @Operation(summary = "鏂板瑙勫垯閾?)
  @PostMapping("/chain")
  @Log(title = "鏂板rulego瑙勫垯閾?, businessType = BusinessType.INSERT)
  public AjaxResult<Long> addRulegoChain(@RequestBody RulegoChainBO bo) {
    bo.setCreatorId(loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId());
    bo.setCreatorName(loginIoTUnionUser(SecurityUtils.getUnionId()).getUsername());
    Long chainId = rulegoChainService.saveRulegoChain(bo);
    return AjaxResult.success(chainId);
  }

  @Operation(summary = "鏇存柊瑙勫垯閾?)
  @PutMapping("/chain")
  @Log(title = "鏇存柊rulego瑙勫垯閾?, businessType = BusinessType.UPDATE)
  public AjaxResult<Void> updateRulegoChain(@RequestBody RulegoChainBO bo) {
    bo.setCreatorId(loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId());
    boolean result = rulegoChainService.updateRulegoChain(bo);
    return result ? AjaxResult.success() : AjaxResult.error("鏇存柊澶辫触");
  }

  @Operation(summary = "鍒犻櫎瑙勫垯閾?)
  @DeleteMapping("/chain/{id}")
  @Log(title = "鍒犻櫎rulego瑙勫垯閾?, businessType = BusinessType.DELETE)
  public AjaxResult<Void> deleteRulegoChain(
      @PathVariable @Parameter(description = "瑙勫垯閾綢D") Long id) {
    String creatorId = loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId();
    boolean result = rulegoChainService.deleteRulegoChain(id, creatorId);
    return result ? AjaxResult.success() : AjaxResult.error("鍒犻櫎澶辫触");
  }

  @Operation(summary = "閮ㄧ讲瑙勫垯閾?)
  @PostMapping("/chain/{id}/deploy")
  @Log(title = "閮ㄧ讲rulego瑙勫垯閾?, businessType = BusinessType.UPDATE)
  public AjaxResult<Void> deployRulegoChain(
      @PathVariable @Parameter(description = "瑙勫垯閾綢D") Long id) {
    String creatorId = loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId();
    boolean result = rulegoChainService.deployRulegoChain(id, creatorId);
    return result ? AjaxResult.success() : AjaxResult.error("閮ㄧ讲澶辫触");
  }

  @Operation(summary = "鍋滄瑙勫垯閾?)
  @PostMapping("/chain/{id}/stop")
  @Log(title = "鍋滄rulego瑙勫垯閾?, businessType = BusinessType.UPDATE)
  public AjaxResult<Void> stopRulegoChain(@PathVariable @Parameter(description = "瑙勫垯閾綢D") Long id) {
    String creatorId = loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId();
    boolean result = rulegoChainService.stopRulegoChain(id, creatorId);
    return result ? AjaxResult.success() : AjaxResult.error("鍋滄澶辫触");
  }

  @Operation(summary = "鍚屾瑙勫垯閾綝SL")
  @PostMapping("/chain/{id}/sync")
  @Log(title = "鍚屾rulego瑙勫垯閾綝SL", businessType = BusinessType.UPDATE)
  public AjaxResult<Void> syncRulegoChainDsl(
      @PathVariable @Parameter(description = "瑙勫垯閾綢D") Long id) {
    String creatorId = loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId();
    RulegoChainVO rulegoChain = rulegoChainService.queryRulegoChainById(id, creatorId);
    boolean result = rulegoChainService.syncRulegoChainDsl(rulegoChain.getRulegoId());
    return result ? AjaxResult.success() : AjaxResult.error("鍚屾澶辫触");
  }

  @Operation(summary = "鑾峰彇璁捐鍣║RL")
  @GetMapping("/chain/{id}/designer")
  public AjaxResult<String> getDesignerUrl(@PathVariable @Parameter(description = "瑙勫垯閾綢D") Long id) {
    String creatorId = loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId();
    RulegoChainVO rulegoChain = rulegoChainService.queryRulegoChainById(id, creatorId);
    String designerUrl = rulegoChainService.getDesignerUrl(rulegoChain.getRulegoId());
    AjaxResult<String> result = new AjaxResult<>();
    result.setCode(0);
    result.setMsg("success");
    result.setData(designerUrl);
    return result;
  }
}

