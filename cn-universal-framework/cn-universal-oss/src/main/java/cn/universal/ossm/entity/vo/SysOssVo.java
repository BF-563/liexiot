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

package cn.universal.ossm.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;
import lombok.Data;

/** OSS浜戝瓨鍌ㄨ鍥惧璞?sys_oss @Author Lion Li */
@Data
@Schema(description = "OSS浜戝瓨鍌ㄨ鍥惧璞?)
public class SysOssVo {

  private static final long serialVersionUID = 1L;

  /** 浜戝瓨鍌ㄤ富閿?*/
  @Schema(description = "浜戝瓨鍌ㄤ富閿?)
  private Long ossId;

  /** 鏂囦欢鍚?*/
  @Schema(description = "鏂囦欢鍚?)
  private String fileName;

  /** 鍘熷悕 */
  @Schema(description = "鍘熷悕")
  private String originalName;

  /** 鏂囦欢鍚庣紑鍚?*/
  @Schema(description = "鏂囦欢鍚庣紑鍚?)
  private String fileSuffix;

  /** URL鍦板潃 */
  @Schema(description = "URL鍦板潃")
  private String url;

  /** 鍒涘缓鏃堕棿 */
  @Schema(description = "鍒涘缓鏃堕棿")
  private Date createTime;

  /** 涓婁紶浜?*/
  @Schema(description = "涓婁紶浜?)
  private String createBy;

  /** 鏈嶅姟鍟?*/
  @Schema(description = "鏈嶅姟鍟?)
  private String service;
}

