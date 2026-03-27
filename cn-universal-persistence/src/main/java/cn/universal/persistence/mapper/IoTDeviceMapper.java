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
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.dto.IoTDeviceMetadataBO;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.bo.IoTDeviceBO;
import cn.universal.persistence.entity.bo.IoTDeviceHistoryBO;
import cn.universal.persistence.entity.bo.IoTGwDeviceBO;
import cn.universal.persistence.entity.bo.NetworkBO;
import cn.universal.persistence.entity.vo.GwIoTDeviceVo;
import cn.universal.persistence.entity.vo.IoTDeviceCompanyVO;
import cn.universal.persistence.entity.vo.IoTDeviceCountVO;
import cn.universal.persistence.entity.vo.IoTDeviceModelVO;
import cn.universal.persistence.entity.vo.IoTDeviceVO;
import cn.universal.persistence.query.IoTAPIQuery;
import cn.universal.persistence.query.IoTDeviceQuery;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.ibatis.annotations.Param;

public interface IoTDeviceMapper extends BaseMapper<IoTDevice> {

  /**
   * deviceId 璁惧缂栧彿,extDeviceId 鎵╁睍璁惧缂栧彿,iotId 璁惧缁熶竴缂栧彿
   *
   * @param map
   * @return IoTDeviceDTO
   */
  IoTDeviceDTO selectIoTDeviceBO(Map<String, Object> map);

  /**
   * 鏌ヨ璁惧淇℃伅銆傚垎椤垫煡璇?   *
   * @param map deviceId 璁惧缂栧彿,extDeviceId 鎵╁睍璁惧缂栧彿,iotId 璁惧缁熶竴缂栧彿
   * @return IoTDeviceDTO
   */
  List<IoTDeviceDTO> selectDevInstanceBOV2List(Map<String, Object> map);

  /** 璁＄畻搴旂敤璁惧鏁伴噺 */
  List<IoTDeviceCountVO> countDevByApplication(String appUniqueId);

  /** 鏌ヨ璁惧鍏冩暟鎹?*/
  IoTDeviceMetadataBO selectDevMetadataBo(String iotId);

  List<IoTDevice> selectList(
      @Param("productKey") String productKey, @Param("start") int start, @Param("limit") int limit);

  List<IoTDevice> selectListByProductKey(@Param("productKey") String productKey);

  IoTDeviceVO apiDeviceInfo(IoTAPIQuery apiQuery);

  List<IoTDeviceVO> apiDeviceList(IoTAPIQuery apiQuery);

  /** 鏌ヨ璁惧 */
  public IoTDevice selectDevInstanceById(String id);

  /** 鏌ヨ璁惧鍒楄〃 */
  List<IoTDevice> selectDevInstanceList(
      @Param("ioTDevice") IoTDevice ioTDevice, @Param("unionId") String unionId);

  /** 鎸夌涓夋柟骞冲彴杩囨护鐨勮澶囧垪琛紙鏂版帴鍙ｄ笓鐢級 */
  List<IoTDevice> selectDevInstanceListByPlatform(
      @Param("ioTDevice") IoTDevice ioTDevice,
      @Param("thirdPlatform") String thirdPlatform,
      @Param("unionId") String unionId);

  List<IoTDevice> selectDevInstanceUnList(
      @Param("ioTDevice") IoTDevice ioTDevice, @Param("unionId") String unionId);

  List<IoTDevice> selectDevInstanceForExport(
      @Param("ioTDevice") IoTDevice ioTDevice, @Param("unionId") String unionId);

  /** 鏂板璁惧 */
  int insertDevInstance(IoTDevice ioTDevice);

  /** 淇敼璁惧 */
  int updateDevInstance(IoTDevice ioTDevice);

  int bindApp(@Param("id") String[] id, @Param("appUniqueId") String appUniqueId);

  /** 璁惧缁戝畾搴旂敤 */
  int apiBindApp(@Param("appUniqueId") String appUniqueId, @Param("iotId") String iotId);

  /** 璁惧搴旂敤瑙ｇ粦 */
  int apiUnBindApp(@Param("iotId") String iotId);

  /** 鍒犻櫎璁惧 */
  int deleteDevInstanceById(String id);

  /** 鎵归噺鍒犻櫎璁惧 */
  int deleteDevInstanceByIds(String[] ids);

  /** 鏍规嵁鍒嗙粍id鑾峰彇璁惧闆嗗悎 */
  List<IoTDevice> selectDevListByIds(String groupId);

