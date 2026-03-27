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

package cn.universal.admin.common.utils;

import cn.hutool.core.convert.Convert;
import cn.universal.common.annotation.Excel;
import cn.universal.common.annotation.Excel.ColumnType;
import cn.universal.common.annotation.Excel.Type;
import cn.universal.common.annotation.Excels;
import cn.universal.common.config.UnivUPloadConfig;
import cn.universal.common.exception.IoTException;
import cn.universal.common.poi.ExcelHandlerAdapter;
import cn.universal.common.utils.DateUtils;
import cn.universal.common.utils.FileTypeUtils;
import cn.universal.common.utils.FileUtils;
import cn.universal.common.utils.ReflectUtils;
import cn.universal.common.utils.StringUtils;
import cn.universal.persistence.query.AjaxResult;
import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.apache.poi.hssf.usermodel.HSSFClientAnchor;
import org.apache.poi.hssf.usermodel.HSSFPicture;
import org.apache.poi.hssf.usermodel.HSSFPictureData;
import org.apache.poi.hssf.usermodel.HSSFShape;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ooxml.POIXMLDocumentPart;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.PictureData;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.util.IOUtils;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFDataValidation;
import org.apache.poi.xssf.usermodel.XSSFDrawing;
import org.apache.poi.xssf.usermodel.XSSFPicture;
import org.apache.poi.xssf.usermodel.XSSFShape;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openxmlformats.schemas.drawingml.x2006.spreadsheetDrawing.CTMarker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Excel鐩稿叧澶勭悊宸ュ叿绫?*/
public class ExcelUtil<T> {

  private static final Logger log = LoggerFactory.getLogger(ExcelUtil.class);

  /** Excel sheet鏈€澶ц鏁帮紝榛樿65536 */
  public static final int sheetSize = 65536;

  /** 宸ヤ綔琛ㄥ悕绉?*/
  private String sheetName;

  /** 瀵煎嚭绫诲瀷锛圗XPORT:瀵煎嚭鏁版嵁锛汭MPORT锛氬鍏ユā鏉匡級 */
  private Type type;

  /** 宸ヤ綔钖勫璞?*/
  private Workbook wb;

  /** 宸ヤ綔琛ㄥ璞?*/
  private Sheet sheet;

  /** 鏍峰紡鍒楄〃 */
  private Map<String, CellStyle> styles;

  /** 瀵煎叆瀵煎嚭鏁版嵁鍒楄〃 */
  private List<T> list;

  /** 娉ㄨВ鍒楄〃 */
  private List<Object[]> fields;

  /** 褰撳墠琛屽彿 */
  private int rownum;

  /** 鏍囬 */
  private String title;

  /** 鏈€澶ч珮搴?*/
  private short maxHeight;

  /** 缁熻鍒楄〃 */
  private Map<Integer, Double> statistics = new HashMap<Integer, Double>();

  /** 鏁板瓧鏍煎紡 */
  private static final DecimalFormat DOUBLE_FORMAT = new DecimalFormat("######0.00");

  /** 瀹炰綋瀵硅薄 */
  public Class<T> clazz;

  public ExcelUtil(Class<T> clazz) {
    this.clazz = clazz;
  }

  public void init(List<T> list, String sheetName, String title, Type type) {
    if (list == null) {
      list = new ArrayList<T>();
    }
    this.list = list;
    this.sheetName = sheetName;
    this.type = type;
    this.title = title;
    createExcelField();
    createWorkbook();
    createTitle();
  }

  /** 鍒涘缓excel绗竴琛屾爣棰?*/
  public void createTitle() {
    if (StringUtils.isNotEmpty(title)) {
      Row titleRow = sheet.createRow(rownum == 0 ? rownum++ : 0);
      titleRow.setHeightInPoints(30);
      Cell titleCell = titleRow.createCell(0);
      titleCell.setCellStyle(styles.get("title"));
      titleCell.setCellValue(title);
      sheet.addMergedRegion(
          new CellRangeAddress(
              titleRow.getRowNum(),
              titleRow.getRowNum(),
              titleRow.getRowNum(),
              this.fields.size() - 1));
    }
  }

  /**
   * 瀵筫xcel琛ㄥ崟榛樿绗竴涓储寮曞悕杞崲鎴恖ist
   *
   * @param is 杈撳叆娴?   * @return 杞崲鍚庨泦鍚?   */
  public List<T> importExcel(InputStream is) throws Exception {
    return importExcel(is, 0);
  }

  /**
   * 瀵筫xcel琛ㄥ崟榛樿绗竴涓储寮曞悕杞崲鎴恖ist
   *
   * @param is 杈撳叆娴?   * @param titleNum 鏍囬鍗犵敤琛屾暟
   * @return 杞崲鍚庨泦鍚?   */
  public List<T> importExcel(InputStream is, int titleNum) throws Exception {
    return importExcel(StringUtils.EMPTY, is, titleNum);
  }

