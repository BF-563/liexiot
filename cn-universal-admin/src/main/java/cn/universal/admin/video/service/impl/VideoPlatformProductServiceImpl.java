/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 瑙嗛骞冲彴浜у搧鑷姩鍒涘缓鏈嶅姟瀹炵幇
 * @Author: gitee.com/LiexIoT
 *
 */
package cn.universal.admin.video.service.impl;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import cn.universal.admin.video.service.VideoPlatformProductService;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.exception.BaseException;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.VideoPlatformInstance;
import cn.universal.persistence.mapper.IoTProductMapper;
import cn.universal.persistence.mapper.VideoPlatformInstanceMapper;
import cn.universal.security.utils.SecurityUtils;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

/** 瑙嗛骞冲彴浜у搧鍒涘缓绛栫暐 WVP锛氳嚜鍔ㄥ垱寤篏B/绾ц仈涓や釜浜у搧锛坅utoCreateProducts=1锛?HIK/ICC锛氭噿鍒涘缓锛岄娆″嬀閫変娇鐢ㄨ澶囨椂鍒涘缓骞冲彴浜у搧 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VideoPlatformProductServiceImpl implements VideoPlatformProductService {
  private String metadata =
"""
{"tags":[],"events":[{"id":"online","name":"璁惧涓婄嚎","valueType":{"type":"string"}},{"id":"offline","name":"璁惧涓嬬嚎","valueType":{"type":"string"}}],"functions":[{"id":"cameraLiveStream","name":"瀹炴椂棰勮","config":false,"inputs":[{"id":"deviceId","name":"璁惧ID","valueType":{"type":"string"}},{"id":"channelId","name":"閫氶亾ID","valueType":{"type":"string"}},{"id":"streamType","name":"鐮佹祦绫诲瀷","valueType":{"type":"enum","elements":[{"text":"涓荤爜娴?,"value":"main"},{"text":"瀛愮爜娴?,"value":"sub"}]}}],"output":{}},{"id":"cameraTurn","name":"浜戝彴鎺у埗","config":false,"inputs":[{"id":"deviceId","name":"璁惧ID","valueType":{"type":"string"}},{"id":"channelId","name":"閫氶亾ID","valueType":{"type":"string"}},{"id":"command","name":"鎺у埗鍛戒护","valueType":{"type":"string"}},{"id":"speed","name":"閫熷害","valueType":{"type":"int"}}],"output":{}},{"id":"cameraPlayback","name":"褰曞儚鍥炴斁","config":false,"inputs":[{"id":"deviceId","name":"璁惧ID","valueType":{"type":"string"}},{"id":"channelId","name":"閫氶亾ID","valueType":{"type":"string"}},{"id":"startTime","name":"寮€濮嬫椂闂?,"valueType":{"type":"long"}},{"id":"endTime","name":"缁撴潫鏃堕棿","valueType":{"type":"long"}}],"output":{}},{"id":"cameraSnapshot","name":"鎶撴媿","config":false,"inputs":[{"id":"deviceId","name":"璁惧ID","valueType":{"type":"string"}},{"id":"channelId","name":"閫氶亾ID","valueType":{"type":"string"}}],"output":{}},{"id":"queryRecords","name":"鏌ヨ褰曞儚","config":false,"inputs":[{"id":"deviceId","name":"璁惧ID","valueType":{"type":"string"}},{"id":"channelId","name":"閫氶亾ID","valueType":{"type":"string"}},{"id":"startTime","name":"寮€濮嬫椂闂?,"valueType":{"type":"string"}},{"id":"endTime","name":"缁撴潫鏃堕棿","valueType":{"type":"string"}}],"output":{}},{"id":"queryCloudRecords","name":"鏌ヨ浜戠褰曞儚","config":false,"inputs":[{"id":"app","name":"搴旂敤鍚?,"valueType":{"type":"string"}},{"id":"stream","name":"娴両D","valueType":{"type":"string"}},{"id":"page","name":"椤电爜","valueType":{"type":"int"}},{"id":"count","name":"姣忛〉鏁伴噺","valueType":{"type":"int"}}],"output":{}},{"id":"loadCloudRecord","name":"鍔犺浇浜戠褰曞儚","config":false,"inputs":[{"id":"app","name":"搴旂敤鍚?,"valueType":{"type":"string"}},{"id":"stream","name":"娴両D","valueType":{"type":"string"}},{"id":"cloudRecordId","name":"褰曞儚ID","valueType":{"type":"int"}}],"output":{}}],"properties":[{"id":"deviceStatus","mode":"r","name":"璁惧鐘舵€?,"config":false,"source":"device","valueType":{"type":"enum","elements":[{"text":"鍦ㄧ嚎","value":"online"},{"text":"绂荤嚎","value":"offline"}]}},{"id":"manufacturer","mode":"r","name":"鍘傚晢","config":false,"source":"device","valueType":{"type":"string"}},{"id":"model","mode":"r","name":"鍨嬪彿","config":false,"source":"device","valueType":{"type":"string"}}]}""";
  private final IoTProductMapper productMapper;
  private final VideoPlatformInstanceMapper instanceMapper;
  private final ObjectMapper objectMapper;

  @Override
  @Transactional
  public void autoCreateWvpProducts(VideoPlatformInstance instance) {
    if (!"wvp".equals(instance.getPlatformType())) {
      log.warn("浠匴VP骞冲彴鏀寔鑷姩鍒涘缓浜у搧锛屽綋鍓嶅钩鍙扮被鍨嬶細{}", instance.getPlatformType());
      return;
    }
    if (instance.getAutoCreateProducts() != 1) {
      log.info("WVP骞冲彴瀹炰緥鏈紑鍚嚜鍔ㄥ垱寤轰骇鍝侊紝璺宠繃");
      return;
    }

    // 妫€鏌ユ槸鍚﹀凡鍒涘缓GB浜у搧
    String gbProductKey = instance.getInstanceKey() + "_GB";
    IoTProduct gbProduct = productMapper.getProductByProductKey(gbProductKey);
    if (gbProduct == null) {
      createPlatformProduct(instance, "VIDEO_DEVICE", gbProductKey, instance.getName() + "-GB璁惧");
      log.info("WVP骞冲彴鑷姩鍒涘缓GB浜у搧锛歿}", gbProductKey);
    }

    // 妫€鏌ユ槸鍚﹀凡鍒涘缓绾ц仈浜у搧
//    String cascadeProductKey = instance.getInstanceKey() + "_CASCADE";
//    IoTProduct cascadeProduct = productMapper.getProductByProductKey(cascadeProductKey);
//    if (cascadeProduct == null) {
//      createPlatformProduct(
//          instance, "VIDEO_GATEWAY", cascadeProductKey, instance.getName() + "-绾ц仈骞冲彴");
//      log.info("WVP骞冲彴鑷姩鍒涘缓绾ц仈浜у搧锛歿}", cascadeProductKey);
//    }
  }

  @Override
  @Transactional
  public IoTProduct ensurePlatformProduct(VideoPlatformInstance instance, String deviceNode) {
    String productKey = buildPlatformProductKey(instance, deviceNode);
    IoTProduct product = productMapper.getProductByProductKey(productKey);
    if (product == null) {
      product = createPlatformProduct(instance, deviceNode, productKey, instance.getName());
      log.info("鎳掑垱寤哄钩鍙颁骇鍝侊細{} [{}]", productKey, deviceNode);
    }
    return product;
  }

  @Override
  public IoTProduct getOrCreatePlatformProduct(String instanceKey, String deviceNode) {
    Example example = new Example(VideoPlatformInstance.class);
    example.createCriteria().andEqualTo("instanceKey", instanceKey);
    VideoPlatformInstance instance =
        instanceMapper.selectByExample(example).stream().findFirst().orElse(null);
    if (instance == null) {
      throw new BaseException("骞冲彴瀹炰緥涓嶅瓨鍦細" + instanceKey);
    }
    return ensurePlatformProduct(instance, deviceNode);
  }

  /** 鍒涘缓浜у搧*/
  private IoTProduct createPlatformProduct(
      VideoPlatformInstance instance, String deviceNode, String productKey, String productName) {
    try {
      IoTProduct product = new IoTProduct();
      product.setProductKey(productKey);
      product.setProductId(productKey); // 涓巔roductKey涓€鑷?      product.setName(productName);
      product.setThirdPlatform(instance.getPlatformType());
      product.setDeviceNode(deviceNode);
      product.setState((IoTConstant.NORMAL.byteValue())); // 鍚敤
      product.setCreatorId(SecurityUtils.getUnionId());
      product.setCreateTime(new Date());
      product.setUpdateTime(new Date());
      product.setStorePolicy("mysql");
      product.setTransportProtocol("浠ュお缃?);
      product.setIsDeleted(0);
      // 灏嗗钩鍙板疄渚嬮厤缃啓鍏hirdConfiguration
      Map<String, Object> thirdConfig = new HashMap<>();
      thirdConfig.put("instanceKey", instance.getInstanceKey());
      thirdConfig.put("endpoint", instance.getEndpoint());
      thirdConfig.put("auth", instance.getAuth());
      thirdConfig.put("version", instance.getVersion());
      thirdConfig.put("options", instance.getOptions());
      thirdConfig.put("customField", new ArrayList<String>());
      product.setThirdConfiguration(objectMapper.writeValueAsString(thirdConfig));

      // 榛樿鐗╂ā鍨嬶紙浠呭寘鍚玱nline/offline浜嬩欢锛?      product.setMetadata(metadata);

      productMapper.insertSelective(product);
      return product;
    } catch (Exception e) {
      log.error("鍒涘缓骞冲彴浜у搧澶辫触锛歿}", e.getMessage(), e);
      throw new BaseException("鍒涘缓骞冲彴浜у搧澶辫触锛? + e.getMessage());
    }
  }

  /** 鏍规嵁骞冲彴绫诲瀷涓庤澶囪妭鐐规瀯寤轰骇鍝並ey */
  private String buildPlatformProductKey(VideoPlatformInstance instance, String deviceNode) {
    //    // WVP鏈夌壒娈婅鍒欙紙宸插湪autoCreateWvpProducts涓鐞嗭級锛岃繖閲屾槸閫氱敤瑙勫垯
    //    if ("wvp".equals(instance.getPlatformType())) {
    //      if ("VIDEO_DEVICE".equals(deviceNode)) {
    //        return instance.getInstanceKey() + "_GB";
    //      } else if ("VIDEO_GATEWAY".equals(deviceNode)) {
    //        return instance.getInstanceKey() + "_CASCADE";
    //      }
    //    }
    // HIK/ICC/鍏朵粬骞冲彴锛歩nstanceKey_deviceNode
    return instance.getInstanceKey();
  }
}

