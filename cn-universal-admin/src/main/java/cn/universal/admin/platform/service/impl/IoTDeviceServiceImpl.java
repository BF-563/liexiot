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

package cn.universal.admin.platform.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.admin.common.service.BaseServiceImpl;
import cn.universal.admin.platform.service.IIoTDeviceService;
import cn.universal.common.constant.IoTConstant.DeviceNode;
import cn.universal.common.constant.IoTConstant.DownCmd;
import cn.universal.common.domain.R;
import cn.universal.common.exception.BaseException;
import cn.universal.common.exception.IoTException;
import cn.universal.common.poi.ExcelTemplate;
import cn.universal.core.message.UnifiedDownlinkCommand;
import cn.universal.core.service.IoTDownlFactory;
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
import cn.universal.persistence.mapper.IoTDeviceFenceRelMapper;
import cn.universal.persistence.mapper.IoTDeviceMapper;
import cn.universal.persistence.mapper.IoTDeviceProtocolMapper;
import cn.universal.persistence.mapper.IoTDeviceShadowMapper;
import cn.universal.persistence.mapper.IoTDeviceTagsMapper;
import cn.universal.persistence.mapper.IoTProductMapper;
import cn.universal.security.utils.SecurityUtils;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.map.LinkedMap;
import org.apache.commons.lang.StringUtils;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * 璁惧Service涓氬姟灞傚鐞? *
 * @since 2025-12-24
 */
@Service
@Slf4j
public class IoTDeviceServiceImpl extends BaseServiceImpl implements IIoTDeviceService {

  @Resource private IoTDeviceMapper ioTDeviceMapper;
  @Resource private IoTProductMapper ioTProductMapper;

  @Resource private IoTDeviceProtocolMapper ioTDeviceProtocolMapper;

  @Resource private IoTDeviceShadowMapper ioTDeviceShadowMapper;

  @Resource private IoTDeviceTagsMapper ioTDeviceTagsMapper;

  @Resource private IoTDeviceFenceRelMapper ioTDeviceFenceRelMapper;

  @Override
  @Cacheable(cacheNames = "iot_dev_tag_group_name", key = "#iotId")
  public List<String> selectDevInstanceGroupName(String iotId) {
    return ioTDeviceTagsMapper.selectDevGroupName(iotId);
  }

  /**
   * 鏌ヨ璁惧
   *
   * @param id 璁惧涓婚敭
   * @return 璁惧
   */
  @Override
  public IoTDevice selectDevInstanceById(String id) {
    return checkSelf(id);
  }