  /**
   * 瀵筫xcel琛ㄥ崟鎸囧畾琛ㄦ牸绱㈠紩鍚嶈浆鎹㈡垚list
   *
   * @param sheetName 琛ㄦ牸绱㈠紩鍚?   * @param titleNum 鏍囬鍗犵敤琛屾暟
   * @param is 杈撳叆娴?   * @return 杞崲鍚庨泦鍚?   */
  public List<T> importExcel(String sheetName, InputStream is, int titleNum) throws Exception {
    this.type = Type.IMPORT;
    this.wb = WorkbookFactory.create(is);
    List<T> list = new ArrayList<T>();
    // 濡傛灉鎸囧畾sheet鍚?鍒欏彇鎸囧畾sheet涓殑鍐呭 鍚﹀垯榛樿鎸囧悜绗?涓猻heet
    Sheet sheet = StringUtils.isNotEmpty(sheetName) ? wb.getSheet(sheetName) : wb.getSheetAt(0);
    if (sheet == null) {
      throw new IOException("鏂囦欢sheet涓嶅瓨鍦?);
    }
    boolean isXSSFWorkbook = !(wb instanceof HSSFWorkbook);
    Map<String, PictureData> pictures;
    if (isXSSFWorkbook) {
      pictures = getSheetPictures07((XSSFSheet) sheet, (XSSFWorkbook) wb);
    } else {
      pictures = getSheetPictures03((HSSFSheet) sheet, (HSSFWorkbook) wb);
    }
    // 鑾峰彇鏈€鍚庝竴涓潪绌鸿鐨勮涓嬫爣锛屾瘮濡傛€昏鏁颁负n锛屽垯杩斿洖鐨勪负n-1
    int rows = sheet.getLastRowNum();

    if (rows > 0) {
      // 瀹氫箟涓€涓猰ap鐢ㄤ簬瀛樻斁excel鍒楃殑搴忓彿鍜宖ield.value鍒楀彿璺?key鍒楀悕
      Map<String, Integer> cellMap = new HashMap<String, Integer>();
      // 鑾峰彇琛ㄥご
      Row heard = sheet.getRow(titleNum);

      // otherParams澶勭悊
      Row firstRow = sheet.getRow(0);
      Map<Integer, String> keyMap = new HashMap<>();

      if (firstRow != null) {
        for (int i = 0; i < firstRow.getPhysicalNumberOfCells(); i++) {
          if (firstRow.getCell(i) != null) {
            String cellValue = firstRow.getCell(i).getStringCellValue();
            if (cellValue.contains(".")) {
              keyMap.put(i, cellValue);
            }
          }
        }
      }

      for (int i = 0; i < heard.getPhysicalNumberOfCells(); i++) {
        Cell cell = heard.getCell(i);
        if (StringUtils.isNotNull(cell)) {
          String value = this.getCellValue(heard, i).toString();
          cellMap.put(value, i);
        } else {
          cellMap.put(null, i);
        }
      }
      // 鏈夋暟鎹椂鎵嶅鐞?寰楀埌绫荤殑鎵€鏈塮ield.
      List<Object[]> fields = this.getFields();
      Map<Integer, Object[]> fieldsMap = new HashMap<Integer, Object[]>();
      // Map<String,Object> otherParams = new HashMap<>();
      for (Object[] objects : fields) {

        // 鍦╢ieldMap涓紝key鏄鍑犲垪锛寁alue鏄疧bject锛屽叾涓璒bject[0]鏄疄浣撶被鐨勫睘鎬у瓧娈碉紝Object[1]鏄疈Excel娉ㄨВ鐨刵ame灞炴€?        Excel attr = (Excel) objects[1];
        // 绗琧olumn鍒?        Integer column = cellMap.get(attr.name());
        if (column != null) {
          fieldsMap.put(column, objects);
        }
      }
      for (int i = titleNum + 1; i <= rows; i++) {
        // 浠庣2琛屽紑濮嬪彇鏁版嵁,榛樿绗竴琛屾槸琛ㄥご.
        Row row = sheet.getRow(i);
        // 鍒ゆ柇褰撳墠琛屾槸鍚︽槸绌鸿
        if (isRowEmpty(row)) {
          continue;
        }
        T entity = null;
        for (Map.Entry<Integer, Object[]> entry : fieldsMap.entrySet()) {
          // 琛ㄦ牸涓row琛岀entry.getKey()鍒楀～鍏ョ殑鏁版嵁,鏍规嵁琛屽垪鑾峰彇鍗曞厓鏍煎€?          Object val = this.getCellValue(row, entry.getKey());

          // 濡傛灉涓嶅瓨鍦ㄥ疄渚嬪垯鏂板缓.
          entity = (entity == null ? clazz.newInstance() : entity);
          // 浠巑ap涓緱鍒板搴斿垪鐨刦ield.  [0] -> 瀹炰綋绫诲瓧娈碉紝[1] -> @Excel娉ㄨВ
          Field field = (Field) entry.getValue()[0];
          Excel attr = (Excel) entry.getValue()[1];
          // 鍙栧緱绫诲瀷,骞舵牴鎹璞＄被鍨嬭缃€?   瀹炰綋绫诲瓧娈电殑绫诲瀷 锛圫tring銆両nteger銆丅oolean锛?          Class<?> fieldType = field.getType();
          // 灏嗚〃鏍间腑鐨勬暟鎹浆鎹㈡垚瀵硅薄涓睘鎬х殑绫诲瀷
          if (String.class == fieldType) {
            // 濡傛灉瀛楁鏄疭tring绫诲瀷锛屽垯鎶婅〃鏍间腑鏁版嵁杞崲鎴怱tring绫诲瀷
            String s = Convert.toStr(val);
            if (StringUtils.endsWith(s, ".0")) {
              val = StringUtils.substringBefore(s, ".0");
            } else {
              // 鑾峰彇@Excel娉ㄨВ鐨刣ateFormat灞炴€?              String dateFormat = field.getAnnotation(Excel.class).dateFormat();
              if (StringUtils.isNotEmpty(dateFormat)) {
                val = DateUtils.parseDateToStr(dateFormat, (Date) val);
              } else {
                val = Convert.toStr(val);
              }
            }
            // 瀹炰綋绫诲瓧娈电殑绫诲瀷鏄疘nteger锛屽皢琛ㄦ牸鏁版嵁杞崲鎴恑nt
          } else if ((Integer.TYPE == fieldType || Integer.class == fieldType)
              && StringUtils.isNumeric(Convert.toStr(val))) {
            val = Convert.toInt(val);
            // 瀹炰綋绫诲瓧娈电殑绫诲瀷鏄疞ong锛屽皢琛ㄦ牸鏁版嵁杞崲鎴怢ong
          } else if (Long.TYPE == fieldType || Long.class == fieldType) {
            val = Convert.toLong(val);
          } else if (Double.TYPE == fieldType || Double.class == fieldType) {
            val = Convert.toDouble(val);
          } else if (Float.TYPE == fieldType || Float.class == fieldType) {
            val = Convert.toFloat(val);
          } else if (BigDecimal.class == fieldType) {
            val = Convert.toBigDecimal(val);
          } else if (Date.class == fieldType) {
            if (val instanceof String) {
              val = DateUtils.parseDate(val);
            } else if (val instanceof Double) {
              val = DateUtil.getJavaDate((Double) val);
            }
          } else if (Boolean.TYPE == fieldType || Boolean.class == fieldType) {
            val = Convert.toBool(val, false);
          }
          if (StringUtils.isNotNull(fieldType)) {
            // propertyName -> deviceId
            String propertyName = field.getName();
            //            attr.targetAttr():鍙︿竴涓被涓殑灞炴€у悕绉?鏀寔澶氱骇鑾峰彇,浠ュ皬鏁扮偣闅斿紑
            if (StringUtils.isNotEmpty(attr.targetAttr())) {
              propertyName = field.getName() + "." + attr.targetAttr();
            } else if (StringUtils.isNotEmpty(attr.readConverterExp())) {
              val = reverseByExp(Convert.toStr(val), attr.readConverterExp(), attr.separator());
            } else if (StringUtils.isNotEmpty(attr.dictType())) {
              val = reverseDictByExp(Convert.toStr(val), attr.dictType(), attr.separator());
            } else if (!attr.handler().equals(ExcelHandlerAdapter.class)) {
              val = dataFormatHandlerAdapter(val, attr);
            } else if (ColumnType.IMAGE == attr.cellType() && StringUtils.isNotEmpty(pictures)) {
              PictureData image = pictures.get(row.getRowNum() + "_" + entry.getKey());
              if (image == null) {
                val = "";
              } else {
                byte[] data = image.getData();
                val = FileUtils.writeImportBytes(data);
              }
            }
            // entity,瀵硅薄瀹炰綋銆俻ropertyName:瀛楁鍚嶏紝val锛氬€?            ReflectUtils.invokeSetter(entity, propertyName, val);
          }
        }
        // otherParams澶勭悊
        Map<String, Object> otherParamsValue = new HashMap<>();
        String propertyName = null;
        for (Map.Entry<Integer, String> entry : keyMap.entrySet()) {

          String[] value = entry.getValue().split("\\.");
          if (propertyName == null) {
            propertyName = value[0];
          }
          Object val = this.getCellValue(row, entry.getKey());
          otherParamsValue.put(value[1], (String) val);
        }
        ReflectUtils.invokeSetter(entity, propertyName, otherParamsValue);
        // 楠岃瘉
        list.add(entity);
      }
    }
    return list;
  }

  /**
   * 瀵筶ist鏁版嵁婧愬皢鍏堕噷闈㈢殑鏁版嵁瀵煎叆鍒癳xcel琛ㄥ崟
   *
   * @param list 瀵煎嚭鏁版嵁闆嗗悎
   * @param sheetName 宸ヤ綔琛ㄧ殑鍚嶇О
   * @return 缁撴灉
   */
  public AjaxResult exportExcel(List<T> list, String sheetName) {
    return exportExcel(list, sheetName, StringUtils.EMPTY);
  }

  /**
   * 瀵筶ist鏁版嵁婧愬皢鍏堕噷闈㈢殑鏁版嵁瀵煎叆鍒癳xcel琛ㄥ崟
   *
   * @param list 瀵煎嚭鏁版嵁闆嗗悎
   * @param sheetName 宸ヤ綔琛ㄧ殑鍚嶇О
   * @param title 鏍囬
   * @return 缁撴灉
   */
  public AjaxResult exportExcel(List<T> list, String sheetName, String title) {
    this.init(list, sheetName, title, Type.EXPORT);
    return exportExcel();
  }

  /**
   * 瀵筶ist鏁版嵁婧愬皢鍏堕噷闈㈢殑鏁版嵁瀵煎叆鍒癳xcel琛ㄥ崟
   *
   * @param response 杩斿洖鏁版嵁
   * @param list 瀵煎嚭鏁版嵁闆嗗悎
   * @param sheetName 宸ヤ綔琛ㄧ殑鍚嶇О
   * @return 缁撴灉
   * @throws IOException
   */
  public void exportExcel(HttpServletResponse response, List<T> list, String sheetName) {
    exportExcel(response, list, sheetName, StringUtils.EMPTY);
  }

  /**
   * 瀵筶ist鏁版嵁婧愬皢鍏堕噷闈㈢殑鏁版嵁瀵煎叆鍒癳xcel琛ㄥ崟
   *
   * @param response 杩斿洖鏁版嵁
   * @param list 瀵煎嚭鏁版嵁闆嗗悎
   * @param sheetName 宸ヤ綔琛ㄧ殑鍚嶇О
   * @param title 鏍囬
   * @return 缁撴灉
   * @throws IOException
   */
  public void exportExcel(
      HttpServletResponse response, List<T> list, String sheetName, String title) {
    response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    response.setCharacterEncoding("utf-8");
    this.init(list, sheetName, title, Type.EXPORT);
    exportExcel(response);
  }

  /**
   * 瀵筶ist鏁版嵁婧愬皢鍏堕噷闈㈢殑鏁版嵁瀵煎叆鍒癳xcel琛ㄥ崟
   *
   * @param sheetName 宸ヤ綔琛ㄧ殑鍚嶇О
   * @return 缁撴灉
   */
  public AjaxResult importTemplateExcel(String sheetName) {
    return importTemplateExcel(sheetName, StringUtils.EMPTY);
  }

  /**
   * 瀵筶ist鏁版嵁婧愬皢鍏堕噷闈㈢殑鏁版嵁瀵煎叆鍒癳xcel琛ㄥ崟
   *
   * @param sheetName 宸ヤ綔琛ㄧ殑鍚嶇О
   * @param title 鏍囬
   * @return 缁撴灉
   */
  public AjaxResult importTemplateExcel(String sheetName, String title) {
    this.init(null, sheetName, title, Type.IMPORT);
    return exportExcel();
  }

  /**
   * 瀵筶ist鏁版嵁婧愬皢鍏堕噷闈㈢殑鏁版嵁瀵煎叆鍒癳xcel琛ㄥ崟
   *
   * @param sheetName 宸ヤ綔琛ㄧ殑鍚嶇О
   * @return 缁撴灉
   */
  public void importTemplateExcel(HttpServletResponse response, String sheetName) {
    importTemplateExcel(response, sheetName, StringUtils.EMPTY);
  }

  /**
   * 瀵筶ist鏁版嵁婧愬皢鍏堕噷闈㈢殑鏁版嵁瀵煎叆鍒癳xcel琛ㄥ崟
   *
   * @param sheetName 宸ヤ綔琛ㄧ殑鍚嶇О
   * @param title 鏍囬
   * @return 缁撴灉
   */
  public void importTemplateExcel(HttpServletResponse response, String sheetName, String title) {
    response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    response.setCharacterEncoding("utf-8");
    this.init(null, sheetName, title, Type.IMPORT);
    exportExcel(response);
  }

  /**
   * 瀵筶ist鏁版嵁婧愬皢鍏堕噷闈㈢殑鏁版嵁瀵煎叆鍒癳xcel琛ㄥ崟
   *
   * @return 缁撴灉
   */
  public void exportExcel(HttpServletResponse response) {
    try {
      writeSheet();
      wb.write(response.getOutputStream());
    } catch (Exception e) {
      log.error("瀵煎嚭Excel寮傚父", e);

    } finally {
      IOUtils.closeQuietly(wb);
    }
  }

  /**
   * 瀵筶ist鏁版嵁婧愬皢鍏堕噷闈㈢殑鏁版嵁瀵煎叆鍒癳xcel琛ㄥ崟
   *
   * @return 缁撴灉
   */
  public AjaxResult exportExcel() {
    OutputStream out = null;
    try {
      writeSheet();
      String filename = encodingFilename(sheetName);
      out = new FileOutputStream(getAbsoluteFile(filename));
      wb.write(out);
      return AjaxResult.success(filename);
    } catch (Exception e) {
      log.error("瀵煎嚭Excel寮傚父", e);
      throw new IoTException("瀵煎嚭Excel澶辫触锛岃鑱旂郴缃戠珯绠＄悊鍛橈紒");
    } finally {
      IOUtils.closeQuietly(wb);
      IOUtils.closeQuietly(out);
    }
  }

  /** 鍒涘缓鍐欏叆鏁版嵁鍒癝heet */
  public void writeSheet() {
    // 鍙栧嚭涓€鍏辨湁澶氬皯涓猻heet.
    int sheetNo = Math.max(1, (int) Math.ceil(list.size() * 1.0 / sheetSize));
    for (int index = 0; index < sheetNo; index++) {
      createSheet(sheetNo, index);

      // 浜х敓涓€琛?      Row row = sheet.createRow(rownum);
      int column = 0;
      // 鍐欏叆鍚勪釜瀛楁鐨勫垪澶村悕绉?      for (Object[] os : fields) {
        Excel excel = (Excel) os[1];
        this.createCell(excel, row, column++);
      }
      if (Type.EXPORT.equals(type)) {
        fillExcelData(index, row);
        addStatisticsRow();
      }
    }
  }

