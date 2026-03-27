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

package cn.universal.web.controller.openapi;

import static cn.universal.common.constant.IoTConstant.DownCmd.DEV_FUNCTION;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant.DownCmd;
import cn.universal.common.constant.IoTConstant.MessageType;
import cn.universal.common.domain.R;
import cn.universal.common.exception.IoTErrorCode;
import cn.universal.core.message.UnifiedDownlinkCommand;
import cn.universal.core.service.IUP;
import cn.universal.core.service.IoTDownlFactory;
import cn.universal.dm.device.entity.IoTDevicePropertiesBO;
import cn.universal.dm.device.service.impl.IoTDeviceService;
import cn.universal.dm.device.service.impl.IoTDeviceShadowService;
import cn.universal.dm.device.service.impl.IoTDeviceSubscribeService;
import cn.universal.dm.device.service.impl.IoTProductDeviceService;
import cn.universal.dm.device.service.log.IIoTDeviceDataService;
import cn.universal.persistence.base.IoTDeviceLifeCycle;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.dto.IoTDeviceSubscribeBO;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.vo.IoTDeviceLogMetadataVO;
import cn.universal.persistence.entity.vo.IoTDeviceVO;
import cn.universal.persistence.entity.vo.IoTProductVO;
import cn.universal.persistence.query.IoTAPIQuery;
import cn.universal.persistence.query.LogQuery;
import cn.universal.persistence.query.PageBean;
import cn.universal.persistence.query.PageRet;
import cn.universal.web.config.annotation.CodeKey;
import cn.universal.web.config.annotation.Codec;
import cn.universal.web.controller.common.BaseApiController;
import com.github.pagehelper.Page;
import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2023/3/25
 */
@RestController
@RequestMapping("/api/openapi/v1/iot")
@Slf4j(topic = "api_log")
public class ApiControllerV1 extends BaseApiController {

  @Resource private IoTDeviceService iotDeviceService;

  @Resource(name = "ioTDeviceActionAfterService")
  private IoTDeviceLifeCycle ioTDeviceLifeCycle;

  @Resource private IoTDeviceShadowService iotDeviceShadowService;
  @Resource private IoTProductDeviceService iotProductDeviceService;

  @Resource private IoTDeviceSubscribeService iotDeviceSubscribeService;

  @Resource private IIoTDeviceDataService iIoTDeviceDataService;

  @Resource(name = "httpUPService")
  private IUP httpUPService;

