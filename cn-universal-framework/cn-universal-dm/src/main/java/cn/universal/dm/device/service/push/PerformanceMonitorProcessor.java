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
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 鎬ц兘鐩戞帶澶勭悊鍣?- 鎺ㄩ€佹€ц兘缁熻
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
@Slf4j
@Component
public class PerformanceMonitorProcessor implements UPProcessor<BaseUPRequest> {

  private final ConcurrentHashMap<String, AtomicLong> pushCountMap = new ConcurrentHashMap<>();
  private final ConcurrentHashMap<String, AtomicLong> pushSuccessMap = new ConcurrentHashMap<>();

  @Override
  public String getName() {
    return "PerformanceMonitorProcessor";
  }

  @Override
  public String getDescription() {
    return "鎬ц兘鐩戞帶澶勭悊鍣?;
  }

  @Override
  public int getOrder() {
    return 300; // 鏈€鍚庢墽琛岋紝鐢ㄤ簬缁熻
  }

  @Override
  public List<BaseUPRequest> beforePush(List<BaseUPRequest> upRequests) {
    log.debug("[鎬ц兘鐩戞帶澶勭悊鍣╙ 寮€濮嬬洃鎺?{} 鏉℃秷鎭?, upRequests.size());

    // 璁板綍鎺ㄩ€佸紑濮嬫椂闂?    upRequests.forEach(
        request -> {
          request.setTime(System.currentTimeMillis());
        });

    return upRequests;
  }

  /**
   * 鑾峰彇鎺ㄩ€佺粺璁′俊鎭?   *
   * @return 缁熻淇℃伅
   */
  public ConcurrentHashMap<String, AtomicLong> getPushCountMap() {
    return pushCountMap;
  }

  /**
   * 鑾峰彇鎴愬姛鎺ㄩ€佺粺璁′俊鎭?   *
   * @return 缁熻淇℃伅
   */
  public ConcurrentHashMap<String, AtomicLong> getPushSuccessMap() {
    return pushSuccessMap;
  }
}

