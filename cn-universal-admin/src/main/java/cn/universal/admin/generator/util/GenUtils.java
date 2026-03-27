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

package cn.universal.admin.generator.util;

import cn.hutool.core.util.StrUtil;
import cn.universal.admin.generator.config.GenConfig;
import cn.universal.admin.generator.constant.GenConstants;
import cn.universal.admin.generator.domain.GenTable;
import cn.universal.admin.generator.domain.GenTableColumn;
import java.util.Arrays;
import org.apache.commons.lang3.RegExUtils;
import org.apache.commons.lang3.StringUtils;

/** 浠ｇ爜鐢熸垚鍣?宸ュ叿绫?@Author ruoyi */
public class GenUtils {

  /** 鍒濆鍖栬〃淇℃伅 */
  public static void initTable(GenTable genTable, String operName) {
    genTable.setClassName(convertClassName(genTable.getTableName()));
    genTable.setPackageName(GenConfig.getPackageName());
    genTable.setModuleName(getModuleName(GenConfig.getPackageName()));
    genTable.setBusinessName(getBusinessName(genTable.getTableName()));
    genTable.setFunctionName(replaceText(genTable.getTableComment()));
    genTable.setFunctionAuthor(GenConfig.getAuthor());
    genTable.setCreateBy(operName);
  }

