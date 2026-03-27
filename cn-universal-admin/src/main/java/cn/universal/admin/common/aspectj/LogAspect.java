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

package cn.universal.admin.common.aspectj;

import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.universal.common.annotation.Log;
import cn.universal.common.enums.BusinessStatus;
import cn.universal.common.enums.HttpMethod;
import cn.universal.common.utils.LocationUtils;
import cn.universal.common.utils.ServletUtils;
import cn.universal.common.utils.SpringUtils;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.SysOperLog;
import cn.universal.security.service.AdminLogService;
import cn.universal.security.service.IoTUserService;
import cn.universal.security.utils.SecurityUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Map;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.HandlerMapping;

/** 鎿嶄綔鏃ュ織璁板綍澶勭悊 */
@Aspect
@Component
public class LogAspect {

  @Resource private IoTUserService ioTUserService;
  private static final Logger log = LoggerFactory.getLogger(LogAspect.class);

  // 閰嶇疆缁囧叆鐐?  @Pointcut("@annotation(cn.universal.common.annotation.Log)")
  public void logPointCut() {}

  /**
   * 澶勭悊瀹岃姹傚悗鎵ц
   *
   * @param joinPoint 鍒囩偣
   */
  @AfterReturning(pointcut = "logPointCut()", returning = "jsonResult")
  public void doAfterReturning(JoinPoint joinPoint, Object jsonResult) {
    handleLog(joinPoint, null, jsonResult);
  }

  /**
   * 鎷︽埅寮傚父鎿嶄綔
   *
   * @param joinPoint 鍒囩偣
   * @param e 寮傚父
   */
  @AfterThrowing(value = "logPointCut()", throwing = "e")
  public void doAfterThrowing(JoinPoint joinPoint, Exception e) {
    handleLog(joinPoint, e, null);
  }

  protected void handleLog(final JoinPoint joinPoint, final Exception e, Object jsonResult) {
    try {
      // 鑾峰緱娉ㄨВ
      Log controllerLog = getAnnotationLog(joinPoint);
      if (controllerLog == null) {
        return;
      }

      // 鑾峰彇褰撳墠鐨勭敤鎴?      IoTUser iotUser = ioTUserService.selectUserByUnionId(SecurityUtils.getUnionId());

      // *========鏁版嵁搴撴棩蹇?========*//
      SysOperLog operLog = new SysOperLog();
      operLog.setStatus(BusinessStatus.SUCCESS.ordinal());
      // 璇锋眰鐨勫湴鍧€
      String ip = ServletUtils.getClientIP();
      operLog.setOperIp(ip);
      operLog.setOperLocation(LocationUtils.getLocationByIp(ip));
      // 杩斿洖鍙傛暟
      operLog.setJsonResult(JSONUtil.toJsonStr(jsonResult));

      operLog.setOperUrl(ServletUtils.getRequest().getRequestURI());
      if (iotUser != null) {
        operLog.setOperName(iotUser.getUsername());
      }

      if (e != null) {
        operLog.setStatus(BusinessStatus.FAIL.ordinal());
        operLog.setErrorMsg(StrUtil.sub(e.getMessage(), 0, 2000));
      }
      // 璁剧疆鏂规硶鍚嶇О
      String className = joinPoint.getTarget().getClass().getName();
      String methodName = joinPoint.getSignature().getName();
      operLog.setMethod(className + "." + methodName + "()");
      // 璁剧疆璇锋眰鏂瑰紡
      operLog.setRequestMethod(ServletUtils.getRequest().getMethod());
      // 澶勭悊璁剧疆娉ㄨВ涓婄殑鍙傛暟
      getControllerMethodDescription(joinPoint, controllerLog, operLog);
      // 淇濆瓨鏁版嵁搴?      SpringUtils.getBean(AdminLogService.class).recordOper(operLog);
    } catch (Exception exp) {
      // 璁板綍鏈湴寮傚父鏃ュ織
      log.error("==鍓嶇疆閫氱煡寮傚父==");
      log.error("寮傚父淇℃伅", exp);
    }
  }

