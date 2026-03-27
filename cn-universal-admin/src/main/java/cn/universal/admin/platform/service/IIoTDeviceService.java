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

import cn.universal.common.domain.R;
import cn.universal.common.poi.ExcelTemplate;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.IoTDeviceShadow;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.bo.IoTDeviceBO;
import cn.universal.persistence.entity.bo.IoTGwDeviceBO;
import cn.universal.persistence.entity.vo.GwIoTDeviceVo;
import cn.universal.persistence.entity.vo.IoTDeviceCompanyVO;
import cn.universal.persistence.entity.vo.IoTDeviceCountVO;
import cn.universal.persistence.entity.vo.IoTDeviceModelVO;
import cn.universal.persistence.entity.vo.IoTDeviceVO;
import com.github.pagehelper.Page;
import java.util.List;

/**
 * 璁惧Service鎺ュ彛
 *
 * @since 2025-12-24
 */
public interface IIoTDeviceService {

  /**
   * 鏌ヨ璁惧鍒嗙粍
   *
   * @param iotId iotId
   */
  List<String> selectDevInstanceGroupName(String iotId);

  /**
   * 鏌ヨ璁惧
   *
   * @param id 璁惧涓婚敭
   * @return 璁惧
   */
  public IoTDevice selectDevInstanceById(String id);

  List<IoTDeviceCountVO> countDevByApplication(String appUniqueId);

  /**
   * 鏌ヨ璁惧鍒楄〃
   *
   * @param ioTDevice 璁惧
   * @return 璁惧闆嗗悎
   */
  public List<IoTDevice> selectDevInstanceList(IoTDevice ioTDevice, IoTUser iotUser);

  public List<IoTDevice> selectDevInstanceUnList(IoTDevice ioTDevice, IoTUser iotUser);

  /** 瀵煎嚭 */
  List<IoTDevice> selectDevInstanceForExport(IoTDevice ioTDevice, IoTUser iotUser);

  /** 璁惧鎵归噺瀵煎叆 */
  public int importDevice(List<IoTDevice> devicesImport, IoTProduct ioTProduct, String deviceId);

  // 璁惧搴旂敤缁戝畾
  int bindApp(String ids, String appUniqueId);

  /**
   * 鏂板璁惧
   *
   * @param devInstancebo 璁惧
   * @return 缁撴灉
   */
  public R insertDevInstance(IoTDeviceBO devInstancebo);

  /**
   * 淇敼璁惧
   *
   * @param devInstancebo 璁惧
   * @return 缁撴灉
   */
  public R updateDevInstance(IoTDeviceBO devInstancebo);

  /**
   * 鎵归噺鍒犻櫎璁惧
   *
   * @param ids 闇€瑕佸垹闄ょ殑璁惧涓婚敭闆嗗悎
   * @return 缁撴灉
   */
  public R deleteDevInstanceByIds(String[] ids);

  /**
   * 鍒犻櫎璁惧淇℃伅
   *
   * @param id 璁惧涓婚敭
   * @return 缁撴灉
   */
  public R deleteDevInstanceById(String id);

  /** 鏍规嵁搴旂敤id鏌ユ壘璁惧 */
  public int selectDevByAppUniqueId(String[] ids);

  /**
   * 鏌ヨ鎵€浠ヨ澶囧瀷鍙?   *
   * @param supportChild 绛変簬true 鏌ヨ鏀寔瀛愯澶囩殑鍨嬪彿
   * @return 璁惧鍨嬪彿
   */
  List<IoTDeviceCompanyVO> queryAllBySupportChild(Boolean supportChild, String apps);

  /**
   * 鏌ヨ鎵€浠ヨ澶囧瀷鍙?   *
   * @return 璁惧褰卞瓙
   */
  IoTDeviceShadow getDeviceShadow(String id);

  /**
   * 璁惧涓嬪彂
   *
   * @param productKey 浜у搧key
   * @param downRequest 涓嬪彂鍐呭
   * @return 缁撴灉
   */
  public R iotFunctionsDown(String productKey, String downRequest);

  /**
   * 鏍规嵁浜у搧key鏌ュ瀷鍙烽厤缃?   *
   * @param productKey 浜у搧key
   * @return 缁撴灉
   */
  public IoTDeviceModelVO getModelByProductKey(String productKey);

  List<IoTDevice> selectNotBindDevInstanceList(
      String groupId, IoTDevice ioTDevice, IoTUser iotUser);

  Page<IoTDeviceVO> selectFenceDevice(IoTDeviceBO ioTDeviceBO, int page, int size);

  ExcelTemplate importTemplateExcel(String productKey);

  List<GwIoTDeviceVo> selectGwIotDevices(IoTGwDeviceBO bo);

  IoTDevice selectIoTDevice(String productKey, String deviceId);

  List<IoTDevice> selectDevInstanceListWithTags(IoTDeviceBO ioTDeviceBO, IoTUser iotUser);

  List<IoTProduct> selectProductListInBatchFunction(Long applicationId, IoTUser iotUser);

  /** 鏂帮細鎸夌涓夋柟骞冲彴杩囨护璁惧鍒楄〃锛堜笉褰卞搷鏃ф帴鍙ｏ級 */
  List<IoTDevice> selectDevInstanceListByPlatform(
      IoTDevice ioTDevice, IoTUser iotUser, String thirdPlatform);

  /** 鏍规嵁缃戝叧璁惧鏌ヨ瀛愯澶囧叧绯?*/
  List<GwIoTDeviceVo> selectSubDeviceRelationByGw(String gwProductKey, String gwDeviceId);
}

