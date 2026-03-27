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

package cn.universal.admin.network.utils;

import cn.hutool.core.util.StrUtil;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;

/**
 * 缃戠粶绫诲瀷宸ュ叿绫? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j
public class NetworkTypeUtil {

  /** 鏀寔鐨勭綉缁滅被鍨嬪垪琛?*/
  public static final List<String> SUPPORTED_TYPES =
      Arrays.asList("TCP_CLIENT", "TCP_SERVER", "MQTT_CLIENT", "MQTT_SERVER", "UDP");

  /**
   * 瑙ｆ瀽缃戠粶绫诲瀷瀛楃涓诧紝鏀寔閫楀彿鍒嗛殧鐨勫涓被鍨?   *
   * @param typeStr 绫诲瀷瀛楃涓诧紝濡?"MQTT_CLIENT,MQTT_SERVER"
   * @return 绫诲瀷鍒楄〃
   */
  public static List<String> parseTypes(String typeStr) {
    if (StrUtil.isBlank(typeStr)) {
      return List.of();
    }

    // 鍒嗗壊骞舵竻鐞嗙┖鐧藉瓧绗?    return Arrays.stream(typeStr.split(","))
        .map(String::trim)
        .filter(StrUtil::isNotBlank)
        .collect(Collectors.toList());
  }

  /**
   * 楠岃瘉缃戠粶绫诲瀷鏄惁鏈夋晥
   *
   * @param type 缃戠粶绫诲瀷
   * @return 鏄惁鏈夋晥
   */
  public static boolean isValidType(String type) {
    return SUPPORTED_TYPES.contains(type);
  }

  /**
   * 楠岃瘉澶氫釜缃戠粶绫诲瀷鏄惁閮芥湁鏁?   *
   * @param types 缃戠粶绫诲瀷鍒楄〃
   * @return 鏄惁閮芥湁鏁?   */
  public static boolean isValidTypes(List<String> types) {
    return types.stream().allMatch(NetworkTypeUtil::isValidType);
  }

  /**
   * 鑾峰彇鏃犳晥鐨勭被鍨嬪垪琛?   *
   * @param types 缃戠粶绫诲瀷鍒楄〃
   * @return 鏃犳晥鐨勭被鍨嬪垪琛?   */
  public static List<String> getInvalidTypes(List<String> types) {
    return types.stream().filter(type -> !isValidType(type)).collect(Collectors.toList());
  }

  /**
   * 鏍煎紡鍖栫被鍨嬪瓧绗︿覆锛堝幓閲嶃€佹帓搴忥級
   *
   * @param typeStr 鍘熷绫诲瀷瀛楃涓?   * @return 鏍煎紡鍖栧悗鐨勭被鍨嬪瓧绗︿覆
   */
  public static String formatTypes(String typeStr) {
    List<String> types = parseTypes(typeStr);
    return types.stream().distinct().sorted().collect(Collectors.joining(","));
  }

  /**
   * 妫€鏌ユ槸鍚﹀寘鍚寚瀹氱被鍨?   *
   * @param typeStr 绫诲瀷瀛楃涓?   * @param targetType 鐩爣绫诲瀷
   * @return 鏄惁鍖呭惈
   */
  public static boolean containsType(String typeStr, String targetType) {
    List<String> types = parseTypes(typeStr);
    return types.contains(targetType);
  }

  /**
   * 鑾峰彇绫诲瀷鐨勪腑鏂囧悕绉?   *
   * @param type 绫诲瀷浠ｇ爜
   * @return 涓枃鍚嶇О
   */
  public static String getTypeName(String type) {
    return switch (type) {
      case "TCP_CLIENT" -> "TCP瀹㈡埛绔?;
      case "TCP_SERVER" -> "TCP鏈嶅姟绔?;
      case "MQTT_CLIENT" -> "MQTT瀹㈡埛绔?;
      case "MQTT_SERVER" -> "MQTT鏈嶅姟绔?;
      default -> type;
    };
  }

  /**
   * 鑾峰彇澶氫釜绫诲瀷鐨勪腑鏂囧悕绉?   *
   * @param types 绫诲瀷鍒楄〃
   * @return 涓枃鍚嶇О鍒楄〃
   */
  public static List<String> getTypeNames(List<String> types) {
    return types.stream().map(NetworkTypeUtil::getTypeName).collect(Collectors.toList());
  }
}

