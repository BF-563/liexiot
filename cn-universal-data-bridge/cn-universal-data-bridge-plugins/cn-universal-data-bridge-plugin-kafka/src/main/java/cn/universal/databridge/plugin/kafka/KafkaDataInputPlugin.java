package cn.universal.databridge.plugin.kafka;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant.MessageType;
import cn.universal.databridge.entity.DataBridgeConfig;
import cn.universal.databridge.entity.PluginInfo;
import cn.universal.databridge.entity.ResourceConnection;
import cn.universal.databridge.plugin.AbstractDataInputPlugin;
import cn.universal.databridge.plugin.SourceScope;
import cn.universal.persistence.base.BaseUPRequest;
import cn.universal.persistence.dto.IoTDeviceDTO;
import java.util.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Kafka鏁版嵁杈撳叆鎻掍欢
 * 鏀寔浠嶬afka娑堣垂鏁版嵁
 */
@Component("kafkaInput")
@ConditionalOnProperty(prefix = "databridge.plugins.kafka-input", name = "enabled", havingValue = "true", matchIfMissing = true)
@Slf4j
public class KafkaDataInputPlugin extends AbstractDataInputPlugin {

    @Override
    public PluginInfo getPluginInfo() {
        return PluginInfo.builder()
                .name("Kafka鏁版嵁杈撳叆鎻掍欢")
                .version("1.0.0")
                .description("鏀寔浠嶬afka娑堣垂鏁版嵁锛屽疄鐜版暟鎹緭鍏ュ姛鑳?)
                .author("gitee.com/LiexIoT")
                .pluginType("KAFKA_INPUT")
                .supportedResourceTypes(List.of("KAFKA"))
                .dataDirection(PluginInfo.DataDirection.INPUT)
                .category("娑堟伅闃熷垪")
                .icon("message")
                .build();
    }

    @Override
    public List<SourceScope> getSupportedSourceScopes() {
        return List.of(
            SourceScope.ALL_PRODUCTS,
            SourceScope.SPECIFIC_PRODUCTS,
            SourceScope.APPLICATION
        );
    }

    @Override
    protected void sendToIoTPlatform(Object processedData, DataBridgeConfig config) {
        // TODO: 瀹炵幇鎺ㄩ€佸埌IoT骞冲彴鐨勯€昏緫
        // 杩欓噷鍙互閫氳繃娑堟伅闃熷垪銆丠TTP API绛夋柟寮忓皢鏁版嵁鎺ㄩ€佸埌IoT骞冲彴
        log.debug("鎺ㄩ€佹暟鎹埌IoT骞冲彴: 閰嶇疆ID={}", config.getId());
    }

    @Override
    protected void processExternalDataWithDefaultLogic(Object externalData, DataBridgeConfig config, ResourceConnection connection) {
        try {
            // 澶勭悊澶栭儴鏁版嵁锛岃浆鎹负IoT骞冲彴鏍煎紡
            BaseUPRequest request = transformToIoTData(externalData, config);
            if (request != null) {
                sendToIoTPlatform(request, config);
            }
        } catch (Exception e) {
            log.error("澶勭悊澶栭儴鏁版嵁澶辫触: {}", e.getMessage(), e);
        }
    }

    @Override
    public Boolean testConnection(ResourceConnection connection) {
        try (AdminClient adminClient = createAdminClient(connection)) {
            // 灏濊瘯鍒楀嚭topics鏉ユ祴璇曡繛鎺?            adminClient.listTopics().names().get();
            return true;
        } catch (Exception e) {
            log.error("Kafka杩炴帴娴嬭瘯澶辫触: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public Boolean validateConfig(DataBridgeConfig config) {
        // 楠岃瘉缁熶竴閰嶇疆
        if (StrUtil.isBlank(config.getConfig())) {
            return false;
        }
        
        try {
            JSONObject configJson = JSONUtil.parseObj(config.getConfig());
            // 楠岃瘉蹇呰鐨勯厤缃」
            return configJson.containsKey("topic") && 
                   StrUtil.isNotBlank(configJson.getStr("topic"));
        } catch (Exception e) {
            log.error("楠岃瘉Kafka杈撳叆閰嶇疆澶辫触: {}", e.getMessage(), e);
            return false;
        }
    }

    private BaseUPRequest transformToIoTData(Object externalData, DataBridgeConfig config) {
        try {
            if (externalData instanceof String) {
                String payload = (String) externalData;
                JSONObject data = JSONUtil.parseObj(payload);
                
                // 鏋勫缓BaseUPRequest
                BaseUPRequest request = new BaseUPRequest();
                request.setMessageType(MessageType.PROPERTIES);
                request.setProperties(new HashMap<>());
                
                // 璁剧疆璁惧淇℃伅
                IoTDeviceDTO deviceDTO = new IoTDeviceDTO();
                deviceDTO.setDeviceId(data.getStr("deviceId", "unknown"));
                deviceDTO.setProductKey(data.getStr("productKey", "unknown"));
                request.setIoTDeviceDTO(deviceDTO);
                
                // 璁剧疆灞炴€?                if (data.containsKey("properties")) {
                    Object properties = data.get("properties");
                    if (properties instanceof Map) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> props = (Map<String, Object>) properties;
                        request.setProperties(props);
                    }
                }
                
                return request;
            }
        } catch (Exception e) {
            log.error("杞崲澶栭儴鏁版嵁涓篒oT鏍煎紡澶辫触: {}", e.getMessage(), e);
        }
        return null;
    }

    private AdminClient createAdminClient(ResourceConnection connection) {
        Properties props = new Properties();
        props.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, 
            String.format("%s:%d", connection.getHost(), connection.getPort()));
        props.put(AdminClientConfig.REQUEST_TIMEOUT_MS_CONFIG, 5000);
        
        if (StrUtil.isNotBlank(connection.getUsername())) {
            props.put("security.protocol", "SASL_PLAINTEXT");
            props.put("sasl.mechanism", "PLAIN");
            props.put("sasl.jaas.config", 
                String.format("org.apache.kafka.common.security.plain.PlainLoginModule required username=\"%s\" password=\"%s\";",
                    connection.getUsername(), connection.getPassword()));
        }
        
        return AdminClient.create(props);
    }

