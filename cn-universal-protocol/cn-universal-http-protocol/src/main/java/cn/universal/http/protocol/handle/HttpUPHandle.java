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

package cn.universal.http.protocol.handle;

import cn.universal.dm.device.entity.IoTPushResult;
import cn.universal.dm.device.service.IoTUPPushAdapter;
import cn.universal.http.protocol.entity.HttpUPRequest;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * http涓婅娑堟伅瀹為檯澶勭悊绫? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2023/02/24 11:19
 */
@Slf4j
@Component
public class HttpUPHandle extends IoTUPPushAdapter<HttpUPRequest> {

  public String up(List<HttpUPRequest> upRequests) {
    try {
      return doUp(upRequests);
    } catch (Exception e) {
      log.error("[HTTP涓婅][澶勭悊寮傚父]", e);
    }
    return null;
  }

  /**
   * 鎺ㄩ€佸墠鎵╁睍锛氭秷鎭浆鎹€佽鍒欏紩鎿庣瓑澶勭悊
   *
   * @param upRequests 涓婅璇锋眰鍒楄〃
   */
  @Override
  protected void onBeforePush(List<HttpUPRequest> upRequests) {
    log.info("[HTTP涓婅][鎺ㄩ€佸墠澶勭悊] 寮€濮嬪鐞?{} 鏉℃秷鎭?, upRequests.size());

    // 绀轰緥1锛氭秷鎭浆鎹?- 鏁版嵁澧炲己
    upRequests.forEach(
        request -> {
          // 鍙互鍦ㄨ繖閲岃繘琛屾暟鎹寮?          // 姣斿娣诲姞鏉ユ簮鏍囪瘑銆佹暟鎹牎楠岀瓑
          if (request.getIoTDeviceDTO() != null) {
            // 娣诲姞HTTP鍗忚鏍囪瘑
            request.getIoTDeviceDTO().setThirdPlatform("http");
          }
          log.debug("[HTTP涓婅][娑堟伅杞崲] 澶勭悊娑堟伅: {}", request.getIotId());
        });

    // 绀轰緥2锛氳鍒欏紩鎿?- 娑堟伅楠岃瘉
    upRequests.removeIf(
        request -> {
          // 楠岃瘉娑堟伅瀹屾暣鎬?          boolean shouldFilter =
              request.getIotId() == null
                  || request.getProductKey() == null
                  || request.getIoTDeviceDTO() == null;
          if (shouldFilter) {
            log.warn("[HTTP涓婅][瑙勫垯楠岃瘉] 娑堟伅涓嶅畬鏁达紝杩囨护: {}", request);
          }
          return shouldFilter;
        });

    log.info("[HTTP涓婅][鎺ㄩ€佸墠澶勭悊] 澶勭悊瀹屾垚锛屽墿浣?{} 鏉℃秷鎭?, upRequests.size());
  }

  /**
   * 鎺ㄩ€佸悗鎵╁睍锛氱粨鏋滃鐞嗐€佹棩蹇楄褰曠瓑
   *
   * @param upRequests 涓婅璇锋眰鍒楄〃
   * @param pushResults 鎺ㄩ€佺粨鏋滃垪琛?   */
  @Override
  protected void onAfterPush(List<HttpUPRequest> upRequests, List<IoTPushResult> pushResults) {
    log.info(
        "[HTTP涓婅][鎺ㄩ€佸悗澶勭悊] 鎺ㄩ€佸畬鎴愶紝娑堟伅鏁伴噺: {}, 缁撴灉鏁伴噺: {}",
        upRequests.size(),
        pushResults != null ? pushResults.size() : 0);

    // 绀轰緥1锛氭帹閫佺粨鏋滆褰?    if (pushResults != null) {
      pushResults.forEach(
          result -> {
            log.debug(
                "[HTTP涓婅][鎺ㄩ€佽褰昡 璁惧 {} 娓犻亾 {} 鎺ㄩ€佺粨鏋? {}",
                result.getDeviceId(),
                result.getChannel(),
                result.isOk() ? "鎴愬姛" : "澶辫触");
          });
    }

    // 绀轰緥2锛氭€ц兘鐩戞帶 - 鍙互鍦ㄨ繖閲屾坊鍔犳帹閫佹€ц兘缁熻
    // 姣斿鎺ㄩ€佽€楁椂銆佹垚鍔熺巼绛夋寚鏍?    if (pushResults != null) {
      long successCount = pushResults.stream().filter(IoTPushResult::isOk).count();
      long totalCount = pushResults.size();
      double successRate = totalCount > 0 ? (double) successCount / totalCount * 100 : 0;
      log.info("[HTTP涓婅][鎬ц兘缁熻] 鎺ㄩ€佹垚鍔熺巼: {}/{} ({:.2f}%)", successCount, totalCount, successRate);
    }
  }
}

