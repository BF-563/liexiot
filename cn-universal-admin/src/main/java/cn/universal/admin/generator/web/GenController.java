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

package cn.universal.admin.generator.web;

import cn.hutool.core.convert.Convert;
import cn.universal.admin.generator.domain.GenTable;
import cn.universal.admin.generator.domain.GenTableColumn;
import cn.universal.admin.generator.service.IGenTableColumnService;
import cn.universal.admin.generator.service.IGenTableService;
import cn.universal.persistence.page.TableDataInfo;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.security.BaseController;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 浠ｇ爜鐢熸垚 鎿嶄綔澶勭悊 @Author ruoyi */
@RestController
@RequestMapping("/admin/tool/gen")
public class GenController extends BaseController {

  @Autowired private IGenTableService genTableService;

  @Autowired private IGenTableColumnService genTableColumnService;

  @GetMapping("/list")
  public TableDataInfo genList(GenTable genTable) {
    startPage();
    List<GenTable> list = genTableService.selectGenTableList(genTable);
    return getDataTable(list);
  }

  /** 淇敼浠ｇ爜鐢熸垚涓氬姟 */
  @GetMapping(value = "/{talbleId}")
  public AjaxResult getInfo(@PathVariable Long talbleId) {
    GenTable table = genTableService.selectGenTableById(talbleId);
    List<GenTable> tables = genTableService.selectGenTableAll();
    List<GenTableColumn> list = genTableColumnService.selectGenTableColumnListByTableId(talbleId);
    Map<String, Object> map = new HashMap<String, Object>();
    map.put("info", table);
    map.put("rows", list);
    map.put("tables", tables);
    return AjaxResult.success(map);
  }

  /** 鏌ヨ鏁版嵁搴撳垪琛?*/
  @GetMapping("/db/list")
  public TableDataInfo dataList(GenTable genTable) {
    startPage();
    List<GenTable> list = genTableService.selectDbTableList(genTable);
    return getDataTable(list);
  }

  /** 鏌ヨ鏁版嵁琛ㄥ瓧娈靛垪琛?*/
  @GetMapping(value = "/column/{talbleId}")
  public TableDataInfo columnList(Long tableId) {
    TableDataInfo dataInfo = new TableDataInfo();
    List<GenTableColumn> list = genTableColumnService.selectGenTableColumnListByTableId(tableId);
    dataInfo.setRows(list);
    dataInfo.setTotal(list.size());
    return dataInfo;
  }

  /** 瀵煎叆琛ㄧ粨鏋勶紙淇濆瓨锛?*/
  @PostMapping("/importTable")
  public AjaxResult importTableSave(String tables) {
    String[] tableNames = Convert.toStrArray(tables);
    // 鏌ヨ琛ㄤ俊鎭?    List<GenTable> tableList = genTableService.selectDbTableListByNames(tableNames);
    genTableService.importGenTable(tableList);
    return AjaxResult.success();
  }

  /** 淇敼淇濆瓨浠ｇ爜鐢熸垚涓氬姟 */
  @PutMapping
  public AjaxResult editSave(@Validated @RequestBody GenTable genTable) {
    genTableService.validateEdit(genTable);
    genTableService.updateGenTable(genTable);
    return AjaxResult.success();
  }

  /** 鍒犻櫎浠ｇ爜鐢熸垚 */
  @DeleteMapping("/{tableIds}")
  public AjaxResult remove(@PathVariable Long[] tableIds) {
    genTableService.deleteGenTableByIds(tableIds);
    return AjaxResult.success();
  }

  /** 棰勮浠ｇ爜 */
  @GetMapping("/preview/{tableId}")
  public AjaxResult preview(@PathVariable("tableId") Long tableId) throws IOException {
    Map<String, String> dataMap = genTableService.previewCode(tableId);
    return AjaxResult.success(dataMap);
  }

  /** 鐢熸垚浠ｇ爜锛堜笅杞芥柟寮忥級 */
  @GetMapping("/download/{tableName}")
  public void download(HttpServletResponse response, @PathVariable("tableName") String tableName)
      throws IOException {
    byte[] data = genTableService.downloadCode(tableName);
    genCode(response, data);
  }

  /** 鐢熸垚浠ｇ爜锛堣嚜瀹氫箟璺緞锛?*/
  @GetMapping("/genCode/{tableName}")
  public AjaxResult genCode(@PathVariable("tableName") String tableName) {
    genTableService.generatorCode(tableName);
    return AjaxResult.success();
  }

  /** 鍚屾鏁版嵁搴?*/
  @GetMapping("/synchDb/{tableName}")
  public AjaxResult synchDb(@PathVariable("tableName") String tableName) {
    genTableService.synchDb(tableName);
    return AjaxResult.success();
  }

  /** 鎵归噺鐢熸垚浠ｇ爜 */
  @GetMapping("/batchGenCode")
  public void batchGenCode(HttpServletResponse response, String tables) throws IOException {
    String[] tableNames = Convert.toStrArray(tables);
    byte[] data = genTableService.downloadCode(tableNames);
    genCode(response, data);
  }

  /** 鐢熸垚zip鏂囦欢 */
  private void genCode(HttpServletResponse response, byte[] data) throws IOException {
    response.reset();
    response.addHeader("Access-Control-Allow-Origin", "*");
    response.addHeader("Access-Control-Expose-Headers", "Content-Disposition");
    response.setHeader("Content-Disposition", "attachment; filename=\"ruoyi.zip\"");
    response.addHeader("Content-Length", "" + data.length);
    response.setContentType("application/octet-stream; charset=UTF-8");
    IOUtils.write(data, response.getOutputStream());
  }
}

