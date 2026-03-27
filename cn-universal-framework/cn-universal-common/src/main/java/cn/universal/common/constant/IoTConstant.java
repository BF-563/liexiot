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

import cn.hutool.core.util.ObjectUtil;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** IoT甯搁噺 */
public interface IoTConstant {
  // 濡傛灉寮€鍚簡涓诲姩娉ㄥ唽锛屼絾鏄病鏈夊啓缂栬В鐮佹垨鑰呰繑鍥炰负null锛岄偅涔堟妸娑堟伅涓㈢粰璁惧榛樿璁惧Id,渚夸簬璋冭瘯
  String LIEXIOT_DEBUG_DEVICE_ID = "liexiotDebugDeviceId";
  /* 璁剧疆鐗╂ā鍨嬫湡鏈涘睘鎬?*/
  String SET_DEVICE_DESIRED_PROPERTIES = "setDeviceDesiredProperties";
  /*鍙戦€佺洿閫氱涓夋柟骞冲彴*/
  String DOWN_TO_THIRD_PLATFORM = "downToThirdPlatform";
  String CERT_DEFAULT_KEY = "default-tcp";
  String FENCE_DELAY_SIGN = "fenceDelaySign";
  String FENCE_TRIGGER_SIGN = "fenceTriggerSign";

  String EXCLUSIVE_FIRST_LOGIN = "exclusiveFirstLogin";
  String EXCLUSIVE_LOGIN = "exclusiveLogin";
  String EXCLUSIVE_LOGIN_TOKEN = "exclusiveLoginToken";

  String LOG_META_SHARD_PROPERTY_DELETE_SIGN = "logMetaShardPropertyDeleteSign";

  String LOG_META_SHARD_EVENT_DELETE_SIGN = "logMetaShardEventDeleteSign";

  String MAGIC_REDIS_SIGN = "magicRedisSign:";
  // Redis Key 甯搁噺
  String DEVICE_ROUTES_KEY = "tcp:device:routes";
  String INSTANCE_DEVICES_KEY_PREFIX = "tcp:instance:devices:";
  String TCP_ERROR_MONITOR = "tcpErrorMonitor";
  Pattern pattern = Pattern.compile("^(?=.*[0-9])(?=.*[a-zA-Z])(?=.*[^a-zA-Z0-9]).{8,30}$");

  /** REDIS KEY */
  String REDIS_STORE_COMMAND = "storeCommand";

  String REDIS_REPLY_COMMAND = "replyCommand";

  /** 鏄惁鏄畾浣嶈澶?*/
  String IS_GPS_PRODUCT = "isGps";

  /** 涓嶅瓨鍦ㄦ椂鏄惁鏂板 */
  String ALLOW_INSERT = "allowInsert";

  /**
   * customized
   *
   * <p>璁惧鍏叡瀛楁锛屼笅鍙戝彲鑳借鐢ㄥ埌鐨勶紝deivceId,imei,meterNo
   */
  String DEVICE_SHADOW_CUSTOMIZED_PROPERTY = "device_common_property";

  String DEVICE_SHADOW_DESIRED_PROPERTY = "device_desired_property";

  /** 榛樿绂荤嚎闃堝€?440鍒嗛挓锛?4灏忔椂锛?*/
  int DEFAULT_OFFLINE_THRESHOLD_VALUE = 24 * 60;

  String DEFAULT_OFFLINE_THRESHOLD = "offlineThreshold";

  /** 鏃ュ織鏈€澶у瓨鍌ㄦ椂闂达紝鍗曚綅澶?*/
  int DEFAULT_LOG_MAX_STORAGE_TIME = 100;

  String DEFAULT_LOG_MAX_STORAGE = "logMaxStorage";
  Integer NORMAL = 0;
  Integer UN_NORMAL = 1;

  /***
   * 璁惧璁㈤槄鏈€澶ф暟閲?   */
  int MAX_DEV_MSG_SUBSCRIBE_NUM = 5;

  /** http璇锋眰瓒呮椂鏃堕棿 */
  Integer HTTP_TIME_OUT = 8000;

  String HTTP_HEADER_APP = "cn-universal-APP";
  String HTTP_HEADER_AUTH = "univ-AUTH";
  String HTTP_HEADER_TIME = "univ-TIME";

  /** 涓嶈В鏋愶紝鐩存帴閫忎紶 */
  String DATA_PASS_THROUGH = "passThrough";

