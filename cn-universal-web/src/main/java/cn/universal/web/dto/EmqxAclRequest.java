package cn.universal.web.dto;

import lombok.Data;

/**
 * EMQX ACL 鎺堟潈璇锋眰 DTO
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Data
public class EmqxAclRequest {

  /** 鐢ㄦ埛鍚?*/
  private String username;

  /** 涓婚 */
  private String topic;

  /** 鎿嶄綔绫诲瀷锛歱ublish 鎴?subscribe */
  private String action;

  /** 瀹㈡埛绔疘D */
  private String clientid;

  /** IP鍦板潃 */
  private String ip_address;

  /** 鍗忚鐗堟湰 */
  private String proto_ver;

  /** 绔彛 */
  private Integer port;

  /** 鎸傝浇鐐?*/
  private String mountpoint;
}

