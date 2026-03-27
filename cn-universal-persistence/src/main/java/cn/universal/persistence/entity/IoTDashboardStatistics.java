package cn.universal.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tk.mybatis.mapper.annotation.KeySql;

/**
 * 浠〃鐩樼粺璁″疄浣? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "iot_dashboard_statistics")
public class IoTDashboardStatistics implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @KeySql(useGeneratedKeys = true)
  private Long id;

  /** 缁熻鏃ユ湡 */
  @Column(name = "stat_date")
  private LocalDate statDate;

  /** 浜у搧Key锛孨ULL琛ㄧず鍏ㄤ骇鍝?*/
  @Column(name = "product_key")
  private String productKey;

  /** 鎺ㄩ€佹笭閬擄紝NULL琛ㄧず鍏ㄦ笭閬?*/
  @Column(name = "channel")
  private String channel;

  /** 鎸囨爣绫诲瀷 */
  @Column(name = "metric_type")
  private String metricType;

  /** 鎸囨爣鍊?*/
  @Column(name = "metric_value")
  private Long metricValue;

  /** 鍒涘缓鏃堕棿 */
  @Column(name = "create_time")
  private LocalDateTime createTime;

  /** 鏇存柊鏃堕棿 */
  @Column(name = "update_time")
  private LocalDateTime updateTime;

  /** 鎸囨爣绫诲瀷鏋氫妇 */
  public enum MetricType {
    DEVICE_TOTAL("device_total", "璁惧鎬绘暟"),
    DEVICE_ONLINE("device_online", "鍦ㄧ嚎璁惧鏁?),
    MESSAGE_TOTAL("message_total", "娑堟伅鎬绘暟"),
    MESSAGE_SUCCESS("message_success", "鎴愬姛娑堟伅鏁?),
    MESSAGE_FAILED("message_failed", "澶辫触娑堟伅鏁?),
    MESSAGE_RETRY("message_retry", "閲嶈瘯娑堟伅鏁?),
    MESSAGE_PUSH("message_push", "鎺ㄩ€佹秷鎭暟");

    private final String code;
    private final String description;

    MetricType(String code, String description) {
      this.code = code;
      this.description = description;
    }

    public String getCode() {
      return code;
    }

    public String getDescription() {
      return description;
    }
  }
}

