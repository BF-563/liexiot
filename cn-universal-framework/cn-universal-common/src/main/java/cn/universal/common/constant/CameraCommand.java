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

package cn.universal.common.constant;

/**
 * 鎽勫儚澶存搷浣滃懡浠ゆ灇涓?鐩存帴瀵瑰簲鐗╂ā鍨嬪嚱鏁板悕
 *
 * @version 1.0
 * @since 2025/1/15
 */
public enum CameraCommand {

  // 鎽勫儚澶寸浉鍏崇墿妯″瀷鍑芥暟
  CAMERA_LIVE_STREAM("cameraLiveStream"),
  CAMERA_PLAYBACK("cameraPlayback"),
  CAMERA_SNAPSHOT("cameraSnapshot"),
  CAMERA_TURN("cameraTurn"),
  CAMERA_FLIP_SET("cameraFlipSet"),
  
  // 褰曞儚鏌ヨ鐩稿叧
  QUERY_RECORDS("queryRecords"),
  QUERY_CLOUD_RECORDS("queryCloudRecords"),
  LOAD_CLOUD_RECORD("loadCloudRecord");

  private final String functionName;

  CameraCommand(String functionName) {
    this.functionName = functionName;
  }

  /**
   * 鑾峰彇鐗╂ā鍨嬪嚱鏁板悕
   *
   * @return 鐗╂ā鍨嬪嚱鏁板悕
   */
  public String getFunctionName() {
    return functionName;
  }

  /**
   * 鏍规嵁鐗╂ā鍨嬪嚱鏁板悕鑾峰彇瀵瑰簲鐨勫懡浠ゆ灇涓?   *
   * @param functionName 鐗╂ā鍨嬪嚱鏁板悕
   * @return 瀵瑰簲鐨勫懡浠ゆ灇涓撅紝濡傛灉鏈壘鍒拌繑鍥瀗ull
   */
  public static CameraCommand fromFunctionName(String functionName) {
    for (CameraCommand command : values()) {
      if (command.functionName.equals(functionName)) {
        return command;
      }
    }
    return null;
  }
}

