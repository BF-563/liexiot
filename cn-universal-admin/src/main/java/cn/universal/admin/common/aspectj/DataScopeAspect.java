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
import cn.universal.common.annotation.DataScope;
import cn.universal.common.domain.BaseEntity;
import cn.universal.common.utils.ReflectUtils;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.security.service.IoTUserService;
import cn.universal.security.utils.SecurityUtils;
import jakarta.annotation.Resource;
import java.lang.reflect.Method;
import java.util.Map;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

/** 鏁版嵁杩囨护澶勭悊 */
@Aspect
@Component
public class DataScopeAspect {

  /** 鏁版嵁鑼冨洿 */
  public static final String SCOPE = "scope";

  @Resource private IoTUserService ioTUserService;

  // 閰嶇疆缁囧叆鐐?  @Pointcut("@annotation(cn.universal.common.annotation.DataScope)")
  public void dataScopePointCut() {}

  @Before("dataScopePointCut()")
  public void doBefore(JoinPoint point) throws Throwable {
    clearDataScope(point);
    handleDataScope(point);
  }

  protected void handleDataScope(final JoinPoint joinPoint) {
    // 鑾峰緱娉ㄨВ
    DataScope controllerDataScope = getAnnotationLog(joinPoint);
    if (controllerDataScope == null) {
      return;
    }
    IoTUser iotUser = ioTUserService.selectUserByUnionId(SecurityUtils.getUnionId());
    if (!iotUser.isAdmin()) {
      dataScopeFilter(joinPoint, controllerDataScope, iotUser.getUnionId());
    }
  }

  /**
   * 鏁版嵁鑼冨洿杩囨护
   *
   * @param joinPoint 鍒囩偣
   * @param dataScope 鏁版嵁鑼冨洿
   * @param unionId 鐢ㄦ埛unionId
   */
  public static void dataScopeFilter(JoinPoint joinPoint, DataScope dataScope, String unionId) {

    StringBuilder sqlString = new StringBuilder();
    String alias = StrUtil.isNotBlank(dataScope.alias()) ? dataScope.alias() + "." : "";
    sqlString.append(StrUtil.format(" {}union_id = '{}' ", alias, unionId));

    if (StrUtil.isNotBlank(dataScope.created())) {
      sqlString.append(StrUtil.format(" or {} = '{}' ", dataScope.created(), unionId));
    }

    putDataScope(joinPoint, sqlString.toString(), SCOPE);
  }

  /** 鏄惁瀛樺湪娉ㄨВ锛屽鏋滃瓨鍦ㄥ氨鑾峰彇 */
  private DataScope getAnnotationLog(JoinPoint joinPoint) {
    Signature signature = joinPoint.getSignature();
    MethodSignature methodSignature = (MethodSignature) signature;
    Method method = methodSignature.getMethod();

    if (method != null) {
      return method.getAnnotation(DataScope.class);
    }
    return null;
  }

  /** 鎷兼帴鏉冮檺sql鍓嶅厛娓呯┖params.dataScope鍙傛暟闃叉娉ㄥ叆 */
  private void clearDataScope(final JoinPoint joinPoint) {
    Object params = joinPoint.getArgs()[0];
    if (Validator.isNotNull(params)) {
      putDataScope(joinPoint, "", SCOPE);
    }
  }

  private static void putDataScope(JoinPoint joinPoint, String sql, String queryKey) {
    Object params = joinPoint.getArgs()[0];
    if (Validator.isNotNull(params)) {
      if (params instanceof BaseEntity) {
        BaseEntity baseEntity = (BaseEntity) params;
        baseEntity.getParams().put(queryKey, sql);
      } else {
        Map<String, Object> invoke = ReflectUtils.invokeGetter(params, "params");
        invoke.put(queryKey, sql);
      }
    }
  }
}

