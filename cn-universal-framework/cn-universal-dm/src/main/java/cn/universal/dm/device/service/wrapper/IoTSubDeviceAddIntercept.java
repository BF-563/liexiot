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

package cn.universal.dm.device.service.wrapper;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.universal.common.constant.IoTConstant.DeviceNode;
import cn.universal.common.constant.IoTConstant.DownCmd;
import cn.universal.common.domain.R;
import cn.universal.core.message.DownRequest;
import cn.universal.core.message.SubDevice;
import cn.universal.dm.device.service.sub.strategy.SubDeviceIdGeneratorStrategy;
import cn.universal.persistence.base.IoTDownWrapper;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.mapper.IoTDeviceMapper;
import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/** 瀛愯澶囬€昏緫鏍￠獙 */
@Service("ioTSubDeviceAddIntercept")
@Slf4j
public class IoTSubDeviceAddIntercept implements IoTDownWrapper {

  @Resource private IoTDeviceMapper ioTDeviceMapper;
  @Resource private SubDeviceIdGeneratorStrategy subDeviceIdGeneratorStrategy;

  @Override
  public R beforeDownAction(IoTProduct product, Object data, DownRequest downRequest) {
    /*杩斿洖鐨凴涓嶄负绌猴紝浼氬奖鍝嶅悗缁祦绋嬶紝姝ゅ鍙仛鍙傛暟鐨勮ˉ鍏?/
    if (product == null) {
      return null;
    }
    if (downRequest.getCmd() == null) {
      return null;
    }
    if (DownCmd.DEV_ADD.equals(downRequest.getCmd())
        || DownCmd.DEV_ADDS.equals(downRequest.getCmd())) {
      return doGwSubDeviceAdd(product, data, downRequest);
    }
    if (DownCmd.DEV_DEL.equals(downRequest.getCmd())) {
      List<IoTDevice> ioTDevices =
          ioTDeviceMapper.selectSubDeviceByGw(
              downRequest.getProductKey(), downRequest.getDeviceId());
      if (CollUtil.size(ioTDevices) > 0) {
        return R.error("瀛樺湪瀛愯澶囷紝鏃犳硶鍒犻櫎");
      }
    }
    return null;
  }

  private R doGwSubDeviceAdd(IoTProduct product, Object data, DownRequest downRequest) {
    if (!DeviceNode.GATEWAY_SUB_DEVICE.name().equals(product.getDeviceNode())) {
      return null;
    }
    if (StrUtil.isBlank(product.getGwProductKey())) {
      return R.error("娣诲姞缃戝叧瀛愯澶?璇峰厛缁戝畾缃戝叧");
    }
    // 濡傛灉鏄綉鍏冲瓙璁惧锛屽垯鍒ゆ柇鏄惁缁戝畾浜嗙綉鍏?    downRequest.setGwProductKey(product.getGwProductKey());
    R<Void> error = buildGwDeviceId(data, downRequest);
    if (error != null) {
      return error;
    }
    // 寮哄埗瀛愯澶囩殑deviceId锛氱埗璁惧deviceId+slaveAddress
    if (StrUtil.isNotBlank(downRequest.getSlaveAddress())) {
      String subDeviceId =
          subDeviceIdGeneratorStrategy.generateSubDeviceId(
              product.getGwProductKey(),
              downRequest.getGwDeviceId(),
              SubDevice.builder().slaveAddress(downRequest.getSlaveAddress()).build());
      downRequest.setDeviceId(subDeviceId);
    }
    return null;
  }

  private R<Void> buildGwDeviceId(Object data, DownRequest downRequest) {
    Map<String, Object> downData = buildMap(data);
    String gwDeviceId = downRequest.getGwDeviceId();
    if (StrUtil.isBlank(gwDeviceId)) {
      String gwDeviceIdFromData = (String) downData.get("gwDeviceId");
      String extDeviceId = downRequest.getExtDeviceId();
      String extDeviceIdFromData = (String) downData.get("extDeviceId");
      // 渚濇浠庝笉鍚屾潵婧愯幏鍙杇wDeviceId
      if (StrUtil.isNotBlank(gwDeviceIdFromData)) {
        downRequest.setGwDeviceId(gwDeviceIdFromData);
      } else if (StrUtil.isNotBlank(extDeviceId)) {
        downRequest.setGwDeviceId(extDeviceId);
      } else if (StrUtil.isNotBlank(extDeviceIdFromData)) {
        downRequest.setGwDeviceId(extDeviceIdFromData);
      } else {
        return R.error("娣诲姞瀛愯澶囷紝蹇呴』鎼哄甫缃戝叧璁惧gwDeviceId");
      }
    }
    if (StrUtil.isBlank(downRequest.getSlaveAddress())) {
      downRequest.setSlaveAddress((String) downData.get("slaveAddress"));
    }
    return null;
  }

  private Map<String, Object> buildMap(Object data) {
    if (data == null) {
      return new HashMap<>();
    }
    return BeanUtil.beanToMap(data);
  }
}

