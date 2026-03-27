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

package cn.universal.databridge.util;

import cn.universal.databridge.entity.DataBridgeConfig;
import cn.universal.databridge.entity.ResourceConnection;
import cn.universal.databridge.exception.DataBridgeException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;

/**
 * 閰嶇疆楠岃瘉宸ュ叿绫? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@Slf4j
public class ConfigValidator {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    // 鍚嶇О姝ｅ垯琛ㄨ揪寮忥細瀛楁瘝銆佹暟瀛椼€佷笅鍒掔嚎銆佷腑鍒掔嚎锛岄暱搴?-100
    private static final Pattern NAME_PATTERN = Pattern.compile("^[\\u4e00-\\u9fa5a-zA-Z0-9_-]{1,100}$");

    // 浜у搧KEY姝ｅ垯琛ㄨ揪寮忥細瀛楁瘝銆佹暟瀛椼€佷笅鍒掔嚎锛岄暱搴?-50
    private static final Pattern PRODUCT_KEY_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{1,50}$");

    // 涓绘満鍦板潃姝ｅ垯琛ㄨ揪寮?    private static final Pattern HOST_PATTERN = Pattern.compile("^[a-zA-Z0-9.-]{1,255}$");

    // 鏁版嵁搴撳悕姝ｅ垯琛ㄨ揪寮忥細瀛楁瘝銆佹暟瀛椼€佷笅鍒掔嚎锛岄暱搴?-64
    private static final Pattern DATABASE_NAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{1,64}$");

    /**
     * 楠岃瘉妗ユ帴閰嶇疆
     */
    public static void validateDataBridgeConfig(DataBridgeConfig config) {
        if (config == null) {
            throw new DataBridgeException("CONFIG_NULL", "妗ユ帴閰嶇疆涓嶈兘涓虹┖");
        }

        // 楠岃瘉鍚嶇О
        validateName(config.getName(), "妗ユ帴閰嶇疆鍚嶇О");

        // 楠岃瘉婧愯寖鍥?        if (config.getSourceScope() == null) {
            throw new DataBridgeException("INVALID_SOURCE_SCOPE", "婧愯寖鍥翠笉鑳戒负绌?);
        }

        // 楠岃瘉鐩爣璧勬簮ID
        if (config.getTargetResourceId() == null || config.getTargetResourceId() <= 0) {
            throw new DataBridgeException("INVALID_TARGET_RESOURCE_ID", "鐩爣璧勬簮ID鏃犳晥");
        }

        // 楠岃瘉妗ユ帴绫诲瀷
        if (config.getBridgeType() == null) {
            throw new DataBridgeException("INVALID_BRIDGE_TYPE", "妗ユ帴绫诲瀷涓嶈兘涓虹┖");
        }

        // 楠岃瘉妯℃澘
        if (config.getTemplate() == null || config.getTemplate().trim().isEmpty()) {
            throw new DataBridgeException("INVALID_TEMPLATE", "妯℃澘鍐呭涓嶈兘涓虹┖");
        }

        // 楠岃瘉缁熶竴閰嶇疆JSON鏍煎紡
        if (config.getConfig() != null && !config.getConfig().trim().isEmpty()) {
            validateJsonFormat(config.getConfig(), "缁熶竴閰嶇疆");
        }

        // 楠岃瘉Magic鑴氭湰
        if (config.getMagicScript() != null && !config.getMagicScript().trim().isEmpty()) {
            // Magic鑴氭湰鍐呭楠岃瘉鍙互鍦ㄨ繖閲屾坊鍔?        }

        // 楠岃瘉鐘舵€?        if (config.getStatus() != null && config.getStatus() != 0 && config.getStatus() != 1) {
            throw new DataBridgeException("INVALID_STATUS", "鐘舵€佸€兼棤鏁堬紝鍙兘涓?鎴?");
        }

        // 楠岃瘉鎻忚堪闀垮害
        if (config.getDescription() != null && config.getDescription().length() > 500) {
            throw new DataBridgeException("INVALID_DESCRIPTION", "鎻忚堪闀垮害涓嶈兘瓒呰繃500涓瓧绗?);
        }
    }

    /**
     * 楠岃瘉璧勬簮杩炴帴
     */
    public static void validateResourceConnection(ResourceConnection connection) {
        if (connection == null) {
            throw new DataBridgeException("CONNECTION_NULL", "璧勬簮杩炴帴涓嶈兘涓虹┖");
        }

        // 楠岃瘉鍚嶇О
        validateName(connection.getName(), "璧勬簮杩炴帴鍚嶇О");

        // 楠岃瘉璧勬簮绫诲瀷
        if (connection.getType() == null) {
            throw new DataBridgeException("INVALID_RESOURCE_TYPE", "璧勬簮绫诲瀷涓嶈兘涓虹┖");
        }

        // 楠岃瘉鏁版嵁娴佸悜
        if (connection.getDataDirection() == null) {
            throw new DataBridgeException("INVALID_DATA_DIRECTION", "鏁版嵁娴佸悜涓嶈兘涓虹┖");
        }

        // 楠岃瘉鎵╁睍閰嶇疆JSON鏍煎紡锛堝寘鍚姩鎬侀厤缃級
        if (connection.getExtraConfig() != null && !connection.getExtraConfig().trim().isEmpty()) {
            validateJsonFormat(connection.getExtraConfig(), "鎵╁睍閰嶇疆");
        }

        // 楠岃瘉鐘舵€?        if (connection.getStatus() != null && connection.getStatus() != 0 && connection.getStatus() != 1) {
            throw new DataBridgeException("INVALID_STATUS", "鐘舵€佸€兼棤鏁堬紝鍙兘涓?鎴?");
        }

        // 楠岃瘉鎻忚堪闀垮害
        if (connection.getDescription() != null && connection.getDescription().length() > 500) {
            throw new DataBridgeException("INVALID_DESCRIPTION", "鎻忚堪闀垮害涓嶈兘瓒呰繃500涓瓧绗?);
        }

        // 楠岃瘉鏂瑰悜
        if (connection.getDirection() == null) {
            throw new DataBridgeException("INVALID_DIRECTION", "杩炴帴鏂瑰悜涓嶈兘涓虹┖");
        }
    }

    /**
     * 楠岃瘉鍚嶇О
     */
    private static void validateName(String name, String fieldName) {
        if (name == null || name.trim().isEmpty()) {
            throw new DataBridgeException("INVALID_NAME", fieldName + "涓嶈兘涓虹┖");
        }
        if (!NAME_PATTERN.matcher(name).matches()) {
            throw new DataBridgeException("INVALID_NAME_FORMAT", fieldName + "鏍煎紡鏃犳晥锛屽彧鑳藉寘鍚腑鏂囥€佸瓧姣嶃€佹暟瀛椼€佷笅鍒掔嚎銆佷腑鍒掔嚎锛岄暱搴?-100");
        }
    }

    /**
     * 楠岃瘉浜у搧KEY
     */
    private static void validateProductKey(String productKey) {
        if (productKey == null || productKey.trim().isEmpty()) {
            throw new DataBridgeException("INVALID_PRODUCT_KEY", "浜у搧KEY涓嶈兘涓虹┖");
        }
        if (!PRODUCT_KEY_PATTERN.matcher(productKey).matches()) {
            throw new DataBridgeException("INVALID_PRODUCT_KEY_FORMAT", "浜у搧KEY鏍煎紡鏃犳晥锛屽彧鑳藉寘鍚瓧姣嶃€佹暟瀛椼€佷笅鍒掔嚎锛岄暱搴?-50");
        }
    }

    /**
     * 楠岃瘉涓绘満鍦板潃
     */
    private static void validateHost(String host) {
        if (host == null || host.trim().isEmpty()) {
            throw new DataBridgeException("INVALID_HOST", "涓绘満鍦板潃涓嶈兘涓虹┖");
        }
        if (!HOST_PATTERN.matcher(host).matches()) {
            throw new DataBridgeException("INVALID_HOST_FORMAT", "涓绘満鍦板潃鏍煎紡鏃犳晥");
        }
    }

    /**
     * 楠岃瘉鏁版嵁搴撳悕
     */
    private static void validateDatabaseName(String databaseName) {
        if (databaseName == null || databaseName.trim().isEmpty()) {
            throw new DataBridgeException("INVALID_DATABASE_NAME", "鏁版嵁搴撳悕涓嶈兘涓虹┖");
        }
        if (!DATABASE_NAME_PATTERN.matcher(databaseName).matches()) {
            throw new DataBridgeException("INVALID_DATABASE_NAME_FORMAT", "鏁版嵁搴撳悕鏍煎紡鏃犳晥锛屽彧鑳藉寘鍚瓧姣嶃€佹暟瀛椼€佷笅鍒掔嚎锛岄暱搴?-64");
        }
    }

    /**
     * 楠岃瘉JSON鏍煎紡
     */
    private static void validateJsonFormat(String json, String fieldName) {
        try {
            objectMapper.readTree(json);
        } catch (JsonProcessingException e) {
            throw new DataBridgeException("INVALID_JSON_FORMAT", fieldName + "JSON鏍煎紡鏃犳晥: " + e.getMessage());
        }
    }
}

