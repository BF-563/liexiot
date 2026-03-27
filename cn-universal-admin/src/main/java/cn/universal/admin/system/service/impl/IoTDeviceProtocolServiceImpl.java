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

package cn.universal.admin.system.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.admin.common.service.BaseServiceImpl;
import cn.universal.admin.system.service.IoTDeviceProtocolService;
import cn.universal.common.constant.IoTConstant.ProductFlushType;
import cn.universal.common.event.EventTopics;
import cn.universal.common.event.ProtocolUpdatedEvent;
import cn.universal.common.event.processer.EventPublisher;
import cn.universal.common.exception.IoTException;
import cn.universal.core.protocol.jar.ProtocolCodecJar;
import cn.universal.core.protocol.jscrtipt.JsMethodExtractor;
import cn.universal.core.protocol.jscrtipt.ProtocolCodecJscript;
import cn.universal.core.protocol.magic.MagicScriptMethodExtractor;
import cn.universal.core.protocol.magic.ProtocolCodecMagic;
import cn.universal.dm.device.service.impl.IoTCacheRemoveService;
import cn.universal.ossm.service.ISysOssService;
import cn.universal.persistence.entity.IoTDeviceProtocol;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.bo.IoTDeviceProtocolBO;
import cn.universal.persistence.mapper.IoTDeviceProtocolMapper;
import jakarta.annotation.Resource;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 璁惧鍗忚Service涓氬姟灞傚鐞?@Author ruoyi
 *
 * @since 2023-01-06
 */
