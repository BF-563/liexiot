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

package cn.universal.persistence.shadow;

import cn.hutool.json.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 璁惧褰卞瓙 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class State {

  /**
   * 璁惧鐨勯鏈熺姸鎬併€備粎褰撹澶囧奖瀛愭枃妗ｅ叿鏈夐鏈熺姸鎬佹椂锛屾墠鍖呭惈desired閮ㄥ垎銆?   *
   * <p>搴旂敤绋嬪簭鍚慸esired閮ㄥ垎鍐欏叆鏁版嵁锛屾洿鏂颁簨鐗╃殑鐘舵€侊紝鑰屾棤闇€鐩存帴杩炴帴鍒拌璁惧銆?   */
  private JSONObject desired;

  /**
   * 璁惧鐨勬姤鍛婄姸鎬併€傝澶囧彲浠ュ湪reported閮ㄥ垎鍐欏叆鏁版嵁锛屾姤鍛婂叾鏈€鏂扮姸鎬併€?   *
   * <p>搴旂敤绋嬪簭鍙互閫氳繃璇诲彇璇ュ弬鏁板€硷紝鑾峰彇璁惧鐨勭姸鎬併€?   *
   * <p>JSON鏂囨。涓篃鍙互涓嶅寘鍚玶eported閮ㄥ垎锛屾病鏈塺eported閮ㄥ垎鐨勬枃妗ｅ悓鏍蜂负鏈夋晥褰卞瓙JSON鏂囨。銆?   */
  private JSONObject reported;
}

