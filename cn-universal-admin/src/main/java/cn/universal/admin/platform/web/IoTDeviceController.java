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

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.universal.admin.common.utils.ExcelUtil;
import cn.universal.admin.platform.service.IIoTDeviceService;
import cn.universal.admin.system.service.IIoTUserApplicationService;
import cn.universal.admin.system.service.IoTDeviceProtocolService;
import cn.universal.common.annotation.Log;
import cn.universal.common.domain.R;
import cn.universal.common.enums.BusinessType;
import cn.universal.common.exception.IoTException;
import cn.universal.common.poi.ExcelTemplate;
import cn.universal.core.service.IUP;
import cn.universal.core.service.IoTDownlFactory;
import cn.universal.dm.device.service.impl.IoTProductDeviceService;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.IoTDeviceShadow;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.IoTUserApplication;
import cn.universal.persistence.entity.bo.IoTDeviceBO;
import cn.universal.persistence.entity.bo.IoTGwDeviceBO;
import cn.universal.persistence.entity.vo.GwIoTDeviceVo;
import cn.universal.persistence.entity.vo.IoTDeviceCompanyVO;
import cn.universal.persistence.entity.vo.IoTDeviceModelVO;
import cn.universal.persistence.mapper.IoTProductMapper;
import cn.universal.persistence.page.TableDataInfo;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.security.BaseController;
import cn.universal.security.utils.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 璁惧Controller @Author ruoyi
 *
 * @since 2025-12-24
 */
@RestController
@RequestMapping("/admin/v1/device")
public class IoTDeviceController extends BaseController {

  @Autowired private IIoTDeviceService iIotDeviceService;

  @Resource private IoTProductDeviceService iotProductDeviceService;

  @Resource private IoTDeviceProtocolService ioTDeviceProtocolService;

  @Resource private IIoTUserApplicationService iIotUserApplicationService;

  @Resource private IoTProductMapper ioTProductMapper;

