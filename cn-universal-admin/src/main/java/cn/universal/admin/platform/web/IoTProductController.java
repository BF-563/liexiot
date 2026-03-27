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
import cn.hutool.core.lang.Validator;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.admin.network.service.INetworkService;
import cn.universal.admin.platform.dto.ConnectionInfoDTO;
import cn.universal.admin.platform.service.ConnectionInfoService;
import cn.universal.admin.platform.service.IIoTDeviceService;
import cn.universal.admin.platform.service.IIoTProductService;
import cn.universal.admin.platform.service.impl.IoTProductServiceImpl;
import cn.universal.admin.system.service.ISysDictTypeService;
import cn.universal.admin.system.service.IoTDeviceProtocolService;
import cn.universal.common.annotation.Log;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.constant.IoTConstant.DownCmd;
import cn.universal.common.constant.IoTConstant.ProtocolModule;
import cn.universal.common.constant.IoTConstant.TcpFlushType;
import cn.universal.common.enums.BusinessType;
import cn.universal.common.event.EventTopics;
import cn.universal.common.event.processer.EventPublisher;
import cn.universal.common.exception.IoTException;
import cn.universal.core.service.IoTDownlFactory;
import cn.universal.ossm.service.ISysOssService;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.IoTDeviceEvents;
import cn.universal.persistence.entity.IoTDeviceFunction;
import cn.universal.persistence.entity.IoTDeviceProperties;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.admin.SysDictData;
import cn.universal.persistence.entity.bo.IoTProductBO;
import cn.universal.persistence.entity.bo.IoTProductImportBO;
import cn.universal.persistence.entity.vo.IoTDeviceModelVO;
import cn.universal.persistence.entity.vo.IoTProductExportVO;
import cn.universal.persistence.entity.vo.IoTProductVO;
import cn.universal.persistence.mapper.IoTProductMapper;
import cn.universal.persistence.page.TableDataInfo;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.persistence.query.IoTProductQuery;
import cn.universal.security.BaseController;
import cn.universal.security.utils.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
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
 * 璁惧浜у搧绠＄悊鎺у埗鍣? *
 * @since 2025-12-24
 */
@Slf4j
@RestController
@RequestMapping("/admin/v1/product")
public class IoTProductController extends BaseController {

  @Autowired private IIoTProductService devProductService;
  @Autowired private IIoTDeviceService iIotDeviceService;
  @Autowired private ISysDictTypeService dictTypeService;
  @Resource private INetworkService iNetworkService;
  @Resource private IoTDeviceProtocolService ioTDeviceProtocolService;
  @Resource private IoTProductMapper ioTProductMapper;
  @Autowired private IoTProductServiceImpl ioTProductServiceImpl;
  @Autowired private EventPublisher eventPublisher;
  @Autowired private ISysOssService iSysOssService;
  @Autowired private ConnectionInfoService connectionInfoService;

