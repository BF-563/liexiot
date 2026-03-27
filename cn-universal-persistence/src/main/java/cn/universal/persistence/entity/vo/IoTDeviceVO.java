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

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IoTDeviceVO {

  private static final long serialVersionUID = 1L;

  /** 瀵瑰璁惧鍞竴鏍囪瘑绗?*/
  private String iotId;

  private String gwProductKey;

  /** 璁惧鑷韩搴忓彿 */
  private String deviceId;

  /** 娲剧敓鍏冩暟鎹?鏈夌殑璁惧鐨勫睘鎬э紝鍔熻兘锛屼簨浠跺彲鑳戒細鍔ㄦ€佺殑娣诲姞 */
  private String metadata;

  /** 浜у搧key */
  private String productKey;

  /** 璁惧鍚嶇О */
  private String productName;

  /** 璁惧瀹炰緥鍚嶇О */
  private String deviceName;

  /** 鍒悕 */
  private String nickName;

  private String latlng;

  private String deviceNode;

  private String topic;
  private String subMsgType;
  private String subType;
  private String subUrl;
  private String state;
  private String deviceTypeName;
  private String deviceModel;
  private String classifiedName;
  private String name;
}

