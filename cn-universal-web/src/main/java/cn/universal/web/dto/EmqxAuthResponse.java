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
package cn.universal.web.dto;

import java.util.List;
import lombok.Data;

/**
 * EMQX 璁よ瘉鍝嶅簲 DTO 瀵瑰簲 EMQX 鏈熸湜鐨勮璇佸搷搴旀牸寮? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Data
public class EmqxAuthResponse {

  /** 璁よ瘉缁撴灉锛歛llow-鍏佽锛宒eny-鎷掔粷 */
  private String result;

  /** 鏄惁涓鸿秴绾х敤鎴?*/
  private Boolean is_superuser;

  /** 璁块棶鎺у埗鍒楄〃 */
  private List<AclRule> acl;

  /** 璁よ瘉鍝嶅簲鏋勯€犲嚱鏁?*/
  public EmqxAuthResponse() {}

  /** 璁よ瘉鍝嶅簲鏋勯€犲嚱鏁?*/
  public EmqxAuthResponse(String result) {
    this.result = result;
    this.is_superuser = false;
  }

  /** 璁よ瘉鍝嶅簲鏋勯€犲嚱鏁?*/
  public EmqxAuthResponse(String result, Boolean is_superuser) {
    this.result = result;
    this.is_superuser = is_superuser;
  }

  /** 璁よ瘉鍝嶅簲鏋勯€犲嚱鏁?*/
  public EmqxAuthResponse(String result, Boolean is_superuser, List<AclRule> acl) {
    this.result = result;
    this.is_superuser = is_superuser;
    this.acl = acl;
  }

  /** ACL 瑙勫垯绫?*/
  @Data
  public static class AclRule {
    /** 涓婚 */
    private String topic;

    /** 鏉冮檺锛歛llow-鍏佽锛宒eny-鎷掔粷 */
    private String permission;

    /** 鎿嶄綔锛歱ublish-鍙戝竷锛宻ubscribe-璁㈤槄锛宎ll-鍏ㄩ儴 */
    private String action;

    /** ACL 瑙勫垯鏋勯€犲嚱鏁?*/
    public AclRule() {}

    /** ACL 瑙勫垯鏋勯€犲嚱鏁?*/
    public AclRule(String topic, String permission, String action) {
      this.topic = topic;
      this.permission = permission;
      this.action = action;
    }
  }
}

