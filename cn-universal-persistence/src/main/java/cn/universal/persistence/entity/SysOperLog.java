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

import cn.universal.common.annotation.Excel;
import cn.universal.common.annotation.Excel.ColumnType;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/** 鎿嶄綔鏃ュ織璁板綍琛?oper_log @Author ruoyi */
@Data
@NoArgsConstructor
@Accessors(chain = true)
public class SysOperLog implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 鏃ュ織涓婚敭 */
  @Excel(name = "鎿嶄綔搴忓彿", cellType = ColumnType.NUMERIC)
  @Id
  private Long operId;

  /** 鎿嶄綔妯″潡 */
  @Excel(name = "鎿嶄綔妯″潡")
  private String title;

  /** 涓氬姟绫诲瀷锛?鍏跺畠 1鏂板 2淇敼 3鍒犻櫎锛?*/
  @Excel(name = "涓氬姟绫诲瀷", readConverterExp = "0=鍏跺畠,1=鏂板,2=淇敼,3=鍒犻櫎,4=鎺堟潈,5=瀵煎嚭,6=瀵煎叆,7=寮洪€€,8=鐢熸垚浠ｇ爜,9=娓呯┖鏁版嵁")
  private Integer businessType;

  /** 涓氬姟绫诲瀷鏁扮粍 */
  @Transient private Integer[] businessTypes;

  /** 璇锋眰鏂规硶 */
  @Excel(name = "璇锋眰鏂规硶")
  private String method;

  /** 璇锋眰鏂瑰紡 */
  @Excel(name = "璇锋眰鏂瑰紡")
  private String requestMethod;

  /** 鎿嶄綔绫诲埆锛?鍏跺畠 1鍚庡彴鐢ㄦ埛 2鎵嬫満绔敤鎴凤級 */
  @Excel(name = "鎿嶄綔绫诲埆", readConverterExp = "0=鍏跺畠,1=鍚庡彴鐢ㄦ埛,2=鎵嬫満绔敤鎴?)
  private Integer operatorType;

  /** 鎿嶄綔浜哄憳 */
  @Excel(name = "鎿嶄綔浜哄憳")
  private String operName;

  /** 閮ㄩ棬鍚嶇О */
  @Excel(name = "閮ㄩ棬鍚嶇О")
  private String deptName;

  /** 璇锋眰url */
  @Excel(name = "璇锋眰鍦板潃")
  private String operUrl;

  /** 鎿嶄綔鍦板潃 */
  @Excel(name = "鎿嶄綔鍦板潃")
  private String operIp;

  /** 鎿嶄綔鍦扮偣 */
  @Excel(name = "鎿嶄綔鍦扮偣")
  private String operLocation;

  /** 璇锋眰鍙傛暟 */
  @Excel(name = "璇锋眰鍙傛暟")
  private String operParam;

  /** 杩斿洖鍙傛暟 */
  @Excel(name = "杩斿洖鍙傛暟")
  private String jsonResult;

  /** 鎿嶄綔鐘舵€侊紙0姝ｅ父 1寮傚父锛?*/
  @Excel(name = "鐘舵€?, readConverterExp = "0=姝ｅ父,1=寮傚父")
  private Integer status;

  /** 閿欒娑堟伅 */
  @Excel(name = "閿欒娑堟伅")
  private String errorMsg;

  /** 鎿嶄綔鏃堕棿 */
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Excel(name = "鎿嶄綔鏃堕棿", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
  private Date operTime;

  /** 璇锋眰鍙傛暟 */
  @Transient private Map<String, Object> params = new HashMap<>();
}

