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

package cn.universal.admin.system.service;

import cn.universal.admin.common.service.BaseService;
import cn.universal.persistence.entity.IoTDeviceProtocol;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.bo.IoTDeviceProtocolBO;
import java.util.List;
import java.util.Set;

/**
 * 璁惧鍗忚Service鎺ュ彛
 *
 * @since 2023-01-06
 */
public interface IoTDeviceProtocolService extends BaseService {

  Set<String> method =
      Set.of(
          "decode",
          "encode",
          "preDecode",
          "codecAdd",
          "codecDelete",
          "codecUpdate",
          "codecQuery",
          "iotToYour",
          "yourToIot");

  int countProtocol(String id);

  /**
   * 鏌ヨ璁惧鍗忚
   *
   * @param id 璁惧鍗忚涓婚敭
   * @return 璁惧鍗忚
   */
  public IoTDeviceProtocol selectDevProtocolById(String id, String unionId);

  /** 鍖呭悕鏌ラ噸 */
  int countByProvider(String provider);

  /**
   * 鏌ヨ璁惧鍗忚鍒楄〃
   *
   * @param ioTDeviceProtocol 璁惧鍗忚
   * @return 璁惧鍗忚闆嗗悎
   */
  public List<IoTDeviceProtocol> selectDevProtocolList(
      IoTDeviceProtocol ioTDeviceProtocol, IoTUser iotUser);

  /**
   * 鏂板璁惧鍗忚
   *
   * @param ioTDeviceProtocol 璁惧鍗忚
   * @return 缁撴灉
   */
  public int insertDevProtocol(IoTDeviceProtocol ioTDeviceProtocol);

  public int insertList(List<IoTDeviceProtocol> ioTDeviceProtocolList);

  /**
   * 淇敼璁惧鍗忚
   *
   * @return 缁撴灉
   */
  public int updateDevProtocol(IoTDeviceProtocolBO ioTDeviceProtocolBO, IoTUser iotUser);

  /**
   * 鎵归噺鍒犻櫎璁惧鍗忚
   *
   * @param ids 闇€瑕佸垹闄ょ殑璁惧鍗忚涓婚敭闆嗗悎
   * @return 缁撴灉
   */
  public int deleteDevProtocolByIds(String[] ids);

  /**
   * 鍒犻櫎璁惧鍗忚淇℃伅
   *
   * @param id 璁惧鍗忚涓婚敭
   * @return 缁撴灉
   */
  public int deleteDevProtocolById(String id);

  /**
   * 鏌ヨ鏈垱寤哄崗璁殑浜у搧鍒楄〃锛堝綊灞炰汉涓哄綋鍓嶇敤鎴凤級
   *
   * @param unionId 鐢ㄦ埛unionId
   * @param searchKey 鎼滅储鍏抽敭璇嶏紙浜у搧鍚嶇О鎴杙roductKey锛?   * @return 浜у搧鍒楄〃
   */
  List<IoTProduct> selectProductsWithoutProtocol(String unionId, String searchKey);
}

