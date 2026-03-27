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

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IoTDeviceBO implements Serializable {

  private static final long serialVersionUID = 1L;
  private Long id;

  /** 瀵瑰璁惧鍞竴鏍囪瘑绗?*/
  private String iotId;

  /** Lora瀵嗛挜 */
  private String secretKey;

  /** 褰掑睘搴旂敤 */
  private String application;

  /** 婵€娲绘椂闂?*/
  private Integer registryTime;

  /** 鏈€鍚庝笂绾挎椂闂?*/
  private Long onlineTime;

  /** 璁惧鑷韩搴忓彿 */
  private String deviceId;

  /** 绗笁鏂硅澶嘔D鍞竴鏍囪瘑绗?*/
  private String extDeviceId;

  /** 鍒悕 */
  private String nickName;

  /** 璁惧鍚嶇О */
  private String productName;

  private Long features;

  /** 缃戝叧浜у搧ProductKey */
  private String gwProductKey;

  private String gwDeviceId;

  /** 璁惧瀵嗛挜 */
  private String deviceSecret;

  /** 浜у搧key */
  private String productKey;

  /** 璁惧瀹炰緥鍚嶇О */
  private String deviceName;

  private String creatorId;
  private String creatorName;

  /** 0-绂荤嚎锛?-鍦ㄧ嚎 */
  private Boolean state;

  /** 璇存槑 */
  private String detail;

  private Long createTime;

  /** 娲剧敓鍏冩暟鎹?鏈夌殑璁惧鐨勫睘鎬э紝鍔熻兘锛屼簨浠跺彲鑳戒細鍔ㄦ€佺殑娣诲姞 */
  private String deriveMetadata;

  /** 鍏朵粬閰嶇疆 */
  private String configuration;

  /** 璁惧鍧愭爣 */
  private String coordinate;

  /** 鍖哄煙ID */
  private String areasId;

  /** 绾害 */
  private String latitude;

  /** 缁忓害 */
  private String longitude;

  private String fenceId;
  private String online;
  private Long devGroupId;

  private String transportProtocol;

  /** 璇锋眰鍙傛暟 */
  @Builder.Default private Map<String, Object> params = new HashMap<>();

  private Boolean hasProtocol;

  /** 鎺ユ敹棰濆鍙傛暟 */
  @Builder.Default private Map<String, Object> otherParams = new HashMap<>();

  private List<String> devGroupName;

  /** 鎵€灞炵埗璁惧淇℃伅 */
  private String gwDeviceInfo;

  /** 瀛愯澶囧湴鍧€ */
  private String slaveAddress;
}

