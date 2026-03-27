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

package cn.universal.admin.generator.service;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.admin.generator.constant.GenConstants;
import cn.universal.admin.generator.domain.GenTable;
import cn.universal.admin.generator.domain.GenTableColumn;
import cn.universal.admin.generator.mapper.GenTableColumnMapper;
import cn.universal.admin.generator.mapper.GenTableMapper;
import cn.universal.admin.generator.util.GenUtils;
import cn.universal.admin.generator.util.VelocityInitializer;
import cn.universal.admin.generator.util.VelocityUtils;
import cn.universal.common.exception.IoTException;
import cn.universal.security.utils.SecurityUtils;
import jakarta.annotation.Resource;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.Velocity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

/** 涓氬姟 鏈嶅姟灞傚疄鐜?@Author ruoyi */
@Service
public class GenTableServiceImpl implements IGenTableService {

  private static final Logger log = LoggerFactory.getLogger(GenTableServiceImpl.class);

  @Resource private GenTableMapper genTableMapper;

  @Resource private GenTableColumnMapper genTableColumnMapper;

  /**
   * 鏌ヨ涓氬姟淇℃伅
   *
   * @param id 涓氬姟ID
   * @return 涓氬姟淇℃伅
   */
  @Override
  public GenTable selectGenTableById(Long id) {
    GenTable genTable = genTableMapper.selectGenTableById(id);
    setTableFromOptions(genTable);
    return genTable;
  }

  /**
   * 鏌ヨ涓氬姟鍒楄〃
   *
   * @param genTable 涓氬姟淇℃伅
   * @return 涓氬姟闆嗗悎
   */
  @Override
  public List<GenTable> selectGenTableList(GenTable genTable) {
    return genTableMapper.selectGenTableList(genTable);
  }

  /**
   * 鏌ヨ鎹簱鍒楄〃
   *
   * @param genTable 涓氬姟淇℃伅
   * @return 鏁版嵁搴撹〃闆嗗悎
   */
  @Override
  public List<GenTable> selectDbTableList(GenTable genTable) {
    return genTableMapper.selectDbTableList(genTable);
  }

  /**
   * 鏌ヨ鎹簱鍒楄〃
   *
   * @param tableNames 琛ㄥ悕绉扮粍
   * @return 鏁版嵁搴撹〃闆嗗悎
   */
  @Override
  public List<GenTable> selectDbTableListByNames(String[] tableNames) {
    return genTableMapper.selectDbTableListByNames(tableNames);
  }

  /**
   * 鏌ヨ鎵€鏈夎〃淇℃伅
   *
   * @return 琛ㄤ俊鎭泦鍚?   */
  @Override
  public List<GenTable> selectGenTableAll() {
    return genTableMapper.selectGenTableAll();
  }

  /**
   * 淇敼涓氬姟
   *
   * @param genTable 涓氬姟淇℃伅
   * @return 缁撴灉
   */
  @Override
  @Transactional
  public void updateGenTable(GenTable genTable) {
    String options = JSONUtil.toJsonStr(genTable.getParams());
    genTable.setOptions(options);
    int row = genTableMapper.updateGenTable(genTable);
    if (row > 0) {
      for (GenTableColumn cenTableColumn : genTable.getColumns()) {
        genTableColumnMapper.updateGenTableColumn(cenTableColumn);
      }
    }
  }

  /**
   * 鍒犻櫎涓氬姟瀵硅薄
   *
   * @param tableIds 闇€瑕佸垹闄ょ殑鏁版嵁ID
   * @return 缁撴灉
   */
  @Override
  @Transactional
  public void deleteGenTableByIds(Long[] tableIds) {
    genTableMapper.deleteGenTableByIds(tableIds);
    genTableColumnMapper.deleteGenTableColumnByIds(tableIds);
  }

