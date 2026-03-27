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

package cn.universal.dm.device.service.processor;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant.DeviceNode;
import cn.universal.common.constant.IoTConstant.DownCmd;
import cn.universal.core.message.DownRequest;
import cn.universal.persistence.base.IoTDevicePostProcessor;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.mapper.IoTDeviceMapper;
import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 缃戝叧璁惧鍏崇郴鍚庣疆澶勭悊鍣? *
 * <p>璐熻矗缁存姢瀛愯澶囦笌缃戝叧鐨勫湴鍧€鏄犲皠鍏崇郴
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@Component
@Slf4j
public class GatewayDeviceRelationPostProcessor implements IoTDevicePostProcessor {

  @Resource private IoTDeviceMapper ioTDeviceMapper;

  @Override
  public String getName() {
    return "GatewayDeviceRelationPostProcessor";
  }

  @Override
  public int getOrder() {
    return 100; // 杈冧綆浼樺厛绾э紝纭繚鍦ㄥ叾浠栧鐞嗗櫒涔嬪悗鎵ц
  }

  @Override
  public boolean supports(Operation operation) {
    // 鏀寔璁惧鍒涘缓銆佹洿鏂板拰鍒犻櫎鎿嶄綔
    return operation == Operation.CREATE
        || operation == Operation.UPDATE
        || operation == Operation.DELETE;
  }

  @Override
  public void process(Operation operation, IoTDeviceDTO deviceDTO, DownRequest downRequest) {
    try {
      switch (operation) {
        case CREATE:
        case UPDATE:
          handleCreateOrUpdate(deviceDTO, downRequest);
          break;
        case DELETE:
          handleDelete(deviceDTO, downRequest);
          break;
        default:
          log.debug("涓嶆敮鎸佺殑鎿嶄綔绫诲瀷: {}", operation);
      }
    } catch (Exception e) {
      log.warn(
          "缁存姢缃戝叧璁惧鍏崇郴澶辫触, operation={}, deviceId={}: {}",
          operation,
          deviceDTO.getDeviceId(),
          e.getMessage(),
          e);
    }
  }

  /** 澶勭悊璁惧鍒涘缓鎴栨洿鏂版搷浣?*/
  private void handleCreateOrUpdate(IoTDeviceDTO deviceDTO, DownRequest downRequest) {
    if (downRequest == null) {
      return;
    }

    String gwDeviceId = downRequest.getGwDeviceId();
    String gwProductKey = downRequest.getGwProductKey();
    DownCmd downCmd = downRequest.getCmd();

    // 鍙鐞嗘湁缃戝叧璁惧淇℃伅涓旀槸璁惧娣诲姞鎴栨洿鏂版搷浣滅殑鎯呭喌
    if (gwProductKey == null
        || gwDeviceId == null
        || (!DownCmd.DEV_UPDATE.equals(downCmd) && !DownCmd.DEV_ADD.equals(downCmd))) {
      return;
    }

    updateGatewaySubdeviceMapping(gwProductKey, gwDeviceId);
    handModbusAdd(deviceDTO, downRequest);
  }

  /**
   * 澶勭悊涓€涓媘odbus鐨勪粠绔欏湴鍧€缁存姢
   *
   * @param deviceDTO
   * @param downRequest
   */
  private void handModbusAdd(IoTDeviceDTO deviceDTO, DownRequest downRequest) {
    if (deviceDTO == null
        || deviceDTO.getProductKey() == null
        || deviceDTO.getDeviceId() == null
        || downRequest == null
        || downRequest.getSlaveAddress() == null) {
      return;
    }
    IoTDevice ioTDevice =
        ioTDeviceMapper.selectIoTDevice(deviceDTO.getProductKey(), deviceDTO.getDeviceId());
    if (ioTDevice == null) return;

    // 鍒涘缓鏇存柊瀵硅薄锛屽彧璁剧疆闇€瑕佹洿鏂扮殑瀛楁
    IoTDevice updateDevice = new IoTDevice();
    updateDevice.setId(ioTDevice.getId());
    updateDevice.setExt1(downRequest.getSlaveAddress());
    // 鏍规嵁涓婚敭id鍙洿鏂癳xt1瀛楁
    ioTDeviceMapper.updateByPrimaryKeySelective(updateDevice);
  }

