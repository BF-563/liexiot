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

package cn.universal.dm.device.service.log;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.universal.common.constant.IoTConstant.MessageType;
import cn.universal.core.message.UPRequest;
import cn.universal.core.metadata.AbstractPropertyMetadata;
import cn.universal.dm.device.entity.IoTDevicePropertiesBO;
import cn.universal.dm.device.service.impl.IoTDeviceService;
import cn.universal.dm.device.service.impl.IoTProductDeviceService;
import cn.universal.persistence.base.BaseUPRequest;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.dto.LogStorePolicyDTO;
import cn.universal.persistence.entity.IoTDeviceEvents;
import cn.universal.persistence.entity.IoTDeviceLog;
import cn.universal.persistence.entity.IoTDeviceLogMetadata.IoTDeviceLogMetadataBuilder;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.vo.IoTDeviceLogMetadataVO;
import cn.universal.persistence.entity.vo.IoTDeviceLogVO;
import cn.universal.persistence.query.LogQuery;
import cn.universal.persistence.query.PageBean;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * ClickHouse 瀛樺偍鏃ュ織鏈嶅姟
 * 
 * <p>浣跨敤 HikariCP + Spring JdbcTemplate 瀹炵幇锛屾彁渚涢珮鎬ц兘銆佺ǔ瀹氱殑鏁版嵁搴撹闂? * 
 * <p>閫氳繃閰嶇疆鏂囦欢鍔ㄦ€佸姞杞? *
 * @since 2025/9/30 16:10
 */
@Component
@Slf4j
@ConditionalOnProperty(prefix = "clickhouse", name = "enable", havingValue = "true")
public class CkDeviceLogService extends AbstractIoTDeviceLogService {

  private String storePolicy = "clickhouse";

  @Value("${clickhouse.table.iot_device_log:iot_device_log}")
  private String devLogTableName;

  @Value("${clickhouse.table.iot_device_log_metadata:iot_device_log_metadata}")
  private String devLogMetaTableName;

  @Resource private IoTProductDeviceService iotProductDeviceService;

  @Value(value = "${clickhouse.address:jdbc:clickhouse://127.0.0.1:8123/default}")
  private String address;

  @Value(value = "${clickhouse.username:default}")
  private String username;

  @Value(value = "${clickhouse.password:}")
  private String password;

  @Value(value = "${clickhouse.pool.max-size:10}")
  private int maxPoolSize;

  @Value(value = "${clickhouse.pool.min-idle:2}")
  private int minIdle;

  @Value(value = "${clickhouse.pool.connection-timeout:30000}")
  private long connectionTimeout;

  @Value(value = "${clickhouse.batch.size:1000}")
  private int batchSize;

  @Resource private IoTDeviceService iotDeviceService;

  private HikariDataSource dataSource;
  private JdbcTemplate jdbcTemplate;

