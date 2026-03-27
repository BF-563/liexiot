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

package cn.universal.persistence.entity;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.core.protocol.support.ProtocolSupportDefinition;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.Date;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Table(name = "iot_device_protocol")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IoTDeviceProtocol implements Serializable {

  private static final long serialVersionUID = 1L;
  private String name;
  private String description;
  private Byte state;
  @Id
  private String id;
  private String type;
  private String configuration;
  private String example;

  /**
   * 鐗堟湰鍙?   */
  @Column(name = "version")
  private String version;

  /**
   * 鍒涘缓鏃堕棿
   */
  @Column(name = "create_time")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date createTime;

  public ProtocolSupportDefinition toDefinition() {
    ProtocolSupportDefinition definition = new ProtocolSupportDefinition();
    JSONObject object = JSONUtil.parseObj(getConfiguration());
    definition.setConfiguration(object);
    definition.setDescription(getDescription());
    definition.setId(getId());
    definition.setName(getName());
    definition.setProvider(object.getStr("provider"));
    definition.setType(getType());
    definition.setState(getState());
    if (object != null && object.containsKey("supportMethods")) {
      JSONArray jsonArray = object.getJSONArray("supportMethods");
      definition.setSupportMethods(jsonArray.stream().map(s -> {
        return (String) s;
      }).collect(Collectors.toSet()));
    }
    return definition;
  }

  public ProtocolSupportDefinition toDefinitionNoScript() {
    ProtocolSupportDefinition definition = new ProtocolSupportDefinition();
    JSONObject object = JSONUtil.parseObj(getConfiguration());
    // 鎶婂嚑鐧捐鐨勫唴瀹瑰垹鎺?    if (object != null && object.containsKey("location")) {
      object.remove("location");
    }
    definition.setConfiguration(object);
    definition.setDescription(getDescription());
    definition.setId(getId());
    definition.setName(getName());
    definition.setProvider(object.getStr("provider"));
    definition.setType(getType());
    definition.setState(getState());
    if (object != null && object.containsKey("supportMethods")) {
      JSONArray jsonArray = object.getJSONArray("supportMethods");
      definition.setSupportMethods(jsonArray.stream().map(s -> {
        return (String) s;
      }).collect(Collectors.toSet()));
    }
    return definition;
  }
}