    // TODO: Kafka娑堣垂鑰呭垱寤烘柟娉曪紝鐢ㄤ簬鏁版嵁杈撳叆
    // private KafkaConsumer<String, String> createKafkaConsumer(ResourceConnection connection, String topic) {
    //     Properties props = new Properties();
    //     props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, 
    //         String.format("%s:%d", connection.getHost(), connection.getPort()));
    //     props.put(ConsumerConfig.GROUP_ID_CONFIG, "databridge-input-group");
    //     props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
    //     props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
    //     props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "latest");
    //     props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, true);
    //     props.put(ConsumerConfig.AUTO_COMMIT_INTERVAL_MS_CONFIG, 1000);
    //     
    //     if (StrUtil.isNotBlank(connection.getUsername())) {
    //         props.put("security.protocol", "SASL_PLAINTEXT");
    //         props.put("sasl.mechanism", "PLAIN");
    //         props.put("sasl.jaas.config", 
    //             String.format("org.apache.kafka.common.security.plain.PlainLoginModule required username=\"%s\" password=\"%s\";",
    //                 connection.getUsername(), connection.getPassword()));
    //     }
    //     
    //     KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props);
    //     consumer.subscribe(Collections.singletonList(topic));
    //     return consumer;
    // }

    // TODO: 鎻愬彇topic鐨勬柟娉曪紝鐢ㄤ簬Kafka璁㈤槄
    // private String extractTopic(DataBridgeConfig config) {
    //     try {
    //         JSONObject configJson = JSONUtil.parseObj(config.getConfig());
    //         return configJson.getStr("topic", "iot-input-data");
    //     } catch (Exception e) {
    //         log.warn("瑙ｆ瀽Kafka杈撳叆閰嶇疆澶辫触锛屼娇鐢ㄩ粯璁opic: {}", e.getMessage());
    //         return "iot-input-data";
    //     }
    // }
}