  /** 鍒濆鍖栧垪灞炴€у瓧娈?*/
  public static void initColumnField(GenTableColumn column, GenTable table) {
    String dataType = getDbType(column.getColumnType());
    String columnName = column.getColumnName();
    column.setTableId(table.getTableId());
    column.setCreateBy(table.getCreateBy());
    // 璁剧疆java瀛楁鍚?    column.setJavaField(StrUtil.toCamelCase(columnName));
    // 璁剧疆榛樿绫诲瀷
    column.setJavaType(GenConstants.TYPE_STRING);

    if (arraysContains(GenConstants.COLUMNTYPE_STR, dataType)
        || arraysContains(GenConstants.COLUMNTYPE_TEXT, dataType)) {
      // 瀛楃涓查暱搴﹁秴杩?00璁剧疆涓烘枃鏈煙
      Integer columnLength = getColumnLength(column.getColumnType());
      String htmlType =
          columnLength >= 500 || arraysContains(GenConstants.COLUMNTYPE_TEXT, dataType)
              ? GenConstants.HTML_TEXTAREA
              : GenConstants.HTML_INPUT;
      column.setHtmlType(htmlType);
    } else if (arraysContains(GenConstants.COLUMNTYPE_TIME, dataType)) {
      column.setJavaType(GenConstants.TYPE_DATE);
      column.setHtmlType(GenConstants.HTML_DATETIME);
    } else if (arraysContains(GenConstants.COLUMNTYPE_NUMBER, dataType)) {
      column.setHtmlType(GenConstants.HTML_INPUT);

      // 濡傛灉鏄诞鐐瑰瀷 缁熶竴鐢˙igDecimal
      String[] str =
          StringUtils.split(StringUtils.substringBetween(column.getColumnType(), "(", ")"), ",");
      if (str != null && str.length == 2 && Integer.parseInt(str[1]) > 0) {
        column.setJavaType(GenConstants.TYPE_BIGDECIMAL);
      }
      // 濡傛灉鏄暣褰?      else if (str != null && str.length == 1 && Integer.parseInt(str[0]) <= 10) {
        column.setJavaType(GenConstants.TYPE_INTEGER);
      }
      // 闀挎暣褰?      else {
        column.setJavaType(GenConstants.TYPE_LONG);
      }
    }

    // 鎻掑叆瀛楁锛堥粯璁ゆ墍鏈夊瓧娈甸兘闇€瑕佹彃鍏ワ級
    column.setIsInsert(GenConstants.REQUIRE);

    // 缂栬緫瀛楁
    if (!arraysContains(GenConstants.COLUMNNAME_NOT_EDIT, columnName) && !column.isPk()) {
      column.setIsEdit(GenConstants.REQUIRE);
    }
    // 鍒楄〃瀛楁
    if (!arraysContains(GenConstants.COLUMNNAME_NOT_LIST, columnName) && !column.isPk()) {
      column.setIsList(GenConstants.REQUIRE);
    }
    // 鏌ヨ瀛楁
    if (!arraysContains(GenConstants.COLUMNNAME_NOT_QUERY, columnName) && !column.isPk()) {
      column.setIsQuery(GenConstants.REQUIRE);
    }

    // 鏌ヨ瀛楁绫诲瀷
    if (StringUtils.endsWithIgnoreCase(columnName, "name")) {
      column.setQueryType(GenConstants.QUERY_LIKE);
    }
    // 鐘舵€佸瓧娈佃缃崟閫夋
    if (StringUtils.endsWithIgnoreCase(columnName, "status")) {
      column.setHtmlType(GenConstants.HTML_RADIO);
    }
    // 绫诲瀷&鎬у埆瀛楁璁剧疆涓嬫媺妗?    else if (StringUtils.endsWithIgnoreCase(columnName, "type")
        || StringUtils.endsWithIgnoreCase(columnName, "sex")) {
      column.setHtmlType(GenConstants.HTML_SELECT);
    }
    // 鍥剧墖瀛楁璁剧疆鍥剧墖涓婁紶鎺т欢
    else if (StringUtils.endsWithIgnoreCase(columnName, "image")) {
      column.setHtmlType(GenConstants.HTML_IMAGE_UPLOAD);
    }
    // 鏂囦欢瀛楁璁剧疆鏂囦欢涓婁紶鎺т欢
    else if (StringUtils.endsWithIgnoreCase(columnName, "file")) {
      column.setHtmlType(GenConstants.HTML_FILE_UPLOAD);
    }
    // 鍐呭瀛楁璁剧疆瀵屾枃鏈帶浠?    else if (StringUtils.endsWithIgnoreCase(columnName, "content")) {
      column.setHtmlType(GenConstants.HTML_EDITOR);
    }
  }

  /**
   * 鏍￠獙鏁扮粍鏄惁鍖呭惈鎸囧畾鍊?   *
   * @param arr 鏁扮粍
   * @param targetValue 鍊?   * @return 鏄惁鍖呭惈
   */
  public static boolean arraysContains(String[] arr, String targetValue) {
    return Arrays.asList(arr).contains(targetValue);
  }

  /**
   * 鑾峰彇妯″潡鍚?   *
   * @param packageName 鍖呭悕
   * @return 妯″潡鍚?   */
  public static String getModuleName(String packageName) {
    int lastIndex = packageName.lastIndexOf(".");
    int nameLength = packageName.length();
    String moduleName = StringUtils.substring(packageName, lastIndex + 1, nameLength);
    return moduleName;
  }

  /**
   * 鑾峰彇涓氬姟鍚?   *
   * @param tableName 琛ㄥ悕
   * @return 涓氬姟鍚?   */
  public static String getBusinessName(String tableName) {
    int lastIndex = tableName.lastIndexOf("_");
    int nameLength = tableName.length();
    String businessName = StringUtils.substring(tableName, lastIndex + 1, nameLength);
    return businessName;
  }

  /**
   * 琛ㄥ悕杞崲鎴怞ava绫诲悕
   *
   * @param tableName 琛ㄥ悕绉?   * @return 绫诲悕
   */
  public static String convertClassName(String tableName) {
    boolean autoRemovePre = GenConfig.getAutoRemovePre();
    String tablePrefix = GenConfig.getTablePrefix();
    if (autoRemovePre && StringUtils.isNotEmpty(tablePrefix)) {
      String[] searchList = StringUtils.split(tablePrefix, ",");
      tableName = replaceFirst(tableName, searchList);
    }
    String name = StrUtil.toCamelCase(tableName);
    return name.substring(0, 1).toUpperCase() + name.substring(1);
  }

  /**
   * 鎵归噺鏇挎崲鍓嶇紑
   *
   * @param replacementm 鏇挎崲鍊?   * @param searchList 鏇挎崲鍒楄〃
   * @return
   */
  public static String replaceFirst(String replacementm, String[] searchList) {
    String text = replacementm;
    for (String searchString : searchList) {
      if (replacementm.startsWith(searchString)) {
        text = replacementm.replaceFirst(searchString, "");
        break;
      }
    }
    return text;
  }

  /**
   * 鍏抽敭瀛楁浛鎹?   *
   * @param text 闇€瑕佽鏇挎崲鐨勫悕瀛?   * @return 鏇挎崲鍚庣殑鍚嶅瓧
   */
  public static String replaceText(String text) {
    return RegExUtils.replaceAll(text, "(?:琛▅鑻ヤ緷)", "");
  }

  /**
   * 鑾峰彇鏁版嵁搴撶被鍨嬪瓧娈?   *
   * @param columnType 鍒楃被鍨?   * @return 鎴彇鍚庣殑鍒楃被鍨?   */
  public static String getDbType(String columnType) {
    if (StringUtils.indexOf(columnType, "(") > 0) {
      return StringUtils.substringBefore(columnType, "(");
    } else {
      return columnType;
    }
  }

  /**
   * 鑾峰彇瀛楁闀垮害
   *
   * @param columnType 鍒楃被鍨?   * @return 鎴彇鍚庣殑鍒楃被鍨?   */
  public static Integer getColumnLength(String columnType) {
    if (StringUtils.indexOf(columnType, "(") > 0) {
      String length = StringUtils.substringBetween(columnType, "(", ")");
      return Integer.valueOf(length);
    } else {
      return 0;
    }
  }
}

