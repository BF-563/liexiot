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
 * 璧勬簮杩炴帴閰嶇疆瀹炰綋
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "iot_resource_connection")
public class ResourceConnection implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 璧勬簮鍚嶇О */
    @Column(name = "name")
    private String name;

    /** 璧勬簮绫诲瀷 */
    @Column(name = "type")
    @Enumerated(EnumType.STRING)
    private ResourceType type;

    /** 鎻掍欢绫诲瀷 */
    @Column(name = "plugin_type")
    private String pluginType;

    /** 涓绘満鍦板潃 */
    @Column(name = "host")
    private String host;

    /** 绔彛鍙?*/
    @Column(name = "port")
    private Integer port;

    /** 鐢ㄦ埛鍚?*/
    @Column(name = "username")
    private String username;

    /** 瀵嗙爜 */
    @Column(name = "password")
    private String password;

    /** 鏁版嵁搴撳悕 */
    @Column(name = "database_name")
    private String databaseName;

    /** 鎵╁睍閰嶇疆JSON */
    @Column(name = "extra_config")
    private String extraConfig;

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

    /** 鏂瑰悜锛欼N-杈撳叆锛孫UT-杈撳嚭锛孊OTH-鍙屽悜 */
    @Column(name = "direction")
    @Enumerated(EnumType.STRING)
    private Direction direction;

    /** 鏁版嵁娴佸悜锛欼NPUT-杈撳叆锛孫UTPUT-杈撳嚭锛孊IDIRECTIONAL-鍙屽悜 */
    @Column(name = "data_direction")
    @Enumerated(EnumType.STRING)
    private DataDirection dataDirection;

    /** 鍔ㄦ€侀厤缃甁SON - 浣跨敤鐜版湁鐨別xtra_config瀛楁瀛樺偍 */
    @Transient
    private String dynamicConfig;

    /**
     * 璧勬簮绫诲瀷鏋氫妇
     */
    public enum ResourceType {
        MYSQL, POSTGRESQL, H2, ORACLE, SQLSERVER, KAFKA, IOTDB, INFLUXDB, MQTT, HTTP, REDIS, ELASTICSEARCH, ALIYUN_IOT, TENCENT_IOT, HUAWEI_IOT
    }

    /**
     * 鏂瑰悜鏋氫妇
     */
    public enum Direction {
        IN,     // 杈撳叆
        OUT,    // 杈撳嚭
        BOTH    // 鍙屽悜
    }

    /**
     * 鏁版嵁娴佸悜鏋氫妇
     */
    public enum DataDirection {
        INPUT,          // 鏁版嵁杈撳叆
        OUTPUT,         // 鏁版嵁杈撳嚭
        BIDIRECTIONAL   // 鍙屽悜娴佽浆
    }
}

