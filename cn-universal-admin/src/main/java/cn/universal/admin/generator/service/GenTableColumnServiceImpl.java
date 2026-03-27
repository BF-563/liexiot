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

import cn.hutool.core.convert.Convert;
import cn.universal.admin.generator.domain.GenTableColumn;
import cn.universal.admin.generator.mapper.GenTableColumnMapper;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/** 涓氬姟瀛楁 鏈嶅姟灞傚疄鐜?@Author ruoyi */
@Service
public class GenTableColumnServiceImpl implements IGenTableColumnService {

  @Autowired private GenTableColumnMapper genTableColumnMapper;

  /**
   * 鏌ヨ涓氬姟瀛楁鍒楄〃
   *
   * @param tableId 涓氬姟瀛楁缂栧彿
   * @return 涓氬姟瀛楁闆嗗悎
   */
  @Override
  public List<GenTableColumn> selectGenTableColumnListByTableId(Long tableId) {
    return genTableColumnMapper.selectGenTableColumnListByTableId(tableId);
  }

  /**
   * 鏂板涓氬姟瀛楁
   *
   * @param genTableColumn 涓氬姟瀛楁淇℃伅
   * @return 缁撴灉
   */
  @Override
  public int insertGenTableColumn(GenTableColumn genTableColumn) {
    return genTableColumnMapper.insertGenTableColumn(genTableColumn);
  }

  /**
   * 淇敼涓氬姟瀛楁
   *
   * @param genTableColumn 涓氬姟瀛楁淇℃伅
   * @return 缁撴灉
   */
  @Override
  public int updateGenTableColumn(GenTableColumn genTableColumn) {
    return genTableColumnMapper.updateGenTableColumn(genTableColumn);
  }

  /**
   * 鍒犻櫎涓氬姟瀛楁瀵硅薄
   *
   * @param ids 闇€瑕佸垹闄ょ殑鏁版嵁ID
   * @return 缁撴灉
   */
  @Override
  public int deleteGenTableColumnByIds(String ids) {
    return genTableColumnMapper.deleteGenTableColumnByIds(Convert.toLongArray(ids));
  }
}

