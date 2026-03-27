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

import cn.universal.admin.system.service.ISysConfigService;
import cn.universal.common.annotation.Log;
import cn.universal.common.constant.IoTUserConstants;
import cn.universal.common.enums.BusinessType;
import cn.universal.persistence.entity.admin.SysConfig;
import cn.universal.persistence.page.TableDataInfo;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.security.BaseController;
import cn.universal.security.utils.SecurityUtils;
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

/** 鍙傛暟閰嶇疆 淇℃伅鎿嶄綔澶勭悊 @Author ruoyi */
@RestController
@RequestMapping("admin/system/config")
public class SysConfigController extends BaseController {

  @Autowired private ISysConfigService configService;

  /** 鑾峰彇鍙傛暟閰嶇疆鍒楄〃 */
  @GetMapping("/list")
  public TableDataInfo list(SysConfig config) {
    startPage();
    List<SysConfig> list = configService.selectConfigList(config);
    return getDataTable(list);
  }

  //    @PostMapping("/export")
  //    public void export(HttpServletResponse response, SysConfig config)
  //    {
  //        List<SysConfig> list = configService.selectConfigList(config);
  //        ExcelUtil<SysConfig> util = new ExcelUtil<SysConfig>(SysConfig.class);
  //        util.exportExcel(response, list, "鍙傛暟鏁版嵁");
  //    }

  /** 鏍规嵁鍙傛暟缂栧彿鑾峰彇璇︾粏淇℃伅 */
  @GetMapping(value = "/{configId}")
  public AjaxResult getInfo(@PathVariable Long configId) {
    return AjaxResult.success(configService.selectConfigById(configId));
  }

  /** 鏍规嵁鍙傛暟閿悕鏌ヨ鍙傛暟鍊?*/
  @GetMapping(value = "/configKey/{configKey}")
  public AjaxResult getConfigKey(@PathVariable String configKey) {
    return AjaxResult.success(configService.selectConfigByKey(configKey));
  }

  /** 鏂板鍙傛暟閰嶇疆 */
  @PostMapping
  @Log(title = "鏂板鍙傛暟閰嶇疆", businessType = BusinessType.INSERT)
  public AjaxResult add(@Validated @RequestBody SysConfig config) {
    if (IoTUserConstants.NOT_UNIQUE.equals(configService.checkConfigKeyUnique(config))) {
      return AjaxResult.error("鏂板鍙傛暟'" + config.getConfigName() + "'澶辫触锛屽弬鏁伴敭鍚嶅凡瀛樺湪");
    }
    config.setCreateBy(SecurityUtils.getUnionId());
    return toAjax(configService.insertConfig(config));
  }

  /** 淇敼鍙傛暟閰嶇疆 */
  @PutMapping
  @Log(title = "淇敼鍙傛暟閰嶇疆", businessType = BusinessType.UPDATE)
  public AjaxResult edit(@Validated @RequestBody SysConfig config) {
    if (IoTUserConstants.NOT_UNIQUE.equals(configService.checkConfigKeyUnique(config))) {
      return AjaxResult.error("淇敼鍙傛暟'" + config.getConfigName() + "'澶辫触锛屽弬鏁伴敭鍚嶅凡瀛樺湪");
    }
    config.setUpdateBy(SecurityUtils.getUnionId());
    return toAjax(configService.updateConfig(config));
  }

  /** 鍒犻櫎鍙傛暟閰嶇疆 */
  @DeleteMapping("/{configIds}")
  @Log(title = "鍒犻櫎鍙傛暟閰嶇疆", businessType = BusinessType.DELETE)
  public AjaxResult remove(@PathVariable Long[] configIds) {
    configService.deleteConfigByIds(configIds);
    return success();
  }

  /** 鍒锋柊鍙傛暟缂撳瓨 */
  @DeleteMapping("/refreshCache")
  @Log(title = "鍒锋柊缂撳瓨", businessType = BusinessType.OTHER)
  public AjaxResult refreshCache() {
    configService.resetConfigCache();
    return AjaxResult.success();
  }
}

