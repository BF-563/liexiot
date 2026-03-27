package cn.universal.web.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * EMQX ACL 鎺堟潈鍝嶅簲 DTO
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmqxAclResponse {

  /** 鎺堟潈缁撴灉锛歛llow 鎴?deny */
  private String result;
}

