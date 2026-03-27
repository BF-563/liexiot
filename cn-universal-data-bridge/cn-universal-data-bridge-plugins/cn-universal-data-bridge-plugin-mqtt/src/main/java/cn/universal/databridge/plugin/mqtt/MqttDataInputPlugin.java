package cn.universal.databridge.plugin.mqtt;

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
import org.eclipse.paho.client.mqttv3.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * MQTT鏁版嵁杈撳叆鎻掍欢
 * 鏀寔浠嶮QTT璁㈤槄鏁版嵁
 */
@Component("mqttInput")
@ConditionalOnProperty(prefix = "databridge.plugins.mqtt-input", name = "enabled", havingValue = "true", matchIfMissing = true)
@Slf4j
public class MqttDataInputPlugin extends AbstractDataInputPlugin {

    // TODO: 瀛樺偍姝ｅ湪杩愯鐨凪QTT瀹㈡埛绔紝鐢ㄤ簬绠＄悊杩炴帴鐢熷懡鍛ㄦ湡
    // private final Map<Long, MqttClient> runningClients = new ConcurrentHashMap<>();

  @Override
  public PluginInfo getPluginInfo() {
    return PluginInfo.builder()
        .name("MQTT鏁版嵁杈撳叆鎻掍欢")
        .version("1.0.0")
        .description("鏀寔浠嶮QTT璁㈤槄鏁版嵁锛屽疄鐜版暟鎹緭鍏ュ姛鑳?)
        .author("gitee.com/LiexIoT")
        .pluginType("MQTT_INPUT")
        .supportedResourceTypes(List.of("MQTT"))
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
        try {
            String broker = String.format("tcp://%s:%d", connection.getHost(), connection.getPort());
            MqttClient client = new MqttClient(broker, MqttClient.generateClientId());
            MqttConnectOptions options = buildOptions(connection);
            client.connect(options);
            client.disconnect();
            client.close();
            return true;
        } catch (Exception e) {
            log.error("MQTT杩炴帴娴嬭瘯澶辫触: {}", e.getMessage(), e);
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
            log.error("楠岃瘉MQTT杈撳叆閰嶇疆澶辫触: {}", e.getMessage(), e);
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

    private MqttConnectOptions buildOptions(ResourceConnection connection) {
        MqttConnectOptions options = new MqttConnectOptions();
        options.setCleanSession(true);
        options.setConnectionTimeout(30);
        options.setKeepAliveInterval(60);
        
        if (StrUtil.isNotBlank(connection.getUsername())) {
            options.setUserName(connection.getUsername());
        }
        if (StrUtil.isNotBlank(connection.getPassword())) {
            options.setPassword(connection.getPassword().toCharArray());
        }
        
        return options;
    }

    // TODO: 鎻愬彇topic鐨勬柟娉曪紝鐢ㄤ簬MQTT璁㈤槄
    // private String extractTopic(DataBridgeConfig config) {
    //     try {
    //         JSONObject configJson = JSONUtil.parseObj(config.getConfig());
    //         return configJson.getStr("topic", "/iot/input");
    //     } catch (Exception e) {
    //         log.warn("瑙ｆ瀽MQTT杈撳叆閰嶇疆澶辫触锛屼娇鐢ㄩ粯璁opic: {}", e.getMessage());
    //         return "/iot/input";
    //     }
    // }
}
