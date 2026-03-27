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

package cn.universal.persistence.entity.vo;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.annotation.Excel;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Map;
import lombok.Data;

/**
 * 璁惧鍨嬪彿瑙嗗浘瀵硅薄 iot_device_model @Author ruoyi
 *
 * @since 2025-09-09
 */
@Data
@Schema(description = "璁惧鍨嬪彿瑙嗗浘瀵硅薄")
public class IoTDeviceModelVO {

  private static final long serialVersionUID = 1L;

  /** 璁惧鍨嬪彿 */
  @Excel(name = "璁惧鍨嬪彿")
  @Schema(description = "璁惧鍨嬪彿")
  private String deviceModel;

  /** 鍨嬪彿鍚嶇О */
  @Excel(name = "鍨嬪彿鍚嶇О")
  @Schema(description = "鍨嬪彿鍚嶇О")
  private String deviceModelName;

  /** 璁惧鍥炬爣 */
  @Schema(description = "璁惧鍥炬爣")
  private String icon;

  /** 缃戠粶鍗忚 */
  @Excel(name = "缃戠粶鍗忚")
  @Schema(description = "缃戠粶鍗忚")
  private String protocol;

  /** 浜у搧缂栧彿 */
  @Excel(name = "浜у搧缂栧彿")
  @Schema(description = "浜у搧缂栧彿")
  private String productKey;

  /** 椤甸潰閰嶇疆 */
  @Excel(name = "椤甸潰閰嶇疆")
  @Schema(description = "椤甸潰閰嶇疆")
  private Map<String, Object> pageCtrl;

  @Schema(description = "鍚庡彴鍐呴儴鎵╁睍瀛楁")
  private JSONObject extConf;

  public static long getSerialVersionUID() {
    return serialVersionUID;
  }

  public String getDeviceModel() {
    return deviceModel;
  }

  public void setDeviceModel(String deviceModel) {
    this.deviceModel = deviceModel;
  }

  public String getDeviceModelName() {
    return deviceModelName;
  }

  public void setDeviceModelName(String deviceModelName) {
    this.deviceModelName = deviceModelName;
  }

  public String getIcon() {
    return icon;
  }

  public void setIcon(String icon) {
    this.icon = icon;
  }

  public String getProtocol() {
    return protocol;
  }

  public void setProtocol(String protocol) {
    this.protocol = protocol;
  }

  public String getProductKey() {
    return productKey;
  }

  public void setProductKey(String productKey) {
    this.productKey = productKey;
  }

  public Map<String, Object> getPageCtrl() {
    return pageCtrl;
  }

  public void setPageCtrl(String pageCtrl) {
    this.pageCtrl = JSONUtil.parseObj(pageCtrl);
  }

  public JSONObject getExtConf() {
    return extConf;
  }

  public void setExtConf(String extConf) {
    JSONObject map = JSONUtil.parseObj(extConf);
    this.extConf = map;
  }
}

