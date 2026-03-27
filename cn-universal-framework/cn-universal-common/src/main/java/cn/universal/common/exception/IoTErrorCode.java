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

package cn.universal.common.exception;

/** IoT璁惧閿欒鐮?*/
public enum IoTErrorCode {
  /** 璁惧 */
  DEV_NOT_FIND(700, "璁惧涓嶅瓨鍦?),
  DEV_NOT_FOR_YOU(701, "璁惧娌℃湁鎿嶄綔鏉冮檺锛?),
  DEV_ADD_DEVICE_ID_EXIST(702, "deivceId宸插瓨鍦?),
  DEV_DEL_DEVICE_NO_ID_EXIST(702, "deivceId宸插瓨鍦?),
  DEV_DEL_ERROR(703, "璁惧鍒犻櫎閿欒"),
  DEV_UPDATE_ERROR(704, "璁惧淇敼閿欒"),
  DEV_UPDATE_DEVICE_NO_ID_EXIST(705, "deviceId涓嶅瓨鍦?),
  DEV_CONFIG_DEVICE_NO_ID_EXIST(706, "deviceId涓嶅瓨鍦?),
  DEV_CONFIG_DEVICE_PARA_NULL(707, "鍙傛暟涓虹┖"),
  DEV_CONFIG_DEVICE_LEVEL_ERROR(708, "level涓嶅悎娉?),
  DEV_CONFIG_DEVICE_STATE_ERROR(709, "璁惧鏈縺娲?),
  DEV_CONFIG_DEVICE_PARA_ERROR(710, "鍙傛暟鏍￠獙澶辫触"),
  DEV_CONFIG_DEVICE_MASTERKEY_ERROR(711, "MasterKey涓嶅尮閰?),
  DEV_CONFIG_DEVICE_MESSAGE_ERROR(712, "鎸囦护搴斾负鍋舵暟"),
  DEV_CONFIG_DEVICE_NULL(713, "涓嬪彂鎸囦护涓嶈兘涓虹┖"),
  DEV_CONFIG_PAYLOAD_NULL(714, "涓嬪彂鎶ユ枃(payload)涓嶈兘涓虹┖"),
  DEV_CONFIG_ERROR(715, "璁惧閰嶇疆閿欒"),
  DEV_DOWN_ADD_ERROR(717, "鎸囦护 cmd 閰嶇疆閿欒(鎸囦护 cmd 涓嶈兘涓虹┖)"),
  DEV_PARA_RANGE_ERROR(721, "鎸囦护涓嬪彂鍐呭涓庢湇鍔℃ā鍨嬪弬鏁拌寖鍥翠笉鍖归厤"),
  DEV_DOWN_CMD_ERROR(715, "涓嬪彂鎸囦护閿欒"),
  DEV_CONFIG_DEVICE_PARA_FAIL(716, "鍙傛暟瑙ｆ瀽澶辫触"),
  DEV_B_SERVICE_EXIST(720, "B绔澶囦笉鑳芥坊鍔犲埌C绔?),
  DEV_DOWN_NOT_SUPPORT(721, "璁惧涓嶆敮鎸佸姛鑳戒笅鍙?),
  DEV_DOWN_FAILURE(722, "璁惧涓嬪彂澶辫触"),
  DEV_DOWN_NOT_ONLINE(723, "璁惧涓庡钩鍙拌繛鎺ュ凡鏂紑锛屾寚浠ゅ凡鏆傚瓨3澶?鍚屾寚浠や互鏈€鏂颁负鍑?锛岄噸杩炲悗鑷姩鍙戦€?),
  DEV_SUBSCRIBE_REPEAT_ERROR(730, "瓒呰繃鏈€澶у厑璁歌闃呮暟"),
  DEV_MASTER_NOT_EXIST_ERROR(731, "涓昏澶囦笉瀛樺湪"),
  DEV_ADD_DEVICE_ERROR(732, "璁惧搴忓垪鍙蜂笉鍚堟硶"),

  DEV_METADATA_NOT_FIND(750, "鐗╂ā鍨嬩笉瀛樺湪"),
  /** 缂栬В鐮?*/
  CODEC_ERROR(758, "缂栬В鐮佸紓甯?),
  DEV_METADATA_FUNCTION_NOT_FIND(751, "鐗╂ā鍨嬪畾涔夊姛鑳戒笉瀛樺湪"),

  DEV_ADD_ERROR(799, "璁惧娣诲姞閿欒,璇锋鏌ュ弬鏁?),

  /** 鍙傛暟鏍￠獙 */
  DATA_CAN_NOT_NULL(600, "鏁版嵁涓嶈兘涓虹┖"),

  /** 搴旂敤 */
  APPLICATION_BIND_FAILURE(800, "缁戝畾搴旂敤澶辫触"),

  APPLICATION_NOT_FOR_YOU(801, "搴旂敤娌℃湁鎿嶄綔鏉冮檺锛?),
  /** 浜у搧 */
  PRODUCT_NOT_FOR_YOU(901, "鏃犱骇鍝佹潈闄?),
  PRODUCT_NOT_EXIST(902, "浜у搧涓嶅瓨鍦?);

  private Integer code;
  private String name;

  private IoTErrorCode(Integer code, String name) {
    this.code = code;
    this.name = name;
  }

  public Integer getCode() {
    return code;
  }

  public String getName() {
    return name;
  }
}