  /**
   * 濉厖excel鏁版嵁
   *
   * @param index 搴忓彿
   * @param row 鍗曞厓鏍艰
   */
  public void fillExcelData(int index, Row row) {
    int startNo = index * sheetSize;
    int endNo = Math.min(startNo + sheetSize, list.size());
    for (int i = startNo; i < endNo; i++) {
      row = sheet.createRow(i + 1 + rownum - startNo);
      // 寰楀埌瀵煎嚭瀵硅薄.
      T vo = (T) list.get(i);
      int column = 0;
      for (Object[] os : fields) {
        Field field = (Field) os[0];
        Excel excel = (Excel) os[1];
        this.addCell(excel, row, vo, field, column++);
      }
    }
  }

  /**
   * 鍒涘缓琛ㄦ牸鏍峰紡
   *
   * @param wb 宸ヤ綔钖勫璞?   * @return 鏍峰紡鍒楄〃
   */
  private Map<String, CellStyle> createStyles(Workbook wb) {
    // 鍐欏叆鍚勬潯璁板綍,姣忔潯璁板綍瀵瑰簲excel琛ㄤ腑鐨勪竴琛?    Map<String, CellStyle> styles = new HashMap<String, CellStyle>();
    CellStyle style = wb.createCellStyle();
    style.setAlignment(HorizontalAlignment.CENTER);
    style.setVerticalAlignment(VerticalAlignment.CENTER);
    Font titleFont = wb.createFont();
    titleFont.setFontName("Arial");
    titleFont.setFontHeightInPoints((short) 16);
    titleFont.setBold(true);
    style.setFont(titleFont);
    styles.put("title", style);

    style = wb.createCellStyle();
    style.setAlignment(HorizontalAlignment.CENTER);
    style.setVerticalAlignment(VerticalAlignment.CENTER);
    style.setBorderRight(BorderStyle.THIN);
    style.setRightBorderColor(IndexedColors.GREY_50_PERCENT.getIndex());
    style.setBorderLeft(BorderStyle.THIN);
    style.setLeftBorderColor(IndexedColors.GREY_50_PERCENT.getIndex());
    style.setBorderTop(BorderStyle.THIN);
    style.setTopBorderColor(IndexedColors.GREY_50_PERCENT.getIndex());
    style.setBorderBottom(BorderStyle.THIN);
    style.setBottomBorderColor(IndexedColors.GREY_50_PERCENT.getIndex());
    Font dataFont = wb.createFont();
    dataFont.setFontName("Arial");
    dataFont.setFontHeightInPoints((short) 10);
    style.setFont(dataFont);
    styles.put("data", style);

    style = wb.createCellStyle();
    style.cloneStyleFrom(styles.get("data"));
    style.setAlignment(HorizontalAlignment.CENTER);
    style.setVerticalAlignment(VerticalAlignment.CENTER);
    style.setFillForegroundColor(IndexedColors.GREY_50_PERCENT.getIndex());
    style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    Font headerFont = wb.createFont();
    headerFont.setFontName("Arial");
    headerFont.setFontHeightInPoints((short) 10);
    headerFont.setBold(true);
    headerFont.setColor(IndexedColors.WHITE.getIndex());
    style.setFont(headerFont);
    styles.put("header", style);

    style = wb.createCellStyle();
    style.setAlignment(HorizontalAlignment.CENTER);
    style.setVerticalAlignment(VerticalAlignment.CENTER);
    Font totalFont = wb.createFont();
    totalFont.setFontName("Arial");
    totalFont.setFontHeightInPoints((short) 10);
    style.setFont(totalFont);
    styles.put("total", style);

    style = wb.createCellStyle();
    style.cloneStyleFrom(styles.get("data"));
    style.setAlignment(HorizontalAlignment.LEFT);
    styles.put("data1", style);

    style = wb.createCellStyle();
    style.cloneStyleFrom(styles.get("data"));
    style.setAlignment(HorizontalAlignment.CENTER);
    styles.put("data2", style);

    style = wb.createCellStyle();
    style.cloneStyleFrom(styles.get("data"));
    style.setAlignment(HorizontalAlignment.RIGHT);
    styles.put("data3", style);

    return styles;
  }

