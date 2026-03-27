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

package cn.universal.databridge.manager;

import cn.hutool.core.collection.CollectionUtil;
import cn.universal.databridge.entity.DataBridgeConfig;
import cn.universal.databridge.entity.DataInputLog;
import cn.universal.databridge.entity.ResourceConnection;
import cn.universal.databridge.logger.DataBridgeLogger;
import cn.universal.databridge.plugin.DataInputPlugin;
import cn.universal.databridge.service.DataBridgeConfigService;
import cn.universal.databridge.service.DataInputLogService;
import cn.universal.databridge.service.ResourceConnectionService;
import cn.universal.persistence.base.BaseUPRequest;
import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 鏁版嵁杈撳叆绠＄悊鍣? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@Component
@Slf4j
public class DataInputManager {

    @Autowired(required = false)
    private Map<String, DataInputPlugin> inputPlugins;

    @Resource
    private ResourceConnectionService resourceConnectionService;

    @Resource
    private DataBridgeConfigService dataBridgeConfigService;

    @Resource
    private DataInputLogService dataInputLogService;

    @Resource
    private DataBridgeLogger dataBridgeLogger;

    // 瀛樺偍姝ｅ湪杩愯鐨勮緭鍏ヤ换鍔?    private final Map<Long, Boolean> runningTasks = new ConcurrentHashMap<>();

