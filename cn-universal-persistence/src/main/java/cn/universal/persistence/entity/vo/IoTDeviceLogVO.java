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

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@Schema(description = "璁惧鏃ュ織瑙嗗浘瀵硅薄")
public class IoTDeviceLogVO {

  private static final long serialVersionUID = 1L;

  /*-----------------鏃ュ織淇℃伅---------------------*/

  /** 鏃ュ織ID锛岄潪鑷 */
  private Long id;

  /** 璁惧缂栫爜 */
  private String iotId;

  /** 璁惧搴忓垪鍙?*/
  private String deviceId;

  /** 浜у搧ID */
  private String productKey;

  /** 璁惧鍚嶇О */
  private String deviceName;

  /** 娑堟伅绫诲瀷 */
  private String messageType;

  /** 鎸囦护ID */
  private String commandId;

  /** 鎸囦护鐘舵€?*/
  private Integer commandStatus;

  /** 浜嬩欢鍚嶇О */
  private String event;

  /** 缁忕含搴?*/
  private String point;

  /** 鍐呭 */
  private String content;

  /** 鍒涘缓鏃堕棿 */
  private LocalDateTime createTime;
}