  /** 鍒涘缓鍗曞厓鏍?*/
  public Cell createCell(Excel attr, Row row, int column) {
    // 鍒涘缓鍒?    Cell cell = row.createCell(column);
    // 鍐欏叆鍒椾俊鎭?    cell.setCellValue(attr.name());
    setDataValidation(attr, row, column);
    cell.setCellStyle(styles.get("header"));
    return cell;
  }

  /**
   * 璁剧疆鍗曞厓鏍间俊鎭?   *
   * @param value 鍗曞厓鏍煎€?   * @param attr 娉ㄨВ鐩稿叧
   * @param cell 鍗曞厓鏍间俊鎭?   */
  public void setCellVo(Object value, Excel attr, Cell cell) {
    if (ColumnType.STRING == attr.cellType()) {
      cell.setCellValue(StringUtils.isNull(value) ? attr.defaultValue() : value + attr.suffix());
    } else if (ColumnType.NUMERIC == attr.cellType()) {
      if (StringUtils.isNotNull(value)) {
        cell.setCellValue(
            StringUtils.contains(Convert.toStr(value), ".")
                ? Convert.toDouble(value)
                : Convert.toInt(value));
      }
    } else if (ColumnType.IMAGE == attr.cellType()) {
      ClientAnchor anchor =
          new XSSFClientAnchor(
              0,
              0,
              0,
              0,
              (short) cell.getColumnIndex(),
              cell.getRow().getRowNum(),
              (short) (cell.getColumnIndex() + 1),
              cell.getRow().getRowNum() + 1);
      String imagePath = Convert.toStr(value);
      if (StringUtils.isNotEmpty(imagePath)) {
        byte[] data = ImageUtils.getImage(imagePath);
        getDrawingPatriarch(cell.getSheet())
            .createPicture(
                anchor, cell.getSheet().getWorkbook().addPicture(data, getImageType(data)));
      }
    }
  }

