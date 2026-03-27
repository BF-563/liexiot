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
import cn.universal.admin.platform.service.IIoTProductService;
import cn.universal.common.domain.R;
import cn.universal.core.message.UnifiedDownlinkCommand;
import cn.universal.core.service.IoTDownlFactory;
import cn.universal.dm.device.entity.IoTDevicePropertiesBO;
import cn.universal.dm.device.service.impl.IoTDeviceShadowService;
import cn.universal.dm.device.service.impl.IoTProductDeviceService;
import cn.universal.dm.device.service.log.IIoTDeviceDataService;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.vo.IoTDeviceLogMetadataVO;
import cn.universal.persistence.query.LogQuery;
import cn.universal.persistence.query.PageBean;
import cn.universal.security.BaseController;
import cn.universal.web.context.IoTInnerAuthContext;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * IoT璁惧閫氫俊鎺у埗鍣?V1鐗堟湰
 *
 * <p>鎻愪緵IoT璁惧涓庡钩鍙颁箣闂寸殑閫氫俊鎺ュ彛锛屽寘鎷細 - 璁惧涓婅鏁版嵁鎺ユ敹锛圚TTP銆乀CP绛夊崗璁級 - 璁惧涓嬭鎸囦护鍙戦€?- 璁惧褰卞瓙鏌ヨ - 浜у搧淇℃伅鏌ヨ -
 * 绗笁鏂瑰钩鍙伴泦鎴愶紙涔愭銆佺Щ鍔∣neNet绛夛級
 *
 * <p>璇ユ帶鍒跺櫒鏀寔澶氱璁惧鍗忚鍜岀涓夋柟骞冲彴锛岄噰鐢ㄥ伐鍘傛ā寮?鏍规嵁浜у搧閰嶇疆鑷姩閫夋嫨瀵瑰簲鐨勫鐞嗘湇鍔°€? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/8/12 19:11
 */
@RestController
@RequestMapping("iot")
@Slf4j(topic = "api_log")
public class IoTApiController extends BaseController {

  /** IoT浜у搧璁惧鏈嶅姟 */
  @Resource private IoTProductDeviceService iotProductDeviceService;

  /** IoT璁惧褰卞瓙鏈嶅姟 */
  @Resource private IoTDeviceShadowService iotDeviceShadowService;

  /** IoT鍐呴儴璁よ瘉涓婁笅鏂?*/
  @Resource private IoTInnerAuthContext ioTInnerAuthContext;

  /** 璁惧浜у搧鏈嶅姟 */
  @Resource private IIoTProductService devProductService;

  /** IoT璁惧鏁版嵁鏈嶅姟 */
  @Autowired private IIoTDeviceDataService iIoTDeviceDataService;

  /**
   * 璁惧涓嬭鎸囦护鍙戦€侊紙鍔犲瘑鐗堟湰锛?   *
   * <p>鍚戞寚瀹氫骇鍝佺殑璁惧鍙戦€佸姞瀵嗙殑涓嬭鎸囦护锛屾敮鎸佹秷鎭獙璇佸拰瑙ｅ瘑
   *
   * @param productKey 浜у搧鏍囪瘑
   * @param downRequest 鍔犲瘑鐨勪笅琛岃姹傚唴瀹?   * @param request HTTP璇锋眰瀵硅薄
   * @return 澶勭悊缁撴灉
   */
  @RequestMapping("/v1/down/{productKey}")
  public R iotDown(
      @PathVariable("productKey") String productKey,
      @RequestBody String downRequest,
      HttpServletRequest request) {
    JSONObject data = ioTInnerAuthContext.checkAndDecryptMsg(downRequest, request);
    IoTProduct ioTProduct = iotProductDeviceService.getProduct(productKey);
    // 杞崲涓篣nifiedDownlinkCommand锛堜繚鎸佹墍鏈夊弬鏁帮級
    UnifiedDownlinkCommand command = UnifiedDownlinkCommand.fromJson(data);
    return IoTDownlFactory.getIDown(ioTProduct.getThirdPlatform()).doAction(command);
  }

  /**
   * 鏌ヨ浜у搧淇℃伅
   *
   * <p>鏍规嵁浜у搧鏍囪瘑鑾峰彇浜у搧鐨勮缁嗕俊鎭?   *
   * @param productKey 浜у搧鏍囪瘑
   * @return 浜у搧淇℃伅
   */
  @RequestMapping(value = "/product/{productKey}")
  public R queryProduct(@PathVariable("productKey") String productKey) {
    IoTProduct ioTProduct = iotProductDeviceService.getProduct(productKey);
    return R.ok(ioTProduct);
  }

  /**
   * 鏌ヨ璁惧褰卞瓙
   *
   * <p>鑾峰彇鎸囧畾IoT璁惧鐨勫奖瀛愮姸鎬佷俊鎭?   *
   * @param iotId IoT璁惧鏍囪瘑
   * @return 璁惧褰卞瓙灞炴€у垪琛?   */
  @RequestMapping(value = "/device/shadow/{iotId}")
  public R shadow(@PathVariable("iotId") String iotId) {
    List<IoTDevicePropertiesBO> propertiesBOS = iotDeviceShadowService.getDevState(iotId);
    return R.ok(propertiesBOS);
  }

  /**
   * 鏌ヨ璁惧浜嬩欢鍏冩暟鎹垪琛?   *
   * <p>鏍规嵁鏌ヨ鏉′欢鑾峰彇璁惧鐨勪簨浠剁粺璁′俊鎭拰鍏冩暟鎹?   *
   * @param logQuery 鏃ュ織鏌ヨ鏉′欢
   * @return 璁惧鏃ュ織鍏冩暟鎹垎椤电粨鏋?   */
  @PostMapping("/device/meta/list")
  public Object logMeta(@RequestBody LogQuery logQuery) {
    PageBean<IoTDeviceLogMetadataVO> devLogMetaVoPageBean =
        iIoTDeviceDataService.queryLogMeta(logQuery);
    return devLogMetaVoPageBean;
  }

  /**
   * 娴嬭瘯鏃ュ織璁板綍鎺ュ彛
   *
   * <p>鐢ㄤ簬娴嬭瘯鍜岃皟璇曠殑绠€鍗曟帴鍙ｏ紝璁板綍浼犲叆鐨勬秷鎭唴瀹?   *
   * @param msg 娴嬭瘯娑堟伅鍐呭
   * @return 鍘熸秷鎭唴瀹?   */
  @RequestMapping("/echo")
  public Object iotEcho(String msg) {
    log.info("娴嬭瘯鏃ュ織璁板綍: {}", msg);
    return msg;
  }
}