    /**
     * 鍚姩鏁版嵁杈撳叆浠诲姟
     */
    public void startInputTask(Long configId) {
        try {
            DataBridgeConfig config = dataBridgeConfigService.getById(configId);
            if (config == null) {
                throw new RuntimeException("閰嶇疆涓嶅瓨鍦?);
            }
            // TODO: 闇€瑕佸疄鐜版柊鐨勮緭鍏ラ厤缃垽鏂€昏緫锛屽洜涓篋irection鏋氫妇宸茶绉婚櫎

            ResourceConnection connection = resourceConnectionService.getById(config.getTargetResourceId());
            if (connection == null || connection.getStatus() != 1) {
                throw new RuntimeException("璧勬簮杩炴帴涓嶅瓨鍦ㄦ垨宸茬鐢?);
            }

            DataInputPlugin plugin = inputPlugins.get(config.getBridgeType().name().toUpperCase());
            if (plugin == null) {
                throw new RuntimeException("鏈壘鍒板搴旂殑杈撳叆鎻掍欢: " + config.getBridgeType());
            }

            // 鏍囪浠诲姟涓鸿繍琛岀姸鎬?            runningTasks.put(configId, true);

            // 鍒涘缓鏁版嵁娑堣垂鑰呭洖璋?            Consumer<List<BaseUPRequest>> dataConsumer = data -> processInputData(data, config);

            // 鍚姩鏁版嵁杈撳叆
            // TODO: 闇€瑕侀噸鏂拌璁¤緭鍏ユ彃浠剁殑鍚姩鏈哄埗锛屽洜涓虹浉鍏虫柟娉曞凡琚Щ闄?            log.info("鏁版嵁杈撳叆浠诲姟鍚姩閫昏緫闇€瑕侀噸鏂板疄鐜帮紝閰嶇疆ID: {}", configId);

        } catch (Exception e) {
            runningTasks.remove(configId);
            log.error("鍚姩鏁版嵁杈撳叆浠诲姟澶辫触锛岄厤缃甀D: {}, 閿欒: {}", configId, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 鍋滄鏁版嵁杈撳叆浠诲姟
     */
    public void stopInputTask(Long configId) {
        try {
            DataBridgeConfig config = dataBridgeConfigService.getById(configId);
            if (config == null) {
                return;
            }

            ResourceConnection connection = resourceConnectionService.getById(config.getTargetResourceId());
            if (connection == null) {
                return;
            }

            DataInputPlugin plugin = inputPlugins.get(config.getBridgeType().name().toUpperCase());
            if (plugin != null) {
                // TODO: 闇€瑕侀噸鏂拌璁¤緭鍏ユ彃浠剁殑鍋滄鏈哄埗锛屽洜涓簊topDataInput鏂规硶宸茶绉婚櫎
                log.info("鍋滄鏁版嵁杈撳叆鎻掍欢閫昏緫闇€瑕侀噸鏂板疄鐜?);
            }

            // 绉婚櫎杩愯鏍囪
            runningTasks.remove(configId);

            log.info("鍋滄鏁版嵁杈撳叆浠诲姟鎴愬姛锛岄厤缃甀D: {}", configId);

        } catch (Exception e) {
            log.error("鍋滄鏁版嵁杈撳叆浠诲姟澶辫触锛岄厤缃甀D: {}, 閿欒: {}", configId, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 妫€鏌ヤ换鍔℃槸鍚︽鍦ㄨ繍琛?     */
    public Boolean isTaskRunning(Long configId) {
        return runningTasks.getOrDefault(configId, false);
    }

    /**
     * 鍚姩瀹氭椂鎷夊彇浠诲姟
     */
    @Async("taskExecutor")
    public void startScheduledPullTask(DataBridgeConfig config, ResourceConnection connection, DataInputPlugin plugin) {
        Long configId = config.getId();
        
        while (runningTasks.getOrDefault(configId, false)) {
            try {
                // 鎷夊彇鏁版嵁
                // TODO: 闇€瑕侀噸鏂拌璁℃暟鎹媺鍙栨満鍒讹紝鍥犱负pullInputData鏂规硶宸茶绉婚櫎
                List<BaseUPRequest> data = null; // plugin.pullInputData(config, connection);
                
                if (CollectionUtil.isNotEmpty(data)) {
                    processInputData(data, config);
                }

                // 绛夊緟涓嬫鎷夊彇锛堝彲浠ヤ粠閰嶇疆涓鍙栭棿闅旀椂闂达級
                Thread.sleep(getScheduleInterval(config));

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                log.error("瀹氭椂鎷夊彇鏁版嵁澶辫触锛岄厤缃甀D: {}, 閿欒: {}", configId, e.getMessage(), e);
                
                // 璁板綍閿欒鏃ュ織
                logInputExecution(config, 0, 0, 0, e.getMessage(), 0);
                
                // 绛夊緟涓€娈垫椂闂村悗閲嶈瘯
                try {
                    Thread.sleep(30000); // 30绉掑悗閲嶈瘯
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    /**
     * 澶勭悊杈撳叆鏁版嵁
     */
    private void processInputData(List<BaseUPRequest> data, DataBridgeConfig config) {
        if (CollectionUtil.isEmpty(data)) {
            return;
        }

        long startTime = System.currentTimeMillis();
        int successCount = 0;
        int failedCount = 0;
        String errorMessage = null;

        try {
            // TODO: 杩欓噷闇€瑕佸皢鏁版嵁鎺ㄩ€佸埌IoT骞冲彴
            // 鍙互閫氳繃娑堟伅闃熷垪鎴栫洿鎺ヨ皟鐢↖oT骞冲彴鐨凙PI
            for (BaseUPRequest request : data) {
                try {
                    // 鎺ㄩ€佸埌IoT骞冲彴鐨勯€昏緫
                    pushToIoTPlatform(request, config);
                    successCount++;
                } catch (Exception e) {
                    failedCount++;
                    log.error("鎺ㄩ€佹暟鎹埌IoT骞冲彴澶辫触: {}", e.getMessage(), e);
                }
            }

            log.debug("澶勭悊杈撳叆鏁版嵁瀹屾垚锛岄厤缃? {}, 鎬绘暟: {}, 鎴愬姛: {}, 澶辫触: {}",
                config.getName(), data.size(), successCount, failedCount);

        } catch (Exception e) {
            failedCount = data.size();
            errorMessage = e.getMessage();
            log.error("澶勭悊杈撳叆鏁版嵁寮傚父锛岄厤缃? {}, 閿欒: {}", config.getName(), e.getMessage(), e);
        } finally {
            long executionTime = System.currentTimeMillis() - startTime;
            logInputExecution(config, data.size(), successCount, failedCount, errorMessage, executionTime);
        }
    }

    /**
     * 鎺ㄩ€佹暟鎹埌IoT骞冲彴
     */
    private void pushToIoTPlatform(BaseUPRequest request, DataBridgeConfig config) {
        // TODO: 瀹炵幇鎺ㄩ€佸埌IoT骞冲彴鐨勯€昏緫
        // 杩欓噷鍙互閫氳繃娑堟伅闃熷垪銆丠TTP API绛夋柟寮忓皢鏁版嵁鎺ㄩ€佸埌IoT骞冲彴
        log.debug("鎺ㄩ€佹暟鎹埌IoT骞冲彴: 璁惧={}, 浜у搧={}", 
            request.getIoTDeviceDTO() != null ? request.getIoTDeviceDTO().getDeviceId() : "unknown",
            config.getTargetResourceId());
    }

    /**
     * 璁板綍杈撳叆鎵ц鏃ュ織
     */
    private void logInputExecution(DataBridgeConfig config, int messageCount, int successCount, 
                                 int failedCount, String errorMessage, long executionTime) {
        try {
            DataInputLog log = DataInputLog.builder()
                .configId(config.getId())
                .configName(config.getName())
                .sourceSystem(config.getBridgeType().name())
                .messageCount(messageCount)
                .successCount(successCount)
                .failedCount(failedCount)
                .errorMessage(errorMessage)
                .executionTime(executionTime)
                .status(failedCount > 0 ? DataInputLog.Status.FAILED : DataInputLog.Status.SUCCESS)
                .createTime(LocalDateTime.now())
                .createBy(config.getCreateBy())
                .build();

            dataInputLogService.save(log);
        } catch (Exception e) {
            log.error("璁板綍杈撳叆鎵ц鏃ュ織澶辫触: {}", e.getMessage(), e);
        }
    }

    /**
     * 鑾峰彇璋冨害闂撮殧鏃堕棿锛堟绉掞級
     */
    private long getScheduleInterval(DataBridgeConfig config) {
        // 浠庨厤缃腑璇诲彇闂撮殧鏃堕棿锛岄粯璁?0绉?        // TODO: 鍙互浠?inputConfig 涓В鏋愰棿闅旀椂闂?        return 60000; // 60绉?    }
}

