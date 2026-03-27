package cn.universal.databridge.plugin.http;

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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/** HTTP鏁版嵁杈撳叆鎻掍欢 鏀寔浠嶩TTP鎺ュ彛鎷夊彇鏁版嵁 */
@Component("httpInput")
@ConditionalOnProperty(
    prefix = "databridge.plugins.http-input",
    name = "enabled",
    havingValue = "true",
    matchIfMissing = true)
@Slf4j
public class HttpDataInputPlugin extends AbstractDataInputPlugin {

  private final RestTemplate restTemplate = new RestTemplate();

  @Override
  public PluginInfo getPluginInfo() {
    return PluginInfo.builder()
        .name("HTTP鏁版嵁杈撳叆鎻掍欢")
        .version("1.0.0")
        .description("鏀寔浠嶩TTP鎺ュ彛鎷夊彇鏁版嵁锛屽疄鐜版暟鎹緭鍏ュ姛鑳?)
        .author("gitee.com/LiexIoT")
        .pluginType("HTTP_INPUT")
        .supportedResourceTypes(List.of("HTTP"))
        .dataDirection(PluginInfo.DataDirection.INPUT)
        .category("缃戠粶")
        .icon("api")
        .build();
  }

  @Override
  public List<SourceScope> getSupportedSourceScopes() {
    return List.of(
        SourceScope.ALL_PRODUCTS, SourceScope.SPECIFIC_PRODUCTS, SourceScope.APPLICATION);
  }

  @Override
  protected void sendToIoTPlatform(Object processedData, DataBridgeConfig config) {
    // TODO: 瀹炵幇鎺ㄩ€佸埌IoT骞冲彴鐨勯€昏緫
    // 杩欓噷鍙互閫氳繃娑堟伅闃熷垪銆丠TTP API绛夋柟寮忓皢鏁版嵁鎺ㄩ€佸埌IoT骞冲彴
    log.debug("鎺ㄩ€佹暟鎹埌IoT骞冲彴: 閰嶇疆ID={}", config.getId());
  }

  @Override
  protected void processExternalDataWithDefaultLogic(
      Object externalData, DataBridgeConfig config, ResourceConnection connection) {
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
      String url = buildUrl(connection);
      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_JSON);

      ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
      return response.getStatusCode().is2xxSuccessful();
    } catch (Exception e) {
      log.error("HTTP杩炴帴娴嬭瘯澶辫触: {}", e.getMessage(), e);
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
      return configJson.containsKey("endpoint")
          && StrUtil.isNotBlank(configJson.getStr("endpoint"));
    } catch (Exception e) {
      log.error("楠岃瘉HTTP杈撳叆閰嶇疆澶辫触: {}", e.getMessage(), e);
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

        // 璁剧疆灞炴€?        if (data.containsKey("properties")) {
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

    return String.format(
        "%s://%s:%d%s", protocol, connection.getHost(), connection.getPort(), path);
  }

  // TODO: 鎻愬彇endpoint鐨勬柟娉曪紝鐢ㄤ簬HTTP鏁版嵁鎷夊彇
  // private String extractEndpoint(DataBridgeConfig config) {
  //     try {
  //         JSONObject configJson = JSONUtil.parseObj(config.getConfig());
  //         return configJson.getStr("endpoint", "/api/data");
  //     } catch (Exception e) {
  //         log.warn("瑙ｆ瀽HTTP杈撳叆閰嶇疆澶辫触锛屼娇鐢ㄩ粯璁ndpoint: {}", e.getMessage());
  //         return "/api/data";
  //     }
  // }
}

