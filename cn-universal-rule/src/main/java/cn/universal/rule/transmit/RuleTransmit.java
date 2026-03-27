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

package cn.universal.rule.transmit;

import cn.hutool.json.JSONObject;
import cn.universal.rule.model.RuleTarget;

/**
 * 瑙勫垯杞彂 @Author gitee.com/LiexIoT
 *
 * @since 2023/1/14 16:29
 */
public interface RuleTransmit {

  /**
   * 鑾峰彇杞彂绫诲瀷
   *
   * @return 绫诲瀷
   */
  String type();

  /**
   * 鏁版嵁杞彂
   *
   * @param data 鏁版嵁
   * @param target 杞彂鐩爣
   */
  String transmit(JSONObject data, RuleTarget target);

  /**
   * 娴嬭瘯鏁版嵁杞彂
   *
   * @param data 鏁版嵁
   * @param target 杞彂鐩爣
   */
  String testTransmit(JSONObject data, RuleTarget target);
}

