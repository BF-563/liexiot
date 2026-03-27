package cn.universal.persistence.entity.bo;

import java.io.Serializable;
import lombok.Builder;
import lombok.Data;

/**
 * 涓婅鎺ㄩ€侀厤缃瓸O
 *
 * @author gitee.com/LiexIoT
 * @since 2025/7/12 10:47
 */
@Data
@Builder
public class UPPushBO implements Serializable {

  private static final long serialVersionUID = 1L;

  // HTTP 鎺ㄩ€侀厤缃?  private HttpPushConfig http;

  // MQTT 鎺ㄩ€侀厤缃?  private MqttPushConfig mqtt;

  // Kafka 鎺ㄩ€侀厤缃?  private KafkaPushConfig kafka;

  // RocketMQ 鎺ㄩ€侀厤缃?  private RocketMQPushConfig rocketMQ;

  // 缁熻閰嶇疆
  private StatisticsConfig statistics;

  // 閲嶈瘯閰嶇疆
  private RetryConfig retry;

  /** HTTP 鎺ㄩ€侀厤缃?*/
  @Data
  @Builder
  public static class HttpPushConfig implements Serializable {

    private static final long serialVersionUID = 1L;
    private String url;
    private boolean enable;
    private String header;
    private String secret;
    private boolean support;
  }

  /** MQTT 鎺ㄩ€侀厤缃?*/
  @Data
  @Builder
  public static class MqttPushConfig implements Serializable {

    private static final long serialVersionUID = 1L;
    private String url;
    private String topic;
    private boolean enable;
    private boolean support;
    private String password;
    private String username;
  }

  /** Kafka 鎺ㄩ€侀厤缃?*/
  @Data
  @Builder
  public static class KafkaPushConfig implements Serializable {

    private static final long serialVersionUID = 1L;
    private boolean enable;
    private boolean support;
  }

  /** RocketMQ 鎺ㄩ€侀厤缃?*/
  @Data
  @Builder
  public static class RocketMQPushConfig implements Serializable {

    private static final long serialVersionUID = 1L;
    private boolean enable;
    private boolean support;
  }

  /** 缁熻閰嶇疆 */
  @Data
  @Builder
  public static class StatisticsConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 鏄惁鍚敤缁熻 */
    private boolean enable = true;

    /** 缁熻鏁版嵁淇濈暀鏃堕棿锛堝ぉ锛?*/
    private Integer retentionDays = 30;

    /** 寮傛缁熻 */
    private boolean async = true;
  }

  /** 閲嶈瘯閰嶇疆 */
  @Data
  @Builder
  public static class RetryConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 鏄惁鍚敤閲嶈瘯 */
    private boolean enable = true;

    /** 鏈€澶ч噸璇曟鏁?*/
    private Integer maxCount = 3;

    /** 閲嶈瘯闂撮殧锛堝垎閽燂級 */
    private Integer intervalMinutes = 5;

    /** 閲嶈瘯闃熷垪淇濈暀鏃堕棿锛堝ぉ锛?*/
    private Integer queueRetentionDays = 1;

    /** 澶辫触璁板綍淇濈暀鏃堕棿锛堝ぉ锛?*/
    private Integer failedRetentionDays = 7;
  }
}

