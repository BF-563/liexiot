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

package cn.universal.databridge.plugin;

import cn.universal.databridge.entity.DataBridgeConfig;
import cn.universal.databridge.entity.PluginInfo;
import cn.universal.databridge.entity.ResourceConnection;
import java.util.List;

/**
 * 鏁版嵁妗ユ帴鎻掍欢鎺ュ彛 - 鏍稿績鎺ュ彛 鍙畾涔夋渶鏍稿績鐨勬柟娉曪紝鍏朵粬鍔熻兘閫氳繃鎶借薄鍩虹被瀹炵幇
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/15
 */
public interface DataBridgePlugin {

  /** 鑾峰彇鎻掍欢淇℃伅 */
  PluginInfo getPluginInfo();

  /** 娴嬭瘯璧勬簮杩炴帴 */
  Boolean testConnection(ResourceConnection connection);

  /** 楠岃瘉閰嶇疆 */
  Boolean validateConfig(DataBridgeConfig config);

  /** 鑾峰彇鏀寔鐨勬簮鑼冨洿 */
  List<SourceScope> getSupportedSourceScopes();
}

