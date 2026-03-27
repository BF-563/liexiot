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

import cn.universal.admin.generator.domain.GenTable;
import java.util.List;
import java.util.Map;

/** 涓氬姟 鏈嶅姟灞?@Author ruoyi */
public interface IGenTableService {

  /**
   * 鏌ヨ涓氬姟鍒楄〃
   *
   * @param genTable 涓氬姟淇℃伅
   * @return 涓氬姟闆嗗悎
   */
  List<GenTable> selectGenTableList(GenTable genTable);

  /**
   * 鏌ヨ鎹簱鍒楄〃
   *
   * @param genTable 涓氬姟淇℃伅
   * @return 鏁版嵁搴撹〃闆嗗悎
   */
  List<GenTable> selectDbTableList(GenTable genTable);

  /**
   * 鏌ヨ鎹簱鍒楄〃
   *
   * @param tableNames 琛ㄥ悕绉扮粍
   * @return 鏁版嵁搴撹〃闆嗗悎
   */
  List<GenTable> selectDbTableListByNames(String[] tableNames);

  /**
   * 鏌ヨ鎵€鏈夎〃淇℃伅
   *
   * @return 琛ㄤ俊鎭泦鍚?   */
  List<GenTable> selectGenTableAll();

  /**
   * 鏌ヨ涓氬姟淇℃伅
   *
   * @param id 涓氬姟ID
   * @return 涓氬姟淇℃伅
   */
  GenTable selectGenTableById(Long id);

  /**
   * 淇敼涓氬姟
   *
   * @param genTable 涓氬姟淇℃伅
   * @return 缁撴灉
   */
  void updateGenTable(GenTable genTable);

  /**
   * 鍒犻櫎涓氬姟淇℃伅
   *
   * @param tableIds 闇€瑕佸垹闄ょ殑琛ㄦ暟鎹甀D
   * @return 缁撴灉
   */
  void deleteGenTableByIds(Long[] tableIds);

  /**
   * 瀵煎叆琛ㄧ粨鏋?   *
   * @param tableList 瀵煎叆琛ㄥ垪琛?   */
  void importGenTable(List<GenTable> tableList);

  /**
   * 棰勮浠ｇ爜
   *
   * @param tableId 琛ㄧ紪鍙?   * @return 棰勮鏁版嵁鍒楄〃
   */
  Map<String, String> previewCode(Long tableId);

  /**
   * 鐢熸垚浠ｇ爜锛堜笅杞芥柟寮忥級
   *
   * @param tableName 琛ㄥ悕绉?   * @return 鏁版嵁
   */
  byte[] downloadCode(String tableName);

  /**
   * 鐢熸垚浠ｇ爜锛堣嚜瀹氫箟璺緞锛?   *
   * @param tableName 琛ㄥ悕绉?   * @return 鏁版嵁
   */
  void generatorCode(String tableName);

  /**
   * 鍚屾鏁版嵁搴?   *
   * @param tableName 琛ㄥ悕绉?   */
  void synchDb(String tableName);

  /**
   * 鎵归噺鐢熸垚浠ｇ爜锛堜笅杞芥柟寮忥級
   *
   * @param tableNames 琛ㄦ暟缁?   * @return 鏁版嵁
   */
  byte[] downloadCode(String[] tableNames);

  /**
   * 淇敼淇濆瓨鍙傛暟鏍￠獙
   *
   * @param genTable 涓氬姟淇℃伅
   */
  void validateEdit(GenTable genTable);
}