  @PostConstruct
  public void initDb() {
    try {
      // 鍒涘缓 HikariCP 鏁版嵁婧愰厤缃?      HikariConfig config = new HikariConfig();
      config.setJdbcUrl(address);
      config.setUsername(username);
      config.setPassword(password);
      config.setDriverClassName("com.clickhouse.jdbc.ClickHouseDriver");
      
      // 杩炴帴姹犻厤缃?      config.setMaximumPoolSize(maxPoolSize);
      config.setMinimumIdle(minIdle);
      config.setConnectionTimeout(connectionTimeout);
      config.setIdleTimeout(600000); // 10鍒嗛挓绌洪棽瓒呮椂
      config.setMaxLifetime(1800000); // 30鍒嗛挓鏈€澶х敓鍛藉懆鏈?      config.setValidationTimeout(3000); // 3绉掗獙璇佽秴鏃?      config.setLeakDetectionThreshold(60000); // 60绉掕繛鎺ユ硠婕忔娴?      
      // 杩炴帴姹犲悕绉?      config.setPoolName("ClickHouse-Pool");
      
      // ClickHouse 鐗瑰畾閰嶇疆
      config.setConnectionTestQuery("SELECT 1");
      config.setAutoCommit(true);
      config.setRegisterMbeans(false); // 鍏抽棴JMX鐩戞帶
      
      // 鍒涘缓鏁版嵁婧?      dataSource = new HikariDataSource(config);
      jdbcTemplate = new JdbcTemplate(dataSource);
      
      // 娴嬭瘯杩炴帴
      jdbcTemplate.queryForObject("SELECT 1", Integer.class);
      
      log.info("鍒濆鍖?ClickHouse 鏁版嵁婧愭垚鍔燂紝杩炴帴姹犻厤缃? maxSize={}, minIdle={}, batchSize={}", 
          maxPoolSize, minIdle, batchSize);
      
      // 鑷姩鍒涘缓琛?      createTablesIfNotExist();
      log.info("ClickHouse 琛ㄧ粨鏋勬鏌?鍒涘缓瀹屾垚");
      
    } catch (Exception e) {
      log.error("鍒濆鍖?ClickHouse 鏁版嵁婧愬け璐?, e);
      throw new RuntimeException("鍒濆鍖?ClickHouse 鏁版嵁婧愬け璐?, e);
    }
  }
  
  @PreDestroy
  public void destroy() {
    if (dataSource != null && !dataSource.isClosed()) {
      dataSource.close();
      log.info("ClickHouse 鏁版嵁婧愬凡鍏抽棴");
    }
  }
  
  /**
   * 鑷姩鍒涘缓琛紙濡傛灉涓嶅瓨鍦級
   */
  private void createTablesIfNotExist() {
    try {
      // 鍒涘缓璁惧鏃ュ織涓昏〃
      String createDeviceLogTable = """
          CREATE TABLE IF NOT EXISTS %s (
            `id` Int64,
            `iot_id` String,
            `device_id` String,
            `product_key` String,
            `device_name` String,
            `message_type` String,
            `command_id` Nullable(String),
            `command_status` Nullable(Int32),
            `event` Nullable(String),
            `content` String,
            `point` Nullable(String),
            `create_time` DateTime64(3)
          ) ENGINE = MergeTree()
          PARTITION BY toYYYYMM(create_time)
          ORDER BY (iot_id, create_time)
          SETTINGS index_granularity = 8192
          """.formatted(devLogTableName);
      
      jdbcTemplate.execute(createDeviceLogTable);
      log.info("ClickHouse 琛?{} 妫€鏌?鍒涘缓鎴愬姛", devLogTableName);
      
      // 鍒涘缓璁惧鍏冩暟鎹棩蹇楄〃
      String createMetadataTable = """
          CREATE TABLE IF NOT EXISTS %s (
            `id` Int64,
            `iot_id` String,
            `product_key` String,
            `device_name` String,
            `device_id` String,
            `message_type` String,
            `event` Nullable(String),
            `property` Nullable(String),
            `content` String,
            `ext1` Nullable(String),
            `ext2` Nullable(String),
            `ext3` Nullable(String),
            `create_time` DateTime64(3)
          ) ENGINE = MergeTree()
          PARTITION BY toYYYYMM(create_time)
          ORDER BY (iot_id, create_time)
          SETTINGS index_granularity = 8192
          """.formatted(devLogMetaTableName);
      
      jdbcTemplate.execute(createMetadataTable);
      log.info("ClickHouse 琛?{} 妫€鏌?鍒涘缓鎴愬姛", devLogMetaTableName);
      
    } catch (Exception e) {
      log.error("ClickHouse 鍒涘缓琛ㄥけ璐?, e);
      throw new RuntimeException("ClickHouse 鍒涘缓琛ㄥけ璐?, e);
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
        insertDeviceLog(ioTDeviceLog);
        log.debug("ClickHouse 鎻掑叆璁惧鏃ュ織鎴愬姛");
      } catch (Exception e) {
        log.error("淇濆瓨璁惧鏃ュ織鎶ラ敊", e);
      }
      String storePolicyConfiguration = ioTProduct.getStorePolicyConfiguration();
      try {
        if (StrUtil.isNotBlank(storePolicyConfiguration)) {
          LogStorePolicyDTO productLogStorePolicy =
              iotProductDeviceService.getProductLogStorePolicy(ioTProduct.getProductKey());
          saveLogStorePolicy(productLogStorePolicy, upRequest, ioTProduct);
        }
      } catch (Exception e) {
        log.error("淇濆瓨璁惧灞炴€ф墿灞曟棩蹇楁姤閿?, e);
      }
    }
  }

  @Override
  public void saveDeviceLog(
      IoTDeviceLog ioTDeviceLog, IoTDeviceDTO ioTDeviceDTO, IoTProduct ioTProduct) {
    /** 浜у搧鏁版嵁瀛樺偍绛栫暐锛屼笉涓虹┖鍒欎繚瀛樻棩蹇?*/
    if (StrUtil.isNotBlank(ioTProduct.getStorePolicy())) {
      try {
        insertDeviceLog(ioTDeviceLog);
        log.debug("ClickHouse 鎻掑叆璁惧鏃ュ織鎴愬姛");
      } catch (Exception e) {
        log.error("淇濆瓨璁惧鏃ュ織鎶ラ敊", e);
      }
    }
  }

  /**
   * 鎻掑叆璁惧鏃ュ織
   */
  private void insertDeviceLog(IoTDeviceLog log) {
    String sql = "INSERT INTO " + devLogTableName + 
        " (id, iot_id, device_id, product_key, device_name, message_type, " +
        "command_id, command_status, event, content, point, create_time) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    
    jdbcTemplate.update(sql,
        log.getId(),
        log.getIotId(),
        log.getDeviceId(),
        log.getProductKey(),
        log.getDeviceName(),
        log.getMessageType(),
        log.getCommandId(),
        log.getCommandStatus(),
        log.getEvent(),
        log.getContent(),
        log.getPoint(),
        log.getCreateTime() != null ? Timestamp.valueOf(log.getCreateTime()) : Timestamp.valueOf(LocalDateTime.now())
    );
  }

  private void saveLogStorePolicy(
      LogStorePolicyDTO logStorePolicyDTO, UPRequest up, IoTProduct ioTProduct) {
    List<Object[]> batchArgs = new ArrayList<>();
    
    if (MessageType.PROPERTIES.equals(up.getMessageType()) && up.getProperties() != null) {
      up.getProperties()
          .forEach(
              (key, value) -> {
                if (logStorePolicyDTO.getProperties().containsKey(key)) {
                  AbstractPropertyMetadata propertyOrNull =
                      getDeviceMetadata(ioTProduct.getMetadata()).getPropertyOrNull(key);
                  IoTDevicePropertiesBO ioTDevicePropertiesBO = new IoTDevicePropertiesBO();
                  ioTDevicePropertiesBO.withValue(propertyOrNull, value);
                  
                  IoTDeviceLogMetadataBuilder builder = builder(up);
                  builder.id(IdUtil.getSnowflake().nextId());
                  builder.property(key);
                  builder.content(StrUtil.str(value, CharsetUtil.charset("UTF-8")));
                  builder.ext1(ioTDevicePropertiesBO.getPropertyName());
                  builder.ext2(ioTDevicePropertiesBO.getFormatValue());
                  builder.ext3(ioTDevicePropertiesBO.getSymbol());
                  
                  var metadata = builder.build();
                  batchArgs.add(new Object[]{
                      metadata.getId(),
                      metadata.getIotId(),
                      metadata.getProductKey(),
                      metadata.getDeviceName(),
                      metadata.getDeviceId(),
                      metadata.getMessageType(),
                      metadata.getEvent(),
                      metadata.getProperty(),
                      metadata.getContent(),
                      metadata.getExt1(),
                      metadata.getExt2(),
                      metadata.getExt3(),
                      metadata.getCreateTime() != null ? Timestamp.valueOf(metadata.getCreateTime()) : Timestamp.valueOf(LocalDateTime.now())
                  });
                }
              });
    }
    if (MessageType.EVENT.equals(up.getMessageType())
        && logStorePolicyDTO.getEvent().containsKey(up.getEvent())) {
      IoTDeviceLogMetadataBuilder builder = builder(up);
      builder.id(IdUtil.getSnowflake().nextId());
      builder.event(up.getEvent());
      builder.content(up.getEventName());
      
      var metadata = builder.build();
      batchArgs.add(new Object[]{
          metadata.getId(),
          metadata.getIotId(),
          metadata.getProductKey(),
          metadata.getDeviceName(),
          metadata.getDeviceId(),
          metadata.getMessageType(),
          metadata.getEvent(),
          metadata.getProperty(),
          metadata.getContent(),
          metadata.getExt1(),
          metadata.getExt2(),
          metadata.getExt3(),
          metadata.getCreateTime() != null ? Timestamp.valueOf(metadata.getCreateTime()) : Timestamp.valueOf(LocalDateTime.now())
      });
    }
    
    // 鎵归噺鎻掑叆
    if (!batchArgs.isEmpty()) {
      String sql = "INSERT INTO " + devLogMetaTableName + 
          " (id, iot_id, product_key, device_name, device_id, message_type, " +
          "event, property, content, ext1, ext2, ext3, create_time) " +
          "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
      
      try {
        int[] counts = jdbcTemplate.batchUpdate(sql, batchArgs);
        log.debug("ClickHouse 鎵归噺鎻掑叆鍏冩暟鎹垚鍔燂紝鏁伴噺={}", counts.length);
      } catch (Exception e) {
        log.error("鎵归噺鎻掑叆 ClickHouse 鍏冩暟鎹紓甯?, e);
      }
    }
  }

  @Override
  public PageBean<IoTDeviceLogVO> pageList(LogQuery logQuery) {
    StringBuilder sql = new StringBuilder("SELECT * FROM " + devLogTableName + " WHERE 1=1");
    List<Object> params = new ArrayList<>();
    
    if (StrUtil.isNotBlank(logQuery.getIotId())) {
      sql.append(" AND iot_id = ?");
      params.add(logQuery.getIotId());
    }
    if (StrUtil.isNotBlank(logQuery.getDeviceId())) {
      sql.append(" AND device_id = ?");
      params.add(logQuery.getDeviceId());
    }
    if (StrUtil.isNotBlank(logQuery.getMessageType())) {
      sql.append(" AND message_type = ?");
      params.add(logQuery.getMessageType());
    }
    if (StrUtil.isNotBlank(logQuery.getDeviceName())) {
      sql.append(" AND device_name = ?");
      params.add(logQuery.getDeviceName());
    }
    if (StrUtil.isNotBlank(logQuery.getEvent())) {
      sql.append(" AND event = ?");
      params.add(logQuery.getEvent());
    }
    if (MapUtil.isNotEmpty(logQuery.getParams())
        && ObjectUtil.isNotNull(logQuery.getParams().get("properties"))) {
      sql.append(" AND JSONHas(content,'properties','" + logQuery.getParams().get("properties") + "')=1");
    }
    if (MapUtil.isNotEmpty(logQuery.getParams())
        && ObjectUtil.isNotNull(logQuery.getParams().get("event"))) {
      sql.append(" AND event = ?");
      params.add(logQuery.getParams().get("event"));
    }
    if (MapUtil.isNotEmpty(logQuery.getParams())
        && ObjectUtil.isNotNull(logQuery.getParams().get("beginCreateTime"))) {
      sql.append(" AND create_time >= ?");
      params.add(logQuery.getParams().get("beginCreateTime"));
    }
    if (MapUtil.isNotEmpty(logQuery.getParams())
        && ObjectUtil.isNotNull(logQuery.getParams().get("endCreateTime"))) {
      sql.append(" AND create_time <= ?");
      params.add(logQuery.getParams().get("endCreateTime"));
    }
    sql.append(" ORDER BY create_time DESC");
    
    try {
      // 鏌ヨ鎬绘暟
      String countSql = "SELECT COUNT(*) FROM (" + sql + ")";
      Long total = jdbcTemplate.queryForObject(countSql, Long.class, params.toArray());
      
      // 鍒嗛〉鏌ヨ
      String pageSql = sql + " LIMIT ? OFFSET ?";
      List<Object> pageParams = new ArrayList<>(params);
      int offset = (logQuery.getPageNum() - 1) * logQuery.getPageSize();
      pageParams.add(logQuery.getPageSize());
      pageParams.add(offset);
      
      List<IoTDeviceLogVO> list = jdbcTemplate.query(pageSql, 
          new DeviceLogRowMapper(), pageParams.toArray());
      
      return new PageBean<>(
          list,
          total != null ? total : 0L,
          logQuery.getPageSize(),
          logQuery.getPageNum());

    } catch (Exception e) {
      log.warn("ClickHouse 鏌ヨ鏃ュ織閿欒", e);
      return null;
    }
  }

  @Override
  public IoTDeviceLogVO queryById(LogQuery logQuery) {
    String sql = "SELECT * FROM " + devLogTableName + " WHERE id = ?";
    try {
      return jdbcTemplate.queryForObject(sql, 
          new DeviceLogRowMapper(), logQuery.getId());
    } catch (Exception e) {
      log.warn("ClickHouse 鏍规嵁ID鏌ヨ鏃ュ織閿欒", e);
      return null;
    }
  }

  @Override
  public PageBean<IoTDeviceEvents> queryEventTotal(String productKey, String iotId) {
    List<IoTDeviceEvents> list = selectDevEvents(productKey);
    for (IoTDeviceEvents devEvent : list) {
      String sql = "SELECT COUNT(1) as qty, max(create_time) as create_time " +
          "FROM " + devLogTableName + 
          " WHERE event = ? AND message_type = 'EVENT' AND iot_id = ? " +
          "ORDER BY create_time DESC";
      try {
        Map<String, Object> result = jdbcTemplate.queryForMap(sql, devEvent.getId(), iotId);
        Integer qty = result.get("qty") != null ? ((Number) result.get("qty")).intValue() : 0;
        devEvent.setQty(qty >= 100 ? "99+" : String.valueOf(qty));
        devEvent.setTime(result.get("create_time") != null ? result.get("create_time").toString() : null);
      } catch (Exception e) {
        log.warn("ClickHouse 鏌ヨ浜嬩欢缁熻閿欒", e);
      }
    }
    return new PageBean<>(list, 100L, 1, 100);
  }

  @Override
  public PageBean<IoTDeviceLogMetadataVO> queryLogMeta(LogQuery logQuery) {
    StringBuilder sql = new StringBuilder("SELECT * FROM " + devLogMetaTableName + " WHERE 1=1");
    List<Object> params = new ArrayList<>();
    
    if (StrUtil.isNotBlank(logQuery.getIotId())) {
      sql.append(" AND iot_id = ?");
      params.add(logQuery.getIotId());
    }
    if (StrUtil.isNotBlank(logQuery.getDeviceId())) {
      sql.append(" AND device_id = ?");
      params.add(logQuery.getDeviceId());
    }
    if (StrUtil.isNotBlank(logQuery.getProperty())) {
      sql.append(" AND property = ?");
      params.add(logQuery.getProperty());
    }
    if (StrUtil.isNotBlank(logQuery.getEvent())) {
      sql.append(" AND event = ?");
      params.add(logQuery.getEvent());
    }
    sql.append(" ORDER BY create_time DESC");
    
    try {
      // 鏌ヨ鎬绘暟
      String countSql = "SELECT COUNT(*) FROM (" + sql + ")";
      Long total = jdbcTemplate.queryForObject(countSql, Long.class, params.toArray());
      
      // 鍒嗛〉鏌ヨ
      String pageSql = sql + " LIMIT ? OFFSET ?";
      List<Object> pageParams = new ArrayList<>(params);
      int offset = (logQuery.getPageNum() - 1) * logQuery.getPageSize();
      pageParams.add(logQuery.getPageSize());
      pageParams.add(offset);
      
      List<IoTDeviceLogMetadataVO> list = jdbcTemplate.query(pageSql,
          new DeviceLogMetadataRowMapper(), pageParams.toArray());
      
      return new PageBean<>(
          list,
          total != null ? total : 0L,
          logQuery.getPageSize(),
          logQuery.getPageNum());

    } catch (Exception e) {
      log.warn("ClickHouse 鏌ヨ鍏冩暟鎹棩蹇楅敊璇?, e);
      return null;
    }
  }

  @Override
  public String getPolicy() {
    return storePolicy;
  }

  @Override
  public JSONObject configMetadata() {
    return null;
  }

  /**
   * 璁惧鏃ュ織琛屾槧灏勫櫒
   */
  private static class DeviceLogRowMapper implements RowMapper<IoTDeviceLogVO> {
    @Override
    public IoTDeviceLogVO mapRow(ResultSet rs, int rowNum) throws SQLException {
      IoTDeviceLogVO vo = new IoTDeviceLogVO();
      vo.setId(rs.getLong("id"));
      vo.setIotId(rs.getString("iot_id"));
      vo.setDeviceId(rs.getString("device_id"));
      vo.setProductKey(rs.getString("product_key"));
      vo.setDeviceName(rs.getString("device_name"));
      vo.setMessageType(rs.getString("message_type"));
      vo.setCommandId(rs.getString("command_id"));
      vo.setCommandStatus(rs.getObject("command_status") != null ? rs.getInt("command_status") : null);
      vo.setEvent(rs.getString("event"));
      vo.setContent(rs.getString("content"));
      vo.setPoint(rs.getString("point"));
      Timestamp createTime = rs.getTimestamp("create_time");
      if (createTime != null) {
        vo.setCreateTime(createTime.toLocalDateTime());
      }
      return vo;
    }
  }

  /**
   * 璁惧鏃ュ織鍏冩暟鎹鏄犲皠鍣?   */
  private static class DeviceLogMetadataRowMapper implements RowMapper<IoTDeviceLogMetadataVO> {
    @Override
    public IoTDeviceLogMetadataVO mapRow(ResultSet rs, int rowNum) throws SQLException {
      IoTDeviceLogMetadataVO vo = new IoTDeviceLogMetadataVO();
      // id 瀛楁鍦?VO 涓娉ㄩ噴鎺変簡锛屼笉闇€瑕佽缃?      vo.setIotId(rs.getString("iot_id"));
      vo.setProductKey(rs.getString("product_key"));
      vo.setDeviceName(rs.getString("device_name"));
      vo.setDeviceId(rs.getString("device_id"));
      vo.setMessageType(rs.getString("message_type"));
      vo.setEvent(rs.getString("event"));
      vo.setProperty(rs.getString("property"));
      vo.setContent(rs.getString("content"));
      vo.setExt1(rs.getString("ext1"));
      vo.setExt2(rs.getString("ext2"));
      vo.setExt3(rs.getString("ext3"));
      Timestamp createTime = rs.getTimestamp("create_time");
      if (createTime != null) {
        vo.setCreateTime(createTime.toLocalDateTime());
      }
      return vo;
    }
  }
}