  int selectDevByAppUniqueId(String[] id);

  /** 鏌ヨ鎵€浠ヨ澶囧瀷鍙?*/
  List<IoTDeviceCompanyVO> selectAllBySupportChild(
      @Param("supportChild") Boolean supportChild, @Param("apps") String apps);

  IoTDevice getOneByDeviceId(@Param("query") IoTDeviceQuery query);

  IoTDevice selectIoTDevice(
      @Param("productKey") String productKey, @Param("deviceId") String deviceId);

  IoTDevice getOneByIotId(@Param("query") IoTDeviceQuery query);

  /** 鏍规嵁浜у搧key鏌ュ瀷鍙烽厤缃?*/
  IoTDeviceModelVO getModelByProductKey(String productKey);

  List<IoTDevice> selectNotBindDevInstanceList(
      @Param("groupId") String groupId,
      @Param("dev") IoTDevice ioTDevice,
      @Param("unionId") String unionId);

  /**
   * 鏌ヨ婊¤冻绂荤嚎鏍囧噯鐨刣eviceId
   *
   * @param productKey 浜у搧鏍囪瘑
   * @param difference 鏃堕棿宸
   */
  List<String> selectOfflineThresholdIotIds(
      @Param("productKey") String productKey, @Param("difference") String difference);

  /** 閫夋嫨绂荤嚎鎽勫儚澶?*/
  List<IoTDevice> selectOfflineCamera(
      @Param("productKeyList") List<String> productKeyList,
      @Param("discardValue") Integer discardValue,
      @Param("status") Integer status,
      @Param("start") Integer start,
      @Param("limit") Integer limit);

  /** 鏌ヨ璁惧鍘嗗彶鎬绘暟 */
  public int selectDevInstanceHistory(IoTDeviceHistoryBO ioTDeviceHistoryBO);

  public int insertDevInstanceHistory(IoTDeviceHistoryBO ioTDeviceHistoryBO);

  /** 淇敼璁惧閰嶇疆瀛楁 */
  public int updateDevConfiguration(Map<String, String> map);

  List<IoTDeviceVO> selectFenceDevice(IoTDeviceBO ioTDeviceBO);

  List<IoTDevice> hikDeviceList(IoTAPIQuery apiQuery);

  void clearDevBindInfo(IoTDevice instance);

  List<IoTDevice> queryMileSightList(@Param("bo") NetworkBO bo);

  List<GwIoTDeviceVo> getGatewayDeviceList(@Param("bo") IoTGwDeviceBO bo);

  List<IoTDevice> selectDevInstanceListWithTags(
      @Param("ioTDevice") IoTDeviceBO ioTDevice, @Param("unionId") String unionId);

  List<IoTDevice> listByIds(String[] ids);

  List<IoTProduct> selectProductListInBatchFunction(
      @Param("applicationId") Long applicationId, @Param("unionId") String unionId);

  int checkIotIdUnique(@Param("iotId") String iotId);

  IoTDevice getOneByExtId(@Param("extId") String extId);

  /** 鏍规嵁productKey缁熻璁惧鏁伴噺 */
  int countByProductKey(String productKey);

  /** 鎵归噺鍒锋柊璁惧鏃ュ織锛屾洿鏂皁nline_time鍜宻tate锛屽垵濮嬪寲registry_time锛堝涓虹┖锛?*/
  void batchFlushLog(@Param("iotIds") Set<String> iotIds);

  /** 缁熻鎵€鏈夎澶囨€绘暟 */
  long countAllDevices();

  /** 缁熻鍦ㄧ嚎璁惧鎬绘暟 */
  long countOnlineDevices();

  /** 鏍规嵁鍒涘缓鑰呯粺璁¤澶囨€绘暟 */
  long countDevicesByCreator(@Param("creatorId") String creatorId);

  /** 鏍规嵁鍒涘缓鑰呯粺璁″湪绾胯澶囨€绘暟 */
  long countOnlineDevicesByCreator(@Param("creatorId") String creatorId);

  List<IoTDevice> selectSubDeviceByGw(
      @Param("gwProductKey") String gwProductKey, @Param("gwDeviceId") String gwDeviceId);

  /** 鏍规嵁缃戝叧璁惧鏌ヨ瀛愯澶囧叧绯?*/
  List<GwIoTDeviceVo> selectSubDeviceRelationByGw(
      @Param("gwProductKey") String gwProductKey, @Param("gwDeviceId") String gwDeviceId);
}

