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

package cn.universal.admin.platform.service;

import cn.universal.persistence.entity.IoTProductSort;
import cn.universal.persistence.entity.bo.RuleModelBO.IoTProductSortBO;
import java.util.List;

/**
 * 浜у搧鍒嗙被Service鎺ュ彛 @Author gitee.com/LiexIoT
 *
 * @since 2025-12-29
 */
public interface IIoTProductSortService {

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
   * 鎵归噺鍒犻櫎浜у搧鍒嗙被
   *
   * @param ids 闇€瑕佸垹闄ょ殑浜у搧鍒嗙被涓婚敭闆嗗悎
   * @return 缁撴灉
   */
  public int deleteDevProductSortByIds(String[] ids);

  /**
   * 鍒犻櫎浜у搧鍒嗙被淇℃伅
   *
   * @param id 浜у搧鍒嗙被涓婚敭
   * @return 缁撴灉
   */
  public int deleteDevProductSortById(String id);

  /**
   * 鏋勫缓鍓嶇鎵€闇€瑕佹爲缁撴瀯
   *
   * @param ioTProductSortList 鑿滃崟鍒楄〃
   * @return 鏍戠粨鏋勫垪琛?   */
  public List<IoTProductSort> buildProductSortTree(List<IoTProductSort> ioTProductSortList);

  // ==================== 鏂板鐨凚O鏂规硶 ====================

  /**
   * 鏂板浜у搧鍒嗙被锛堜娇鐢˙O锛?   *
   * @param bo 浜у搧鍒嗙被涓氬姟瀵硅薄
   * @return 缁撴灉
   */
  public int insertDevProductSort(IoTProductSortBO bo);

  /**
   * 淇敼浜у搧鍒嗙被锛堜娇鐢˙O锛?   *
   * @param bo 浜у搧鍒嗙被涓氬姟瀵硅薄
   * @return 缁撴灉
   */
  public int updateDevProductSort(IoTProductSortBO bo);

  /**
   * 鑾峰彇浜у搧鍒嗙被鏍戠粨鏋?   *
   * @return 鏍戠粨鏋勫垪琛?   */
  public List<IoTProductSort> getProductSortTree();

  /**
   * 鏋勫缓鍓嶇鎵€闇€瑕佷笅鎷夋爲缁撴瀯
   *
   * @param devProductSortList 鑿滃崟鍒楄〃
   * @return 涓嬫媺鏍戠粨鏋勫垪琛?   */
  // public List<TreeSelect> buildProductSortTreeSelect(List<IoTProductSort> devProductSortList);

}

