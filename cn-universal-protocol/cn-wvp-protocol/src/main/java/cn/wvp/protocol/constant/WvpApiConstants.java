/*
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 */
package cn.wvp.protocol.constant;

/**
 * WVP骞冲彴API璺緞甯搁噺
 * 鍩轰簬wvp-GB28181-pro鏍囧噯鎺ュ彛
 */
public interface WvpApiConstants {

  /** 璁惧鏌ヨ鎺ュ彛 */
  String API_DEVICE_QUERY = "/api/device/query/devices";

  /** 閫氶亾鏌ヨ鎺ュ彛 */
  String API_DEVICE_CHANNELS = "/api/device/query/devices/%s/channels";

  /** 浜戝彴鎺у埗鎺ュ彛 (鏂瑰悜+缂╂斁) */
  String API_PTZ_CONTROL = "/api/front-end/ptz/%s/%s";
  
  /** 鍏夊湀鎺у埗鎺ュ彛 */
  String API_IRIS_CONTROL = "/api/front-end/fi/iris/%s/%s";
  
  /** 鑱氱劍鎺у埗鎺ュ彛 */
  String API_FOCUS_CONTROL = "/api/front-end/fi/focus/%s/%s";

  /** 棰勭疆浣嶆煡璇㈡帴鍙?*/
  String API_PRESET_QUERY = "/api/front-end/preset/query/%s/%s";

  /** 鎶撴媿鎺ュ彛 */
  String API_SNAPSHOT = "/api/play/snap";

  // ==================== 鍥芥爣褰曞儚鐩稿叧鎺ュ彛 ====================
  
  /** 鍥芥爣褰曞儚鏌ヨ鎺ュ彛 */
  String API_GB_RECORD_QUERY = "/api/gb_record/query/%s/%s";

  /** 鍥芥爣褰曞儚涓嬭浇寮€濮?*/
  String API_GB_RECORD_DOWNLOAD_START = "/api/gb_record/download/start/%s/%s";

  /** 鍥芥爣褰曞儚涓嬭浇鍋滄 */
  String API_GB_RECORD_DOWNLOAD_STOP = "/api/gb_record/download/stop/%s/%s/%s";

  /** 鍥芥爣褰曞儚涓嬭浇杩涘害 */
  String API_GB_RECORD_DOWNLOAD_PROGRESS = "/api/gb_record/download/progress/%s/%s/%s";

  // ==================== 浜戠褰曞儚鐩稿叧鎺ュ彛 ====================
  
  /** 浜戠褰曞儚鏃ユ湡鍒楄〃 */
  String API_CLOUD_RECORD_DATE_LIST = "/api/cloud/record/date/list";

  /** 浜戠褰曞儚鍒楄〃鏌ヨ */
  String API_CLOUD_RECORD_LIST = "/api/cloud/record/list";

  /** 鍔犺浇浜戠褰曞儚鏂囦欢 */
  String API_CLOUD_RECORD_LOAD = "/api/cloud/record/loadRecord";

  /** 浜戠褰曞儚瀹氫綅 */
  String API_CLOUD_RECORD_SEEK = "/api/cloud/record/seek";

  /** 浜戠褰曞儚鍊嶉€?*/
  String API_CLOUD_RECORD_SPEED = "/api/cloud/record/speed";

  /** 浜戠褰曞儚鍒犻櫎 */
  String API_CLOUD_RECORD_DELETE = "/api/cloud/record/delete";

  /** 浜戠褰曞儚鏀惰棌娣诲姞 */
  String API_CLOUD_RECORD_COLLECT_ADD = "/api/cloud/record/collect/add";

  /** 浜戠褰曞儚鏀惰棌鍒犻櫎 */
  String API_CLOUD_RECORD_COLLECT_DELETE = "/api/cloud/record/collect/delete";

  /** 鐩存挱寮€濮嬫帴鍙?*/
  String API_PLAY_START = "/api/play/start/%s/%s";

  /** 鐩存挱鍋滄鎺ュ彛 */
  String API_PLAY_STOP = "/api/play/stop/%s/%s";

  /** 鍥炴斁寮€濮嬫帴鍙?*/
  String API_PLAYBACK_START = "/api/playback/start/%s/%s";

  /** 鍥炴斁鍋滄鎺ュ彛 */
  String API_PLAYBACK_STOP = "/api/playback/stop/%s/%s";

  /** 浜戠褰曞儚涓嬭浇鍦板潃鑾峰彇 */
  String API_CLOUD_RECORD_PLAY_PATH = "/api/cloud/record/play/path";

  /** Token璇锋眰澶村悕绉?*/
  String HEADER_ACCESS_TOKEN = "Access-Token";
}

