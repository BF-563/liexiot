package cn.universal.databridge.plugin.mqtt;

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
import org.eclipse.paho.client.mqttv3.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component("mqtt")
@ConditionalOnProperty(
    prefix = "databridge.plugins.mqtt",
    name = "enabled",
    havingValue = "true",
    matchIfMissing = true)
@Slf4j
public class MqttDataBridgePlugin extends AbstractDataOutputPlugin {

  @Override
  public PluginInfo getPluginInfo() {
    return PluginInfo.builder()
        .name("MQTT鏁版嵁妗ユ帴鎻掍欢")
        .version("1.0.0")
        .description("鏀寔MQTT娑堟伅妗ユ帴")
        .author("gitee.com/LiexIoT")
        .pluginType("MQTT")
        .supportedResourceTypes(List.of("MQTT"))
        .dataDirection(PluginInfo.DataDirection.BIDIRECTIONAL)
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
  protected void processProcessedData(Object processedData, BaseUPRequest request, DataBridgeConfig config, ResourceConnection connection) {
    try (MqttClient client = createMqttClient(connection)) {
      client.connect(buildOptions(connection));
      
      String payload;
      if (processedData instanceof String) {
        payload = (String) processedData;
      } else {
        // 濡傛灉Magic鑴氭湰杩斿洖鐨勪笉鏄瓧绗︿覆锛屼娇鐢ㄦā鏉垮鐞?        Map<String, Object> variables = buildTemplateVariables(request, config);
        payload = processTemplate(config.getTemplate(), variables);
      }
      
      String topic = extractTopic(config);
      client.publish(topic, new MqttMessage(payload.getBytes()));
      client.disconnect();
      
    } catch (Exception e) {
      log.error("MQTT鏁版嵁澶勭悊澶辫触: {}", e.getMessage(), e);
      throw new RuntimeException(e);
    }
  }

  @Override
  protected void processTemplateResult(String templateResult, BaseUPRequest request, DataBridgeConfig config, ResourceConnection connection) {
    try (MqttClient client = createMqttClient(connection)) {
      client.connect(buildOptions(connection));
      
      String topic = extractTopic(config);
      client.publish(topic, new MqttMessage(templateResult.getBytes()));
      client.disconnect();
      
    } catch (Exception e) {
      log.error("MQTT妯℃澘澶勭悊澶辫触: {}", e.getMessage(), e);
      throw new RuntimeException(e);
    }
  }

  @Override
  public Boolean testConnection(ResourceConnection connection) {
    try {
      MqttClient client = createMqttClient(connection);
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
    return StrUtil.isNotBlank(extractTopic(config))
        && validateMagicScript(config.getMagicScript());
  }

  private MqttClient createMqttClient(ResourceConnection connection) throws Exception {
    String broker = String.format("tcp://%s:%d", connection.getHost(), connection.getPort());
    return new MqttClient(broker, MqttClient.generateClientId());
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

  private String extractTopic(DataBridgeConfig config) {
    // 浠庣粺涓€閰嶇疆涓彁鍙杢opic
    if (StrUtil.isBlank(config.getConfig())) {
      return "/iot/bridge"; // 榛樿topic
    }
    
    try {
      JSONObject configJson = JSONUtil.parseObj(config.getConfig());
      return configJson.getStr("topic", "/iot/bridge");
    } catch (Exception e) {
      log.warn("瑙ｆ瀽MQTT閰嶇疆澶辫触锛屼娇鐢ㄩ粯璁opic: {}", e.getMessage());
      return "/iot/bridge";
    }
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
