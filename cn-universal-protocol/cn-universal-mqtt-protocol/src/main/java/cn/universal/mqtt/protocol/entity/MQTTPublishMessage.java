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

import cn.hutool.core.util.StrUtil;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * MQTT鍙戝竷娑堟伅瀹炰綋
 *
 * <p>鐢ㄤ簬琛ㄧず闇€瑕佸彂甯冨埌MQTT Broker鐨勬秷鎭?鏀寔瀹屾暣鐨凪QTT娑堟伅鐗规€? *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MQTTPublishMessage {

  /** 娑堟伅鍞竴鏍囪瘑 */
  private String messageId;

  /** 鐩爣涓婚 */
  private String topic;

  /** 娑堟伅杞借嵎 */
  private byte[] payload;

  //   /**
  //    * 娑堟伅杞借嵎瀛楃涓插舰寮忥紙鍙€夛級锛侊紒锛佹湁鍧憀ombok娌℃湁璧皊etContent
  //    */
  //   private String content;

  /** QoS绾у埆 (0, 1, 2) */
  @Builder.Default private int qos = 1;

  /** 鏄惁淇濈暀娑堟伅 */
  @Builder.Default private boolean retained = false;

  /** 鏄惁閲嶅娑堟伅 */
  @Builder.Default private boolean duplicate = false;

  /** 娑堟伅杩囨湡鏃堕棿锛堢锛?*/
  private Long messageExpiryInterval;

  /** 鍝嶅簲涓婚锛圡QTT 5.0锛?*/
  private String responseTopic;

  /** 鐩稿叧鏁版嵁锛圡QTT 5.0锛?*/
  private byte[] correlationData;

  /** 鐢ㄦ埛灞炴€э紙MQTT 5.0锛?*/
  private Map<String, String> userProperties;

  /** 鍐呭绫诲瀷锛圡QTT 5.0锛?*/
  private String contentType;

  /** 杞借嵎鏍煎紡鎸囩ず鍣紙MQTT 5.0锛?*/
  private Integer payloadFormatIndicator;

  /** 娑堟伅鍒涘缓鏃堕棿 */
  @Builder.Default private LocalDateTime createdTime = LocalDateTime.now();

  /** 鍙戦€佹椂闂?*/
  private LocalDateTime publishTime;

  /** 鏉ユ簮浜у搧Key */
  private String productKey;

  /** 鏉ユ簮璁惧ID */
  private String deviceId;

  /** 娑堟伅绫诲瀷 */
  private String messageType;

  /** 浼樺厛绾?*/
  @Builder.Default private int priority = 0;

  /** 閲嶈瘯娆℃暟 */
  @Builder.Default private int retryCount = 0;

  /** 鏈€澶ч噸璇曟鏁?*/
  @Builder.Default private int maxRetries = 3;

  /** 鏄惁闇€瑕佺‘璁?*/
  @Builder.Default private boolean ackRequired = false;

  /** 纭瓒呮椂鏃堕棿锛堟绉掞級 */
  @Builder.Default private long ackTimeout = 30000;

  /** 鎵╁睍灞炴€?*/
  private Map<String, Object> attributes;

  /** 閿欒淇℃伅 */
  private String errorMessage;

  /** 娑堟伅鐘舵€?*/
  @Builder.Default private MessageStatus status = MessageStatus.CREATED;

  /** 娑堟伅鐘舵€佹灇涓?*/
  public enum MessageStatus {
    CREATED, // 宸插垱寤?    PUBLISHING, // 鍙戝竷涓?    PUBLISHED, // 宸插彂甯?    ACKNOWLEDGED, // 宸茬‘璁?    FAILED, // 鍙戝竷澶辫触
    EXPIRED, // 宸茶繃鏈?    CANCELLED // 宸插彇娑?  }

  /** 鑾峰彇瀛楃涓插舰寮忕殑杞借嵎 */
  public String getPayloadAsString() {
    return StrUtil.str(payload, StandardCharsets.UTF_8);
  }

  /** 鑾峰彇瀛楄妭褰㈠紡鐨勮浇鑽?*/
  public byte[] getPayloadAsBytes() {
    if (payload != null) {
      return payload;
    }
    return new byte[0];
  }

  /** 璁剧疆瀛楄妭杞借嵎 */
  public void setPayload(byte[] payload) {
    this.payload = payload;
  }

  /** 妫€鏌ユ秷鎭槸鍚︽湁鏁?*/
  public boolean isValid() {
    return topic != null && !topic.trim().isEmpty() && (payload != null) && qos >= 0 && qos <= 2;
  }
}

