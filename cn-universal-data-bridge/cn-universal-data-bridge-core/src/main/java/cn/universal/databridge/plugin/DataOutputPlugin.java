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
import cn.universal.databridge.entity.ResourceConnection;
import cn.universal.persistence.base.BaseUPRequest;
import java.util.List;

/**
 * 鏁版嵁杈撳嚭鎻掍欢鎺ュ彛 - 杈撳嚭鏂瑰悜 (IoT -> 澶栭儴绯荤粺)
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/15
 */
public interface DataOutputPlugin extends DataBridgePlugin {

  /** 鎵归噺澶勭悊鏁版嵁杈撳嚭 - 杈撳嚭鏂瑰悜 (IoT -> 澶栭儴绯荤粺) */
  void batchProcessOutput(
      List<BaseUPRequest> requests, DataBridgeConfig config, ResourceConnection connection);
}

