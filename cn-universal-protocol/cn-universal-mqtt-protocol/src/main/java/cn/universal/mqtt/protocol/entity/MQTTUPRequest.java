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

package cn.universal.mqtt.protocol.entity;

import cn.universal.mqtt.protocol.config.MqttConstant;
import cn.universal.persistence.base.BaseUPRequest;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * MQTT娑堟伅瀹炰綋 - 璐┛鏁翠釜澶勭悊閾捐矾鐨勬牳蹇冩暟鎹璞? *
 * <p>鍖呭惈MQTT娑堟伅澶勭悊杩囩▼涓殑鎵€鏈変笂涓嬫枃淇℃伅锛屾敮鎸佸鐞嗗櫒閾炬ā寮? *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/20
 */
@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
public class MQTTUPRequest extends BaseUPRequest {

  /** 鍥炲涓婂眰骞冲彴鐨?*/
  private List<BaseUPRequest> upRequestList;

  /** 娑堟伅鍞竴鏍囪瘑 */
  private String messageId;

  /** MQTT涓婚 */
  private String upTopic;

  /** QoS绾у埆 */
  @Builder.Default private int qos = 1;

  /** 鏄惁淇濈暀娑堟伅 */
  private boolean retained;

  /** 鏄惁閲嶅娑堟伅 */
  private boolean duplicate;

  /** 璁惧鍞竴鏍囪瘑 */
  private String deviceUniqueId;

  /** 澶勭悊闃舵鏍囪 */
  private transient ProcessingStage stage;

  /** 澶勭悊涓婁笅鏂?- 鐢ㄤ簬鍦ㄥ鐞嗗櫒闂翠紶閫掕嚜瀹氫箟鏁版嵁 */
  @Builder.Default private transient Map<String, Object> mqttContext = new ConcurrentHashMap<>();

  /** 閿欒淇℃伅 */
  private String errorMessage;

  /** 鍥炲娑堟伅 - 闇€瑕佸彂甯冪殑鍝嶅簲娑堟伅 */
  private String replyPayload;

  /** 缃戠粶鍞竴鏍囪瘑锛坕ot_product鐨刵etwork_union_id瀛楁) */
  private String networkUnionId;

  /** 鏄惁鐢ㄧ殑绯荤粺鍐呯疆MQTT閫氶亾 */
  private boolean isSysMQTTBroker;

  private MqttConstant.TopicCategory topicCategory;

  /** 缂栬В鐮佷笂涓嬫枃 */
  @Builder.Default private Map<String, Object> codecContext = new ConcurrentHashMap<>();

  /** 璁剧疆缂栬В鐮佷笂涓嬫枃 */
  public void setCodecContextValue(String key, Object value) {
    if (codecContext == null) {
      synchronized (this) {
        codecContext = new ConcurrentHashMap<>();
      }
    }
    if (key != null && value != null) {
      codecContext.put(key, value);
    }
  }

  /** 璁剧疆澶勭悊涓婁笅鏂?*/
  public void setContextValue(String key, Object value) {
    if (key != null && value != null) {
      mqttContext.put(key, value);
    }
  }

  /** 鑾峰彇澶勭悊涓婁笅鏂?*/
  @SuppressWarnings("unchecked")
  public <T> T getContextValue(String key) {
    return (T) mqttContext.get(key);
  }

  /** 妫€鏌ユ槸鍚﹀寘鍚笂涓嬫枃 */
  public boolean hasContextValue(String key) {
    return mqttContext.containsKey(key);
  }

  /** 绉婚櫎涓婁笅鏂?*/
  public void removeContextValue(String key) {
    mqttContext.remove(key);
  }

  /** 鑾峰彇璁惧鍞竴鏍囪瘑 */
  public String getDeviceUniqueId() {
    if (getProductKey() != null && getDeviceId() != null) {
      return getProductKey() + ":" + getDeviceId();
    }
    return null;
  }

  /** 璁剧疆閿欒鐘舵€?*/
  public void setError(String errorMessage) {
    this.errorMessage = errorMessage;
    this.stage = ProcessingStage.ERROR;
  }
}