  public IoTDevice checkSelf(String id) {
    IoTUser iotUser = queryIotUser(SecurityUtils.getUnionId());
    IoTDevice ioTDevice = ioTDeviceMapper.selectDevInstanceById(id);
    if (Objects.isNull(ioTDevice)) {
      throw new IoTException("璇ヨ澶囦笉瀛樺湪", 400);
    }
    if (!iotUser.isAdmin() && !ioTDevice.getCreatorId().equals(iotUser.getUnionId())) {
      throw new IoTException("浣犳棤鏉冩搷浣?);
    }

    if (ioTDevice.getCoordinate() != null) {
      ioTDevice.getParams().put("locationStr", ioTDevice.getCoordinate());
    }

    return ioTDevice;
  }

  /** 璁惧褰掑睘鍒ゆ柇 */
  public String ascription(String creatorId) {
    IoTUser iotUser = queryIotUser(SecurityUtils.getUnionId());
    if (!creatorId.equals(iotUser.getUnionId()) && !iotUser.isAdmin()) {
      throw new IoTException("鎮ㄦ病鏈夋潈闄愭搷浣滄璁惧锛?);
    }
    return iotUser.getUnionId();
  }

  /**
   * 鏌ヨ姣忎釜搴旂敤鐨勮澶囨暟閲?   *
   * @param appUniqueId 搴旂敤鍞竴鏍囪瘑
   */
  @Override
  public List<IoTDeviceCountVO> countDevByApplication(String appUniqueId) {
    return ioTDeviceMapper.countDevByApplication(appUniqueId);
  }

  /**
   * 鏌ヨ璁惧鍒楄〃
   *
   * @param ioTDevice 璁惧
   * @return 璁惧
   */
  @Override
  //  @DataScope(alias = "u", created = "d.creator_id")
  public List<IoTDevice> selectDevInstanceList(IoTDevice ioTDevice, IoTUser iotUser) {
    return ioTDeviceMapper.selectDevInstanceList(
        ioTDevice, iotUser.isAdmin() ? null : iotUser.getUnionId());
  }

  @Override
  public List<IoTDevice> selectDevInstanceListByPlatform(
      IoTDevice ioTDevice, IoTUser iotUser, String thirdPlatform) {
    return ioTDeviceMapper.selectDevInstanceListByPlatform(
        ioTDevice, thirdPlatform, iotUser.isAdmin() ? null : iotUser.getUnionId());
  }

  /**
   * 鏌ヨ璁惧鍒楄〃
   *
   * @param ioTDevice 璁惧
   * @return 璁惧
   */
  @Override
  //  @DataScope(alias = "u", created = "d.creator_id")
  public List<IoTDevice> selectDevInstanceUnList(IoTDevice ioTDevice, IoTUser iotUser) {
    return ioTDeviceMapper.selectDevInstanceUnList(ioTDevice, iotUser.getUnionId());
  }

  @Override
  public List<IoTDevice> selectDevInstanceForExport(IoTDevice ioTDevice, IoTUser iotUser) {
    return ioTDeviceMapper.selectDevInstanceForExport(
        ioTDevice, iotUser.isAdmin() ? null : iotUser.getUnionId());
  }

  @Override
  public ExcelTemplate importTemplateExcel(String productKey) {
    // 鏍规嵁produceKey鑾峰彇浜у搧
    IoTProduct ioTProduct = ioTProductMapper.getProductByProductKey(productKey);
    if (Objects.isNull(ioTProduct)) {
      throw new BaseException("娌℃湁鎵惧埌浜у搧");
    }
    JSONObject obj = JSONUtil.parseObj(ioTProduct.getThirdConfiguration());

    Map<String, String> headers = new LinkedMap<>();
    List<String> demoRow = new ArrayList<>();

    headers.put("deviceId", "璁惧搴忓垪鍙?);
    demoRow.add("310000000000000");

    headers.put("deviceName", "璁惧鍚嶇О");
    demoRow.add("妯℃嫙璁惧");

    headers.put("longitude", "缁忓害");
    demoRow.add("120.291842");

    headers.put("latitude", "绾害");
    demoRow.add("30.448014");

    //    headers.put("coordinate", "璁惧鍧愭爣");
    //    demoRow.add("120.291842,30.448014");

    headers.put("detail", "澶囨敞");
    demoRow.add("璇锋妸姝よ鍒犻櫎");

    if (obj.containsKey("customField")) {
      JSONArray customFieldArray = obj.getJSONArray("customField");
      if (CollectionUtil.isNotEmpty(customFieldArray)) {
        // 鑾峰彇鍏朵粬灞炴€?        for (int i = 1; i <= customFieldArray.size(); i++) {
          String customFieldValueOfId = getCustomFieldBykey(customFieldArray, "id", i - 1);
          headers.put(
              "otherParams." + customFieldValueOfId,
              obj.get("ext" + i + "Label").toString().replace("\"", ""));
        }
      }
    }
    if (ioTProduct.getDeviceNode().equals(DeviceNode.GATEWAY_SUB_DEVICE.name())) {
      headers.put("gwProductKey", "缃戝叧浜у搧ProductKey");
      demoRow.add("a900c81a4d544849a2b92a02b3548f16");
    }
    return new ExcelTemplate(headers, demoRow, "璁惧瀵煎叆");
  }

  @Override
  public List<GwIoTDeviceVo> selectGwIotDevices(IoTGwDeviceBO ioTGwDeviceBO) {
    IoTProduct subDeviceProduct =
        ioTProductMapper.getProductByProductKey(ioTGwDeviceBO.getProductKey());
    if (ObjectUtil.isNull(subDeviceProduct)
        || StrUtil.isBlank(subDeviceProduct.getGwProductKey())) {
      throw new IoTException("璇峰厛瀹屾垚缃戝叧缁戝畾");
    }
    ioTGwDeviceBO.setGwProductKey(subDeviceProduct.getGwProductKey());
    return ioTDeviceMapper.getGatewayDeviceList(ioTGwDeviceBO);
  }

  @Override
  public IoTDevice selectIoTDevice(String productKey, String deviceId) {
    return ioTDeviceMapper.selectIoTDevice(productKey, deviceId);
  }

  @Override
  public List<IoTDevice> selectDevInstanceListWithTags(IoTDeviceBO ioTDeviceBO, IoTUser iotUser) {
    return ioTDeviceMapper.selectDevInstanceListWithTags(
        ioTDeviceBO, iotUser.isAdmin() ? null : iotUser.getUnionId());
  }

  @Override
  public List<IoTProduct> selectProductListInBatchFunction(Long applicationId, IoTUser iotUser) {
    return ioTDeviceMapper.selectProductListInBatchFunction(
        applicationId, iotUser.isAdmin() ? null : iotUser.getUnionId());
  }

  /**
   * @param jsonArray -> customField鏁扮粍
   * @param index key: id 銆?name 銆乨escription
   */
  public String getCustomFieldBykey(JSONArray jsonArray, String key, int index) {
    return JSONUtil.parseObj(jsonArray.get(index)).get(key).toString().replace("\"", "");
  }

  // 瀵煎叆璁惧
  @Override
  public int importDevice(List<IoTDevice> devicesImport, IoTProduct ioTProduct, String deviceId) {
    validImportDevice(devicesImport);
    int successImportNum = 0;
    List<String> errorMsgs = new ArrayList<>();

    for (int i = 0; i < devicesImport.size(); i++) {
      try {
        IoTDevice instance = devicesImport.get(i);
        validImportDevice(instance, ioTProduct);
        IoTDeviceBO ioTDeviceBO = new IoTDeviceBO();
        BeanUtils.copyProperties(instance, ioTDeviceBO);
        ioTDeviceBO.setProductKey(ioTProduct.getProductKey());
        if (ioTDeviceBO.getOtherParams().containsKey("deviceKey")) {
          ioTDeviceBO.setSecretKey(ioTDeviceBO.getOtherParams().get("deviceKey").toString());
        }

        if (cn.universal.common.utils.StringUtils.isEmpty(ioTDeviceBO.getLatitude())) {
          ioTDeviceBO.setLatitude("44.61081");
        }
        if (cn.universal.common.utils.StringUtils.isEmpty(ioTDeviceBO.getLongitude())) {
          ioTDeviceBO.setLongitude("80.990372");
        }
        if (StrUtil.isNotBlank(deviceId)) {
          ioTDeviceBO.setGwProductKey(deviceId);
        }
        ioTDeviceBO.setCoordinate(ioTDeviceBO.getLongitude() + "," + ioTDeviceBO.getLatitude());
        R r = ((IIoTDeviceService) AopContext.currentProxy()).insertDevInstance(ioTDeviceBO);
        if (r.getMsg().equals("success") && r.getCode().equals(0)) {
          successImportNum++;
        } else {
          throw new BaseException(r.getMsg());
        }
      } catch (Exception e) {
        errorMsgs.add(String.format("绗?s琛屽鍏ユ姤閿?鍘熷洜銆?s銆?, i + 1, e.getMessage()));
      }
    }

    if (CollectionUtil.isNotEmpty(errorMsgs)) {
      throw new BaseException(StrUtil.join(",\n", errorMsgs));
    }
    return successImportNum;
  }

  private void validImportDevice(List<IoTDevice> devicesImport) {
    if (CollectionUtils.isEmpty(devicesImport)) {
      throw new BaseException("琛ㄦ牸鏁版嵁涓虹┖");
    }
    if (devicesImport.size() > 500) {
      throw new BaseException("瓒呰繃涓€娆℃渶澶у鍏ユ暟閲?00");
    }
  }

  private void validImportDevice(IoTDevice device, IoTProduct ioTProduct) {

    JSONObject jsonObject = JSONUtil.parseObj(ioTProduct.getThirdConfiguration());

    if (StringUtils.isEmpty(device.getDeviceName())) {
      throw new BaseException("璁惧鍚嶇О涓嶈兘涓虹┖");
    }
    if (StringUtils.isEmpty(device.getDeviceId())) {
      throw new BaseException("璁惧搴忓垪鍙蜂笉鑳戒负绌?);
    }
    if (jsonObject.containsKey("customField")) {
      // 鑾峰彇鍏朵粬灞炴€?      JSONArray customFieldArray = jsonObject.getJSONArray("customField");
      if (CollectionUtil.isNotEmpty(customFieldArray)) {
        for (int j = 0; j < customFieldArray.size(); j++) {
          String customFieldValueOfId = getCustomFieldBykey(customFieldArray, "id", j);
          String customFieldValueOfName = getCustomFieldBykey(customFieldArray, "name", j);
          Object obj = device.getOtherParams().get(customFieldValueOfId);
          if (Objects.isNull(obj) || Objects.toString(obj).trim().isEmpty()) {
            throw new BaseException(customFieldValueOfName + "涓嶈兘涓虹┖");
          }
        }
      }
    }
  }

  @Override
  @CacheEvict(
      cacheNames = {
        "iot_dev_instance_bo",
        "iot_dev_metadata_bo",
        "iot_dev_shadow_bo",
        "iot_dev_action",
        "selectDevCount",
        "iot_dev_product_list",
        "iot_product_device"
      },
      allEntries = true)
  public int bindApp(String ids, String appUniqueId) {
    String[] a = ids.split(",");
    return ioTDeviceMapper.bindApp(a, appUniqueId);
  }

  /**
   * 鏂板璁惧
   *
   * @param devInstancebo 璁惧
   * @return 缁撴灉
   */
  @Override
  public R insertDevInstance(IoTDeviceBO devInstancebo) {
    JSONObject downRequest = new JSONObject();

    // parentUnionId涓嶄负绌烘椂 璁や负璇ヨ处鍙锋槸瀛愯处鍙凤紝鎵€鏈夋搷浣滅殑鍒涘缓鑰呭潎璁句负鐖惰处鍙?    downRequest.set("appUnionId", queryIotUser(SecurityUtils.getUnionId()).getUnionId());
    // 浜у搧缂栧彿
    downRequest.set("productKey", devInstancebo.getProductKey());
    // 璁惧搴忓垪鍙?    downRequest.set("deviceId", devInstancebo.getDeviceId());
    // Lora瀵嗗寵
    downRequest.set("deviceKey", devInstancebo.getSecretKey());
    // 娣诲姞
    downRequest.set("cmd", DownCmd.DEV_ADD.name());
    // 璇存槑
    downRequest.set("detail", devInstancebo.getDetail());
    // 缃戝叧浜у搧ProductKey
    downRequest.set("gwProductKey", devInstancebo.getGwProductKey());
    downRequest.set("gwDeviceId", devInstancebo.getGwDeviceId());
    downRequest.set("extDeviceId", devInstancebo.getExtDeviceId());
    JSONObject ob = new JSONObject();
    // 璁惧瀹炰緥鍚嶇О
    ob.set("deviceName", devInstancebo.getDeviceName());
    // 璁惧搴忓垪鍙?    ob.set("imei", devInstancebo.getDeviceId());
    // 缁村害
    ob.set("latitude", devInstancebo.getLatitude());
    // 缁忓害
    ob.set("longitude", devInstancebo.getLongitude());
    // 瀛愯澶囧湴鍧€
    ob.set("slaveAddress", devInstancebo.getSlaveAddress());

    // 娣诲姞棰濆鍙傛暟
    for (Map.Entry<String, Object> entry : devInstancebo.getOtherParams().entrySet()) {
      ob.set(entry.getKey(), entry.getValue());
    }
    downRequest.set("data", ob);
    IoTProduct ioTProduct = ioTProductMapper.getProductByProductKey(devInstancebo.getProductKey());
    // 杞崲涓篣nifiedDownlinkCommand锛堜繚鎸佹墍鏈夊弬鏁帮級
    UnifiedDownlinkCommand command = UnifiedDownlinkCommand.fromJson(downRequest);
    return IoTDownlFactory.getIDown(ioTProduct.getThirdPlatform()).doAction(command);
  }

  /**
   * 淇敼璁惧
   *
   * @param devInstancebo 璁惧
   * @return 缁撴灉
   */
  @Override
  public R updateDevInstance(IoTDeviceBO devInstancebo) {
    IoTDevice ioTDevice = ioTDeviceMapper.selectByPrimaryKey(devInstancebo.getId());
    if (ioTDevice == null) {
      return R.error("璁惧涓嶅瓨鍦?);
    }
    String appUnionId = ascription(ioTDevice.getCreatorId());
    JSONObject downRequest = new JSONObject();
    downRequest.set("appUnionId", appUnionId);
    downRequest.set("productKey", ioTDevice.getProductKey());
    downRequest.set("deviceId", ioTDevice.getDeviceId());
    downRequest.set("detail", devInstancebo.getDetail());
    downRequest.set("slaveAddress", devInstancebo.getSlaveAddress());
    downRequest.set("cmd", DownCmd.DEV_UPDATE.name());
    JSONObject ob = new JSONObject();
    ob.set("deviceName", devInstancebo.getDeviceName());
    ob.set("latitude", devInstancebo.getLatitude());
    ob.set("slaveAddress", devInstancebo.getSlaveAddress());
    ob.set("longitude", devInstancebo.getLongitude());
    downRequest.set("data", ob);
    IoTProduct ioTProduct = ioTProductMapper.getProductByProductKey(devInstancebo.getProductKey());
    // 杞崲涓篣nifiedDownlinkCommand锛堜繚鎸佹墍鏈夊弬鏁帮級
    UnifiedDownlinkCommand command = UnifiedDownlinkCommand.fromJson(downRequest);
    return IoTDownlFactory.getIDown(ioTProduct.getThirdPlatform()).doAction(command);
  }

  /**
   * 鎵归噺鍒犻櫎璁惧
   *
   * @param ids 闇€瑕佸垹闄ょ殑璁惧涓婚敭
   * @return 缁撴灉
   */
  @Override
  @CacheEvict(
      cacheNames = {"iot_all_dev_product_list", "iot_dev_product_list"},
      allEntries = true)
  public R deleteDevInstanceByIds(String[] ids) {
    R result = new R();
    for (String id : ids) {
      IoTDevice ioTDevice = ioTDeviceMapper.selectDevInstanceById(id);
      String appUnionId = ascription(ioTDevice.getCreatorId());
      JSONObject downRequest = new JSONObject();
      downRequest.set("appUnionId", appUnionId);
      downRequest.set("productKey", ioTDevice.getProductKey());
      downRequest.set("deviceId", ioTDevice.getDeviceId());
      downRequest.set("gwProductKey", ioTDevice.getGwProductKey());
      downRequest.set("cmd", DownCmd.DEV_DEL.name());
      JSONObject ob = new JSONObject();
      downRequest.set("data", ob);
      IoTProduct ioTProduct = ioTProductMapper.getProductByProductKey(ioTDevice.getProductKey());
      // 杞崲涓篣nifiedDownlinkCommand锛堜繚鎸佹墍鏈夊弬鏁帮級
      UnifiedDownlinkCommand command = UnifiedDownlinkCommand.fromJson(downRequest);
      result = IoTDownlFactory.getIDown(ioTProduct.getThirdPlatform()).doAction(command);
      if (!result.getCode().equals(0)) {
        return R.error("璁惧鍚嶇О: " + ioTDevice.getDeviceName() + " 鍒犻櫎澶辫触锛屽師鍥? " + result.getMsg());
      }
      ioTDeviceFenceRelMapper.deleteFenceInstance(ioTDevice.getIotId());
    }
    return R.ok("鍒犻櫎鎴愬姛");
  }

  /**
   * 鍒犻櫎璁惧淇℃伅
   *
   * @param id 璁惧涓婚敭
   * @return 缁撴灉
   */
  @Override
  @CacheEvict(
      cacheNames = {"iot_all_dev_product_list", "iot_dev_product_list"},
      allEntries = true)
  public R deleteDevInstanceById(String id) {
    IoTDevice ioTDevice = ioTDeviceMapper.selectDevInstanceById(id);
    String appUnionId = ascription(ioTDevice.getCreatorId());
    JSONObject downRequest = new JSONObject();
    downRequest.set("appUnionId", appUnionId);
    downRequest.set("productKey", ioTDevice.getProductKey());
    downRequest.set("deviceId", ioTDevice.getDeviceId());
    downRequest.set("cmd", DownCmd.DEV_DEL.name());
    JSONObject ob = new JSONObject();
    downRequest.set("data", ob);
    IoTProduct ioTProduct = ioTProductMapper.getProductByProductKey(ioTDevice.getProductKey());
    // 杞崲涓篣nifiedDownlinkCommand锛堜繚鎸佹墍鏈夊弬鏁帮級
    UnifiedDownlinkCommand command = UnifiedDownlinkCommand.fromJson(downRequest);
    return IoTDownlFactory.getIDown(ioTProduct.getThirdPlatform()).doAction(command);
  }

  /**
   * 鏍规嵁搴旂敤id鏌ユ壘璁惧
   *
   * @param ids 璁惧涓婚敭
   * @return 缁撴灉
   */
  @Override
  public int selectDevByAppUniqueId(String[] ids) {
    return ioTDeviceMapper.selectDevByAppUniqueId(ids);
  }

  /**
   * 鏌ヨ鎵€浠ヨ澶囧瀷鍙?   *
   * @param supportChild 绛変簬true 鏌ヨ鏀寔瀛愯澶囩殑鍨嬪彿
   * @return 璁惧鍨嬪彿
   */
  @Override
  public List<IoTDeviceCompanyVO> queryAllBySupportChild(Boolean supportChild, String apps) {
    return ioTDeviceMapper.selectAllBySupportChild(supportChild, apps);
  }

  /**
   * 鏌ヨ鎵€浠ヨ澶囧瀷鍙?   *
   * @return 璁惧褰卞瓙
   */
  @Override
  public IoTDeviceShadow getDeviceShadow(String iotId) {
    return ioTDeviceShadowMapper.getDeviceShadow(iotId);
  }

  /** 璁惧涓嬪彂 */
  @Override
  public R iotFunctionsDown(String productKey, String downRequest) {
    JSONObject jsonObject = JSONUtil.parseObj(downRequest);
    String deviceId = jsonObject.getStr("deviceId");
    IoTDevice ioTDeviceBo = ioTDeviceMapper.selectIoTDevice(productKey, deviceId);
    if (ioTDeviceBo == null) {
      return R.error("璁惧涓嶅瓨鍦?);
    }
    if (ObjectUtil.isNotNull(ioTDeviceBo)) {
      ascription(ioTDeviceBo.getCreatorId());
    }

    IoTProduct ioTProduct = ioTProductMapper.getProductByProductKey(productKey);
    // 杞崲涓篣nifiedDownlinkCommand锛堜繚鎸佹墍鏈夊弬鏁帮級
    UnifiedDownlinkCommand command = UnifiedDownlinkCommand.fromJson(JSONUtil.parseObj(downRequest));
    R result = IoTDownlFactory.getIDown(ioTProduct.getThirdPlatform()).doAction(command);
    return result;
  }

  /** 鏍规嵁浜у搧key鏌ュ瀷鍙烽厤缃?*/
  @Override
  public IoTDeviceModelVO getModelByProductKey(String productKey) {
    return ioTDeviceMapper.getModelByProductKey(productKey);
  }

  @Override
  public List<IoTDevice> selectNotBindDevInstanceList(
      String groupId, IoTDevice ioTDevice, IoTUser iotUser) {
    return ioTDeviceMapper.selectNotBindDevInstanceList(
        groupId, ioTDevice, iotUser.isAdmin() ? null : iotUser.getUnionId());
  }

  @Override
  public Page<IoTDeviceVO> selectFenceDevice(IoTDeviceBO ioTDeviceBO, int page, int size) {
    Page<IoTDeviceVO> p = PageHelper.startPage(page, size);
    List<IoTDeviceVO> ioTDeviceVOList = ioTDeviceMapper.selectFenceDevice(ioTDeviceBO);
    return p;
  }

  @Override
  public List<GwIoTDeviceVo> selectSubDeviceRelationByGw(String gwProductKey, String gwDeviceId) {
    return ioTDeviceMapper.selectSubDeviceRelationByGw(gwProductKey, gwDeviceId);
  }
}