  /** 鑾峰彇鐢诲竷 */
  public static Drawing<?> getDrawingPatriarch(Sheet sheet) {
    if (sheet.getDrawingPatriarch() == null) {
      sheet.createDrawingPatriarch();
    }
    return sheet.getDrawingPatriarch();
  }

  /** 鑾峰彇鍥剧墖绫诲瀷,璁剧疆鍥剧墖鎻掑叆绫诲瀷 */
  public int getImageType(byte[] value) {
    String type = FileTypeUtils.getFileExtendName(value);
    if ("JPG".equalsIgnoreCase(type)) {
      return Workbook.PICTURE_TYPE_JPEG;
    } else if ("PNG".equalsIgnoreCase(type)) {
      return Workbook.PICTURE_TYPE_PNG;
    }
    return Workbook.PICTURE_TYPE_JPEG;
  }

  /** 鍒涘缓琛ㄦ牸鏍峰紡 */
  public void setDataValidation(Excel attr, Row row, int column) {
    if (attr.name().indexOf("娉細") >= 0) {
      sheet.setColumnWidth(column, 6000);
    } else {
      // 璁剧疆鍒楀
      sheet.setColumnWidth(column, (int) ((attr.width() + 0.72) * 256));
    }
    // 濡傛灉璁剧疆浜嗘彁绀轰俊鎭垯榧犳爣鏀句笂鍘绘彁绀?
    if (StringUtils.isNotEmpty(attr.prompt())) {
      // 杩欓噷榛樿璁句簡2-101鍒楁彁绀?
      setXSSFPrompt(sheet, "", attr.prompt(), 1, 100, column, column);
    }
    // 濡傛灉璁剧疆浜哻ombo灞炴€у垯鏈垪鍙兘閫夋嫨涓嶈兘杈撳叆
    if (attr.combo().length > 0) {
      // 杩欓噷榛樿璁句簡2-101鍒楀彧鑳介€夋嫨涓嶈兘杈撳叆.
      setXSSFValidation(sheet, attr.combo(), 1, 100, column, column);
    }
  }

