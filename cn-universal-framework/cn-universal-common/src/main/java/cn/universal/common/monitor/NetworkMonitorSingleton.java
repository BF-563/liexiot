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

package cn.universal.common.monitor;

import cn.hutool.core.util.StrUtil;
import cn.universal.common.utils.DingTalkUtil;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

/** 缃戠粶鐩戞祴鍗曚緥 */
@Slf4j
public class NetworkMonitorSingleton {

  private NetworkMonitorSingleton() {}

  private static class SingleTonHolder {

    private static NetworkMonitorSingleton INSTANCE = new NetworkMonitorSingleton();
  }

  public static NetworkMonitorSingleton getInstance() {
    return SingleTonHolder.INSTANCE;
  }

  private static volatile Map<String, Boolean> networkMap = new HashMap<>();

  public static void freshConnectionStatus(String serverURI, Boolean status) {
    if (StrUtil.isBlank(serverURI)) {
      return;
    }
    boolean lastStatusNormal =
        !networkMap.containsKey(serverURI) || networkMap.get(serverURI).equals(Boolean.TRUE);
    if (lastStatusNormal && Boolean.FALSE.equals(status)) {
      DingTalkUtil.send("IoT Universal锛孾" + serverURI + "] 鏂紑寮傚父!");
      log.warn("[缃戠粶鐩戞帶] 鏈嶅姟鏂紑: serverURI={}, status={},璇锋敞鎰忥紒", serverURI, status);
    }
    boolean lastStatusAbnormal =
        !networkMap.containsKey(serverURI) || networkMap.get(serverURI).equals(Boolean.FALSE);
    if (lastStatusAbnormal && Boolean.TRUE.equals(status)) {
      DingTalkUtil.send("IoT Universal锛屾寚鏍嘯" + serverURI + "] 鐘舵€佹甯革紒锛?");
    }
    if (!networkMap.containsKey(serverURI)) {
      networkMap.put(serverURI, status);
    }
    if (!networkMap.get(serverURI).equals(status)) {
      networkMap.put(serverURI, status);
    }
  }

  public static void removeMosquittoServer(String serverId) {
    NetworkMonitorSingleton.networkMap.remove(serverId);
  }

  public static Map<String, Boolean> getConnectionStatus() {
    return networkMap;
  }
}

