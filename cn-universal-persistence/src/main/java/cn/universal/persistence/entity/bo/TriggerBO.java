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

package cn.universal.persistence.entity.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Arrays;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.util.StringUtils;

/**
 * todo @Author gitee.com/LiexIoT
 *
 * @since 2025/8/26 18:51
 */
@Data
@Schema(description = "璁惧鍛婅瑙勫垯")
public class TriggerBO {

  // 瑙﹀彂鏂瑰紡,瀹氭椂,璁惧
  @Schema(description = "瑙﹀彂鏂瑰紡")
  private String trigger = TriggerType.device.name();

  // trigger涓哄畾鏃朵换鍔℃椂鐨刢ron琛ㄨ揪寮?  @Schema(description = "瀹氭椂瑙﹀彂cron琛ㄨ揪寮?)
  private String cron;

  // 绫诲瀷,灞炴€ф垨鑰呬簨浠?
  @Schema(description = "瑙﹀彂娑堟伅绫诲瀷")
  private String type;

  @Schema(description = "璁惧ID")
  private String deviceId;

  @Schema(description = "璁惧鍚嶇О")
  private String deviceName;

  @Schema(description = "浜у搧Key")
  private String productKey;

  // 鐗╂ā鍨嬪睘鎬ф垨鑰呬簨浠剁殑鏍囪瘑 濡? fire_alarm
  @Schema(description = "鐗╂ā鍨嬭〃绀?濡?灞炴€D,浜嬩欢ID")
  private String modelId;

  // 杩囨护鏉′欢
  @Schema(description = "鏉′欢")
  private List<ConditionFilter> filters;

  @Schema(description = "鍔ㄤ綔鍙傛暟")
  private List<ExecData> execData;

  @Schema(description = "閫氱煡妯℃澘ID")
  private String noticeTemplateId;

  @Schema(description = "閫氱煡妯℃澘鍚嶇О")
  private String noticeTemplateName;

  @Schema(description = "娑堟伅鎺ュ彈鑰?)
  private String receivers;

  @AllArgsConstructor
  @Getter
  public enum MessageType {
    // 灞炴€?    properties,
    // 浜嬩欢
    event,
    // 鍔熻兘璋冪敤鍥炲
    functions;
  }

  @Getter
  @AllArgsConstructor
  public enum TriggerType implements Serializable {
    // 璁惧娑堟伅
    device(Arrays.asList(MessageType.properties, MessageType.event)),
    // 瀹氭椂,瀹氭椂鑾峰彇鍙敮鎸佽幏鍙栬澶囧睘鎬у拰璋冪敤鍔熻兘.
    timer(Arrays.asList(MessageType.properties, MessageType.functions));

    final List<MessageType> supportMessageTypes;
  }

  @Getter
  @Setter
  public static class ExecData implements Serializable {

    @Schema(description = "鍙傛暟id")
    private String id;

    @Schema(description = "鍙傛暟鍚?)
    private String name;

    @Schema(description = "鍙傛暟鍊?)
    private String params;
  }

  @Getter
  @Setter
  public static class ConditionFilter implements Serializable {

    // 杩囨护鏉′欢key 濡? temperature
    @Schema(description = "鏉′欢key")
    private String key;

    // 杩囨护鏉′欢鍊?    @Schema(description = "鍊?)
    private String value;

    // 鎿嶄綔绗? 绛変簬,澶т簬,灏忎簬....
    @Schema(description = "姣斿鏂瑰紡")
    private String operator = Operator.eq.name();

    public void validate() {
      if (StringUtils.isEmpty(key)) {
        throw new IllegalArgumentException("鏉′欢key涓嶈兘涓虹┖");
      }
      if (StringUtils.isEmpty(value)) {
        throw new IllegalArgumentException("鏉′欢鍊间笉鑳戒负绌?);
      }
    }
  }

  @AllArgsConstructor
  @Getter
  public enum Operator {
    eq("=="),
    not("!="),
    gt(">"),
    lt("<"),
    gte(">="),
    lte("<="),
    like("like");

    private final String symbol;

    public Object convert(String value) {
      return value;
    }
  }

  @Getter
  @AllArgsConstructor
  public enum ExecTriggerType implements Serializable {
    device,
    notice;
  }

  @Schema(description = "鍔ㄤ綔瑙﹀彂绫诲瀷: device/notice")
  private ExecTriggerType execTriggerType;
}