  /** 璁惧澧炲姞 */
  @PostMapping("/device/{productKey}/add")
  public R newIoTDevice(
      @PathVariable("productKey") String productKey, @RequestBody String downRequest) {
    log.info("openapi娣诲姞璁惧锛岀敤鎴?{},productKey={} deviceId={} ", iotUnionId(), productKey, downRequest);
    String unionId = iotUnionId();
    JSONObject obj = JSONUtil.parseObj(downRequest);
    if (obj.isEmpty()) {
      return R.error(IoTErrorCode.DATA_CAN_NOT_NULL.getCode(), "鍙傛暟涓虹┖");
    }
    if (!DownCmd.DEV_ADD.getValue().equalsIgnoreCase(obj.getStr("cmd", ""))) {
      return R.error(
          IoTErrorCode.DEV_DOWN_ADD_ERROR.getCode(), IoTErrorCode.DEV_DOWN_ADD_ERROR.getName());
    }
    if (StrUtil.isBlank(obj.getStr("deviceId"))) {
      return R.error(
          IoTErrorCode.DEV_UPDATE_DEVICE_NO_ID_EXIST.getCode(),
          IoTErrorCode.DEV_UPDATE_DEVICE_NO_ID_EXIST.getName());
    }
    // 闃叉鍙傛暟鍛楃鏀?    obj.set("appUnionId", unionId);
    obj.set("productKey", productKey);
    obj.set("applicationId", iotApplicationId());
    IoTProduct ioTProduct = iotProductDeviceService.getProduct(productKey);
    Boolean ignoreRepeat = obj.getBool("ignoreRepeat", false);
    // 鍏佽鍚屼竴璁惧閲嶅娣诲姞銆傝繑鍥炴纭姸鎬?    if (ignoreRepeat) {
      IoTDevice ioTDevice = iotDeviceService.selectDevInstance(productKey, obj.getStr("deviceId"));
      if (ioTDevice != null && unionId.equalsIgnoreCase(ioTDevice.getCreatorId())) {
        // 缁勪欢杩斿洖瀛楁
        Map<String, Object> result = new HashMap<>();
        result.put("iotId", ioTDevice.getIotId());
        result.put("areasId", ioTDevice.getAreasId() == null ? "" : ioTDevice.getAreasId());
        if (StrUtil.isNotBlank(ioTProduct.getMetadata())) {
          result.put("metadata", JSONUtil.parseObj(ioTProduct.getMetadata()));
        }
        result.put("productKey", productKey);
        result.put("deviceNode", ioTProduct.getDeviceNode());
        return R.ok(result);
      }
    }
    // 杞崲涓篣nifiedDownlinkCommand锛堜繚鎸佹墍鏈夊弬鏁帮級
    UnifiedDownlinkCommand command = UnifiedDownlinkCommand.fromJson(obj);
    return IoTDownlFactory.getIDown(ioTProduct.getThirdPlatform()).doAction(command);
  }

  /** 璁惧鎵归噺澧炲姞 */
  @PostMapping("/device/{productKey}/batch/add")
  public R newIoTDevices(
      @PathVariable("productKey") String productKey, @RequestBody String downRequest) {
    log.info(
        "openapi鎵归噺娣诲姞璁惧锛岀敤鎴?{},productKey={} deviceId={} ", iotUnionId(), productKey, downRequest);
    JSONArray obj = JSONUtil.parseArray(downRequest);
    if (obj == null || obj.isEmpty()) {
      return R.error(IoTErrorCode.DATA_CAN_NOT_NULL.getCode(), "鍙傛暟涓虹┖");
    }
    List<JSONObject> reasons = new ArrayList<>();
    for (Object arr : obj) {
      try {
        JSONObject data = (JSONObject) arr;
        R r = newIoTDevice(productKey, JSONUtil.toJsonStr(data));
        if (!R.SUCCESS.equals(r.getCode())) {
          JSONObject reason = new JSONObject();
          reason.set("deviceId", data.getStr("deviceId"));
          reason.set("reason", r.getMsg());
          reason.set("res", data);
          reasons.add(reason);
        }

      } catch (Exception e) {
        log.warn("璁惧娣诲姞澶辫触={}", JSONUtil.toJsonStr(arr));
      }
    }
    return R.ok(reasons);
  }

  /** 璁惧涓婄嚎 */
  @PutMapping("/online/{productKey}/{deviceId}")
  public R online(
      @PathVariable("productKey") String productKey, @PathVariable("deviceId") String deviceId) {
    log.info(
        "openapi璁惧online锛岀敤鎴?{},productKey={} deviceId={} ", iotUnionId(), productKey, deviceId);
    IoTAPIQuery query = IoTAPIQuery.builder().deviceId(deviceId).productKey(productKey).build();
    IoTDeviceDTO ioTDeviceDTO = iotDeviceService.selectDevInstanceBO(BeanUtil.beanToMap(query));
    if (ioTDeviceDTO == null) {
      return R.error(IoTErrorCode.DEV_NOT_FIND.getCode(), IoTErrorCode.DEV_NOT_FIND.getName());
    }
    checkDevOrProductSelf(query);
    ioTDeviceLifeCycle.online(productKey, deviceId);
    return R.ok();
  }

  /** 璁惧鍒犻櫎 */
  @DeleteMapping("/device/del/{productKey}/{deviceId}")
  public R deleteIoTDevice(
      @PathVariable("productKey") String productKey, @PathVariable("deviceId") String deviceId) {
    log.info("openapi璁惧鍒櫎锛岀敤鎴?{},productKey={} deviceId={} ", iotUnionId(), productKey, deviceId);
    IoTAPIQuery query = IoTAPIQuery.builder().deviceId(deviceId).productKey(productKey).build();
    IoTDeviceDTO ioTDeviceDTO = iotDeviceService.selectDevInstanceBO(BeanUtil.beanToMap(query));
    if (ioTDeviceDTO == null) {
      return R.error(IoTErrorCode.DEV_NOT_FIND.getCode(), IoTErrorCode.DEV_NOT_FIND.getName());
    }
    checkDevSelf(query);
    JSONObject param = new JSONObject();
    param.set("appUnionId", iotUnionId());
    param.set("productKey", ioTDeviceDTO.getProductKey());
    param.set("deviceId", ioTDeviceDTO.getDeviceId());
    param.set("cmd", DownCmd.DEV_DEL.getValue());
    param.set("data", new JSONObject());
    param.set("applicationId", iotApplicationId());
    IoTProduct ioTProduct = iotProductDeviceService.getProduct(ioTDeviceDTO.getProductKey());
    // 杞崲涓篣nifiedDownlinkCommand锛堜繚鎸佹墍鏈夊弬鏁帮級
    UnifiedDownlinkCommand command = UnifiedDownlinkCommand.fromJson(param);
    return IoTDownlFactory.getIDown(ioTProduct.getThirdPlatform()).doAction(command);
  }

  /** 璁惧淇敼鍚嶇О锛岀粡绾害 */
  @PostMapping("/device/update/{productKey}/{deviceId}")
  public R updateIoTDevice(
      @PathVariable("productKey") String productKey,
      @PathVariable("deviceId") String deviceId,
      @RequestBody String downRequest) {
    log.info("openapi璁惧淇敼锛岀敤鎴?{},productKey={} deviceId={} ", iotUnionId(), productKey, deviceId);
    IoTAPIQuery query = IoTAPIQuery.builder().deviceId(deviceId).productKey(productKey).build();
    IoTDeviceDTO ioTDeviceDTO = iotDeviceService.selectDevInstanceBO(BeanUtil.beanToMap(query));
    if (ioTDeviceDTO == null) {
      return R.error(IoTErrorCode.DEV_NOT_FIND.getCode(), IoTErrorCode.DEV_NOT_FIND.getName());
    }
    checkDevSelf(query);
    IoTAPIQuery apiQuery = JSONUtil.toBean(downRequest, IoTAPIQuery.class);
    apiQuery.setIotUnionId(iotUnionId());
    apiQuery.setApplicationId(iotApplicationId());
    apiQuery.setIotId(ioTDeviceDTO.getIotId());
    Map<String, Object> objectMap = iotDeviceService.apiUpdateDevInfo(apiQuery);
    return R.ok(objectMap);
  }

  /** 璁惧鏌ヨ,閫氳繃deviceId */
  @GetMapping("/device/info/{productKey}/{deviceId}")
  public R deviceInfo(
      @PathVariable("productKey") String productKey, @PathVariable("deviceId") String deviceId) {
    log.info("openapi璁惧鏌ヨ锛岀敤鎴?{},productKey={} deviceId={} ", iotUnionId(), productKey, deviceId);
    IoTAPIQuery query = IoTAPIQuery.builder().deviceId(deviceId).productKey(productKey).build();
    IoTDeviceVO ioTDeviceVO = iotDeviceService.apiIoTDeviceVOInfo(query);
    if (ioTDeviceVO == null) {
      return R.error(IoTErrorCode.DEV_NOT_FIND.getCode(), IoTErrorCode.DEV_NOT_FIND.getName());
    }
    checkDevSelf(query);
    return R.ok(ioTDeviceVO);
  }

  /** 璁惧褰卞瓙鏌ヨ锛岃澶囩姸鎬佹暟鎹煡璇?*/
  @GetMapping(value = "/device/shadow/{productKey}/{deviceId}")
  public R shadow(
      @PathVariable("productKey") String productKey, @PathVariable("deviceId") String deviceId) {
    log.info("openapi璁惧褰卞瓙锛岀敤鎴?{},productKey={} deviceId={} ", iotUnionId(), productKey, deviceId);
    IoTAPIQuery query = IoTAPIQuery.builder().deviceId(deviceId).productKey(productKey).build();
    IoTDeviceDTO ioTDeviceDTO = iotDeviceService.selectDevInstanceBO(BeanUtil.beanToMap(query));
    if (ioTDeviceDTO == null) {
      return R.error(IoTErrorCode.DEV_NOT_FIND.getCode(), IoTErrorCode.DEV_NOT_FIND.getName());
    }
    checkDevSelf(ioTDeviceDTO.getIotId());
    List<IoTDevicePropertiesBO> propertiesBOS =
        iotDeviceShadowService.getDevState(ioTDeviceDTO.getIotId());
    return R.ok(propertiesBOS);
  }

  /** 灞炴€т笂鎶?*/
  @PostMapping("/device/report/properties/{productKey}/{deviceId}")
  public R reportProperties(
      @PathVariable("productKey") String productKey,
      @PathVariable("deviceId") String deviceId,
      @RequestBody JSONObject properties) {
    log.info("openapi璁惧灞炴€т笂鎶ワ紝鐢ㄦ埛={},deviceId={} data={} ", iotUnionId(), deviceId, properties);
    IoTAPIQuery query = IoTAPIQuery.builder().deviceId(deviceId).productKey(productKey).build();
    if (properties == null) {
      return R.error(IoTErrorCode.DATA_CAN_NOT_NULL.getCode(), "灞炴€ф秷鎭负绌?);
    }
    IoTDeviceDTO ioTDeviceDTO = iotDeviceService.selectDevInstanceBO(BeanUtil.beanToMap(query));
    if (ioTDeviceDTO == null) {
      return R.error(IoTErrorCode.DEV_NOT_FIND.getCode(), IoTErrorCode.DEV_NOT_FIND.getName());
    }
    checkDevOrProductSelf(query);
    properties.set("messageType", MessageType.PROPERTIES);
    properties.set("iotId", ioTDeviceDTO.getIotId());
    httpUPService.asyncUP(properties.toString());
    return R.ok();
  }

  /** 浜嬩欢涓婃姤 */
  @PostMapping("/device/report/event/{productKey}/{deviceId}")
  public R reportEvent(
      @PathVariable("productKey") String productKey,
      @PathVariable("deviceId") String deviceId,
      @RequestBody JSONObject events) {
    log.info("openapi璁惧浜嬩欢涓婃姤锛岀敤鎴?{},deviceId={} data={} ", iotUnionId(), deviceId, events);
    IoTAPIQuery query = IoTAPIQuery.builder().deviceId(deviceId).productKey(productKey).build();
    IoTDeviceDTO ioTDeviceDTO = iotDeviceService.selectDevInstanceBO(BeanUtil.beanToMap(query));
    if (ioTDeviceDTO == null) {
      return R.error(IoTErrorCode.DEV_NOT_FIND.getCode(), IoTErrorCode.DEV_NOT_FIND.getName());
    }
    if (events == null) {
      events = new JSONObject();
    }
    checkDevOrProductSelf(query);
    events.set("messageType", MessageType.EVENT);
    events.set("iotId", ioTDeviceDTO.getIotId());
    httpUPService.asyncUP(events.toString());
    return R.ok();
  }

  /** 鍔熻兘璋冪敤 */
  @PostMapping("/device/function/{productKey}/{deviceId}")
  public R actionFunction(
      @PathVariable("productKey") String productKey,
      @PathVariable("deviceId") String deviceId,
      @RequestBody JSONObject data) {
    log.info("璁惧鍔熻兘璋冪敤锛岀敤鎴?{},deviceId={} data={} ", iotUnionId(), deviceId, data);
    IoTAPIQuery query = IoTAPIQuery.builder().deviceId(deviceId).productKey(productKey).build();
    IoTDeviceDTO ioTDeviceDTO = iotDeviceService.selectDevInstanceBO(BeanUtil.beanToMap(query));
    if (ioTDeviceDTO == null) {
      return R.error(IoTErrorCode.DEV_NOT_FIND.getCode(), IoTErrorCode.DEV_NOT_FIND.getName());
    }
    if (data == null) {
      data = new JSONObject();
    }
    checkDevOrProductSelf(query);
    JSONObject fuction = new JSONObject();
    fuction.set("function", data);
    fuction.set("messageType", MessageType.FUNCTIONS);
    fuction.set("iotId", ioTDeviceDTO.getIotId());
    fuction.put("appUnionId", iotUnionId());
    fuction.put("productKey", ioTDeviceDTO.getProductKey());
    fuction.put("deviceId", ioTDeviceDTO.getDeviceId());
    fuction.put("cmd", DEV_FUNCTION);
    fuction.put("applicationId", iotApplicationId());
    // 杞崲涓篣nifiedDownlinkCommand锛堜繚鎸佹墍鏈夊弬鏁帮級
    UnifiedDownlinkCommand command = UnifiedDownlinkCommand.fromJson(fuction);
    return IoTDownlFactory.getIDown(ioTDeviceDTO.getThirdPlatform()).doAction(command);
  }

  /** 閫氱敤鏁版嵁涓婃姤 */
  @Codec
  @RequestMapping(value = "/device/report/codec/{productKey}/{deviceId}")
  public Object codecCommon(
      @CodeKey @PathVariable("productKey") String productKey,
      @PathVariable("deviceId") String deviceId,
      @RequestBody String msg) {
    log.info("鏀跺埌鏉ヨ嚜: HTTP 浜戜簯娑堟伅 鐨勬秷鎭紝{}", msg);
    // 鎺ユ敹娑堟伅
    if (StrUtil.isNotBlank(msg)) {
      JSONObject json = JSONUtil.parseObj(msg);
      json.set("deviceId", deviceId);
      json.set("productKey", productKey);
      httpUPService.asyncUP(msg);
    }
    return R.ok();
  }

  /** 璁惧娑堟伅璁㈤槄 */
  @PostMapping("/device/subscribe/{iotId}")
  public R subscribe(@PathVariable("iotId") String iotId, @RequestBody IoTDeviceSubscribeBO sub) {
    String iotUnionId = iotUnionId();
    String applicationId = iotApplicationId();
    log.info("openapi璁惧鏌ヨ锛岀敤鎴?{},iotId={}  ", iotUnionId, iotId);
    IoTAPIQuery query = IoTAPIQuery.builder().iotId(iotId).build();
    IoTDeviceDTO ioTDeviceDTO = iotDeviceService.selectDevInstanceBO(BeanUtil.beanToMap(query));
    if (ioTDeviceDTO == null) {
      return R.error(IoTErrorCode.DEV_NOT_FIND.getCode(), IoTErrorCode.DEV_NOT_FIND.getName());
    }
    checkDevSelf(query);
    return iotDeviceSubscribeService.doSubscribe(
        ioTDeviceDTO.getIotId(), ioTDeviceDTO.getProductKey(), iotUnionId, applicationId, sub);
  }

  /** 璁惧娑堟伅璁㈤槄 */
  @PostMapping("/device/subscribe/{productKey}/{deviceId}")
  public R subscribe(
      @PathVariable("productKey") String productKey,
      @PathVariable("deviceId") String deviceId,
      @RequestBody IoTDeviceSubscribeBO sub) {
    String unionId = iotUnionId();
    String applicationId = iotApplicationId();
    log.info("openapi璁惧璁㈤槄锛岀敤鎴?{},productKey={} deviceId={} ", unionId, productKey, deviceId);
    IoTAPIQuery query = IoTAPIQuery.builder().deviceId(deviceId).productKey(productKey).build();
    IoTDeviceDTO ioTDeviceDTO = iotDeviceService.selectDevInstanceBO(BeanUtil.beanToMap(query));
    if (ioTDeviceDTO == null) {
      return R.error(IoTErrorCode.DEV_NOT_FIND.getCode(), IoTErrorCode.DEV_NOT_FIND.getName());
    }
    checkDevSelf(query);
    return iotDeviceSubscribeService.doSubscribe(
        ioTDeviceDTO.getIotId(), productKey, unionId, applicationId, sub);
  }

  /** 灞炴€ф秷鎭?*/
  @GetMapping("/device/log/meta/{iotId}/{messageType}/{property}")
  public R logMeta(
      @PathVariable("iotId") String iotId,
      @PathVariable("messageType") String messageType,
      @PathVariable("property") String property) {
    IoTAPIQuery query = IoTAPIQuery.builder().iotId(iotId).build();
    IoTDeviceDTO ioTDeviceDTO = iotDeviceService.selectDevInstanceBO(BeanUtil.beanToMap(query));
    if (ioTDeviceDTO == null) {
      return R.error(IoTErrorCode.DEV_NOT_FIND.getCode(), IoTErrorCode.DEV_NOT_FIND.getName());
    }
    checkDevSelf(query);
    LogQuery logQuery =
        LogQuery.builder()
            .iotId(ioTDeviceDTO.getIotId())
            .messageType(messageType)
            .productKey(ioTDeviceDTO.getProductKey())
            .build();
    if (MessageType.PROPERTIES.equals(MessageType.find(messageType))) {
      logQuery.setProperty(property);
    } else if (MessageType.EVENT.equals(MessageType.find(messageType))) {
      logQuery.setEvent(property);
    }

    PageBean<IoTDeviceLogMetadataVO> devLogMetaVoPageBean =
        iIoTDeviceDataService.queryLogMeta(logQuery);
    return R.ok(devLogMetaVoPageBean.getList());
  }

  /** 璁惧缁戝畾 */
  @PutMapping("/device/app/bind/{appid}/{iotId}")
  public R appBind(@PathVariable("appid") String appid, @PathVariable("iotId") String iotId) {
    log.info("璁惧缁戝畾搴旂敤,鐢ㄦ埛鏍囪瘑={},iotId={}", iotUnionId(), iotId);
    checkDevSelf(iotId);
    checkAPPSelf(appid);
    int i = iotDeviceService.apiAppBind(appid, iotId);
    if (i > 0) {
      return R.ok("缁戝畾鎴愬姛");
    }
    return R.error(
        IoTErrorCode.APPLICATION_BIND_FAILURE.getCode(),
        IoTErrorCode.APPLICATION_BIND_FAILURE.getName());
  }

  /** 璁惧瑙ｇ粦 */
  @PutMapping("/device/app/unbind/{iotId}")
  public R appBind(@PathVariable("iotId") String iotId) {
    log.info("璁惧瑙ｇ粦搴旂敤锛岀敤鎴?{},iotId={} ", iotUnionId(), iotId);
    checkDevSelf(iotId);
    int i = iotDeviceService.apiAppUnBind(iotId);
    if (i > 0) {
      return R.ok("瑙ｇ粦鎴愬姛");
    }
    return R.error(
        IoTErrorCode.APPLICATION_BIND_FAILURE.getCode(),
        IoTErrorCode.APPLICATION_BIND_FAILURE.getName());
  }

  /** 浜у搧鍒楄〃鏌ヨ */
  @GetMapping(value = "/product/list")
  public PageRet queryProductV2(IoTAPIQuery iotAPIQuery) {
    Page<IoTProductVO> deviceList = iotProductDeviceService.apiProductList(iotAPIQuery);
    return PageRet.ok(deviceList);
  }

  /** 浜у搧璇︽儏 */
  @GetMapping(value = "/product/{productKey}")
  public R queryProduct(@PathVariable("productKey") String productKey) {
    IoTProductVO devProduct = iotProductDeviceService.apiProductDetail(productKey);
    return R.ok(devProduct);
  }

  /** 璁惧鍒楄〃鏌ヨ */
  @GetMapping(value = "/device/list")
  public PageRet deviceList(IoTAPIQuery iotAPIQuery) {
    String iotUnionId = iotUnionId();
    iotAPIQuery.setIotUnionId(iotUnionId);
    iotAPIQuery.setApplicationId(iotApplicationId());
    Page<IoTDeviceVO> deviceList = iotDeviceService.apiDeviceList(iotAPIQuery);
    return PageRet.ok(deviceList);
  }
}

