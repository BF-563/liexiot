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

import cn.universal.admin.system.service.ISysDictTypeService;
import cn.universal.common.constant.IoTUserConstants;
import cn.universal.persistence.entity.admin.SysDictType;
import cn.universal.persistence.page.TableDataInfo;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.security.BaseController;
import cn.universal.security.utils.SecurityUtils;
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

/** 鏁版嵁瀛楀吀淇℃伅 @Author ruoyi */
@RestController
@RequestMapping("admin/system/dict/type")
public class SysDictTypeController extends BaseController {

  @Autowired private ISysDictTypeService dictTypeService;

  @GetMapping("/list")
  public TableDataInfo list(SysDictType dictType) {
    startPage();
    return getDataTable(dictTypeService.selectPageDictTypeList(dictType));
  }

  //  @GetMapping("/export")
  //  public AjaxResult export(SysDictType dictType) {
  //    List<SysDictType> list = dictTypeService.selectDictTypeList(dictType);
  //    ExcelUtil<SysDictType> util = new ExcelUtil<SysDictType>(SysDictType.class);
  //    return util.exportExcel(list, "瀛楀吀绫诲瀷");
  //  }

  /** 鏌ヨ瀛楀吀绫诲瀷璇︾粏 */
  @GetMapping(value = "/{dictId}")
  public AjaxResult getInfo(@PathVariable Long dictId) {
    return AjaxResult.success(dictTypeService.selectDictTypeById(dictId));
  }

  /** 鏂板瀛楀吀绫诲瀷 */
  @PostMapping
  public AjaxResult add(@Validated @RequestBody SysDictType dict) {
    if (IoTUserConstants.NOT_UNIQUE.equals(dictTypeService.checkDictTypeUnique(dict))) {
      return error("鏂板瀛楀吀'" + dict.getDictName() + "'澶辫触锛屽瓧鍏哥被鍨嬪凡瀛樺湪");
    }
    dict.setCreateBy(SecurityUtils.getUnionId());
    dict.setCreateTime(new Date());
    return toAjax(dictTypeService.insertDictType(dict));
  }

  /** 淇敼瀛楀吀绫诲瀷 */
  @PutMapping
  public AjaxResult edit(@Validated @RequestBody SysDictType dict) {
    if (IoTUserConstants.NOT_UNIQUE.equals(dictTypeService.checkDictTypeUnique(dict))) {
      return error("淇敼瀛楀吀'" + dict.getDictName() + "'澶辫触锛屽瓧鍏哥被鍨嬪凡瀛樺湪");
    }
    dict.setUpdateBy(SecurityUtils.getUnionId());
    dict.setUpdateTime(new Date());
    return toAjax(dictTypeService.updateDictType(dict));
  }

  /** 鍒犻櫎瀛楀吀绫诲瀷 */
  @DeleteMapping("/{dictIds}")
  public AjaxResult remove(@PathVariable Long[] dictIds) {
    dictTypeService.deleteDictTypeByIds(dictIds);
    return success();
  }

  /** 鍒锋柊瀛楀吀缂撳瓨 */
  @DeleteMapping("/refreshCache")
  public AjaxResult refreshCache() {
    dictTypeService.resetDictCache();
    return success();
  }

  /** 鑾峰彇瀛楀吀閫夋嫨妗嗗垪琛?*/
  @GetMapping("/optionselect")
  public AjaxResult optionselect() {
    List<SysDictType> dictTypes = dictTypeService.selectDictTypeAll();
    return AjaxResult.success(dictTypes);
  }
}

