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

package cn.universal.databridge.plugin.influxdb;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.databridge.entity.DataBridgeConfig;
import cn.universal.databridge.entity.PluginInfo;
import cn.universal.databridge.entity.ResourceConnection;
import cn.universal.databridge.plugin.AbstractDataOutputPlugin;
import cn.universal.databridge.plugin.SourceScope;
import cn.universal.persistence.base.BaseUPRequest;
import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.InfluxDBClientFactory;
import com.influxdb.client.WriteApiBlocking;
import com.influxdb.client.domain.WritePrecision;
import com.influxdb.client.write.Point;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

/**
 * 榛樿InfluxDB鏁版嵁妗ユ帴鎻掍欢 - 杈撳嚭鏂瑰悜 涓撻棬澶勭悊InfluxDB鏃跺簭鏁版嵁搴撶殑鏁版嵁鍐欏叆
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/15
 */
@Component("defaultInfluxDBDataBridgePlugin")
@ConditionalOnMissingBean(name = "influxdbDataBridgePlugin")
@Slf4j
public class DefaultInfluxDBDataBridgePlugin extends AbstractDataOutputPlugin {

  @Override
  public PluginInfo getPluginInfo() {
    return PluginInfo.builder()
        .name("榛樿InfluxDB鏁版嵁妗ユ帴鎻掍欢")
        .version("2.0.0")
        .description("榛樿鐨処nfluxDB鏃跺簭鏁版嵁搴撴暟鎹ˉ鎺ュ疄鐜帮紝鏀寔楂樻晥鐨勬椂闂村簭鍒楁暟鎹啓鍏ワ紝鏀寔Magic鑴氭湰鑷畾涔夊鐞嗛€昏緫")
        .author("gitee.com/LiexIoT")
        .pluginType("INFLUXDB")
        .supportedResourceTypes(List.of("INFLUXDB"))
        .dataDirection(PluginInfo.DataDirection.OUTPUT)
        .category("鏃跺簭鏁版嵁搴?)
        .icon("database")
        .build();
  }

  @Override
  public Boolean testConnection(ResourceConnection connection) {
    try {
      InfluxDBClient client = createInfluxDBClient(connection);
      client.ping();
      client.close();
      return true;
    } catch (Exception e) {
      log.error("InfluxDB杩炴帴娴嬭瘯澶辫触: {}", e.getMessage(), e);
      return false;
    }
  }

  @Override
  public Boolean validateConfig(DataBridgeConfig config) {
    if (config == null) {
      return false;
    }

    // 楠岃瘉閰嶇疆
    JSONObject configJson = parseConfig(config);
    if (!configJson.containsKey("measurement") || !configJson.containsKey("bucket")) {
      return false;
    }

    return true;
  }

  @Override
  public List<SourceScope> getSupportedSourceScopes() {
    return List.of(
        SourceScope.ALL_PRODUCTS, SourceScope.SPECIFIC_PRODUCTS, SourceScope.APPLICATION);
  }

  @Override
  protected void processProcessedData(
      Object processedData,
      BaseUPRequest request,
      DataBridgeConfig config,
      ResourceConnection connection) {
    try {
      InfluxDBClient client = createInfluxDBClient(connection);
      WriteApiBlocking writeApi = client.getWriteApiBlocking();

      try {
        // 鏍规嵁Magic鑴氭湰杩斿洖鐨勬暟鎹紝鐢熸垚InfluxDB鏁版嵁鐐?        List<Point> points = generateInfluxDBPoints(processedData, config, request);

        // 鎵归噺鍐欏叆鏁版嵁鐐?        if (!points.isEmpty()) {
          writeApi.writePoints(points);
          log.debug("InfluxDB鏁版嵁鍐欏叆鎴愬姛锛屾暟鎹偣鏁伴噺: {}", points.size());
        }

      } finally {
        client.close();
      }

    } catch (Exception e) {
      log.error("澶勭悊InfluxDB鏁版嵁澶辫触: {}", e.getMessage(), e);
      throw new RuntimeException("澶勭悊InfluxDB鏁版嵁澶辫触: " + e.getMessage(), e);
    }
  }

  @Override
  protected void processTemplateResult(
      String templateResult,
      BaseUPRequest request,
      DataBridgeConfig config,
      ResourceConnection connection) {
    try {
      InfluxDBClient client = createInfluxDBClient(connection);
      WriteApiBlocking writeApi = client.getWriteApiBlocking();

      try {
        // 瑙ｆ瀽妯℃澘缁撴灉涓篔SON閰嶇疆
        JSONObject configJson = JSONUtil.parseObj(templateResult);

        // 鐢熸垚鏁版嵁鐐?        Point point = createPointFromConfig(configJson, request);

        // 鍐欏叆鏁版嵁鐐?        writeApi.writePoint(point);
        log.debug("InfluxDB妯℃澘鎵ц鎴愬姛: {}", templateResult);

      } finally {
        client.close();
      }

    } catch (Exception e) {
      log.error("鎵цInfluxDB妯℃澘澶辫触: {}", e.getMessage(), e);
      throw new RuntimeException("鎵цInfluxDB妯℃澘澶辫触: " + e.getMessage(), e);
    }
  }

