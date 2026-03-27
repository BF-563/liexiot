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

package cn.universal.dm.device.service;

import cn.universal.dm.device.entity.IoTPushResult;
import cn.universal.dm.device.service.push.PushStrategyManager;
import cn.universal.persistence.base.BaseUPRequest;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.bo.UPPushBO;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 涓婅鎺ㄩ€佹墽琛屽櫒
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
@Slf4j
@Component
public class UPPushExecutor {

  @Autowired private PushStrategyManager pushStrategyManager;

  /**
   * 鏍规嵁閰嶇疆鎵ц鎺ㄩ€?   *
   * @param request 涓婅璇锋眰
   * @param config 鎺ㄩ€侀厤缃?   * @return 鎺ㄩ€佺粨鏋滃垪琛?   */
  public List<IoTPushResult> executePush(BaseUPRequest request, UPPushBO config) {
    if (request == null || config == null) {
      log.warn("[鎺ㄩ€佹墽琛屽櫒] 璇锋眰鎴栭厤缃负绌猴紝璺宠繃鎺ㄩ€?);
      return null;
    }

    IoTDeviceDTO deviceDTO = request.getIoTDeviceDTO();
    if (deviceDTO == null) {
      log.warn("[鎺ㄩ€佹墽琛屽櫒] 璁惧淇℃伅涓虹┖锛岃烦杩囨帹閫?);
      return null;
    }

    log.debug("[鎺ㄩ€佹墽琛屽櫒] 寮€濮嬫帹閫佹秷鎭? {}", request.getIotId());

    // 浣跨敤绛栫暐绠＄悊鍣ㄦ墽琛屾帹閫?    List<IoTPushResult> results = pushStrategyManager.executePush(request, config);

    log.debug("[鎺ㄩ€佹墽琛屽櫒] 鎺ㄩ€佸畬鎴? {}", request.getIotId());
    return results;
  }

  /**
   * 鎵归噺鎺ㄩ€?   *
   * @param requests 璇锋眰鍒楄〃
   * @param config 鎺ㄩ€侀厤缃?   * @return 鎺ㄩ€佺粨鏋滃垪琛?   */
  public List<IoTPushResult> executeBatchPush(List<BaseUPRequest> requests, UPPushBO config) {
    if (requests == null || requests.isEmpty()) {
      log.warn("[鎺ㄩ€佹墽琛屽櫒] 璇锋眰鍒楄〃涓虹┖锛岃烦杩囨壒閲忔帹閫?);
      return null;
    }

    log.debug("[鎺ㄩ€佹墽琛屽櫒] 寮€濮嬫壒閲忔帹閫侊紝娑堟伅鏁伴噺: {}", requests.size());

    // 浣跨敤绛栫暐绠＄悊鍣ㄦ墽琛屾壒閲忔帹閫?    List<IoTPushResult> results = pushStrategyManager.executeBatchPush(requests, config);

    log.debug("[鎺ㄩ€佹墽琛屽櫒] 鎵归噺鎺ㄩ€佸畬鎴愶紝娑堟伅鏁伴噺: {}", requests.size());
    return results;
  }
}

