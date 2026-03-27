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

package cn.universal.mqtt.protocol.entity;

import cn.hutool.json.JSONUtil;
import cn.universal.core.message.DownCommonData;
import cn.universal.persistence.base.BaseDownRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * http涓嬭鍙傛暟
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/8/19 11:19
 */
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Data
@SuperBuilder
public class MQTTDownRequest extends BaseDownRequest {

  private String downResult;
  private DownCommonData downCommonData;

  private String downTopic;

  // ===== 缃戝叧瀛愯澶囨敮鎸侊紙缃戝叧浠ｇ悊妯″紡锛?====

  /** 瀛愯澶嘔D锛堢綉鍏充唬鐞嗘ā寮忔椂浣跨敤锛岃褰曠湡瀹炵殑瀛愯澶嘔D锛?*/
  private String subDeviceId;

  /** 瀛愯澶嘝roductKey锛堢綉鍏充唬鐞嗘ā寮忔椂浣跨敤锛岃褰曠湡瀹炵殑瀛愯澶嘝roductKey锛?*/
  private String subProductKey;

  /** 鏄惁涓虹綉鍏充唬鐞嗘ā寮忥紙true琛ㄧず浣跨敤缃戝叧璁惧閫氫俊锛屼絾缂栬В鐮佺敤瀛愯澶囷級 */
  private Boolean isGatewayProxy = false;

  public DownCommonData getDownCommonData() {
    if (getData() != null) {
      this.downCommonData = JSONUtil.toBean(getData(), DownCommonData.class);
      return downCommonData;
    }
    return new DownCommonData();
  }
}

