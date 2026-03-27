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

package cn.universal.quartz.util;

import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.StrUtil;
import cn.universal.common.utils.SpringUtils;
import cn.universal.quartz.domain.SysJob;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.LinkedList;
import java.util.List;

/** 浠诲姟鎵ц宸ュ叿 @Author ruoyi */
public class JobInvokeUtil {

  /**
   * 鎵ц鏂规硶
   *
   * @param sysJob 绯荤粺浠诲姟
   */
  public static void invokeMethod(SysJob sysJob) throws Exception {
    String invokeTarget = sysJob.getInvokeTarget();
    String beanName = getBeanName(invokeTarget);
    String methodName = getMethodName(invokeTarget);
    List<Object[]> methodParams = getMethodParams(invokeTarget);

    if (!isValidClassName(beanName)) {
      Object bean = SpringUtils.getBean(beanName);
      invokeMethod(bean, methodName, methodParams);
    } else {
      Object bean = Class.forName(beanName).newInstance();
      invokeMethod(bean, methodName, methodParams);
    }
  }

  /**
   * 璋冪敤浠诲姟鏂规硶
   *
   * @param bean 鐩爣瀵硅薄
   * @param methodName 鏂规硶鍚嶇О
   * @param methodParams 鏂规硶鍙傛暟
   */
  private static void invokeMethod(Object bean, String methodName, List<Object[]> methodParams)
      throws NoSuchMethodException,
          SecurityException,
          IllegalAccessException,
          IllegalArgumentException,
          InvocationTargetException {
    if (Validator.isNotNull(methodParams) && methodParams.size() > 0) {
      Method method =
          bean.getClass().getDeclaredMethod(methodName, getMethodParamsType(methodParams));
      method.invoke(bean, getMethodParamsValue(methodParams));
    } else {
      Method method = bean.getClass().getDeclaredMethod(methodName);
      method.invoke(bean);
    }
  }

  /**
   * 鏍￠獙鏄惁涓轰负class鍖呭悕
   *
   * @param str 鍚嶇О
   * @return true鏄?false鍚?   */
  public static boolean isValidClassName(String invokeTarget) {
    return StrUtil.count(invokeTarget, ".") > 1;
  }

  /**
   * 鑾峰彇bean鍚嶇О
   *
   * @param invokeTarget 鐩爣瀛楃涓?   * @return bean鍚嶇О
   */
  public static String getBeanName(String invokeTarget) {
    String beanName = StrUtil.subBefore(invokeTarget, "(", false);
    return StrUtil.subBefore(beanName, ".", true);
  }

  /**
   * 鑾峰彇bean鏂规硶
   *
   * @param invokeTarget 鐩爣瀛楃涓?   * @return method鏂规硶
   */
  public static String getMethodName(String invokeTarget) {
    String methodName = StrUtil.subBefore(invokeTarget, "(", false);
    return StrUtil.subAfter(methodName, ".", true);
  }

  /**
   * 鑾峰彇method鏂规硶鍙傛暟鐩稿叧鍒楄〃
   *
   * @param invokeTarget 鐩爣瀛楃涓?   * @return method鏂规硶鐩稿叧鍙傛暟鍒楄〃
   */
  public static List<Object[]> getMethodParams(String invokeTarget) {
    String methodStr = StrUtil.subBetween(invokeTarget, "(", ")");
    if (StrUtil.isEmpty(methodStr)) {
      return null;
    }
    String[] methodParams = methodStr.split(",");
    List<Object[]> classs = new LinkedList<>();
    for (int i = 0; i < methodParams.length; i++) {
      String str = StrUtil.trimToEmpty(methodParams[i]);
      // String瀛楃涓茬被鍨嬶紝鍖呭惈'
      if (StrUtil.contains(str, "'")) {
        classs.add(new Object[] {StrUtil.replace(str, "'", ""), String.class});
      }
      // boolean甯冨皵绫诲瀷锛岀瓑浜巘rue鎴栬€協alse
      else if (StrUtil.equals(str, "true") || StrUtil.equalsIgnoreCase(str, "false")) {
        classs.add(new Object[] {Boolean.valueOf(str), Boolean.class});
      }
      // long闀挎暣褰紝鍖呭惈L
      else if (StrUtil.containsIgnoreCase(str, "L")) {
        classs.add(
            new Object[] {Long.valueOf(StrUtil.replaceIgnoreCase(str, "L", "")), Long.class});
      }
      // double娴偣绫诲瀷锛屽寘鍚獶
      else if (StrUtil.containsIgnoreCase(str, "D")) {
        classs.add(
            new Object[] {Double.valueOf(StrUtil.replaceIgnoreCase(str, "D", "")), Double.class});
      }
      // 鍏朵粬绫诲瀷褰掔被涓烘暣褰?      else {
        classs.add(new Object[] {Integer.valueOf(str), Integer.class});
      }
    }
    return classs;
  }

  /**
   * 鑾峰彇鍙傛暟绫诲瀷
   *
   * @param methodParams 鍙傛暟鐩稿叧鍒楄〃
   * @return 鍙傛暟绫诲瀷鍒楄〃
   */
  public static Class<?>[] getMethodParamsType(List<Object[]> methodParams) {
    Class<?>[] classs = new Class<?>[methodParams.size()];
    int index = 0;
    for (Object[] os : methodParams) {
      classs[index] = (Class<?>) os[1];
      index++;
    }
    return classs;
  }

  /**
   * 鑾峰彇鍙傛暟鍊?   *
   * @param methodParams 鍙傛暟鐩稿叧鍒楄〃
   * @return 鍙傛暟鍊煎垪琛?   */
  public static Object[] getMethodParamsValue(List<Object[]> methodParams) {
    Object[] classs = new Object[methodParams.size()];
    int index = 0;
    for (Object[] os : methodParams) {
      classs[index] = (Object) os[0];
      index++;
    }
    return classs;
  }
}

