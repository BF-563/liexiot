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

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.universal.admin.common.utils.ExcelUtil;
import cn.universal.common.annotation.Log;
import cn.universal.common.enums.BusinessType;
import cn.universal.common.exception.IoTException;
import cn.universal.persistence.entity.IoTDeviceRuleLog;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.SceneLinkage;
import cn.universal.persistence.entity.bo.SceneLinkageBO;
import cn.universal.persistence.page.TableDataInfo;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.rule.model.ExeRunContext;
import cn.universal.rule.scene.service.SceneLinkageService;
import cn.universal.security.BaseController;
import cn.universal.security.utils.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Date;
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
 * 鍦烘櫙鑱斿姩绠＄悊鎺у埗鍣? *
 * @since 2023-03-01
 */
@RestController
@Tag(name = "鍦烘櫙鑱斿姩绠＄悊", description = "鍦烘櫙鑱斿姩绠＄悊")
@RequestMapping("/admin/v1/scene/linkage")
public class SceneLinkageController extends BaseController {

  @Resource private SceneLinkageService sceneLinkageService;

  /** 鏌ヨ鍦烘櫙鑱斿姩鍒楄〃 */
  @Operation(summary = "鏌ヨ鍦烘櫙鑱斿姩鍒楄〃")
  @GetMapping("/list")
  public TableDataInfo list(SceneLinkage sceneLinkage) {
    IoTUser user = loginIoTUnionUser(SecurityUtils.getUnionId());
    startPage();
    sceneLinkage.setCreateBy(user.isAdmin() ? null : user.getUnionId());
    List<SceneLinkage> list = sceneLinkageService.selectSceneLinkageList(sceneLinkage);
    return getDataTable(list);
  }

  /** 瀵煎嚭鍦烘櫙鑱斿姩鍒楄〃 */
  @Operation(summary = "瀵煎嚭鍦烘櫙鑱斿姩鍒楄〃")
  @PostMapping("/export")
  @Log(title = "瀵煎嚭鍦烘櫙鑱斿姩鍒楄〃", businessType = BusinessType.EXPORT)
  public void export(HttpServletResponse response, SceneLinkage sceneLinkage) {
    List<SceneLinkage> list = sceneLinkageService.selectSceneLinkageList(sceneLinkage);
    ExcelUtil<SceneLinkage> util = new ExcelUtil<SceneLinkage>(SceneLinkage.class);
    util.exportExcel(response, list, "鍦烘櫙鑱斿姩鏁版嵁");
  }

  /** 鑾峰彇鍦烘櫙鑱斿姩璇︾粏淇℃伅 */
  @Operation(summary = "鑾峰彇鍦烘櫙鑱斿姩璇︾粏淇℃伅")
  @GetMapping(value = "/{id}")
  public AjaxResult<SceneLinkage> getInfo(@PathVariable("id") Long id) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    if (!sceneLinkageService.checkSelf(id, iotUser.getUnionId()) && !iotUser.isAdmin()) {
      throw new IoTException("鍦烘櫙娌℃湁鎿嶄綔鏉冮檺锛?);
    }
    return AjaxResult.success(sceneLinkageService.selectSceneLinkageById(id));
  }

  /** 鏂板鍦烘櫙鑱斿姩 */
  @Operation(summary = "鏂板鍦烘櫙鑱斿姩")
  @PostMapping
  @Log(title = "鏂板鍦烘櫙鑱斿姩", businessType = BusinessType.INSERT)
  public AjaxResult<Void> add(@RequestBody SceneLinkageBO sceneLinkage) throws Exception {
    String unionId = loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId();
    sceneLinkage.setCreateBy(unionId);
    sceneLinkage.setCreateTime(new Date());
    sceneLinkage.setUpdateBy(unionId);
    sceneLinkage.setUpdateTime(new Date());
    int rows = sceneLinkageService.insertSceneLinkage(sceneLinkage);
    return AjaxResult.toAjax(rows);
  }

  /** 淇敼鍦烘櫙鑱斿姩 */
  @Operation(summary = "淇敼鍦烘櫙鑱斿姩")
  @PutMapping
  @Log(title = "淇敼鍦烘櫙鑱斿姩", businessType = BusinessType.UPDATE)
  public AjaxResult<Void> edit(@RequestBody SceneLinkageBO sceneLinkage) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    if (!sceneLinkageService.checkSelf(sceneLinkage.getId(), iotUser.getUnionId())
        && !iotUser.isAdmin()) {
      throw new IoTException("鍦烘櫙娌℃湁鎿嶄綔鏉冮檺锛?);
    }
    sceneLinkage.setUpdateBy(SecurityUtils.getUnionId());
    sceneLinkage.setUpdateTime(new Date());
    return AjaxResult.toAjax(sceneLinkageService.updateSceneLinkage(sceneLinkage));
  }