  /** 鐢熸垚InfluxDB鏁版嵁鐐?*/
  private List<Point> generateInfluxDBPoints(
      Object processedData, DataBridgeConfig config, BaseUPRequest request) {
    List<Point> points = new java.util.ArrayList<>();

    try {
      JSONObject configJson = parseConfig(config);

      // 濡傛灉Magic鑴氭湰鐩存帴杩斿洖Point瀵硅薄鍒楄〃
      if (processedData instanceof List) {
        @SuppressWarnings("unchecked")
        List<Object> dataList = (List<Object>) processedData;
        for (Object item : dataList) {
          if (item instanceof Point) {
            points.add((Point) item);
          } else if (item instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> dataMap = (Map<String, Object>) item;
            Point point = createPointFromDataMap(dataMap, configJson, request);
            points.add(point);
          }
        }
      }
      // 濡傛灉Magic鑴氭湰杩斿洖鐨勬槸Map锛屽垱寤哄崟涓暟鎹偣
      else if (processedData instanceof Map) {
        @SuppressWarnings("unchecked")
        Map<String, Object> dataMap = (Map<String, Object>) processedData;
        Point point = createPointFromDataMap(dataMap, configJson, request);
        points.add(point);
      }
      // 濡傛灉Magic鑴氭湰杩斿洖鐨勬槸Point瀵硅薄
      else if (processedData instanceof Point) {
        points.add((Point) processedData);
      } else {
        log.warn(
            "Magic鑴氭湰杩斿洖鐨勬暟鎹被鍨嬩笉鏀寔: {}",
            processedData != null ? processedData.getClass().getSimpleName() : "null");
      }

    } catch (Exception e) {
      log.error("鐢熸垚InfluxDB鏁版嵁鐐瑰け璐? {}", e.getMessage(), e);
      throw new RuntimeException("鐢熸垚InfluxDB鏁版嵁鐐瑰け璐? " + e.getMessage(), e);
    }

    return points;
  }

  /** 浠庢暟鎹甅ap鍒涘缓鏁版嵁鐐?*/
  private Point createPointFromDataMap(
      Map<String, Object> dataMap, JSONObject configJson, BaseUPRequest request) {
    String measurement = configJson.getStr("measurement", "device_data");
    Point point = Point.measurement(measurement);

    // 娣诲姞鏍囩
    if (configJson.containsKey("tags")) {
      JSONObject tags = configJson.getJSONObject("tags");
      tags.forEach(
          (key, value) -> {
            String tagValue =
                processTemplate(value.toString(), buildTemplateVariables(request, configJson));
            point.addTag(key, tagValue);
          });
    }

    // 娣诲姞瀛楁
    if (configJson.containsKey("fields")) {
      JSONObject fields = configJson.getJSONObject("fields");
      fields.forEach(
          (key, value) -> {
            String fieldValue =
                processTemplate(value.toString(), buildTemplateVariables(request, configJson));
            point.addField(key, fieldValue);
          });
    }

    // 娣诲姞鏃堕棿鎴?    if (configJson.containsKey("timestamp")) {
      String timestampStr = configJson.getStr("timestamp");
      if (StrUtil.isNotBlank(timestampStr)) {
        try {
          long timestamp = Long.parseLong(timestampStr);
          point.time(timestamp, WritePrecision.MS);
        } catch (NumberFormatException e) {
          log.warn("鏃堕棿鎴虫牸寮忛敊璇紝浣跨敤褰撳墠鏃堕棿: {}", timestampStr);
          point.time(System.currentTimeMillis(), WritePrecision.MS);
        }
      }
    } else {
      point.time(System.currentTimeMillis(), WritePrecision.MS);
    }

    return point;
  }

  /** 浠庨厤缃垱寤烘暟鎹偣 */
  private Point createPointFromConfig(JSONObject configJson, BaseUPRequest request) {
    String measurement = configJson.getStr("measurement", "device_data");
    Point point = Point.measurement(measurement);

    // 娣诲姞鏍囩
    if (configJson.containsKey("tags")) {
      JSONObject tags = configJson.getJSONObject("tags");
      tags.forEach(
          (key, value) -> {
            String tagValue =
                processTemplate(value.toString(), buildTemplateVariables(request, configJson));
            point.addTag(key, tagValue);
          });
    }

    // 娣诲姞瀛楁
    if (configJson.containsKey("fields")) {
      JSONObject fields = configJson.getJSONObject("fields");
      fields.forEach(
          (key, value) -> {
            String fieldValue =
                processTemplate(value.toString(), buildTemplateVariables(request, configJson));
            point.addField(key, fieldValue);
          });
    }

    // 娣诲姞鏃堕棿鎴?    if (configJson.containsKey("timestamp")) {
      String timestampStr = configJson.getStr("timestamp");
      if (StrUtil.isNotBlank(timestampStr)) {
        try {
          long timestamp = Long.parseLong(timestampStr);
          point.time(timestamp, WritePrecision.MS);
        } catch (NumberFormatException e) {
          log.warn("鏃堕棿鎴虫牸寮忛敊璇紝浣跨敤褰撳墠鏃堕棿: {}", timestampStr);
          point.time(System.currentTimeMillis(), WritePrecision.MS);
        }
      }
    } else {
      point.time(System.currentTimeMillis(), WritePrecision.MS);
    }

    return point;
  }

  /** 鍒涘缓InfluxDB瀹㈡埛绔?*/
  private InfluxDBClient createInfluxDBClient(ResourceConnection connection) {
    String url = "http://" + connection.getHost() + ":" + connection.getPort();
    String token = connection.getPassword(); // InfluxDB浣跨敤token浣滀负瀵嗙爜

    return InfluxDBClientFactory.create(url, token.toCharArray());
  }
}

