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

package cn.universal.admin.generator.domain;

import cn.universal.admin.generator.constant.GenConstants;
import cn.universal.common.domain.BaseEntity;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

/** 涓氬姟琛?gen_table @Author ruoyi */
@EqualsAndHashCode(callSuper = true)
@Data
public class GenTable extends BaseEntity {

  private static final long serialVersionUID = 1L;

  /** 缂栧彿 */
  private Long tableId;

  /** 琛ㄥ悕绉?*/
  @NotBlank(message = "琛ㄥ悕绉颁笉鑳戒负绌?)
  private String tableName;

  /** 琛ㄦ弿杩?*/
  @NotBlank(message = "琛ㄦ弿杩颁笉鑳戒负绌?)
  private String tableComment;

  /** 鍏宠仈鐖惰〃鐨勮〃鍚?*/
  private String subTableName;

  /** 鏈〃鍏宠仈鐖惰〃鐨勫閿悕 */
  private String subTableFkName;

  /** 瀹炰綋绫诲悕绉?棣栧瓧姣嶅ぇ鍐? */
  @NotBlank(message = "瀹炰綋绫诲悕绉颁笉鑳戒负绌?)
  private String className;

  /** 浣跨敤鐨勬ā鏉匡紙crud鍗曡〃鎿嶄綔 tree鏍戣〃鎿嶄綔 sub涓诲瓙琛ㄦ搷浣滐級 */
  private String tplCategory;

  /** 鐢熸垚鍖呰矾寰?*/
  @NotBlank(message = "鐢熸垚鍖呰矾寰勪笉鑳戒负绌?)
  private String packageName;

  /** 鐢熸垚妯″潡鍚?*/
  @NotBlank(message = "鐢熸垚妯″潡鍚嶄笉鑳戒负绌?)
  private String moduleName;

  /** 鐢熸垚涓氬姟鍚?*/
  @NotBlank(message = "鐢熸垚涓氬姟鍚嶄笉鑳戒负绌?)
  private String businessName;

  /** 鐢熸垚鍔熻兘鍚?*/
  @NotBlank(message = "鐢熸垚鍔熻兘鍚嶄笉鑳戒负绌?)
  private String functionName;

  /** 鐢熸垚浣滆€?*/
  @NotBlank(message = "浣滆€呬笉鑳戒负绌?)
  private String functionAuthor;

  /** 鐢熸垚浠ｇ爜鏂瑰紡锛?zip鍘嬬缉鍖?1鑷畾涔夎矾寰勶級 */
  private String genType;

  /** 鐢熸垚璺緞锛堜笉濉粯璁ら」鐩矾寰勶級 */
  private String genPath;

  /** 涓婚敭淇℃伅 */
  private GenTableColumn pkColumn;

  /** 瀛愯〃淇℃伅 */
  private GenTable subTable;

  /** 琛ㄥ垪淇℃伅 */
  @Valid private List<GenTableColumn> columns;

  /** 鍏跺畠鐢熸垚閫夐」 */
  private String options;

  /** 鏍戠紪鐮佸瓧娈?*/
  private String treeCode;

  /** 鏍戠埗缂栫爜瀛楁 */
  private String treeParentCode;

  /** 鏍戝悕绉板瓧娈?*/
  private String treeName;

  /** 涓婄骇鑿滃崟ID瀛楁 */
  private String parentMenuId;

  /** 涓婄骇鑿滃崟鍚嶇О瀛楁 */
  private String parentMenuName;

  public boolean isSub() {
    return isSub(this.tplCategory);
  }

  public static boolean isSub(String tplCategory) {
    return tplCategory != null && StringUtils.equals(GenConstants.TPL_SUB, tplCategory);
  }

  public boolean isTree() {
    return isTree(this.tplCategory);
  }

  public static boolean isTree(String tplCategory) {
    return tplCategory != null && StringUtils.equals(GenConstants.TPL_TREE, tplCategory);
  }

  public boolean isCrud() {
    return isCrud(this.tplCategory);
  }

  public static boolean isCrud(String tplCategory) {
    return tplCategory != null && StringUtils.equals(GenConstants.TPL_CRUD, tplCategory);
  }

  public boolean isSuperColumn(String javaField) {
    return isSuperColumn(this.tplCategory, javaField);
  }

  public static boolean isSuperColumn(String tplCategory, String javaField) {
    if (isTree(tplCategory)) {
      return StringUtils.equalsAnyIgnoreCase(
          javaField, ArrayUtils.addAll(GenConstants.TREE_ENTITY, GenConstants.BASE_ENTITY));
    }
    return StringUtils.equalsAnyIgnoreCase(javaField, GenConstants.BASE_ENTITY);
  }
}

