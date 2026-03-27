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

package cn.universal.web.controller;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant.DownCmd;
import cn.universal.common.domain.R;
import cn.universal.common.exception.IoTErrorCode;
import cn.universal.core.message.UnifiedDownlinkCommand;
import cn.universal.core.metadata.AbstractFunctionMetadata;
import cn.universal.core.metadata.DeviceMetadata;
import cn.universal.core.service.IoTDownlFactory;
import cn.universal.dm.device.entity.IoTDevicePropertiesBO;
import cn.universal.dm.device.service.impl.IoTDeviceService;
import cn.universal.dm.device.service.impl.IoTDeviceShadowService;
import cn.universal.dm.device.service.impl.IoTProductDeviceService;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.vo.IoTDeviceVO;
import cn.universal.persistence.entity.vo.IoTProductVO;
import cn.universal.persistence.mapper.IoTDeviceMapper;
import cn.universal.persistence.query.IoTAPIQuery;
import cn.universal.persistence.query.PageRet;
import cn.universal.web.context.IoTInnerAuthContext;
import cn.universal.web.context.TtlAuthContextHolder;
import cn.universal.web.controller.common.BaseApiController;
import com.github.pagehelper.Page;
import jakarta.annotation.Resource;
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
 * 璋ㄦ厧浣跨敤锛屾病鏈夎繘鎷︽埅
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/10/15 19:11
 */
@RestController
@RequestMapping("/api/iot")
@Slf4j(topic = "api_log")
public class IoTController extends BaseApiController {

  @Resource private IoTProductDeviceService iotProductDeviceService;
  @Resource private IoTDeviceShadowService iotDeviceShadowService;
  @Resource private IoTInnerAuthContext ioTInnerAuthContext;
  @Resource private IoTDeviceMapper ioTDeviceMapper;

  @Resource private IoTDeviceService iotDeviceService;

  /** 浜у搧鍒楄〃鏌ヨ */
  @GetMapping(value = "/product/list")
  public PageRet queryProduct(IoTAPIQuery iotAPIQuery) {
    iotAPIQuery.setIotUnionId(iotUnionId());
    Page<IoTProductVO> deviceList = iotProductDeviceService.apiProductList(iotAPIQuery);
    return PageRet.ok(deviceList);
  }

  /** 浜у搧鍒楄〃鏌ヨ */
  @GetMapping(value = "/product/list/v2")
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

  /** 璁惧褰卞瓙鏌ヨ锛岃澶囩姸鎬佹暟鎹煡璇?*/
  @GetMapping(value = "/device/shadow/{iotId}")
  public R shadow(@PathVariable("iotId") String iotId) {
    log.info("褰撳墠鐢ㄦ埛={}", TtlAuthContextHolder.getInstance().getContext());
    IoTDeviceDTO ioTDeviceDTO = iotDeviceService.selectDevInstanceBO(iotId);
    if (ioTDeviceDTO == null) {
      return R.error(IoTErrorCode.DEV_NOT_FIND.getCode(), IoTErrorCode.DEV_NOT_FIND.getName());
    }
    checkDevSelf(iotId);
    List<IoTDevicePropertiesBO> propertiesBOS = iotDeviceShadowService.getDevState(iotId);
    return R.ok(propertiesBOS);
  }

  /** 璁惧澧炲姞 */
  @PostMapping("/device/{productKey}/add")
  public R newIoTDevice(
      @PathVariable("productKey") String productKey, @RequestBody String downRequest) {
    try {
      // 浣跨敤缁熶竴鍛戒护瀵硅薄
      UnifiedDownlinkCommand command = UnifiedDownlinkCommand.fromString(downRequest)
          .withProductKey(productKey)
          .withAppUnionId(iotUnionId())
          .withApplicationId(iotApplicationId())
          .withCmd(DownCmd.DEV_ADD); // 纭繚鎸囦护绫诲瀷姝ｇ‘

      // 鍙傛暟楠岃瘉
      if (command.getDeviceId() != null 
          && command.getDeviceId().matches(".*[\\^&*~@#$%()/].*")) {
        return R.error(
            IoTErrorCode.DEV_ADD_DEVICE_ERROR.getCode(),
            IoTErrorCode.DEV_ADD_DEVICE_ERROR.getName());
      }

      // 楠岃瘉骞惰幏鍙栦骇鍝?      IoTProduct ioTProduct = iotProductDeviceService.getProduct(productKey);
      if (ioTProduct == null) {
        return R.error("浜у搧涓嶅瓨鍦? " + productKey);
      }

      // 璋冪敤缁熶竴鎺ュ彛
      return IoTDownlFactory.getIDown(ioTProduct.getThirdPlatform()).doAction(command);

    } catch (IllegalArgumentException e) {
      return R.error(IoTErrorCode.DATA_CAN_NOT_NULL.getCode(), e.getMessage());
    } catch (Exception e) {
      log.error("璁惧澧炲姞澶辫触", e);
      return R.error("璁惧澧炲姞澶辫触: " + e.getMessage());
    }
  }

