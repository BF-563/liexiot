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

import cn.universal.admin.generator.domain.GenTableColumn;
import java.util.List;

/** 涓氬姟瀛楁 鏈嶅姟灞?@Author ruoyi */
public interface IGenTableColumnService {

  /**
   * 鏌ヨ涓氬姟瀛楁鍒楄〃
   *
   * @param tableId 涓氬姟瀛楁缂栧彿
   * @return 涓氬姟瀛楁闆嗗悎
   */
  public List<GenTableColumn> selectGenTableColumnListByTableId(Long tableId);

  /**
   * 鏂板涓氬姟瀛楁
   *
   * @param genTableColumn 涓氬姟瀛楁淇℃伅
   * @return 缁撴灉
   */
  public int insertGenTableColumn(GenTableColumn genTableColumn);

  /**
   * 淇敼涓氬姟瀛楁
   *
   * @param genTableColumn 涓氬姟瀛楁淇℃伅
   * @return 缁撴灉
   */
  public int updateGenTableColumn(GenTableColumn genTableColumn);

  /**
   * 鍒犻櫎涓氬姟瀛楁淇℃伅
   *
   * @param ids 闇€瑕佸垹闄ょ殑鏁版嵁ID
   * @return 缁撴灉
   */
  public int deleteGenTableColumnByIds(String ids);
}

