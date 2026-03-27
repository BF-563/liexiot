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
import cn.universal.admin.platform.service.IIoTDeviceFunctionTaskService;
import cn.universal.admin.platform.service.IIoTDeviceService;
import cn.universal.admin.system.service.IIoTUserApplicationService;
import cn.universal.common.domain.R;
import cn.universal.common.exception.IoTException;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.IoTUserApplication;
import cn.universal.persistence.entity.bo.IoTDeviceBO;
import cn.universal.persistence.entity.bo.IoTDeviceFunctionHistoryBO;
import cn.universal.persistence.entity.bo.IoTDeviceFunctionTaskBO;
import cn.universal.persistence.entity.vo.IoTDeviceFunctionHistoryVO;
import cn.universal.persistence.entity.vo.IoTDeviceFunctionTaskVO;
import cn.universal.persistence.entity.vo.IoTUserApplicationVO;
import cn.universal.persistence.page.TableDataInfo;
import cn.universal.security.BaseController;
import cn.universal.security.utils.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 鎵归噺鎸囦护 @Author ruoyi
 *
 * @since 2024-12-24
 */
@RestController
@Tag(name = "鎵归噺鎸囦护")
@RequestMapping("/admin/v1/function/batch")
public class IoTBatchFunsController extends BaseController {

  @Autowired private IIoTDeviceService iIotDeviceService;

  @Resource private IIoTDeviceFunctionTaskService iIoTDeviceFunctionTaskService;
  @Resource private IIoTUserApplicationService iotUserApplicationService;

  /** 鏌ヨ璁惧鍒楄〃 */
  @Operation(summary = "鏌ヨ璁惧鍒楄〃")
  @GetMapping("/dev/list")
  public TableDataInfo list(IoTDeviceBO ioTDeviceBO) {
    if (StrUtil.isBlank(ioTDeviceBO.getProductKey())
        && StrUtil.isBlank(ioTDeviceBO.getDeviceId())) {
      throw new IoTException("璁惧搴忓垪鍙锋垨浜у搧涓嶈兘涓虹┖");
    }
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    startPage();
    List<IoTDevice> list = iIotDeviceService.selectDevInstanceListWithTags(ioTDeviceBO, iotUser);
    return getDataTable(list);
  }

  /** 鏌ヨ浠诲姟鍒楄〃 */
  @Operation(summary = "鏌ヨ浠诲姟鍒楄〃")
  @GetMapping("/task/list")
  public TableDataInfo taskList(IoTDeviceFunctionTaskBO bo) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    startPage();
    List<IoTDeviceFunctionTaskVO> list = iIoTDeviceFunctionTaskService.selectTaskList(bo, iotUser);
    return getDataTable(list);
  }

  /** 鏍规嵁浠诲姟id鏌ヨ涓嬪彂鍘嗗彶鍒楄〃 */
  @Operation(summary = "鏍规嵁浠诲姟id鏌ヨ涓嬪彂鍘嗗彶鍒楄〃")
  @GetMapping("/task/history")
  public TableDataInfo taskHistory(IoTDeviceFunctionHistoryBO bo) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    startPage();
    List<IoTDeviceFunctionHistoryVO> list =
        iIoTDeviceFunctionTaskService.queryFunctionListByTaskId(bo, iotUser);
    return getDataTable(list);
  }

  /** 鏂板缓鎵归噺涓嬪彂浠诲姟 */
  @Operation(summary = "鏂板缓鎵归噺涓嬪彂浠诲姟")
  @PostMapping("/task")
  public R addFunctionTask(@RequestBody IoTDeviceFunctionTaskBO ioTDeviceFunctionTaskBO) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    return R.toAjax(
        iIoTDeviceFunctionTaskService.addFunctionTask(ioTDeviceFunctionTaskBO, iotUser) ? 1 : 0);
  }

  /** 閲嶆柊涓嬪彂浠诲姟 */
  @Operation(summary = "閲嶆柊涓嬪彂浠诲姟")
  @PostMapping("/task/retry")
  public R retryFunctionTask(@RequestBody IoTDeviceFunctionTaskBO ioTDeviceFunctionTaskBO) {
    return R.toAjax(
        iIoTDeviceFunctionTaskService.retryFunctionTask(ioTDeviceFunctionTaskBO) ? 1 : 0);
  }

  /** 璁惧鍨嬪彿绫诲瀷鍒楄〃 */
  @Operation(summary = "璁惧鍨嬪彿绫诲瀷鍒楄〃")
  @GetMapping("/product/list/{id}")
  public R<List<IoTProduct>> productList(@PathVariable("id") Long applicationId) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    List<IoTProduct> list =
        iIotDeviceService.selectProductListInBatchFunction(applicationId, iotUser);
    return R.ok(list);
  }

  /** 鏌ヨ鐢ㄦ埛搴旂敤淇℃伅鍒楄〃 */
  @Operation(summary = "鏌ヨ鐢ㄦ埛搴旂敤鍒楄〃")
  @GetMapping("/application/list")
  public R<List<IoTUserApplicationVO>> selectApplicationList(IoTUserApplication application) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    List<IoTUserApplicationVO> list =
        iotUserApplicationService.selectApplicationList(application, iotUser);
    List<IoTUserApplicationVO> result = new ArrayList<>();
    list.forEach(
        iotUserApplicationVo -> {
          IoTUserApplicationVO vo = new IoTUserApplicationVO();
          vo.setAppUniqueId(iotUserApplicationVo.getAppUniqueId());
          vo.setAppName(iotUserApplicationVo.getAppName());
          result.add(vo);
        });
    return R.ok(result);
  }
}

