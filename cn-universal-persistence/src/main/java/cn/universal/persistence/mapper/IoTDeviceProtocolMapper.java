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

import cn.universal.persistence.common.BaseMapper;
import cn.universal.persistence.entity.IoTDeviceProtocol;
import cn.universal.persistence.entity.IoTProduct;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface IoTDeviceProtocolMapper extends BaseMapper<IoTDeviceProtocol> {

  /**
   * 鏌ヨ璁惧鍗忚
   *
   * @param id 璁惧鍗忚涓婚敭
   * @return 璁惧鍗忚
   */
  public IoTDeviceProtocol selectDevProtocolById(
      @Param("id") String id, @Param("unionId") String unionId);

  public int countByProvider(String provider);

  int insertProtocolList(@Param("list") List<IoTDeviceProtocol> ioTDeviceProtocols);

  public List<IoTDeviceProtocol> selectDevProtocolByIds(String[] ids);

  /**
   * 鏌ヨ璁惧鍗忚鍒楄〃
   *
   * @param ioTDeviceProtocol 璁惧鍗忚
   * @return 璁惧鍗忚闆嗗悎
   */
  public List<IoTDeviceProtocol> selectDevProtocolList(
      @Param("ioTDeviceProtocol") IoTDeviceProtocol ioTDeviceProtocol,
      @Param("unionId") String unionId);

  /**
   * 鏂板璁惧鍗忚
   *
   * @param ioTDeviceProtocol 璁惧鍗忚
   * @return 缁撴灉
   */
  public int insertDevProtocol(IoTDeviceProtocol ioTDeviceProtocol);

  /**
   * 淇敼璁惧鍗忚
   *
   * @param ioTDeviceProtocol 璁惧鍗忚
   * @return 缁撴灉
   */
  public int updateDevProtocol(IoTDeviceProtocol ioTDeviceProtocol);

  /**
   * 鍒犻櫎璁惧鍗忚
   *
   * @param id 璁惧鍗忚涓婚敭
   * @return 缁撴灉
   */
  public int deleteDevProtocolById(String id);

  /**
   * 鎵归噺鍒犻櫎璁惧鍗忚
   *
   * @param ids 闇€瑕佸垹闄ょ殑鏁版嵁涓婚敭闆嗗悎
   * @return 缁撴灉
   */
  public int deleteDevProtocolByIds(String[] ids);

  IoTDeviceProtocol selectDevProtocolByProductKey(@Param("productKey") String productKey);

  /**
   * 鏌ヨ鏈垱寤哄崗璁殑浜у搧鍒楄〃锛堝綊灞炰汉涓哄綋鍓嶇敤鎴凤級
   *
   * @param unionId 鐢ㄦ埛unionId
   * @param searchKey 鎼滅储鍏抽敭璇嶏紙浜у搧鍚嶇О鎴杙roductKey锛?   * @return 浜у搧鍒楄〃
   */
  List<IoTProduct> selectProductsWithoutProtocol(
      @Param("unionId") String unionId, @Param("searchKey") String searchKey);
}

