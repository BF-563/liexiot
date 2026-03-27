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

package cn.universal.common.poi;

/** Excel鏁版嵁鏍煎紡澶勭悊閫傞厤鍣?@Author ruoyi */
public interface ExcelHandlerAdapter {

  /**
   * 鏍煎紡鍖?   *
   * @param value 鍗曞厓鏍兼暟鎹€?   * @param args excel娉ㄨВargs鍙傛暟缁?   * @return 澶勭悊鍚庣殑鍊?   */
  Object format(Object value, String[] args);
}

