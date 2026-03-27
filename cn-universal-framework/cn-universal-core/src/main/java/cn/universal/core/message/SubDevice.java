package cn.universal.core.message;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 缃戝叧瀛愯澶囦俊鎭? *
 * @author LiexIoT
 * @version 1.0
 * @since 2025/10/16 22:10
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@SuperBuilder
public class SubDevice implements Serializable {
  private static final long serialVersionUID = 1L;
  private String productKey;

  /** modbus浠庣珯鍦板潃 */
  private String slaveAddress;

  /** opcua */
  private String nodeId;

  /** S7鐨凞B鍧楀彿; */
  private String dbNumber;

  /** S7鐨勫亸绉诲湴鍧€; */
  private String offset;
}