  /** 澶勭悊璁惧鍒犻櫎鎿嶄綔 */
  private void handleDelete(IoTDeviceDTO deviceDTO, DownRequest downRequest) {
    // 鎯呭喌1: 鍒犻櫎鐨勬槸瀛愯澶囷紝闇€瑕佷粠缃戝叧鐨勬槧灏勫叧绯讳腑绉婚櫎
    if (isSubDevice(deviceDTO)) {
      removeSubDeviceFromGatewayMapping(deviceDTO);
    }

    // 鎯呭喌2: 鍒犻櫎鐨勬槸缃戝叧璁惧锛岄渶瑕佸鐞嗗叾鎵€鏈夊瓙璁惧
    if (isGatewayDevice(deviceDTO)) {
      handleGatewayDeviceDeletion(deviceDTO);
    }
  }

  /** 鍒ゆ柇鏄惁涓哄瓙璁惧 */
  private boolean isSubDevice(IoTDeviceDTO deviceDTO) {
    if (deviceDTO == null || deviceDTO.getConfiguration() == null) {
      return false;
    }

    return DeviceNode.GATEWAY_SUB_DEVICE.equals(deviceDTO.getDeviceNode());
  }

  /** 鍒ゆ柇鏄惁涓虹綉鍏宠澶?*/
  private boolean isGatewayDevice(IoTDeviceDTO deviceDTO) {
    if (deviceDTO == null || deviceDTO.getProductConfig() == null) {
      return false;
    }

    // 妫€鏌ヤ骇鍝侀厤缃腑鏄惁鍖呭惈缃戝叧鐩稿叧閰嶇疆
    return deviceDTO.getProductConfig().containsKey("subdeviceMapping")
        || DeviceNode.GATEWAY.getValue().equalsIgnoreCase(deviceDTO.getDeviceNode().getValue());
  }

  /** 浠庣綉鍏虫槧灏勫叧绯讳腑绉婚櫎瀛愯澶?*/
  private void removeSubDeviceFromGatewayMapping(IoTDeviceDTO subDeviceDTO) {
    try {
      // 浠庡瓙璁惧鐨勯厤缃腑鑾峰彇缃戝叧淇℃伅
      String gwProductKey = subDeviceDTO.getGwProductKey();

      if (gwProductKey == null) {
        log.debug("瀛愯澶囨棤缃戝叧浜у搧淇℃伅, subDeviceId={}", subDeviceDTO.getDeviceId());
        return;
      }

      // 浠庡瓙璁惧鐨勯厤缃腑鑾峰彇缃戝叧璁惧ID
      String gwDeviceId = subDeviceDTO.getExtDeviceId();
      if (gwDeviceId == null) {
        log.debug("瀛愯澶囨棤缃戝叧璁惧ID淇℃伅, subDeviceId={}", subDeviceDTO.getDeviceId());
        return;
      }

      // 鏇存柊缃戝叧璁惧鐨勫瓙璁惧鏄犲皠鍏崇郴
      updateGatewaySubdeviceMapping(gwProductKey, gwDeviceId);

      log.info(
          "浠庣綉鍏虫槧灏勫叧绯讳腑绉婚櫎瀛愯澶? gatewayDeviceId={}, subDeviceId={}",
          gwDeviceId,
          subDeviceDTO.getDeviceId());

    } catch (Exception e) {
      log.warn(
          "浠庣綉鍏虫槧灏勫叧绯讳腑绉婚櫎瀛愯澶囧け璐? subDeviceId={}: {}", subDeviceDTO.getDeviceId(), e.getMessage(), e);
    }
  }

