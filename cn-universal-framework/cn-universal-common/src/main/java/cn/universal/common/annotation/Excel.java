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

package cn.universal.common.annotation;

import cn.universal.common.poi.ExcelHandlerAdapter;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.math.BigDecimal;

/** 鑷畾涔夊鍑篍xcel鏁版嵁娉ㄨВ @Author ruoyi */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Excel {

  /** 瀵煎嚭鏃跺湪excel涓帓搴?*/
  public int sort() default Integer.MAX_VALUE;

  /** 瀵煎嚭鍒癊xcel涓殑鍚嶅瓧. */
  public String name() default "";

  /** 鏃ユ湡鏍煎紡, 濡? yyyy-MM-dd */
  public String dateFormat() default "";

  /** 濡傛灉鏄瓧鍏哥被鍨嬶紝璇疯缃瓧鍏哥殑type鍊?(濡? sys_user_sex) */
  public String dictType() default "";

  /** 璇诲彇鍐呭杞〃杈惧紡 (濡? 0=鐢?1=濂?2=鏈煡) */
  public String readConverterExp() default "";

  /** 鍒嗛殧绗︼紝璇诲彇瀛楃涓茬粍鍐呭 */
  public String separator() default ",";

  /** BigDecimal 绮惧害 榛樿:-1(榛樿涓嶅紑鍚疊igDecimal鏍煎紡鍖? */
  public int scale() default -1;

  /** BigDecimal 鑸嶅叆瑙勫垯 榛樿:BigDecimal.ROUND_HALF_EVEN */
  public int roundingMode() default BigDecimal.ROUND_HALF_EVEN;

  /** 瀵煎嚭绫诲瀷锛?鏁板瓧 1瀛楃涓诧級 */
  public ColumnType cellType() default ColumnType.STRING;

  /** 瀵煎嚭鏃跺湪excel涓瘡涓垪鐨勯珮搴?鍗曚綅涓哄瓧绗?*/
  public double height() default 14;

  /** 瀵煎嚭鏃跺湪excel涓瘡涓垪鐨勫 鍗曚綅涓哄瓧绗?*/
  public double width() default 16;

  /** 鏂囧瓧鍚庣紑,濡? 90 鍙樻垚90% */
  public String suffix() default "";

  /** 褰撳€间负绌烘椂,瀛楁鐨勯粯璁ゅ€?*/
  public String defaultValue() default "";

  /** 鎻愮ず淇℃伅 */
  public String prompt() default "";

  /** 璁剧疆鍙兘閫夋嫨涓嶈兘杈撳叆鐨勫垪鍐呭. */
  public String[] combo() default {};

  /** 鏄惁瀵煎嚭鏁版嵁,搴斿闇€姹?鏈夋椂鎴戜滑闇€瑕佸鍑轰竴浠芥ā鏉?杩欐槸鏍囬闇€瑕佷絾鍐呭闇€瑕佺敤鎴锋墜宸ュ～鍐? */
  public boolean isExport() default true;

  /** 鍙︿竴涓被涓殑灞炴€у悕绉?鏀寔澶氱骇鑾峰彇,浠ュ皬鏁扮偣闅斿紑 */
  public String targetAttr() default "";

  /** 鏄惁鑷姩缁熻鏁版嵁,鍦ㄦ渶鍚庤拷鍔犱竴琛岀粺璁℃暟鎹€诲拰 */
  public boolean isStatistics() default false;

  /** 瀵煎嚭瀛楁瀵归綈鏂瑰紡锛?锛氶粯璁わ紱1锛氶潬宸︼紱2锛氬眳涓紱3锛氶潬鍙筹級 */
  public Align align() default Align.AUTO;

  /** 鑷畾涔夋暟鎹鐞嗗櫒 */
  public Class<?> handler() default ExcelHandlerAdapter.class;

  /** 鑷畾涔夋暟鎹鐞嗗櫒鍙傛暟 */
  public String[] args() default {};

  public enum Align {
    AUTO(0),
    LEFT(1),
    CENTER(2),
    RIGHT(3);
    private final int value;

    Align(int value) {
      this.value = value;
    }

    public int value() {
      return this.value;
    }
  }

  /** 瀛楁绫诲瀷锛?锛氬鍑哄鍏ワ紱1锛氫粎瀵煎嚭锛?锛氫粎瀵煎叆锛?*/
  Type type() default Type.ALL;

  public enum Type {
    ALL(0),
    EXPORT(1),
    IMPORT(2);
    private final int value;

    Type(int value) {
      this.value = value;
    }

    public int value() {
      return this.value;
    }
  }

  public enum ColumnType {
    NUMERIC(0),
    STRING(1),
    IMAGE(2);
    private final int value;

    ColumnType(int value) {
      this.value = value;
    }

    public int value() {
      return this.value;
    }
  }
}

