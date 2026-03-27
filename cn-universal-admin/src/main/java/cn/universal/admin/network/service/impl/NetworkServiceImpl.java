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

package cn.universal.admin.network.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.admin.network.service.INetworkService;
import cn.universal.admin.network.utils.NetworkTypeUtil;
import cn.universal.common.constant.IoTConstant.DownCmd;
import cn.universal.common.constant.NetworkTypeConstants;
import cn.universal.common.domain.R;
import cn.universal.common.enums.NetworkType;
import cn.universal.common.exception.IoTException;
import cn.universal.core.message.UnifiedDownlinkCommand;
import cn.universal.core.service.IoTDownlFactory;
import cn.universal.dm.device.service.protocol.ProtocolClusterService;
import cn.universal.dm.device.service.protocol.ProtocolServerManager;
import cn.universal.mqtt.protocol.third.ThirdMQTTServerManager;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.Network;
import cn.universal.persistence.entity.bo.IoTDeviceBO;
import cn.universal.persistence.entity.bo.IoTProductBO;
import cn.universal.persistence.entity.bo.NetworkBO;
import cn.universal.persistence.entity.vo.IoTProductVO;
import cn.universal.persistence.entity.vo.NetworkVO;
import cn.universal.persistence.mapper.IoTDeviceFenceRelMapper;
import cn.universal.persistence.mapper.IoTDeviceMapper;
import cn.universal.persistence.mapper.IoTProductMapper;
import cn.universal.persistence.mapper.NetworkMapper;
import cn.universal.persistence.query.NetworkQuery;
import cn.universal.security.utils.SecurityUtils;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import jakarta.annotation.Resource;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

