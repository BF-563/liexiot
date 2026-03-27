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

package cn.universal.ossm.entity.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** OSS浜戝瓨鍌ㄥ垎椤垫煡璇㈠璞?sys_oss @Author Lion Li */
@Data
@Schema(description = "OSS浜戝瓨鍌ㄥ垎椤垫煡璇㈠璞?)
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SysOssBo {

  /** 鍒嗛〉澶у皬 */
  @Schema(description = "鍒嗛〉澶у皬")
  private Integer pageSize;

  /** 褰撳墠椤垫暟 */
  @Schema(description = "褰撳墠椤垫暟")
  private Integer pageNum;

  /** 鎺掑簭鍒?*/
  @Schema(description = "鎺掑簭鍒?)
  private String orderByColumn;

  /** 鎺掑簭鐨勬柟鍚慸esc鎴栬€卆sc */
  private String isAsc;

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

  /** 鏈嶅姟鍟?*/
  @Schema(description = "鏈嶅姟鍟?)
  private String service;

  /** 鍒涘缓鑰?*/
  @Schema(description = "鍒涘缓鑰?)
  private String createBy;
}

