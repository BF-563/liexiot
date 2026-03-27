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
import cn.universal.admin.system.service.ISysDictDataService;
import cn.universal.admin.system.service.ISysDictTypeService;
import cn.universal.persistence.entity.admin.SysDictData;
import cn.universal.persistence.entity.admin.vo.SysDictDataVo;
import cn.universal.persistence.page.TableDataInfo;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.security.BaseController;
import cn.universal.security.utils.SecurityUtils;
import java.util.ArrayList;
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
@RequestMapping("admin/system/dict/data")
public class SysDictDataController extends BaseController {

  @Autowired private ISysDictDataService dictDataService;

  @Autowired private ISysDictTypeService dictTypeService;

  @GetMapping("/list")
  public TableDataInfo list(SysDictDataVo dictData) {
    startPage();
    return getDataTable(dictDataService.selectPageDictDataList(dictData));
  }

  //  @GetMapping("/export")
  //  public AjaxResult export(SysDictData dictData) {
  //    List<SysDictData> list = dictDataService.selectDictDataList(dictData);
  //    ExcelUtil<SysDictData> util = new ExcelUtil<SysDictData>(SysDictData.class);
  //    return util.exportExcel(list, "瀛楀吀鏁版嵁");
  //  }

  /** 鏌ヨ瀛楀吀鏁版嵁璇︾粏 */
  @GetMapping(value = "/{dictCode}")
  public AjaxResult getInfo(@PathVariable Long dictCode) {
    return AjaxResult.success(dictDataService.selectDictDataById(dictCode));
  }

  /** 鏍规嵁瀛楀吀绫诲瀷鏌ヨ瀛楀吀鏁版嵁淇℃伅 */
  @GetMapping(value = "/type/{dictType}")
  public AjaxResult dictType(@PathVariable String dictType) {
    List<SysDictData> data = dictTypeService.selectDictDataByType(dictType);
    if (Validator.isNull(data)) {
      data = new ArrayList<SysDictData>();
    }
    return AjaxResult.success(data);
  }

  /** 鏍规嵁瀛楀吀绫诲瀷鏁扮粍鏌ヨ瀛楀吀鏁版嵁淇℃伅 */
  @GetMapping(value = "/types/{dictType}")
  public AjaxResult dictType(@PathVariable String[] dictType) {
    return AjaxResult.success(dictDataService.selectDictDataByTypes(dictType));
  }

  /** 鏂板瀛楀吀绫诲瀷 */
  @PostMapping
  public AjaxResult add(@Validated @RequestBody SysDictData dict) {
    dict.setCreateBy(SecurityUtils.getUnionId());
    dict.setCreateTime(new Date());
    return toAjax(dictDataService.insertDictData(dict));
  }


  /** 淇敼淇濆瓨瀛楀吀绫诲瀷 */
  @PutMapping
  public AjaxResult edit(@Validated @RequestBody SysDictData dict) {
    dict.setUpdateBy(SecurityUtils.getUnionId());
    dict.setUpdateTime(new Date());
    return toAjax(dictDataService.updateDictData(dict));
  }

  /** 鍒犻櫎瀛楀吀绫诲瀷 */
  @DeleteMapping("/{dictCodes}")
  public AjaxResult remove(@PathVariable Long[] dictCodes) {
    dictDataService.deleteDictDataByIds(dictCodes);
    return success();
  }
}

