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
import java.util.List;
import lombok.Data;

/**
 * 璁惧绫诲瀷瑙嗗浘瀵硅薄 @Author gitee.com/LiexIoT
 *
 * @since 2023/1/5 11:36
 */
@Data
@Schema(description = "璁惧绫诲瀷瑙嗗浘瀵硅薄")
public class IoTDeviceTypeVO {

  private static final long serialVersionUID = 1L;

  /** 璁惧绫诲瀷 */
  @Schema(description = "璁惧绫诲瀷")
  private String deviceType;

  /** 璁惧绫诲瀷鍚嶇О */
  @Schema(description = "璁惧绫诲瀷鍚嶇О")
  private String deviceTypeName;

  @Schema(description = "璁惧鍨嬪彿")
  private List<IoTDeviceModelVO> models;
}

