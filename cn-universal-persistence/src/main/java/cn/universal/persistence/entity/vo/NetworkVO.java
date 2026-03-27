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

import cn.universal.persistence.entity.Network;
import cn.universal.persistence.entity.bo.IoTProductBO;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 缃戠粶缁勪欢瑙嗗浘瀵硅薄
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class NetworkVO extends Network {

  /** 缃戠粶绫诲瀷鍚嶇О */
  private String typeName;

  /** 鐘舵€佸悕绉?*/
  private String stateName;

  /** 鍒涘缓鏃堕棿鏍煎紡鍖?*/
  private String createDateStr;

  /** 閰嶇疆瀵硅薄锛堣В鏋愬悗鐨凧SON锛?*/
  private Object configObject;

  /** 鍚敤/鍋滅敤鐘舵€佸悕绉?*/
  private String enableName;

  /** 鏄惁姝ｅ湪杩愯 */
  private boolean running;

  /** 缁戝畾mqtt浜у搧鏁伴噺 */
  private int bindMqttServerProductCount;

  /** 缁戝畾鐨刴qtt浜у搧淇℃伅 */
  private List<IoTProductBO> bindMqttServerProducts;

  /** 缁戝畾tcp浜у搧鏁伴噺 */
  private int bindTcpServerProductCount;

  /** 缁戝畾鐨則cp浜у搧淇℃伅 */
  private IoTProductBO bindTcpServerProducts;
}

