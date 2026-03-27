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

package cn.universal.databridge.util;

import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * SQL鍊艰浆鎹㈠伐鍏风被
 * 鎻愪緵灏咼ava瀵硅薄杞崲涓篠QL瀹夊叏鏍煎紡鐨勯€氱敤鏂规硶
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@Slf4j
public class SqlValueConverter {

  /**
   * 灏嗗彉閲忓€艰浆鎹负SQL瀹夊叏鏍煎紡
   * 1. 瀛楃涓茬被鍨嬶細娣诲姞鍗曞紩鍙凤紝杞箟鍐呴儴鍗曞紩鍙?   * 2. 鏁板瓧/甯冨皵绫诲瀷锛氱洿鎺ヨ浆鎹负瀛楃涓?   * 3. null锛氳浆鎹负SQL鐨凬ULL鍏抽敭瀛?   * 4. 鏃ユ湡绫诲瀷锛氳浆鎹负SQL鏍囧噯鏍煎紡
   * 5. 鍏朵粬绫诲瀷锛氳浆涓篔SON瀛楃涓?   *
   * @param value 瑕佽浆鎹㈢殑鍊?   * @return SQL瀹夊叏鏍煎紡鐨勫瓧绗︿覆
   */
  public static String convertToSqlValue(Object value) {
    if (value == null) {
      return "NULL";
    }
    
    if (value instanceof String) {
      // 杞箟鍗曞紩鍙凤紙闃叉SQL娉ㄥ叆鍜岃娉曢敊璇級
      String strValue = (String) value;
      return "'" + strValue.replace("'", "''") + "'";
    } else if (value instanceof Number || value instanceof Boolean) {
      // 鏁板瓧鍜屽竷灏旂被鍨嬬洿鎺ヨ浆鎹?      return value.toString();
    } else if (value instanceof java.util.Date) {
      // 鏃ユ湡绫诲瀷杞崲涓篠QL鏍囧噯鏍煎紡锛堝甫鍗曞紩鍙凤級
      return "'" + new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(value) + "'";
    } else {
      // 鍏朵粬绫诲瀷锛氳浆涓篔SON瀛楃涓诧紙甯﹀崟寮曞彿锛?      String jsonValue = JSONUtil.toJsonStr(value);
      return "'" + jsonValue.replace("'", "''") + "'";
    }
  }

  /**
   * 鎵归噺杞崲澶氫釜鍊间负SQL瀹夊叏鏍煎紡
   *
   * @param values 瑕佽浆鎹㈢殑鍊兼暟缁?   * @return SQL瀹夊叏鏍煎紡鐨勫瓧绗︿覆鏁扮粍
   */
  public static String[] convertToSqlValues(Object... values) {
    if (values == null) {
      return new String[0];
    }
    
    String[] result = new String[values.length];
    for (int i = 0; i < values.length; i++) {
      result[i] = convertToSqlValue(values[i]);
    }
    return result;
  }

  /**
   * 灏嗗彉閲忓€艰浆鎹负SQL瀹夊叏鏍煎紡锛圝SON瀛楃涓蹭笓鐢級
   * 浣跨敤鍙屽紩鍙峰寘鍥碕SON瀛楃涓诧紝閬垮厤鍗曞紩鍙峰啿绐?   *
   * @param value 瑕佽浆鎹㈢殑鍊?   * @return SQL瀹夊叏鏍煎紡鐨勫瓧绗︿覆
   */
  public static String convertToSqlJsonValue(Object value) {
    if (value == null) {
      return "NULL";
    }
    
    if (value instanceof String) {
      // JSON瀛楃涓诧細浣跨敤鍙屽紩鍙峰寘鍥达紝杞箟鍐呴儴鍙屽紩鍙?      String strValue = (String) value;
      return "\"" + strValue.replace("\"", "\\\"") + "\"";
    } else if (value instanceof Number || value instanceof Boolean) {
      // 鏁板瓧鍜屽竷灏旂被鍨嬬洿鎺ヨ浆鎹?      return value.toString();
    } else if (value instanceof java.util.Date) {
      // 鏃ユ湡绫诲瀷杞崲涓篠QL鏍囧噯鏍煎紡锛堝甫鍙屽紩鍙凤級
      return "\"" + new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(value) + "\"";
    } else {
      // 鍏朵粬绫诲瀷锛氳浆涓篔SON瀛楃涓诧紙甯﹀弻寮曞彿锛?      String jsonValue = JSONUtil.toJsonStr(value);
      return "\"" + jsonValue.replace("\"", "\\\"") + "\"";
    }
  }

  /**
   * 妫€鏌ュ€兼槸鍚﹂渶瑕丼QL杞箟
   *
   * @param value 瑕佹鏌ョ殑鍊?   * @return 鏄惁闇€瑕佽浆涔?   */
  public static boolean needsEscaping(Object value) {
    if (value == null) {
      return false;
    }
    
    if (value instanceof String) {
      String strValue = (String) value;
      return strValue.contains("'") || strValue.contains("\\") || strValue.contains("\"");
    }
    
    return !(value instanceof Number || value instanceof Boolean);
  }
}

