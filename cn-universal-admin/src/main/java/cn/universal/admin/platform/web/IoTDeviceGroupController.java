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

import cn.universal.admin.platform.service.IIoTDeviceGroupService;
import cn.universal.common.annotation.Log;
import cn.universal.common.enums.BusinessType;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.bo.IoTDeviceGroupBO;
import cn.universal.persistence.entity.vo.IoTDeviceGroupVO;
import cn.universal.persistence.page.TableDataInfo;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.security.BaseController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
 * 璁惧鍒嗙粍Controller
 *
 * @since 2025-12-30
 */
@RestController
@Tag(name = "璁惧鍒嗙粍绠＄悊", description = "璁惧鍒嗙粍绠＄悊")
@RequestMapping("/admin/v1/instance/group")
public class IoTDeviceGroupController extends BaseController {

  @Autowired private IIoTDeviceGroupService devGroupService;

  /** 鏌ヨ璁惧鍒嗙粍鍒楄〃 */
  @Operation(summary = "鏌ヨ璁惧鍒嗙粍鏍?)
  @GetMapping("/list")
  public AjaxResult<List<IoTDeviceGroupVO>> list() {
    List<IoTDeviceGroupVO> ioTDeviceGroupVO = devGroupService.selectDevGroupList();
    return AjaxResult.success(ioTDeviceGroupVO);
  }

  /** 鑾峰彇璁惧鍒嗙粍璇︾粏淇℃伅 */
  @Operation(summary = "鑾峰彇璁惧鍒嗙粍璇︾粏淇℃伅")
  @GetMapping(value = "/{id}")
  public AjaxResult<IoTDeviceGroupVO> getInfo(@PathVariable("id") Long id) {
    return AjaxResult.success(devGroupService.selectDevGroupById(id));
  }

  /** 鏂板璁惧鍒嗙粍 */
  @Operation(summary = "鏂板璁惧鍒嗙粍")
  @PostMapping
  @Log(title = "鏂板璁惧鍒嗙粍", businessType = BusinessType.INSERT)
  public AjaxResult<Void> add(@RequestBody IoTDeviceGroupBO devGroup) {
    return devGroupService.insertDevGroup(devGroup);
  }

  /** 淇敼璁惧鍒嗙粍 */
  @Operation(summary = "淇敼璁惧鍒嗙粍")
  @PutMapping
  @Log(title = "淇敼璁惧鍒嗙粍", businessType = BusinessType.UPDATE)
  public AjaxResult<Void> edit(@RequestBody IoTDeviceGroupBO devGroup) {
    devGroupService.updateDevGroup(devGroup);
    return AjaxResult.success();
  }

  /** 鍒犻櫎璁惧鍒嗙粍 */
  @Operation(summary = "鍒犻櫎璁惧鍒嗙粍")
  @DeleteMapping("/{id}")
  @Log(title = "鍒犻櫎璁惧鍒嗙粍", businessType = BusinessType.DELETE)
  public AjaxResult<Void> remove(@PathVariable("id") Long id) {
    return devGroupService.deleteDevGroupById(id);
  }

  /** 鎵归噺缁戝畾璁惧鍒板垎缁?*/
  @Operation(summary = "鎵归噺缁戝畾璁惧鍒板垎缁?)
  @PostMapping("/binds")
  @Log(title = "鎵归噺缁戝畾璁惧鍒板垎缁?, businessType = BusinessType.INSERT)
  public AjaxResult<Void> binds(@RequestBody IoTDeviceGroupBO devGroup) {
    return devGroupService.bindDevToGroup(devGroup);
  }

  /** 鏌ヨ鍒嗙粍涓嬬殑璁惧鍒楄〃 */
  @GetMapping("/device/list")
  public TableDataInfo getDeviceList(String groupId) {
    startPage();
    List<IoTDevice> list = devGroupService.selectDevInstanceListByGroupId(groupId);
    return getDataTable(list);
  }

  /** 瑙ｉ櫎缁戝畾 */
  @Operation(summary = "瑙ｉ櫎缁戝畾")
  @Log(title = "瑙ｉ櫎缁戝畾", businessType = BusinessType.OTHER)
  @DeleteMapping("/{groupId}/{devId}")
  public AjaxResult<Void> unBind(
      @PathVariable("groupId") String groupId, @PathVariable("devId") String[] devId) {
    return devGroupService.unBindDevByGroupId(groupId, devId);
  }
}

