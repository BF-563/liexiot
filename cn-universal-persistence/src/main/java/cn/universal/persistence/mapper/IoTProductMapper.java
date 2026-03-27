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
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.bo.IoTProductBO;
import cn.universal.persistence.entity.vo.IoTDeviceModelVO;
import cn.universal.persistence.entity.vo.IoTProductExportVO;
import cn.universal.persistence.entity.vo.IoTProductVO;
import cn.universal.persistence.query.IoTAPIQuery;
import cn.universal.persistence.query.IoTProductQuery;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;
import org.springframework.cache.annotation.Cacheable;

public interface IoTProductMapper extends BaseMapper<IoTProduct> {

  List<IoTProductVO> openAPIProductList(IoTAPIQuery iotAPIQuery);

  IoTProductVO apiProductDetail(String productKey);

  /**
   * 鏌ヨ璁惧浜у搧
   *
   * @param id 璁惧浜у搧涓婚敭
   * @return 璁惧浜у搧
   */
  public IoTProduct selectDevProductById(String id);

  /**
   * 鏌ヨ璁惧浜у搧鍒楄〃
   *
   * @param ioTProduct 璁惧浜у搧
   * @return 璁惧浜у搧闆嗗悎
   */
  public List<IoTProduct> selectDevProductList(IoTProduct ioTProduct);

  /**
   * 鏌ヨ璁惧浜у搧鍒楄〃
   *
   * @param ioTProductQuery 璁惧浜у搧
   * @return 璁惧浜у搧闆嗗悎
   */
  public List<IoTProduct> selectDevProductV2List(IoTProductQuery ioTProductQuery);

  public List<IoTProductVO> selectDevProductV3List(IoTProductQuery ioTProductQuery);

  public List<IoTProductExportVO> selectAllDevProductV2List(IoTProductQuery ioTProductQuery);

  /**
   * 鏂板璁惧浜у搧
   *
   * @param ioTProduct 璁惧浜у搧
   * @return 缁撴灉
   */
  public int insertDevProduct(IoTProduct ioTProduct);

  /**
   * 淇敼璁惧浜у搧
   *
   * @param ioTProduct 璁惧浜у搧
   * @return 缁撴灉
   */
  public int updateDevProduct(IoTProduct ioTProduct);

  /**
   * 鍒犻櫎璁惧浜у搧
   *
   * @param id 璁惧浜у搧涓婚敭
   * @return 缁撴灉
   */
  public int deleteDevProductById(String id);

  /**
   * 鎵归噺鍒犻櫎璁惧浜у搧
   *
   * @param ids 闇€瑕佸垹闄ょ殑鏁版嵁涓婚敭闆嗗悎
   * @return 缁撴灉
   */
  public int deleteDevProductByIds(String[] ids);

  /**
   * 鏍规嵁浜у搧key鏌ヤ骇鍝?   *
   * @param productKey 浜у搧key
   * @return 缁撴灉
   */
  IoTProduct getProductByProductKey(String productKey);

  /**
   * 鏍规嵁浜у搧key鏌odel閰嶇疆
   *
   * @param productKey 浜у搧key
   * @return 缁撴灉
   */
  IoTDeviceModelVO getModelByProductKey(String productKey);

  int insertMetadata(IoTProductBO ioTProductBO);

  int deleteMetadata(IoTProductBO ioTProductBO);

  int updateMetadata(IoTProductBO ioTProductBO);

  IoTProductBO getMetadata(IoTProductBO ioTProductBO);

  String getMetadataProductKey(@Param("productKey") String productKey);

  List<IoTProductVO> countDevNumberByProductKey(@Param("unionId") String unionId);

  List<IoTProductVO> selectDevProductAllList();

  List<IoTProductVO> selectProductName(String[] productKey);

  List<IoTProductVO> getGatewaySubDeviceList(String productKey);

  String selectNetworkUnionId(String productKey);

  @Cacheable("selectAllEnableNetworkProductKey")
  List<String> selectAllEnableNetworkProductKey();

  /** 缁熻寮曠敤鎸囧畾network_union_id鐨勪骇鍝佹暟閲?*/
  int countByNetworkUnionId(String networkUnionId);

  /** 妯＄硦鎼滅储productKey鍜宯ame */
  List<Map<String, String>> searchProductKeyAndName(IoTProductQuery query);

  /** 鏍规嵁productKey鏇存柊network_union_id */
  int updateNetworkUnionIdByProductKey(String productKey, String networkUnionId);

  /** 鏍规嵁network_union_id鏌ユ壘productKey */
  String findProductKeyByNetworkUnionId(String networkUnionId);

  /** 鏌ヨmqtt缁戝畾浣跨敤networkUnionId鐨勪骇鍝佸垪琛? */
  List<IoTProductBO> selectMqttProductsUseNetwork(String networkUnionId);

  /** 鏌ヨtcp缁戝畾浣跨敤networkUnionId鐨勪骇鍝? */
  IoTProductBO selectTcpProductsUseNetwork(String productKey);

  int updateNetworkProductsUseNetwork(@Param("networkUnionId")String networkUnionId);

  /**
   * 鏍规嵁浜у搧Key鍒楄〃鎵归噺鏌ヨ浜у搧淇℃伅
   *
   * @param productKeys 浜у搧Key鍒楄〃
   * @return 浜у搧淇℃伅鍒楄〃
   */
  List<IoTProductBO> selectProductNameByProductKeys(@Param("productKeys") List<String> productKeys);

  IoTProductBO selectTransportProtocol(@Param("productKey") String productKey);
}

