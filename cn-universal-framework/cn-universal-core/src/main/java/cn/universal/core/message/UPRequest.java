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

package cn.universal.core.message;

import cn.hutool.json.JSONObject;
import cn.universal.common.constant.IoTConstant.DeviceNode;
import cn.universal.common.constant.IoTConstant.MessageType;
import java.io.Serializable;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 涓婅璇锋眰绫? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/8/9 15:51
 */
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Data
@SuperBuilder
public class UPRequest extends Request implements Serializable {

  // true锛氭棤璁鸿澶囧湪绾跨绾胯澶囨寚浠ゆ€绘槸缂撳瓨
  private transient boolean onlyCache;
  // true: 璁惧涓嶅瓨鍦ㄦ椂鐩存帴鏂板璇ヨ澶?  private transient boolean allowInsert;
  private transient boolean standardTcp;
  private transient boolean preStore;
  private String userUnionId;
  private String extDeviceId;

  /** 璁惧鑺傜偣绫诲瀷 */
  private DeviceNode deviceNode;

  private MessageType messageType;
  private String event;
  private String eventName;
  private Map<String, Object> data;
  private Map<String, Object> properties;
  private Map<String, Object> tags;
  private String function;
  private String functionName;
  private JSONObject shadow;
  private String childDeviceId;
  // 瀛愯澶囦俊鎭?  private SubDevice subDevice;

  /** 鐙珛璁㈤槄鍦板潃 */
  private transient Object devSubscribe;

  /** 鏃堕棿 */
  private Long time;

  /** 鏃堕棿鎴冲瓧绗︿覆 */
  private String ts;

  /** 鏄惁鏄痙ebug涓婃姤 */
  private transient boolean debug;

  /** 绌虹殑缂栬В鐮?*/
  private transient boolean emptyProtocol;

  /** 涓嬭topic */
  private String downTopic;
}