  /** 鏌ヨ璁惧浜у搧鍒楄〃 */
  @GetMapping("/list")
  public TableDataInfo list(IoTProductQuery query) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    if (!iotUser.viewAllProduct()) {
      query.setSelf(true);
    }
    if (iotUser.isAdmin()) {
      query.setSelf(false);
    }
    if (query.isSelf()) {
      query.setCreatorId(loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId());
    }
    if (query.isHasDevice()) {
      query.setCreatorId(loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId());
    }
    startPage();
    List<IoTProduct> list = devProductService.selectDevProductV2List(query);
    return getDataTable(list);
  }

  /** 鑾峰彇浜у搧璇︽儏閫氳繃 ProductKey */
  @GetMapping("/get/pro/{key}")
  public AjaxResult<IoTProduct> getProByKey(@PathVariable("key") String key) {
    return devProductService.selectIoTProductByKey(key);
  }

  /** 鑾峰彇缃戝叧缁戝畾鐨勫瓙浜у搧鍒楄〃 */
  @GetMapping("/gateway/subProducts/{key}")
  public AjaxResult<List<IoTProduct>> gatewaySubProducts(@PathVariable("key") String gwProductKey) {
    return devProductService.selectGatewaySubProductsByKey(gwProductKey);
  }

  /** 鏌ヨ璁惧浜у搧鍒楄〃 */
  @GetMapping("/v2/list")
  public TableDataInfo v2List(IoTProductQuery query) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    if (!iotUser.viewAllProduct()) {
      query.setSelf(true);
    }
    if (iotUser.isAdmin()) {
      query.setSelf(false);
    }
    if (query.isSelf()) {
      query.setCreatorId(loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId());
    }
    if (query.isHasDevice()) {
      query.setCreatorId(loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId());
    }
    startPage();
    List<IoTProduct> list = devProductService.selectDevProductV2List(query);
    return getDataTable(list);
  }

  /** 鏌ヨ璁惧浜у搧鍒楄〃 */
  @GetMapping("/v3/list")
  public TableDataInfo v3List(IoTProductQuery query) {
    //
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    if (!iotUser.viewAllProduct()) {
      query.setSelf(true);
    }
    if (iotUser.isAdmin()) {
      query.setSelf(false);
    }
    if (query.isSelf()) {
      query.setCreatorId(loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId());
    }
    if (query.isHasDevice()) {
      query.setCreatorId(loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId());
    }
    query.setState(0);
    List<IoTProductVO> list = devProductService.selectDevProductV3List(query);

    return getDataTable(list);
  }

  /** 鏌ヨ璁惧浜у搧鍒楄〃 */
  @GetMapping("/v4/list")
  public TableDataInfo v4List(IoTProductQuery query) {
    //
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    if (!iotUser.viewAllProduct()) {
      query.setSelf(true);
    }
    if (iotUser.isAdmin()) {
      query.setSelf(false);
    }
    if (query.isSelf()) {
      query.setCreatorId(loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId());
    }
    if (query.isHasDevice()) {
      query.setCreatorId(loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId());
    }
    query.setState(0);
    List<IoTProductVO> list = devProductService.selectDevProductV4List(query);

    return getDataTable(list);
  }

  /** 鏌ヨ鎵€鏈夎澶囦骇鍝佸垪琛?*/
  @GetMapping("/all/list")
  public TableDataInfo v3List() {
    List<IoTProductVO> list = devProductService.selectDevProductAllList();
    return getDataTable(list);
  }

  /** 鐗╂ā鍨嬫柊澧炲唴瀹?*/
  @PostMapping("/metadata/add")
  @Log(title = "鐗╂ā鍨嬫柊澧炲唴瀹?, businessType = BusinessType.INSERT)
  public AjaxResult<Void> metadataAdd(@RequestBody IoTProductBO ioTProductBO) {
    return toAjax(devProductService.insertMetadata(ioTProductBO));
  }

  /** 鐗╂ā鍨嬩慨鏀瑰唴瀹?*/
  @PostMapping("/metadata/update")
  @Log(title = "鐗╂ā鍨嬩慨鏀瑰唴瀹?, businessType = BusinessType.UPDATE)
  public AjaxResult<Void> metadataUpdate(@RequestBody IoTProductBO ioTProductBO) {
    return toAjax(devProductService.updateMetadata(ioTProductBO));
  }

  /** 鐗╂ā鍨嬪垹闄ゅ唴瀹?*/
  @PostMapping("/metadata/delete")
  @Log(title = "鐗╂ā鍨嬪垹闄ゅ唴瀹?, businessType = BusinessType.DELETE)
  public AjaxResult<Void> metadataDelete(@RequestBody IoTProductBO ioTProductBO) {
    return toAjax(devProductService.deleteMetadata(ioTProductBO));
  }

  /** 鐗╂ā鍨嬫煡璇㈠唴瀹?*/
  @PostMapping("/metadata/get")
  public AjaxResult<IoTProductBO> metadataGet(@RequestBody IoTProductBO ioTProductBO) {
    return AjaxResult.success(devProductService.getMetadata(ioTProductBO));
  }

  /** 鑾峰彇璁惧浜у搧璇︾粏淇℃伅 */
  @GetMapping(value = "/{id}")
  public AjaxResult getInfo(@PathVariable("id") String id) {
    return AjaxResult.success(devProductService.selectDevProductById(id));
  }

  /** 鏌ヨ鍙粦瀹氱綉鍏冲垪琛?*/
  @Operation(summary = "鏌ヨ鍙粦瀹氱綉鍏充骇鍝佸垪琛?)
  @GetMapping("/gateway/list")
  public AjaxResult<List<IoTProductVO>> getGatewayList() {
    List<IoTProductVO> list = devProductService.getGatewayList();
    return AjaxResult.success(list);
  }

  /** 鏌ヨ鍙粦瀹氱綉鍏冲瓙璁惧浜у搧鍒楄〃 */
  @Operation(summary = "鏌ヨ鍙粦瀹氱綉鍏冲瓙璁惧浜у搧鍒楄〃")
  @GetMapping("/sub/device/{productKey}")
  public AjaxResult<List<IoTProductVO>> getGatewaySubDeviceList(
      @PathVariable("productKey") String productKey) {
    List<IoTProductVO> list = devProductService.getGatewaySubDeviceList(productKey);
    return AjaxResult.success(list);
  }

  /** 鏌ヨ鐢典俊鍏叡浜у搧鍒楄〃 */
  @PostMapping(value = "/ctwing/pubpro")
  public AjaxResult getCtwingPubPro(@RequestBody String downRequest) {
    String creatorId = loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId();
    JSONObject jsonObject = JSONUtil.parseObj(downRequest);
    JSONObject downProRequest = new JSONObject();
    Map<String, Object> data = new HashMap<>();
    data.put("searchValue", jsonObject.getStr("searchValue"));
    data.put("pageNow", jsonObject.getInt("pageNum"));
    data.put("pageSize", jsonObject.getInt("pageSize"));
    downProRequest.set("creatorId", creatorId);
    downProRequest.set("cmd", "PUBPRO_GET");
    downProRequest.set("data", data);
    return AjaxResult.success(
        IoTDownlFactory.safeInvokeDown(
            ProtocolModule.ctaiot.name(),
            IoTConstant.DOWN_TO_THIRD_PLATFORM,
            downProRequest.toString()));
  }

  /** 鏂板璁惧浜у搧 */
  @PostMapping
  @Log(title = "鏂板浜у搧", businessType = BusinessType.INSERT)
  public AjaxResult add(@RequestBody IoTProduct ioTProduct) {
    String unionId = loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId();
    ioTProduct.setCreatorId(unionId);
    // 鍙戝竷浜у搧閰嶇疆鏇存柊浜嬩欢
    Map<String, Object> eventData = new HashMap<>();
    eventData.put("type", "product");
    eventData.put("productKey", ioTProduct.getProductKey());
    eventData.put("operation", "ADD");
    eventPublisher.publishEvent(EventTopics.PRODUCT_CONFIG_UPDATED, eventData);
    return toAjax(devProductService.insertDevProduct(ioTProduct));
  }

  /** 鏂板璁惧浜у搧NB */
  @PostMapping(value = "/nb")
  @Log(title = "鏂板浜у搧NB", businessType = BusinessType.INSERT)
  public AjaxResult addNb(@RequestBody String downRequest) {
    String creatorId = loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId();
    JSONObject jsonObject = JSONUtil.parseObj(downRequest);
    IoTProduct ioTProduct = IoTProduct.builder().name(jsonObject.getStr("name")).build();
    List<IoTProduct> ioTProductList = devProductService.selectDevProductList(ioTProduct);
    if (!ioTProductList.isEmpty()) {
      throw new IoTException("浜у搧鍚嶇О宸插瓨鍦?);
    }
    JSONObject downProRequest = new JSONObject();
    Map<String, Object> data = new HashMap<>();
    data.put("productName", jsonObject.getStr("name"));
    data.put("tupDeviceModel", jsonObject.getStr("productId"));
    data.put("tupIsThrough", jsonObject.getInt("tupIsThrough"));
    data.put("payloadFormat", jsonObject.getInt("payloadFormat"));
    data.put("powerModel", jsonObject.getInt("powerModel"));
    data.put("lwm2mEdrxTime", jsonObject.getStr("lwm2mEdrxTime"));

    downProRequest.set("creatorId", creatorId);
    downProRequest.set("cmd", "pro_add");
    downProRequest.set("companyNo", jsonObject.getStr("companyNo"));
    downProRequest.set("classifiedId", jsonObject.getStr("classifiedId"));
    downProRequest.set("classifiedName", jsonObject.getStr("classifiedName"));
    downProRequest.set("data", data);
    return AjaxResult.success(
        IoTDownlFactory.safeInvokeDown(
            ProtocolModule.ctaiot.name(),
            IoTConstant.DOWN_TO_THIRD_PLATFORM,
            downProRequest.toString()));
  }

  /** 鏂板鐢典俊鍏叡浜у搧 */
  @PostMapping(value = "/ctaiot/public/product")
  @Log(title = "鏂板鐢典俊鍏叡浜у搧", businessType = BusinessType.INSERT)
  public AjaxResult addCtAIotPublicProduct(@RequestBody String downRequest) {
    String creatorId = loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId();
    JSONObject jsonObject = JSONUtil.parseObj(downRequest);
    JSONObject downProRequest = new JSONObject();
    Map<String, Object> data = new HashMap<>();
    Integer publicProductID = Integer.parseInt(jsonObject.getStr("publicProductID"));
    data.put("publicProductId", publicProductID);
    data.put("productId", jsonObject.getStr("productId"));
    downProRequest.set("creatorId", creatorId);
    downProRequest.set("classifiedId", jsonObject.getStr("classifiedId"));
    downProRequest.set("classifiedName", jsonObject.getStr("classifiedName"));
    downProRequest.set("companyNo", jsonObject.getStr("companyNo"));
    downProRequest.set("cmd", DownCmd.PUBPRO_ADD.name());
    downProRequest.set("data", data);
    return AjaxResult.success(
        IoTDownlFactory.safeInvokeDown(
            ProtocolModule.ctaiot.name(),
            IoTConstant.DOWN_TO_THIRD_PLATFORM,
            downProRequest.toString()));
  }

  /** 淇敼璁惧浜у搧 */
  @PostMapping(value = "/updateNetworkUnionId")
  @Log(title = "淇敼缃戠粶缁勪欢", businessType = BusinessType.UPDATE)
  public AjaxResult editNetwork(@RequestBody IoTProductBO ioTProductBO) {
    if (ioTProductBO.getId() == null) {
      throw new IoTException("id涓嶈兘涓虹┖");
    }
    //    if (StrUtil.isBlank(ioTProductBO.getNetworkUnionId())) {
    //      throw new IoTException("networkUnionId涓嶈兘涓虹┖");
    //    }
    return toAjax(
        ioTProductServiceImpl.updateNetworkUnionId(
            ioTProductBO.getId(), ioTProductBO.getNetworkUnionId()));
  }

  /** 瀛愯澶囩粦瀹氱綉鍏?*/
  @Operation(summary = "瀛愯澶囩粦瀹氱綉鍏?)
  @PutMapping("/gateway")
  @Log(title = "瀛愯澶囩粦瀹氱綉鍏?, businessType = BusinessType.UPDATE)
  public AjaxResult editGateway(@RequestBody IoTProductBO ioTProductBO) {
    Long id = ioTProductBO.getId();
    String gwProductKey = ioTProductBO.getGwProductKey();
    logger.info("瀛愯澶囦骇鍝佺粦瀹氱綉鍏?id={},gwProductKey={}", id, gwProductKey);
    IoTProductVO productVO =
        devProductService.selectDevProductById(String.valueOf(ioTProductBO.getId()));
    if (productVO == null) {
      return AjaxResult.error("缃戝叧浜у搧涓嶅瓨鍦?);
    }
    productVO.setGwProductKey(gwProductKey);

    return toAjax(devProductService.updateDevProduct(productVO));
  }

  /** 淇敼璁惧浜у搧 */
  @PutMapping
  @Log(title = "淇敼璁惧浜у搧", businessType = BusinessType.UPDATE)
  public AjaxResult edit(@RequestBody IoTProductBO ioTProductBO) {
    if (ProtocolModule.ctaiot.name().equals(ioTProductBO.getThirdPlatform())) {
      IoTProduct pro = devProductService.selectDevProductById(ioTProductBO.getId().toString());
      if (pro == null) {
        throw new IoTException("娌℃湁璇ヤ骇鍝?);
      }
      Map<String, Object> data = new HashMap<>();
      JSONObject downProRequest = new JSONObject();
      JSONObject jsonObject = JSONUtil.parseObj(pro.getConfiguration());
      Integer powerModel = ioTProductBO.getPowerModel();
      data.put("powerModel", ioTProductBO.getPowerModel());
      data.put("productName", ioTProductBO.getName());
      data.put("productId", jsonObject.getStr("productId"));
      data.put("classifiedId", ioTProductBO.getClassifiedId());
      if (powerModel == 3) {
        data.put("lwm2mEdrxTime", ioTProductBO.getLwm2mEdrxTime());
      }
      downProRequest.set("cmd", "pro_update");
      downProRequest.set("data", data);
      downProRequest.set("productKey", ioTProductBO.getProductKey());
      return AjaxResult.success(
          IoTDownlFactory.safeInvokeDown(
              ProtocolModule.ctaiot.name(),
              IoTConstant.DOWN_TO_THIRD_PLATFORM,
              downProRequest.toString()));
    }
    IoTProduct ioTProduct = BeanUtil.toBean(ioTProductBO, IoTProduct.class);
    int result = devProductService.updateDevProduct(ioTProduct);
    if (result > 0) {
      // 鍙戝竷浜у搧閰嶇疆鏇存柊浜嬩欢
      Map<String, Object> eventData = new HashMap<>();
      eventData.put("type", "product");
      eventData.put("productKey", ioTProduct.getProductKey());
      eventData.put("operation", "UPDATE");
      eventPublisher.publishEvent(EventTopics.PRODUCT_CONFIG_UPDATED, eventData);
    }
    return toAjax(result);
  }

  /** 淇敼浜у搧閰嶇疆淇℃伅 */
  @PutMapping("/config")
  @Log(title = "淇敼浜у搧閰嶇疆淇℃伅", businessType = BusinessType.UPDATE)
  public AjaxResult editConfig(@RequestBody IoTProductVO devProduct) {
    return toAjax(devProductService.updateDevProductConfig(devProduct));
  }

  /** 淇敼浜у搧鍏朵粬閰嶇疆淇℃伅 */
  @PutMapping("/otherConfig")
  @Log(title = "淇敼浜у搧鍏朵粬閰嶇疆淇℃伅", businessType = BusinessType.UPDATE)
  public AjaxResult editOtherConfig(@RequestBody String otherConfig) {
    return toAjax(devProductService.updateDevProductOtherConfig(otherConfig));
  }

  /** 淇敼浜у搧瀛樺偍绛栫暐 */
  @PutMapping("/storeConfig")
  @Log(title = "淇敼浜у搧瀛樺偍绛栫暐", businessType = BusinessType.UPDATE)
  public AjaxResult editOtherConfig(@RequestBody IoTProductVO devProduct) {
    return toAjax(devProductService.updateDevProductStoreConfig(devProduct));
  }

  /** 鍒犻櫎璁惧浜у搧 */
  @DeleteMapping("/{ids}")
  @Log(title = "鍒犻櫎璁惧浜у搧", businessType = BusinessType.DELETE)
  public AjaxResult remove(@PathVariable String[] ids) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    for (String id : ids) {
      IoTProduct ioTProduct = devProductService.selectDevProductById(id);
      if (ioTProduct == null) {
        throw new IoTException("娌℃湁璇ヤ骇鍝?);
      }
      if (!iotUser.isAdmin() && !ioTProduct.getCreatorId().equals(iotUser.getUnionId())) {
        throw new IoTException("娌℃湁浜у搧鏉冮檺");
      }
      IoTDevice ioTDevice = IoTDevice.builder().productKey(ioTProduct.getProductKey()).build();
      List<IoTDevice> ioTDeviceList =
          iIotDeviceService.selectDevInstanceList(
              ioTDevice, loginIoTUnionUser(SecurityUtils.getUnionId()));
      if (!ioTDeviceList.isEmpty()) {
        throw new IoTException("璇ヤ骇鍝佷笅杩樻湁璁惧");
      }
      if (ProtocolModule.ctaiot.name().equals(ioTProduct.getThirdPlatform())) {
        Map<String, Object> data = new HashMap<>();
        JSONObject downProRequest = new JSONObject();
        JSONObject object = JSONUtil.parseObj(ioTProduct.getConfiguration());
        data.put("productId", object.getStr("productId"));
        data.put("masterKey", object.getStr("masterKey"));
        downProRequest.set("cmd", "pro_del");
        downProRequest.set("data", data);
        downProRequest.set("productKey", ioTProduct.getProductKey());

        return AjaxResult.success(
            IoTDownlFactory.safeInvokeDown(
                ProtocolModule.ctaiot.name(),
                IoTConstant.DOWN_TO_THIRD_PLATFORM,
                downProRequest.toString()));
      }
      // tcp浜у搧鍒犻櫎鏃跺悓鏃跺垹闄etwork琛?      if (ProtocolModule.tcp.name().equals(ioTProduct.getThirdPlatform())) {
        // 鍋滄鐩戝惉
        devProductService.flushNettyServer(
            ioTProduct.getConfiguration(), ioTProduct.getProductKey(), TcpFlushType.close);
        iNetworkService.del(ioTProduct.getProductKey());
      }
      // 鍒犻櫎鍗忚
      ioTDeviceProtocolService.deleteDevProtocolById(ioTProduct.getProductKey());

      // 鍙戝竷浜у搧鍒犻櫎浜嬩欢
      Map<String, Object> eventData = new HashMap<>();
      eventData.put("type", "product");
      eventData.put("productKey", ioTProduct.getProductKey());
      eventData.put("operation", "DELETE");
      eventPublisher.publishEvent(EventTopics.PRODUCT_CONFIG_UPDATED, eventData);
    }
    return toAjax(devProductService.deleteDevProductByIds(ids));
  }

  /** 鏌ヨ璁惧浜у搧鐗╂ā鍨嬪睘鎬у垪琛?*/
  @GetMapping("/properties/{id}")
  public AjaxResult getPropertiesList(@PathVariable("id") String id) {
    List<IoTDeviceProperties> list = devProductService.selectDevProperties(id);
    return AjaxResult.success(list);
  }

  /** 鏌ヨ璁惧浜у搧鐗╂ā鍨嬪睘鎬у垪琛?鍔熻兘涓嬪彂灞炴€? */
  @GetMapping("/functionProperties/{id}")
  public AjaxResult getFunctionPropertiesList(@PathVariable("id") String id) {
    List<IoTDeviceProperties> list = devProductService.selectDevProperties(id);
    // 杩囨护鍙鍐欏睘鎬?    List<IoTDeviceProperties> dataRw =
        list.stream().filter((item) -> "rw".equals(item.getMode())).collect(Collectors.toList());
    // 鑾峰彇璁惧鍏叡瀛楁
    List<SysDictData> data =
        dictTypeService.selectDictDataByType(IoTConstant.DEVICE_SHADOW_CUSTOMIZED_PROPERTY);
    // 鏍规嵁鍏叡瀛楁杩囨护
    if (Validator.isNotNull(data)) {
      for (SysDictData datum : data) {
        for (int i = 0; i < dataRw.size(); i++) {
          if (dataRw.get(i).getId().equals(datum.getDictValue())) {
            dataRw.remove(i);
            break;
          }
        }
        dataRw.add(
            IoTDeviceProperties.builder()
                .description(datum.getRemark() + "(鍏叡瀛楁)")
                .id(datum.getDictValue())
                .type("string")
                .mode("r")
                .name(datum.getDictLabel())
                .build());
      }
    }
    return AjaxResult.success(dataRw);
  }

  /** 鏌ヨ璁惧浜у搧鐗╂ā鍨嬩簨浠跺垪琛?*/
  @GetMapping("/events/{id}")
  public AjaxResult getEventsList(@PathVariable("id") String id) {
    List<IoTDeviceEvents> list = devProductService.selectDevEvents(id);
    return AjaxResult.success(list);
  }

  /** 鏌ヨ璁惧浜у搧鐗╂ā鍨嬫柟娉曞垪琛?*/
  @GetMapping("/functions/{id}")
  public AjaxResult getFunctionsList(@PathVariable("id") String id) {
    List<IoTDeviceFunction> list = devProductService.selectDevFunctions(id);
    return AjaxResult.success(list);
  }

  /** 鏍规嵁浜у搧key鏌odel閰嶇疆 */
  @GetMapping("/model/{id}")
  public AjaxResult getmodel(@PathVariable("id") String id) {
    IoTDeviceModelVO ioTDeviceModelVO = devProductService.getModelByProductKey(id);
    return AjaxResult.success(ioTDeviceModelVO);
  }

  @GetMapping("/metadata/{productKey}")
  public AjaxResult getMetadataProductKey(@PathVariable("productKey") String devId) {
    return AjaxResult.success(devProductService.getMetadataProductKey(devId));
  }

  @GetMapping("/device/count")
  public AjaxResult countDevNumberByProductKey() {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    Map<String, Integer> products =
        devProductService.countDevNumberByProductKey(
            iotUser.isAdmin() ? null : iotUser.getUnionId());
    return AjaxResult.success(products);
  }

  /**
   * 瀵煎嚭璁惧浜у搧鍒楄〃
   * @deprecated 璇蜂娇鐢?ProductImportExportController.exportProductPackages() 浠ｆ浛
   * 璇ユ帴鍙ｄ粎淇濈暀鐢ㄤ簬鍚戝悗鍏煎锛屽缓璁娇鐢?/admin/v1/product/transfer/export
   */
  @Deprecated
  @PostMapping("/export")
  @Log(title = "浜у搧瀵煎嚭(鏃?", businessType = BusinessType.EXPORT)
  public void export(HttpServletResponse response, IoTProductQuery query) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    query.setSelf(!iotUser.isAdmin());
    if (query.isSelf()) {
      query.setCreatorId(loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId());
    }
    if (query.isHasDevice()) {
      query.setCreatorId(loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId());
    }

    // 浣跨敤鏂扮殑瀵煎嚭鍖呮柟娉?    List<cn.universal.persistence.entity.dto.ProductExportPackageDTO> packageList = 
        devProductService.exportProductPackages(query);

    // 璁剧疆鍝嶅簲澶翠负鏂囦欢涓嬭浇鏍煎紡
    response.setContentType("application/json");
    response.setCharacterEncoding("utf-8");
    
    // 鐢熸垚鏂囦欢鍚嶏細浜у搧瀵煎嚭_鏃堕棿鎴?json
    String fileName = String.format("products_export_%d.json", System.currentTimeMillis());
    response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
    
    // 娣诲姞缂撳瓨鎺у埗澶达紝闃叉娴忚鍣ㄧ紦瀛?    response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
    response.setHeader("Pragma", "no-cache");
    response.setHeader("Expires", "0");
    // 寮哄埗涓嬭浇锛岄槻姝㈡祻瑙堝櫒鐩存帴鏄剧ず
    response.setHeader("X-Content-Type-Options", "nosniff");
    response.setHeader("X-Download-Options", "noopen");
    // 纭繚鍝嶅簲涓嶄細琚帇缂?    response.setHeader("Content-Encoding", "identity");

    try {
      // 灏嗘暟鎹浆鎹负JSON鏍煎紡骞跺啓鍏ュ搷搴?      String jsonData = JSONUtil.toJsonPrettyStr(packageList);
      byte[] bytes = jsonData.getBytes("UTF-8");
      response.setContentLength(bytes.length);

      // 浣跨敤缂撳啿杈撳嚭娴佺‘淇濇暟鎹畬鏁村啓鍏?      try (java.io.OutputStream out = response.getOutputStream()) {
        out.write(bytes);
        out.flush();
      }
    } catch (Exception e) {
      throw new IoTException("瀵煎嚭澶辫触锛? + e.getMessage());
    }
  }

  /**
   * 鎵归噺瀵煎叆浜у搧
   * @deprecated 璇蜂娇鐢?ProductImportExportController.importProductPackages() 浠ｆ浛
   * 璇ユ帴鍙ｄ粎淇濈暀鐢ㄤ簬鍚戝悗鍏煎锛屽缓璁娇鐢?/admin/v1/product/transfer/import
   */
  @Deprecated
  @PostMapping("/import")
  @Log(title = "浜у搧鎵归噺瀵煎叆(鏃?", businessType = BusinessType.IMPORT)
  @Transactional(rollbackFor = Exception.class)
  public AjaxResult<Void> importProduct(MultipartFile file) throws Exception {
    String unionId = loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId();
    try {
      // 璇诲彇JSON鏂囦欢鍐呭
      String jsonContent = new String(file.getBytes(), "UTF-8");

      // 瑙ｆ瀽JSON鏁版嵁 - 灏濊瘯瑙ｆ瀽涓烘柊鏍煎紡锛堝畬鏁村寘锛?      try {
        List<cn.universal.persistence.entity.dto.ProductExportPackageDTO> packages =
            JSONUtil.toList(jsonContent, cn.universal.persistence.entity.dto.ProductExportPackageDTO.class);

        if (packages != null && !packages.isEmpty()) {
          // 浣跨敤鏂扮殑瀵煎叆鏂规硶
          String result = devProductService.importProductPackages(packages, unionId);
          return AjaxResult.success(result);
        }
      } catch (Exception e) {
        // 濡傛灉鏂版牸寮忚В鏋愬け璐ワ紝灏濊瘯鏃ф牸寮忥紙鍏煎鎬э級
        log.warn("鏂版牸寮忚В鏋愬け璐ワ紝灏濊瘯鏃ф牸寮? {}", e.getMessage());
      }

      // 鍏煎鏃ф牸寮忓鍏?      List<IoTProductImportBO> productImportBos =
          JSONUtil.toList(jsonContent, IoTProductImportBO.class);

      if (productImportBos == null || productImportBos.isEmpty()) {
        return AjaxResult.error("瀵煎叆鏂囦欢涓虹┖鎴栨牸寮忎笉姝ｇ‘");
      }

      String result = devProductService.importProduct(productImportBos, unionId);
      return AjaxResult.success(result);
    } catch (Exception e) {
      return AjaxResult.error("瀵煎叆澶辫触锛? + e.getMessage());
    }
  }

  /** 涓婁紶浜у搧鍥剧墖骞朵繚瀛樺埌浜у搧淇℃伅 */
  @Operation(summary = "涓婁紶浜у搧鍥剧墖")
  @PostMapping("/uploadImage")
  @Log(title = "涓婁紶浜у搧鍥剧墖", businessType = BusinessType.UPDATE)
  public AjaxResult<Map<String, String>> uploadProductImage(
      @RequestParam("id") String id, @RequestParam("file") MultipartFile file) {
    if (file == null || file.isEmpty()) {
      throw new IoTException("涓婁紶鏂囦欢涓嶈兘涓虹┖");
    }
    IoTProductVO product = devProductService.selectDevProductById(id);
    if (product == null) {
      throw new IoTException("浜у搧涓嶅瓨鍦?);
    }
    String unionId = loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId();
    // 涓婁紶鍒?OSS锛屾部鐢ㄧ郴缁熺粺涓€涓婁紶閫昏緫
    var oss = iSysOssService.upload(file, unionId);
    String url = oss.getUrl();

    // 鏇存柊浜у搧 photoUrl 瀛楁锛堜繚鎸佸墠绔湡鏈涚粨鏋勶級
    IoTProduct update = new IoTProduct();
    update.setId(product.getId());
    JSONObject photo = new JSONObject();
    photo.set("img", url);
    photo.set("detail", "");
    update.setPhotoUrl(photo.toString());
    devProductService.updateDevProduct(update);

    Map<String, String> data = new HashMap<>(2);
    data.put("url", url);
    String name = oss.getOriginalName();
    data.put("fileName", name.substring(name.lastIndexOf('/') + 1, name.lastIndexOf(".")));
    return AjaxResult.success(data);
  }

  /** 涓嬭浇瀵煎叆妯＄増 */
  @PostMapping("/import/template")
  public void downloadTemplate(HttpServletResponse response) {
    List<IoTProductImportBO> list = new ArrayList<>();
    // 璁剧疆鍝嶅簲澶翠负鏂囦欢涓嬭浇鏍煎紡
    response.setContentType("application/octet-stream");
    response.setCharacterEncoding("utf-8");
    response.setHeader("Content-Disposition", "attachment; filename=products_import_template.json");
    // 娣诲姞缂撳瓨鎺у埗澶达紝闃叉娴忚鍣ㄧ紦瀛?    response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
    response.setHeader("Pragma", "no-cache");
    response.setHeader("Expires", "0");
    // 寮哄埗涓嬭浇锛岄槻姝㈡祻瑙堝櫒鐩存帴鏄剧ず
    response.setHeader("X-Content-Type-Options", "nosniff");
    response.setHeader("X-Download-Options", "noopen");
    // 纭繚鍝嶅簲涓嶄細琚帇缂?    response.setHeader("Content-Encoding", "identity");

    try {
      // 灏嗘暟鎹浆鎹负JSON鏍煎紡骞跺啓鍏ュ搷搴?      String jsonData = JSONUtil.toJsonPrettyStr(list);
      byte[] bytes = jsonData.getBytes("UTF-8");
      response.setContentLength(bytes.length);

      // 浣跨敤缂撳啿杈撳嚭娴佺‘淇濇暟鎹畬鏁村啓鍏?      try (java.io.OutputStream out = response.getOutputStream()) {
        out.write(bytes);
        out.flush();
      }
    } catch (Exception e) {
      throw new IoTException("妯℃澘涓嬭浇澶辫触锛? + e.getMessage());
    }
  }

  /**
   * 浜у搧妯＄硦鎼滅储鎺ュ彛
   *
   * @param query 鎼滅储鍏抽敭瀛?   * @return productKey鍜宯ame鍒楄〃
   */
  @GetMapping("/search")
  public TableDataInfo searchProductKeyAndName(IoTProductQuery query) {
    List<Map<String, String>> maps = ioTProductMapper.searchProductKeyAndName(query);
    return getDataTable(maps);
  }

  /** 缁戝畾璇佷功鍒颁骇鍝?*/
  @PostMapping("/bindCertificate")
  @Log(title = "缁戝畾璇佷功", businessType = BusinessType.UPDATE)
  public AjaxResult bindCertificate(@RequestParam String productKey, @RequestParam String sslKey) {
    int result = devProductService.bindCertificate(productKey, sslKey);
    return toAjax(result);
  }

  /** 瑙ｇ粦璇佷功 */
  @PostMapping("/unbindCertificate")
  @Log(title = "瑙ｇ粦璇佷功", businessType = BusinessType.UPDATE)
  public AjaxResult unbindCertificate(@RequestParam String productKey) {
    int result = devProductService.unbindCertificate(productKey);
    return toAjax(result);
  }

  /** 鏌ョ湅杩炴帴淇℃伅 */
  @PostMapping("/connect/info")
  public AjaxResult connectInfo(@RequestParam String productKey) {
    try {
      ConnectionInfoDTO connectionInfo = connectionInfoService.getConnectionInfo(productKey);
      return AjaxResult.success(connectionInfo);
    } catch (Exception e) {
      return AjaxResult.error("鑾峰彇杩炴帴淇℃伅澶辫触锛? + e.getMessage());
    }
  }

  /** 鏌ョ湅MQTT瀵嗙爜 */
  @PostMapping("/connect/mqtt/password")
  @Log(title = "鏌ョ湅杩炴帴淇℃伅瀵嗙爜", businessType = BusinessType.GRANT)
  public AjaxResult connectInfoPassword(@RequestParam String productKey) {
    try {
      ConnectionInfoDTO passwordInfo = connectionInfoService.getMqttPasswordInfo(productKey);
      return AjaxResult.success(passwordInfo);
    } catch (Exception e) {
      return AjaxResult.error("鑾峰彇瀵嗙爜淇℃伅澶辫触锛? + e.getMessage());
    }
  }
}