  /** 鏌ヨ璁惧鍒楄〃 */
  @GetMapping("/list")
  public TableDataInfo list(IoTDevice ioTDevice) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    startPage();
    List<IoTDevice> list = iIotDeviceService.selectDevInstanceList(ioTDevice, iotUser);
    return getDataTable(list);
  }

  /** 鏂帮細鎸夌涓夋柟骞冲彴杩囨护鐨勮澶囧垪琛紙鐢ㄤ簬钀ょ煶/涔愭锛?*/
  @GetMapping("/listByPlatform")
  public TableDataInfo listByPlatform(
      IoTDevice ioTDevice,
      @RequestParam(value = "thirdPlatform", required = false) String thirdPlatform) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    startPage();
    List<IoTDevice> list =
        iIotDeviceService.selectDevInstanceListByPlatform(ioTDevice, iotUser, thirdPlatform);
    return getDataTable(list);
  }

  /** 鏌ヨ鍒嗙粍鏈粦瀹氳澶囧垪琛?*/
  @GetMapping("/list/{groupId}")
  public TableDataInfo list(@PathVariable("groupId") String groupId, IoTDevice ioTDevice) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    startPage();
    List<IoTDevice> list =
        iIotDeviceService.selectNotBindDevInstanceList(groupId, ioTDevice, iotUser);
    return getDataTable(list);
  }

  /** 鏌ヨ鏈粦瀹氱殑璁惧鍒楄〃 */
  @GetMapping("/unlist")
  public TableDataInfo unlist(IoTDevice ioTDevice) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    startPage();
    List<IoTDevice> list = iIotDeviceService.selectDevInstanceUnList(ioTDevice, iotUser);
    return getDataTable(list);
  }

  /** 瀵煎嚭璁惧鍒楄〃 */
  @PostMapping("/export")
  @Log(title = "瀵煎嚭璁惧鍒楄〃", businessType = BusinessType.EXPORT)
  public void export(HttpServletResponse response, IoTDevice ioTDevice) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    List<IoTDevice> list = iIotDeviceService.selectDevInstanceForExport(ioTDevice, iotUser);
    ExcelUtil<IoTDevice> util = new ExcelUtil<IoTDevice>(IoTDevice.class);
    util.exportExcel(response, list, "璁惧鏁版嵁");
  }

  @Operation(summary = "璁惧妯℃澘涓嬭浇")
  @PostMapping("/import/template")
  public void importTemplate(
      @RequestParam() @Parameter(description = "浜у搧缂栧彿", required = true) String productKey,
      HttpServletResponse response) {
    ExcelTemplate excelTemplate = iIotDeviceService.importTemplateExcel(productKey);
    excelTemplate.exportExcel(response);
  }

  /** 瀵煎叆璁惧鍒楄〃 */
  @PostMapping("/import")
  @Log(title = "璁惧鎵归噺瀵煎叆", businessType = BusinessType.IMPORT)
  public AjaxResult<Void> importDevice(
      MultipartFile file,
      @RequestParam() @Parameter(description = "浜у搧缂栧彿", required = true) String productKey,
      @RequestParam(required = false) @Parameter(description = "鐖惰澶嘾eviceId", required = false)
          String deviceId)
      throws Exception {

    ExcelUtil<IoTDevice> util = new ExcelUtil<>(IoTDevice.class);
    IoTProduct ioTProduct = ioTProductMapper.getProductByProductKey(productKey);
    if (Objects.isNull(ioTProduct)) {
      return AjaxResult.error("娌℃湁鎵惧埌浜у搧");
    }
    // 姣忎竴鍒楃殑鏍囬锛宭ist闆嗗悎锛屾爣棰樻墍鍦ㄨ鏁?- 1
    List<IoTDevice> devicesImport = util.importExcel(file.getInputStream(), 1);

    int num = iIotDeviceService.importDevice(devicesImport, ioTProduct, deviceId);
    return AjaxResult.success(String.format("鎴愬姛瀵煎叆%s鏉℃暟鎹?, num));
  }

  /** 鑾峰彇璁惧璇︾粏淇℃伅 */
  @GetMapping(value = "/{id}")
  public AjaxResult getIotDeviceInfo(@PathVariable("id") String id) {
    IoTDevice ioTDevice = iIotDeviceService.selectDevInstanceById(id);
    int count = ioTDeviceProtocolService.countProtocol(ioTDevice.getProductKey());
    IoTDeviceBO ioTDeviceBO = new IoTDeviceBO();
    BeanUtil.copyProperties(ioTDevice, ioTDeviceBO);
    // 鏌ヨ缃戝叧浜у搧淇℃伅
    if (StrUtil.isNotBlank(ioTDeviceBO.getGwProductKey())) {
      IoTDevice parentDevice =
          iIotDeviceService.selectIoTDevice(
              ioTDeviceBO.getGwProductKey(), ioTDevice.getExtDeviceId());
      if (ObjectUtil.isNotNull(parentDevice)) {
        ioTDeviceBO.setGwDeviceInfo(
            parentDevice.getDeviceId() + "(" + parentDevice.getDeviceName() + ")");
      }
    }
    if (StrUtil.isNotBlank(ioTDevice.getApplication())) {
      ioTDeviceBO.setApplication(
          iIotUserApplicationService.selectApplicationName(ioTDevice.getApplication()));
    }
    ioTDeviceBO.setDevGroupName(iIotDeviceService.selectDevInstanceGroupName(ioTDevice.getIotId()));
    ioTDeviceBO.setHasProtocol(count > 0);
    return AjaxResult.success(ioTDeviceBO);
  }

  /** 鏂板璁惧 */
  @PostMapping
  @Log(title = "鏂板璁惧", businessType = BusinessType.INSERT)
  public R add(@RequestBody IoTDeviceBO devInstancebo) {
    return iIotDeviceService.insertDevInstance(devInstancebo);
  }

  /** 淇敼璁惧 */
  @PutMapping
  @Log(title = "淇敼璁惧", businessType = BusinessType.UPDATE)
  public R edit(@RequestBody IoTDeviceBO devInstancebo) {
    return iIotDeviceService.updateDevInstance(devInstancebo);
  }

  /** 缁戝畾璁惧骞冲彴 */
  @PutMapping(value = "/app")
  @Log(title = "缁戝畾璁惧骞冲彴", businessType = BusinessType.OTHER)
  public AjaxResult bindApp(@RequestBody JSONObject object) {
    String ids = object.getStr("ids");
    String appUniqueId = object.getStr("appUniqueId");
    if (StrUtil.isBlank(appUniqueId)) {
      String id = ids.split(",")[0];
      IoTDevice ioTDevice = iIotDeviceService.selectDevInstanceById(id);
      appUniqueId = ioTDevice.getApplication();
    }
    IoTUserApplication application =
        iIotUserApplicationService.selectIotUserApplicationById(appUniqueId);
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    if (ObjectUtil.isEmpty(application)
        || (!iotUser.isAdmin() && !application.getUnionId().equals(iotUser.getUnionId()))) {
      throw new IoTException("浣犳棤鏉冩搷浣?);
    }
    return toAjax(iIotDeviceService.bindApp(object.getStr("ids"), object.getStr("appUniqueId")));
  }

  /** 鍒犻櫎璁惧 */
  @DeleteMapping("/{ids}")
  @Log(title = "鍒犻櫎璁惧", businessType = BusinessType.DELETE)
  public R remove(@PathVariable String[] ids) {
    return iIotDeviceService.deleteDevInstanceByIds(ids);
  }

  /** 鑾峰彇鎵€鏈夎澶囧瀷鍙?*/
  @Operation(summary = "鑾峰彇鎵€鏈夎澶囧瀷鍙?)
  @GetMapping("/models")
  public AjaxResult<List<IoTDeviceCompanyVO>> getModels(
      @RequestParam(required = false, defaultValue = "false")
          @Parameter(description = "鍙煡璇㈠瓙璁惧", required = false)
          Boolean child,
      @Parameter(description = "鏀寔搴旂敤", required = false) String apps) {
    List<IoTDeviceCompanyVO> ioTDeviceCompanyVOS =
        iIotDeviceService.queryAllBySupportChild(child, apps);
    return AjaxResult.success(ioTDeviceCompanyVOS);
  }

  /** 鑾峰彇璁惧褰卞瓙 */
  @Operation(summary = "鑾峰彇璁惧褰卞瓙")
  @GetMapping("/shadow/{id}")
  public AjaxResult<IoTDeviceShadow> getDeviceShadow(@PathVariable("id") String id) {
    IoTDeviceShadow deviceShadow = iIotDeviceService.getDeviceShadow(id);
    return AjaxResult.success(deviceShadow);
  }

  /** 涓嬭鍔犱繚瀛樻棩蹇?*/
  @RequestMapping("/down/{productKey}")
  @Operation(summary = "涓嬭鍔犱繚瀛樻棩蹇?)
  @Log(title = "涓嬭鍔犱繚瀛樻棩蹇?, businessType = BusinessType.OTHER)
  public R iotFunctionsDown(
      @PathVariable("productKey") String productKey, @RequestBody String downRequest) {
    return iIotDeviceService.iotFunctionsDown(productKey, downRequest);
  }

  /** 涓婅 */
  @RequestMapping("/up/{productKey}")
  @Log(title = "涓婅", businessType = BusinessType.OTHER)
  public R iotUp(@PathVariable("productKey") String productKey, @RequestBody String upMsg) {
    IoTProduct ioTProduct = iotProductDeviceService.getProduct(productKey);
    IUP doUp = IoTDownlFactory.getIUP(ioTProduct.getThirdPlatform());
    doUp.debugAsyncUP(upMsg);
    return R.ok();
  }

  /** 鏍规嵁浜у搧key鏌ュ瀷鍙?*/
  @Operation(summary = "鑾峰彇浜у搧鍨嬪彿")
  @GetMapping("/model/{productKey}")
  public AjaxResult<IoTDeviceModelVO> model(@PathVariable("productKey") String productKey) {
    IoTDeviceModelVO ioTDeviceModelVO = iIotDeviceService.getModelByProductKey(productKey);
    return AjaxResult.success(ioTDeviceModelVO);
  }

  /** 鏍规嵁浜у搧key鏌ヨ鍖归厤鐨勭綉鍏宠澶?*/
  @Operation(summary = "鏍规嵁浜у搧key鏌ヨ鍖归厤鐨勭綉鍏宠澶?)
  @GetMapping("/gateway/{productKey}")
  public AjaxResult<List<GwIoTDeviceVo>> getGatewayDeviceList(
      @PathVariable("productKey") String productKey, IoTUser iotUser) {
    IoTGwDeviceBO bo = new IoTGwDeviceBO();
    bo.setProductKey(productKey);
    if (!iotUser.isAdmin()) {
      bo.setCreatorId(iotUser.getUnionId());
    }
    List<GwIoTDeviceVo> gwIoTDeviceVo = iIotDeviceService.selectGwIotDevices(bo);
    return AjaxResult.success(gwIoTDeviceVo);
  }

  /** 鏍规嵁缃戝叧璁惧锛屾煡璇㈠瓙璁惧鐨勫叧绯?*/
  @Operation(summary = "鏍规嵁缃戝叧璁惧锛屾煡璇㈠瓙璁惧鐨勫叧绯?)
  @GetMapping("/gateway/sub/relation/{productKey}/{deviceId}")
  public AjaxResult<List<GwIoTDeviceVo>> getSubDevice(
      @PathVariable("productKey") String productKey, @PathVariable("deviceId") String deviceId) {
    // 鏌ヨ瀛愯澶囧叧绯?    List<GwIoTDeviceVo> subDevices =
        iIotDeviceService.selectSubDeviceRelationByGw(productKey, deviceId);
    return AjaxResult.success(subDevices);
  }
}

