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

package cn.universal.web.config.intercepter;

import cn.hutool.json.JSONObject;
import cn.universal.common.constant.IoTConstant;
import cn.universal.web.config.log.WebLog;
import cn.universal.web.config.log.WebLogKits;
import cn.universal.web.context.TtlAuthContextHolder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@Order(100)
public class APILogPrintIntercepter implements HandlerInterceptor {

  private static final Logger log = LoggerFactory.getLogger(APILogPrintIntercepter.class);

  // 浣跨敤ScopedValue鏇夸唬ThreadLocal锛岃嚜鍔ㄧ鐞嗙敓鍛藉懆鏈?  private static final ThreadLocal<WebLog> WEB_LOG_SCOPE = ThreadLocal.withInitial(() -> null);

  @Value(value = "${logback.enable:true}")
  private boolean logEnable;

  @Value(value = "${logback.weblog.resp:true}")
  private boolean logRespEnable;

  @Override
  public boolean preHandle(
      HttpServletRequest request, HttpServletResponse response, Object handler) {
    long startTime = System.currentTimeMillis();
    String principal = TtlAuthContextHolder.getInstance().getContext();
    WebLog webLog = WebLog.builder().entryTime(startTime).build();
    JSONObject reqParams = WebLogKits.getParameters(request);
    JSONObject reqJsonData = WebLogKits.getJsonData(request);
    reqParams.putAll(reqJsonData);
    webLog.setReqParams(reqParams.toString());
    JSONObject headersInfo = WebLogKits.getHeadersInfo(request);
    headersInfo.set("principal", principal);
    webLog.setHeaderInfo(headersInfo.toString());

    // 浣跨敤ScopedValue璁剧疆WebLog
    WEB_LOG_SCOPE.set(webLog);

    return true;
  }

  @Override
  public void afterCompletion(
      HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
    try {
      WebLog webLog = WEB_LOG_SCOPE.get();
      webLog.setReturnTime(System.currentTimeMillis());
      webLog.setTraceId(MDC.get(IoTConstant.TRACE_ID));
      webLog.log();
    } catch (IllegalStateException e) {
      log.warn("WebLog鏈缃紝璺宠繃鏃ュ織璁板綍");
    } finally {
      WEB_LOG_SCOPE.remove();
    }
    // ScopedValue浼氳嚜鍔ㄦ竻鐞嗭紝鏃犻渶鎵嬪姩remove
  }
}

