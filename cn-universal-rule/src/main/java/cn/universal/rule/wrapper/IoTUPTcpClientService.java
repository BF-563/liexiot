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

package cn.universal.rule.wrapper;

import cn.hutool.core.collection.CollectionUtil;
import cn.universal.persistence.base.BaseUPRequest;
import cn.universal.persistence.base.IoTUPWrapper;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2023/1/20
 */
@Service("iotUPTcpClientService")
@Slf4j
public class IoTUPTcpClientService implements IoTUPWrapper<BaseUPRequest> {

  // 809鍗忚杞彂 骞挎挱
  @Override
  @Async
  public void beforePush(List<BaseUPRequest> baseUPRequests) {
    if (CollectionUtil.isEmpty(baseUPRequests)) {
      return;
    }
    //    baseUPRequests.stream().forEach(baseUPRequest -> {
    //      IoTDeviceDTO instanceBO = baseUPRequest.getIoTDeviceDTO();
    //      //tcp 809鍗忚鎺ㄩ€佺涓夋柟
    //      log.info("809鍗忚鎺ㄩ€佺涓夋柟={}", instanceBO);
    //    });
  }
}

