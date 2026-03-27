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

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Table(name = "dev_camera_video")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DevCameraVideoVo implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 涓婚敭ID */
  @Id private Long id;

  /** 璁惧搴忓垪鍙?*/
  @Column(name = "device_id")
  private String deviceId;

  /** 褰曞儚鍦板潃 */
  @Column(name = "url")
  private String url;

  /** 褰曞儚鏍囪瘑 */
  @Column(name = "video_index")
  private int videoIndex;

  /** 褰曞儚鐘舵€?*/
  @Column(name = "status")
  private String status;

  /** 鍒涘缓浜?*/
  @Column(name = "create_by")
  private String createBy;

  /** 鎬绘暟 */
  private String total;

  /** 鍒涘缓鏃堕棿 */
  @Column(name = "create_time")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date createTime;

  @Column(name = "begin_time")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date beginTime;

  @Column(name = "end_time")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date endTime;
}