  /** 娣诲姞鍗曞厓鏍?*/
  public Cell addCell(Excel attr, Row row, T vo, Field field, int column) {
    Cell cell = null;
    try {
      // 璁剧疆琛岄珮
      row.setHeight(maxHeight);
      // 鏍规嵁Excel涓缃儏鍐靛喅瀹氭槸鍚﹀鍑?鏈変簺鎯呭喌闇€瑕佷繚鎸佷负绌?甯屾湜鐢ㄦ埛濉啓杩欎竴鍒?
      if (attr.isExport()) {
        // 鍒涘缓cell
        cell = row.createCell(column);
        int align = attr.align().value();
        cell.setCellStyle(styles.get("data" + (align >= 1 && align <= 3 ? align : "")));

        // 鐢ㄤ簬璇诲彇瀵硅薄涓殑灞炴€?        Object value = getTargetValue(vo, field, attr);
        String dateFormat = attr.dateFormat();
        String readConverterExp = attr.readConverterExp();
        String separator = attr.separator();
        String dictType = attr.dictType();
        if (StringUtils.isNotEmpty(dateFormat) && StringUtils.isNotNull(value)) {
          cell.setCellValue(DateUtils.parseDateToStr(dateFormat, (Date) value));
        } else if (StringUtils.isNotEmpty(readConverterExp) && StringUtils.isNotNull(value)) {
          cell.setCellValue(convertByExp(Convert.toStr(value), readConverterExp, separator));
        } else if (StringUtils.isNotEmpty(dictType) && StringUtils.isNotNull(value)) {
          cell.setCellValue(convertDictByExp(Convert.toStr(value), dictType, separator));
        } else if (value instanceof BigDecimal && -1 != attr.scale()) {
          cell.setCellValue(
              (((BigDecimal) value).setScale(attr.scale(), attr.roundingMode())).toString());
        } else if (!attr.handler().equals(ExcelHandlerAdapter.class)) {
          cell.setCellValue(dataFormatHandlerAdapter(value, attr));
        } else {
          // 璁剧疆鍒楃被鍨?          setCellVo(value, attr, cell);
        }
        addStatisticsData(column, Convert.toStr(value), attr);
      }
    } catch (Exception e) {
      log.error("瀵煎嚭Excel澶辫触", e);
    }
    return cell;
  }

  /**
   * 璁剧疆 POI XSSFSheet 鍗曞厓鏍兼彁绀?   *
   * @param sheet 琛ㄥ崟
   * @param promptTitle 鎻愮ず鏍囬
   * @param promptContent 鎻愮ず鍐呭
   * @param firstRow 寮€濮嬭
   * @param endRow 缁撴潫琛?   * @param firstCol 寮€濮嬪垪
   * @param endCol 缁撴潫鍒?   */
  public void setXSSFPrompt(
      Sheet sheet,
      String promptTitle,
      String promptContent,
      int firstRow,
      int endRow,
      int firstCol,
      int endCol) {
    DataValidationHelper helper = sheet.getDataValidationHelper();
    DataValidationConstraint constraint = helper.createCustomConstraint("DD1");
    CellRangeAddressList regions = new CellRangeAddressList(firstRow, endRow, firstCol, endCol);
    DataValidation dataValidation = helper.createValidation(constraint, regions);
    dataValidation.createPromptBox(promptTitle, promptContent);
    dataValidation.setShowPromptBox(true);
    sheet.addValidationData(dataValidation);
  }

  /**
   * 璁剧疆鏌愪簺鍒楃殑鍊煎彧鑳借緭鍏ラ鍒剁殑鏁版嵁,鏄剧ず涓嬫媺妗?
   *
   * @param sheet 瑕佽缃殑sheet.
   * @param textlist 涓嬫媺妗嗘樉绀虹殑鍐呭
   * @param firstRow 寮€濮嬭
   * @param endRow 缁撴潫琛?   * @param firstCol 寮€濮嬪垪
   * @param endCol 缁撴潫鍒?   * @return 璁剧疆濂界殑sheet.
   */
  public void setXSSFValidation(
      Sheet sheet, String[] textlist, int firstRow, int endRow, int firstCol, int endCol) {
    DataValidationHelper helper = sheet.getDataValidationHelper();
    // 鍔犺浇涓嬫媺鍒楄〃鍐呭
    DataValidationConstraint constraint = helper.createExplicitListConstraint(textlist);
    // 璁剧疆鏁版嵁鏈夋晥鎬у姞杞藉湪鍝釜鍗曞厓鏍间笂,鍥涗釜鍙傛暟鍒嗗埆鏄細璧峰琛屻€佺粓姝㈣銆佽捣濮嬪垪銆佺粓姝㈠垪
    CellRangeAddressList regions = new CellRangeAddressList(firstRow, endRow, firstCol, endCol);
    // 鏁版嵁鏈夋晥鎬у璞?    DataValidation dataValidation = helper.createValidation(constraint, regions);
    // 澶勭悊Excel鍏煎鎬ч棶棰?    if (dataValidation instanceof XSSFDataValidation) {
      dataValidation.setSuppressDropDownArrow(true);
      dataValidation.setShowErrorBox(true);
    } else {
      dataValidation.setSuppressDropDownArrow(false);
    }

