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

import cn.hutool.json.JSONObject;
import cn.universal.common.domain.R;
import cn.universal.core.message.UnifiedDownlinkCommand;
import java.util.HashMap;
import java.util.Map;
import lombok.Data;

/**
 * 涓嬭澶勭悊涓婁笅鏂? * 璐┛鏁翠釜涓嬭澶勭悊娴佺▼锛岀敤浜庢嫤鎴櫒闂翠紶閫掓暟鎹? *
 * @version 1.0
 * @since 2025/10/24
 */
@Data
public class DownlinkContext<T> {

  /** 缁熶竴鍛戒护瀵硅薄锛堟帹鑽愪娇鐢紝绫诲瀷瀹夊叏锛?*/
  private UnifiedDownlinkCommand command;

  /** 鍘熷娑堟伅锛堝瓧绗︿覆鏍煎紡锛?*/
  private String rawMessage;

  /** 鍘熷娑堟伅锛圝SON鏍煎紡锛?*/
  private JSONObject jsonMessage;

  /** 杞崲鍚庣殑璇锋眰瀵硅薄 */
  private T downRequest;

  /** 澶勭悊缁撴灉 */
  private R<?> result;

  /** 涓婁笅鏂囧睘鎬э紙鐢ㄤ簬鎷︽埅鍣ㄩ棿浼犻€掓暟鎹級 */
  private Map<String, Object> attributes = new HashMap<>();

  /** 鍗忚绫诲瀷浠ｇ爜 */
  private String protocolCode;

  /** 鍗忚鍚嶇О */
  private String protocolName;

  /** 寮€濮嬫椂闂存埑 */
  private long startTime;

  /** 缁撴潫鏃堕棿鎴?*/
  private long endTime;

  /** 鏄惁琚嫤鎴?*/
  private boolean intercepted = false;

  /** 涓柇鍘熷洜 */
  private String interruptReason;

  /** 寮傚父淇℃伅 */
  private Exception exception;

  /**
   * 璁剧疆灞炴€?   *
   * @param key 灞炴€ч敭
   * @param value 灞炴€у€?   */
  public void setAttribute(String key, Object value) {
    if (attributes == null) {
      attributes = new HashMap<>();
    }
    attributes.put(key, value);
  }

  /**
   * 鑾峰彇灞炴€?   *
   * @param key 灞炴€ч敭
   * @return 灞炴€у€?   */
  @SuppressWarnings("unchecked")
  public <V> V getAttribute(String key) {
    if (attributes == null) {
      return null;
    }
    return (V) attributes.get(key);
  }

  /**
   * 鑾峰彇灞炴€э紙甯﹂粯璁ゅ€硷級
   *
   * @param key 灞炴€ч敭
   * @param defaultValue 榛樿鍊?   * @return 灞炴€у€兼垨榛樿鍊?   */
  @SuppressWarnings("unchecked")
  public <V> V getAttribute(String key, V defaultValue) {
    if (attributes == null) {
      return defaultValue;
    }
    return (V) attributes.getOrDefault(key, defaultValue);
  }

  /**
   * 绉婚櫎灞炴€?   *
   * @param key 灞炴€ч敭
   */
  public void removeAttribute(String key) {
    if (attributes != null) {
      attributes.remove(key);
    }
  }

  /**
   * 妫€鏌ユ槸鍚﹀寘鍚睘鎬?   *
   * @param key 灞炴€ч敭
   * @return 鏄惁鍖呭惈
   */
  public boolean hasAttribute(String key) {
    return attributes != null && attributes.containsKey(key);
  }

  /**
   * 鑾峰彇澶勭悊鑰楁椂锛堟绉掞級
   *
   * @return 鑰楁椂
   */
  public long getDuration() {
    if (startTime == 0) {
      return 0;
    }
    long end = endTime > 0 ? endTime : System.currentTimeMillis();
    return end - startTime;
  }

  /**
   * 鏍囪涓哄凡鎷︽埅
   *
   * @param reason 鎷︽埅鍘熷洜
   */
  public void markIntercepted(String reason) {
    this.intercepted = true;
    this.interruptReason = reason;
  }

  /**
   * 鑾峰彇浜у搧Key锛堜粠灞炴€т腑鎻愬彇锛?   *
   * @return 浜у搧Key
   */
  public String getProductKey() {
    return getAttribute("productKey");
  }

  /**
   * 璁剧疆浜у搧Key
   *
   * @param productKey 浜у搧Key
   */
  public void setProductKey(String productKey) {
    setAttribute("productKey", productKey);
  }

  /**
   * 鑾峰彇璁惧ID锛堜粠灞炴€т腑鎻愬彇锛?   *
   * @return 璁惧ID
   */
  public String getDeviceId() {
    return getAttribute("deviceId");
  }

  /**
   * 璁剧疆璁惧ID
   *
   * @param deviceId 璁惧ID
   */
  public void setDeviceId(String deviceId) {
    setAttribute("deviceId", deviceId);
  }

  /**
   * 鑾峰彇IoT ID锛堜粠灞炴€т腑鎻愬彇锛?   *
   * @return IoT ID
   */
  public String getIotId() {
    return getAttribute("iotId");
  }

  /**
   * 璁剧疆IoT ID
   *
   * @param iotId IoT ID
   */
  public void setIotId(String iotId) {
    setAttribute("iotId", iotId);
  }
}

