/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 鏈枃浠剁敱 gitee.com/LiexIoT 寮€鍙戝苟鎷ユ湁鐗堟潈,鏈粡鎺堟潈涓ョ鎿呰嚜鍟嗙敤銆佸鍒舵垨浼犳挱銆? * @Author: gitee.com/LiexIoT
 * @Email: wo8335224@gmail.com
 * @Wechat: outlookFil
 *
 *
 */

package cn.universal.core.message;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant.DownCmd;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 缁熶竴涓嬭鎸囦护妯″瀷
 * 浣滀负鎵€鏈変笅琛屾寚浠ょ殑鏍囧噯鍖栧叆鍙ｏ紝缁熶竴鍙傛暟鏍煎紡锛岄伩鍏峉tring/JSONObject鏉ュ洖杞崲
 *
 * <p>璁捐鐩爣锛? * <ul>
 *   <li>绫诲瀷瀹夊叏锛氶€氳繃寮虹被鍨嬪瓧娈甸伩鍏嶇被鍨嬭浆鎹㈤敊璇?/li>
 *   <li>鍙傛暟缁熶竴锛氬皢鍒嗘暎鐨勫弬鏁伴泦涓鐞?/li>
 *   <li>鏄撲簬鎵╁睍锛氶€氳繃extensions鏀寔鍗忚鐗瑰畾鍙傛暟</li>
 *   <li>鍚戝悗鍏煎锛氭敮鎸佷粠鏃ф牸寮忥紙String/JSONObject锛夋瀯寤?/li>
 * </ul>
 *
 * @version 1.0
 * @since 2025/10/25
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UnifiedDownlinkCommand implements Serializable {

  private static final long serialVersionUID = 1L;

  // ===== 鏍稿績鍙傛暟锛堟墍鏈夋寚浠ゅ繀椤伙級 =====

  /** 浜у搧鏍囪瘑 */
  private String productKey;

  /** 璁惧ID */
  private String deviceId;

  /** IoT缁熶竴璁惧ID */
  private String iotId;

  /** 鎸囦护绫诲瀷锛堣澶囧鍒犳敼鏌ャ€佸姛鑳戒笅鍙戠瓑锛?*/
  private DownCmd cmd;

  // ===== 閫氱敤鍙傛暟 =====

  /** 搴旂敤鑱斿悎ID */
  private String appUnionId;

  /** 搴旂敤瀹炰緥ID */
  private String applicationId;

  /** 娑堟伅ID锛堢敤浜庤拷韪級 */
  private String msgId;

  /** 鏃堕棿鎴筹紙姣锛?*/
  private Long timestamp;

  /** 澶囨敞璇存槑 */
  private String detail;

  // ===== 缃戝叧鐩稿叧鍙傛暟 =====

  /** 缃戝叧浜у搧Key锛堝瓙璁惧鍦烘櫙锛?*/
  private String gwProductKey;

  /** 缃戝叧璁惧ID锛堝瓙璁惧鍦烘櫙锛?*/
  private String gwDeviceId;

  /** 鎵╁睍璁惧ID锛堝吋瀹瑰瓧娈碉級 */
  private String extDeviceId;

  /** 浠庣珯鍦板潃锛圡odbus绛夊伐涓氬崗璁級 */
  private String slaveAddress;

  // ===== 鍔熻兘鍙傛暟锛堝彲閫夛級 =====

  /** 鍔熻兘璋冪敤鍙傛暟锛堝姛鑳戒笅鍙戝満鏅級 */
  private Map<String, Object> function;

  /** 灞炴€ц缃弬鏁帮紙灞炴€ц缃満鏅級 */
  private Map<String, Object> properties;

  /** 浜嬩欢瑙﹀彂鍙傛暟锛堜簨浠朵笂鎶ュ満鏅級 */
  private Map<String, Object> event;

  /** 鍘熷鏁版嵁锛堝吋瀹规棫绯荤粺锛屼繚鐣橨SONObject鏍煎紡锛?*/
  private JSONObject rawData;

  // ===== 鎵╁睍鍙傛暟锛堝崗璁壒瀹氾級 =====

  /** 鎵╁睍瀛楁锛堢敤浜庡崗璁壒瀹氬弬鏁帮紝閬垮厤姹℃煋鏍稿績瀛楁锛?*/
  @Builder.Default
  private Map<String, Object> extensions = new HashMap<>();

  // ===== 鎺у埗鏍囧織 =====

  /** 璁惧鏄惁澶嶇敤 */
  private boolean deviceReuse;

  /** 鏄惁瓒呯骇绠＄悊鍛?*/
  private boolean isAdmin;

  /** 鏄惁鍏佽鑷姩娉ㄥ唽 */
  private boolean allowInsert;

  // ===== 鍏冩暟鎹?=====

  /** 鎸囦护鍏冩暟鎹紙鐢ㄤ簬璁板綍鏉ユ簮銆佷紭鍏堢骇绛夛級 */
  @Builder.Default
  private CommandMetadata metadata = new CommandMetadata();

  /**
   * 鎸囦护鍏冩暟鎹?   */
  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  public static class CommandMetadata implements Serializable {
    /** 鏉ユ簮锛坵eb/api/rule_engine绛夛級 */
    private String source;

    /** 浼樺厛绾э紙0-鏈€楂?10-鏈€浣庯級 */
    private Integer priority;

    /** 瓒呮椂鏃堕棿锛堟绉掞級 */
    private Long timeout;

    /** 閲嶈瘯娆℃暟 */
    private Integer retryCount;

    /** 鏄惁闇€瑕佸搷搴?*/
    private Boolean requireResponse;
  }

  // ===== 宸ュ巶鏂规硶锛氭敮鎸佸绉嶆瀯寤烘柟寮?=====

  /**
   * 浠嶫SONObject鏋勫缓鍛戒护
   *
   * @param json JSON瀵硅薄
   * @return 缁熶竴鍛戒护瀵硅薄
   */
  public static UnifiedDownlinkCommand fromJson(JSONObject json) {
    if (json == null || json.isEmpty()) {
      throw new IllegalArgumentException("JSON瀵硅薄涓嶈兘涓虹┖");
    }

    UnifiedDownlinkCommand command = new UnifiedDownlinkCommand();

    // 鏍稿績瀛楁
    command.setProductKey(json.getStr("productKey"));
    command.setDeviceId(json.getStr("deviceId"));
    command.setIotId(json.getStr("iotId"));

    // 鎸囦护绫诲瀷
    String cmdStr = json.getStr("cmd");
    if (StrUtil.isNotBlank(cmdStr)) {
      command.setCmd(DownCmd.valueOf(cmdStr));
    }

    // 閫氱敤瀛楁
    command.setAppUnionId(json.getStr("appUnionId"));
    command.setApplicationId(json.getStr("applicationId"));
    command.setMsgId(json.getStr("msgId"));
    command.setTimestamp(json.getLong("timestamp", System.currentTimeMillis()));
    command.setDetail(json.getStr("detail"));

    // 缃戝叧鐩稿叧
    command.setGwProductKey(json.getStr("gwProductKey"));
    command.setGwDeviceId(json.getStr("gwDeviceId"));
    command.setExtDeviceId(json.getStr("extDeviceId"));
    command.setSlaveAddress(json.getStr("slaveAddress"));

    // 鍔熻兘鍙傛暟
    if (json.containsKey("function")) {
      command.setFunction(json.getJSONObject("function"));
    }
    if (json.containsKey("properties")) {
      command.setProperties(json.getJSONObject("properties"));
    }
    if (json.containsKey("event")) {
      command.setEvent(json.getJSONObject("event"));
    }

    // 鎺у埗鏍囧織
    command.setDeviceReuse(json.getBool("deviceReuse", false));
    command.setAdmin(json.getBool("isAdmin", false));  // 浣跨敤setAdmin鑰岄潪setIsAdmin
    command.setAllowInsert(json.getBool("allowInsert", false));

    // 淇濆瓨鍘熷鏁版嵁锛堢敤浜庡崗璁壒瀹氬鐞嗭級
    command.setRawData(json);

    // 鎻愬彇鎵╁睍瀛楁锛坉ata瀛楁鍐呭锛?    if (json.containsKey("data")) {
      JSONObject dataObj = json.getJSONObject("data");
      if (dataObj != null) {
        command.setExtensions(dataObj);
      }
    }

    return command;
  }

  /**
   * 浠庡瓧绗︿覆鏋勫缓鍛戒护
   *
   * @param jsonString JSON瀛楃涓?   * @return 缁熶竴鍛戒护瀵硅薄
   */
  public static UnifiedDownlinkCommand fromString(String jsonString) {
    if (StrUtil.isBlank(jsonString)) {
      throw new IllegalArgumentException("JSON瀛楃涓蹭笉鑳戒负绌?);
    }
    return fromJson(JSONUtil.parseObj(jsonString));
  }

  /**
   * 浠嶮ap鏋勫缓鍛戒护
   *
   * @param map 鍙傛暟Map
   * @return 缁熶竴鍛戒护瀵硅薄
   */
  public static UnifiedDownlinkCommand fromMap(Map<String, Object> map) {
    if (map == null || map.isEmpty()) {
      throw new IllegalArgumentException("Map涓嶈兘涓虹┖");
    }
    return fromJson(new JSONObject(map));
  }

  // ===== 閾惧紡璋冪敤鏂规硶锛堜究浜庢瀯寤猴級 =====

  /**
   * 璁剧疆浜у搧Key锛堥摼寮忚皟鐢級
   */
  public UnifiedDownlinkCommand withProductKey(String productKey) {
    this.productKey = productKey;
    return this;
  }

  /**
   * 璁剧疆璁惧ID锛堥摼寮忚皟鐢級
   */
  public UnifiedDownlinkCommand withDeviceId(String deviceId) {
    this.deviceId = deviceId;
    return this;
  }

  /**
   * 璁剧疆搴旂敤ID锛堥摼寮忚皟鐢級
   */
  public UnifiedDownlinkCommand withAppUnionId(String appUnionId) {
    this.appUnionId = appUnionId;
    return this;
  }

  /**
   * 璁剧疆搴旂敤瀹炰緥ID锛堥摼寮忚皟鐢級
   */
  public UnifiedDownlinkCommand withApplicationId(String applicationId) {
    this.applicationId = applicationId;
    return this;
  }

  /**
   * 璁剧疆鎸囦护绫诲瀷锛堥摼寮忚皟鐢級
   */
  public UnifiedDownlinkCommand withCmd(DownCmd cmd) {
    this.cmd = cmd;
    return this;
  }

  /**
   * 娣诲姞鎵╁睍瀛楁锛堥摼寮忚皟鐢級
   */
  public UnifiedDownlinkCommand addExtension(String key, Object value) {
    if (this.extensions == null) {
      this.extensions = new HashMap<>();
    }
    this.extensions.put(key, value);
    return this;
  }

  /**
   * 璁剧疆鍏冩暟鎹潵婧愶紙閾惧紡璋冪敤锛?   */
  public UnifiedDownlinkCommand withSource(String source) {
    this.metadata.setSource(source);
    return this;
  }

  // ===== 楠岃瘉鏂规硶 =====

  /**
   * 楠岃瘉蹇呭～鍙傛暟
   *
   * @return 褰撳墠瀵硅薄锛堟敮鎸侀摼寮忚皟鐢級
   * @throws IllegalArgumentException 鍙傛暟楠岃瘉澶辫触
   */
  public UnifiedDownlinkCommand validate() {
    if (StrUtil.isBlank(productKey)) {
      throw new IllegalArgumentException("productKey涓嶈兘涓虹┖");
    }
    if (cmd == null) {
      throw new IllegalArgumentException("cmd涓嶈兘涓虹┖");
    }

    // 鏍规嵁涓嶅悓鎸囦护绫诲瀷楠岃瘉鐗瑰畾鍙傛暟
    switch (cmd) {
      case DEV_ADD:
      case DEV_DEL:  // 浣跨敤DEV_DEL鑰岄潪DEV_DELETE
      case DEV_UPDATE:
      case DEV_FUNCTION:
        if (StrUtil.isBlank(deviceId) && StrUtil.isBlank(iotId)) {
          throw new IllegalArgumentException(
              cmd.getValue() + "鎸囦护蹇呴』鎻愪緵deviceId鎴杋otId");
        }
        break;
      default:
        // 鍏朵粬鎸囦护绫诲瀷鐨勯獙璇侀€昏緫鍙互鍚庣画鎵╁睍
        break;
    }

    return this;
  }

  /**
   * 杞崲涓篔SONObject锛堢敤浜庡崗璁眰澶勭悊锛?   *
   * @return JSONObject瀵硅薄
   */
  public JSONObject toJson() {
    JSONObject json = new JSONObject();

    // 鏍稿績瀛楁
    json.set("productKey", productKey);
    json.set("deviceId", deviceId);
    json.set("iotId", iotId);
    json.set("cmd", cmd != null ? cmd.getValue() : null);

    // 閫氱敤瀛楁
    json.set("appUnionId", appUnionId);
    json.set("applicationId", applicationId);
    json.set("msgId", msgId);
    json.set("timestamp", timestamp);
    json.set("detail", detail);

    // 缃戝叧鐩稿叧
    json.set("gwProductKey", gwProductKey);
    json.set("gwDeviceId", gwDeviceId);
    json.set("extDeviceId", extDeviceId);
    json.set("slaveAddress", slaveAddress);

    // 鍔熻兘鍙傛暟
    if (function != null) {
      json.set("function", function);
    }
    if (properties != null) {
      json.set("properties", properties);
    }
    if (event != null) {
      json.set("event", event);
    }

    // 鎺у埗鏍囧織
    json.set("deviceReuse", deviceReuse);
    json.set("isAdmin", isAdmin);
    json.set("allowInsert", allowInsert);

    // 鎵╁睍瀛楁
    if (extensions != null && !extensions.isEmpty()) {
      json.set("data", extensions);
    }

    return json;
  }

  /**
   * 杞崲涓篋ownRequest锛堝吋瀹规棫鏍煎紡锛?   *
   * @return DownRequest瀵硅薄
   */
  public DownRequest toDownRequest() {
    DownRequest request = new DownRequest();
    BeanUtil.copyProperties(this, request);
    return request;
  }

  /**
   * 鑾峰彇鎵╁睍瀛楁鍊?   *
   * @param key 瀛楁鍚?   * @param <T> 鍊肩被鍨?   * @return 瀛楁鍊?   */
  @SuppressWarnings("unchecked")
  public <T> T getExtension(String key) {
    return (T) extensions.get(key);
  }

  /**
   * 鑾峰彇鎵╁睍瀛楁鍊硷紙甯﹂粯璁ゅ€硷級
   *
   * @param key 瀛楁鍚?   * @param defaultValue 榛樿鍊?   * @param <T> 鍊肩被鍨?   * @return 瀛楁鍊兼垨榛樿鍊?   */
  @SuppressWarnings("unchecked")
  public <T> T getExtension(String key, T defaultValue) {
    return (T) extensions.getOrDefault(key, defaultValue);
  }

  @Override
  public String toString() {
    return "UnifiedDownlinkCommand{" +
        "productKey='" + productKey + '\'' +
        ", deviceId='" + deviceId + '\'' +
        ", cmd=" + cmd +
        ", msgId='" + msgId + '\'' +
        '}';
  }
}

