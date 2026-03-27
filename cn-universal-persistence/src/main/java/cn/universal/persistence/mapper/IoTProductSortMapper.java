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

package cn.universal.persistence.mapper;

import cn.universal.persistence.entity.IoTProductSort;
import java.util.List;

/**
 * 浜у搧鍒嗙被Mapper鎺ュ彛 @Author gitee.com/LiexIoT
 *
 * @since 2025-12-29
 */
public interface IoTProductSortMapper {

  /**
   * 鏌ヨ浜у搧鍒嗙被
   *
   * @param id 浜у搧鍒嗙被涓婚敭
   * @return 浜у搧鍒嗙被
   */
  public IoTProductSort selectDevProductSortById(String id);

  /**
   * 鏌ヨ浜у搧鍒嗙被鍒楄〃
   *
   * @param ioTProductSort 浜у搧鍒嗙被
   * @return 浜у搧鍒嗙被闆嗗悎
   */
  public List<IoTProductSort> selectDevProductSortList(IoTProductSort ioTProductSort);

  /**
   * 鏂板浜у搧鍒嗙被
   *
   * @param ioTProductSort 浜у搧鍒嗙被
   * @return 缁撴灉
   */
  public int insertDevProductSort(IoTProductSort ioTProductSort);

  /**
   * 淇敼浜у搧鍒嗙被
   *
   * @param ioTProductSort 浜у搧鍒嗙被
   * @return 缁撴灉
   */
  public int updateDevProductSort(IoTProductSort ioTProductSort);

  /**
   * 鍒犻櫎浜у搧鍒嗙被
   *
   * @param id 浜у搧鍒嗙被涓婚敭
   * @return 缁撴灉
   */
  public int deleteDevProductSortById(String id);

  /**
   * 鎵归噺鍒犻櫎浜у搧鍒嗙被
   *
   * @param ids 闇€瑕佸垹闄ょ殑鏁版嵁涓婚敭闆嗗悎
   * @return 缁撴灉
   */
  public int deleteDevProductSortByIds(String[] ids);

  /**
   * 鏍规嵁鐖秈d鍊掑簭鏌ュ嚭鍒楄〃
   *
   * @param parentId 闇€瑕佸垹闄ょ殑鏁版嵁涓婚敭闆嗗悎
   * @return 缁撴灉
   */
  public List<IoTProductSort> getListByParentId(String parentId);
}

