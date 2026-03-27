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

package cn.universal.persistence.base;

import cn.universal.core.message.DownRequest;
import cn.universal.persistence.dto.IoTDeviceDTO;

/**
 * 璁惧鍚庣疆澶勭悊鍣ㄦ帴鍙? *
 * <p>鐢ㄤ簬鍦ㄨ澶囩敓鍛藉懆鏈熸搷浣滃畬鎴愬悗鎵ц棰濆鐨勫鐞嗛€昏緫
 *
 * <p>鏀寔鐨勬搷浣滅被鍨嬶細
 *
 * <ul>
 *   <li>CREATE - 璁惧鍒涘缓鍚? *   <li>UPDATE - 璁惧鏇存柊鍚? *   <li>DELETE - 璁惧鍒犻櫎鍚? *   <li>ONLINE - 璁惧涓婄嚎鍚? *   <li>OFFLINE - 璁惧绂荤嚎鍚? *   <li>ENABLE - 璁惧鍚敤鍚? *   <li>DISABLE - 璁惧绂佺敤鍚? * </ul>
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
public interface IoTDevicePostProcessor {

  /**
   * 鑾峰彇澶勭悊鍣ㄥ悕绉?   *
   * @return 澶勭悊鍣ㄥ悕绉?   */
  String getName();

  /**
   * 鑾峰彇澶勭悊鍣ㄤ紭鍏堢骇 鏁板€艰秺灏忎紭鍏堢骇瓒婇珮
   *
   * @return 浼樺厛绾?   */
  default int getOrder() {
    return 0;
  }

  /**
   * 鍒ゆ柇鏄惁鏀寔鎸囧畾鐨勬搷浣滅被鍨?   *
   * @param operation 鎿嶄綔绫诲瀷
   * @return 鏄惁鏀寔
   */
  boolean supports(Operation operation);

  /**
   * 鎵ц鍚庣疆澶勭悊
   *
   * @param operation 鎿嶄綔绫诲瀷
   * @param deviceDTO 璁惧淇℃伅
   * @param downRequest 涓嬭璇锋眰锛堝彲鑳戒负null锛?   */
  void process(Operation operation, IoTDeviceDTO deviceDTO, DownRequest downRequest);

  /** 鎿嶄綔绫诲瀷鏋氫妇 */
  enum Operation {
    CREATE("璁惧鍒涘缓"),
    UPDATE("璁惧鏇存柊"),
    DELETE("璁惧鍒犻櫎"),
    ONLINE("璁惧涓婄嚎"),
    OFFLINE("璁惧绂荤嚎"),
    ENABLE("璁惧鍚敤"),
    DISABLE("璁惧绂佺敤");

    private final String description;

    Operation(String description) {
      this.description = description;
    }

    public String getDescription() {
      return description;
    }
  }
}

