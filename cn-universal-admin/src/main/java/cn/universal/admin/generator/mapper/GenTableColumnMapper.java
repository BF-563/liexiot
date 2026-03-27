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

import cn.universal.admin.generator.domain.GenTableColumn;
import java.util.List;

/** 涓氬姟瀛楁 鏁版嵁灞?@Author ruoyi */
public interface GenTableColumnMapper {

  /**
   * 鏍规嵁琛ㄥ悕绉版煡璇㈠垪淇℃伅
   *
   * @param tableName 琛ㄥ悕绉?   * @return 鍒椾俊鎭?   */
  List<GenTableColumn> selectDbTableColumnsByName(String tableName);

  /**
   * 鏌ヨ涓氬姟瀛楁鍒楄〃
   *
   * @param tableId 涓氬姟瀛楁缂栧彿
   * @return 涓氬姟瀛楁闆嗗悎
   */
  List<GenTableColumn> selectGenTableColumnListByTableId(Long tableId);

  /**
   * 鏂板涓氬姟瀛楁
   *
   * @param genTableColumn 涓氬姟瀛楁淇℃伅
   * @return 缁撴灉
   */
  int insertGenTableColumn(GenTableColumn genTableColumn);

  /**
   * 淇敼涓氬姟瀛楁
   *
   * @param genTableColumn 涓氬姟瀛楁淇℃伅
   * @return 缁撴灉
   */
  int updateGenTableColumn(GenTableColumn genTableColumn);

  /**
   * 鍒犻櫎涓氬姟瀛楁
   *
   * @param genTableColumns 鍒楁暟鎹?   * @return 缁撴灉
   */
  int deleteGenTableColumns(List<GenTableColumn> genTableColumns);

  /**
   * 鎵归噺鍒犻櫎涓氬姟瀛楁
   *
   * @param ids 闇€瑕佸垹闄ょ殑鏁版嵁ID
   * @return 缁撴灉
   */
  int deleteGenTableColumnByIds(Long[] ids);
}