  /** 鍒犻櫎鍦烘櫙鑱斿姩 */
  @Operation(summary = "鍒犻櫎鍦烘櫙鑱斿姩")
  @DeleteMapping("/{ids}")
  @Log(title = "鍒犻櫎鍦烘櫙鑱斿姩", businessType = BusinessType.DELETE)
  public AjaxResult<Void> remove(@PathVariable Long[] ids) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    if (!sceneLinkageService.checkSelf(ids[0], iotUser.getUnionId()) && !iotUser.isAdmin()) {
      throw new IoTException("鍦烘櫙娌℃湁鎿嶄綔鏉冮檺锛?);
    }
    return AjaxResult.toAjax(sceneLinkageService.deleteSceneLinkageByIds(ids));
  }

  /** 鎵嬪姩瑙﹀彂鍦烘櫙 */
  @Operation(summary = "鎵嬪姩瑙﹀彂鍦烘櫙")
  @GetMapping(value = "/exec/{id}")
  @Log(title = "鎵嬪姩瑙﹀彂鍦烘櫙", businessType = BusinessType.OTHER)
  public AjaxResult<Void> manualExec(@PathVariable("id") Long id) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    if (!sceneLinkageService.checkSelf(id, iotUser.getUnionId()) && !iotUser.isAdmin()) {
      throw new IoTException("鍦烘櫙娌℃湁鎿嶄綔鏉冮檺锛?);
    }
    List<ExeRunContext> runContexts = sceneLinkageService.functionDown(id);
    logger.info("鎵嬪姩瑙﹀彂鎵ц鎴愬姛={}", runContexts);
    return AjaxResult.success("瑙﹀彂鎴愬姛");
  }

  /** 鏌ヨId鍦烘櫙鑱斿姩鎵ц鏃ュ織锛堝垎椤碉級 */
  @Operation(summary = "鏌ヨ鍦烘櫙鑱斿姩鎵ц鏃ュ織")
  @GetMapping("/log/{sceneId}")
  public TableDataInfo logList(
      @PathVariable("sceneId") String sceneId,
      @RequestParam(defaultValue = "1") int pageNum,
      @RequestParam(defaultValue = "10") int pageSize) {
    return getDataTable(sceneLinkageService.getSceneLinkageLogPage(sceneId, pageNum, pageSize));
  }

  /** 鏌ヨ鍦烘櫙鑱斿姩鎵ц鏃ュ織锛堝垎椤碉級 */
  @Operation(summary = "鏌ヨ鍦烘櫙鑱斿姩鎵ц鏃ュ織鍒楄〃")
  @GetMapping("/log/page")
  public TableDataInfo getRuleLogPage(
      @RequestParam(required = false) String cName,
      @RequestParam(required = false) Byte cStatus,
      @RequestParam(required = false) String cId,
      @RequestParam(required = false) Byte cType,
      @RequestParam(required = false) String triggerType,
      @RequestParam(required = false) String createTimeStart,
      @RequestParam(required = false) String createTimeEnd,
      @RequestParam(defaultValue = "1") int pageNum,
      @RequestParam(defaultValue = "10") int pageSize) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    IoTDeviceRuleLog ioTDeviceRuleLog = new IoTDeviceRuleLog();
    if (iotUser.isAdmin()) {
      ioTDeviceRuleLog.setCreateBy(null);
    } else {
      ioTDeviceRuleLog.setCreateBy(SecurityUtils.getUnionId());
    }
    ioTDeviceRuleLog.setCName(cName);
    ioTDeviceRuleLog.setCStatus(cStatus);
    ioTDeviceRuleLog.setCId(cId);
    ioTDeviceRuleLog.setCType(cType);
    // 澶勭悊鏃堕棿鑼冨洿
    if (StrUtil.isNotBlank(createTimeStart)) {
      try {
        ioTDeviceRuleLog.setCreateTime(DateUtil.parse(createTimeStart));
      } catch (Exception e) {
        // 蹇界暐鏃堕棿瑙ｆ瀽閿欒
      }
    }
    if (StrUtil.isNotBlank(createTimeEnd)) {
      try {
        ioTDeviceRuleLog.setUpdateTime(DateUtil.parse(createTimeEnd));
      } catch (Exception e) {
        // 蹇界暐鏃堕棿瑙ｆ瀽閿欒
      }
    }
    startPage();
    return getDataTable(
        sceneLinkageService.getRuleLogPageWithSceneInfo(ioTDeviceRuleLog, triggerType));
  }
}

