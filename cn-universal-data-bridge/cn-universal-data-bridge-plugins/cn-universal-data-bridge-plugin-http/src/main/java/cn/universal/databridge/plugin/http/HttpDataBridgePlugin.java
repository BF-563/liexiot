package cn.universal.databridge.plugin.http;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.databridge.entity.DataBridgeConfig;
import cn.universal.databridge.entity.PluginInfo;
import cn.universal.databridge.entity.ResourceConnection;
import cn.universal.databridge.plugin.AbstractDataOutputPlugin;
import cn.universal.databridge.plugin.SourceScope;
import cn.universal.persistence.base.BaseUPRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component("http")
@ConditionalOnProperty(prefix = "databridge.plugins.http", name = "enabled", havingValue = "true", matchIfMissing = true)
@Slf4j
public class HttpDataBridgePlugin extends AbstractDataOutputPlugin {

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public PluginInfo getPluginInfo() {
        return PluginInfo.builder()
                .name("HTTP鏁版嵁妗ユ帴鎻掍欢")
                .version("1.0.0")
                .description("鏀寔HTTP涓婃姤")
                .author("gitee.com/LiexIoT")
                .pluginType("HTTP")
                .supportedResourceTypes(List.of("HTTP"))
                .dataDirection(PluginInfo.DataDirection.BIDIRECTIONAL)
                .category("缃戠粶")
                .icon("api")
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
    protected void processProcessedData(Object processedData, BaseUPRequest request, DataBridgeConfig config, ResourceConnection connection) {
        try {
            String url = buildUrl(connection);
            HttpHeaders headers = buildHeaders(config);
            
            String payload;
            if (processedData instanceof String) {
                payload = (String) processedData;
            } else {
                // 濡傛灉Magic鑴氭湰杩斿洖鐨勪笉鏄瓧绗︿覆锛屼娇鐢ㄦā鏉垮鐞?                Map<String, Object> variables = buildTemplateVariables(request, config);
                payload = processTemplate(config.getTemplate(), variables);
            }
            
            HttpEntity<String> entity = new HttpEntity<>(payload, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                log.debug("HTTP璇锋眰鎴愬姛: status={}, body={}", response.getStatusCode(), response.getBody());
            } else {
                log.warn("HTTP璇锋眰澶辫触: status={}, body={}", response.getStatusCode(), response.getBody());
            }
            
        } catch (Exception e) {
            log.error("HTTP鏁版嵁澶勭悊澶辫触: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    protected void processTemplateResult(String templateResult, BaseUPRequest request, DataBridgeConfig config, ResourceConnection connection) {
        try {
            String url = buildUrl(connection);
            HttpHeaders headers = buildHeaders(config);
            
            HttpEntity<String> entity = new HttpEntity<>(templateResult, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                log.debug("HTTP璇锋眰鎴愬姛: status={}, body={}", response.getStatusCode(), response.getBody());
            } else {
                log.warn("HTTP璇锋眰澶辫触: status={}, body={}", response.getStatusCode(), response.getBody());
            }
            
        } catch (Exception e) {
            log.error("HTTP妯℃澘澶勭悊澶辫触: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Boolean testConnection(ResourceConnection connection) {
        try {
            String url = buildUrl(connection);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<String> entity = new HttpEntity<>("{}", headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            log.error("HTTP杩炴帴娴嬭瘯澶辫触: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public Boolean validateConfig(DataBridgeConfig config) {
        return validateMagicScript(config.getMagicScript());
    }

    private String buildUrl(ResourceConnection connection) {
        // 榛樿浣跨敤http鍗忚锛屽彲浠ラ€氳繃extraConfig閰嶇疆SSL
        String protocol = "http";
        if (StrUtil.isNotBlank(connection.getExtraConfig())) {
            try {
                JSONObject extraConfig = JSONUtil.parseObj(connection.getExtraConfig());
                if (extraConfig.getBool("ssl", false)) {
                    protocol = "https";
                }
            } catch (Exception e) {
                log.warn("瑙ｆ瀽SSL閰嶇疆澶辫触: {}", e.getMessage());
            }
        }
        
        String path = "/";
        if (StrUtil.isNotBlank(connection.getExtraConfig())) {
            try {
                JSONObject extraConfig = JSONUtil.parseObj(connection.getExtraConfig());
                path = extraConfig.getStr("path", "/");
            } catch (Exception e) {
                log.warn("瑙ｆ瀽璺緞閰嶇疆澶辫触: {}", e.getMessage());
            }
        }
        
        return String.format("%s://%s:%d%s", protocol, connection.getHost(), connection.getPort(), path);
    }

    private HttpHeaders buildHeaders(DataBridgeConfig config) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        // 浠庣粺涓€閰嶇疆涓彁鍙杊eaders
        if (StrUtil.isNotBlank(config.getConfig())) {
            try {
                JSONObject configJson = JSONUtil.parseObj(config.getConfig());
                if (configJson.containsKey("headers")) {
                    JSONObject headersJson = configJson.getJSONObject("headers");
                    for (String key : headersJson.keySet()) {
                        headers.set(key, headersJson.getStr(key));
                    }
                }
            } catch (Exception e) {
                log.warn("瑙ｆ瀽HTTP閰嶇疆澶辫触: {}", e.getMessage());
            }
        }
        
        return headers;
    }

    private Map<String, Object> buildTemplateVariables(BaseUPRequest request, DataBridgeConfig config) {
        Map<String, Object> variables = new HashMap<>();
        
        // 璁惧淇℃伅
        if (request.getIoTDeviceDTO() != null) {
            variables.put("deviceKey", request.getIoTDeviceDTO().getDeviceId());
            variables.put("productKey", request.getIoTDeviceDTO().getProductKey());
        }
        
        // 娑堟伅淇℃伅
        variables.put("messageType", request.getMessageType().name());
        variables.put("timestamp", System.currentTimeMillis());
        variables.put("properties", request.getProperties());
        
        // 閰嶇疆淇℃伅
        if (StrUtil.isNotBlank(config.getConfig())) {
            try {
                variables.put("configJson", JSONUtil.parseObj(config.getConfig()));
            } catch (Exception e) {
                log.warn("瑙ｆ瀽閰嶇疆JSON澶辫触: {}", e.getMessage());
            }
        }
        
        return variables;
    }
}