  /** 澶勭悊缃戝叧璁惧鍒犻櫎 */
  private void handleGatewayDeviceDeletion(IoTDeviceDTO gatewayDeviceDTO) {
    try {
      // 鏌ヨ璇ョ綉鍏充笅鐨勬墍鏈夊瓙璁惧
      List<IoTDevice> subDevices =
          ioTDeviceMapper.selectSubDeviceByGw(
              gatewayDeviceDTO.getProductKey(), gatewayDeviceDTO.getDeviceId());

      if (CollUtil.isEmpty(subDevices)) {
        log.debug("缃戝叧璁惧涓嬫棤瀛愯澶? gatewayDeviceId={}", gatewayDeviceDTO.getDeviceId());
        return;
      }

      // 澶勭悊姣忎釜瀛愯澶?      for (IoTDevice subDevice : subDevices) {
        // 鍙互閫夋嫨浠ヤ笅绛栫暐涔嬩竴锛?        // 1. 鍒犻櫎鎵€鏈夊瓙璁惧
        // 2. 灏嗗瓙璁惧鏍囪涓哄鍎胯澶?        // 3. 灏濊瘯灏嗗瓙璁惧杩佺Щ鍒板叾浠栫綉鍏?
        // 杩欓噷閲囩敤绛栫暐2锛氬皢瀛愯澶囨爣璁颁负瀛ゅ効璁惧
        markSubDeviceAsOrphan(subDevice);
      }

      log.info(
          "澶勭悊缃戝叧璁惧鍒犻櫎瀹屾垚, gatewayDeviceId={}, 褰卞搷瀛愯澶囨暟閲?{}",
          gatewayDeviceDTO.getDeviceId(),
          subDevices.size());

    } catch (Exception e) {
      log.warn(
          "澶勭悊缃戝叧璁惧鍒犻櫎澶辫触, gatewayDeviceId={}: {}", gatewayDeviceDTO.getDeviceId(), e.getMessage(), e);
    }
  }

  /** 灏嗗瓙璁惧鏍囪涓哄鍎胯澶?*/
  private void markSubDeviceAsOrphan(IoTDevice subDevice) {
    try {
      JSONObject cfg = JSONUtil.parseObj(subDevice.getConfiguration());
      if (cfg == null) {
        cfg = new JSONObject();
      }

      // 娣诲姞瀛ゅ効璁惧鏍囪
      cfg.set("isOrphan", true);
      cfg.set("orphanTime", System.currentTimeMillis());

      subDevice.setConfiguration(JSONUtil.toJsonStr(cfg));
      ioTDeviceMapper.updateDevInstance(subDevice);

      log.info("瀛愯澶囨爣璁颁负瀛ゅ効璁惧, subDeviceId={}", subDevice.getDeviceId());

    } catch (Exception e) {
      log.warn("鏍囪瀛愯澶囦负瀛ゅ効璁惧澶辫触, subDeviceId={}: {}", subDevice.getDeviceId(), e.getMessage(), e);
    }
  }

  /** 鏇存柊缃戝叧璁惧鐨勫瓙璁惧鏄犲皠鍏崇郴 */
  private void updateGatewaySubdeviceMapping(String gwProductKey, String gwDeviceId) {
    try {
      // 鏌ヨ缃戝叧璁惧涓嬬殑鎵€鏈夊瓙璁惧
      List<IoTDevice> ioTDevices = ioTDeviceMapper.selectSubDeviceByGw(gwProductKey, gwDeviceId);
      IoTDevice gwIoTDevice =
          ioTDeviceMapper.selectOne(
              IoTDevice.builder().deviceId(gwDeviceId).productKey(gwProductKey).build());

      if (gwIoTDevice == null) {
        log.debug("缃戝叧璁惧涓嶅瓨鍦? gwDeviceId={}, gwProductKey={}", gwDeviceId, gwProductKey);
        return;
      }

      // 鏋勫缓瀛愯澶囨槧灏勫叧绯?      Map<String, Object> subdeviceMapping = new HashMap<>();
      for (IoTDevice subDevice : ioTDevices) {
        JSONObject cfg = JSONUtil.parseObj(subDevice.getConfiguration());
        if (cfg == null || !cfg.containsKey("slaveAddress")) {
          continue;
        }

        Map<String, Object> deviceInfo = new HashMap<>();
        deviceInfo.put("productKey", subDevice.getProductKey());
        deviceInfo.put("productName", subDevice.getProductName());
        subdeviceMapping.put(cfg.getStr("slaveAddress"), deviceInfo);
      }

      // 鏇存柊缃戝叧璁惧鐨刢onfiguration瀛楁
      JSONObject gwCfg = JSONUtil.parseObj(gwIoTDevice.getConfiguration());
      if (gwCfg == null) {
        gwCfg = new JSONObject();
      }
      gwCfg.set("subdeviceMapping", subdeviceMapping);

      // 鏇存柊璁惧閰嶇疆
      gwIoTDevice.setConfiguration(JSONUtil.toJsonStr(gwCfg));
      ioTDeviceMapper.updateDevInstance(gwIoTDevice);

      log.info(
          "鏇存柊缃戝叧璁惧鏄犲皠鍏崇郴瀹屾垚, gwDeviceId={}, gwProductKey={}, 瀛愯澶囨暟閲?{}",
          gwDeviceId,
          gwProductKey,
          subdeviceMapping.size());

    } catch (Exception e) {
      log.warn(
          "鏇存柊缃戝叧璁惧鏄犲皠鍏崇郴澶辫触, gwDeviceId={}, gwProductKey={}: {}",
          gwDeviceId,
          gwProductKey,
          e.getMessage(),
          e);
    }
  }
}