    sheet.addValidationData(dataValidation);
  }

  /**
   * 瑙ｆ瀽瀵煎嚭鍊?0=鐢?1=濂?2=鏈煡
   *
   * @param propertyValue 鍙傛暟鍊?   * @param converterExp 缈昏瘧娉ㄨВ
   * @param separator 鍒嗛殧绗?   * @return 瑙ｆ瀽鍚庡€?   */
  public static String convertByExp(String propertyValue, String converterExp, String separator) {
    StringBuilder propertyString = new StringBuilder();
    String[] convertSource = converterExp.split(",");
    for (String item : convertSource) {
      String[] itemArray = item.split("=");
      if (StringUtils.containsAny(separator, propertyValue)) {
        for (String value : propertyValue.split(separator)) {
          if (itemArray[0].equals(value)) {
            propertyString.append(itemArray[1] + separator);
            break;
          }
        }
      } else {
        if (itemArray[0].equals(propertyValue)) {
          return itemArray[1];
        }
      }
    }
    return StringUtils.stripEnd(propertyString.toString(), separator);
  }

  /**
   * 鍙嶅悜瑙ｆ瀽鍊?鐢?0,濂?1,鏈煡=2
   *
   * @param propertyValue 鍙傛暟鍊?   * @param converterExp 缈昏瘧娉ㄨВ
   * @param separator 鍒嗛殧绗?   * @return 瑙ｆ瀽鍚庡€?   */
  public static String reverseByExp(String propertyValue, String converterExp, String separator) {
    StringBuilder propertyString = new StringBuilder();
    String[] convertSource = converterExp.split(",");
    for (String item : convertSource) {
      String[] itemArray = item.split("=");
      if (StringUtils.containsAny(separator, propertyValue)) {
        for (String value : propertyValue.split(separator)) {
          if (itemArray[1].equals(value)) {
            propertyString.append(itemArray[0] + separator);
            break;
          }
        }
      } else {
        if (itemArray[1].equals(propertyValue)) {
          return itemArray[0];
        }
      }
    }
    return StringUtils.stripEnd(propertyString.toString(), separator);
  }

  /**
   * 瑙ｆ瀽瀛楀吀鍊?   *
   * @param dictValue 瀛楀吀鍊?   * @param dictType 瀛楀吀绫诲瀷
   * @param separator 鍒嗛殧绗?   * @return 瀛楀吀鏍囩
   */
  public static String convertDictByExp(String dictValue, String dictType, String separator) {
    return DictUtils.getDictLabel(dictType, dictValue, separator);
  }

  /**
   * 鍙嶅悜瑙ｆ瀽鍊煎瓧鍏稿€?   *
   * @param dictLabel 瀛楀吀鏍囩
   * @param dictType 瀛楀吀绫诲瀷
   * @param separator 鍒嗛殧绗?   * @return 瀛楀吀鍊?   */
  public static String reverseDictByExp(String dictLabel, String dictType, String separator) {
    return DictUtils.getDictValue(dictType, dictLabel, separator);
  }

  /**
   * 鏁版嵁澶勭悊鍣?   *
   * @param value 鏁版嵁鍊?   * @param excel 鏁版嵁娉ㄨВ
   * @return
   */
  public String dataFormatHandlerAdapter(Object value, Excel excel) {
    try {
      Object instance = excel.handler().newInstance();
      Method formatMethod =
          excel.handler().getMethod("format", new Class[] {Object.class, String[].class});
      value = formatMethod.invoke(instance, value, excel.args());
    } catch (Exception e) {
      log.error("涓嶈兘鏍煎紡鍖栨暟鎹?" + excel.handler(), e.getMessage());
    }
    return Convert.toStr(value);
  }

  /** 鍚堣缁熻淇℃伅 */
  private void addStatisticsData(Integer index, String text, Excel entity) {
    if (entity != null && entity.isStatistics()) {
      Double temp = 0D;
      if (!statistics.containsKey(index)) {
        statistics.put(index, temp);
      }
      try {
        temp = Double.valueOf(text);
      } catch (NumberFormatException e) {
      }
      statistics.put(index, statistics.get(index) + temp);
    }
  }

  /** 鍒涘缓缁熻琛?*/
  public void addStatisticsRow() {
    if (statistics.size() > 0) {
      Row row = sheet.createRow(sheet.getLastRowNum() + 1);
      Set<Integer> keys = statistics.keySet();
      Cell cell = row.createCell(0);
      cell.setCellStyle(styles.get("total"));
      cell.setCellValue("鍚堣");

      for (Integer key : keys) {
        cell = row.createCell(key);
        cell.setCellStyle(styles.get("total"));
        cell.setCellValue(DOUBLE_FORMAT.format(statistics.get(key)));
      }
      statistics.clear();
    }
  }

  /** 缂栫爜鏂囦欢鍚?*/
  public String encodingFilename(String filename) {
    filename = UUID.randomUUID().toString() + "_" + filename + ".xlsx";
    return filename;
  }

  /**
   * 鑾峰彇涓嬭浇璺緞
   *
   * @param filename 鏂囦欢鍚嶇О
   */
  public String getAbsoluteFile(String filename) {
    String downloadPath = UnivUPloadConfig.getDownloadPath() + filename;
    File desc = new File(downloadPath);
    if (!desc.getParentFile().exists()) {
      desc.getParentFile().mkdirs();
    }
    return downloadPath;
  }

  /**
   * 鑾峰彇bean涓殑灞炴€у€?   *
   * @param vo 瀹炰綋瀵硅薄
   * @param field 瀛楁
   * @param excel 娉ㄨВ
   * @return 鏈€缁堢殑灞炴€у€?   * @throws Exception
   */
  private Object getTargetValue(T vo, Field field, Excel excel) throws Exception {
    Object o = field.get(vo);
    if (StringUtils.isNotEmpty(excel.targetAttr())) {
      String target = excel.targetAttr();
      if (target.indexOf(".") > -1) {
        String[] targets = target.split("[.]");
        for (String name : targets) {
          o = getValue(o, name);
        }
      } else {
        o = getValue(o, target);
      }
    }
    return o;
  }

  /**
   * 浠ョ被鐨勫睘鎬х殑get鏂规硶鏂规硶褰㈠紡鑾峰彇鍊?   *
   * @param o
   * @param name
   * @return value
   * @throws Exception
   */
  private Object getValue(Object o, String name) throws Exception {
    if (StringUtils.isNotNull(o) && StringUtils.isNotEmpty(name)) {
      Class<?> clazz = o.getClass();
      Field field = clazz.getDeclaredField(name);
      field.setAccessible(true);
      o = field.get(o);
    }
    return o;
  }

  /** 寰楀埌鎵€鏈夊畾涔夊瓧娈?*/
  private void createExcelField() {
    this.fields = getFields();
    this.fields =
        this.fields.stream()
            .sorted(Comparator.comparing(objects -> ((Excel) objects[1]).sort()))
            .collect(Collectors.toList());
    this.maxHeight = getRowHeight();
  }

  /** 鑾峰彇瀛楁娉ㄨВ淇℃伅 */
  public List<Object[]> getFields() {
    List<Object[]> fields = new ArrayList<Object[]>();
    List<Field> tempFields = new ArrayList<>();
    tempFields.addAll(Arrays.asList(clazz.getSuperclass().getDeclaredFields()));
    tempFields.addAll(Arrays.asList(clazz.getDeclaredFields()));
    for (Field field : tempFields) {
      // 鍗曟敞瑙?      if (field.isAnnotationPresent(Excel.class)) {
        Excel attr = field.getAnnotation(Excel.class);
        if (attr != null && (attr.type() == Type.ALL || attr.type() == type)) {
          field.setAccessible(true);
          fields.add(new Object[] {field, attr});
        }
      }

      // 澶氭敞瑙?      if (field.isAnnotationPresent(Excels.class)) {
        Excels attrs = field.getAnnotation(Excels.class);
        Excel[] excels = attrs.value();
        for (Excel attr : excels) {
          if (attr != null && (attr.type() == Type.ALL || attr.type() == type)) {
            field.setAccessible(true);
            fields.add(new Object[] {field, attr});
          }
        }
      }
    }
    return fields;
  }

  /** 鏍规嵁娉ㄨВ鑾峰彇鏈€澶ц楂?*/
  public short getRowHeight() {
    double maxHeight = 0;
    for (Object[] os : this.fields) {
      Excel excel = (Excel) os[1];
      maxHeight = maxHeight > excel.height() ? maxHeight : excel.height();
    }
    return (short) (maxHeight * 20);
  }

  /** 鍒涘缓涓€涓伐浣滅翱 */
  public void createWorkbook() {
    this.wb = new SXSSFWorkbook(500);
    this.sheet = wb.createSheet();
    wb.setSheetName(0, sheetName);
    this.styles = createStyles(wb);
  }

  /**
   * 鍒涘缓宸ヤ綔琛?   *
   * @param sheetNo sheet鏁伴噺
   * @param index 搴忓彿
   */
  public void createSheet(int sheetNo, int index) {
    // 璁剧疆宸ヤ綔琛ㄧ殑鍚嶇О.
    if (sheetNo > 1 && index > 0) {
      this.sheet = wb.createSheet();
      this.createTitle();
      wb.setSheetName(index, sheetName + index);
    }
  }

  /**
   * 鑾峰彇鍗曞厓鏍煎€?   *
   * @param row 鑾峰彇鐨勮
   * @param column 鑾峰彇鍗曞厓鏍煎垪鍙?   * @return 鍗曞厓鏍煎€?   */
  public Object getCellValue(Row row, int column) {
    if (row == null) {
      return row;
    }
    Object val = "";
    try {
      Cell cell = row.getCell(column);
      if (StringUtils.isNotNull(cell)) {
        if (cell.getCellType() == CellType.NUMERIC || cell.getCellType() == CellType.FORMULA) {
          val = cell.getNumericCellValue();
          if (DateUtil.isCellDateFormatted(cell)) {
            val = DateUtil.getJavaDate((Double) val); // POI Excel 鏃ユ湡鏍煎紡杞崲
          } else {
            if ((Double) val % 1 != 0) {
              val = new BigDecimal(val.toString());
            } else {
              val = new DecimalFormat("0").format(val);
            }
          }
        } else if (cell.getCellType() == CellType.STRING) {
          val = cell.getStringCellValue();
        } else if (cell.getCellType() == CellType.BOOLEAN) {
          val = cell.getBooleanCellValue();
        } else if (cell.getCellType() == CellType.ERROR) {
          val = cell.getErrorCellValue();
        }
      }
    } catch (Exception e) {
      return val;
    }
    return val;
  }

  /**
   * 鍒ゆ柇鏄惁鏄┖琛?   *
   * @param row 鍒ゆ柇鐨勮
   * @return
   */
  private boolean isRowEmpty(Row row) {
    if (row == null) {
      return true;
    }
    for (int i = row.getFirstCellNum(); i < row.getLastCellNum(); i++) {
      Cell cell = row.getCell(i);
      if (cell != null && cell.getCellType() != CellType.BLANK) {
        return false;
      }
    }
    return true;
  }

  /**
   * 鑾峰彇Excel2003鍥剧墖
   *
   * @param sheet 褰撳墠sheet瀵硅薄
   * @param workbook 宸ヤ綔绨垮璞?   * @return Map key:鍥剧墖鍗曞厓鏍肩储寮曪紙1_1锛塖tring锛寁alue:鍥剧墖娴丳ictureData
   */
  public static Map<String, PictureData> getSheetPictures03(
      HSSFSheet sheet, HSSFWorkbook workbook) {
    Map<String, PictureData> sheetIndexPicMap = new HashMap<String, PictureData>();
    List<HSSFPictureData> pictures = workbook.getAllPictures();
    if (!pictures.isEmpty()) {
      for (HSSFShape shape : sheet.getDrawingPatriarch().getChildren()) {
        HSSFClientAnchor anchor = (HSSFClientAnchor) shape.getAnchor();
        if (shape instanceof HSSFPicture) {
          HSSFPicture pic = (HSSFPicture) shape;
          int pictureIndex = pic.getPictureIndex() - 1;
          HSSFPictureData picData = pictures.get(pictureIndex);
          String picIndex =
              String.valueOf(anchor.getRow1()) + "_" + String.valueOf(anchor.getCol1());
          sheetIndexPicMap.put(picIndex, picData);
        }
      }
      return sheetIndexPicMap;
    } else {
      return sheetIndexPicMap;
    }
  }

  /**
   * 鑾峰彇Excel2007鍥剧墖
   *
   * @param sheet 褰撳墠sheet瀵硅薄
   * @param workbook 宸ヤ綔绨垮璞?   * @return Map key:鍥剧墖鍗曞厓鏍肩储寮曪紙1_1锛塖tring锛寁alue:鍥剧墖娴丳ictureData
   */
  public static Map<String, PictureData> getSheetPictures07(
      XSSFSheet sheet, XSSFWorkbook workbook) {
    Map<String, PictureData> sheetIndexPicMap = new HashMap<String, PictureData>();
    for (POIXMLDocumentPart dr : sheet.getRelations()) {
      if (dr instanceof XSSFDrawing) {
        XSSFDrawing drawing = (XSSFDrawing) dr;
        List<XSSFShape> shapes = drawing.getShapes();
        for (XSSFShape shape : shapes) {
          if (shape instanceof XSSFPicture) {
            XSSFPicture pic = (XSSFPicture) shape;
            XSSFClientAnchor anchor = pic.getPreferredSize();
            CTMarker ctMarker = anchor.getFrom();
            String picIndex = ctMarker.getRow() + "_" + ctMarker.getCol();
            sheetIndexPicMap.put(picIndex, pic.getPictureData());
          }
        }
      }
    }
    return sheetIndexPicMap;
  }
}