  /**
   * 鑾峰彇娉ㄨВ涓鏂规硶鐨勬弿杩颁俊鎭?鐢ㄤ簬Controller灞傛敞瑙?   *
   * @param log 鏃ュ織
   * @param operLog 鎿嶄綔鏃ュ織
   */
  public void getControllerMethodDescription(JoinPoint joinPoint, Log log, SysOperLog operLog)
      throws Exception {
    // 璁剧疆action鍔ㄤ綔
    operLog.setBusinessType(log.businessType().ordinal());
    // 璁剧疆鏍囬
    operLog.setTitle(log.title());
    // 璁剧疆鎿嶄綔浜虹被鍒?    operLog.setOperatorType(log.operatorType().ordinal());
    // 鏄惁闇€瑕佷繚瀛榬equest锛屽弬鏁板拰鍊?    if (log.isSaveRequestData()) {
      // 鑾峰彇鍙傛暟鐨勪俊鎭紝浼犲叆鍒版暟鎹簱涓€?      setRequestValue(joinPoint, operLog);
    }
  }

  /**
   * 鑾峰彇璇锋眰鐨勫弬鏁帮紝鏀惧埌log涓?   *
   * @param operLog 鎿嶄綔鏃ュ織
   * @throws Exception 寮傚父
   */
  private void setRequestValue(JoinPoint joinPoint, SysOperLog operLog) throws Exception {
    String requestMethod = operLog.getRequestMethod();
    if (HttpMethod.PUT.name().equals(requestMethod)
        || HttpMethod.POST.name().equals(requestMethod)) {
      String params = argsArrayToString(joinPoint.getArgs());
      operLog.setOperParam(StrUtil.sub(params, 0, 2000));
    } else {
      Map<?, ?> paramsMap =
          (Map<?, ?>)
              ServletUtils.getRequest()
                  .getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
      operLog.setOperParam(StrUtil.sub(paramsMap.toString(), 0, 2000));
    }
  }

  /** 鏄惁瀛樺湪娉ㄨВ锛屽鏋滃瓨鍦ㄥ氨鑾峰彇 */
  private Log getAnnotationLog(JoinPoint joinPoint) throws Exception {
    Signature signature = joinPoint.getSignature();
    MethodSignature methodSignature = (MethodSignature) signature;
    Method method = methodSignature.getMethod();

    if (method != null) {
      return method.getAnnotation(Log.class);
    }
    return null;
  }

  /** 鍙傛暟鎷艰 */
  private String argsArrayToString(Object[] paramsArray) {
    StringBuilder params = new StringBuilder();
    if (paramsArray != null && paramsArray.length > 0) {
      for (Object o : paramsArray) {
        if (Validator.isNotNull(o) && !isFilterObject(o)) {
          params.append(JSONUtil.toJsonStr(o)).append(" ");
        }
      }
    }
    return params.toString().trim();
  }

  /**
   * 鍒ゆ柇鏄惁闇€瑕佽繃婊ょ殑瀵硅薄銆?   *
   * @param o 瀵硅薄淇℃伅銆?   * @return 濡傛灉鏄渶瑕佽繃婊ょ殑瀵硅薄锛屽垯杩斿洖true锛涘惁鍒欒繑鍥瀎alse銆?   */
  @SuppressWarnings("rawtypes")
  public boolean isFilterObject(final Object o) {
    Class<?> clazz = o.getClass();
    if (clazz.isArray()) {
      return clazz.getComponentType().isAssignableFrom(MultipartFile.class);
    } else if (Collection.class.isAssignableFrom(clazz)) {
      Collection collection = (Collection) o;
      for (Object value : collection) {
        return value instanceof MultipartFile;
      }
    } else if (Map.class.isAssignableFrom(clazz)) {
      Map map = (Map) o;
      for (Object value : map.entrySet()) {
        Map.Entry entry = (Map.Entry) value;
        return entry.getValue() instanceof MultipartFile;
      }
    }
    return o instanceof MultipartFile
        || o instanceof HttpServletRequest
        || o instanceof HttpServletResponse
        || o instanceof BindingResult;
  }
}

