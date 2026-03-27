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

package cn.universal.databridge.vo;

import cn.universal.databridge.entity.DataBridgeConfig;
import cn.universal.persistence.entity.bo.IoTProductBO;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 鏁版嵁妗ユ帴閰嶇疆VO
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataBridgeConfigVO implements Serializable {

  private static final long serialVersionUID = 1L;

  private Long id;

  /** 閰嶇疆鍚嶇О */
  private String name;

  /** 婧愯寖鍥达細ALL_PRODUCTS-鎵€鏈変骇鍝侊紝SPECIFIC_PRODUCTS-鎸囧畾浜у搧锛孉PPLICATION-搴旂敤 */
  private DataBridgeConfig.SourceScope sourceScope;

  /** 婧愪骇鍝並EY鍒楄〃JSON锛堝綋source_scope=SPECIFIC_PRODUCTS鏃朵娇鐢級 */
  private String sourceProductKeys;

  /** 婧愪骇鍝佸悕绉板垪琛紙鐢ㄤ簬鍓嶇鏄剧ず锛?*/
  private List<IoTProductBO> sourceProductNames;

  /** 婧愬簲鐢↖D锛堝綋source_scope=APPLICATION鏃朵娇鐢級 */
  private Long sourceApplicationId;

  /** 婧愬簲鐢ㄥ悕绉帮紙鐢ㄤ簬鍓嶇鏄剧ず锛?*/
  private String sourceApplicationName;

  /** 鐩爣璧勬簮ID */
  private Long targetResourceId;

  /** 鐩爣璧勬簮鍚嶇О锛堢敤浜庡墠绔樉绀猴級 */
  private String targetResourceName;

  /** 妗ユ帴绫诲瀷(JDBC,KAFKA,MQTT,HTTP,IOTDB,INFLUXDB绛? */
  private DataBridgeConfig.BridgeType bridgeType;

  /** 妯℃澘鍐呭锛圫QL銆丣SON绛夛級 */
  private String template;

  /** Magic鑴氭湰鍐呭锛堢敤鎴疯嚜瀹氫箟澶勭悊閫昏緫锛?*/
  private String magicScript;

  /** 缁熶竴閰嶇疆JSON */
  private String config;

  /** 鐘舵€侊細0绂佺敤锛?鍚敤 */
  private Integer status;

  /** 鎻忚堪 */
  private String description;

  /** 鍒涘缓鑰?*/
  private String createBy;

  /** 鍒涘缓鏃堕棿 */
  private LocalDateTime createTime;

  /** 鏇存柊鑰?*/
  private String updateBy;

  /** 鏇存柊鏃堕棿 */
  private LocalDateTime updateTime;
}

