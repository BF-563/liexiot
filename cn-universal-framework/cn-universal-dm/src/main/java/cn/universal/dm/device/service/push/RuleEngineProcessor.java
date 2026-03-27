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

package cn.universal.dm.device.service.push;

import cn.universal.persistence.base.BaseUPRequest;
import cn.universal.persistence.dto.IoTDeviceDTO;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 瑙勫垯寮曟搸澶勭悊鍣?- 娑堟伅杩囨护鍜岃鍒欐鏌? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
@Slf4j
@Component
public class RuleEngineProcessor implements UPProcessor<BaseUPRequest> {

  @Override
  public String getName() {
    return "RuleEngineProcessor";
  }

  @Override
  public String getDescription() {
    return "瑙勫垯寮曟搸澶勭悊鍣?;
  }

  @Override
  public int getOrder() {
    return 200; // 鍦ㄦ牸寮忚浆鎹箣鍚庢墽琛?  }

  @Override
  public List<BaseUPRequest> beforePush(List<BaseUPRequest> upRequests) {
    log.debug("[瑙勫垯寮曟搸澶勭悊鍣╙ 寮€濮嬪鐞?{} 鏉℃秷鎭?, upRequests.size());

    // 搴旂敤涓氬姟瑙勫垯杩囨护
    List<BaseUPRequest> filteredRequests =
        upRequests.stream().filter(this::applyBusinessRules).collect(Collectors.toList());

    int filteredCount = upRequests.size() - filteredRequests.size();
    if (filteredCount > 0) {
      log.info("[瑙勫垯寮曟搸澶勭悊鍣╙ 杩囨护鎺?{} 鏉′笉绗﹀悎瑙勫垯鐨勬秷鎭?, filteredCount);
    }

    log.debug("[瑙勫垯寮曟搸澶勭悊鍣╙ 澶勭悊瀹屾垚锛屽墿浣?{} 鏉℃秷鎭?, filteredRequests.size());
    return filteredRequests;
  }

  /**
   * 搴旂敤涓氬姟瑙勫垯
   *
   * @param request 璇锋眰瀵硅薄
   * @return 鏄惁閫氳繃瑙勫垯妫€鏌?   */
  private boolean applyBusinessRules(BaseUPRequest request) {
    IoTDeviceDTO deviceDTO = request.getIoTDeviceDTO();

    // 瑙勫垯1锛氳澶囧繀椤诲瓨鍦ㄤ笖鏈夋晥
    if (deviceDTO == null) {
      log.debug("[瑙勫垯寮曟搸] 璁惧涓嶅瓨鍦紝杩囨护娑堟伅: {}", request.getIotId());
      return false;
    }

    // 瑙勫垯2锛氬簲鐢ㄥ繀椤诲惎鐢?    if (deviceDTO.isAppDisable()) {
      log.debug("[瑙勫垯寮曟搸] 搴旂敤宸茬鐢紝杩囨护娑堟伅: {}", request.getIotId());
      return false;
    }

    // 瑙勫垯3锛氳澶囧繀椤诲湪绾?    if (deviceDTO.getState() == null || !deviceDTO.getState()) {
      log.debug("[瑙勫垯寮曟搸] 璁惧绂荤嚎锛岃繃婊ゆ秷鎭? {}", request.getIotId());
      return false;
    }

    return true;
  }
}

