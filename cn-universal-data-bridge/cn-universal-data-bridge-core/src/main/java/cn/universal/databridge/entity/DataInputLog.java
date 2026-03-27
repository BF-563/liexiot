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
 * 鏁版嵁杈撳叆鏃ュ織瀹炰綋
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "iot_data_input_log")
public class DataInputLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 閰嶇疆ID */
    @Column(name = "config_id")
    private Long configId;

    /** 閰嶇疆鍚嶇О */
    @Column(name = "config_name")
    private String configName;

    /** 婧愮郴缁?*/
    @Column(name = "source_system")
    private String sourceSystem;

    /** 娑堟伅鏁伴噺 */
    @Column(name = "message_count")
    private Integer messageCount;

    /** 鎴愬姛鏁伴噺 */
    @Column(name = "success_count")
    private Integer successCount;

    /** 澶辫触鏁伴噺 */
    @Column(name = "failed_count")
    private Integer failedCount;

    /** 閿欒淇℃伅 */
    @Column(name = "error_message")
    private String errorMessage;

    /** 鎵ц鏃堕棿(姣) */
    @Column(name = "execution_time")
    private Long executionTime;

    /** 鐘舵€?*/
    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private Status status;

    /** 鍒涘缓鏃堕棿 */
    @Column(name = "create_time")
    private LocalDateTime createTime;

    /** 鍒涘缓鑰?*/
    @Column(name = "create_by")
    private String createBy;

    /**
     * 鐘舵€佹灇涓?     */
    public enum Status {
        SUCCESS,    // 鎴愬姛
        FAILED,     // 澶辫触
        RUNNING     // 杩愯涓?    }
}

