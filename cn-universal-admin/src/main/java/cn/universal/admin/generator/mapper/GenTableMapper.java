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

package cn.universal.admin.generator.mapper;

import cn.universal.admin.generator.domain.GenTable;
import java.util.List;

/** 涓氬姟 鏁版嵁灞?@Author ruoyi */
public interface GenTableMapper {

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
   * 鏌ヨ琛↖D涓氬姟淇℃伅
   *
   * @param id 涓氬姟ID
   * @return 涓氬姟淇℃伅
   */
  GenTable selectGenTableById(Long id);

  /**
   * 鏌ヨ琛ㄥ悕绉颁笟鍔′俊鎭?   *
   * @param tableName 琛ㄥ悕绉?   * @return 涓氬姟淇℃伅
   */
  GenTable selectGenTableByName(String tableName);

  /**
   * 鏂板涓氬姟
   *
   * @param genTable 涓氬姟淇℃伅
   * @return 缁撴灉
   */
  int insertGenTable(GenTable genTable);

  /**
   * 淇敼涓氬姟
   *
   * @param genTable 涓氬姟淇℃伅
   * @return 缁撴灉
   */
  int updateGenTable(GenTable genTable);

  /**
   * 鎵归噺鍒犻櫎涓氬姟
   *
   * @param ids 闇€瑕佸垹闄ょ殑鏁版嵁ID
   * @return 缁撴灉
   */
  int deleteGenTableByIds(Long[] ids);
}

