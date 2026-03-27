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

package cn.universal.web.controller.common;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.universal.admin.system.service.impl.UserApplicationService;
import cn.universal.common.exception.IoTErrorCode;
import cn.universal.common.exception.IoTException;
import cn.universal.dm.device.service.impl.IoTDeviceService;
import cn.universal.dm.device.service.impl.IoTProductDeviceService;
import cn.universal.persistence.entity.IoTUserApplication;
import cn.universal.persistence.query.IoTAPIQuery;
import cn.universal.security.service.IoTUserService;
import cn.universal.web.context.TtlAuthContextHolder;
import jakarta.annotation.Resource;
import java.util.List;

/**
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/11/15
 */
public class BaseApiController {

  @Resource protected IoTDeviceService iotDeviceService;

  @Resource private IoTProductDeviceService iotProductDeviceService;

  @Resource protected UserApplicationService userApplicationService;

  @Resource private IoTUserService ioTUserService;

  /***
   * 鑾峰彇鐢ㄦ埛鍞竴鏍囧織
   * @return
   */
  protected String iotUnionId() {
    String principal = TtlAuthContextHolder.getInstance().getContext();
    IoTUserApplication iotUserApplication = userApplicationService.getIotUserByAppid(principal);
    // 濡傛灉涓虹┖锛屽垯浣跨敤鐨勬槸瀵嗙爜
    if (iotUserApplication == null) {
      return principal;
    }
    return iotUserApplication.getUnionId();
  }

  /***
   * 鏄惁瀹㈡埛绔櫥褰?   * @return
   */
  protected boolean isOauth2ClientCredentials() {
    String principal = TtlAuthContextHolder.getInstance().getContext();
    IoTUserApplication iotUserApplication = userApplicationService.getIotUserByAppid(principal);
    // 濡傛灉涓嶄负绌猴紝鍒欎娇鐢ㄧ殑鏄鎴风
    if (iotUserApplication != null) {
      return true;
    }
    return false;
  }

  /**
   * 瀹㈡埛绔柟寮忛壌鏉冨綊灞炲埌鏌愪釜搴旂敤
   *
   * <p>瀵嗙爜鏂瑰紡褰掑睘鍒版濂?   *
   * @return
   */
  protected String iotApplicationId() {
    String principal = TtlAuthContextHolder.getInstance().getContext();
    IoTUserApplication iotUserApplication = userApplicationService.getIotUserByAppid(principal);
    if (iotUserApplication == null) {
      return null;
    }
    return iotUserApplication.getAppUniqueId();
  }

  /**
   * 鍒ゆ柇鏄惁鑷繁鐨勫簲鐢?   *
   * @param appid
   * @return
   */
  protected boolean checkAPPSelf(String appid) {
    if (StrUtil.isBlank(appid)) {
      throw new IoTException("appid涓嶈兘涓虹┖");
    }
    String unionId = iotUnionId();
    List<IoTUserApplication> userApps = userApplicationService.getUserAppByUnionId(unionId);
    if (CollectionUtil.isEmpty(userApps)) {
      throw new IoTException("浣犲綋鍓嶆病鏈夊簲鐢?);
    }
    for (IoTUserApplication userApplication : userApps) {
      if (appid.equals(userApplication.getAppId())) {
        return true;
      }
    }
    throw new IoTException(
        "appid=[" + appid + "]搴旂敤娌℃湁鎿嶄綔鏉冮檺锛?, IoTErrorCode.APPLICATION_NOT_FOR_YOU.getCode());
  }

  /**
   * 鍒ゆ柇鏄惁鑷繁鐨勮澶?   *
   * @param iotId 璁惧鍞竴缂栫爜
   * @return
   */
  protected boolean checkDevSelf(String iotId) {
    boolean flag =
        iotDeviceService.selectDevCount(
            IoTAPIQuery.builder()
                .iotId(iotId)
                .applicationId(iotApplicationId())
                .iotUnionId(iotUnionId())
                .build());
    if (!flag) {
      throw new IoTException("姝よ澶囨病鏈夋搷浣滄潈闄愶紒", IoTErrorCode.DEV_NOT_FOR_YOU.getCode());
    }
    return true;
  }

  /**
   * 鏍￠獙浜у搧鎴栬€呰澶囨槸鍚﹀睘浜庤嚜宸?   *
   * @param iotAPIQuery
   */
  protected void checkDevOrProductSelf(IoTAPIQuery iotAPIQuery) {
    iotAPIQuery.setIotUnionId(iotUnionId());
    int selfProduct =
        iotProductDeviceService.selectProductCount(iotAPIQuery.getProductKey(), iotUnionId());
    boolean devCount = iotDeviceService.selectDevCount(iotAPIQuery);
    if (selfProduct <= 0 && !devCount) {
      throw new IoTException("鎮ㄦ病鏈夋潈闄愭搷浣滄璁惧鎴栦骇鍝侊紒", IoTErrorCode.DEV_NOT_FOR_YOU.getCode());
    }
  }

  protected boolean checkDevSelf(IoTAPIQuery iotAPIQuery) {
    iotAPIQuery.setIotUnionId(iotUnionId());
    boolean flag = iotDeviceService.selectDevCount(iotAPIQuery);
    if (!flag) {
      throw new IoTException("姝よ澶囨病鏈夋搷浣滄潈闄愶紒", IoTErrorCode.DEV_NOT_FOR_YOU.getCode());
    }
    return true;
  }

  protected void checkProductSelf(String productKey) {
    int flag = iotProductDeviceService.selectProductCount(productKey, iotUnionId());
    if (flag <= 0) {
      throw new IoTException("鏃犱骇鍝佹潈闄?, IoTErrorCode.PRODUCT_NOT_FOR_YOU.getCode());
    }
  }
}