  /**
   * 璁惧淇敼锛堝彧淇敼鍚嶇О锛岀粡绾害锛?   *
   * <p>{ "deviceId": "24E124535B176069", "deviceName": "瀵瑰寮€鏀炬帴鍙ｆ祴璇昣鏀?, "longitude":
   * "40.44801283677155", "latitude": "120.29184397901454" }
   */
  @PostMapping("/device/update/{iotId}")
  public R updateIoTDevice(@PathVariable("iotId") String iotId, @RequestBody String downRequest) {
    log.info("淇敼璁惧淇℃伅,鐢ㄦ埛鏍囪瘑={},iotId={}", iotUnionId(), iotId);
    IoTDeviceDTO ioTDeviceDTO = iotDeviceService.selectDevInstanceBO(iotId);
    if (ioTDeviceDTO == null) {
      return R.error(IoTErrorCode.DEV_NOT_FIND.getCode(), IoTErrorCode.DEV_NOT_FIND.getName());
    }
    checkDevSelf(iotId);
    IoTAPIQuery apiQuery = JSONUtil.toBean(downRequest, IoTAPIQuery.class);
    apiQuery.setIotUnionId(iotUnionId());
    apiQuery.setApplicationId(iotApplicationId());
    apiQuery.setIotId(iotId);
    Map<String, Object> objectMap = iotDeviceService.apiUpdateDevInfo(apiQuery);
    return R.ok(objectMap);
  }

  /** 璁惧鍒犻櫎 */
  @DeleteMapping("/device/del/{iotId}")
  public R deleteIoTDevice(@PathVariable("iotId") String iotId) {
    try {
      log.info("鍒犻櫎璁惧,鐢ㄦ埛鏍囪瘑={},iotId={}", iotUnionId(), iotId);
      
      IoTDeviceDTO ioTDeviceDTO = iotDeviceService.selectDevInstanceBO(iotId);
      if (ioTDeviceDTO == null) {
        return R.error(IoTErrorCode.DEV_NOT_FIND.getCode(), IoTErrorCode.DEV_NOT_FIND.getName());
      }
      checkDevSelf(iotId);

      // 浣跨敤缁熶竴鍛戒护瀵硅薄
      UnifiedDownlinkCommand command = UnifiedDownlinkCommand.builder()
          .productKey(ioTDeviceDTO.getProductKey())
          .deviceId(ioTDeviceDTO.getDeviceId())
          .iotId(iotId)
          .cmd(DownCmd.DEV_DEL)
          .appUnionId(iotUnionId())
          .applicationId(iotApplicationId())
          .build()
          .validate();

      IoTProduct ioTProduct = iotProductDeviceService.getProduct(ioTDeviceDTO.getProductKey());
      return IoTDownlFactory.getIDown(ioTProduct.getThirdPlatform()).doAction(command);

    } catch (Exception e) {
      log.error("璁惧鍒犻櫎澶辫触", e);
      return R.error("璁惧鍒犻櫎澶辫触: " + e.getMessage());
    }
  }

