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

package cn.universal.common.utils;

import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import java.lang.reflect.Method;
import java.util.List;

/** 鍙嶅皠宸ュ叿绫? 鎻愪緵璋冪敤getter/setter鏂规硶, 璁块棶绉佹湁鍙橀噺, 璋冪敤绉佹湁鏂规硶, 鑾峰彇娉涘瀷绫诲瀷Class, 琚獳OP杩囩殑鐪熷疄绫荤瓑宸ュ叿鍑芥暟. @Author Lion Li */
@SuppressWarnings("rawtypes")
public class ReflectUtils extends ReflectUtil {

  private static final String SETTER_PREFIX = "set";

  private static final String GETTER_PREFIX = "get";

  /** 璋冪敤Getter鏂规硶. 鏀寔澶氱骇锛屽锛氬璞″悕.瀵硅薄鍚?鏂规硶 */
  @SuppressWarnings("unchecked")
  public static <E> E invokeGetter(Object obj, String propertyName) {
    Object object = obj;
    for (String name : StrUtil.split(propertyName, ".")) {
      String getterMethodName = GETTER_PREFIX + StrUtil.upperFirst(name);
      object = invoke(object, getterMethodName);
    }
    return (E) object;
  }

  /** 璋冪敤Setter鏂规硶, 浠呭尮閰嶆柟娉曞悕銆?鏀寔澶氱骇锛屽锛氬璞″悕.瀵硅薄鍚?鏂规硶 */
  public static <E> void invokeSetter(Object obj, String propertyName, E value) {
    Object object = obj;
    List<String> names = StrUtil.split(propertyName, ".");
    for (int i = 0; i < names.size(); i++) {
      if (i < names.size() - 1) {
        String getterMethodName = GETTER_PREFIX + StrUtil.upperFirst(names.get(i));
        object = invoke(object, getterMethodName);
      } else {
        String setterMethodName = SETTER_PREFIX + StrUtil.upperFirst(names.get(i));
        Method method = getMethodByName(object.getClass(), setterMethodName);
        invoke(object, method, value);
      }
    }
  }
}