@Service
@Slf4j
public class IoTDeviceProtocolServiceImpl extends BaseServiceImpl
    implements IoTDeviceProtocolService {

  @Resource private IoTDeviceProtocolMapper ioTDeviceProtocolMapper;
  @Resource private ISysOssService ossService;

  @Resource private IoTCacheRemoveService iotCacheRemoveService;

  @Resource private EventPublisher eventPublisher;

  @Resource private ApplicationEventPublisher applicationEventPublisher;

  @Override
  public int countProtocol(String id) {
    return ioTDeviceProtocolMapper.selectCount(IoTDeviceProtocol.builder().id(id).build());
  }

  /**
   * 鏌ヨ璁惧鍗忚
   *
   * @param id 璁惧鍗忚涓婚敭
   * @return 璁惧鍗忚
   */
  @Override
  public IoTDeviceProtocol selectDevProtocolById(String id, String unionId) {
    return ioTDeviceProtocolMapper.selectDevProtocolById(id, unionId);
  }

  @Override
  public int countByProvider(String provider) {
    return ioTDeviceProtocolMapper.countByProvider(provider);
  }

  /**
   * 鏌ヨ璁惧鍗忚鍒楄〃
   *
   * @param ioTDeviceProtocol 璁惧鍗忚
   * @return 璁惧鍗忚
   */
  @Override
  @Transactional
  public List<IoTDeviceProtocol> selectDevProtocolList(
      IoTDeviceProtocol ioTDeviceProtocol, IoTUser iotUser) {
    return ioTDeviceProtocolMapper.selectDevProtocolList(
        ioTDeviceProtocol, iotUser.isAdmin() ? null : iotUser.getUnionId());
  }

  /**
   * 鏂板璁惧鍗忚
   *
   * @param ioTDeviceProtocol 璁惧鍗忚
   * @return 缁撴灉
   */
  @Override
  @CacheEvict(
      cacheNames = {"iot_dev_product_list", "iot_protocol_def", "selectProtocolDefNoScript"},
      allEntries = true)
  public int insertDevProtocol(IoTDeviceProtocol ioTDeviceProtocol) {
    return ioTDeviceProtocolMapper.insertDevProtocol(ioTDeviceProtocol);
  }

  @Override
  public int insertList(List<IoTDeviceProtocol> ioTDeviceProtocolList) {
    return ioTDeviceProtocolMapper.insertProtocolList(ioTDeviceProtocolList);
  }

  /**
   * 淇敼璁惧鍗忚
   *
   * @param ioTDeviceProtocolBO 璁惧鍗忚
   * @return 缁撴灉
   */
  @Override
  @Transactional
  @CacheEvict(
      cacheNames = {"iot_dev_product_list", "iot_protocol_def", "selectProtocolDefNoScript"},
      allEntries = true)
  public int updateDevProtocol(IoTDeviceProtocolBO ioTDeviceProtocolBO, IoTUser iotUser) {
    IoTDeviceProtocol ioTDeviceProtocol =
        BeanUtil.toBean(ioTDeviceProtocolBO, IoTDeviceProtocol.class);
    IoTDeviceProtocol oldIoTDeviceProtocol =
        ioTDeviceProtocolMapper.selectDevProtocolById(
            ioTDeviceProtocol.getId(), iotUser.getIdentity() != 0 ? iotUser.getUnionId() : null);
    if (ObjectUtil.isNull(oldIoTDeviceProtocol)) {
      throw new IoTException("璇ュ崗璁病鏈夋搷浣滄潈闄愶紒");
    }
    JSONObject config = JSONUtil.parseObj(oldIoTDeviceProtocol.getConfiguration());
    if ("jar".equals(ioTDeviceProtocolBO.getType())) {
      // 鐘舵€佸彉鏇?      if (ioTDeviceProtocolBO.getUrl() == null) {
        if (iotUser.getIdentity() != 0) {
          throw new IoTException("璇疯仈绯荤鐞嗗憳瀹℃牳鎻掍欢鍚庡彂甯?);
        }
        return ioTDeviceProtocolMapper.updateDevProtocol(ioTDeviceProtocol);

      } else {
        if (!ioTDeviceProtocolBO.getFileName().equals(config.getStr("provider"))) {
          ioTDeviceProtocol.setState((byte) 0);
        }
        if ("jscript".equals(oldIoTDeviceProtocol.getType())) {
          ioTDeviceProtocol.setState((byte) 0);
        }
      }
    }

    if ("jar".equals(oldIoTDeviceProtocol.getType())) {
      // 鍒犻櫎鏃ss璧勬簮
      if (!config.getStr("location").equals(ioTDeviceProtocolBO.getUrl())) {
        //        JSONObject object1 = JSONUtil.parseObj(oldIoTDeviceProtocol.getConfiguration());
        String[] a = {config.getStr("location")};
        ossService.deleteWithValidByUrls(a, false);
        ioTDeviceProtocol.setState((byte) 0);
      }
    }
    JSONObject object = new JSONObject();
    String provider = oldIoTDeviceProtocol.getId();
    if ("jscript".equals(ioTDeviceProtocolBO.getType())) {
      provider = ioTDeviceProtocolBO.getId();
      object.set("needBs4Decode", ioTDeviceProtocolBO.getNeedBs4Decode());
      object.set("location", ioTDeviceProtocolBO.getJscript());
      object.set("provider", provider);
      Set<String> strings = JsMethodExtractor.extractMethodNames(ioTDeviceProtocolBO.getJscript());
      Collection<String> intersection = CollUtil.intersection(method, strings);
      if (CollUtil.isEmpty(intersection)) {
        throw new IoTException("棰勭紪璇戝け璐?娌℃湁鍖呭惈浠讳綍涓€涓湁鏁堟柟娉?);
      }
      object.set("supportMethods", intersection);

    } else if ("magic".equals(ioTDeviceProtocolBO.getType())) {
      Set<String> supportMethods =
          MagicScriptMethodExtractor.extractSupportMethods(
              ioTDeviceProtocolBO.getJscript(), method);
      object.set("needBs4Decode", ioTDeviceProtocolBO.getNeedBs4Decode());
      object.set("location", ioTDeviceProtocolBO.getJscript());
      object.set("provider", provider);
      if (CollUtil.isEmpty(supportMethods)) {
        throw new IoTException("棰勭紪璇戝け璐?娌℃湁鍖呭惈浠讳綍涓€涓湁鏁堟柟娉?);
      }
      object.put("supportMethods", supportMethods);

    } else {
      provider = ioTDeviceProtocolBO.getFileName();
      object.set("provider", ioTDeviceProtocolBO.getFileName());
      object.set("location", ioTDeviceProtocolBO.getUrl());
    }
    ioTDeviceProtocol.setConfiguration(object.toString());
    int rows = ioTDeviceProtocolMapper.updateDevProtocol(ioTDeviceProtocol);
    if (rows > 0) {
      JSONObject object1 = new JSONObject();
      object1.set("type", ProductFlushType.script.name());
      object1.set("provider", provider);
      if ("jscript".equals(ioTDeviceProtocolBO.getType())) {
        object1.set("customType", "jscript");
        eventPublisher.publishEvent(EventTopics.PROTOCOL_UPDATED, object1);
        //        ProtocolCodecJscript.getInstance().remove(provider);
      } else if ("magic".equals(ioTDeviceProtocolBO.getType())) {
        object1.set("customType", "magic");
        eventPublisher.publishEvent(EventTopics.PROTOCOL_UPDATED, object1);
      } else {
        object1.set("customType", "jar");
        eventPublisher.publishEvent(EventTopics.PROTOCOL_UPDATED, object1);
      }
      // 娓呴櫎鍗忚鐩稿叧鐨勬墍鏈夌紦瀛?      iotCacheRemoveService.removeDevProtocolCache();

      // 鍙戝竷鍗忚鏇存柊浜嬩欢锛岄€氱煡鐩稿叧缁勪欢娓呯悊缂撳瓨
      applicationEventPublisher.publishEvent(
          new ProtocolUpdatedEvent(this, ioTDeviceProtocol.getId(), ioTDeviceProtocolBO.getType()));
    }
    return rows;
  }

  /**
   * 鎵归噺鍒犻櫎璁惧鍗忚
   *
   * @param ids 闇€瑕佸垹闄ょ殑璁惧鍗忚涓婚敭
   * @return 缁撴灉
   */
  @Override
  @Transactional
  @CacheEvict(
      cacheNames = {"iot_dev_product_list", "iot_protocol_def", "selectProtocolDefNoScript"},
      allEntries = true)
  public int deleteDevProtocolByIds(String[] ids) {
    List<IoTDeviceProtocol> list = ioTDeviceProtocolMapper.selectDevProtocolByIds(ids);
    String[] a =
        list.stream()
            .filter(s -> "jar".equals(s.getType()))
            .map(
                i -> {
                  JSONObject object1 = JSONUtil.parseObj(i.getConfiguration());
                  return object1.getStr("location");
                })
            .toArray(String[]::new);
    ossService.deleteWithValidByUrls(a, false);
    int rs = ioTDeviceProtocolMapper.deleteDevProtocolByIds(ids);
    // 鍒犻櫎缂栬В鐮佺紦瀛?    list.stream()
        .forEach(
            s -> {
              String provider = null;
              if ("jscript".equals(s.getType())) {
                provider = s.getId();
                ProtocolCodecJscript.getInstance().remove(provider);
              } else if ("magic".equals(s.getType())) {
                provider = s.getId();
                ProtocolCodecMagic.getInstance().remove(provider);
              } else {
                provider = s.toDefinition().getProvider();
                ProtocolCodecJar.getInstance().remove(provider);
              }
            });
    return rs;
  }

  /**
   * 鍒犻櫎璁惧鍗忚淇℃伅
   *
   * @param id 璁惧鍗忚涓婚敭
   * @return 缁撴灉
   */
  @Override
  @CacheEvict(
      cacheNames = {"iot_dev_product_list", "iot_protocol_def", "selectProtocolDefNoScript"},
      allEntries = true)
  public int deleteDevProtocolById(String id) {
    return ioTDeviceProtocolMapper.deleteDevProtocolById(id);
  }

  /**
   * 鏌ヨ鏈垱寤哄崗璁殑浜у搧鍒楄〃锛堝綊灞炰汉涓哄綋鍓嶇敤鎴凤級
   *
   * @param unionId 鐢ㄦ埛unionId
   * @param searchKey 鎼滅储鍏抽敭璇嶏紙浜у搧鍚嶇О鎴杙roductKey锛?   * @return 浜у搧鍒楄〃
   */
  @Override
  public List<IoTProduct> selectProductsWithoutProtocol(String unionId, String searchKey) {
    return ioTDeviceProtocolMapper.selectProductsWithoutProtocol(unionId, searchKey);
  }
}

