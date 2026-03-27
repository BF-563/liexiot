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

import cn.universal.common.annotation.Excel;
import cn.universal.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * scene_linkage琛?SceneLinkage @Author gitee.com/LiexIoT
 *
 * @since 2023-03-01
 */
@Table(name = "scene_linkage")
@Data
@EqualsAndHashCode(callSuper = false)
public class SceneLinkageBO extends BaseEntity {

  private static final long serialVersionUID = 1L;

  /** $column.columnComment */
  @Id private Long id;

  /** 鍦烘櫙鍚嶇О */
  @Excel(name = "鍦烘櫙鍚嶇О")
  @Column(name = "scene_name")
  private String sceneName;

  /** 瑙﹀彂鏉′欢 all.鍏ㄩ儴 one.浠绘剰涓€涓?*/
  @Excel(name = "瑙﹀彂鏉′欢 all.鍏ㄩ儴 one.浠绘剰涓€涓?)
  @Column(name = "touch")
  private String touch;

  /** 瑙﹀彂鏉′欢 */
  @Excel(name = "瑙﹀彂鏉′欢")
  @Column(name = "trigger_condition")
  private List<TriggerBO> triggerCondition;

  /** 鎵ц鍔ㄤ綔 */
  @Excel(name = "鎵ц鍔ㄤ綔")
  @Column(name = "exec_action")
  private List<TriggerBO> execAction;

  /** 娌夐粯鍛ㄦ湡 */
  @Excel(name = "娌夐粯鍛ㄦ湡")
  @Column(name = "sleep_cycle")
  private Long sleepCycle;

  /** 0鍚敤 1鍋滅敤 */
  @Excel(name = "0鍚敤 1鍋滅敤")
  @Column(name = "status")
  private Integer status;

  /** 璁惧id */
  @Excel(name = "璁惧id")
  @Column(name = "dev_id")
  private String devId;
}

