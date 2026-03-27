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

package cn.universal.core.downlink;

/**
 * 鎷︽埅鍣ㄦ墽琛岄樁娈? *
 * @version 1.0
 * @since 2025/10/24
 */
public enum InterceptorPhase {

  /**
   * 鍓嶇疆闃舵锛氬湪娑堟伅杞崲锛坈onvert锛変箣鍓嶆墽琛?   * 閫傜敤鍦烘櫙锛氶壌鏉冦€侀檺娴併€佸弬鏁版牎楠屻€佹棩蹇楄褰曠瓑
   */
  PRE,

  /**
   * 涓疆闃舵锛氬湪娑堟伅杞崲锛坈onvert锛変箣鍚庯紝鍏蜂綋澶勭悊鍣紙processor锛変箣鍓嶆墽琛?   * 閫傜敤鍦烘櫙锛氭暟鎹寮恒€佺紪瑙ｇ爜銆佸奖瀛愭湇鍔°€佷笟鍔¤鍒欐鏌ョ瓑
   */
  MID,

  /**
   * 鍚庣疆闃舵锛氬湪鍏蜂綋澶勭悊鍣紙processor锛夋墽琛屼箣鍚?   * 閫傜敤鍦烘櫙锛氱粨鏋滃鐞嗐€侀€氱煡鎺ㄩ€併€佸璁℃棩蹇椼€佹竻鐞嗚祫婧愮瓑
   */
  POST
}