  /** 涓彴涓婅甯︿笂鍘熷涓?*/
  String REQUIRE_PAYLOAD = "requirePayload";

  /** iot_device_log_metadata鍗曞睘鎬ф渶澶у瓨鍌?0鏉?*/
  Integer maxStorage = 10;

  /** 瓒呮椂120s */
  Integer HTTP_AUTH_TIMEOUT = 120;

  /** UTC鏃跺尯+8 */
  String HTTP_UTC_8 = "+8";

  String TRACE_ID = "traceId";

  static final String defaultMetadata =
      """
      {"tags":[],"events":[{"id":"online","name":"涓婄嚎","valueType":{"type":"string"}},{"id":"offline","name":"涓嬬嚎","valueType":{"type":"string"}}],"functions":[],"properties":[]}""";

  enum ProtocolModule {
    ctaiot,
    ezviz,
    onenet,
    imoulife,
    tcp,
    udp,
    mqtt,
    http,
    wvp,
    ics,
    icc
  }

  /** 闈炶澶囩湡瀹炰笂鎶ヤ簨浠?*/
  Set<String> notDeviceDataReportEvent =
      Stream.of("create", "offline", "enable", "disable", "delete", "update")
          .collect(Collectors.toCollection(HashSet::new));

  /** 鏍囩绫诲瀷 */
  enum DevLifeCycle {
    /** 鍒涘缓 */
    create("璁惧鍒涘缓"),
    /** 涓婄嚎 */
    online("璁惧涓婄嚎"),

    /** 绂荤嚎 */
    offline("璁惧绂荤嚎"),
    /** 涓婁笅绾?*/
    onOffline("璁惧涓婁笅绾?),

    /** 鍚敤 */
    enable("璁惧鍚敤"),

    /** 绂荤嚎 */
    disable("璁惧鍋滅敤"),

    /** 鍒犻櫎 */
    delete("璁惧鍒犻櫎"),
    /** 淇敼 */
    update("璁惧淇敼");

    private String value;

    DevLifeCycle(String value) {
      this.value = value;
    }

    @JsonCreator
    public static DevLifeCycle find(String value) {
      return Stream.of(values())
          .filter(e -> e.getValue().equalsIgnoreCase(value))
          .findFirst()
          .orElse(null);
    }

    @JsonValue
    public String getValue() {
      return this.value;
    }
  }

  /** 涓婁笅绾挎灇涓撅紝淇濇寔鐗╂ā鍨嬩竴鑷达紝浣跨敤灏忓啓 */
  enum DeviceStatus {
    online(true),
    offline(false);

    private boolean code;

    private DeviceStatus(boolean code) {
      this.code = code;
    }

    public boolean getCode() {
      return code;
    }
  }

