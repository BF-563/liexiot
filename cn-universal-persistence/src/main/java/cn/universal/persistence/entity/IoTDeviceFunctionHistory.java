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

import cn.universal.persistence.common.inteceptor.SQenGenId;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import tk.mybatis.mapper.annotation.KeySql;

/**
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/3/21
 */
@Data
@Table(name = "iot_device_function_history")
public class IoTDeviceFunctionHistory implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @KeySql(genId = SQenGenId.class)
  private Long id;

  private String iotId;
  private String productKey;
  private String deviceId;
  private String deviceName;

  @Schema(description = "鎸囦护閰嶇疆鐘舵€? 0.寰呬笅鍙戯紱1.涓嬪彂涓紱2.宸蹭笅鍙?)
  private Integer downState;

  @Schema(description = "涓嬪彂缁撴灉 0.澶辫触  1.鎴愬姛")
  private Integer downResult;

  private String downError;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date updateTime;

  private Long taskId;
  private Integer retry;
  private String extParam;
}

