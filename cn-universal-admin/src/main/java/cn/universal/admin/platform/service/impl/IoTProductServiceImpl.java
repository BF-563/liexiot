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

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.http.HttpStatus;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.admin.common.service.BaseServiceImpl;
import cn.universal.admin.platform.service.IIoTProductService;
import cn.universal.admin.system.service.IoTDeviceProtocolService;
import cn.universal.cache.annotation.MultiLevelCacheable;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.constant.IoTConstant.DeviceNode;
import cn.universal.common.constant.IoTConstant.ProductFlushType;
import cn.universal.common.constant.IoTConstant.ProtocolModule;
import cn.universal.common.constant.IoTConstant.TcpFlushType;
import cn.universal.common.domain.R;
import cn.universal.common.event.EventTopics;
import cn.universal.common.event.processer.EventPublisher;
import cn.universal.common.exception.IoTException;
import cn.universal.core.service.IoTDownlFactory;
import cn.universal.dm.device.service.protocol.ProtocolClusterService;
import cn.universal.persistence.base.IoTProductAction;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.IoTDeviceEvents;
import cn.universal.persistence.entity.IoTDeviceFunction;
import cn.universal.persistence.entity.IoTDeviceProperties;
import cn.universal.persistence.entity.IoTDeviceProtocol;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.IoTProductSort;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.Network;
import cn.universal.persistence.entity.bo.IoTProductBO;
import cn.universal.persistence.entity.bo.IoTProductImportBO;
import cn.universal.persistence.entity.dto.ProductExportPackageDTO;
import cn.universal.persistence.entity.dto.ProductExportPackageDTO.DeviceProtocolDTO;
import cn.universal.persistence.entity.dto.ProductExportPackageDTO.NetworkConfigDTO;
import cn.universal.persistence.entity.dto.ProductExportPackageDTO.ProductInfoDTO;
import cn.universal.persistence.entity.vo.IoTDeviceModelVO;
import cn.universal.persistence.entity.vo.IoTProductExportVO;
import cn.universal.persistence.entity.vo.IoTProductVO;
import cn.universal.persistence.mapper.IoTDeviceMapper;
import cn.universal.persistence.mapper.IoTProductMapper;
import cn.universal.persistence.mapper.IoTProductSortMapper;
import cn.universal.persistence.mapper.NetworkMapper;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.persistence.query.IoTProductQuery;
import cn.universal.security.utils.SecurityUtils;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

/**
 * 璁惧浜у搧Service涓氬姟灞傚鐞? *
 * @since 2025-12-24
 */
@Slf4j
@Service
public class IoTProductServiceImpl extends BaseServiceImpl implements IIoTProductService {

  @Resource private IoTProductMapper ioTProductMapper;

  @Resource private IoTDeviceMapper ioTDeviceMapper;

  @Resource private NetworkMapper networkMapper;
  @Resource private IoTDeviceProtocolService devProtocolService;

  @Resource private IoTProductSortMapper ioTProductSortMapper;

  @Resource(name = "ioTProductActionService")
  private IoTProductAction ioTProductAction;

  @Resource private EventPublisher eventPublisher;

  private String defaultMetadata = IoTConstant.defaultMetadata;
  private String thirdConfig = "{\"customField\":[]}";

  @Override
  @CacheEvict(
      cacheNames = {
        "iot_dev_instance_bo",
        "iot_dev_metadata_bo",
        "iot_dev_shadow_bo",
        "iot_dev_action",
        "selectDevCount",
        "supportMQTTNetwork",
        "iot_dev_product_list"
      },
      allEntries = true)
  public int updateNetworkUnionId(Long id, String networkUnionId) {
    IoTProduct ioTProduct = new IoTProduct();
    ioTProduct.setNetworkUnionId(networkUnionId);
    Example example = new Example(IoTProduct.class);
    example.createCriteria().andEqualTo("id", id);
    return ioTProductMapper.updateByExampleSelective(ioTProduct, example);
  }

