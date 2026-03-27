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

package cn.universal.persistence.base;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.constant.IoTConstant.DownCmd;
import cn.universal.common.domain.R;
import cn.universal.core.message.DownRequest;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.mapper.IoTDeviceMapper;
import cn.universal.persistence.mapper.IoTProductMapper;
import cn.universal.persistence.mapper.SupportMapAreasMapper;
import jakarta.annotation.Resource;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;

/** 鎸囦护涓嬪彂鍖呰绫?*/
@Slf4j
public abstract class IoTDownAdapter<T extends BaseDownRequest> {

  @Resource private StringRedisTemplate stringRedisTemplate;

  @Resource
  @Qualifier("ioTDeviceActionBeforeService")
  private IoTDeviceLifeCycle ioTDeviceLifeCycle;

  @Resource private IoTDeviceExtendService deviceExtTemplate;

  @Resource private SupportMapAreasMapper supportMapAreasMapper;

  @Resource private IoTDeviceMapper ioTDeviceMapper;

  @Resource private IoTProductMapper ioTProductMapper;
  private String CUSTOM_FIELD = "customField";
  private String SLAVE_ADDRESS = "slaveAddress";

  /**
   * iot_product
   *
   * <p>{third_configuration}瀛楁閰嶇疆JSON
   *
   * <p>customField
   *
   * <p>[娣诲姞璁惧]鏍￠獙->data涓槸鍚﹀寘鍚嚜瀹氫箟瀛楁
   */
  protected R beforeDownAction(IoTProduct product, Object data, DownRequest downRequest) {
    deviceExtTemplate.downExt(downRequest);
    Map<String, IoTDownWrapper> downWrapperMap = SpringUtil.getBeansOfType(IoTDownWrapper.class);
    if (MapUtil.isNotEmpty(downWrapperMap)) {
      for (Map.Entry<String, IoTDownWrapper> entry : downWrapperMap.entrySet()) {
        IoTDownWrapper iotDownWrapper = entry.getValue();
        R r = iotDownWrapper.beforeDownAction(product, data, downRequest);
        if (r != null) {
          return r;
        }
      }
    }
    ioTDeviceLifeCycle.create(downRequest.getProductKey(), downRequest.getDeviceId(), downRequest);
    return null;
  }

  /** 璋冪敤鍏ㄥ眬鍔熻兘鍑芥暟 濡傛灉娌℃湁鍖归厤鍒拌繑鍥瀗ull */
  protected R callGlobalFunction(IoTProduct product, IoTDevice ioTDevice, DownRequest downRequest) {
    Map<String, IoTDownWrapper> downWrapperMap = SpringUtil.getBeansOfType(IoTDownWrapper.class);
    if (MapUtil.isNotEmpty(downWrapperMap)) {
      for (Map.Entry<String, IoTDownWrapper> entry : downWrapperMap.entrySet()) {
        IoTDownWrapper iotDownWrapper = entry.getValue();
        R r = iotDownWrapper.beforeFunctionOrConfigDown(product, ioTDevice, downRequest);
        if (r != null) {
          return r;
        }
      }
    }
    return null;
  }

  /** 璁惧澧炲姞-鍓嶇疆澶勭悊 */
  protected void finalDown_Add(
      Map<String, Object> config, IoTProduct product, DownRequest downRequest, Object data) {
    buildCustomField_Add(config, product, downRequest, data);
    buildSubDeviceAddress(config, downRequest);
  }

  /** 璁惧鏇存柊-鍚庣疆澶勭悊 */
  protected void finalDown_Update(IoTDevice ioTDevice, DownRequest downRequest) {
    buildSubDeviceAddress(ioTDevice, downRequest);
  }

  /** 璁剧疆瀛愯澶囩殑鍦板潃淇℃伅 */
  private void buildSubDeviceAddress(Map<String, Object> config, DownRequest downRequest) {
    try {
      if ((DownCmd.DEV_UPDATE.equals(downRequest.getCmd())
              || DownCmd.DEV_ADD.equals(downRequest.getCmd())
              || DownCmd.DEV_ADDS.equals(downRequest.getCmd()))
          && StrUtil.isNotBlank(downRequest.getSlaveAddress())) {
        IoTProduct subDeviceProduct =
            ioTProductMapper.getProductByProductKey(downRequest.getProductKey());
        String slaveAddress = downRequest.getSlaveAddress();
        config.put("slaveAddress", slaveAddress);
        config.put("transportProtocol", subDeviceProduct.getMessageProtocol());
      }
    } catch (Exception e) {
      log.warn("buildSubDevice_Update={}", e);
    }
  }

