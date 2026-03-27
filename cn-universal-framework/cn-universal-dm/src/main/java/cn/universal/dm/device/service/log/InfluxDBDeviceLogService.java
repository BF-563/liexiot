/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 鏈枃浠剁敱 gitee.com/LiexIoT 寮€鍙戝苟鎷ユ湁鐗堟潈,鏈粡鎺堟潈涓ョ鎿呰嚜鍟嗙敤銆佸鍒舵垨浼犳挱銆? * @Author: gitee.com/LiexIoT
 * @Email: wo8335224@gmail.com
 * @Wechat: outlookFil
 *
 *
 */

package cn.universal.dm.device.service.log;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant.MessageType;
import cn.universal.core.metadata.AbstractPropertyMetadata;
import cn.universal.dm.device.entity.IoTDevicePropertiesBO;
import cn.universal.dm.device.service.impl.IoTDeviceService;
import cn.universal.dm.device.service.impl.IoTProductDeviceService;
import cn.universal.persistence.base.BaseUPRequest;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.dto.LogStorePolicyDTO;
import cn.universal.persistence.entity.IoTDeviceEvents;
import cn.universal.persistence.entity.IoTDeviceLog;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.vo.IoTDeviceLogMetadataVO;
import cn.universal.persistence.entity.vo.IoTDeviceLogVO;
import cn.universal.persistence.query.LogQuery;
import cn.universal.persistence.query.PageBean;
import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.InfluxDBClientFactory;
import com.influxdb.client.QueryApi;
import com.influxdb.client.WriteApiBlocking;
import com.influxdb.client.domain.WritePrecision;
import com.influxdb.client.write.Point;
import com.influxdb.query.FluxRecord;
import com.influxdb.query.FluxTable;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * InfluxDB 瀛樺偍鏃ュ織
 *
 * <p>閫氳繃閰嶇疆鏂囦欢鍔ㄦ€佸姞杞? * <p>InfluxDB 2.x 鏃跺簭鏁版嵁搴撻€傞厤瀹炵幇
 * <p>鏁版嵁妯″瀷锛? * <ul>
 *   <li>measurement: device_log / property_metadata / event_metadata</li>
 *   <li>tags: productKey, deviceId, messageType, event, property (绱㈠紩瀛楁)</li>
 *   <li>fields: content, deviceName, commandId, commandStatus, point 绛?(鏁板€煎瓧娈?</li>
 *   <li>timestamp: 浣跨敤鏁版嵁浜х敓鏃堕棿浣滀负鏃堕棿鎴?/li>
 * </ul>
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/10/30
 */
@Component
@Slf4j
@ConditionalOnProperty(prefix = "influxdb", name = "enable", havingValue = "true")
public class InfluxDBDeviceLogService extends AbstractIoTDeviceLogService {

  private String storePolicy = "influxdb";

  @Value("${influxdb.url:http://127.0.0.1:8086}")
  private String url;

  @Value("${influxdb.token}")
  private String token;

  @Value("${influxdb.org:liexiot}")
  private String organization;

  @Value("${influxdb.bucket:device_logs}")
  private String bucket;

  @Resource private IoTDeviceService iotDeviceService;

  @Resource private IoTProductDeviceService iotProductDeviceService;

  private InfluxDBClient influxDBClient;

  @PostConstruct
  public void initClient() {
    try {
      influxDBClient = InfluxDBClientFactory.create(url, token.toCharArray(), organization, bucket);

      // 娴嬭瘯杩炴帴
      if (influxDBClient.ping()) {
        log.info("鍒濆鍖朓nfluxDB杩炴帴鎴愬姛锛寀rl={}, org={}, bucket={}", url, organization, bucket);
      } else {
        log.warn("InfluxDB杩炴帴鍙兘寮傚父锛岃妫€鏌ラ厤缃?);
      }
    } catch (Exception e) {
      log.error("鍒濆鍖朓nfluxDB杩炴帴澶辫触", e);
    }
  }

  @PreDestroy
  public void closeClient() {
    if (influxDBClient != null) {
      try {
        influxDBClient.close();
        log.info("InfluxDB杩炴帴宸插叧闂?);
      } catch (Exception e) {
        log.error("鍏抽棴InfluxDB杩炴帴澶辫触", e);
      }
    }
  }

  @Override
  @Async("taskExecutor")
  public void saveDeviceLog(BaseUPRequest upRequest, IoTDeviceDTO noUse, IoTProduct ioTProduct) {
    /** 浜у搧鏁版嵁瀛樺偍绛栫暐锛屼笉涓虹┖鍒欎繚瀛樻棩蹇?*/
    if (StrUtil.isNotBlank(ioTProduct.getStorePolicy())) {
      IoTDeviceDTO ioTDeviceDTO = iotDeviceService.selectDevInstanceBO(upRequest.getIotId());
      try {
        IoTDeviceLog ioTDeviceLog = build(upRequest, ioTDeviceDTO);
        saveDeviceLogToInfluxDB(ioTDeviceLog);
        log.debug("InfluxDB鎻掑叆璁惧鏃ュ織鎴愬姛锛宨otId={}", upRequest.getIotId());
      } catch (Exception e) {
        log.error("淇濆瓨璁惧鏃ュ織鍒癐nfluxDB鎶ラ敊={}", e);
      }

      // 澶勭悊瀛樺偍绛栫暐閰嶇疆
      String storePolicyConfiguration = ioTProduct.getStorePolicyConfiguration();
      try {
        if (StrUtil.isNotBlank(storePolicyConfiguration)
            || MessageType.EVENT.equals(upRequest.getMessageType())) {
          LogStorePolicyDTO productLogStorePolicy =
              iotProductDeviceService.getProductLogStorePolicy(ioTProduct.getProductKey());
          saveLogStorePolicy(productLogStorePolicy, upRequest, ioTProduct);
        }
      } catch (Exception e) {
        log.error("InfluxDB淇濆瓨璁惧灞炴€ф墿灞曟棩蹇楁姤閿?{}", e);
      }
    }
  }

  @Override
  public void saveDeviceLog(
      IoTDeviceLog ioTDeviceLog, IoTDeviceDTO ioTDeviceDTO, IoTProduct ioTProduct) {
    /** 浜у搧鏁版嵁瀛樺偍绛栫暐锛屼笉涓虹┖鍒欎繚瀛樻棩蹇?*/
    if (StrUtil.isNotBlank(ioTProduct.getStorePolicy())) {
      try {
        saveDeviceLogToInfluxDB(ioTDeviceLog);
        log.debug("InfluxDB鎻掑叆璁惧鏃ュ織鎴愬姛锛宨otId={}", ioTDeviceDTO.getIotId());
      } catch (Exception e) {
        log.error("淇濆瓨璁惧鏃ュ織鍒癐nfluxDB鎶ラ敊={}", e);
      }
    }
  }

  /**
   * 鏍规嵁瀛樺偍绛栫暐淇濆瓨鍏冩暟鎹棩蹇?   * 鏀寔灞炴€у拰浜嬩欢鐨勮缁嗕俊鎭瓨鍌?   */
  private void saveLogStorePolicy(
      LogStorePolicyDTO logStorePolicyDTO, BaseUPRequest up, IoTProduct ioTProduct) {
    // 澶勭悊灞炴€ф秷鎭?    if (MessageType.PROPERTIES.equals(up.getMessageType())
        && up.getProperties() != null
        && CollectionUtil.isNotEmpty(logStorePolicyDTO.getProperties())) {
      up.getProperties()
          .forEach(
              (key, value) -> {
                if (logStorePolicyDTO.getProperties().containsKey(key)) {
                  try {
                    AbstractPropertyMetadata propertyOrNull =
                        getDeviceMetadata(ioTProduct.getMetadata()).getPropertyOrNull(key);
                    IoTDevicePropertiesBO ioTDevicePropertiesBO = new IoTDevicePropertiesBO();
                    ioTDevicePropertiesBO.withValue(propertyOrNull, value);

                    // 鏋勫缓鍏冩暟鎹苟淇濆瓨
                    String property = key;
                    String propertyName = ioTDevicePropertiesBO.getPropertyName();
                    String formatValue = ioTDevicePropertiesBO.getFormatValue();
                    String symbol = ioTDevicePropertiesBO.getSymbol();
                    String content = StrUtil.str(value, CharsetUtil.charset("UTF-8"));

                    savePropertyMetadataToInfluxDB(
                        up, property, content, propertyName, formatValue, symbol);

                    // 娉ㄦ剰锛欼nfluxDB 閫氳繃淇濈暀绛栫暐鑷姩娓呯悊鏃ф暟鎹紝涓嶉渶瑕佹墜鍔ㄥ垹闄よ秴鍑簃axStorage鐨勮褰?                    // 寤鸿鍦?InfluxDB 涓厤缃?retention policy锛屼緥濡傦細30澶╄嚜鍔ㄥ垹闄?                  } catch (Exception e) {
                    log.error(
                        "InfluxDB淇濆瓨灞炴€у厓鏁版嵁澶辫触: iotId={}, property={}", up.getIotId(), key, e);
                  }
                }
              });
    }

    // 澶勭悊浜嬩欢娑堟伅
    if (MessageType.EVENT.equals(up.getMessageType())) {
      try {
        int maxStorage = 10;
        if (CollectionUtil.isNotEmpty(logStorePolicyDTO.getEvent())
            && logStorePolicyDTO.getEvent().containsKey(up.getEvent())) {
          maxStorage = logStorePolicyDTO.getEvent().get(up.getEvent()).getMaxStorage();
        }

        saveEventMetadataToInfluxDB(up, maxStorage);
        // 娉ㄦ剰锛欼nfluxDB 閫氳繃淇濈暀绛栫暐鑷姩娓呯悊鏃ф暟鎹紝涓嶉渶瑕佹墜鍔ㄥ垹闄よ秴鍑簃axStorage鐨勮褰?      } catch (Exception e) {
        log.error("InfluxDB淇濆瓨浜嬩欢鍏冩暟鎹け璐? iotId={}, event={}", up.getIotId(), up.getEvent(), e);
      }
    }
  }

  /**
   * 淇濆瓨灞炴€у厓鏁版嵁鍒癐nfluxDB
   * measurement: property_metadata
   * tags: productKey, deviceId, iotId, messageType, property
   * fields: content, deviceName, ext1(propertyName), ext2(formatValue), ext3(symbol)
   */
  private void savePropertyMetadataToInfluxDB(
      BaseUPRequest up,
      String property,
      String content,
      String propertyName,
      String formatValue,
      String symbol)
      throws Exception {
    if (influxDBClient == null) {
      throw new RuntimeException("InfluxDB client鏈垵濮嬪寲");
    }

    WriteApiBlocking writeApi = influxDBClient.getWriteApiBlocking();

    Point point = Point.measurement("property_metadata")
        .addTag("productKey", up.getProductKey())
        .addTag("deviceId", up.getDeviceId())
        .addTag("iotId", up.getIotId())
        .addTag("messageType", MessageType.PROPERTIES.name())
        .addTag("property", property)
        .addField("content", content != null ? content : "")
        .addField("deviceName", up.getDeviceName() != null ? up.getDeviceName() : "")
        .addField("ext1", propertyName != null ? propertyName : "")
        .addField("ext2", formatValue != null ? formatValue : "")
        .addField("ext3", symbol != null ? symbol : "")
        .time(Instant.now(), WritePrecision.MS);

    try {
      writeApi.writePoint(point);
      log.debug(
          "InfluxDB鎻掑叆灞炴€у厓鏁版嵁鎴愬姛: property={}, iotId={}", property, up.getIotId());
    } catch (Exception e) {
      log.error(
          "InfluxDB鎻掑叆灞炴€у厓鏁版嵁澶辫触: property={}, iotId={}", property, up.getIotId(), e);
      throw e;
    }
  }

  /**
   * 淇濆瓨浜嬩欢鍏冩暟鎹埌InfluxDB
   * measurement: event_metadata
   * tags: productKey, deviceId, iotId, messageType, event
   * fields: content(eventName), deviceName, ext1(JSONData), maxStorage
   */
  private void saveEventMetadataToInfluxDB(BaseUPRequest up, int maxStorage) throws Exception {
    if (influxDBClient == null) {
      throw new RuntimeException("InfluxDB client鏈垵濮嬪寲");
    }

    WriteApiBlocking writeApi = influxDBClient.getWriteApiBlocking();

    Point point = Point.measurement("event_metadata")
        .addTag("productKey", up.getProductKey())
        .addTag("deviceId", up.getDeviceId())
        .addTag("iotId", up.getIotId())
        .addTag("messageType", MessageType.EVENT.name())
        .addTag("event", up.getEvent())
        .addField("content", up.getEventName() != null ? up.getEventName() : "")
        .addField("deviceName", up.getDeviceName() != null ? up.getDeviceName() : "")
        .addField("ext1", JSONUtil.toJsonStr(up.getData()))
        .addField("maxStorage", maxStorage)
        .time(Instant.now(), WritePrecision.MS);

    try {
      writeApi.writePoint(point);
      log.debug(
          "InfluxDB鎻掑叆浜嬩欢鍏冩暟鎹垚鍔? event={}, iotId={}", up.getEvent(), up.getIotId());
    } catch (Exception e) {
      log.error(
          "InfluxDB鎻掑叆浜嬩欢鍏冩暟鎹け璐? event={}, iotId={}", up.getEvent(), up.getIotId(), e);
      throw e;
    }
  }

  /**
   * 淇濆瓨璁惧鏃ュ織鍒癐nfluxDB
   * measurement: device_log
   * tags: productKey, deviceId, iotId, messageType, event
   * fields: content, deviceName, commandId, commandStatus, point
   */
  private void saveDeviceLogToInfluxDB(IoTDeviceLog ioTDeviceLog) throws Exception {
    if (influxDBClient == null) {
      throw new RuntimeException("InfluxDB client鏈垵濮嬪寲");
    }

    WriteApiBlocking writeApi = influxDBClient.getWriteApiBlocking();

    // 鏃堕棿鎴筹紙姣锛?    Instant timestamp = ioTDeviceLog.getCreateTime()
        .atZone(ZoneId.systemDefault())
        .toInstant();

    Point point = Point.measurement("device_log")
        .addTag("productKey", ioTDeviceLog.getProductKey())
        .addTag("deviceId", ioTDeviceLog.getDeviceId())
        .addTag("iotId", ioTDeviceLog.getIotId())
        .addTag("messageType", ioTDeviceLog.getMessageType())
        .addTag("event", ioTDeviceLog.getEvent() != null ? ioTDeviceLog.getEvent() : "")
        .addField("content", ioTDeviceLog.getContent() != null ? ioTDeviceLog.getContent() : "")
        .addField("deviceName", ioTDeviceLog.getDeviceName() != null ? ioTDeviceLog.getDeviceName() : "")
        .addField("commandId", ioTDeviceLog.getCommandId() != null ? ioTDeviceLog.getCommandId() : "")
        .addField("commandStatus", ioTDeviceLog.getCommandStatus() != null ? ioTDeviceLog.getCommandStatus() : 0)
        .addField("point", ioTDeviceLog.getPoint() != null ? ioTDeviceLog.getPoint() : "")
        .time(timestamp, WritePrecision.MS);

    try {
      writeApi.writePoint(point);
      log.debug("InfluxDB鎻掑叆璁惧鏃ュ織鎴愬姛: productKey={}, deviceId={}, timestamp={}",
                ioTDeviceLog.getProductKey(), ioTDeviceLog.getDeviceId(), timestamp);
    } catch (Exception e) {
      log.error("InfluxDB鎻掑叆璁惧鏃ュ織澶辫触: productKey={}, deviceId={}, error={}",
                ioTDeviceLog.getProductKey(), ioTDeviceLog.getDeviceId(), e.getMessage());
      throw e;
    }
  }

  @Override
  public PageBean<IoTDeviceLogVO> pageList(LogQuery logQuery) {
    try {
      if (influxDBClient == null) {
        log.warn("InfluxDB client鏈垵濮嬪寲");
        return new PageBean<>(new ArrayList<>(), 0L, logQuery.getPageSize(), logQuery.getPageNum());
      }

      // 鏋勫缓 Flux 鏌ヨ璇彞
      StringBuilder flux = new StringBuilder();
      flux.append("from(bucket: \"").append(bucket).append("\")\n");
      flux.append("  |> range(start: -30d)\n");  // 鏌ヨ鏈€杩?0澶╂暟鎹?      flux.append("  |> filter(fn: (r) => r._measurement == \"device_log\")\n");

      // 娣诲姞杩囨护鏉′欢
      if (StrUtil.isNotBlank(logQuery.getProductKey())) {
        flux.append("  |> filter(fn: (r) => r.productKey == \"").append(logQuery.getProductKey()).append("\")\n");
      }
      if (StrUtil.isNotBlank(logQuery.getDeviceId())) {
        flux.append("  |> filter(fn: (r) => r.deviceId == \"").append(logQuery.getDeviceId()).append("\")\n");
      }
      if (StrUtil.isNotBlank(logQuery.getIotId())) {
        flux.append("  |> filter(fn: (r) => r.iotId == \"").append(logQuery.getIotId()).append("\")\n");
      }
      if (StrUtil.isNotBlank(logQuery.getMessageType())) {
        flux.append("  |> filter(fn: (r) => r.messageType == \"").append(logQuery.getMessageType()).append("\")\n");
      }
      if (StrUtil.isNotBlank(logQuery.getEvent())) {
        flux.append("  |> filter(fn: (r) => r.event == \"").append(logQuery.getEvent()).append("\")\n");
      }

      flux.append("  |> sort(columns: [\"_time\"], desc: true)\n");

      // InfluxDB 鍒嗛〉瀹炵幇锛歭imit + offset
      int offset = (logQuery.getPageNum() - 1) * logQuery.getPageSize();
      flux.append("  |> limit(n: ").append(logQuery.getPageSize()).append(", offset: ").append(offset).append(")\n");

      log.debug("InfluxDB鏌ヨFlux: {}", flux);

      // 鎵ц鏌ヨ
      QueryApi queryApi = influxDBClient.getQueryApi();
      List<FluxTable> tables = queryApi.query(flux.toString());

      // 瑙ｆ瀽缁撴灉
      List<IoTDeviceLogVO> resultList = parseDeviceLogResults(tables, logQuery);

      // 鏌ヨ鎬绘暟锛堜娇鐢╟ount鑱氬悎锛?      long total = queryTotalCount(logQuery);

      log.debug("InfluxDB鏌ヨ鎴愬姛锛岃繑鍥?{} 鏉¤褰曪紝鎬绘暟 {}", resultList.size(), total);

      return new PageBean<>(resultList, total, logQuery.getPageSize(), logQuery.getPageNum());

    } catch (Exception e) {
      log.error("InfluxDB鏌ヨ璁惧鏃ュ織澶辫触", e);
      return new PageBean<>(new ArrayList<>(), 0L, logQuery.getPageSize(), logQuery.getPageNum());
    }
  }

  /**
   * 鏌ヨ鎬昏褰曟暟
   */
  private long queryTotalCount(LogQuery logQuery) {
    try {
      StringBuilder flux = new StringBuilder();
      flux.append("from(bucket: \"").append(bucket).append("\")\n");
      flux.append("  |> range(start: -30d)\n");
      flux.append("  |> filter(fn: (r) => r._measurement == \"device_log\")\n");

      // 娣诲姞杩囨护鏉′欢
      if (StrUtil.isNotBlank(logQuery.getProductKey())) {
        flux.append("  |> filter(fn: (r) => r.productKey == \"").append(logQuery.getProductKey()).append("\")\n");
      }
      if (StrUtil.isNotBlank(logQuery.getDeviceId())) {
        flux.append("  |> filter(fn: (r) => r.deviceId == \"").append(logQuery.getDeviceId()).append("\")\n");
      }
      if (StrUtil.isNotBlank(logQuery.getIotId())) {
        flux.append("  |> filter(fn: (r) => r.iotId == \"").append(logQuery.getIotId()).append("\")\n");
      }
      if (StrUtil.isNotBlank(logQuery.getMessageType())) {
        flux.append("  |> filter(fn: (r) => r.messageType == \"").append(logQuery.getMessageType()).append("\")\n");
      }
      if (StrUtil.isNotBlank(logQuery.getEvent())) {
        flux.append("  |> filter(fn: (r) => r.event == \"").append(logQuery.getEvent()).append("\")\n");
      }

      flux.append("  |> count()\n");

      QueryApi queryApi = influxDBClient.getQueryApi();
      List<FluxTable> tables = queryApi.query(flux.toString());

      if (!tables.isEmpty() && !tables.get(0).getRecords().isEmpty()) {
        Object value = tables.get(0).getRecords().get(0).getValue();
        return value != null ? ((Number) value).longValue() : 0L;
      }

      return 0L;
    } catch (Exception e) {
      log.warn("InfluxDB鏌ヨ鎬绘暟澶辫触: {}", e.getMessage());
      return 0L;
    }
  }

  /**
   * 瑙ｆ瀽璁惧鏃ュ織鏌ヨ缁撴灉
   * InfluxDB 杩斿洖鐨勬槸 field-value 褰㈠紡锛岄渶瑕佺粍瑁呮垚瀹屾暣璁板綍
   */
  private List<IoTDeviceLogVO> parseDeviceLogResults(List<FluxTable> tables, LogQuery logQuery) {
    List<IoTDeviceLogVO> resultList = new ArrayList<>();

    // InfluxDB 姣忎釜 field 浼氳繑鍥炰竴涓?table锛岄渶瑕佹寜鏃堕棿鎴冲垎缁?    Map<Instant, IoTDeviceLogVO> recordMap = new java.util.HashMap<>();

    for (FluxTable table : tables) {
      for (FluxRecord record : table.getRecords()) {
        Instant time = record.getTime();
        if (time == null) continue;

        IoTDeviceLogVO vo = recordMap.computeIfAbsent(time, t -> {
          IoTDeviceLogVO newVo = new IoTDeviceLogVO();
          newVo.setId(t.toEpochMilli());
          newVo.setCreateTime(LocalDateTime.ofInstant(t, ZoneId.systemDefault()));
          // 浠?tags 涓彁鍙栧瓧娈?          newVo.setProductKey(getStringValue(record.getValueByKey("productKey")));
          newVo.setDeviceId(getStringValue(record.getValueByKey("deviceId")));
          newVo.setIotId(getStringValue(record.getValueByKey("iotId")));
          newVo.setMessageType(getStringValue(record.getValueByKey("messageType")));
          newVo.setEvent(getStringValue(record.getValueByKey("event")));
          return newVo;
        });

        // 浠?_field 鍜?_value 涓彁鍙栧瓧娈靛€?        String field = getStringValue(record.getField());
        Object value = record.getValue();

        if (field != null && value != null) {
          switch (field) {
            case "content":
              vo.setContent(getStringValue(value));
              break;
            case "deviceName":
              vo.setDeviceName(getStringValue(value));
              break;
            case "commandId":
              vo.setCommandId(getStringValue(value));
              break;
            case "commandStatus":
              vo.setCommandStatus(getIntValue(value));
              break;
            case "point":
              vo.setPoint(getStringValue(value));
              break;
          }
        }
      }
    }

    resultList.addAll(recordMap.values());

    // 鎸夋椂闂撮檷搴忔帓搴?    resultList.sort((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()));

    return resultList;
  }

  @Override
  public IoTDeviceLogVO queryById(LogQuery logQuery) {
    try {
      if (influxDBClient == null || logQuery.getId() == null) {
        log.warn("InfluxDB client鏈垵濮嬪寲鎴朓D涓虹┖");
        return null;
      }

      // InfluxDB 浣跨敤鏃堕棿鎴充綔涓轰富閿煡璇?      Instant timestamp = Instant.ofEpochMilli(Long.parseLong(logQuery.getId()));

      StringBuilder flux = new StringBuilder();
      flux.append("from(bucket: \"").append(bucket).append("\")\n");
      flux.append("  |> range(start: ").append(timestamp.toString()).append(", stop: ").append(timestamp.plusMillis(1).toString()).append(")\n");
      flux.append("  |> filter(fn: (r) => r._measurement == \"device_log\")\n");

      if (StrUtil.isNotBlank(logQuery.getIotId())) {
        flux.append("  |> filter(fn: (r) => r.iotId == \"").append(logQuery.getIotId()).append("\")\n");
      }

      log.debug("InfluxDB鏌ヨ鏃ュ織璇︽儏Flux: {}", flux);

      QueryApi queryApi = influxDBClient.getQueryApi();
      List<FluxTable> tables = queryApi.query(flux.toString());

      List<IoTDeviceLogVO> resultList = parseDeviceLogResults(tables, logQuery);

      return resultList.isEmpty() ? null : resultList.get(0);

    } catch (Exception e) {
      log.error("InfluxDB鏌ヨ璁惧鏃ュ織璇︽儏澶辫触", e);
      return null;
    }
  }

  @Override
  public PageBean<IoTDeviceEvents> queryEventTotal(String productKey, String iotId) {
    List<IoTDeviceEvents> list = selectDevEvents(productKey);

    for (IoTDeviceEvents devEvent : list) {
      try {
        if (influxDBClient == null) {
          log.warn("InfluxDB client鏈垵濮嬪寲");
          continue;
        }

        // 鏌ヨ浜嬩欢鍏冩暟鎹粺璁?        StringBuilder flux = new StringBuilder();
        flux.append("from(bucket: \"").append(bucket).append("\")\n");
        flux.append("  |> range(start: -30d)\n");
        flux.append("  |> filter(fn: (r) => r._measurement == \"event_metadata\")\n");
        flux.append("  |> filter(fn: (r) => r.iotId == \"").append(iotId).append("\")\n");
        flux.append("  |> filter(fn: (r) => r.event == \"").append(devEvent.getId()).append("\")\n");
        flux.append("  |> filter(fn: (r) => r._field == \"content\")\n");  // 鍙粺璁′竴涓瓧娈甸伩鍏嶉噸澶嶈鏁?        flux.append("  |> count()\n");

        QueryApi queryApi = influxDBClient.getQueryApi();
        List<FluxTable> tables = queryApi.query(flux.toString());

        long count = 0;
        if (!tables.isEmpty() && !tables.get(0).getRecords().isEmpty()) {
          Object value = tables.get(0).getRecords().get(0).getValue();
          count = value != null ? ((Number) value).longValue() : 0L;
        }

        devEvent.setQty(count >= 100 ? "99+" : String.valueOf(count));

        // 鏌ヨ鏈€鍚庢椂闂?        flux = new StringBuilder();
        flux.append("from(bucket: \"").append(bucket).append("\")\n");
        flux.append("  |> range(start: -30d)\n");
        flux.append("  |> filter(fn: (r) => r._measurement == \"event_metadata\")\n");
        flux.append("  |> filter(fn: (r) => r.iotId == \"").append(iotId).append("\")\n");
        flux.append("  |> filter(fn: (r) => r.event == \"").append(devEvent.getId()).append("\")\n");
        flux.append("  |> filter(fn: (r) => r._field == \"content\")\n");
        flux.append("  |> sort(columns: [\"_time\"], desc: true)\n");
        flux.append("  |> limit(n: 1)\n");

        tables = queryApi.query(flux.toString());
        if (!tables.isEmpty() && !tables.get(0).getRecords().isEmpty()) {
          Instant time = tables.get(0).getRecords().get(0).getTime();
          if (time != null) {
            devEvent.setTime(time.toString());
          }
        }

      } catch (Exception e) {
        log.error("InfluxDB鏌ヨ浜嬩欢缁熻澶辫触, productKey={}, iotId={}", productKey, iotId, e);
        devEvent.setQty("0");
        devEvent.setTime("");
      }
    }

    return new PageBean<>(list, 100L, 1, 100);
  }

  @Override
  public PageBean<IoTDeviceLogMetadataVO> queryLogMeta(LogQuery logQuery) {
    try {
      if (influxDBClient == null) {
        log.warn("InfluxDB client鏈垵濮嬪寲");
        return new PageBean<>(new ArrayList<>(), 0L, logQuery.getPageSize(), logQuery.getPageNum());
      }

      // 鏍规嵁鏌ヨ鏉′欢閫夋嫨 measurement
      String measurement = StrUtil.isNotBlank(logQuery.getProperty())
          ? "property_metadata"
          : "event_metadata";

      // 鏋勫缓 Flux 鏌ヨ璇彞
      StringBuilder flux = new StringBuilder();
      flux.append("from(bucket: \"").append(bucket).append("\")\n");
      flux.append("  |> range(start: -30d)\n");
      flux.append("  |> filter(fn: (r) => r._measurement == \"").append(measurement).append("\")\n");

      // 娣诲姞杩囨护鏉′欢
      if (StrUtil.isNotBlank(logQuery.getIotId())) {
        flux.append("  |> filter(fn: (r) => r.iotId == \"").append(logQuery.getIotId()).append("\")\n");
      }
      if (StrUtil.isNotBlank(logQuery.getDeviceId())) {
        flux.append("  |> filter(fn: (r) => r.deviceId == \"").append(logQuery.getDeviceId()).append("\")\n");
      }
      if (StrUtil.isNotBlank(logQuery.getProperty())) {
        flux.append("  |> filter(fn: (r) => r.property == \"").append(logQuery.getProperty()).append("\")\n");
      }
      if (StrUtil.isNotBlank(logQuery.getEvent())) {
        flux.append("  |> filter(fn: (r) => r.event == \"").append(logQuery.getEvent()).append("\")\n");
      }

      flux.append("  |> sort(columns: [\"_time\"], desc: true)\n");

      // 鍒嗛〉
      int offset = (logQuery.getPageNum() - 1) * logQuery.getPageSize();
      flux.append("  |> limit(n: ").append(logQuery.getPageSize()).append(", offset: ").append(offset).append(")\n");

      log.debug("InfluxDB鏌ヨ鍏冩暟鎹瓼lux: {}", flux);

      // 鎵ц鏌ヨ
      QueryApi queryApi = influxDBClient.getQueryApi();
      List<FluxTable> tables = queryApi.query(flux.toString());

      // 瑙ｆ瀽缁撴灉
      List<IoTDeviceLogMetadataVO> resultList = parseMetadataResults(tables);

      log.debug("InfluxDB鏌ヨ鍏冩暟鎹垚鍔燂紝杩斿洖 {} 鏉¤褰?, resultList.size());

      return new PageBean<>(resultList, (long) resultList.size(), logQuery.getPageSize(), logQuery.getPageNum());

    } catch (Exception e) {
      log.error("InfluxDB鏌ヨ璁惧鍏冩暟鎹け璐?, e);
      return new PageBean<>(new ArrayList<>(), 0L, logQuery.getPageSize(), logQuery.getPageNum());
    }
  }

  /**
   * 瑙ｆ瀽鍏冩暟鎹煡璇㈢粨鏋?   */
  private List<IoTDeviceLogMetadataVO> parseMetadataResults(List<FluxTable> tables) {
    List<IoTDeviceLogMetadataVO> resultList = new ArrayList<>();

    // 鎸夋椂闂存埑鍒嗙粍
    Map<Instant, IoTDeviceLogMetadataVO> recordMap = new java.util.HashMap<>();

    for (FluxTable table : tables) {
      for (FluxRecord record : table.getRecords()) {
        Instant time = record.getTime();
        if (time == null) continue;

        IoTDeviceLogMetadataVO vo = recordMap.computeIfAbsent(time, t -> {
          IoTDeviceLogMetadataVO newVo = new IoTDeviceLogMetadataVO();
          newVo.setCreateTime(LocalDateTime.ofInstant(t, ZoneId.systemDefault()));
          // 浠?tags 涓彁鍙栧瓧娈?          newVo.setProductKey(getStringValue(record.getValueByKey("productKey")));
          newVo.setDeviceId(getStringValue(record.getValueByKey("deviceId")));
          newVo.setIotId(getStringValue(record.getValueByKey("iotId")));
          newVo.setMessageType(getStringValue(record.getValueByKey("messageType")));
          newVo.setProperty(getStringValue(record.getValueByKey("property")));
          newVo.setEvent(getStringValue(record.getValueByKey("event")));
          return newVo;
        });

        // 浠?_field 鍜?_value 涓彁鍙栧瓧娈靛€?        String field = getStringValue(record.getField());
        Object value = record.getValue();

        if (field != null && value != null) {
          switch (field) {
            case "content":
              vo.setContent(getStringValue(value));
              break;
            case "deviceName":
              vo.setDeviceName(getStringValue(value));
              break;
            case "ext1":
              vo.setExt1(getStringValue(value));
              break;
            case "ext2":
              vo.setExt2(getStringValue(value));
              break;
            case "ext3":
              vo.setExt3(getStringValue(value));
              break;
          }
        }
      }
    }

    resultList.addAll(recordMap.values());

    // 鎸夋椂闂撮檷搴忔帓搴?    resultList.sort((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()));

    return resultList;
  }

  /**
   * 瀹夊叏鑾峰彇瀛楃涓插€?   */
  private String getStringValue(Object value) {
    if (value == null) {
      return null;
    }
    return value.toString();
  }

  /**
   * 瀹夊叏鑾峰彇鏁村瀷鍊?   */
  private Integer getIntValue(Object value) {
    if (value == null) {
      return null;
    }

    try {
      if (value instanceof Number) {
        return ((Number) value).intValue();
      }
      return Integer.parseInt(value.toString());
    } catch (NumberFormatException e) {
      log.warn("瑙ｆ瀽鏁村瀷澶辫触: {}", value);
      return null;
    }
  }

  @Override
  public String getPolicy() {
    return storePolicy;
  }

  @Override
  public JSONObject configMetadata() {
    JSONObject config = new JSONObject();
    config.put("url", url);
    config.put("org", organization);
    config.put("bucket", bucket);
    return config;
  }
}

