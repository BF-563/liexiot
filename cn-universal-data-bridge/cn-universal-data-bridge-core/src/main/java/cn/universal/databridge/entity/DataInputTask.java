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
 * 鏁版嵁杈撳叆浠诲姟瀹炰綋
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "iot_data_input_task")
public class DataInputTask implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 閰嶇疆ID */
    @Column(name = "config_id")
    private Long configId;

    /** 浠诲姟鍚嶇О */
    @Column(name = "task_name")
    private String taskName;

    /** 浠诲姟绫诲瀷 */
    @Column(name = "task_type")
    @Enumerated(EnumType.STRING)
    private TaskType taskType;

    /** Cron琛ㄨ揪寮?*/
    @Column(name = "cron_expression")
    private String cronExpression;

    /** 鏈€鍚庢墽琛屾椂闂?*/
    @Column(name = "last_execution_time")
    private LocalDateTime lastExecutionTime;

    /** 涓嬫鎵ц鏃堕棿 */
    @Column(name = "next_execution_time")
    private LocalDateTime nextExecutionTime;

    /** 鐘舵€?*/
    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private Status status;

    /** 閿欒淇℃伅 */
    @Column(name = "error_message")
    private String errorMessage;

    /** 鍒涘缓鏃堕棿 */
    @Column(name = "create_time")
    private LocalDateTime createTime;

    /** 鏇存柊鏃堕棿 */
    @Column(name = "update_time")
    private LocalDateTime updateTime;

    /** 鍒涘缓鑰?*/
    @Column(name = "create_by")
    private String createBy;

    /** 鏇存柊鑰?*/
    @Column(name = "update_by")
    private String updateBy;

    /**
     * 浠诲姟绫诲瀷鏋氫妇
     */
    public enum TaskType {
        SCHEDULED,  // 瀹氭椂浠诲姟
        REALTIME    // 瀹炴椂浠诲姟
    }

    /**
     * 鐘舵€佹灇涓?     */
    public enum Status {
        RUNNING,    // 杩愯涓?        STOPPED,    // 宸插仠姝?        ERROR       // 閿欒鐘舵€?    }
}