/**
 * 缃戠粶缁勪欢Service瀹炵幇绫? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j
@Service
public class NetworkServiceImpl implements INetworkService {

  @Resource private NetworkMapper networkMapper;
  @Resource private IoTDeviceMapper ioTDeviceMapper;
  @Resource private IoTProductMapper ioTProductMapper;
  @Resource private IoTDeviceFenceRelMapper ioTDeviceFenceRelMapper;

  // 鐩存帴娉ㄥ叆 TCP 鍜?MQTT 鏈嶅姟
  @Qualifier("tcpClusterService")
  @Autowired(required = false)
  private ProtocolClusterService tcpClusterService;

  @Autowired(required = false)
  private ProtocolServerManager tcpServerManager;

  @Qualifier("udpClusterService")
  @Autowired(required = false)
  private ProtocolClusterService udpClusterService;

  @Autowired(required = false)
  private ThirdMQTTServerManager mqttServerManager;

  @Override
  public boolean del(String productKey) {
    Example ex = new Example(Network.class);
    ex.createCriteria().andEqualTo("productKey", productKey);
    return networkMapper.deleteByExample(ex) > 0;
  }

  @Override
  public List<NetworkVO> selectNetworkList(NetworkBO bo) {
    return networkMapper.selectNetworkListV1(bo);
  }

  @Override
  public List<IoTDevice> queryMileSightList(NetworkBO bo) {
    return ioTDeviceMapper.queryMileSightList(bo);
  }

  @Override
  public R insertDevInstance(IoTDeviceBO devInstancebo) {
    JSONObject downObj = new JSONObject();
    // 棰勬坊鍔犲綊灞炰负绌?    downObj.set("appUnionId", "");
    // 浜у搧缂栧彿
    downObj.set("productKey", devInstancebo.getProductKey());
    // 璁惧搴忓垪鍙?    downObj.set("deviceId", devInstancebo.getDeviceId());
    // Lora瀵嗗寵
    downObj.set("deviceKey", devInstancebo.getSecretKey());
    // 娣诲姞
    downObj.set("cmd", DownCmd.DEV_ADD.name());
    // 璇存槑
    downObj.set("detail", devInstancebo.getDetail());
    JSONObject ob = new JSONObject();
    // 璁惧瀹炰緥鍚嶇О
    ob.set("deviceName", devInstancebo.getDeviceName());
    // 璁惧搴忓垪鍙?    ob.set("imei", devInstancebo.getDeviceId());
    // 缁村害
    ob.set("latitude", devInstancebo.getLatitude());
    // 缁忓害
    ob.set("longitude", devInstancebo.getLongitude());
    // 娣诲姞棰濆鍙傛暟
    for (Map.Entry<String, Object> entry : devInstancebo.getOtherParams().entrySet()) {
      ob.set(entry.getKey(), entry.getValue());
    }
    downObj.set("data", ob);
    IoTProduct ioTProduct = ioTProductMapper.getProductByProductKey(devInstancebo.getProductKey());
    // 杞崲涓篣nifiedDownlinkCommand锛堜繚鎸佹墍鏈夊弬鏁帮級
    UnifiedDownlinkCommand command = UnifiedDownlinkCommand.fromJson(downObj);
    return IoTDownlFactory.getIDown(ioTProduct.getThirdPlatform()).doAction(command);
  }

  @Override
  public R deleteDevInstanceByIds(String[] ids) {
    R result = new R();
    // 鑾峰彇缃戝叧eui
    String id1 = ids[0];
    IoTDevice ioTDevice1 = ioTDeviceMapper.selectDevInstanceById(id1);
    String gatewayEUI = JSONUtil.parseObj(ioTDevice1.getConfiguration()).getStr("gatewayEUI");
    if (StrUtil.isBlank(gatewayEUI)) {
      return R.error("鍒犻櫎澶辫触锛岀己灏戠綉鍏矱UI");
    }
    for (String id : ids) {
      IoTDevice ioTDevice = ioTDeviceMapper.selectDevInstanceById(id);
      JSONObject downRequest = new JSONObject();
      downRequest.set("appUnionId", "");
      downRequest.set("productKey", ioTDevice.getProductKey());
      downRequest.set("deviceId", ioTDevice.getDeviceId());
      downRequest.set("cmd", DownCmd.DEV_DEL.name());
      JSONObject ob = new JSONObject();
      ob.set("gatewayEUI", gatewayEUI);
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

  @Override
  public List<NetworkBO> selectNetworkList(NetworkQuery query) {
    // 楠岃瘉绫诲瀷鍙傛暟
    // 濡傛灉type鍙傛暟涓嶄负绌猴紝灏嗗叾杞崲涓簍ypes鍒楄〃
    if (StrUtil.isNotBlank(query.getType())) {
      List<String> types = NetworkTypeUtil.parseTypes(query.getType());

      // 楠岃瘉鎵€鏈夌被鍨嬫槸鍚︽湁鏁?      if (!NetworkTypeUtil.isValidTypes(types)) {
        List<String> invalidTypes = NetworkTypeUtil.getInvalidTypes(types);
        throw new IoTException("鏃犳晥鐨勭綉缁滅被鍨? " + String.join(", ", invalidTypes));
      }
      // 璁剧疆types鍒楄〃锛屾竻绌簍ype瀛楁
      query.setTypes(types);
      query.setType(null);
    }
    // 璁＄畻鍒嗛〉鍙傛暟
    Page<IoTProductVO> page = PageHelper.startPage(query.getPageNum(), query.getPageSize());
    List<NetworkBO> list = networkMapper.selectNetworkList(query);
    for (NetworkBO bo : list) {
      // 鍚敤/鍋滅敤鐘舵€?      bo.setEnableName(Boolean.TRUE.equals(bo.getState()) ? "宸插惎鐢? : "宸插仠鐢?);
      // 瀹為檯杩愯鐘舵€?      String type = bo.getType();
      String productKey = bo.getProductKey();
      String unionId = bo.getUnionId();
      if (NetworkType.TCP_CLIENT.getId().equals(type)
          || NetworkType.TCP_SERVER.getId().equals(type)) {
        if (tcpClusterService != null && tcpServerManager != null) {
          Object serverInstance = tcpServerManager.getServerInstance(productKey);
          if (serverInstance != null && tcpServerManager.isAlive(serverInstance)) {
            bo.setStateName("宸插惎鍔?);
            bo.setRunning(Boolean.TRUE);
          } else {
            bo.setStateName("鏈惎鍔?);
            bo.setRunning(Boolean.FALSE);
          }
        } else {
          bo.setStateName("鏈惎鍔?);
          bo.setRunning(Boolean.FALSE);
        }
        // 鏌ュ嚭鍝簺TCP-Server缁戝畾浜嗕骇鍝?        if (NetworkType.TCP_SERVER.getId().equals(type)) {
          IoTProductBO ioTProductBO =
              ioTProductMapper.selectTcpProductsUseNetwork(bo.getProductKey());
          bo.setBindTcpServerProductCount(ioTProductBO == null ? 0 : 1);
          bo.setBindTcpServerProducts(ioTProductBO);
        }

      } else if (NetworkType.MQTT_CLIENT.getId().equals(type)
          || NetworkType.MQTT_SERVER.getId().equals(type)) {
        List<IoTProductBO> ioTProductBOS = ioTProductMapper.selectMqttProductsUseNetwork(unionId);
        bo.setBindMqttServerProductCount(CollUtil.size(ioTProductBOS));
        bo.setBindMqttServerProducts(ioTProductBOS);
        if (mqttServerManager != null && mqttServerManager.isConnected(unionId)) {
          bo.setStateName("宸插惎鍔?);
          bo.setRunning(Boolean.TRUE);
        } else {
          bo.setStateName("鏈惎鍔?);
          bo.setRunning(Boolean.FALSE);
        }
      } else if (NetworkType.UDP.getId().equals(type)) {
        if (udpClusterService != null && udpClusterService.isProductServerAlive(productKey)) {
          bo.setStateName("宸插惎鍔?);
          bo.setRunning(Boolean.TRUE);
        } else {
          bo.setStateName("鏈惎鍔?);
          bo.setRunning(Boolean.FALSE);
        }
      } else {
        bo.setStateName("鏈煡");
        bo.setRunning(Boolean.FALSE);
      }
    }
    return list;
  }

  @Override
  public NetworkVO selectNetworkById(Integer id) {
    Network network = networkMapper.selectNetworkById(id);
    if (network == null) {
      return null;
    }
    NetworkVO vo = new NetworkVO();
    // 澶嶅埗鍩烘湰灞炴€?    vo.setId(network.getId());
    vo.setType(network.getType());
    vo.setUnionId(network.getUnionId());
    vo.setProductKey(network.getProductKey());
    vo.setName(network.getName());
    vo.setDescription(network.getDescription());
    vo.setCreateDate(network.getCreateDate());
    vo.setCreateUser(network.getCreateUser());
    vo.setState(network.getState());
    vo.setConfiguration(network.getConfiguration());
    // 绫诲瀷鍚嶇О
    switch (network.getType()) {
      case NetworkTypeConstants.TCP_CLIENT:
        vo.setTypeName(NetworkType.TCP_CLIENT.getDescription());
        break;
      case NetworkTypeConstants.TCP_SERVER:
        vo.setTypeName(NetworkType.TCP_SERVER.getDescription());
        break;
      case NetworkTypeConstants.MQTT_CLIENT:
        vo.setTypeName(NetworkType.MQTT_CLIENT.getDescription());
        break;
      case NetworkTypeConstants.MQTT_SERVER:
        vo.setTypeName(NetworkType.MQTT_SERVER.getDescription());
        break;
      case NetworkTypeConstants.UDP:
        vo.setTypeName(NetworkType.UDP.getDescription());
        break;
      default:
        vo.setTypeName(network.getType());
    }
    // 鍚敤/鍋滅敤鐘舵€?    vo.setEnableName(Boolean.TRUE.equals(network.getState()) ? "宸插惎鐢? : "宸插仠鐢?);
    // 瀹為檯杩愯鐘舵€佸拰缁戝畾浜у搧
    String type = network.getType();
    String productKey = network.getProductKey();
    String unionId = network.getUnionId();
    if (NetworkType.TCP_CLIENT.getId().equals(type)
        || NetworkType.TCP_SERVER.getId().equals(type)) {
      if (tcpClusterService != null && tcpServerManager != null) {
        Object serverInstance = tcpServerManager.getServerInstance(productKey);
        if (serverInstance != null && tcpServerManager.isAlive(serverInstance)) {
          vo.setStateName("宸插惎鍔?);
          vo.setRunning(Boolean.TRUE);
        } else {
          vo.setStateName("鏈惎鍔?);
          vo.setRunning(Boolean.FALSE);
        }
      } else {
        vo.setStateName("鏈惎鍔?);
        vo.setRunning(Boolean.FALSE);
      }
      // TCP绫诲瀷鏌ヨ缁戝畾浜у搧
      if (NetworkType.TCP_SERVER.getId().equals(type)) {
        IoTProductBO ioTProductBO =
            ioTProductMapper.selectTcpProductsUseNetwork(productKey);
        vo.setBindTcpServerProductCount(ioTProductBO == null ? 0 : 1);
        vo.setBindTcpServerProducts(ioTProductBO);
      }

      } else if (NetworkType.MQTT_CLIENT.getId().equals(type)
          || NetworkType.MQTT_SERVER.getId().equals(type)) {
        // 鏌ヨMQTT缁戝畾浜у搧
        List<IoTProductBO> ioTProductBOS = ioTProductMapper.selectMqttProductsUseNetwork(unionId);
        vo.setBindMqttServerProductCount(CollUtil.size(ioTProductBOS));
        vo.setBindMqttServerProducts(ioTProductBOS);
        // 鏌ヨ杩愯鐘舵€?        if (mqttServerManager != null && mqttServerManager.isConnected(unionId)) {
          vo.setStateName("宸插惎鍔?);
          vo.setRunning(Boolean.TRUE);
        } else {
          vo.setStateName("鏈惎鍔?);
          vo.setRunning(Boolean.FALSE);
        }
      } else if (NetworkType.UDP.getId().equals(type)) {
      if (udpClusterService != null && udpClusterService.isProductServerAlive(productKey)) {
        vo.setStateName("宸插惎鍔?);
        vo.setRunning(Boolean.TRUE);
      } else {
        vo.setStateName("鏈惎鍔?);
        vo.setRunning(Boolean.FALSE);
      }
    } else {
      vo.setStateName("鏈煡");
      vo.setRunning(Boolean.FALSE);
    }
    return vo;
  }

  /** 妫€鏌ョ鍙ｆ槸鍚﹁鍗犵敤鎴栦负甯哥敤绔彛 */
  private void checkPortAvailable(Network network, boolean isUpdate) {
    if (StrUtil.isBlank(network.getConfiguration())) {
      return;
    }
    JSONObject config = JSONUtil.parseObj(network.getConfiguration());
    Integer port = config.getInt("port");
    if (port == null) {
      return;
    }
    // 甯哥敤绔彛
    Set<Integer> commonPorts = new HashSet<>();
    int[] arr = {
      80, 443, 3306, 6379, 8080, 22, 21, 25, 53, 123, 1521, 5432, 8888, 9000, 5000, 7001, 27017
    };
    for (int p : arr) {
      commonPorts.add(p);
    }
    if (commonPorts.contains(port)) {
      throw new RuntimeException("绔彛 " + port + " 涓哄父鐢ㄧ鍙ｏ紝绂佹浣跨敤");
    }
    // 妫€鏌ユ暟鎹簱鏄惁琚崰鐢?    Integer excludeId = isUpdate ? network.getId() : null;
    int count = networkMapper.selectTcpNetworkByPortCount(port, excludeId);
    if (count > 0) {
      throw new RuntimeException("绔彛 " + port + " 宸茶鍏朵粬缃戠粶缁勪欢鍗犵敤");
    }
  }

  @Override
  @Transactional
  public int insertNetwork(Network network) {
    // 楠岃瘉閰嶇疆
    if (!validateNetworkConfig(network)) {
      throw new RuntimeException("缃戠粶缁勪欢閰嶇疆楠岃瘉澶辫触");
    }

    // 妫€鏌ラ厤缃敮涓€鎬?    checkConfigurationUniqueness(network, null);

    // 璁剧疆榛樿鍊?    if (network.getState() == null) {
      network.setState(false);
    }

    // 璁剧疆鍒涘缓鐢ㄦ埛锛堝鏋滄湭璁剧疆锛?    if (StrUtil.isBlank(network.getCreateUser())) {
      // 浠庡綋鍓嶇櫥褰曠敤鎴疯幏鍙?unionId
      network.setCreateUser(SecurityUtils.getUnionId());
    }
    network.setUnionId(IdUtil.objectId());
    network.setState(false);

    // 鏂板TCP_SERVER/UDP鏃讹紝蹇呴』鎸囧畾productKey锛屽苟涓斾笉鑳介噸澶嶇粦瀹?    if (NetworkType.TCP_SERVER.getId().equals(network.getType())
        || NetworkType.TCP_CLIENT.getId().equals(network.getType())
        || NetworkType.UDP.getId().equals(network.getType())) {
      if (StrUtil.isBlank(network.getProductKey())) {
        throw new RuntimeException("TCP/UDP鏈嶅姟缁勪欢蹇呴』閫夋嫨浜у搧");
      }
      network.setUnionId(network.getProductKey());
      // 妫€鏌ユ槸鍚﹀凡琚粦瀹?      int refCount = ioTProductMapper.countByNetworkUnionId(network.getProductKey());
      if (refCount > 0) {
        throw new RuntimeException("璇ヤ骇鍝佸凡缁戝畾鍏朵粬TCP鏈嶅姟缁勪欢锛屼笉鑳介噸澶嶇粦瀹?);
      }
    }
    checkPortAvailable(network, false);
    int result = networkMapper.insertNetwork(network);
    // 鏂板鎴愬姛鍚庯紝鑻ヤ负TCP_SERVER锛屾洿鏂癷ot_product琛?    if (result > 0 && NetworkType.TCP_SERVER.getId().equals(network.getType())) {
      ioTProductMapper.updateNetworkUnionIdByProductKey(
          network.getProductKey(), network.getProductKey());
    }
    return result;
  }

  @Override
  @Transactional
  public int updateNetwork(Network network) {
    if (network == null || network.getId() == null) {
      throw new RuntimeException("缃戠粶缁勪欢閰嶇疆楠岃瘉澶辫触");
    }
    // 楠岃瘉閰嶇疆
    if (!validateNetworkConfig(network)) {
      throw new RuntimeException("缃戠粶缁勪欢閰嶇疆楠岃瘉澶辫触");
    }
    // 妫€鏌ユ潈闄愶紙鍙兘鎿嶄綔鑷繁鍒涘缓鐨勭綉缁滅粍浠讹紝闄ら潪鏄鐞嗗憳锛?    Network existNetwork = networkMapper.selectNetworkById(network.getId());
    if (existNetwork == null) {
      throw new RuntimeException("缃戠粶缁勪欢涓嶅瓨鍦?);
    }
    IoTUser currentUser = SecurityUtils.getIoTUnionUser();
    if (!existNetwork.getCreateUser().equals(currentUser.getUnionId()) && !currentUser.isAdmin()) {
      throw new RuntimeException("涓嶈兘鎿嶄綔涓嶆槸鑷繁鐨勭綉缁滅粍浠?);
    }

    String type = existNetwork.getType();
    if ((NetworkType.TCP_SERVER.getId().equals(type)
        || NetworkType.TCP_CLIENT.getId().equals(type)
        || NetworkType.UDP.getId().equals(type))) {
      // 鍙湁褰搖nionId鍙戠敓鍙樺寲鏃讹紝鎵嶅仛"宸茶浜у搧鍏宠仈涓斾骇鍝佷笅鏈夎澶囨椂绂佹淇敼"鐨勬牎楠?      String oldProductKey = existNetwork.getProductKey();
      String networkProductKey = network.getProductKey();
      String current = ioTProductMapper.findProductKeyByNetworkUnionId(oldProductKey);
      if (current != null && !oldProductKey.equals(networkProductKey)) {
        int deviceCount = ioTDeviceMapper.countByProductKey(oldProductKey);
        if (deviceCount > 0) {
          throw new RuntimeException("鍘熷叧鑱斾骇鍝佹湁璁惧锛屾棤娉曞彉鏇?);
        }
      }
    }
    // 妫€鏌ラ厤缃敮涓€鎬э紙鎺掗櫎鑷繁锛?    checkConfigurationUniqueness(network, network.getId());
    checkPortAvailable(network, true);
    int count = networkMapper.updateNetwork(network);
    if (count > 0 && NetworkType.TCP_SERVER.getId().equals(network.getType())) {
      ioTProductMapper.updateNetworkUnionIdByProductKey(
          network.getProductKey(), network.getProductKey());
    }
    return count;
  }

  @Override
  @Transactional
  public int deleteNetworkById(Integer id) {
    Network network = networkMapper.selectNetworkById(id);
    if (network == null) {
      throw new RuntimeException("缃戠粶缁勪欢涓嶅瓨鍦?);
    }
    String type = network.getType();
    // 鍙TCP_SERVER銆乀CP_CLIENT鍜孶DP鍋氬垽鏂?    if (NetworkType.TCP_SERVER.getId().equals(type)
        || NetworkType.TCP_CLIENT.getId().equals(type)
        || NetworkType.UDP.getId().equals(type)) {
      // 鏌ユ壘鏄惁鏈夊叧鑱斾骇鍝?      String productKey = ioTProductMapper.findProductKeyByNetworkUnionId(network.getUnionId());
      if (productKey != null) {
        // 鏌ユ壘璇ヤ骇鍝佷笅鏄惁鏈夎澶?        int deviceCount = ioTDeviceMapper.countByProductKey(productKey);
        if (deviceCount > 0) {
          throw new RuntimeException("璇ョ綉缁滅粍浠跺凡琚骇鍝佸叧鑱斾笖浜у搧涓嬪瓨鍦ㄨ澶囷紝鏃犳硶鍒犻櫎");
        }
      }
    }
    int ct = networkMapper.deleteNetworkById(id);
    if (ct <= 0) {
      throw new RuntimeException("鍒犻櫎澶辫触,璇烽噸璇?);
    }
    ioTProductMapper.updateNetworkProductsUseNetwork(network.getUnionId());
    return ct;
  }

  @Override
  @Transactional
  public int deleteNetworkByIds(Integer[] ids) {
    if (ids == null || ids.length == 0) {
      return 0;
    }
    int count = 0;
    for (Integer id : ids) {
      count=  ((INetworkService) AopContext.currentProxy()).deleteNetworkById(id);
      count++;
    }
    return count;
  }

  @Override
  @Transactional
  public int startNetwork(Integer id) {
    Network network = networkMapper.selectNetworkById(id);
    if (network == null) {
      throw new RuntimeException("缃戠粶缁勪欢涓嶅瓨鍦?);
    }
    String type = network.getType();
    JSONObject config = JSONUtil.parseObj(network.getConfiguration());
    if (NetworkType.TCP_CLIENT.getId().equals(type)
        || NetworkType.TCP_SERVER.getId().equals(type)) {
      Integer port = config.getInt("port");
      if (port == null) {
        throw new RuntimeException("TCP缃戠粶缁勪欢鍚姩/閲嶅惎鏃剁鍙ｄ笉鑳戒负绌?);
      }
    } else if (NetworkType.MQTT_CLIENT.getId().equals(type)
        || NetworkType.MQTT_SERVER.getId().equals(type)) {
      String host = config.getStr("host");
      if (StrUtil.isBlank(host)) {
        throw new RuntimeException("MQTT缃戠粶缁勪欢鍚姩/閲嶅惎鏃秇ost涓嶈兘涓虹┖");
      }
    } else if (NetworkType.UDP.getId().equals(type)) {
      Integer port = config.getInt("port");
      if (port == null) {
        throw new RuntimeException("UDP缃戠粶缁勪欢鍚姩/閲嶅惎鏃剁鍙ｄ笉鑳戒负绌?);
      }
    }
    try {
      // 鏍规嵁缃戠粶绫诲瀷璋冪敤鐩稿簲鐨勫惎鍔ㄩ€昏緫
      boolean success = startNetworkByType(network);

      if (success) {
        log.info("鍚姩缃戠粶缁勪欢鎴愬姛: {}", network.getName());
        return 1;
      } else {
        throw new RuntimeException("鍚姩澶辫触: " + network.getName());
      }
    } catch (Exception e) {
      log.error("鍚姩缃戠粶缁勪欢澶辫触: {}", network.getName(), e);
      throw new RuntimeException("鍚姩缃戠粶缁勪欢澶辫触: " + e.getMessage());
    }
  }

  @Override
  @Transactional
  public int stopNetwork(Integer id) {
    Network network = networkMapper.selectNetworkById(id);
    if (network == null) {
      throw new RuntimeException("缃戠粶缁勪欢涓嶅瓨鍦?);
    }

    try {
      // 鏍规嵁缃戠粶绫诲瀷璋冪敤鐩稿簲鐨勫仠姝㈤€昏緫
      boolean success = stopNetworkByType(network);
      if (success) {
        log.info("鍋滄缃戠粶缁勪欢鎴愬姛: {}", network.getName());
        return 1;
      } else {
        throw new RuntimeException("鍋滄缃戠粶缁勪欢澶辫触: " + network.getName());
      }
    } catch (Exception e) {
      log.error("鍋滄缃戠粶缁勪欢澶辫触: {}", network.getName(), e);
      throw new RuntimeException("鍋滄缃戠粶缁勪欢澶辫触: " + e.getMessage());
    }
  }

  @Override
  @Transactional
  public int restartNetwork(Integer id) {
    Network network = networkMapper.selectNetworkById(id);
    if (network == null) {
      throw new RuntimeException("缃戠粶缁勪欢涓嶅瓨鍦?);
    }
    String type = network.getType();
    JSONObject config = JSONUtil.parseObj(network.getConfiguration());
    if (NetworkType.TCP_CLIENT.getId().equals(type)
        || NetworkType.TCP_SERVER.getId().equals(type)) {
      Integer port = config.getInt("port");
      if (port == null) {
        throw new RuntimeException("TCP缃戠粶缁勪欢鍚姩/閲嶅惎鏃剁鍙ｄ笉鑳戒负绌?);
      }
    } else if (NetworkType.MQTT_CLIENT.getId().equals(type)
        || NetworkType.MQTT_SERVER.getId().equals(type)) {
      String host = config.getStr("host");
      if (StrUtil.isBlank(host)) {
        throw new RuntimeException("MQTT缃戠粶缁勪欢鍚姩/閲嶅惎鏃秇ost涓嶈兘涓虹┖");
      }
    } else if (NetworkType.UDP.getId().equals(type)) {
      Integer port = config.getInt("port");
      if (port == null) {
        throw new RuntimeException("UDP缃戠粶缁勪欢鍚姩/閲嶅惎鏃剁鍙ｄ笉鑳戒负绌?);
      }
    }
    try {
      // 鏍规嵁缃戠粶绫诲瀷璋冪敤鐩稿簲鐨勯噸鍚€昏緫
      boolean success = restartNetworkByType(network);

      if (success) {
        log.info("閲嶅惎缃戠粶缁勪欢鎴愬姛: {}", network.getName());
        // 閲嶅惎鍚庣姸鎬佸簲璇ユ槸鍚姩鐨?        return 1;
      } else {
        throw new RuntimeException("閲嶅惎缃戠粶缁勪欢澶辫触: " + network.getName());
      }
    } catch (Exception e) {
      log.error("閲嶅惎缃戠粶缁勪欢澶辫触: {}", network.getName(), e);
      throw new RuntimeException("閲嶅惎缃戠粶缁勪欢澶辫触: " + e.getMessage());
    }
  }

  @Override
  public List<String> getNetworkTypes() {
    return Arrays.asList(
        NetworkType.TCP_CLIENT.getId(),
        NetworkType.TCP_SERVER.getId(),
        NetworkType.MQTT_CLIENT.getId(),
        NetworkType.MQTT_SERVER.getId(),
        NetworkType.UDP.getId());
  }

  /**
   * 楠岃瘉缃戠粶绫诲瀷鏄惁鏈夋晥
   *
   * @param type 缃戠粶绫诲瀷
   * @return 鏄惁鏈夋晥
   */
  private boolean isValidNetworkType(String type) {
    return getNetworkTypes().contains(type);
  }

  /**
   * 楠岃瘉澶氫釜缃戠粶绫诲瀷鏄惁閮芥湁鏁?   *
   * @param types 缃戠粶绫诲瀷鍒楄〃
   * @return 鏄惁閮芥湁鏁?   */
  private boolean isValidNetworkTypes(List<String> types) {
    return types.stream().allMatch(this::isValidNetworkType);
  }

  @Override
  public boolean validateNetworkConfig(Network network) {
    if (network == null) {
      return false;
    }

    // 楠岃瘉蹇呭～瀛楁
    if (StrUtil.isBlank(network.getType()) || StrUtil.isBlank(network.getName())) {
      return false;
    }

    // 楠岃瘉閰嶇疆JSON鏍煎紡
    if (StrUtil.isNotBlank(network.getConfiguration())) {
      try {
        JSONUtil.parseObj(network.getConfiguration());
      } catch (Exception e) {
        log.warn("缃戠粶缁勪欢閰嶇疆JSON鏍煎紡閿欒: {}", e.getMessage());
        return false;
      }
    }
    return true;
  }

  /**
   * 妫€鏌ョ綉缁滅粍浠堕厤缃殑鍞竴鎬?   *
   * @param network 缃戠粶缁勪欢
   * @param excludeId 鎺掗櫎鐨勭綉缁滅粍浠禝D锛堢敤浜庢洿鏂版椂鎺掗櫎鑷繁锛?   */
  private void checkConfigurationUniqueness(Network network, Integer excludeId) {
    if (StrUtil.isBlank(network.getConfiguration())) {
      return;
    }

    try {
      JSONObject config = JSONUtil.parseObj(network.getConfiguration());
      String type = network.getType();
      // TCP/UDP绫诲瀷妫€鏌ョ鍙ｅ敮涓€鎬?      if (NetworkType.TCP_CLIENT.getId().equals(type)
          || NetworkType.TCP_SERVER.getId().equals(type)
          || NetworkType.UDP.getId().equals(type)) {
        Integer port = config.getInt("port");
        if (port != null) {
          List<Network> existingNetworks = networkMapper.selectTcpNetworkByPort(port, excludeId);
          if (!existingNetworks.isEmpty()) {
            Network existingNetwork = existingNetworks.get(0);
            throw new RuntimeException(
                "绔彛 " + port + " 宸茶 " + existingNetwork.getName() + " 缃戠粶缁勪欢浣跨敤");
          }
        }
      }

      // MQTT绫诲瀷妫€鏌ヤ富鏈哄拰鐢ㄦ埛鍚嶇粍鍚堝敮涓€鎬?      if (NetworkType.MQTT_CLIENT.getId().equals(type)
          || NetworkType.MQTT_SERVER.getId().equals(type)) {
        String host = config.getStr("host");
        String username = config.getStr("username");

        if (StrUtil.isNotBlank(host) && StrUtil.isNotBlank(username)) {
          List<Network> existingNetworks =
              networkMapper.selectMqttNetworkByHostAndUsername(host, username, excludeId);
          if (!existingNetworks.isEmpty()) {
            Network existingNetwork = existingNetworks.get(0);
            throw new RuntimeException(
                "涓绘満 "
                    + host
                    + " 鍜岀敤鎴峰悕 "
                    + username
                    + " 鐨勭粍鍚堝凡琚?"
                    + existingNetwork.getName()
                    + " 缃戠粶缁勪欢浣跨敤");
          }
        }
      }
    } catch (Exception e) {
      if (e instanceof RuntimeException) {
        throw e;
      }
      log.warn("妫€鏌ョ綉缁滅粍浠堕厤缃敮涓€鎬ф椂鍙戠敓閿欒: {}", e.getMessage());
    }
  }

  /**
   * 鏍规嵁缃戠粶绫诲瀷鍚姩缃戠粶缁勪欢
   *
   * @param network 缃戠粶缁勪欢
   * @return 鏄惁鎴愬姛
   */
  private boolean startNetworkByType(Network network) {
    String type = network.getType();

    try {
      switch (type) {
        case NetworkTypeConstants.TCP_CLIENT:
        case NetworkTypeConstants.TCP_SERVER:
          return startTcpNetwork(network);
        case NetworkTypeConstants.MQTT_CLIENT:
        case NetworkTypeConstants.MQTT_SERVER:
          return startMqttNetwork(network);
        case NetworkTypeConstants.UDP:
          return startUdpNetwork(network);
        default:
          log.warn("涓嶆敮鎸佺殑缃戠粶绫诲瀷: {}", type);
          return false;
      }
    } catch (Exception e) {
      log.error("鍚姩缃戠粶缁勪欢澶辫触: type={}, name={}", type, network.getName(), e);
      return false;
    }
  }

  /**
   * 鏍规嵁缃戠粶绫诲瀷鍋滄缃戠粶缁勪欢
   *
   * @param network 缃戠粶缁勪欢
   * @return 鏄惁鎴愬姛
   */
  private boolean stopNetworkByType(Network network) {
    String type = network.getType();

    try {
      switch (type) {
        case NetworkTypeConstants.TCP_CLIENT:
        case NetworkTypeConstants.TCP_SERVER:
          return stopTcpNetwork(network);
        case NetworkTypeConstants.MQTT_CLIENT:
        case NetworkTypeConstants.MQTT_SERVER:
          return stopMqttNetwork(network);
        case NetworkTypeConstants.UDP:
          return stopUdpNetwork(network);
        default:
          log.warn("涓嶆敮鎸佺殑缃戠粶绫诲瀷: {}", type);
          return false;
      }
    } catch (Exception e) {
      log.error("鍋滄缃戠粶缁勪欢澶辫触: type={}, name={}", type, network.getName(), e);
      return false;
    }
  }

  /**
   * 鏍规嵁缃戠粶绫诲瀷閲嶅惎缃戠粶缁勪欢
   *
   * @param network 缃戠粶缁勪欢
   * @return 鏄惁鎴愬姛
   */
  private boolean restartNetworkByType(Network network) {
    String type = network.getType();
    try {
      switch (type) {
        case NetworkTypeConstants.TCP_CLIENT:
        case NetworkTypeConstants.TCP_SERVER:
          return restartTcpNetwork(network);
        case NetworkTypeConstants.MQTT_CLIENT:
        case NetworkTypeConstants.MQTT_SERVER:
          return restartMqttNetwork(network);
        case NetworkTypeConstants.UDP:
          return restartUdpNetwork(network);
        default:
          log.warn("涓嶆敮鎸佺殑缃戠粶绫诲瀷: {}", type);
          return false;
      }
    } catch (Exception e) {
      log.error("閲嶅惎缃戠粶缁勪欢澶辫触: type={}, name={}", type, network.getName(), e);
      return false;
    }
  }

  /**
   * 鍚姩TCP缃戠粶缁勪欢
   *
   * @param network 缃戠粶缁勪欢
   * @return 鏄惁鎴愬姛
   */
  private boolean startTcpNetwork(Network network) {
    if (tcpClusterService == null) {
      log.error("TCP鏈嶅姟绠＄悊鍣ㄦ湭娉ㄥ叆锛屾棤娉曞惎鍔═CP缃戠粶缁勪欢: {}", network.getName());
      throw new IoTException("TCP妯″潡鏈敞鍏ワ紝鏃犳硶鍚姩TCP缃戠粶缁勪欢");
    }

    String productKey = network.getProductKey();
    if (StrUtil.isBlank(productKey)) {
      log.error("TCP缃戠粶缁勪欢缂哄皯productKey: {}", network.getName());
      return false;
    }

    try {
      // 浣跨敤鏂扮殑鏂规硶锛屼粠鏁版嵁搴撳姞杞介厤缃苟鍚姩
      boolean success = tcpClusterService.start(productKey);
      if (success) {
        log.info("TCP缃戠粶缁勪欢鍚姩鎴愬姛: productKey={}", productKey);
      } else {
        log.error("TCP缃戠粶缁勪欢鍚姩澶辫触: productKey={}", productKey);
      }
      return success;
    } catch (Exception e) {
      log.error("鍚姩TCP缃戠粶缁勪欢澶辫触: productKey={}", productKey, e);
      return false;
    }
  }

  /**
   * 鍋滄TCP缃戠粶缁勪欢
   *
   * @param network 缃戠粶缁勪欢
   * @return 鏄惁鎴愬姛
   */
  private boolean stopTcpNetwork(Network network) {
    if (tcpClusterService == null) {
      log.error("TCP鏈嶅姟绠＄悊鍣ㄦ湭娉ㄥ叆锛屾棤娉曞惎鍔═CP缃戠粶缁勪欢: {}", network.getName());
      throw new IoTException("TCP妯″潡鏈敞鍏ワ紝鏃犳硶鍚姩TCP缃戠粶缁勪欢");
    }

    String productKey = network.getProductKey();
    if (StrUtil.isBlank(productKey)) {
      log.error("TCP缃戠粶缁勪欢缂哄皯productKey: {}", network.getName());
      return false;
    }

    try {
      boolean success = tcpClusterService.stop(productKey);
      if (success) {
        log.info("TCP缃戠粶缁勪欢鍋滄鎴愬姛: productKey={}", productKey);
      } else {
        log.error("TCP缃戠粶缁勪欢鍋滄澶辫触: productKey={}", productKey);
      }
      return success;
    } catch (Exception e) {
      log.error("鍋滄TCP缃戠粶缁勪欢澶辫触: productKey={}", productKey, e);
      return false;
    }
  }

  /**
   * 閲嶅惎TCP缃戠粶缁勪欢
   *
   * @param network 缃戠粶缁勪欢
   * @return 鏄惁鎴愬姛
   */
  private boolean restartTcpNetwork(Network network) {
    if (tcpClusterService == null) {
      log.error("TCP鏈嶅姟绠＄悊鍣ㄦ湭娉ㄥ叆锛屾棤娉曞惎鍔═CP缃戠粶缁勪欢: {}", network.getName());
      throw new IoTException("TCP妯″潡鏈敞鍏ワ紝鏃犳硶鍚姩TCP缃戠粶缁勪欢");
    }

    String productKey = network.getProductKey();
    if (StrUtil.isBlank(productKey)) {
      log.error("TCP缃戠粶缁勪欢缂哄皯productKey: {}", network.getName());
      return false;
    }

    try {
      boolean success = tcpClusterService.restart(productKey);
      if (success) {
        log.info("TCP缃戠粶缁勪欢閲嶅惎鎴愬姛: productKey={}", productKey);
      } else {
        log.error("TCP缃戠粶缁勪欢閲嶅惎澶辫触: productKey={}", productKey);
      }
      return success;
    } catch (Exception e) {
      log.error("閲嶅惎TCP缃戠粶缁勪欢澶辫触: productKey={}", productKey, e);
      return false;
    }
  }

  /**
   * 鍚姩MQTT缃戠粶缁勪欢
   *
   * @param network 缃戠粶缁勪欢
   * @return 鏄惁鎴愬姛
   */
  private boolean startMqttNetwork(Network network) {
    if (mqttServerManager == null) {
      throw new IoTException("MQTT妯″潡鏈敞鍏ワ紝鏃犳硶鍚姩TCP缃戠粶缁勪欢");
    }

    String unionId = network.getUnionId();
    if (StrUtil.isBlank(unionId)) {
      log.error("MQTT缃戠粶缁勪欢缂哄皯unionId: {}", network.getName());
      return false;
    }

    try {
      boolean success = mqttServerManager.startMqttClient(unionId);
      if (success) {
        log.info("MQTT缃戠粶缁勪欢鍚姩鎴愬姛: unionId={}", unionId);
      } else {
        log.error("MQTT缃戠粶缁勪欢鍚姩澶辫触: unionId={}", unionId);
      }
      return success;
    } catch (Exception e) {
      log.error("鍚姩MQTT缃戠粶缁勪欢澶辫触: unionId={}", unionId, e);
      return false;
    }
  }

  /**
   * 鍋滄MQTT缃戠粶缁勪欢
   *
   * @param network 缃戠粶缁勪欢
   * @return 鏄惁鎴愬姛
   */
  private boolean stopMqttNetwork(Network network) {
    if (mqttServerManager == null) {
      throw new IoTException("MQTT妯″潡鏈敞鍏ワ紝鏃犳硶鍚姩TCP缃戠粶缁勪欢");
    }
    String unionId = network.getUnionId();
    if (StrUtil.isBlank(unionId)) {
      log.error("MQTT缃戠粶缁勪欢缂哄皯unionId: {}", network.getName());
      return false;
    }

    try {
      boolean success = mqttServerManager.stopMqttClient(unionId);
      if (success) {
        log.info("MQTT缃戠粶缁勪欢鍋滄鎴愬姛: unionId={}", unionId);
      } else {
        log.error("MQTT缃戠粶缁勪欢鍋滄澶辫触: unionId={}", unionId);
      }
      return success;
    } catch (Exception e) {
      log.error("鍋滄MQTT缃戠粶缁勪欢澶辫触: unionId={}", unionId, e);
      return false;
    }
  }

  /**
   * 閲嶅惎MQTT缃戠粶缁勪欢
   *
   * @param network 缃戠粶缁勪欢
   * @return 鏄惁鎴愬姛
   */
  private boolean restartMqttNetwork(Network network) {
    if (mqttServerManager == null) {
      throw new IoTException("MQTT妯″潡鏈敞鍏ワ紝鏃犳硶鍚姩TCP缃戠粶缁勪欢");
    }

    String unionId = network.getUnionId();
    if (StrUtil.isBlank(unionId)) {
      log.error("MQTT缃戠粶缁勪欢缂哄皯unionId: {}", network.getName());
      return false;
    }

    try {
      boolean success = mqttServerManager.restartMqttClient(unionId);
      if (success) {
        log.info("MQTT缃戠粶缁勪欢閲嶅惎鎴愬姛: unionId={}", unionId);
      } else {
        log.error("MQTT缃戠粶缁勪欢閲嶅惎澶辫触: unionId={}", unionId);
      }
      return success;
    } catch (Exception e) {
      log.error("閲嶅惎MQTT缃戠粶缁勪欢澶辫触: unionId={}", unionId, e);
      return false;
    }
  }

  @Override
  public IoTDevice getDeviceById(String id) {
    return ioTDeviceMapper.selectDevInstanceById(id);
  }

  /**
   * 鍚姩UDP缃戠粶缁勪欢
   *
   * @param network 缃戠粶缁勪欢
   * @return 鏄惁鎴愬姛
   */
  private boolean startUdpNetwork(Network network) {
    if (udpClusterService == null) {
      log.error("UDP鏈嶅姟绠＄悊鍣ㄦ湭娉ㄥ叆锛屾棤娉曞惎鍔═CP缃戠粶缁勪欢: {}", network.getName());
      throw new IoTException("UDP妯″潡鏈敞鍏ワ紝鏃犳硶鍚姩UDP缃戠粶缁勪欢");
    }
    String productKey = network.getProductKey();
    if (StrUtil.isBlank(productKey)) {
      log.error("UDP缃戠粶缁勪欢缂哄皯productKey: {}", network.getName());
      return false;
    }

    try {
      boolean success;
      if (udpClusterService != null) {
        // 浣跨敤闆嗙兢鏈嶅姟鍚姩锛堜細骞挎挱鍒板叾浠栬妭鐐癸級
        success = udpClusterService.start(productKey);
        log.info("UDP缃戠粶缁勪欢闆嗙兢鍚姩: productKey={}, success={}", productKey, success);
      } else {
        log.error("UDP闆嗙兢鏈嶅姟鏈敞鍏ワ紝鏃犳硶鍚姩UDP缃戠粶缁勪欢: {}", network.getName());
        return false;
      }
      return success;
    } catch (Exception e) {
      log.error("鍚姩UDP缃戠粶缁勪欢澶辫触: productKey={}", productKey, e);
      return false;
    }
  }

  /**
   * 鍋滄UDP缃戠粶缁勪欢
   *
   * @param network 缃戠粶缁勪欢
   * @return 鏄惁鎴愬姛
   */
  private boolean stopUdpNetwork(Network network) {
    if (udpClusterService == null) {
      log.error("UDP鏈嶅姟绠＄悊鍣ㄦ湭娉ㄥ叆锛屾棤娉曞惎鍔═CP缃戠粶缁勪欢: {}", network.getName());
      throw new IoTException("UDP妯″潡鏈敞鍏ワ紝鏃犳硶鍚姩UDP缃戠粶缁勪欢");
    }
    String productKey = network.getProductKey();
    if (StrUtil.isBlank(productKey)) {
      log.error("UDP缃戠粶缁勪欢缂哄皯productKey: {}", network.getName());
      return false;
    }

    try {
      boolean success;
      if (udpClusterService != null) {
        // 浣跨敤闆嗙兢鏈嶅姟鍋滄锛堜細骞挎挱鍒板叾浠栬妭鐐癸級
        success = udpClusterService.stop(productKey);
        log.info("UDP缃戠粶缁勪欢闆嗙兢鍋滄: productKey={}, success={}", productKey, success);
      } else {
        log.error("UDP闆嗙兢鏈嶅姟鏈敞鍏ワ紝鏃犳硶鍋滄UDP缃戠粶缁勪欢: {}", network.getName());
        return false;
      }
      return success;
    } catch (Exception e) {
      log.error("鍋滄UDP缃戠粶缁勪欢澶辫触: productKey={}", productKey, e);
      return false;
    }
  }

  /**
   * 閲嶅惎UDP缃戠粶缁勪欢
   *
   * @param network 缃戠粶缁勪欢
   * @return 鏄惁鎴愬姛
   */
  private boolean restartUdpNetwork(Network network) {
    if (udpClusterService == null) {
      log.error("UDP鏈嶅姟绠＄悊鍣ㄦ湭娉ㄥ叆锛屾棤娉曞惎鍔═CP缃戠粶缁勪欢: {}", network.getName());
      throw new IoTException("UDP妯″潡鏈敞鍏ワ紝鏃犳硶鍚姩UDP缃戠粶缁勪欢");
    }
    String productKey = network.getProductKey();
    if (StrUtil.isBlank(productKey)) {
      log.error("UDP缃戠粶缁勪欢缂哄皯productKey: {}", network.getName());
      return false;
    }

    try {
      boolean success;
      if (udpClusterService != null) {
        // 浣跨敤闆嗙兢鏈嶅姟閲嶅惎锛堜細骞挎挱鍒板叾浠栬妭鐐癸級
        success = udpClusterService.restart(productKey);
        log.info("UDP缃戠粶缁勪欢闆嗙兢閲嶅惎: productKey={}, success={}", productKey, success);
      } else {
        log.error("UDP闆嗙兢鏈嶅姟鏈敞鍏ワ紝鏃犳硶閲嶅惎UDP缃戠粶缁勪欢: {}", network.getName());
        return false;
      }
      return success;
    } catch (Exception e) {
      log.error("閲嶅惎UDP缃戠粶缁勪欢澶辫触: productKey={}", productKey, e);
      return false;
    }
  }
}

