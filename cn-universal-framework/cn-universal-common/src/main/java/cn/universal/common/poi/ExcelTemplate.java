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

package cn.universal.common.poi;

import cn.universal.common.exception.BaseException;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.util.IOUtils;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Excel鐩稿叧澶勭悊宸ュ叿绫?*/
public class ExcelTemplate {

  private static final Logger log = LoggerFactory.getLogger(ExcelTemplate.class);

  /** 宸ヤ綔钖勫璞?*/
  private Workbook wb;

  /** 宸ヤ綔琛ㄥ璞?*/
  private Sheet sheet;

  private CellStyle headerStyle;
  private CellStyle hiddenHeaderStyle;

  private Map<String, String> headers;
  private String excelName;

  private List<String> demoRow;

  public ExcelTemplate(Map<String, String> headers, List<String> demoRow, String excelName) {
    this.createWorkbook();
    this.headers = headers;
    this.excelName = excelName;
    this.demoRow = demoRow;
  }

  /** 鍒涘缓涓€涓伐浣滅翱 */
  public void createWorkbook() {
    this.wb = new SXSSFWorkbook(500);
  }

  public void init() {

    try {
      createSheet();

      // 浜х敓涓€琛?      Row row = sheet.createRow(0);

      int column = 0;
      row.setHeight((short) 0);
      // 鍐欏叆鍚勪釜瀛楁鐨勫垪澶村悕绉?      for (String header : headers.keySet()) {
        this.createNormalCell(header, row, column++);
      }

      column = 0;
      row = sheet.createRow(1);
      // 鍐欏叆鍚勪釜瀛楁鐨勫垪澶村悕绉?      for (String header : headers.values()) {
        this.createCell(header, row, column++);
      }

      column = 0;
      row = sheet.createRow(2);
      // 鍐欏叆鍚勪釜瀛楁鐨勫垪澶村悕绉?      for (String rowValue : demoRow) {
        this.createNormalCell(rowValue, row, column++);
      }

    } catch (Exception e) {
      log.error("瀵煎嚭Excel寮傚父", e);
      throw new BaseException("瀵煎嚭Excel澶辫触锛岃鑱旂郴缃戠珯绠＄悊鍛橈紒");
    }
  }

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

  /** 鍒涘缓鍗曞厓鏍?*/
  public Cell createNormalCell(String header, Row row, int column) {
    // 鍒涘缓鍒?    Cell cell = row.createCell(column);
    // 鍐欏叆鍒椾俊鎭?    cell.setCellValue(header);
    cell.setCellStyle(hiddenHeaderStyle);
    return cell;
  }

  /** 鍒涘缓鍗曞厓鏍?*/
  public Cell createCell(String header, Row row, int column) {
    // 鍒涘缓鍒?    Cell cell = row.createCell(column);
    // 鍐欏叆鍒椾俊鎭?    cell.setCellValue(header);
    cell.setCellStyle(headerStyle);
    return cell;
  }

  /** 鍒涘缓宸ヤ綔琛?*/
  public void createSheet() {
    this.sheet = wb.createSheet();
    createHeaderStyles(wb);
    wb.setSheetName(0, "1");
  }

  private void createHeaderStyles(Workbook wb) {
    headerStyle = wb.createCellStyle();
    headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
    headerStyle.setBorderRight(BorderStyle.THIN);
    headerStyle.setRightBorderColor(IndexedColors.GREY_50_PERCENT.getIndex());
    headerStyle.setBorderLeft(BorderStyle.THIN);
    headerStyle.setLeftBorderColor(IndexedColors.GREY_50_PERCENT.getIndex());
    headerStyle.setBorderTop(BorderStyle.THIN);
    headerStyle.setTopBorderColor(IndexedColors.GREY_50_PERCENT.getIndex());
    headerStyle.setBorderBottom(BorderStyle.THIN);
    headerStyle.setBottomBorderColor(IndexedColors.GREY_50_PERCENT.getIndex());
    headerStyle.setAlignment(HorizontalAlignment.CENTER);
    headerStyle.setFillForegroundColor(IndexedColors.GREY_50_PERCENT.getIndex());
    headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

    Font headerFont = wb.createFont();
    headerFont.setFontName("Arial");
    headerFont.setFontHeightInPoints((short) 10);
    headerFont.setBold(true);
    headerFont.setColor(IndexedColors.WHITE.getIndex());
    headerStyle.setFont(headerFont);

    hiddenHeaderStyle = wb.createCellStyle();
    hiddenHeaderStyle.setVerticalAlignment(VerticalAlignment.CENTER);
    hiddenHeaderStyle.setAlignment(HorizontalAlignment.CENTER);
    headerFont = wb.createFont();
    headerFont.setFontName("Arial");
    headerFont.setFontHeightInPoints((short) 10);
    headerFont.setColor(IndexedColors.BLACK.getIndex());
    hiddenHeaderStyle.setFont(headerFont);
  }

  public void exportExcel(HttpServletResponse response) {
    response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    response.setCharacterEncoding("utf-8");
    this.init();
    try {
      wb.write(response.getOutputStream());
    } catch (Exception e) {
      log.error("瀵煎嚭Excel寮傚父", e);
    } finally {
      IOUtils.closeQuietly(wb);
    }
  }
}