  /** 涓嬭鎸囦护 - 閲嶆柊璁捐涓烘洿閫氫織鏄撴噦鐨勬寚浠?*/
  enum DownCmd {
    // 璁惧绠＄悊鎸囦护
    DEVICE_ADD("璁惧娣诲姞"),
    DEVICE_DELETE("璁惧鍒犻櫎"),
    DEVICE_UPDATE("璁惧鏇存柊"),
    DEVICE_INFO("璁惧淇℃伅鏌ヨ"),
    DEVICE_STATUS("璁惧鐘舵€佹煡璇?),
    DEVICE_ONLINE_CHECK("璁惧鍦ㄧ嚎妫€鏌?),

    // 鎽勫儚澶存帶鍒舵寚浠?    CAMERA_TURN("鎽勫儚澶磋浆鍔?),
    CAMERA_PTZ_CONTROL("浜戝彴鎺у埗"),
    CAMERA_SNAPSHOT("鎽勫儚澶存埅鍥?),
    CAMERA_LIVE_STREAM("鎽勫儚澶寸洿鎾?),
    CAMERA_PLAYBACK("鎽勫儚澶村洖鏀?),
    CAMERA_RECORD_START("寮€濮嬪綍鍍?),
    CAMERA_RECORD_STOP("鍋滄褰曞儚"),
    CAMERA_FLIP_SET("鐢婚潰缈昏浆璁剧疆"),

    // 瀛樺偍鐩稿叧鐗╂ā鍨嬪嚱鏁?    STORAGE_LOCAL_STREAM_SET_FUNC("storageLocalStreamSet"),
    STORAGE_LOCAL_STREAM_QUERY_FUNC("storageLocalStreamQuery"),
    STORAGE_LOCAL_PLAN_SET_FUNC("storageLocalPlanSet"),
    STORAGE_LOCAL_PLAN_QUERY_FUNC("storageLocalPlanQuery"),
    STORAGE_CLOUD_RECORDS_QUERY_FUNC("storageCloudRecordsQuery"),
    STORAGE_CLOUD_UNUSED_LIST_FUNC("storageCloudUnusedList"),
    STORAGE_CLOUD_CALL_COUNT_QUERY_FUNC("storageCloudCallCountQuery"),
    STORAGE_CLOUD_SERVICE_SET_FUNC("storageCloudServiceSet"),
    STORAGE_CLOUD_LIST_QUERY_FUNC("storageCloudListQuery"),
    STORAGE_CLOUD_UNBIND_FUNC("storageCloudUnbind"),
    STORAGE_CLOUD_OPEN_FUNC("storageCloudOpen"),
    STORAGE_FREE_CLOUD_SET_FUNC("storageFreeCloudSet"),
    STORAGE_SDCARD_FORMAT_FUNC("storageSdcardFormat"),
    STORAGE_SDCARD_INFO_GET_FUNC("storageSdcardInfoGet"),
    STORAGE_SDCARD_STATUS_GET_FUNC("storageSdcardStatusGet"),
    STORAGE_CLOUD_VIDEO_COUNT_QUERY_FUNC("storageCloudVideoCountQuery"),
    STORAGE_LOCAL_VIDEO_COUNT_QUERY_FUNC("storageLocalVideoCountQuery"),
    VIDEO_DOWNLOAD_FUNC("videoDownload"),

    // 璁惧鐩稿叧鐗╂ā鍨嬪嚱鏁?    DEVICE_SOUND_VOLUME_GET_FUNC("deviceSoundVolumeGet"),
    DEVICE_SOUND_VOLUME_SET_FUNC("deviceSoundVolumeSet"),
    DEVICE_CAMERA_STATUS_GET_FUNC("deviceCameraStatusGet"),
    DEVICE_WIFI_SET_FUNC("deviceWifiSet"),
    DEVICE_WIFI_SCAN_FUNC("deviceWifiScan"),
    DEVICE_UPGRADE_FUNC("deviceUpgrade"),
    DEVICE_VERSION_QUERY_FUNC("deviceVersionQuery"),
    DEVICE_CLOUD_INFO_GET_FUNC("deviceCloudInfoGet"),
    DEVICE_ENABLE_SET_FUNC("deviceEnableSet"),
    DEVICE_RESTART_FUNC("deviceRestart"),

    // 鎶ヨ鐩稿叧鐗╂ā鍨嬪嚱鏁?    ALARM_MESSAGE_QUERY_FUNC("alarmMessageQuery"),

    // 瀛樺偍绠＄悊鎸囦护
    STORAGE_INFO("瀛樺偍淇℃伅鏌ヨ"),
    STORAGE_FORMAT("瀛樺偍鏍煎紡鍖?),
    STORAGE_CLOUD_ENABLE("浜戝瓨鍌ㄥ紑鍚?),
    STORAGE_CLOUD_DISABLE("浜戝瓨鍌ㄥ叧闂?),
    STORAGE_LOCAL_ENABLE("鏈湴瀛樺偍寮€鍚?),
    STORAGE_LOCAL_DISABLE("鏈湴瀛樺偍鍏抽棴"),
    STORAGE_LOCAL_STREAM_SET("璁剧疆鏈湴褰曞儚瑙嗛娴?),
    STORAGE_LOCAL_STREAM_QUERY("鏌ヨ鏈湴褰曞儚瑙嗛娴?),
    STORAGE_LOCAL_PLAN_SET("璁剧疆鏈湴褰曞儚璁″垝"),
    STORAGE_LOCAL_PLAN_QUERY("鏌ヨ鏈湴褰曞儚璁″垝"),
    STORAGE_CLOUD_RECORDS_QUERY("鏌ヨ浜戝綍鍍忕墖娈?),
    STORAGE_CLOUD_UNUSED_LIST("鑾峰彇鏈惎鐢ㄧ殑浜戝瓨鍌ㄦ湇鍔?),
    STORAGE_CLOUD_CALL_COUNT_QUERY("鏌ヨ浜戝瓨鍌ㄥ紑閫氭帴鍙ｅ墿浣欒皟鐢ㄦ鏁?),
    STORAGE_CLOUD_SERVICE_SET("璁剧疆浜戝瓨鍌ㄦ湇鍔″紑鍏?),
    STORAGE_CLOUD_LIST_QUERY("鏌ヨ璁惧浜戝瓨鍌ㄦ湇鍔?),
    STORAGE_CLOUD_UNBIND("瑙ｇ粦璁惧浜戝瓨鍌?),
    STORAGE_CLOUD_OPEN("寮€閫氳澶囦簯瀛樺偍"),
    STORAGE_FREE_CLOUD_SET("璁剧疆鍏嶈垂浜戝瓨鍌ㄦ湇鍔?),
    STORAGE_SDCARD_FORMAT("鏍煎紡鍖朣D鍗?),
    STORAGE_SDCARD_INFO_GET("鑾峰彇SD鍗′俊鎭?),
    STORAGE_SDCARD_STATUS_GET("鑾峰彇SD鍗＄姸鎬?),
    STORAGE_CLOUD_VIDEO_COUNT_QUERY("鏌ヨ浜戝綍鍍忔暟閲?),
    STORAGE_LOCAL_VIDEO_COUNT_QUERY("鏌ヨ鏈湴褰曞儚鏁伴噺"),
    VIDEO_DOWNLOAD("涓嬭浇褰曞儚"),

    // 璁惧璁剧疆鎸囦护
    DEVICE_RESTART("璁惧閲嶅惎"),
    DEVICE_UPGRADE("璁惧鍗囩骇"),
    DEVICE_WIFI_SET("WiFi璁剧疆"),
    DEVICE_WIFI_SCAN("WiFi鎵弿"),
    DEVICE_SOUND_VOLUME_GET("鑾峰彇璁惧闊抽噺"),
    DEVICE_SOUND_VOLUME_SET("璁剧疆璁惧闊抽噺"),
    DEVICE_CAMERA_STATUS_GET("鑾峰彇鎽勫儚澶寸姸鎬?),
    DEVICE_VERSION_QUERY("鏌ヨ璁惧鐗堟湰淇℃伅"),
    DEVICE_CLOUD_INFO_GET("鑾峰彇璁惧浜戝瓨鍌ㄤ俊鎭?),
    DEVICE_ENABLE_SET("璁剧疆璁惧浣胯兘寮€鍏?),

    // 鎶ヨ绠＄悊鎸囦护
    ALARM_MESSAGE_QUERY("鏌ヨ鎶ヨ娑堟伅"),

    // 浜у搧绠＄悊鎸囦护
    PRODUCT_ADD("浜у搧娣诲姞"),
    PRODUCT_UPDATE("浜у搧鏇存柊"),
    PRODUCT_DELETE("浜у搧鍒犻櫎"),
    PRODUCT_PUBLISH("浜у搧鍙戝竷"),

    // 鍏煎鏃х増鏈寚浠わ紙淇濈暀锛?    DEV_ADD,
    DEV_ADDS,
    DEV_FUNCTION,
    DEV_DEL,
    DEV_UPDATE,
    DEV_MONITOR_TURN,
    MANUAL_CAPTURE,
    DEV_CONTROLLING,
    DEV_MONITOR_PLAY,
    DEV_ELECTRIC_QUANTITY,
    DEV_DOOR_KEYS,
    DEV_OPENDOOR_RECORD,
    DEV_GENERATE_SNAPKEY,
    DEV_DELETE_DOORKEY,
    DEV_SNAPKEY_LIST,
    DEV_WAKE_UP,
    DEV_LIVE,
    DEV_LIVE_STREAMINFO,
    DEV_SETTING,
    DEV_PLAY_BACK,
    DEV_PLAY_BACKCLOUD,
    DEV_VIDEO_LOCAL,
    DEV_VIDEO_CLOUD,
    DEV_SNAP,
    PRO_ADD,
    PRO_UPDATE,
    PRO_DEL,
    PUBPRO_GET,
    PUBPRO_ADD,
    DEV_SDCARD_STATUS,
    DEV_SDCARD,
    RECOVER_SDCARD,
    CAPTURE,
    GET_DEVICE_CLOUD,
    CREATR_DEVICE_RTMP,
    CREATR_DEVICE_FLV,
    INTERCOMBYIDS,
    QUERY_DEVICE_FLV,
    LIST_DEVICE_DETAILS_ID,
    SET_NIGHT_VISION_MODE,
    UP_GRADE_PROCESS_DEVICE,
    SET_LOCAL_RECORD_STREAM,
    QUERY_LOCAL_RECORD_STREAM,
    SET_LOCAL_RECORD_PLAN_RULES,
    GUERY_LOCAL_RECORD_PLAN,
    GET_CLOUD_RECORDS,
    GET_DOWN_LOAD_LIST,
    UN_USED_CLOUD_LIST,
    QUERY_CLOUD_RECORD_CALL_NUM,
    SET_ALL_STORAGE_STRATEGY,
    DEVICE_CLOUD_LIST,
    UN_BIND_DEVICE_CLOUD,
    DOWNLOAD_RECORD,
    OPEN_CLOUD_RECORD,
    SET_STORAGE_STRATEGY,
    FRAME_REVERSE_STATUS,
    SOUND_VOLUME_SIZE_GET,
    CAMERA_STATUS,
    CONTROL_DEVICE_WIFI,
    WIFI_AROUND,
    UPGRADE_DEVICE,
    DEVICE_VERSIONLIST,
    DEVICE_CLOUD,
    ENABLE_CONFIG,
    REVERSE_STATUS,
    RESTART_DEVICE,
    SOUND_VOLUME_SIZE,
    ALARM_MESSAGE,
    DEV_MONITOR_CHECK_ONLINE;

    private String description;

    DownCmd() {
      this.description = super.toString().toLowerCase();
    }

    DownCmd(String description) {
      this.description = description;
    }

    @JsonCreator
    public static DownCmd find(String value) {
      return Stream.of(values())
          .filter(e -> e.getValue().equalsIgnoreCase(value))
          .findFirst()
          .orElse(null);
    }

    @JsonValue
    public String getValue() {
      return super.toString().toLowerCase();
    }

    public String getDescription() {
      return description;
    }
  }

  /** 璁惧璁㈤槄 */
  enum DeviceSubscribe {
    PRODUCT,

    DEVICE;

    private DeviceSubscribe() {}

    @JsonCreator
    public static DeviceSubscribe find(String value) {
      return Stream.of(values())
          .filter(e -> e.getValue().equalsIgnoreCase(value))
          .findFirst()
          .orElse(null);
    }

    @JsonValue
    public String getValue() {
      return super.toString().toLowerCase();
    }
  }

  /** 璁惧鑺傜偣锛岀綉鍏筹紝鐩磋繛锛岀綉鍏冲瓙璁惧 */
  enum DeviceNode {
    /** 鐩磋繛 */
    DEVICE,
    /** 缃戝叧 */
    GATEWAY,
    /** 缃戝叧瀛愯澶?*/
    GATEWAY_SUB_DEVICE,
    /** 瑙嗛骞冲彴瀹炰緥浣滀负缃戝叧 */
    VIDEO_GATEWAY,
    /** 鐗╃悊瑙嗛璁惧锛圛PC/NVR锛?*/
    VIDEO_DEVICE,
    /** 瑙嗛閫氶亾锛圙B28181閫氶亾/璁惧閫氶亾锛?*/
    VIDEO_CHANNEL,
    /** 闈炶棰戜紶鎰熷櫒璁惧锛堥棬绂併€佷竴鍗￠€氱瓑锛?*/
    SENSOR_DEVICE;

    private DeviceNode() {}

    @JsonCreator
    public static DeviceNode find(String value) {
      return Stream.of(values())
          .filter(e -> e.getValue().equalsIgnoreCase(value))
          .findFirst()
          .orElse(null);
    }

    @JsonValue
    public String getValue() {
      return this.name();
    }
  }

  /** 娑堟伅绫诲瀷 */
  enum MessageType {
    /** 鎵€鏈?*/
    ALL,
    /** 灞炴€ф暟鎹笂鎶?*/
    PROPERTIES,
    /** 浜嬩欢 */
    EVENT,
    /** 鎸囦护鍝嶅簲 */
    REPLY,
    /** 寰俊鐢ㄦ埛淇℃伅 */
    WXOPENID,
    /** 鏈嶅姟璋冪敤 */
    FUNCTIONS;

    private MessageType() {}

    @JsonCreator
    public static MessageType find(String value) {
      return Stream.of(values())
          .filter(e -> e.getValue().equalsIgnoreCase(value))
          .findFirst()
          .orElse(MessageType.PROPERTIES);
    }

    public static boolean devReallyReport(MessageType messageType) {
      return MessageType.EVENT.equals(messageType)
          || MessageType.PROPERTIES.equals(messageType)
          || MessageType.REPLY.equals(messageType);
    }

    @JsonValue
    public String getValue() {
      return super.toString().toLowerCase();
    }
  }

  /** 浜嬩欢绫诲瀷 */
  public static enum EventType {
    ;

    private EventType() {}

    @JsonCreator
    public static EventType find(String value) {
      return Stream.of(values())
          .filter(e -> e.getValue().equalsIgnoreCase(value))
          .findFirst()
          .orElse(null);
    }

    @JsonValue
    public String getValue() {
      return super.toString().toLowerCase();
    }
  }

  public static enum ERROR_CODE {
    /** Lora缁堢涓嶅瓨鍦?*/
    DATA_NOT_FIND(700, "鏁版嵁涓嶅瓨鍦?),
    DEV_NOT_FIND(700, "璁惧涓嶅瓨鍦?),
    DEV_NOT_FOR_YOU(701, "璁惧娌℃湁鎿嶄綔鏉冮檺锛?),
    DEV_ADD_DEVICE_ID_EXIST(702, "deivceId宸插瓨鍦?),
    DEV_DEL_DEVICE_NO_ID_EXIST(702, "deivceId涓嶅瓨鍦?),
    DEV_DEL_ERROR(703, "璁惧鍒犻櫎閿欒"),
    DEV_UPDATE_ERROR(704, "璁惧淇敼閿欒"),
    DEV_UPDATE_DEVICE_NO_ID_EXIST(705, "deviceId涓嶅瓨鍦?),
    DEV_CONFIG_DEVICE_NO_ID_EXIST(706, "deviceId涓嶅瓨鍦?),
    DEV_CONFIG_DEVICE_PARA_NULL(707, "鍙傛暟涓虹┖"),
    DEV_CONFIG_DEVICE_PARA_MISS(765, "缂哄皯鍙傛暟"),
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
    DEV_DOWN_FAILE(722, "璁惧涓嬪彂澶辫触"),
    DEV_DOWN_NO_MQTT_TOPIC(723, "mqtt鎺ュ叆锛屼骇鍝乣绔簯閰嶇疆`鏈厤缃寚浠や笅琛屼富棰橀」"),
    DEV_METADATA_NOT_FIND(750, "鐗╂ā鍨嬩笉瀛樺湪"),
    DEV_METADATA_FUNCTION_NOT_FIND(751, "鐗╂ā鍨嬪畾涔夊姛鑳戒笉瀛樺湪"),
    DEV_ADD_ERROR(799, "璁惧娣诲姞閿欒,璇锋鏌ュ弬鏁?),
    DEV_WAIT_ADD(754, "瀛樺湪绛夊緟鍥炶皟璁惧锛岃鍕块噸澶嶆搷浣?),
    HTTP_TIME_OUT(788, "璇锋眰瓒呮椂"),
    WVP_DOWNLOAD_LIMIT(789, "鍚屾椂涓嬭浇鏁伴噺鍒拌揪涓婇檺"),
    WVP_THIRD_APPLICATION_NOT_EXIST(790, "wvp绗笁鏂瑰钩鍙颁笉瀛樺湪");

    //    DEV_ADD_LZ_MODEL_NOT_EXIST(701, "Lora缁堢涓嶅瓨鍦?);

    private Integer code;
    private String name;

    private ERROR_CODE(Integer code, String name) {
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

  public static enum TcpFlushType {
    start,
    reload,
    close
  }

  public static enum ProductFlushType {
    script,
    server,
    client,
    delete
  }

  enum NetwotkType {
    MQTT_CLIENT("MQTT_CLIENT", "mqtt瀹㈡埛绔?),
    TCP_CLIENT("TCP_CLIENT", "tcp瀹㈡埛绔?),
    HTTP_CLIENT("HTTP_CLIENT", "http瀹㈡埛绔?),
    TCP_SERVER("TCP_SERVER", "tcp鏈嶅姟绔?),
    WEB_SOCKET_CLIENT("WEB_SOCKET_CLIENT", "socket瀹㈡埛绔?);
    private String type;
    private String name;

    private NetwotkType(String type, String name) {
      this.type = type;
      this.name = name;
    }

    public String getType() {
      return this.type;
    }

    public String getName() {
      return this.name;
    }

    public static String findType(String type) {
      NetwotkType t =
          Stream.of(values())
              .filter(netwotkType -> netwotkType.getType().equals(type))
              .findFirst()
              .orElse(null);
      if (ObjectUtil.isNull(t)) {
        return "璇ョ綉缁滅被鍨嬩笉瀛樺湪";
      }
      return t.getName();
    }
  }
}

