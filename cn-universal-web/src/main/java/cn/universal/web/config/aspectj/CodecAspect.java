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

package cn.universal.web.config.aspectj;

import cn.universal.admin.system.service.impl.IoTDeviceMessageCodecService;
import cn.universal.common.exception.CodeKeyException;
import cn.universal.persistence.codec.CodecParam;
import cn.universal.web.config.annotation.CodeBody;
import cn.universal.web.config.annotation.CodeKey;
import cn.universal.web.config.annotation.Codec;
import jakarta.annotation.Resource;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestBody;

/** 缂栬В鐮佸垏闈?@Author gitee.com/LiexIoT */
@Aspect
@Component
@Slf4j
public class CodecAspect {

  @Resource private IoTDeviceMessageCodecService ioTDeviceMessageCodecService;

  /** 璁剧疆鍒囧叆鐐?*/
  @Pointcut("@annotation(cn.universal.web.config.annotation.Codec)")
  public void codecCut() {}

  /**
   * 鑾峰彇鏂规硶鍙傛暟涓殑鍞竴key鍜岃杞爜瀵硅薄
   *
   * @param joinPoint
   * @return
   */
  private CodecParam getParam(JoinPoint joinPoint) {
    Object[] params = joinPoint.getArgs();
    MethodSignature signature = (MethodSignature) joinPoint.getSignature();
    Method method = signature.getMethod();
    String[] parameterNames = signature.getParameterNames();
    Parameter[] parameters = method.getParameters();
    Codec codeC = method.getAnnotation(Codec.class);
    Object codeBody = null;
    String codeKey = codeC.codeKey();
    for (int i = 0; i < parameters.length; i++) {
      Parameter parameter = parameters[i];
      if (parameter.getAnnotation(CodeBody.class) != null
          || parameter.getAnnotation(RequestBody.class) != null) {
        codeBody = params[i];
      }
      if (parameter.getAnnotation(CodeKey.class) != null || "codeKey".equals(parameterNames[i])) {
        codeKey = params[i].toString();
      }
    }
    if (StringUtils.isEmpty(codeKey)) {
      throw new CodeKeyException("codeKey is not found");
    }
    if (Objects.isNull(codeBody)) {
      throw new CodeKeyException("codeBody is not found");
    }

    return new CodecParam(codeKey, codeBody);
  }

  /**
   * 灏嗙粡杩囩紪瑙ｇ爜杞崲鍚庣殑鏂板€兼斁鍏ュ埌鏂规硶鐨勫弬鏁颁腑
   *
   * @param joinPoint
   * @param newValue
   * @return
   */
  private Object[] changeCodeBodyValue(JoinPoint joinPoint, Object newValue) {
    Object[] params = joinPoint.getArgs();
    MethodSignature signature = (MethodSignature) joinPoint.getSignature();
    Method method = signature.getMethod();
    Parameter[] parameters = method.getParameters();
    for (int i = 0; i < parameters.length; i++) {
      Parameter parameter = parameters[i];
      if (parameter.getAnnotation(CodeBody.class) != null
          || parameter.getAnnotation(RequestBody.class) != null) {
        params[i] = newValue;
      }
    }
    return params;
  }

  /**
   * 缂栬В鐮佸垏闈?   *
   * @param joinPoint
   * @return
   * @throws Throwable
   */
  @Around("codecCut()")
  public Object aroundMethod(ProceedingJoinPoint joinPoint) throws Throwable {
    Object[] params = joinPoint.getArgs();
    if (params.length == 0) {
      return joinPoint.proceed();
    }
    CodecParam param = getParam(joinPoint);

    Object newValue =
        ioTDeviceMessageCodecService.preDecode(param.getCodeKey(), param.getCodeBody());
    // 灏嗚浆鎹㈠悗鐨勫€兼斁鍏ユ柟娉曞弬鏁颁腑
    Object[] methodParams = changeCodeBodyValue(joinPoint, newValue);

    Object result = joinPoint.proceed(methodParams);
    // 鏆傛椂涓嶇敤
    //    Object encodeBody = ioTDeviceMessageCodecService.encode(param.getCodeKey(),
    // JSONUtil.toJsonStr(result));
    return result;
  }
}

