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

package cn.universal.databridge.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 鏁版嵁妗ユ帴閰嶇疆瀹炰綋
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "iot_data_bridge_config")
public class DataBridgeConfig implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 閰嶇疆鍚嶇О */
  @Column(name = "name")
  private String name;

  /** 婧愯寖鍥达細ALL_PRODUCTS-鎵€鏈変骇鍝侊紝SPECIFIC_PRODUCTS-鎸囧畾浜у搧锛孉PPLICATION-搴旂敤 */
  @Column(name = "source_scope")
  @Enumerated(EnumType.STRING)
  private SourceScope sourceScope;

  /** 婧愪骇鍝並EY鍒楄〃JSON锛堝綋source_scope=SPECIFIC_PRODUCTS鏃朵娇鐢級 */
  @Column(name = "source_product_keys")
  private String sourceProductKeys;

  /** 婧愬簲鐢↖D锛堝綋source_scope=APPLICATION鏃朵娇鐢級 */
  @Column(name = "source_application_id")
  private Long sourceApplicationId;

  /** 鐩爣璧勬簮ID */
  @Column(name = "target_resource_id")
  private Long targetResourceId;

  /** 妗ユ帴绫诲瀷(JDBC,KAFKA,MQTT,HTTP,IOTDB,INFLUXDB绛? */
  @Column(name = "bridge_type")
  @Enumerated(EnumType.STRING)
  private BridgeType bridgeType;

  /** 妯℃澘鍐呭锛圫QL銆丣SON绛夛級 */
  @Column(name = "template")
  private String template;

  /** Magic鑴氭湰鍐呭锛堢敤鎴疯嚜瀹氫箟澶勭悊閫昏緫锛?*/
  @Column(name = "magic_script")
  private String magicScript;

  /** 缁熶竴閰嶇疆JSON */
  @Column(name = "config")
  private String config;

  /** 鐘舵€侊細0绂佺敤锛?鍚敤 */
  @Column(name = "status")
  private Integer status;

  /** 鎻忚堪 */
  @Column(name = "description")
  private String description;

  /** 鍒涘缓鑰?*/
  @Column(name = "create_by")
  private String createBy;

  /** 鍒涘缓鏃堕棿 */
  @Column(name = "create_time")
  private LocalDateTime createTime;

  /** 鏇存柊鑰?*/
  @Column(name = "update_by")
  private String updateBy;

  /** 鏇存柊鏃堕棿 */
  @Column(name = "update_time")
  private LocalDateTime updateTime;

  /** 婧愯寖鍥存灇涓?*/
  public enum SourceScope {
    ALL_PRODUCTS, // 鎵€鏈変骇鍝?    SPECIFIC_PRODUCTS, // 鎸囧畾浜у搧
    APPLICATION // 搴旂敤绾у埆
  }

  /** 妗ユ帴绫诲瀷鏋氫妇 */
  public enum BridgeType {
    JDBC,
    KAFKA,
    IOTDB,
    INFLUXDB,
    MQTT,
    HTTP,
    REDIS,
    ELASTICSEARCH
  }
}

