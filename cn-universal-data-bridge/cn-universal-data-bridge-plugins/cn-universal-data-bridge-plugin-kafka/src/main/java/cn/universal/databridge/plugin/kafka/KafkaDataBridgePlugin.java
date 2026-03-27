package cn.universal.databridge.plugin.kafka;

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
import java.util.Properties;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Kafka鏁版嵁妗ユ帴鎻掍欢
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@Component("kafka")
@ConditionalOnProperty(
    prefix = "databridge.plugins.kafka",
    name = "enabled",
    havingValue = "true",
    matchIfMissing = true)
@Slf4j
public class KafkaDataBridgePlugin extends AbstractDataOutputPlugin {

  @Override
  public PluginInfo getPluginInfo() {
    return PluginInfo.builder()
        .name("Kafka鏁版嵁妗ユ帴鎻掍欢")
        .version("1.0.0")
        .description("鏀寔Kafka娑堟伅妗ユ帴")
        .author("gitee.com/LiexIoT")
        .pluginType("KAFKA")
        .supportedResourceTypes(List.of("KAFKA"))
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
    try (KafkaProducer<String, String> producer = createKafkaProducer(connection)) {
      String topic = extractTopic(config);
      
      String payload;
      if (processedData instanceof String) {
        payload = (String) processedData;
      } else {
        // 濡傛灉Magic鑴氭湰杩斿洖鐨勪笉鏄瓧绗︿覆锛屼娇鐢ㄦā鏉垮鐞?        Map<String, Object> variables = buildTemplateVariables(request, config);
        payload = processTemplate(config.getTemplate(), variables);
      }
      
      ProducerRecord<String, String> record = new ProducerRecord<>(topic, payload);
      producer.send(record, (metadata, exception) -> {
        if (exception != null) {
          log.error("Kafka娑堟伅鍙戦€佸け璐? {}", exception.getMessage(), exception);
        } else {
          log.debug("Kafka娑堟伅鍙戦€佹垚鍔? topic={}, partition={}, offset={}", 
              metadata.topic(), metadata.partition(), metadata.offset());
        }
      });
      
    } catch (Exception e) {
      log.error("Kafka鏁版嵁澶勭悊澶辫触: {}", e.getMessage(), e);
      throw new RuntimeException(e);
    }
  }

  @Override
  protected void processTemplateResult(String templateResult, BaseUPRequest request, DataBridgeConfig config, ResourceConnection connection) {
    try (KafkaProducer<String, String> producer = createKafkaProducer(connection)) {
      String topic = extractTopic(config);
      
      ProducerRecord<String, String> record = new ProducerRecord<>(topic, templateResult);
      producer.send(record, (metadata, exception) -> {
        if (exception != null) {
          log.error("Kafka娑堟伅鍙戦€佸け璐? {}", exception.getMessage(), exception);
        } else {
          log.debug("Kafka娑堟伅鍙戦€佹垚鍔? topic={}, partition={}, offset={}", 
              metadata.topic(), metadata.partition(), metadata.offset());
        }
      });
      
    } catch (Exception e) {
      log.error("Kafka妯℃澘澶勭悊澶辫触: {}", e.getMessage(), e);
      throw new RuntimeException(e);
    }
  }

  @Override
  public Boolean testConnection(ResourceConnection connection) {
    try (AdminClient adminClient = createAdminClient(connection)) {
      // 灏濊瘯鍒楀嚭topics鏉ユ祴璇曡繛鎺?      adminClient.listTopics().names().get();
      return true;
    } catch (Exception e) {
      log.error("Kafka杩炴帴娴嬭瘯澶辫触: {}", e.getMessage(), e);
      return false;
    }
  }

  @Override
  public Boolean validateConfig(DataBridgeConfig config) {
    return StrUtil.isNotBlank(extractTopic(config))
        && validateMagicScript(config.getMagicScript());
  }

  private KafkaProducer<String, String> createKafkaProducer(ResourceConnection connection) {
    Properties props = new Properties();
    props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, 
        String.format("%s:%d", connection.getHost(), connection.getPort()));
    props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
    props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
    props.put(ProducerConfig.ACKS_CONFIG, "1");
    props.put(ProducerConfig.RETRIES_CONFIG, 3);
    props.put(ProducerConfig.BATCH_SIZE_CONFIG, 16384);
    props.put(ProducerConfig.LINGER_MS_CONFIG, 1);
    props.put(ProducerConfig.BUFFER_MEMORY_CONFIG, 33554432);
    
    if (StrUtil.isNotBlank(connection.getUsername())) {
      props.put("security.protocol", "SASL_PLAINTEXT");
      props.put("sasl.mechanism", "PLAIN");
      props.put("sasl.jaas.config", 
          String.format("org.apache.kafka.common.security.plain.PlainLoginModule required username=\"%s\" password=\"%s\";",
              connection.getUsername(), connection.getPassword()));
    }
    
    return new KafkaProducer<>(props);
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

  private String extractTopic(DataBridgeConfig config) {
    // 浠庣粺涓€閰嶇疆涓彁鍙杢opic
    if (StrUtil.isBlank(config.getConfig())) {
      return "iot-device-data"; // 榛樿topic
    }
    
    try {
      JSONObject configJson = JSONUtil.parseObj(config.getConfig());
      return configJson.getStr("topic", "iot-device-data");
    } catch (Exception e) {
      log.warn("瑙ｆ瀽Kafka閰嶇疆澶辫触锛屼娇鐢ㄩ粯璁opic: {}", e.getMessage());
      return "iot-device-data";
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
