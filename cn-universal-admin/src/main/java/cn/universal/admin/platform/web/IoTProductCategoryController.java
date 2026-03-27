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

package cn.universal.admin.platform.web;

import cn.hutool.core.util.StrUtil;
import cn.universal.admin.platform.service.IIoTProductSortService;
import cn.universal.common.annotation.Log;
import cn.universal.common.enums.BusinessType;
import cn.universal.common.exception.IoTException;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.IoTProductSort;
import cn.universal.persistence.entity.bo.RuleModelBO.IoTProductSortBO;
import cn.universal.persistence.mapper.IoTProductMapper;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.security.BaseController;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 浜у搧鍒嗙被Controller @Author gitee.com/LiexIoT
 *
 * @since 2025-12-29
 */
@RestController
@RequestMapping("/admin/sort")
public class IoTProductCategoryController extends BaseController {

  @Autowired private IIoTProductSortService devProductSortService;
  @Resource private IoTProductMapper ioTProductMapper;

  /** 鏌ヨ浜у搧鍒嗙被鍒楄〃 */
  @GetMapping("/list")
  public AjaxResult list(IoTProductSort ioTProductSort) {
    List<IoTProductSort> list = devProductSortService.selectDevProductSortList(ioTProductSort);
    return AjaxResult.success(list);
  }

  /** 鑾峰彇浜у搧鍒嗙被鏍戠粨鏋?*/
  @GetMapping("/tree")
  public AjaxResult getTree() {
    List<IoTProductSort> tree = devProductSortService.getProductSortTree();
    return AjaxResult.success(tree);
  }

  /** 鑾峰彇浜у搧鍒嗙被璇︾粏淇℃伅 */
  @GetMapping(value = "/{id}")
  public AjaxResult getInfo(@PathVariable("id") String id) {
    return AjaxResult.success(devProductSortService.selectDevProductSortById(id));
  }

  /** 鑾峰彇浜у搧鍒嗙被璇︾粏淇℃伅 */
  @PostMapping(value = "/info")
  public AjaxResult getInfo(@RequestBody IoTProductSort ioTProductSort) {
    if (StrUtil.isBlank(ioTProductSort.getId())) {
      AjaxResult.success();
    }
    return AjaxResult.success(
        devProductSortService.selectDevProductSortById(ioTProductSort.getId()));
  }

  /** 鏂板浜у搧鍒嗙被锛堜娇鐢˙O锛?*/
  @PostMapping("/add")
  @Log(title = "鏂板浜у搧鍒嗙被", businessType = BusinessType.INSERT)
  public AjaxResult addWithBo(@Valid @RequestBody IoTProductSortBO bo) {
    try {
      int result = devProductSortService.insertDevProductSort(bo);
      return toAjax(result);
    } catch (IllegalArgumentException e) {
      return AjaxResult.error(e.getMessage());
    } catch (Exception e) {
      return AjaxResult.error("鏂板浜у搧鍒嗙被澶辫触锛? + e.getMessage());
    }
  }

  /** 淇敼浜у搧鍒嗙被锛堜娇鐢˙O锛?*/
  @PutMapping("/edit")
  @Log(title = "淇敼浜у搧鍒嗙被", businessType = BusinessType.UPDATE)
  public AjaxResult editWithBo(@Valid @RequestBody IoTProductSortBO bo) {
    try {
      int result = devProductSortService.updateDevProductSort(bo);
      return toAjax(result);
    } catch (IllegalArgumentException e) {
      return AjaxResult.error(e.getMessage());
    } catch (Exception e) {
      return AjaxResult.error("淇敼浜у搧鍒嗙被澶辫触锛? + e.getMessage());
    }
  }

  /** 鏂板浜у搧鍒嗙被锛堝師鏈夋柟娉曪紝淇濇寔鍏煎鎬э級 */
  @PostMapping
  @Log(title = "鏂板浜у搧鍒嗙被", businessType = BusinessType.INSERT)
  public AjaxResult add(@RequestBody IoTProductSort ioTProductSort) {
    return toAjax(devProductSortService.insertDevProductSort(ioTProductSort));
  }

  /** 淇敼浜у搧鍒嗙被锛堝師鏈夋柟娉曪紝淇濇寔鍏煎鎬э級 */
  @PutMapping
  @Log(title = "淇敼浜у搧鍒嗙被", businessType = BusinessType.UPDATE)
  public AjaxResult edit(@RequestBody IoTProductSort ioTProductSort) {
    return toAjax(devProductSortService.updateDevProductSort(ioTProductSort));
  }

  /** 鍒犻櫎浜у搧鍒嗙被 */
  @DeleteMapping("/{ids}")
  @Log(title = "鍒犻櫎浜у搧鍒嗙被", businessType = BusinessType.DELETE)
  public AjaxResult remove(@PathVariable String[] ids) {
    for (String id : ids) {
      IoTProductSort ioTProductSort = devProductSortService.selectDevProductSortById(id);
      if (ioTProductSort.getHasChild() == 1) {
        throw new IoTException("璇ュ垎绫讳笅鏈夊瓙鍒嗙被");
      }
      IoTProduct ioTProduct = IoTProduct.builder().classifiedId(id).build();
      List<IoTProduct> ioTProductList = ioTProductMapper.select(ioTProduct);
      if (!ioTProductList.isEmpty()) {
        throw new IoTException("璇ュ垎绫讳笅鏈変骇鍝?);
      }
    }
    return toAjax(devProductSortService.deleteDevProductSortByIds(ids));
  }

  /** 鑾峰彇鑿滃崟涓嬫媺鏍戝垪琛?*/
  @GetMapping("/treeselect")
  public AjaxResult treeselect(IoTProductSort productSort) {
    List<IoTProductSort> productSortList =
        devProductSortService.selectDevProductSortList(productSort);
    return AjaxResult.success(devProductSortService.buildProductSortTree(productSortList));
  }
}

