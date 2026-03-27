package cn.universal.dm.device.entity;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Data;

/**
 * 娑堟伅鎺ㄩ€佺粨鏋? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/7/31 23:06
 */
@Data
@Builder
public class IoTPushResult {

  /** 鎺ㄩ€佹槸鍚︽垚鍔?*/
  private boolean ok;

  /** 绗笁鏂瑰钩鍙扮被鍨?*/
  private String platform;

  /** 浜у搧Key */
  private String productKey;

  /** 璁惧ID */
  private String deviceId;

  /** 鎺ㄩ€佹笭閬?(HTTP, MQTT, Kafka, RocketMQ绛? */
  private String channel;

  /** 鎺ㄩ€佹秷鎭唴瀹?*/
  private String messageContent;

  /** 鎺ㄩ€佹椂闂?*/
  private LocalDateTime pushTime;

  /** 鍝嶅簲鏃堕棿(姣) */
  @Builder.Default private Long responseTime = 0L;

  /** 閿欒淇℃伅 */
  private String errorMessage;

  /** 閿欒浠ｇ爜 */
  private String errorCode;

  /** 閲嶈瘯娆℃暟 */
  private Integer retryCount;

  /** 鏈€澶ч噸璇曟鏁?*/
  private Integer maxRetryCount;

  /** 鎺ㄩ€佺姸鎬?(SUCCESS, FAILED, RETRYING, TIMEOUT) */
  private PushStatus status;

  /** 鎺ㄩ€侀厤缃甀D */
  private String configId;

  /** 璇锋眰ID锛岀敤浜庤拷韪?*/
  private String requestId;

  /** 鎺ㄩ€佺姸鎬佹灇涓?*/
  public enum PushStatus {
    SUCCESS("鎴愬姛"),
    FAILED("澶辫触"),
    RETRYING("閲嶈瘯涓?),
    TIMEOUT("瓒呮椂"),
    CANCELLED("宸插彇娑?);

    private final String description;

    PushStatus(String description) {
      this.description = description;
    }

    public String getDescription() {
      return description;
    }
  }

  /** 鍒涘缓鎴愬姛缁撴灉 */
  public static IoTPushResult success(
      String platform,
      String productKey,
      String deviceId,
      String channel,
      String messageContent,
      Long responseTime) {
    return IoTPushResult.builder()
        .ok(true)
        .platform(platform)
        .productKey(productKey)
        .deviceId(deviceId)
        .channel(channel)
        .messageContent(messageContent)
        .pushTime(LocalDateTime.now())
        .responseTime(responseTime)
        .status(PushStatus.SUCCESS)
        .retryCount(0)
        .build();
  }

  /** 鍒涘缓澶辫触缁撴灉 */
  public static IoTPushResult failed(
      String platform,
      String productKey,
      String deviceId,
      String channel,
      String messageContent,
      String errorMessage,
      String errorCode) {
    return IoTPushResult.builder()
        .ok(false)
        .platform(platform)
        .productKey(productKey)
        .deviceId(deviceId)
        .channel(channel)
        .messageContent(messageContent)
        .pushTime(LocalDateTime.now())
        .errorMessage(errorMessage)
        .errorCode(errorCode)
        .status(PushStatus.FAILED)
        .retryCount(0)
        .build();
  }

  /** 鍒涘缓閲嶈瘯缁撴灉 */
  public static IoTPushResult retry(IoTPushResult original, String errorMessage) {
    return IoTPushResult.builder()
        .ok(false)
        .platform(original.getPlatform())
        .productKey(original.getProductKey())
        .deviceId(original.getDeviceId())
        .channel(original.getChannel())
        .messageContent(original.getMessageContent())
        .pushTime(LocalDateTime.now())
        .errorMessage(errorMessage)
        .errorCode(original.getErrorCode())
        .status(PushStatus.RETRYING)
        .retryCount(original.getRetryCount() + 1)
        .maxRetryCount(original.getMaxRetryCount())
        .configId(original.getConfigId())
        .requestId(original.getRequestId())
        .build();
  }
}

