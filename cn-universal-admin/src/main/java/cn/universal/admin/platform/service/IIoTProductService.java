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

import cn.universal.common.constant.IoTConstant.TcpFlushType;
import cn.universal.persistence.entity.IoTDeviceEvents;
import cn.universal.persistence.entity.IoTDeviceFunction;
import cn.universal.persistence.entity.IoTDeviceProperties;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.bo.IoTProductBO;
import cn.universal.persistence.entity.bo.IoTProductImportBO;
import cn.universal.persistence.entity.vo.IoTDeviceModelVO;
import cn.universal.persistence.entity.vo.IoTProductExportVO;
import cn.universal.persistence.entity.vo.IoTProductVO;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.persistence.query.IoTProductQuery;
import java.util.List;
import java.util.Map;

/**
 * 璁惧浜у搧Service鎺ュ彛
 *
 * @since 2025-12-24
 */
public interface IIoTProductService {

  /**
   * 鏌ヨ璁惧浜у搧
   *
   * @param id 璁惧浜у搧涓婚敭
   * @return 璁惧浜у搧
   */
  IoTProductVO selectDevProductById(String id);

  /**
   * 鏌ヨ璁惧浜у搧鍒楄〃
   *
   * @param ioTProduct 璁惧浜у搧
   * @return 璁惧浜у搧闆嗗悎
   */
  List<IoTProduct> selectDevProductList(IoTProduct ioTProduct);

  /**
   * 鏌ヨ璁惧浜у搧鍒楄〃
   *
   * @param ioTProductQuery 璁惧浜у搧QU
   * @return 璁惧浜у搧闆嗗悎
   */
  List<IoTProduct> selectDevProductV2List(IoTProductQuery ioTProductQuery);

  /**
   * 鏌ヨ璁惧浜у搧鍒楄〃V3,鍗曡〃
   *
   * @param ioTProductQuery 璁惧浜у搧QU
   * @return 璁惧浜у搧闆嗗悎
   */
  List<IoTProductVO> selectDevProductV3List(IoTProductQuery ioTProductQuery);

  /**
   * 鏌ヨ璁惧浜у搧鍒楄〃V4,鍗曡〃
   *
   * @param ioTProductQuery 璁惧浜у搧QU
   * @return 璁惧浜у搧闆嗗悎
   */
  List<IoTProductVO> selectDevProductV4List(IoTProductQuery ioTProductQuery);

  /**
   * 鎼滅储褰撳墠鏉′欢涓嬩骇鍝佺殑鎵€鏈夊瓧娈?   *
   * @param ioTProductQuery 璁惧浜у搧QU
   * @return 璁惧浜у搧闆嗗悎
   */
  List<IoTProductExportVO> selectAllDevProductV2List(IoTProductQuery ioTProductQuery);

  /**
   * 鏂板璁惧浜у搧
   *
   * @param ioTProduct 璁惧浜у搧
   * @return 缁撴灉
   */
  int insertDevProduct(IoTProduct ioTProduct);

  /**
   * 鏂板璁惧浜у搧
   *
   * @param ioTProductList 璁惧浜у搧鍒楄〃
   * @return 缁撴灉
   */
  int insertList(List<IoTProduct> ioTProductList);

  /** 鎵归噺瀵煎叆 */
  String importProduct(List<IoTProductImportBO> ioTProductImportBOS, String unionId);

  /** 瀵煎嚭浜у搧瀹屾暣鍖咃紙鍖呭惈鍗忚銆佺綉缁滈厤缃€佺墿妯″瀷锛?*/
  List<cn.universal.persistence.entity.dto.ProductExportPackageDTO> exportProductPackages(
      IoTProductQuery query);

  /** 瀵煎叆浜у搧瀹屾暣鍖?*/
  String importProductPackages(
      List<cn.universal.persistence.entity.dto.ProductExportPackageDTO> packages, String unionId);

  /**
   * 淇敼璁惧浜у搧
   *
   * @param ioTProduct 璁惧浜у搧
   * @return 缁撴灉
   */
  int updateDevProduct(IoTProduct ioTProduct);

  /**
   * 淇敼缃戠粶淇℃伅
   *
   * @param id
   * @param networkUnionId
   * @return
   */
  int updateNetworkUnionId(Long id, String networkUnionId);

  /**
   * 鎵归噺鍒犻櫎璁惧浜у搧
   *
   * @param ids 闇€瑕佸垹闄ょ殑璁惧浜у搧涓婚敭闆嗗悎
   * @return 缁撴灉
   */
  int deleteDevProductByIds(String[] ids);

  /**
   * 鍒犻櫎璁惧浜у搧淇℃伅
   *
   * @param id 璁惧浜у搧涓婚敭
   * @return 缁撴灉
   */
  int deleteDevProductById(String id);

  /** 淇敼浜у搧閰嶇疆淇℃伅 */
  int updateDevProductConfig(IoTProductVO devProduct);

  /**
   * 鏌ヨ璁惧浜у搧鐗╂ā鍨嬪睘鎬у垪琛?   *
   * @return 璁惧浜у搧鐗╂ā鍨嬪睘鎬ч泦鍚?   */
  List<IoTDeviceProperties> selectDevProperties(String Id);

  /**
   * 鏌ヨ璁惧浜у搧鐗╂ā鍨嬩簨浠跺垪琛?   *
   * @return 璁惧浜у搧鐗╂ā鍨嬩簨浠堕泦鍚?   */
  List<IoTDeviceEvents> selectDevEvents(String Id);

  /**
   * 鏌ヨ璁惧浜у搧鐗╂ā鍨嬫柟娉曞垪琛?   *
   * @return 璁惧浜у搧鐗╂ā鍨嬫柟娉曢泦鍚?   */
  List<IoTDeviceFunction> selectDevFunctions(String Id);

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

  String getMetadataProductKey(String productKey);

  Map<String, Integer> countDevNumberByProductKey(String unionId);

  AjaxResult<IoTProduct> selectIoTProductByKey(String key);

  AjaxResult<List<IoTProduct>> selectGatewaySubProductsByKey(String gwProductKey);

  int updateDevProductOtherConfig(String otherConfig);

  int updateDevProductStoreConfig(IoTProductVO storeConfig);

  void flushNettyServer(String config, String productKey, TcpFlushType type);

  List<IoTProductVO> selectDevProductAllList();

  List<IoTProductVO> getGatewayList();

  List<IoTProductVO> getGatewaySubDeviceList(String productKey);

  /** 缁戝畾璇佷功鍒颁骇鍝侊紙灏唖slKey鍜宻sl=true鍐欏叆configuration锛?*/
  int bindCertificate(String productKey, String sslKey);

  /** 瑙ｇ粦璇佷功锛堝皢ssl=false, sslKey璁剧┖锛?*/
  int unbindCertificate(String productKey);
}

