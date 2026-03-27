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

package cn.universal.databridge.processor;

import cn.hutool.core.collection.CollectionUtil;
import cn.universal.databridge.manager.DataBridgeManager;
import cn.universal.persistence.base.BaseUPRequest;
import jakarta.annotation.Resource;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 鏁版嵁妗ユ帴鎺ㄩ€佸悗澶勭悊鍣?鍦ㄦ帹閫佸悗鎵ц鏁版嵁妗ユ帴
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@Component
@Slf4j
public class DataBridgeAfterPushProcessor {

  @Resource private DataBridgeManager dataBridgeManager;

  @Value("${databridge.enabled:false}")
  private boolean dataBridgeEnabled;

  /** 鍦ㄦ帹閫佸悗鎵ц鏁版嵁妗ユ帴 */
  public void executeAfterPush(List<BaseUPRequest> upRequests) {
    if (CollectionUtil.isEmpty(upRequests) || !dataBridgeEnabled) {
      return;
    }

    log.debug("[鏁版嵁妗ユ帴] 寮€濮嬪鐞?{} 鏉℃秷鎭?, upRequests.size());

    try {
      // 寮傛鎵ц鏁版嵁妗ユ帴
      dataBridgeManager.processDeviceData(upRequests);
    } catch (Exception e) {
      log.error("[鏁版嵁妗ユ帴] 澶勭悊寮傚父: {}", e.getMessage(), e);
    }
  }
}

