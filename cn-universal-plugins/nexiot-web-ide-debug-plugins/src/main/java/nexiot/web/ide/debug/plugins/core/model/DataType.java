package liexiot.web.ide.debug.plugins.core.model;

import static cn.universal.core.engine.reflection.JavaReflection.findInvoker;

import cn.universal.core.engine.reflection.JavaInvoker;
import liexiot.web.ide.debug.plugins.modules.servlet.RequestModule;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.text.ParseException;
import org.apache.commons.lang3.time.DateUtils;

/**
 * 鍙傛暟绫诲瀷鏋氫妇
 *
 * @author mxd
 */
public enum DataType {

  /** Object 绫诲瀷 */
  Object("object"),

  /** 鏁扮粍绫诲瀷 */
  Array("array"),

  /** 浠绘剰绫诲瀷 */
  Any("object"),

  /** Boolean绫诲瀷 */
  Boolean(
      false,
      findInvoker(Boolean.class, "valueOf", new Class<?>[] {String.class}),
      false,
      true,
      "boolean"),

  /** String 绫诲瀷 */
  String("string"),

  /** Integer 绫诲瀷 */
  Integer(true, findInvoker(BigDecimal.class, "intValue"), "number"),

  /** Double 绫诲瀷 */
  Double(true, findInvoker(BigDecimal.class, "doubleValue"), "number"),
  /** Long 绫诲瀷 */
  Long(true, findInvoker(BigDecimal.class, "longValue"), "number"),
  /** Float 绫诲瀷 */
  Float(true, findInvoker(BigDecimal.class, "floatValue"), "number"),
  /** Byte 绫诲瀷 */
  Byte(true, findInvoker(BigDecimal.class, "byteValue"), "number"),

  /** Short绫诲瀷 */
  Short(true, findInvoker(BigDecimal.class, "shortValue"), "number"),

  /** Date绫诲瀷 */
  Date(
      findInvoker(DataType.class, "parseDate", new Class<?>[] {String.class}),
      false,
      true,
      "string"),

  /** MultipartFile 绫诲瀷 */
  MultipartFile(
      findInvoker(RequestModule.class, "getFile", new Class<?>[] {String.class}),
      true,
      false,
      "file"),

  /** List<MultipartFile> 绫诲瀷 */
  MultipartFiles(
      findInvoker(RequestModule.class, "getFiles", new Class<?>[] {String.class}),
      true,
      false,
      "file");

  private boolean isNumber;

  private JavaInvoker<Method> invoker;

  private boolean needName;

  private boolean needValue;

  private String javascriptType;

  public static String[] DATE_PATTERNS;

  DataType(
      boolean isNumber,
      JavaInvoker<Method> invoker,
      boolean needName,
      boolean needValue,
      String javascriptType) {
    this.isNumber = isNumber;
    this.invoker = invoker;
    this.needName = needName;
    this.needValue = needValue;
    this.javascriptType = javascriptType;
  }

  DataType(
      JavaInvoker<Method> invoker, boolean needName, boolean needValue, String javascriptType) {
    this(false, invoker, needName, needValue, javascriptType);
  }

  DataType(boolean isNumber, JavaInvoker<Method> invoker, String javascriptType) {
    this(invoker, false, false, javascriptType);
    this.isNumber = isNumber;
  }

  DataType(String javascriptType) {
    this.javascriptType = javascriptType;
  }

  public boolean isNumber() {
    return isNumber;
  }

  public JavaInvoker<Method> getInvoker() {
    return invoker;
  }

  public boolean isNeedName() {
    return needName;
  }

  public boolean isNeedValue() {
    return needValue;
  }

  public String getJavascriptType() {
    return javascriptType;
  }

  public static java.util.Date parseDate(String value) throws ParseException {
    return DateUtils.parseDate(value, DATE_PATTERNS);
  }
}