  /** 璁惧鏌ヨ */
  @GetMapping("/device/info/{iotId}")
  public R deviceInfo(@PathVariable("iotId") String iotId) {
    log.info("鏌ヨ璁惧,鐢ㄦ埛鏍囪瘑={},iotId={}", iotUnionId(), iotId);
    IoTDeviceVO ioTDeviceVO =
        ioTDeviceMapper.apiDeviceInfo(IoTAPIQuery.builder().iotId(iotId).build());
    if (ioTDeviceVO == null) {
      return R.error(IoTErrorCode.DEV_NOT_FIND.getCode(), IoTErrorCode.DEV_NOT_FIND.getName());
    }
    checkDevSelf(iotId);
    return R.ok(ioTDeviceVO);
  }

  /** 璁惧鏌ヨ,閫氳繃deviceId */
  @GetMapping("/device/info/{productKey}/{deviceId}")
  public R deviceInfo(
      @PathVariable("productKey") String productKey, @PathVariable("deviceId") String deviceId) {
    log.info("鏌ヨ璁惧,鐢ㄦ埛鏍囪瘑={},productKey={},deviceId={}", iotUnionId(), productKey, deviceId);
    IoTAPIQuery query = IoTAPIQuery.builder().deviceId(deviceId).productKey(productKey).build();
    IoTDeviceVO ioTDeviceVO = ioTDeviceMapper.apiDeviceInfo(query);
    if (ioTDeviceVO == null) {
      return R.error(IoTErrorCode.DEV_NOT_FIND.getCode(), IoTErrorCode.DEV_NOT_FIND.getName());
    }
    checkDevSelf(query);
    return R.ok(ioTDeviceVO);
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

  /** 璁惧鍔熻兘閰嶇疆涓嬪彂 */
  @PostMapping("/device/function/{iotId}")
  public R devFunction(@PathVariable("iotId") String iotId, @RequestBody String function) {
    try {
      log.info("璁惧鍔熻兘涓嬪彂锛岀敤鎴?{},iotId={} data={} ", iotUnionId(), iotId, function);
      checkDevSelf(iotId);
      
      // 鏌ヨ璁惧淇℃伅
      Map<String, Object> map = new HashMap<>();
      map.put("iotId", iotId);
      IoTDeviceDTO ioTDeviceDTO = iotDeviceService.selectDevInstanceBO(map);
      if (ioTDeviceDTO == null) {
        return R.error(IoTErrorCode.DEV_NOT_FIND.getCode(), IoTErrorCode.DEV_NOT_FIND.getName());
      }

      // 楠岃瘉鐗╂ā鍨?      DeviceMetadata metadata = ioTDeviceDTO.getDeviceMetadata();
      if (metadata == null) {
        return R.error(
            IoTErrorCode.DEV_METADATA_NOT_FIND.getCode(),
            IoTErrorCode.DEV_METADATA_NOT_FIND.getName());
      }

      JSONObject jsonObject = JSONUtil.parseObj(function);
      AbstractFunctionMetadata ft = metadata.getFunctionOrNull(jsonObject.getStr("function"));
      if (ft == null) {
        return R.error(
            IoTErrorCode.DEV_METADATA_FUNCTION_NOT_FIND.getCode(),
            "鐗╂ā鍨嬪畾涔夌殑鍔熻兘涓嶅瓨鍦?璇锋鏌unction['" + jsonObject.getStr("function") + "']鏄惁瀛樺湪");
      }

      // 浣跨敤缁熶竴鍛戒护瀵硅薄
      UnifiedDownlinkCommand command = UnifiedDownlinkCommand.builder()
          .productKey(ioTDeviceDTO.getProductKey())
          .deviceId(ioTDeviceDTO.getDeviceId())
          .iotId(iotId)
          .cmd(DownCmd.DEV_FUNCTION)
          .function(jsonObject) // 璁剧疆鍔熻兘鍙傛暟
          .appUnionId(iotUnionId())
          .applicationId(iotApplicationId())
          .build()
          .withSource("web-api") // 鏍囪鏉ユ簮
          .validate();

      IoTProduct ioTProduct = iotProductDeviceService.getProduct(ioTDeviceDTO.getProductKey());
      return IoTDownlFactory.getIDown(ioTProduct.getThirdPlatform()).doAction(command);

    } catch (Exception e) {
      log.error("鍔熻兘涓嬪彂澶辫触", e);
      return R.error("鍔熻兘涓嬪彂澶辫触: " + e.getMessage());
    }
  }
}

