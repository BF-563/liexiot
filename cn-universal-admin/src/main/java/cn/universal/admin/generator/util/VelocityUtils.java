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

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.admin.generator.constant.GenConstants;
import cn.universal.admin.generator.domain.GenTable;
import cn.universal.admin.generator.domain.GenTableColumn;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import org.apache.commons.lang3.StringUtils;
import org.apache.velocity.VelocityContext;

/** 妯℃澘澶勭悊宸ュ叿绫?@Author ruoyi */
public class VelocityUtils {

  /** 椤圭洰绌洪棿璺緞 */
  private static final String PROJECT_PATH = "main/java";

  /** mybatis绌洪棿璺緞 */
  private static final String MYBATIS_PATH = "main/resources/mapper";

  /** 榛樿涓婄骇鑿滃崟锛岀郴缁熷伐鍏?*/
  private static final String DEFAULT_PARENT_MENU_ID = "3";

  /**
   * 璁剧疆妯℃澘鍙橀噺淇℃伅
   *
   * @return 妯℃澘鍒楄〃
   */
  public static VelocityContext prepareContext(GenTable genTable) {
    String moduleName = genTable.getModuleName();
    String businessName = genTable.getBusinessName();
    String packageName = genTable.getPackageName();
    String tplCategory = genTable.getTplCategory();
    String functionName = genTable.getFunctionName();

    VelocityContext velocityContext = new VelocityContext();
    velocityContext.put("tplCategory", genTable.getTplCategory());
    velocityContext.put("tableName", genTable.getTableName());
    velocityContext.put(
        "functionName", StrUtil.isNotEmpty(functionName) ? functionName : "銆愯濉啓鍔熻兘鍚嶇О銆?);
    velocityContext.put("ClassName", genTable.getClassName());
    velocityContext.put("className", StringUtils.uncapitalize(genTable.getClassName()));
    velocityContext.put("moduleName", genTable.getModuleName());
    velocityContext.put("BusinessName", StringUtils.capitalize(genTable.getBusinessName()));
    velocityContext.put("businessName", genTable.getBusinessName());
    velocityContext.put("basePackage", getPackagePrefix(packageName));
    velocityContext.put("packageName", packageName);
    velocityContext.put("Author", genTable.getFunctionAuthor());
    velocityContext.put("datetime", DateUtil.formatDate(new Date()));
    velocityContext.put("pkColumn", genTable.getPkColumn());
    velocityContext.put("importList", getImportList(genTable));
    velocityContext.put("permissionPrefix", getPermissionPrefix(moduleName, businessName));
    velocityContext.put("columns", genTable.getColumns());
    velocityContext.put("table", genTable);
    velocityContext.put("dicts", getDicts(genTable));
    setMenuVelocityContext(velocityContext, genTable);
    if (GenConstants.TPL_TREE.equals(tplCategory)) {
      setTreeVelocityContext(velocityContext, genTable);
    }
    if (GenConstants.TPL_SUB.equals(tplCategory)) {
      setSubVelocityContext(velocityContext, genTable);
    }
    return velocityContext;
  }

  public static void setMenuVelocityContext(VelocityContext context, GenTable genTable) {
    String options = genTable.getOptions();
    JSONObject paramsObj = JSONUtil.parseObj(options);
    String parentMenuId = getParentMenuId(paramsObj);
    context.put("parentMenuId", parentMenuId);
  }

  public static void setTreeVelocityContext(VelocityContext context, GenTable genTable) {
    String options = genTable.getOptions();
    JSONObject paramsObj = JSONUtil.parseObj(options);
    String treeCode = getTreecode(paramsObj);
    String treeParentCode = getTreeParentCode(paramsObj);
    String treeName = getTreeName(paramsObj);

    context.put("treeCode", treeCode);
    context.put("treeParentCode", treeParentCode);
    context.put("treeName", treeName);
    context.put("expandColumn", getExpandColumn(genTable));
    if (paramsObj.containsKey(GenConstants.TREE_PARENT_CODE)) {
      context.put("tree_parent_code", paramsObj.getStr(GenConstants.TREE_PARENT_CODE));
    }
    if (paramsObj.containsKey(GenConstants.TREE_NAME)) {
      context.put("tree_name", paramsObj.getStr(GenConstants.TREE_NAME));
    }
  }

  public static void setSubVelocityContext(VelocityContext context, GenTable genTable) {
    GenTable subTable = genTable.getSubTable();
    String subTableName = genTable.getSubTableName();
    String subTableFkName = genTable.getSubTableFkName();
    String subClassName = genTable.getSubTable().getClassName();
    String subTableFkClassName = StrUtil.toCamelCase(subTableFkName);
    subTableFkClassName =
        subTableFkClassName.substring(0, 1).toUpperCase() + subTableFkClassName.substring(1);

    context.put("subTable", subTable);
    context.put("subTableName", subTableName);
    context.put("subTableFkName", subTableFkName);
    context.put("subTableFkClassName", subTableFkClassName);
    context.put("subTableFkclassName", StringUtils.uncapitalize(subTableFkClassName));
    context.put("subClassName", subClassName);
    context.put("subclassName", StringUtils.uncapitalize(subClassName));
    context.put("subImportList", getImportList(genTable.getSubTable()));
  }

  /**
   * 鑾峰彇妯℃澘淇℃伅
   *
   * @return 妯℃澘鍒楄〃
   */
  public static List<String> getTemplateList(String tplCategory) {
    List<String> templates = new ArrayList<String>();
    templates.add("vm/java/domain.java.vm");
    templates.add("vm/java/mapper.java.vm");
    templates.add("vm/java/service.java.vm");
    templates.add("vm/java/serviceImpl.java.vm");
    templates.add("vm/java/controller.java.vm");
    templates.add("vm/xml/mapper.xml.vm");
    templates.add("vm/sql/sql.vm");
    templates.add("vm/js/api.js.vm");
    if (GenConstants.TPL_CRUD.equals(tplCategory)) {
      templates.add("vm/vue/index.vue.vm");
    } else if (GenConstants.TPL_TREE.equals(tplCategory)) {
      templates.add("vm/vue/index-tree.vue.vm");
    } else if (GenConstants.TPL_SUB.equals(tplCategory)) {
      templates.add("vm/vue/index.vue.vm");
      templates.add("vm/java/sub-domain.java.vm");
    }
    return templates;
  }

  /** 鑾峰彇鏂囦欢鍚?*/
  public static String getFileName(String template, GenTable genTable) {
    // 鏂囦欢鍚嶇О
    String fileName = "";
    // 鍖呰矾寰?    String packageName = genTable.getPackageName();
    // 妯″潡鍚?    String moduleName = genTable.getModuleName();
    // 澶у啓绫诲悕
    String className = genTable.getClassName();
    // 涓氬姟鍚嶇О
    String businessName = genTable.getBusinessName();

    String javaPath = PROJECT_PATH + "/" + StrUtil.replace(packageName, ".", "/");
    String mybatisPath = MYBATIS_PATH + "/" + moduleName;
    String vuePath = "vue";

    if (template.contains("domain.java.vm")) {
      fileName = StrUtil.format("{}/domain/{}.java", javaPath, className);
    }
    if (template.contains("sub-domain.java.vm")
        && StrUtil.equals(GenConstants.TPL_SUB, genTable.getTplCategory())) {
      fileName =
          StrUtil.format("{}/domain/{}.java", javaPath, genTable.getSubTable().getClassName());
    } else if (template.contains("mapper.java.vm")) {
      fileName = StrUtil.format("{}/mapper/{}Mapper.java", javaPath, className);
    } else if (template.contains("third.java.vm")) {
      fileName = StrUtil.format("{}/third/I{}Service.java", javaPath, className);
    } else if (template.contains("serviceImpl.java.vm")) {
      fileName = StrUtil.format("{}/third/third/{}ServiceImpl.java", javaPath, className);
    } else if (template.contains("controller.java.vm")) {
      fileName = StrUtil.format("{}/controller/{}Controller.java", javaPath, className);
    } else if (template.contains("mapper.xml.vm")) {
      fileName = StrUtil.format("{}/{}Mapper.xml", mybatisPath, className);
    } else if (template.contains("sql.vm")) {
      fileName = businessName + "Menu.sql";
    } else if (template.contains("api.js.vm")) {
      fileName = StrUtil.format("{}/api/{}/{}.js", vuePath, moduleName, businessName);
    } else if (template.contains("index.vue.vm")) {
      fileName = StrUtil.format("{}/views/{}/{}/index.vue", vuePath, moduleName, businessName);
    } else if (template.contains("index-tree.vue.vm")) {
      fileName = StrUtil.format("{}/views/{}/{}/index.vue", vuePath, moduleName, businessName);
    }
    return fileName;
  }

  /**
   * 鑾峰彇鍖呭墠缂€
   *
   * @param packageName 鍖呭悕绉?   * @return 鍖呭墠缂€鍚嶇О
   */
  public static String getPackagePrefix(String packageName) {
    int lastIndex = packageName.lastIndexOf(".");
    String basePackage = StringUtils.substring(packageName, 0, lastIndex);
    return basePackage;
  }

  /**
   * 鏍规嵁鍒楃被鍨嬭幏鍙栧鍏ュ寘
   *
   * @param genTable 涓氬姟琛ㄥ璞?   * @return 杩斿洖闇€瑕佸鍏ョ殑鍖呭垪琛?   */
  public static HashSet<String> getImportList(GenTable genTable) {
    List<GenTableColumn> columns = genTable.getColumns();
    GenTable subGenTable = genTable.getSubTable();
    HashSet<String> importList = new HashSet<String>();
    if (Objects.nonNull(subGenTable)) {
      importList.add("java.util.List");
    }
    for (GenTableColumn column : columns) {
      if (!column.isSuperColumn() && GenConstants.TYPE_DATE.equals(column.getJavaType())) {
        importList.add("java.util.Date");
        importList.add("com.fasterxml.jackson.annotation.JsonFormat");
      } else if (!column.isSuperColumn()
          && GenConstants.TYPE_BIGDECIMAL.equals(column.getJavaType())) {
        importList.add("java.math.BigDecimal");
      }
    }
    return importList;
  }

  /**
   * 鏍规嵁鍒楃被鍨嬭幏鍙栧瓧鍏哥粍
   *
   * @param genTable 涓氬姟琛ㄥ璞?   * @return 杩斿洖瀛楀吀缁?   */
  public static String getDicts(GenTable genTable) {
    List<GenTableColumn> columns = genTable.getColumns();
    List<String> dicts = new ArrayList<String>();
    for (GenTableColumn column : columns) {
      if (!column.isSuperColumn()
          && StrUtil.isNotEmpty(column.getDictType())
          && StrUtil.equalsAny(
              column.getHtmlType(),
              new String[] {
                GenConstants.HTML_SELECT, GenConstants.HTML_RADIO, GenConstants.HTML_CHECKBOX
              })) {
        dicts.add("'" + column.getDictType() + "'");
      }
    }
    return StringUtils.join(dicts, ", ");
  }

  /**
   * 鑾峰彇鏉冮檺鍓嶇紑
   *
   * @param moduleName 妯″潡鍚嶇О
   * @param businessName 涓氬姟鍚嶇О
   * @return 杩斿洖鏉冮檺鍓嶇紑
   */
  public static String getPermissionPrefix(String moduleName, String businessName) {
    return StrUtil.format("{}:{}", moduleName, businessName);
  }

  /**
   * 鑾峰彇涓婄骇鑿滃崟ID瀛楁
   *
   * @param paramsObj 鐢熸垚鍏朵粬閫夐」
   * @return 涓婄骇鑿滃崟ID瀛楁
   */
  public static String getParentMenuId(JSONObject paramsObj) {
    if (Objects.nonNull(paramsObj)
        && paramsObj.containsKey(GenConstants.PARENT_MENU_ID)
        && StrUtil.isNotEmpty(paramsObj.getStr(GenConstants.PARENT_MENU_ID))) {
      return paramsObj.getStr(GenConstants.PARENT_MENU_ID);
    }
    return DEFAULT_PARENT_MENU_ID;
  }

  /**
   * 鑾峰彇鏍戠紪鐮?   *
   * @param paramsObj 鐢熸垚鍏朵粬閫夐」
   * @return 鏍戠紪鐮?   */
  public static String getTreecode(JSONObject paramsObj) {
    if (paramsObj.containsKey(GenConstants.TREE_CODE)) {
      return StrUtil.toCamelCase(paramsObj.getStr(GenConstants.TREE_CODE));
    }
    return StrUtil.EMPTY;
  }

  /**
   * 鑾峰彇鏍戠埗缂栫爜
   *
   * @param paramsObj 鐢熸垚鍏朵粬閫夐」
   * @return 鏍戠埗缂栫爜
   */
  public static String getTreeParentCode(JSONObject paramsObj) {
    if (paramsObj.containsKey(GenConstants.TREE_PARENT_CODE)) {
      return StrUtil.toCamelCase(paramsObj.getStr(GenConstants.TREE_PARENT_CODE));
    }
    return StrUtil.EMPTY;
  }

  /**
   * 鑾峰彇鏍戝悕绉?   *
   * @param paramsObj 鐢熸垚鍏朵粬閫夐」
   * @return 鏍戝悕绉?   */
  public static String getTreeName(JSONObject paramsObj) {
    if (paramsObj.containsKey(GenConstants.TREE_NAME)) {
      return StrUtil.toCamelCase(paramsObj.getStr(GenConstants.TREE_NAME));
    }
    return StrUtil.EMPTY;
  }

  /**
   * 鑾峰彇闇€瑕佸湪鍝竴鍒椾笂闈㈡樉绀哄睍寮€鎸夐挳
   *
   * @param genTable 涓氬姟琛ㄥ璞?   * @return 灞曞紑鎸夐挳鍒楀簭鍙?   */
  public static int getExpandColumn(GenTable genTable) {
    String options = genTable.getOptions();
    JSONObject paramsObj = JSONUtil.parseObj(options);
    String treeName = paramsObj.getStr(GenConstants.TREE_NAME);
    int num = 0;
    for (GenTableColumn column : genTable.getColumns()) {
      if (column.isList()) {
        num++;
        String columnName = column.getColumnName();
        if (columnName.equals(treeName)) {
          break;
        }
      }
    }
    return num;
  }
}