  /** 璁剧疆瀛愯澶囩殑鍦板潃淇℃伅 */
  private void buildSubDeviceAddress(IoTDevice ioTDevice, DownRequest downRequest) {
    try {
      if (ioTDevice != null
          && (DownCmd.DEV_UPDATE.equals(downRequest)
              || DownCmd.DEV_ADD.equals(downRequest)
              || DownCmd.DEV_ADDS.equals(downRequest))
          && StrUtil.isNotBlank(downRequest.getSlaveAddress())) {
        IoTProduct subDeviceProduct =
            ioTProductMapper.getProductByProductKey(ioTDevice.getProductKey());
        String slaveAddress = downRequest.getSlaveAddress();
        JSONObject cfg = JSONUtil.parseObj(ioTDevice.getConfiguration());
        cfg.set("slaveAddress", slaveAddress);
        cfg.set("transportProtocol", subDeviceProduct.getMessageProtocol());
        ioTDevice.setConfiguration(JSONUtil.toJsonStr(cfg));
      }
    } catch (Exception e) {
      log.warn("buildSubDevice_Update={}", e);
    }
  }

  /** 璁剧疆 */
  private void buildCustomField_Add(
      Map<String, Object> config, IoTProduct product, DownRequest downRequest, Object data) {
    try {
      if (product != null
          && StrUtil.isNotBlank(product.getThirdConfiguration())
          && DownCmd.DEV_ADD.equals(downRequest.getCmd())) {
        JSONObject jsonObject = JSONUtil.parseObj(product.getThirdConfiguration());
        JSONArray customFields = jsonObject.getJSONArray(CUSTOM_FIELD);
        if (jsonObject == null || customFields == null || customFields.size() <= 0) {
          return;
        }
        for (Object obj : customFields) {
          JSONObject object = (JSONObject) obj;
          Object fieldValue = BeanUtil.getFieldValue(data, object.getStr("id"));
          config.put(object.getStr("id"), fieldValue);
        }
      }
    } catch (Exception e) {
      log.warn("buildCustomField_Add={}", e);
    }
  }

  /** 淇濆瓨鍙戦€佹寚浠?*/
  protected void storeCommandToRedis(String productKey, String deviceId, Object data) {
    String value =
        stringRedisTemplate
            .opsForValue()
            .get(IoTConstant.REDIS_STORE_COMMAND + ":" + productKey + ":" + deviceId);
    if (StrUtil.isBlank(value)) {
      stringRedisTemplate
          .opsForValue()
          .set(
              IoTConstant.REDIS_STORE_COMMAND + ":" + productKey + ":" + deviceId,
              JSONUtil.toJsonStr(Stream.of(data).collect(Collectors.toList())),
              3,
              TimeUnit.DAYS);
    } else {
      JSONArray ar = JSONUtil.parseArray(value);
      JSONArray ne = keepLatestFunction(ar, data);
      //      ar.add(data);
      stringRedisTemplate
          .opsForValue()
          .set(
              IoTConstant.REDIS_STORE_COMMAND + ":" + productKey + ":" + deviceId,
              JSONUtil.toJsonStr(ne),
              3,
              TimeUnit.DAYS);
    }
  }

  /** 鍚屼竴function淇濈暀鏈€鍚庝竴鏉℃寚浠?*/
  private JSONArray keepLatestFunction(JSONArray array, Object data) {
    JSONArray result = new JSONArray();
    AtomicBoolean isOldData = new AtomicBoolean(false);
    array.forEach(
        o -> {
          String originFunction = JSONUtil.parseObj(o).getJSONObject("function").getStr("function");
          String latestFunction =
              JSONUtil.parseObj(data).getJSONObject("function").getStr("function");
          if (originFunction.equals(latestFunction)) {
            result.add(data);
            isOldData.set(true);
          } else {
            result.add(o);
          }
        });
    if (!isOldData.get()) {
      result.add(data);
    }
    return result;
  }
}