  /**
   * 瀵煎叆琛ㄧ粨鏋?   *
   * @param tableList 瀵煎叆琛ㄥ垪琛?   */
  @Override
  @Transactional
  public void importGenTable(List<GenTable> tableList) {
    String operName = SecurityUtils.getUnionId();
    try {
      for (GenTable table : tableList) {
        String tableName = table.getTableName();
        GenUtils.initTable(table, operName);
        int row = genTableMapper.insertGenTable(table);
        if (row > 0) {
          // 淇濆瓨鍒椾俊鎭?          List<GenTableColumn> genTableColumns =
              genTableColumnMapper.selectDbTableColumnsByName(tableName);
          for (GenTableColumn column : genTableColumns) {
            GenUtils.initColumnField(column, table);
            genTableColumnMapper.insertGenTableColumn(column);
          }
        }
      }
    } catch (Exception e) {
      throw new IoTException("瀵煎叆澶辫触锛? + e.getMessage());
    }
  }

  /**
   * 棰勮浠ｇ爜
   *
   * @param tableId 琛ㄧ紪鍙?   * @return 棰勮鏁版嵁鍒楄〃
   */
  @Override
  public Map<String, String> previewCode(Long tableId) {
    Map<String, String> dataMap = new LinkedHashMap<>();
    // 鏌ヨ琛ㄤ俊鎭?    GenTable table = genTableMapper.selectGenTableById(tableId);
    // 璁剧疆涓诲瓙琛ㄤ俊鎭?    setSubTable(table);
    // 璁剧疆涓婚敭鍒椾俊鎭?    setPkColumn(table);
    VelocityInitializer.initVelocity();

    VelocityContext context = VelocityUtils.prepareContext(table);

    // 鑾峰彇妯℃澘鍒楄〃
    List<String> templates = VelocityUtils.getTemplateList(table.getTplCategory());
    for (String template : templates) {
      // 娓叉煋妯℃澘
      StringWriter sw = new StringWriter();
      Template tpl = Velocity.getTemplate(template, "utf-8");
      tpl.merge(context, sw);
      dataMap.put(template, sw.toString());
    }
    return dataMap;
  }

  /**
   * 鐢熸垚浠ｇ爜锛堜笅杞芥柟寮忥級
   *
   * @param tableName 琛ㄥ悕绉?   * @return 鏁版嵁
   */
  @Override
  public byte[] downloadCode(String tableName) {
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    ZipOutputStream zip = new ZipOutputStream(outputStream);
    generatorCode(tableName, zip);
    IOUtils.closeQuietly(zip);
    return outputStream.toByteArray();
  }

  /**
   * 鐢熸垚浠ｇ爜锛堣嚜瀹氫箟璺緞锛?   *
   * @param tableName 琛ㄥ悕绉?   */
  @Override
  public void generatorCode(String tableName) {
    // 鏌ヨ琛ㄤ俊鎭?    GenTable table = genTableMapper.selectGenTableByName(tableName);
    // 璁剧疆涓诲瓙琛ㄤ俊鎭?    setSubTable(table);
    // 璁剧疆涓婚敭鍒椾俊鎭?    setPkColumn(table);

    VelocityInitializer.initVelocity();

    VelocityContext context = VelocityUtils.prepareContext(table);

    // 鑾峰彇妯℃澘鍒楄〃
    List<String> templates = VelocityUtils.getTemplateList(table.getTplCategory());
    for (String template : templates) {
      if (!StringUtils.containsAny(
          template, "sql.vm", "api.js.vm", "index.vue.vm", "index-tree.vue.vm")) {
        // 娓叉煋妯℃澘
        StringWriter sw = new StringWriter();
        Template tpl = Velocity.getTemplate(template, StandardCharsets.UTF_8.toString());
        tpl.merge(context, sw);
        try {
          String path = getGenPath(table, template);
          FileUtils.writeStringToFile(new File(path), sw.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
          throw new IoTException("娓叉煋妯℃澘澶辫触锛岃〃鍚嶏細" + table.getTableName());
        }
      }
    }
  }

  /**
   * 鍚屾鏁版嵁搴?   *
   * @param tableName 琛ㄥ悕绉?   */
  @Override
  @Transactional
  public void synchDb(String tableName) {
    GenTable table = genTableMapper.selectGenTableByName(tableName);
    List<GenTableColumn> tableColumns = table.getColumns();
    List<String> tableColumnNames =
        tableColumns.stream().map(GenTableColumn::getColumnName).collect(Collectors.toList());

    List<GenTableColumn> dbTableColumns =
        genTableColumnMapper.selectDbTableColumnsByName(tableName);
    if (CollectionUtils.isEmpty(dbTableColumns)) {
      throw new IoTException("鍚屾鏁版嵁澶辫触锛屽師琛ㄧ粨鏋勪笉瀛樺湪");
    }
    List<String> dbTableColumnNames =
        dbTableColumns.stream().map(GenTableColumn::getColumnName).collect(Collectors.toList());

    dbTableColumns.forEach(
        column -> {
          if (!tableColumnNames.contains(column.getColumnName())) {
            GenUtils.initColumnField(column, table);
            genTableColumnMapper.insertGenTableColumn(column);
          }
        });

    List<GenTableColumn> delColumns =
        tableColumns.stream()
            .filter(column -> !dbTableColumnNames.contains(column.getColumnName()))
            .collect(Collectors.toList());
    if (!CollectionUtils.isEmpty(delColumns)) {
      genTableColumnMapper.deleteGenTableColumns(delColumns);
    }
  }

  /**
   * 鎵归噺鐢熸垚浠ｇ爜锛堜笅杞芥柟寮忥級
   *
   * @param tableNames 琛ㄦ暟缁?   * @return 鏁版嵁
   */
  @Override
  public byte[] downloadCode(String[] tableNames) {
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    ZipOutputStream zip = new ZipOutputStream(outputStream);
    for (String tableName : tableNames) {
      generatorCode(tableName, zip);
    }
    IOUtils.closeQuietly(zip);
    return outputStream.toByteArray();
  }

  /** 鏌ヨ琛ㄤ俊鎭苟鐢熸垚浠ｇ爜 */
  private void generatorCode(String tableName, ZipOutputStream zip) {
    // 鏌ヨ琛ㄤ俊鎭?    GenTable table = genTableMapper.selectGenTableByName(tableName);
    // 璁剧疆涓诲瓙琛ㄤ俊鎭?    setSubTable(table);
    // 璁剧疆涓婚敭鍒椾俊鎭?    setPkColumn(table);

    VelocityInitializer.initVelocity();

    VelocityContext context = VelocityUtils.prepareContext(table);

    // 鑾峰彇妯℃澘鍒楄〃
    List<String> templates = VelocityUtils.getTemplateList(table.getTplCategory());
    for (String template : templates) {
      // 娓叉煋妯℃澘
      StringWriter sw = new StringWriter();
      Template tpl = Velocity.getTemplate(template, StandardCharsets.UTF_8.toString());
      tpl.merge(context, sw);
      try {
        // 娣诲姞鍒皕ip
        zip.putNextEntry(new ZipEntry(VelocityUtils.getFileName(template, table)));
        IOUtils.write(sw.toString(), zip, StandardCharsets.UTF_8.toString());
        IOUtils.closeQuietly(sw);
        zip.flush();
        zip.closeEntry();
      } catch (IOException e) {
        log.error("娓叉煋妯℃澘澶辫触锛岃〃鍚嶏細" + table.getTableName(), e);
      }
    }
  }

  /**
   * 淇敼淇濆瓨鍙傛暟鏍￠獙
   *
   * @param genTable 涓氬姟淇℃伅
   */
  @Override
  public void validateEdit(GenTable genTable) {
    if (GenConstants.TPL_TREE.equals(genTable.getTplCategory())) {
      String options = JSONUtil.toJsonStr(genTable.getParams());
      JSONObject paramsObj = JSONUtil.parseObj(options);
      if (StringUtils.isEmpty(paramsObj.getStr(GenConstants.TREE_CODE))) {
        throw new IoTException("鏍戠紪鐮佸瓧娈典笉鑳戒负绌?);
      } else if (StringUtils.isEmpty(paramsObj.getStr(GenConstants.TREE_PARENT_CODE))) {
        throw new IoTException("鏍戠埗缂栫爜瀛楁涓嶈兘涓虹┖");
      } else if (StringUtils.isEmpty(paramsObj.getStr(GenConstants.TREE_NAME))) {
        throw new IoTException("鏍戝悕绉板瓧娈典笉鑳戒负绌?);
      } else if (GenConstants.TPL_SUB.equals(genTable.getTplCategory())) {
        if (StringUtils.isEmpty(genTable.getSubTableName())) {
          throw new IoTException("鍏宠仈瀛愯〃鐨勮〃鍚嶄笉鑳戒负绌?);
        } else if (StringUtils.isEmpty(genTable.getSubTableFkName())) {
          throw new IoTException("瀛愯〃鍏宠仈鐨勫閿悕涓嶈兘涓虹┖");
        }
      }
    }
  }

  /**
   * 璁剧疆涓婚敭鍒椾俊鎭?   *
   * @param table 涓氬姟琛ㄤ俊鎭?   */
  public void setPkColumn(GenTable table) {
    for (GenTableColumn column : table.getColumns()) {
      if (column.isPk()) {
        table.setPkColumn(column);
        break;
      }
    }
    if (Objects.isNull(table.getPkColumn())) {
      table.setPkColumn(table.getColumns().get(0));
    }
    if (GenConstants.TPL_SUB.equals(table.getTplCategory())) {
      for (GenTableColumn column : table.getSubTable().getColumns()) {
        if (column.isPk()) {
          table.getSubTable().setPkColumn(column);
          break;
        }
      }
      if (Objects.isNull(table.getSubTable().getPkColumn())) {
        table.getSubTable().setPkColumn(table.getSubTable().getColumns().get(0));
      }
    }
  }

  /**
   * 璁剧疆涓诲瓙琛ㄤ俊鎭?   *
   * @param table 涓氬姟琛ㄤ俊鎭?   */
  public void setSubTable(GenTable table) {
    String subTableName = table.getSubTableName();
    if (StringUtils.isNotEmpty(subTableName)) {
      table.setSubTable(genTableMapper.selectGenTableByName(subTableName));
    }
  }

  /**
   * 璁剧疆浠ｇ爜鐢熸垚鍏朵粬閫夐」鍊?   *
   * @param genTable 璁剧疆鍚庣殑鐢熸垚瀵硅薄
   */
  public void setTableFromOptions(GenTable genTable) {
    JSONObject paramsObj = JSONUtil.parseObj(genTable.getOptions());
    String treeCode = paramsObj.getStr(GenConstants.TREE_CODE);
    String treeParentCode = paramsObj.getStr(GenConstants.TREE_PARENT_CODE);
    String treeName = paramsObj.getStr(GenConstants.TREE_NAME);
    String parentMenuId = paramsObj.getStr(GenConstants.PARENT_MENU_ID);
    String parentMenuName = paramsObj.getStr(GenConstants.PARENT_MENU_NAME);

    genTable.setTreeCode(treeCode);
    genTable.setTreeParentCode(treeParentCode);
    genTable.setTreeName(treeName);
    genTable.setParentMenuId(parentMenuId);
    genTable.setParentMenuName(parentMenuName);
  }

  /**
   * 鑾峰彇浠ｇ爜鐢熸垚鍦板潃
   *
   * @param table 涓氬姟琛ㄤ俊鎭?   * @param template 妯℃澘鏂囦欢璺緞
   * @return 鐢熸垚鍦板潃
   */
  public static String getGenPath(GenTable table, String template) {
    String genPath = table.getGenPath();
    if (StringUtils.equals(genPath, "/")) {
      return System.getProperty("user.dir")
          + File.separator
          + "src"
          + File.separator
          + VelocityUtils.getFileName(template, table);
    }
    return genPath + File.separator + VelocityUtils.getFileName(template, table);
  }
}

