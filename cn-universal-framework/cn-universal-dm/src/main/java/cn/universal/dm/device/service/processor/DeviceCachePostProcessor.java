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

import cn.universal.core.message.DownRequest;
import cn.universal.persistence.base.IoTDevicePostProcessor;
import cn.universal.persistence.dto.IoTDeviceDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * 璁惧缂撳瓨鍚庣疆澶勭悊鍣? *
 * <p>璐熻矗鍦ㄨ澶囩敓鍛藉懆鏈熸搷浣滃悗娓呯悊鐩稿叧缂撳瓨
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@Component
@Slf4j
public class DeviceCachePostProcessor implements IoTDevicePostProcessor {

  @Resource private StringRedisTemplate stringRedisTemplate;

  @Override
  public String getName() {
    return "DeviceCachePostProcessor";
  }

  @Override
  public int getOrder() {
    return 200; // 杈冧綆浼樺厛绾э紝鍦ㄧ綉鍏冲叧绯诲鐞嗗櫒涔嬪悗鎵ц
  }

  @Override
  public boolean supports(Operation operation) {
    // 鏀寔鎵€鏈夋搷浣滅被鍨?    return true;
  }

  @Override
  public void process(Operation operation, IoTDeviceDTO deviceDTO, DownRequest downRequest) {
    try {
      String deviceKey = deviceDTO.getProductKey() + deviceDTO.getDeviceId();

      // 娓呯悊璁惧鐩稿叧鐨勭紦瀛?      String[] cacheKeys = {
        "device:" + deviceKey,
        "device_metadata:" + deviceKey,
        "device_shadow:" + deviceKey,
        "online:" + deviceKey,
        "offline:" + deviceKey
      };
      // TODO 鏆傛椂涓嶅嚭浠讳綍澶勭悊
      //      for (String cacheKey : cacheKeys) {
      //        Boolean deleted = stringRedisTemplate.delete(cacheKey);
      //        if (Boolean.TRUE.equals(deleted)) {
      //          log.debug("娓呯悊璁惧缂撳瓨鎴愬姛: {}", cacheKey);
      //        }
      //      }

      log.info(
          "璁惧缂撳瓨娓呯悊瀹屾垚, operation={}, deviceId={}, productKey={}",
          operation,
          deviceDTO.getDeviceId(),
          deviceDTO.getProductKey());

    } catch (Exception e) {
      log.warn(
          "璁惧缂撳瓨娓呯悊澶辫触, operation={}, deviceId={}: {}",
          operation,
          deviceDTO.getDeviceId(),
          e.getMessage(),
          e);
    }
  }
}

