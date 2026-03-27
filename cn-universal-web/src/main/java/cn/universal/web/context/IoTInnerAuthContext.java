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

package cn.universal.web.context;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.admin.system.service.impl.UserApplicationService;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.exception.IoTException;
import cn.universal.common.utils.AESOperator;
import cn.universal.common.utils.AuthUtil;
import cn.universal.persistence.entity.IoTUserApplication;
import cn.universal.persistence.mapper.IoTUserMapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/8/30
 */
@Slf4j
@Component
public class IoTInnerAuthContext {

  @Resource private UserApplicationService userApplicationService;

  @Resource private IoTUserMapper iotUserMapper;

  public JSONObject checkAndDecryptMsg(String encrypt, HttpServletRequest request) {

    String appId = request.getHeader(IoTConstant.HTTP_HEADER_APP);
    String time = request.getHeader(IoTConstant.HTTP_HEADER_TIME);
    String auth = request.getHeader(IoTConstant.HTTP_HEADER_AUTH);
    if (StrUtil.isBlank(appId)) {
      throw new IoTException("璇锋眰澶碵" + IoTConstant.HTTP_HEADER_APP + "] 涓嶈兘涓虹┖", -1);
    }
    if (StrUtil.isBlank(time)) {
      throw new IoTException("璇锋眰澶碵" + IoTConstant.HTTP_HEADER_TIME + "] 涓嶈兘涓虹┖", -1);
    }
    if (StrUtil.isBlank(time)) {
      throw new IoTException("璇锋眰澶碵" + IoTConstant.HTTP_HEADER_AUTH + "] 涓嶈兘涓虹┖", -1);
    }
    IoTUserApplication iotUserApplication = userApplicationService.getUserAppByAppid(appId);

    ZonedDateTime temporalAccessor = ZonedDateTime.from(AuthUtil.parseZ8DateTime(time));
    ZonedDateTime now = ZonedDateTime.now().withZoneSameInstant(ZoneId.of(IoTConstant.HTTP_UTC_8));
    if (Duration.between(now, temporalAccessor).abs().getSeconds()
        > IoTConstant.HTTP_AUTH_TIMEOUT) {
      log.info(
          "app=[{}] IP=[{}] 楠岃瘉宸茶繃鏈?, iotUserApplication.getUnionId(), IPUtils.getIpAddr(request));
      throw new IoTException("auth expire", 10000);
    }

    String curAuth = AuthUtil.hashingMsg(time, iotUserApplication.getAppId(), encrypt);
    if (!Objects.equals(auth, curAuth)) {
      log.info(
          "app銆恵}銆慺rom {},auth锛歿},curAuth锛歿} 楠岃瘉澶辫触",
          iotUserApplication.getUnionId(),
          IPUtils.getIpAddr(request),
          auth,
          curAuth);
      throw new IoTException("auth failed", 10000);
    }

    if (!encrypt.startsWith("{") || !encrypt.endsWith("}")) {
      encrypt =
          AESOperator.getInstance()
              .decrypt(
                  encrypt.trim(), iotUserApplication.getAppId(), iotUserApplication.getAppSecret());
      if (encrypt == null) {
        log.info("app銆恵}銆慺rom {} 瑙ｅ瘑閿欒", iotUserApplication.getAppId(), IPUtils.getIpAddr(request));
        throw new IoTException("decrypt msg failed", 10000);
      }
    }
    JSONObject decode = JSONUtil.parseObj(encrypt);
    // 璁剧疆appUnionId
    decode.set("appUnionId", iotUserApplication.getUnionId());
    decode.set("applicationId", iotUserApplication.getAppUniqueId());
    return decode;
  }
}