  /**
   * 鏌ヨ璁惧浜у搧
   *
   * @param id 璁惧浜у搧涓婚敭
   * @return 璁惧浜у搧
   */
  @Override
  public IoTProductVO selectDevProductById(String id) {
    IoTProduct product = ioTProductMapper.selectDevProductById(id);
    IoTProductVO productVO = BeanUtil.toBean(product, IoTProductVO.class);
    if ("tcp".equals(product.getThirdPlatform())) {
      Network network =
          networkMapper.selectOne(Network.builder().productKey(product.getProductKey()).build());
      if (Objects.nonNull(network)) {
        JSONObject obj = JSONUtil.parseObj(network.getConfiguration());
        JSONObject parserConfiguration = obj.getJSONObject("parserConfiguration");
        if (MapUtil.isNotEmpty(parserConfiguration)) {
          for (Map.Entry<String, Object> q : parserConfiguration.entrySet()) {
            obj.set(q.getKey(), q.getValue());
          }
        }
        JSONObject configuration = JSONUtil.parseObj(product.getConfiguration());
        for (Map.Entry<String, Object> q : obj.entrySet()) {
          configuration.set(q.getKey(), q.getValue());
        }
        configuration.set("enabled", network.getState());
        productVO.setConfiguration(configuration.toString());
      }
    }
    // 缃戝叧瀛愪骇鍝佸鐞?    if (DeviceNode.GATEWAY_SUB_DEVICE.name().equals(product.getDeviceNode())) {
      productVO.setGwProductKey(product.getGwProductKey());
      IoTProduct gwProduct = ioTProductMapper.getProductByProductKey(product.getGwProductKey());
      if (Objects.nonNull(gwProduct)) {
        productVO.setGwName(gwProduct.getName());
        productVO.setGwPhotoUrl(gwProduct.getPhotoUrl());
      }
    }
    return productVO;
  }

  /**
   * 鏌ヨ璁惧浜у搧鍒楄〃
   *
   * @param ioTProduct 璁惧浜у搧
   * @return 璁惧浜у搧
   */
  @Override
  //  @Cacheable(cacheNames = "iot_dev_product_list", unless = "#result == null", keyGenerator =
  // "redisKeyGenerate")
  public List<IoTProduct> selectDevProductList(IoTProduct ioTProduct) {
    return ioTProductMapper.selectDevProductList(ioTProduct);
  }

  @Override
  //  @Cacheable(cacheNames = "iot_dev_product_list", unless = "#result == null", keyGenerator =
  // "redisKeyGenerate")
  public List<IoTProduct> selectDevProductV2List(IoTProductQuery ioTProductQuery) {
    return ioTProductMapper.selectDevProductV2List(ioTProductQuery);
  }

  @Override
  //  @Cacheable(cacheNames = "iot_dev_product_list", unless = "#result == null", keyGenerator =
  // "redisKeyGenerate")
  public List<IoTProductVO> selectDevProductV3List(IoTProductQuery ioTProductQuery) {
    Page<IoTProductVO> page =
        PageHelper.startPage(ioTProductQuery.getPageNum(), ioTProductQuery.getPageSize());
    ioTProductMapper.selectDevProductV3List(ioTProductQuery);
    return page;
  }

  @Override
  // 鍒嗛〉鏌ヨ涓嶄娇鐢ㄧ紦瀛橈紝鍥犱负鍒嗛〉鍙傛暟浼氬鑷寸紦瀛橀敭涓嶅悓锛屾晥鐜囦綆涓?  public List<IoTProductVO> selectDevProductV4List(IoTProductQuery ioTProductQuery) {
    // 璁剧疆鍒嗛〉鍙傛暟
    PageHelper.startPage(ioTProductQuery.getPageNum(), ioTProductQuery.getPageSize());

    // 浼樺寲锛氫竴娆QL鏌ヨ鑾峰彇浜у搧鍒楄〃鍜岃澶囨暟閲忥紝閬垮厤N+1鏌ヨ
    List<IoTProductVO> devProductVOS = ioTProductMapper.selectDevProductV3List(ioTProductQuery);

    // 澶勭悊鍥剧墖URL
    if (CollUtil.isNotEmpty(devProductVOS)) {
      for (IoTProductVO devProduct : devProductVOS) {
        if (JSONUtil.isTypeJSON(devProduct.getPhotoUrl())) {
          JSONObject photo = JSONUtil.parseObj(devProduct.getPhotoUrl());
          devProduct.setImage(photo.getStr("img", ""));
        }
      }
    }

    return devProductVOS;
  }

  /** 鑾峰彇涓嶅垎椤电殑浜у搧鍒楄〃锛堢敤浜庣紦瀛橈級 缂撳瓨鍩虹浜у搧鏁版嵁锛屼笉鍖呭惈鍒嗛〉淇℃伅 */
  @MultiLevelCacheable(
      cacheNames = "selectDevProductV4ListNoPage",
      keyGenerator = "redisKeyGenerate",
      unless = "#result == null",
      l1Expire = 30)
  public List<IoTProductVO> selectDevProductV4ListNoPage(IoTProductQuery ioTProductQuery) {
    // 鍒涘缓涓嶅垎椤电殑鏌ヨ鏉′欢
    IoTProductQuery noPageQuery = new IoTProductQuery();
    BeanUtil.copyProperties(ioTProductQuery, noPageQuery);
    noPageQuery.setPageNum(1);
    noPageQuery.setPageSize(Integer.MAX_VALUE); // 鑾峰彇鎵€鏈夋暟鎹?
    // 浼樺寲锛氫竴娆QL鏌ヨ鑾峰彇浜у搧鍒楄〃鍜岃澶囨暟閲忥紝閬垮厤N+1鏌ヨ
    List<IoTProductVO> devProductVOS = ioTProductMapper.selectDevProductV3List(noPageQuery);

    // 澶勭悊鍥剧墖URL
    if (CollUtil.isNotEmpty(devProductVOS)) {
      for (IoTProductVO devProduct : devProductVOS) {
        if (JSONUtil.isTypeJSON(devProduct.getPhotoUrl())) {
          JSONObject photo = JSONUtil.parseObj(devProduct.getPhotoUrl());
          devProduct.setImage(photo.getStr("img", ""));
        }
      }
    }

    return devProductVOS;
  }

  @Override
  //  @Cacheable(cacheNames = "iot_all_dev_product_list", unless = "#result == null", keyGenerator =
  // "redisKeyGenerate")
  public List<IoTProductExportVO> selectAllDevProductV2List(IoTProductQuery ioTProductQuery) {
    return ioTProductMapper.selectAllDevProductV2List(ioTProductQuery);
  }

  /**
   * 鏂板璁惧浜у搧
   *
   * @param ioTProduct 璁惧浜у搧
   * @return 缁撴灉
   */
  @Override
  @CacheEvict(
      cacheNames = {
        "iot_all_dev_product_list",
        "iot_dev_product_list",
        "selectAllEnableNetworkProductKey",
        "selectDevProductV4ListNoPage",
        "countDevNumberByProductKey"
      },
      allEntries = true)
  public int insertDevProduct(IoTProduct ioTProduct) {
    Date date = new Date();
    Long time = date.getTime();
    ioTProduct.setCreateTime(new Date());
    // productKey
    String productKey = RandomUtil.randomString(12);
    if (Objects.nonNull(ioTProduct.getClassifiedId())) {
      IoTProductSort ioTProductSort =
          ioTProductSortMapper.selectDevProductSortById(ioTProduct.getClassifiedId());
      ioTProduct.setClassifiedName(ioTProductSort.getClassifiedName());
    }
    if (StrUtil.isBlank(ioTProduct.getProductId())) {
      ioTProduct.setProductId(productKey);
    }
    if (StrUtil.isBlank(ioTProduct.getProductSecret())) {
      ioTProduct.setProductSecret(IdUtil.fastSimpleUUID());
    }
    if (StrUtil.isBlank(ioTProduct.getConfiguration())) {
      ioTProduct.setConfiguration(buildProductCfg(ioTProduct));
    }
    if (StrUtil.isBlank(ioTProduct.getTransportProtocol())) {
      ioTProduct.setTransportProtocol(ioTProduct.getThirdPlatform());
    }
    ioTProduct.setProductKey(productKey);
    ioTProduct.setMetadata(defaultMetadata);
    ioTProduct.setThirdConfiguration(thirdConfig);
    ioTProduct.setStorePolicy("mysql");
    int i = ioTProductMapper.insertDevProduct(ioTProduct);
    if (i > 0) {
      ioTProductAction.create(productKey, ioTProduct.getCreatorId());
    }
    return i;
  }

  /** 榛樿鍒涘缓mqtt璁剧疆鑷姩娉ㄥ唽 */
  private String buildProductCfg(IoTProduct ioTProduct) {
    JSONObject cfg = new JSONObject();
    boolean isMqtt = false;
    String thirdPlatform = ioTProduct == null ? null : ioTProduct.getThirdPlatform();
    if (thirdPlatform == null) {
      return JSONUtil.toJsonStr(cfg);
    }
    if (ProtocolModule.tcp.name().equalsIgnoreCase(thirdPlatform)
        || ProtocolModule.mqtt.name().equalsIgnoreCase(thirdPlatform)
        || ProtocolModule.udp.name().equalsIgnoreCase(thirdPlatform)) {
      cfg.set(IoTConstant.ALLOW_INSERT, true);
    }
    return JSONUtil.toJsonStr(cfg);
  }

  @Override
  @CacheEvict(
      cacheNames = {
        "iot_all_dev_product_list",
        "iot_dev_product_list",
        "selectDevProductV4ListNoPage",
        "countDevNumberByProductKey"
      },
      allEntries = true)
  public int insertList(List<IoTProduct> ioTProductList) {
    int i = ioTProductMapper.insertList(ioTProductList);
    return i;
  }

  /** 浜у搧鍗忚瀵煎叆 */
  @Override
  @CacheEvict(
      cacheNames = {
        "iot_all_dev_product_list",
        "iot_dev_product_list",
        "supportMQTTNetwork",
        "selectDevProductV4ListNoPage",
        "countDevNumberByProductKey"
      },
      allEntries = true)
  public String importProduct(List<IoTProductImportBO> productImportBos, String unionId) {
    List<IoTProduct> exitProducts = selectDevProductList(new IoTProduct());
    List<String> exitProductKeys = new ArrayList<>();
    if (CollectionUtil.isNotEmpty(exitProducts)) {
      exitProductKeys =
          exitProducts.stream().map(IoTProduct::getProductKey).collect(Collectors.toList());
    }
    List<IoTDeviceProtocol> protocolList = new ArrayList<>();
    // 鏅€氫骇鍝佸鍏?    List<IoTProduct> customProductList = new ArrayList<>();
    // tcp閰嶇疆琛?    List<Network> networkList = new ArrayList<>();
    // 鐢典俊浜у搧瀵煎叆
    List<IoTProduct> ctwingProductList = new ArrayList<>();
    // 澶辫触鍒楄〃
    List<IoTProduct> failedList = new ArrayList<>();
    List<String> finalExitProductKeys = exitProductKeys;
    AtomicInteger duplicateNum = new AtomicInteger();
    productImportBos.forEach(
        ioTProductImportBO -> {
          if (StrUtil.isNotBlank(ioTProductImportBO.getProtocolType())) {
            IoTDeviceProtocol ioTDeviceProtocol = new IoTDeviceProtocol();
            ioTDeviceProtocol.setId(ioTProductImportBO.getProductKey());
            ioTDeviceProtocol.setType(ioTProductImportBO.getProtocolType());
            ioTDeviceProtocol.setName(ioTProductImportBO.getProductKey()); // 浣跨敤productKey浣滀负鍚嶇О
            ioTDeviceProtocol.setState(ioTProductImportBO.getProtocolState());
            ioTDeviceProtocol.setConfiguration(ioTProductImportBO.getProtocolConfiguration());
            ioTDeviceProtocol.setExample(ioTProductImportBO.getProtocolExample());
            protocolList.add(ioTDeviceProtocol);
          }

          IoTProduct ioTProduct = BeanUtil.toBean(ioTProductImportBO, IoTProduct.class);
          if (ObjectUtil.isEmpty(ioTProduct)) {
            return;
          }
          if (StrUtil.isBlank(ioTProduct.getProductSecret())) {
            ioTProduct.setProductSecret(IdUtil.fastSimpleUUID());
          }
          if (finalExitProductKeys.contains(ioTProduct.getProductKey())) {
            duplicateNum.addAndGet(1);
            failedList.add(ioTProduct);
            return;
          }
          ioTProduct.setCreatorId(unionId);
          ioTProduct.setCreateTime(new Date());
          if (StrUtil.isBlank(ioTProduct.getConfiguration())) {
            ioTProduct.setConfiguration(null);
          }
          if (ProtocolModule.ctaiot.name().equals(ioTProduct.getThirdPlatform())) {
            JSONObject downRequest = JSONUtil.parseObj(ioTProduct.getThirdDownRequest());
            if (ObjectUtil.isNull(downRequest)) {
              failedList.add(ioTProduct);
              return;
            }
            downRequest.set("creatorId", unionId);
            ioTProduct.setThirdDownRequest(JSONUtil.toJsonStr(downRequest));
            ctwingProductList.add(ioTProduct);
          } else if (ProtocolModule.tcp.name().equals(ioTProduct.getThirdPlatform())) {
            customProductList.add(ioTProduct);
          } else {
            customProductList.add(ioTProduct);
          }
        });

    // 浜у搧瀵煎叆
    int customSuccess = 0;
    if (CollectionUtil.isNotEmpty(customProductList)) {
      customSuccess = insertList(customProductList);
    }
    AtomicInteger ctwingSuccess = new AtomicInteger();
    ctwingProductList.forEach(
        devProduct -> {
          R r =
              IoTDownlFactory.safeInvokeDown(
                  ProtocolModule.ctaiot.name(),
                  IoTConstant.DOWN_TO_THIRD_PLATFORM,
                  devProduct.getThirdDownRequest());
          if (!R.SUCCESS.equals(r.getCode())) {
            failedList.add(devProduct);
          } else {
            ctwingSuccess.addAndGet(1);
          }
        });

    // 鑾峰彇鎵€鏈夊鍏ュけ璐ョ殑浜у搧key
    List<String> productKeyList =
        failedList.stream().map(IoTProduct::getProductKey).collect(Collectors.toList());
    // 鍙鍏ュ凡瀵煎叆浜у搧鐨勫崗璁?    List<IoTDeviceProtocol> addProtocolList =
        protocolList.stream()
            .filter(
                devProtocol -> {
                  return !productKeyList.contains(devProtocol.getId());
                })
            .collect(Collectors.toList());
    int protocolSuccess = 0;
    if (CollectionUtil.isNotEmpty(addProtocolList)) {
      protocolSuccess = devProtocolService.insertList(addProtocolList);
    }
    // 瀵煎叆network琛?骞跺惎鍔ㄧ洃鍚?    if (CollectionUtil.isNotEmpty(networkList)) {
      networkMapper.insertList(networkList);
      networkList.forEach(
          network -> {
            flushNettyServer(
                JSONUtil.toJsonStr(network.getConfiguration()),
                network.getProductKey(),
                TcpFlushType.start);
          });
    }

    ioTProductAction.create(null, unionId);
    String result =
        String.format(
            "瀵煎叆鏅€氫骇鍝佹€绘暟锛?s 涓?鎴愬姛锛?s涓紱瀵煎叆鐢典俊ctwing浜у搧鎬绘暟锛?s 涓紝鎴愬姛锛?s 涓紱瀵煎叆鍗忚鎬绘暟锛?s 涓紝鎴愬姛锛?s 涓€?,
            customProductList.size() + duplicateNum.get(),
            customSuccess,
            ctwingProductList.size(),
            ctwingSuccess.get(),
            protocolList.size(),
            protocolSuccess);
    return result;
  }

  /**
   * 淇敼璁惧浜у搧
   *
   * @param ioTProduct 璁惧浜у搧
   * @return 缁撴灉
   */
  @Override
  @CacheEvict(
      cacheNames = {
        "iot_all_dev_product_list",
        "iot_dev_product_list",
        "supportMQTTNetwork",
        "selectDevProductV4ListNoPage",
        "countDevNumberByProductKey",
        "iot_product_device",
        "getProductEncoderType",
        "getProductDecoderType"
      },
      allEntries = true)
  public int updateDevProduct(IoTProduct ioTProduct) {
    IoTUser iotUser = queryIotUser(SecurityUtils.getUnionId());
    if (iotUser == null) {
      throw new IoTException("鑾峰彇鐢ㄦ埛淇℃伅寮傚父", HttpStatus.HTTP_UNAUTHORIZED);
    }
    String appUnionId = iotUser.getUnionId();
    IoTProduct pro = ioTProductMapper.selectByPrimaryKey(ioTProduct.getId());
    if (!appUnionId.equals(pro.getCreatorId()) && !iotUser.isAdmin()) {
      throw new IoTException("娌℃湁浜у搧鏉冮檺");
    }
    if (Objects.nonNull(ioTProduct.getClassifiedId())) {
      IoTProductSort ioTProductSort =
          ioTProductSortMapper.selectDevProductSortById(ioTProduct.getClassifiedId());
      ioTProduct.setClassifiedName(ioTProductSort.getClassifiedName());
    }
    ioTProduct.setUpdateTime(new Date());
    int count = ioTProductMapper.updateByPrimaryKeySelective(ioTProduct);
    log.info("updateDevProduct,鎿嶄綔鎴愬姛={},userId={}", count, appUnionId);
    ioTProductAction.update(ioTProduct);
    return count;
  }

  /**
   * 鎵归噺鍒犻櫎璁惧浜у搧
   *
   * @param ids 闇€瑕佸垹闄ょ殑璁惧浜у搧涓婚敭
   * @return 缁撴灉
   */
  @Override
  @CacheEvict(
      cacheNames = {
        "iot_all_dev_product_list",
        "iot_dev_product_list",
        "supportMQTTNetwork",
        "selectDevProductV4ListNoPage",
        "countDevNumberByProductKey"
      },
      allEntries = true)
  public int deleteDevProductByIds(String[] ids) {
    IoTUser iotUser = queryIotUser(SecurityUtils.getUnionId());
    if (iotUser == null) {
      throw new IoTException("鑾峰彇鐢ㄦ埛淇℃伅寮傚父", HttpStatus.HTTP_UNAUTHORIZED);
    }
    String appUnionId = iotUser.getUnionId();
    int count = 0;
    for (String id : ids) {
      IoTProduct ioTProduct = ioTProductMapper.selectDevProductById(id);
      if (!appUnionId.equals(ioTProduct.getCreatorId())) {
        throw new IoTException("鏃犱骇鍝佹潈闄?);
      }
      count = +deleteDevProductById(id);
    }
    return count;
  }

  /**
   * 鍒犻櫎璁惧浜у搧淇℃伅
   *
   * @param id 璁惧浜у搧涓婚敭
   * @return 缁撴灉
   */
  @Override
  @CacheEvict(
      cacheNames = {
        "iot_all_dev_product_list",
        "iot_dev_product_list",
        "supportMQTTNetwork",
        "selectDevProductV4ListNoPage",
        "countDevNumberByProductKey"
      },
      allEntries = true)
  public int deleteDevProductById(String id) {
    String appUnionId = queryIotUser(SecurityUtils.getUnionId()).getUnionId();
    IoTProduct ioTProduct = selectDevProductById(id);
    if (ioTProduct == null) {
      throw new IoTException("浜у搧涓嶅瓨鍦?);
    }
    if (!appUnionId.equals(ioTProduct.getCreatorId())) {
      throw new IoTException("鏃犱骇鍝佹潈闄?);
    }
    IoTDevice ioTDevice = IoTDevice.builder().productKey(ioTProduct.getProductKey()).build();
    int count = ioTDeviceMapper.selectCount(ioTDevice);
    if (count > 0) {
      throw new IoTException("" + ioTProduct.getName() + "瀛樺湪璁惧锛屼笉鍏佽鍒犻櫎");
    }
    int delCount = ioTProductMapper.deleteDevProductById(id);
    if (delCount > 0) {
      ioTProductAction.delete(ioTProduct.getProductKey());
      log.info(
          "鍒犻櫎浜у搧={},鍒犻櫎鐘舵€?{}锛屽垹闄や汉={}",
          ioTProduct.getProductKey() + ioTProduct.getName(),
          delCount,
          appUnionId);
    }
    return delCount;
  }

  /** 淇敼浜у搧閰嶇疆淇℃伅 */
  @Override
  // @Transactional
  @CacheEvict(
      cacheNames = {
        "iot_dev_instance_bo",
        "iot_dev_metadata_bo",
        "iot_dev_shadow_bo",
        "iot_dev_action",
        "selectDevCount",
        "supportMQTTNetwork",
        "iot_dev_product_list",
        "getProductConfiguration",
        "getProductEncoderType",
        "getProductDecoderType"
      },
      allEntries = true)
  public int updateDevProductConfig(IoTProductVO devProduct) {
    IoTUser iotUser = queryIotUser(SecurityUtils.getUnionId());
    if (iotUser == null || iotUser.getUnionId() == null) {
      throw new IoTException("鑾峰彇鐢ㄦ埛淇℃伅寮傚父", HttpStatus.HTTP_UNAUTHORIZED);
    }
    // 鏍规嵁id鑾峰彇浜у搧淇℃伅
    IoTProduct product = ioTProductMapper.selectDevProductById(String.valueOf(devProduct.getId()));
    if (devProduct == null) {
      throw new IoTException("浜у搧涓嶅瓨鍦?);
    }
    if (!iotUser.getUnionId().equals(product.getCreatorId()) && !iotUser.isAdmin()) {
      throw new IoTException("鏃犱骇鍝佹潈闄?);
    }
    // 鑾峰彇鏂扮殑浜у搧閰嶇疆淇℃伅
    JSONObject newConfig = JSONUtil.parseObj(devProduct.getConfiguration());
    // 鍒ゆ柇tcp绔彛鍙锋槸鍚﹀啿绐?    if ("tcp".equals(product.getThirdPlatform())
        && "privateConfiguration".equals(devProduct.getType())) {
      Integer port = null;
      try {
        port = newConfig.getInt("port");
      } catch (Exception e) {
        throw new IoTException("绔彛鍙峰瓨鍦ㄥ瓧绗?);
      }
      // 鍒ゆ柇绔彛鍙锋槸鍚﹀啿绐?      if (Objects.nonNull(port)) {
        // 鍒ゆ柇鏄惁鍜屾暟鎹簱涓叾浠杢cp绔彛閰嶇疆鍐茬獊
        int count = networkMapper.selectNetWorkByPort(port, product.getProductKey());
        if (count > 0) {
          throw new IoTException(port + "绔彛" + "宸茶鍗犵敤");
        }
      }
    }
    // 鑾峰彇鏃х殑浜у搧閰嶇疆淇℃伅
    JSONObject oldConfig = JSONUtil.parseObj(product.getConfiguration());
    // 寰幆閬嶅巻锛氭柊鍊兼浛鎹㈡棫鍊?    for (Map.Entry<String, Object> entry : newConfig.entrySet()) {
      oldConfig.set(entry.getKey(), entry.getValue());
    }
    devProduct.setConfiguration(oldConfig.toString());
    int updateCount = ioTProductMapper.updateDevProduct(devProduct);
    if (updateCount > 0) {
      ioTProductAction.update(devProduct);
      log.info(
          "鏇存柊浜у搧={},鏇存柊鐘舵€?{}锛屾洿鏂颁汉={}",
          devProduct.getProductKey() + devProduct.getName(),
          updateCount,
          iotUser.getUnionId());
    }

    return updateCount;
  }

  /**
   * 鏌ヨ璁惧浜у搧鐗╂ā鍨嬪睘鎬у垪琛?   *
   * @return 璁惧浜у搧鐗╂ā鍨嬪睘鎬ч泦鍚?   */
  @Override
  public List<IoTDeviceProperties> selectDevProperties(String Id) {
    IoTProduct ioTProduct = ioTProductMapper.selectDevProductById(Id);
    JSONObject metadata = JSONUtil.parseObj(ioTProduct.getMetadata());
    List<IoTDeviceProperties> ioTDevicePropertiesList = new ArrayList<>();
    JSONArray properties = metadata.getJSONArray("properties");
    if (properties != null) {
      for (Object object : properties) {
        JSONObject jsonObject = JSONUtil.parseObj(object);
        JSONObject valueType = JSONUtil.parseObj(jsonObject.getStr("valueType"));
        JSONObject expands = JSONUtil.parseObj(jsonObject.getStr("expands"));
        IoTDeviceProperties ioTDeviceProperties =
            IoTDeviceProperties.builder()
                .id(jsonObject.getStr("id"))
                .name(jsonObject.getStr("name"))
                .type(valueType.getStr("type"))
                .unit(valueType.getStr("unit"))
                .elements(valueType.getStr("elements"))
                .mode(jsonObject.getStr("mode"))
                .source(jsonObject.getStr("source"))
                .description(jsonObject.getStr("description"))
                .build();
        ioTDevicePropertiesList.add(ioTDeviceProperties);
      }
    }
    return ioTDevicePropertiesList;
  }

  /**
   * 鏌ヨ璁惧浜у搧鐗╂ā鍨嬩簨浠跺垪琛?   *
   * @return 璁惧浜у搧鐗╂ā鍨嬩簨浠堕泦鍚?   */
  @Override
  public List<IoTDeviceEvents> selectDevEvents(String Id) {
    IoTProduct ioTProduct = ioTProductMapper.selectDevProductById(Id);
    JSONObject metadata = JSONUtil.parseObj(ioTProduct.getMetadata());
    List<IoTDeviceEvents> ioTDeviceEventsList = new ArrayList<>();
    JSONArray properties = metadata.getJSONArray("events");
    if (properties != null) {
      for (Object object : properties) {
        JSONObject jsonObject = JSONUtil.parseObj(object);
        JSONObject expands = JSONUtil.parseObj(jsonObject.getStr("expands"));
        IoTDeviceEvents ioTDeviceEvents =
            IoTDeviceEvents.builder()
                .id(jsonObject.getStr("id"))
                .name(jsonObject.getStr("name"))
                .description(jsonObject.getStr("description"))
                .level(expands.getStr("level"))
                .build();
        ioTDeviceEventsList.add(ioTDeviceEvents);
      }
    }
    return ioTDeviceEventsList;
  }

  /**
   * 鏌ヨ璁惧浜у搧鐗╂ā鍨嬫柟娉曞垪琛?   *
   * @return 璁惧浜у搧鐗╂ā鍨嬫柟娉曢泦鍚?   */
  @Override
  public List<IoTDeviceFunction> selectDevFunctions(String Id) {
    IoTProduct ioTProduct = ioTProductMapper.selectDevProductById(Id);
    JSONObject metadata = JSONUtil.parseObj(ioTProduct.getMetadata());
    List<IoTDeviceFunction> ioTDeviceFunctionList = new ArrayList<>();
    JSONArray properties = metadata.getJSONArray("functions");
    if (properties != null) {
      for (Object object : properties) {
        JSONObject jsonObject = JSONUtil.parseObj(object);
        IoTDeviceFunction ioTDeviceFunction =
            IoTDeviceFunction.builder()
                .id(jsonObject.getStr("id"))
                .name(jsonObject.getStr("name"))
                .config(jsonObject.getBool("config") == null ? false : jsonObject.getBool("config"))
                .inputs(jsonObject.getStr("inputs"))
                .source(jsonObject.getStr("source"))
                .description(jsonObject.getStr("description"))
                .build();
        ioTDeviceFunctionList.add(ioTDeviceFunction);
      }
    }
    return ioTDeviceFunctionList;
  }

  // @PostConstruct
  // public void s2s(){
  //    JSONObject object=new JSONObject();
  //    object.set("id","testt222");
  //    object.set("name","娴嬭瘯df");
  ////    object.set("expands","ff");
  //  JSONObject k=new JSONObject();
  //    object.set("valueType",k);
  //    k.set("type","string");
  //    k.set("expands",null);
  //   int a= insertMetadata("test","properties", JSONUtil.toJsonStr(object));
  //  System.out.println(a);
  // }
  //  @PostConstruct
  // public void ss(){
  //    JSONObject object=new JSONObject();
  //    object.set("id","testt222");
  //    object.set("name","娴嬭瘯df");
  ////    object.set("expands","ff");
  //  JSONObject k=new JSONObject();
  //    object.set("valueType",k);
  //    k.set("type","string");
  //    k.set("expands",null);
  //   int a= deleteMetadata("test","properties", "testt222");
  //  System.out.println(a);
  // }

  /** 鐗╂ā鍨嬫柊澧炲瓧娈?*/
  @Override
  @CacheEvict(
      cacheNames = {
        "iot_dev_instance_bo",
        "iot_dev_metadata_bo",
        "iot_dev_shadow_bo",
        "iot_dev_action",
        "selectDevCount",
        "selectAllEnableNetworkProductKey",
        "iot_dev_product_list"
      },
      allEntries = true)
  public int insertMetadata(IoTProductBO ioTProductBO) {
    IoTProduct ioTProduct =
        ioTProductMapper.selectOne(
            IoTProduct.builder().productKey(ioTProductBO.getProductKey()).build());
    if (ioTProduct == null) {
      throw new IoTException("浜у搧涓嶅瓨鍦?);
    }
    ioTProductBO.toJsonObj();
    if (getMetadata(ioTProductBO) != null) {
      throw new IoTException("璇d宸插瓨鍦?);
    }
    switch (ioTProductBO.getType()) {
      case "properties":
        ioTProductBO.setPath("$.properties");
        break;
      case "events":
        ioTProductBO.setPath("$.events");
        break;
      case "functions":
        ioTProductBO.setPath("$.functions");
        break;
      default:
        throw new IoTException("鐗╂ā鍨嬬被鍨嬩笉瀛樺湪!");
    }
    int updateCount = ioTProductMapper.insertMetadata(ioTProductBO);
    if (updateCount > 0) {
      ioTProductAction.metadataCreate(ioTProductBO.getProductKey());
      log.info(
          "浜у搧鏂板鐗╂ā鍨?{},鏂板鐗╂ā鍨嬬姸鎬?{}锛屼慨鏀逛汉={}",
          ioTProduct.getProductKey() + ioTProduct.getName(),
          updateCount,
          ioTProduct.getCreatorId());
    }
    return updateCount;
  }

  @Override
  @CacheEvict(
      cacheNames = {
        "iot_dev_instance_bo",
        "iot_dev_metadata_bo",
        "iot_dev_shadow_bo",
        "iot_dev_action",
        "selectDevCount",
        "iot_dev_product_list"
      },
      allEntries = true)
  public int deleteMetadata(IoTProductBO ioTProductBO) {
    String appUnionId = queryIotUser(SecurityUtils.getUnionId()).getUnionId();
    IoTProduct product = ioTProductMapper.getProductByProductKey(ioTProductBO.getProductKey());
    if (!appUnionId.equals(product.getCreatorId())) {
      throw new IoTException("鏃犱骇鍝佹潈闄?);
    }
    ioTProductBO.setPath(getPath(ioTProductBO));
    int delCount = ioTProductMapper.deleteMetadata(ioTProductBO);
    if (delCount > 0) {
      ioTProductAction.metadataDelete(ioTProductBO.getProductKey());
      log.info(
          "鍒犻櫎鐗╂ā鍨?{},鍒犻櫎鐗╂ā鍨嬬姸鎬?{}锛屼慨鏀逛汉={}",
          ioTProductBO.getProductKey() + ioTProductBO.getName(),
          delCount,
          appUnionId);
    }
    return delCount;
  }

  @Override
  public IoTProductBO getMetadata(IoTProductBO ioTProductBO) {
    ioTProductBO.setPath(getPath(ioTProductBO));
    IoTProductBO result = ioTProductMapper.getMetadata(ioTProductBO);
    // result.jsonToBean();
    return result;
  }

  @Override
  @CacheEvict(
      cacheNames = {
        "iot_dev_instance_bo",
        "iot_dev_metadata_bo",
        "iot_dev_shadow_bo",
        "iot_dev_action",
        "selectDevCount",
        "iot_dev_product_list"
      },
      allEntries = true)
  public int updateMetadata(IoTProductBO ioTProductBO) {
    String appUnionId = queryIotUser(SecurityUtils.getUnionId()).getUnionId();
    IoTProduct product = ioTProductMapper.getProductByProductKey(ioTProductBO.getProductKey());
    if (!appUnionId.equals(product.getCreatorId())) {
      throw new IoTException("鏃犱骇鍝佹潈闄?);
    }
    ioTProductBO.toJsonObj();
    //    if(getMetadata(ioTProductBO)!=null){
    //      throw new IoTException("璇d宸插瓨鍦?);
    //    }
    ioTProductBO.setPath(getPath(ioTProductBO));

    int updateCount = ioTProductMapper.updateMetadata(ioTProductBO);
    if (updateCount > 0) {
      ioTProductAction.metadataUpdate(ioTProductBO.getProductKey());
      log.info(
          "浜у搧鏂板鐗╂ā鍨?{},鏂板鐗╂ā鍨嬬姸鎬?{}锛屼慨鏀逛汉={}",
          ioTProductBO.getProductKey() + ioTProductBO.getName(),
          updateCount,
          appUnionId);
    }
    return updateCount;
  }

  public String getPath(IoTProductBO ioTProductBO) {
    switch (ioTProductBO.getType()) {
      case "properties":
        return "$.properties**.id";
      case "events":
        return "$.events**.id";
      case "functions":
        return "$.functions**.id";
      default:
        throw new IoTException("鐗╂ā鍨嬮敭涓嶅瓨鍦?");
    }
  }

  @Override
  public IoTDeviceModelVO getModelByProductKey(String productKey) {
    return ioTProductMapper.getModelByProductKey(productKey);
  }

  @Override
  public String getMetadataProductKey(String devId) {
    return ioTProductMapper.getMetadataProductKey(devId);
  }

  @Override
  @MultiLevelCacheable(
      cacheNames = "countDevNumberByProductKey",
      keyGenerator = "redisKeyGenerate",
      unless = "#result == null",
      l1Expire = 30)
  public Map<String, Integer> countDevNumberByProductKey(String unionId) {
    List<IoTProductVO> results = ioTProductMapper.countDevNumberByProductKey(unionId);
    return results.stream()
        .collect(Collectors.toMap(IoTProductVO::getProductKey, IoTProductVO::getDevNum));
  }

  /** 璁惧鏁伴噺鍙樺寲鏃舵竻闄ょ浉鍏崇紦瀛?褰撹澶囨柊澧炪€佸垹闄ゃ€佷慨鏀规椂璋冪敤姝ゆ柟娉?*/
  @CacheEvict(
      cacheNames = {"countDevNumberByProductKey", "selectDevProductV4ListNoPage"},
      allEntries = true)
  public void evictDeviceCountCache() {
    // 姝ゆ柟娉曠敤浜庢墜鍔ㄦ竻闄よ澶囨暟閲忕浉鍏崇紦瀛?    // 褰撹澶囨暟鎹彂鐢熷彉鍖栨椂璋冪敤
  }

  @Override
  public AjaxResult<IoTProduct> selectIoTProductByKey(String key) {
    IoTProduct ioTProduct = new IoTProduct();
    ioTProduct.setProductKey(key);
    return AjaxResult.success(ioTProductMapper.selectOne(ioTProduct));
  }

  @Override
  public AjaxResult<List<IoTProduct>> selectGatewaySubProductsByKey(String gwProductKey) {
    IoTProduct ioTProduct = new IoTProduct();
    ioTProduct.setGwProductKey(gwProductKey);
    ioTProduct.setState((byte) 0);
    return AjaxResult.success(ioTProductMapper.select(ioTProduct));
  }

  /** 淇敼浜у搧鍏朵粬閰嶇疆淇℃伅 */
  @Override
  @CacheEvict(
      cacheNames = {
        "iot_dev_instance_bo",
        "iot_dev_metadata_bo",
        "iot_dev_shadow_bo",
        "iot_dev_action",
        "selectDevCount",
        "selectAllEnableNetworkProductKey",
        "iot_dev_product_list"
      },
      allEntries = true)
  public int updateDevProductOtherConfig(String otherConfig) {
    // 瑙ｆ瀽鏂扮殑閰嶇疆
    JSONObject newConfig = JSONUtil.parseObj(otherConfig);
    // 鑾峰彇浜у搧淇℃伅
    IoTProduct product = ioTProductMapper.selectDevProductById(newConfig.getStr("productId"));
    IoTUser iotUser = queryIotUser(SecurityUtils.getUnionId());
    if (!product.getCreatorId().equals(iotUser.getUnionId())) {
      throw new IoTException("鏃犱骇鍝佹潈闄?);
    }
    // 鑾峰彇绗笁鏂归厤缃?    String thirdConfiguration = product.getThirdConfiguration();
    JSONObject oldConfig = null;
    // 濡傛灉閰嶇疆绛変簬绌猴紝璁剧疆榛樿鍊?    if (StrUtil.isBlank(thirdConfiguration)) {
      oldConfig = new JSONObject();
    } else {
      oldConfig = JSONUtil.parseObj(thirdConfiguration);
    }

    // 鑾峰彇鏂扮殑閰嶇疆淇℃伅
    String ext1Id = newConfig.getStr("ext1Id");
    String ext2Id = newConfig.getStr("ext2Id");
    String ext3Id = newConfig.getStr("ext3Id");
    String ext4Id = newConfig.getStr("ext4Id");
    // 鏋勯€犲悗绔獙璇?    JSONArray customField = new JSONArray();
    if (StrUtil.isNotEmpty(ext1Id)) {
      JSONObject customeDemo = new JSONObject();
      customeDemo.set("id", ext1Id);
      customeDemo.set("name", newConfig.getStr("ext1Name"));
      customeDemo.set("description", newConfig.getStr("ext1Des"));
      customField.add(customeDemo);
      oldConfig.set("ext1Label", newConfig.getStr("ext1Name"));
      oldConfig.set("ext1LabelDes", newConfig.getStr("ext1Des"));
    }
    if (StrUtil.isNotEmpty(ext2Id)) {
      JSONObject customeDemo = new JSONObject();
      customeDemo.set("id", ext2Id);
      customeDemo.set("name", newConfig.getStr("ext2Name"));
      customeDemo.set("description", newConfig.getStr("ext2Des"));
      customField.add(customeDemo);
      oldConfig.set("ext2Label", newConfig.getStr("ext2Name"));
      oldConfig.set("ext2LabelDes", newConfig.getStr("ext2Des"));
    }
    if (StrUtil.isNotEmpty(ext3Id)) {
      JSONObject customeDemo = new JSONObject();
      customeDemo.set("id", ext3Id);
      customeDemo.set("name", newConfig.getStr("ext3Name"));
      customeDemo.set("description", newConfig.getStr("ext3Des"));
      customField.add(customeDemo);
      oldConfig.set("ext3Label", newConfig.getStr("ext3Name"));
      oldConfig.set("ext3LabelDes", newConfig.getStr("ext3Des"));
    }
    if (StrUtil.isNotEmpty(ext4Id)) {
      JSONObject customeDemo = new JSONObject();
      customeDemo.set("id", ext4Id);
      customeDemo.set("name", newConfig.getStr("ext4Name"));
      customeDemo.set("description", newConfig.getStr("ext4Des"));
      customField.add(customeDemo);
      oldConfig.set("ext4Label", newConfig.getStr("ext4Name"));
      oldConfig.set("ext4LabelDes", newConfig.getStr("ext4Des"));
    }
    if (StrUtil.isEmpty(ext1Id)) {
      String ext1Label = oldConfig.getStr("ext1Label");
      if (StrUtil.isNotEmpty(ext1Label)) {
        oldConfig.remove("ext1Label");
      }
      String ext1LabelDes = oldConfig.getStr("ext1LabelDes");
      if (StrUtil.isNotEmpty(ext1LabelDes)) {
        oldConfig.remove("ext1LabelDes");
      }
    }
    if (StrUtil.isEmpty(ext2Id)) {
      String ext2Label = oldConfig.getStr("ext2Label");
      if (StrUtil.isNotEmpty(ext2Label)) {
        oldConfig.remove("ext2Label");
      }
      String ext2LabelDes = oldConfig.getStr("ext2LabelDes");
      if (StrUtil.isNotEmpty(ext2LabelDes)) {
        oldConfig.remove("ext2LabelDes");
      }
    }
    if (StrUtil.isEmpty(ext3Id)) {
      String ext3Label = oldConfig.getStr("ext3Label");
      if (StrUtil.isNotEmpty(ext3Label)) {
        oldConfig.remove("ext3Label");
      }
      String ext3LabelDes = oldConfig.getStr("ext3LabelDes");
      if (StrUtil.isNotEmpty(ext3LabelDes)) {
        oldConfig.remove("ext3LabelDes");
      }
    }
    if (StrUtil.isEmpty(ext4Id)) {
      String ext4Label = oldConfig.getStr("ext4Label");
      if (StrUtil.isNotEmpty(ext4Label)) {
        oldConfig.remove("ext4Label");
      }
      String ext4LabelDes = oldConfig.getStr("ext4LabelDes");
      if (StrUtil.isNotEmpty(ext4LabelDes)) {
        oldConfig.remove("ext4LabelDes");
      }
    }

    oldConfig.set("customField", customField);
    product.setThirdConfiguration(oldConfig.toString());

    int updateCount = ioTProductMapper.updateDevProduct(product);
    if (updateCount > 0) {
      ioTProductAction.update(product);
      log.info(
          "浜у搧鍏朵粬閰嶇疆鏇存敼={},浜у搧鍏朵粬閰嶇疆鏇存敼鐘舵€?{}锛屼慨鏀逛汉={}",
          product.getProductKey() + product.getName(),
          updateCount,
          product.getCreatorId());
    }
    return updateCount;
  }

  @Override
  @CacheEvict(cacheNames = {"iot_product_log_store_policy"},allEntries = true)
  public int updateDevProductStoreConfig(IoTProductVO storeConfig) {
    // 鑾峰彇浜у搧淇℃伅
    IoTProduct product = ioTProductMapper.selectDevProductById(String.valueOf(storeConfig.getId()));
    if (product == null) {
      throw new IoTException("浜у搧涓嶅瓨鍦?");
    }
    product.setStorePolicyConfiguration(storeConfig.getStorePolicyConfiguration());
    int updateCount = ioTProductMapper.updateDevProduct(product);
    return updateCount;
  }

  @Override
  public void flushNettyServer(String config, String productKey, TcpFlushType type) {
    JSONObject object = new JSONObject();
    object.set("type", ProductFlushType.server.name());
    object.set("productKey", productKey);
    object.set("customType", type.name());
    eventPublisher.publishEvent(EventTopics.PRODUCT_CONFIG_UPDATED, object);
    // 浣跨敤ProtocolClusterService杩涜闆嗙兢鎿嶄綔
    Map<String, ProtocolClusterService> beansOfType =
        SpringUtil.getBeansOfType(ProtocolClusterService.class);
    if (MapUtil.isNotEmpty(beansOfType)) {
      beansOfType.forEach(
          (key, value) -> {
            if (key != null) {
              switch (type) {
                case start -> value.start(productKey);
                case reload -> value.restart(productKey);
                case close -> value.stop(productKey);
              }
            }
          });
    }
  }

  @Override
  public List<IoTProductVO> selectDevProductAllList() {
    return ioTProductMapper.selectDevProductAllList();
  }

  @Override
  public List<IoTProductVO> getGatewayList() {
    List<IoTProductVO> devProductVOS = ioTProductMapper.selectDevProductAllList();
    devProductVOS =
        devProductVOS.stream()
            .filter(devProductVO -> DeviceNode.GATEWAY.name().equals(devProductVO.getDeviceNode()))
            .collect(Collectors.toList());
    return devProductVOS;
  }

  @Override
  public List<IoTProductVO> getGatewaySubDeviceList(String productKey) {
    List<IoTProductVO> devProductVOS = ioTProductMapper.getGatewaySubDeviceList(productKey);
    return devProductVOS;
  }

  @Override
  @CacheEvict(
      cacheNames = {
        "iot_dev_instance_bo",
        "iot_dev_metadata_bo",
        "iot_dev_shadow_bo",
        "iot_dev_action",
        "selectDevCount",
        "supportMQTTNetwork",
        "iot_dev_product_list"
      },
      allEntries = true)
  public int bindCertificate(String productKey, String sslKey) {
    IoTProduct product =
        ioTProductMapper.selectOne(IoTProduct.builder().productKey(productKey).build());
    if (product == null) {
      throw new IoTException("浜у搧涓嶅瓨鍦?);
    }
    JSONObject config = null;
    try {
      config = JSONUtil.parseObj(product.getConfiguration());
    } catch (Exception e) {
      config = new JSONObject();
    }
    config.set("ssl", true);
    config.set("sslKey", sslKey);
    product.setConfiguration(JSONUtil.toJsonStr(config));
    return ioTProductMapper.updateByPrimaryKeySelective(product);
  }

  @Override
  @CacheEvict(
      cacheNames = {
        "iot_dev_instance_bo",
        "iot_dev_metadata_bo",
        "iot_dev_shadow_bo",
        "iot_dev_action",
        "selectDevCount",
        "supportMQTTNetwork",
        "iot_dev_product_list"
      },
      allEntries = true)
  public int unbindCertificate(String productKey) {
    IoTProduct product =
        ioTProductMapper.selectOne(IoTProduct.builder().productKey(productKey).build());
    if (product == null) {
      throw new IoTException("浜у搧涓嶅瓨鍦?);
    }
    JSONObject config = null;
    try {
      config = JSONUtil.parseObj(product.getConfiguration());
    } catch (Exception e) {
      config = new JSONObject();
    }
    config.set("ssl", false);
    config.set("sslKey", "");
    product.setConfiguration(JSONUtil.toJsonStr(config));
    return ioTProductMapper.updateByPrimaryKeySelective(product);
  }

  /** 瀵煎嚭浜у搧瀹屾暣鍖咃紙鍖呭惈鍗忚銆佺綉缁滈厤缃€佺墿妯″瀷锛?鏀寔瀵煎嚭鍚庣洿鎺ュ鍏ヤ娇鐢紝鏃犻渶棰濆閰嶇疆 */
  @Override
  public List<ProductExportPackageDTO> exportProductPackages(IoTProductQuery query) {
    // 鏌ヨ浜у搧鍒楄〃
    List<IoTProductExportVO> products = ioTProductMapper.selectAllDevProductV2List(query);
    if (CollectionUtil.isEmpty(products)) {
      return new ArrayList<>();
    }

    LocalDateTime currentTime = LocalDateTime.now();
    String currentUserId = queryIotUser(SecurityUtils.getUnionId()).getUnionId();

    return products.stream()
        .map(
            exportVO -> {
              ProductExportPackageDTO packageDTO = new ProductExportPackageDTO();
              packageDTO.setExportVersion("1.0");
              packageDTO.setExportTime(
                  currentTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
              packageDTO.setExportUserId(currentUserId);

              // 1. 鏋勫缓浜у搧鍩烘湰淇℃伅
              ProductInfoDTO productInfo =
                  ProductInfoDTO.builder()
                      .productId(exportVO.getProductId())
                      .productKey(exportVO.getProductKey())
                      .productSecret(exportVO.getProductSecret())
                      .thirdPlatform(exportVO.getThirdPlatform())
                      .thirdConfiguration(exportVO.getThirdConfiguration())
                      .companyNo(exportVO.getCompanyNo())
                      .classifiedId(exportVO.getClassifiedId())
                      .classifiedName(exportVO.getClassifiedName())
                      .deviceNode(exportVO.getDeviceNode())
                      .gwProductKey(exportVO.getGwProductKey())
                      .messageProtocol(exportVO.getMessageProtocol())
                      .name(exportVO.getName())
                      .state(exportVO.getState())
                      .describe(exportVO.getDescribe())
                      .storePolicy(exportVO.getStorePolicy())
                      .transportProtocol(exportVO.getTransportProtocol())
                      .photoUrl(exportVO.getPhotoUrl())
                      .configuration(exportVO.getConfiguration())
                      .storePolicyConfiguration(exportVO.getStorePolicyConfiguration())
                      .metadata(exportVO.getMetadata())
                      .thirdDownRequest(exportVO.getThirdDownRequest())
                      .build();
              packageDTO.setProduct(productInfo);

              // 2. 鏌ヨ骞舵瀯寤鸿澶囧崗璁俊鎭?              if (StrUtil.isNotBlank(exportVO.getProductKey())) {
                IoTDeviceProtocol protocol =
                    devProtocolService.selectDevProtocolById(
                        exportVO.getProductKey(), currentUserId);
                if (protocol != null) {
                  DeviceProtocolDTO protocolDTO =
                      DeviceProtocolDTO.builder()
                          .name(protocol.getName())
                          .description(protocol.getDescription())
                          .state(protocol.getState())
                          .type(protocol.getType())
                          .configuration(protocol.getConfiguration())
                          .example(protocol.getExample())
                          .build();
                  packageDTO.setProtocol(protocolDTO);
                }
              }

              // 3. 鏌ヨ骞舵瀯寤虹綉缁滈厤缃俊鎭?TCP/MQTT/UDP)
              if (StrUtil.isNotBlank(exportVO.getProductKey())
                  && (ProtocolModule.tcp.name().equalsIgnoreCase(exportVO.getThirdPlatform())
                      || ProtocolModule.mqtt.name().equalsIgnoreCase(exportVO.getThirdPlatform())
                      || ProtocolModule.udp.name().equalsIgnoreCase(exportVO.getThirdPlatform()))) {
                Network network =
                    networkMapper.selectOne(
                        Network.builder().productKey(exportVO.getProductKey()).build());
                if (network != null) {
                  NetworkConfigDTO networkDTO =
                      NetworkConfigDTO.builder()
                          .type(network.getType())
                          .name(network.getName())
                          .description(network.getDescription())
                          .state(network.getState())
                          .configuration(network.getConfiguration())
                          .build();
                  packageDTO.setNetwork(networkDTO);
                }
              }

              return packageDTO;
            })
        .collect(Collectors.toList());
  }

  /** 瀵煎叆浜у搧瀹屾暣鍖?鑷姩澶勭悊浜у搧銆佸崗璁€佺綉缁滈厤缃€佺墿妯″瀷绛夋墍鏈変俊鎭?*/
  @Override
  @CacheEvict(
      cacheNames = {
        "iot_all_dev_product_list",
        "iot_dev_product_list",
        "supportMQTTNetwork",
        "selectDevProductV4ListNoPage",
        "countDevNumberByProductKey"
      },
      allEntries = true)
  public String importProductPackages(List<ProductExportPackageDTO> packages, String unionId) {
    if (CollectionUtil.isEmpty(packages)) {
      return "瀵煎叆鍖呬负绌?;
    }

    List<IoTProduct> exitProducts = selectDevProductList(new IoTProduct());
    List<String> exitProductKeys =
        exitProducts.stream().map(IoTProduct::getProductKey).collect(Collectors.toList());

    // 缁熻淇℃伅
    AtomicInteger successProducts = new AtomicInteger(0);
    AtomicInteger successProtocols = new AtomicInteger(0);
    AtomicInteger successNetworks = new AtomicInteger(0);
    AtomicInteger duplicateProducts = new AtomicInteger(0);
    AtomicInteger ctwingSuccess = new AtomicInteger(0);
    AtomicInteger ctwingTotal = new AtomicInteger(0);

    List<IoTProduct> failedProducts = new ArrayList<>();

    packages.forEach(
        packageDTO -> {
          try {
            ProductInfoDTO productInfo = packageDTO.getProduct();
            if (productInfo == null) {
              return;
            }

            // 妫€鏌ヤ骇鍝佹槸鍚﹀凡瀛樺湪
            if (exitProductKeys.contains(productInfo.getProductKey())) {
              duplicateProducts.incrementAndGet();
              log.warn(
                  "浜у搧宸插瓨鍦紝璺宠繃瀵煎叆: productKey={}, name={}",
                  productInfo.getProductKey(),
                  productInfo.getName());
              return;
            }

            // 1. 鐢熸垚鏂扮殑ProductKey鍜孭roductSecret
            String newProductKey = RandomUtil.randomString(12);
            String newProductSecret = IdUtil.fastSimpleUUID();

            // 2. 鏋勫缓浜у搧瀹炰綋
            IoTProduct product =
                IoTProduct.builder()
                    .productId(
                        StrUtil.isNotBlank(productInfo.getProductId())
                            ? productInfo.getProductId()
                            : newProductKey)
                    .productKey(newProductKey)
                    .productSecret(newProductSecret)
                    .tags(productInfo.getTags() != null ? productInfo.getTags() : "")
                    .thirdPlatform(productInfo.getThirdPlatform())
                    .thirdConfiguration(
                        StrUtil.isNotBlank(productInfo.getThirdConfiguration())
                            ? productInfo.getThirdConfiguration()
                            : thirdConfig)
                    .companyNo(productInfo.getCompanyNo())
                    .classifiedId("100100") // 浣跨敤榛樿鍒嗙被
                    .classifiedName("楠岃瘉(beta)")
                    .deviceNode(productInfo.getDeviceNode())
                    .gwProductKey(productInfo.getGwProductKey())
                    .messageProtocol(productInfo.getMessageProtocol())
                    .name(productInfo.getName())
                    .creatorId(unionId) // 浣跨敤瀵煎叆浜轰綔涓哄垱寤鸿€?                    .state(productInfo.getState())
                    .describe(productInfo.getDescribe())
                    .storePolicy(
                        StrUtil.isNotBlank(productInfo.getStorePolicy())
                            ? productInfo.getStorePolicy()
                            : "mysql")
                    .transportProtocol(
                        StrUtil.isNotBlank(productInfo.getTransportProtocol())
                            ? productInfo.getTransportProtocol()
                            : productInfo.getThirdPlatform())
                    .photoUrl(productInfo.getPhotoUrl())
                    .configuration(
                        StrUtil.isNotBlank(productInfo.getConfiguration())
                            ? productInfo.getConfiguration()
                            : buildProductCfg(null))
                    .storePolicyConfiguration(productInfo.getStorePolicyConfiguration())
                    .metadata(
                        StrUtil.isNotBlank(productInfo.getMetadata())
                            ? productInfo.getMetadata()
                            : defaultMetadata)
                    .thirdDownRequest(productInfo.getThirdDownRequest())
                    .createTime(new Date())
                    .build();

            // 3. 澶勭悊CTWing浜у搧锛堥渶瑕佽皟鐢ㄧ涓夋柟骞冲彴鍒涘缓锛?            if (ProtocolModule.ctaiot.name().equals(product.getThirdPlatform())) {
              ctwingTotal.incrementAndGet();
              if (StrUtil.isNotBlank(product.getThirdDownRequest())) {
                JSONObject downRequest = JSONUtil.parseObj(product.getThirdDownRequest());
                downRequest.set("creatorId", unionId);
                product.setThirdDownRequest(JSONUtil.toJsonStr(downRequest));

                R r =
                    IoTDownlFactory.safeInvokeDown(
                        ProtocolModule.ctaiot.name(),
                        IoTConstant.DOWN_TO_THIRD_PLATFORM,
                        product.getThirdDownRequest());
                if (!R.SUCCESS.equals(r.getCode())) {
                  failedProducts.add(product);
                  log.error("CTWing浜у搧鍒涘缓澶辫触: productKey={}, error={}", newProductKey, r.getMsg());
                  return;
                }
                ctwingSuccess.incrementAndGet();
              }
            }

            // 4. 鎻掑叆浜у搧
            int inserted = ioTProductMapper.insertDevProduct(product);
            if (inserted > 0) {
              successProducts.incrementAndGet();
              exitProductKeys.add(newProductKey); // 娣诲姞鍒板凡瀛樺湪鍒楄〃锛岄槻姝㈠悗缁噸澶?
              // 5. 瀵煎叆璁惧鍗忚
              DeviceProtocolDTO protocolDTO = packageDTO.getProtocol();
              if (protocolDTO != null && StrUtil.isNotBlank(protocolDTO.getConfiguration())) {
                IoTDeviceProtocol protocol =
                    IoTDeviceProtocol.builder()
                        .id(newProductKey) // 浣跨敤鏂扮殑ProductKey浣滀负鍗忚ID
                        .name(
                            StrUtil.isNotBlank(protocolDTO.getName())
                                ? protocolDTO.getName()
                                : productInfo.getName())
                        .description(protocolDTO.getDescription())
                        .state(protocolDTO.getState())
                        .type(protocolDTO.getType())
                        .configuration(protocolDTO.getConfiguration())
                        .example(protocolDTO.getExample())
                        .createTime(new Date())
                        .build();

                // 鏇存柊鍗忚閰嶇疆涓殑provider涓烘柊鐨凱roductKey
                if (StrUtil.isNotBlank(protocol.getConfiguration())) {
                  JSONObject protocolConfig = JSONUtil.parseObj(protocol.getConfiguration());
                  protocolConfig.set("provider", newProductKey);
                  protocol.setConfiguration(JSONUtil.toJsonStr(protocolConfig));
                }

                int protocolInserted = devProtocolService.insertDevProtocol(protocol);
                if (protocolInserted > 0) {
                  successProtocols.incrementAndGet();
                }
              }

              // 6. 瀵煎叆缃戠粶閰嶇疆锛圱CP/MQTT锛?              NetworkConfigDTO networkDTO = packageDTO.getNetwork();
              if (networkDTO != null && StrUtil.isNotBlank(networkDTO.getConfiguration())) {
                Network network =
                    Network.builder()
                        .type(networkDTO.getType())
                        .productKey(newProductKey) // 浣跨敤鏂扮殑ProductKey
                        .unionId(newProductKey) // 浣跨敤鏂扮殑ProductKey浣滀负unionId
                        .name(
                            StrUtil.isNotBlank(networkDTO.getName())
                                ? networkDTO.getName()
                                : productInfo.getName())
                        .description(networkDTO.getDescription())
                        .state(networkDTO.getState() != null ? networkDTO.getState() : false)
                        .configuration(networkDTO.getConfiguration())
                        .createUser(unionId)
                        .createDate(new Date())
                        .build();

                int networkInserted = networkMapper.insert(network);
                if (networkInserted > 0) {
                  successNetworks.incrementAndGet();

                  // 濡傛灉缃戠粶鏄惎鐢ㄧ姸鎬侊紝鍚姩鐩戝惉
                  if (Boolean.TRUE.equals(network.getState())) {
                    try {
                      flushNettyServer(
                          network.getConfiguration(), newProductKey, TcpFlushType.start);
                    } catch (Exception e) {
                      log.error("鍚姩缃戠粶鐩戝惉澶辫触: productKey={}, error={}", newProductKey, e.getMessage());
                    }
                  }
                }
              }

              // 7. 瑙﹀彂浜у搧鍒涘缓浜嬩欢
              ioTProductAction.create(newProductKey, unionId);
            }
          } catch (Exception e) {
            log.error("瀵煎叆浜у搧鍖呭け璐? {}", e.getMessage(), e);
          }
        });

    // 鏋勫缓瀵煎叆缁撴灉鎶ュ憡
    String result =
        String.format(
            "瀵煎叆瀹屾垚锛佹€昏锛?d 涓骇鍝佸寘銆俓n"
                + "鉁?鎴愬姛瀵煎叆浜у搧锛?d 涓猏n"
                + "鉁?鎴愬姛瀵煎叆鍗忚锛?d 涓猏n"
                + "鉁?鎴愬姛瀵煎叆缃戠粶閰嶇疆锛?d 涓猏n"
                + "鉁?CTWing浜у搧锛氭€昏 %d 涓紝鎴愬姛 %d 涓猏n"
                + "鈿?璺宠繃閲嶅浜у搧锛?d 涓猏n"
                + "鉁?澶辫触浜у搧锛?d 涓?,
            packages.size(),
            successProducts.get(),
            successProtocols.get(),
            successNetworks.get(),
            ctwingTotal.get(),
            ctwingSuccess.get(),
            duplicateProducts.get(),
            failedProducts.size());

    log.info("浜у搧鍖呭鍏ュ畬鎴? {}", result);
    return result;
  }
}

