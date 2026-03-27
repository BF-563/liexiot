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

package cn.universal.persistence.dto;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant.DeviceNode;
import cn.universal.core.metadata.DeviceMetadata;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IoTDeviceDTO {

  /** 褰掑睘搴旂敤ID */
  private String applicationId;

  private String appId;
  private String userId;

  /** 鐢ㄦ埛鍞竴鏍囧織 */
  private String userUnionId;

  private String upTopic;
  private String downTopic;
  private String scope;
  private String iotId;
  private String deviceId;
  private String extDeviceId;
  private String deviceName;
  private DeviceNode deviceNode;
  private String productKey;
  private String productName;
  private String thirdPlatform;
  private String gwProductKey;
  private String metadata;
  private String configuration;
  // 鍦ㄧ嚎鍜岀绾?  private Boolean state;

  /** 搴旂敤鐘舵€?true琛ㄧず绂佺敤 */
  private boolean appDisable;

  /** 棣栨娉ㄥ唽鏃堕棿 */
  private Integer registryTime;

  private Integer onlineTime;
  private List<String> devGroupId;
  private JSONObject productConfig;

  /** 鏄惁鏈夊奖瀛?*/
  private boolean shadow;

  /** 璁惧閰嶇疆瀛楁 */
  private String devConfiguration;

  private String areasId;
  private String coordinate;
  private String detail;
  private String storePolicyCfg;
  private String storePolicy;

  /**
   * 鍘熶覆
   *
   * @return
   */
  private String payload;

  @JsonIgnore
  public DeviceMetadata getDeviceMetadata() {
    if (StrUtil.isNotBlank(metadata)) {
      return new DeviceMetadata(new JSONObject(metadata));
    }
    return new DeviceMetadata(new JSONObject());
  }

  public JSONObject getProductConfig() {
    if (StrUtil.isNotBlank(configuration)) {
      productConfig = JSONUtil.parseObj(configuration);
    } else {
      productConfig = new JSONObject();
    }
    return productConfig;
  }

  public void clearMetadata() {
    setMetadata(null);
  }
}

