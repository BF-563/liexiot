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
 * 鍏徃瑙嗗浘瀵硅薄 @Author gitee.com/LiexIoT
 *
 * @since 2023/1/5 11:35
 */
@Data
@Schema(description = "鍏徃瑙嗗浘瀵硅薄")
public class IoTDeviceCompanyVO {

  private static final long serialVersionUID = 1L;

  /** 鍘傚缂栧彿 */
  @Schema(description = "鍘傚缂栧彿")
  private String companyNo;

  /** 鍘傚鍚嶇О */
  @Schema(description = "鍘傚鍚嶇О")
  private String companyName;

  @Schema(description = "璁惧绫诲瀷")
  private List<IoTDeviceTypeVO> devices;
}

