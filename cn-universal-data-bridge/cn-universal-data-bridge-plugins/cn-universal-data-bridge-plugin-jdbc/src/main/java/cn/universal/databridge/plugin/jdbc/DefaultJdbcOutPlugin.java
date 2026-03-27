package cn.universal.databridge.plugin.jdbc;

import cn.universal.databridge.entity.DataBridgeConfig;
import cn.universal.databridge.entity.PluginInfo;
import cn.universal.databridge.entity.ResourceConnection;
import cn.universal.databridge.plugin.AbstractDataOutputPlugin;
import cn.universal.databridge.plugin.SourceScope;
import cn.universal.databridge.util.DataBridgeConnectionManager;
import cn.universal.databridge.util.SqlValueConverter;
import cn.universal.persistence.base.BaseUPRequest;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** 榛樿JDBC鏁版嵁妗ユ帴鎻掍欢 - 杈撳嚭鏂瑰悜锛堜紭鍖栫増锛?*/
@Component("defaultJdbcOutPlugin")
@ConditionalOnMissingBean(name = "jdbcOutPlugin")
@Slf4j
public class DefaultJdbcOutPlugin extends AbstractDataOutputPlugin {

  // 鏁版嵁妗ユ帴杩炴帴姹犵鐞嗗櫒 - 鐙珛绠＄悊锛岄伩鍏嶄笌妗嗘灦鍐茬獊
  private final DataBridgeConnectionManager connectionManager = new DataBridgeConnectionManager();

  @Override
  public PluginInfo getPluginInfo() {
    return PluginInfo.builder()
        .name("榛樿JDBC鏁版嵁妗ユ帴鎻掍欢")
        .version("2.1.0") // 鍗囩骇鐗堟湰鍙?        .description("榛樿鐨凧DBC鏁版嵁妗ユ帴瀹炵幇锛屾敮鎸佸畨鍏ㄧ殑妯℃澘鍙橀噺鏇挎崲")
        .author("gitee.com/LiexIoT")
        .pluginType("JDBC")
        .supportedResourceTypes(List.of("MYSQL", "POSTGRESQL", "H2", "ORACLE", "SQLSERVER"))
        .dataDirection(PluginInfo.DataDirection.OUTPUT)
        .category("鏁版嵁搴?)
        .icon("database")
        .build();
  }

  @Override
  public Boolean testConnection(ResourceConnection connection) {
    try {
      DataSource dataSource = connectionManager.getOrCreateDataSource(connection);
      try (Connection conn = dataSource.getConnection()) {
        return conn.isValid(5);
      }
    } catch (Exception e) {
      log.error("JDBC杩炴帴娴嬭瘯澶辫触: {}", e.getMessage(), e);
      return false;
    }
  }

  @Override
  public Boolean validateConfig(DataBridgeConfig config) {
    if (config == null) {
      return false;
    }
    // 楠岃瘉妯℃澘涓殑鍗犱綅绗︽牸寮忥紙鍙€夛紝澧炲己鍋ュ．鎬э級
    if (config.getTemplate() != null
        && config.getTemplate().contains(LEFT_PLACEHOLDER_PREFIX)
        && !config.getTemplate().contains(RIGHT_PLACEHOLDER_SUFFIX)) {
      log.error("妯℃澘涓瓨鍦ㄦ湭闂悎鐨勫崰浣嶇: {}", config.getTemplate());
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
      DataSource dataSource = connectionManager.getOrCreateDataSource(connection);
      JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);

      List<String> sqlList = generateExecutableSqlList(processedData, config);

      if (sqlList.size() > 1) {
        jdbcTemplate.batchUpdate(sqlList.toArray(new String[0]));
      } else if (sqlList.size() == 1) {
        jdbcTemplate.update(sqlList.get(0));
      }

    } catch (Exception e) {
      log.error("澶勭悊Magic鑴氭湰杩斿洖鏁版嵁澶辫触: {}", e.getMessage());
      throw new RuntimeException("澶勭悊Magic鑴氭湰杩斿洖鏁版嵁澶辫触: " + e.getMessage(), e);
    }
  }

  @Override
  protected void processTemplateResult(
      String templateResult,
      BaseUPRequest request,
      DataBridgeConfig config,
      ResourceConnection connection) {
    try {
      javax.sql.DataSource dataSource = connectionManager.getOrCreateDataSource(connection);
      org.springframework.jdbc.core.JdbcTemplate jdbcTemplate = new org.springframework.jdbc.core.JdbcTemplate(dataSource);

      // 鏋勫缓鍙橀噺骞惰繘琛屽弬鏁板寲妯℃澘瑙ｆ瀽锛堥伩鍏嶅紩鍙烽棶棰橈紝鍏煎澶氭柟瑷€锛?      java.util.Map<String, Object> variables = buildTemplateVariables(request, parseConfig(config));
      cn.universal.databridge.engine.ParamTemplateEngine engine = new cn.universal.databridge.engine.ParamTemplateEngine();
      cn.universal.databridge.engine.SqlDialectAdapter adapter = getAdapter(connection.getType());
      cn.universal.databridge.engine.ParamSql ps = engine.process(config.getTemplate(), variables, adapter);

      jdbcTemplate.update(ps.getSql(), ps.getParams().toArray());
    } catch (Exception e) {
      log.error("鎵цSQL澶辫触: {} - {}", templateResult, e.getMessage());
      connectionManager.removeDataSource(connection);
      throw new RuntimeException("SQL鎵ц澶辫触: " + e.getMessage(), e);
    }
  }

  private cn.universal.databridge.engine.SqlDialectAdapter getAdapter(cn.universal.databridge.entity.ResourceConnection.ResourceType type) {
    switch (type) {
      case MYSQL:
      case H2:
        return new cn.universal.databridge.engine.dialect.MySqlDialectAdapter();
      case POSTGRESQL:
        return new cn.universal.databridge.engine.dialect.PostgresDialectAdapter();
      case ORACLE:
        return new cn.universal.databridge.engine.dialect.OracleDialectAdapter();
      case SQLSERVER:
        return new cn.universal.databridge.engine.dialect.SqlServerDialectAdapter();
      default:
        return new cn.universal.databridge.engine.dialect.MySqlDialectAdapter();
    }
  }

  private List<String> generateExecutableSqlList(Object processedData, DataBridgeConfig config) {
    List<String> sqlList = new ArrayList<>();

    try {
      if (processedData instanceof String) {
        sqlList.add((String) processedData);
      } else if (processedData instanceof List) {
        @SuppressWarnings("unchecked")
        List<Object> dataList = (List<Object>) processedData;
        for (Object item : dataList) {
          if (item instanceof String) {
            sqlList.add((String) item);
          } else if (item instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> dataMap = (Map<String, Object>) item;
            sqlList.add(processTemplate(config.getTemplate(), dataMap));
          }
        }
      } else if (processedData instanceof Map) {
        @SuppressWarnings("unchecked")
        Map<String, Object> dataMap = (Map<String, Object>) processedData;
        sqlList.add(processTemplate(config.getTemplate(), dataMap));
      } else {
        log.warn(
            "Magic鑴氭湰杩斿洖鐨勬暟鎹被鍨嬩笉鏀寔: {}",
            processedData != null ? processedData.getClass().getSimpleName() : "null");
      }

    } catch (Exception e) {
      log.error("澶勭悊Magic鑴氭湰杩斿洖鏁版嵁澶辫触: {}", e.getMessage());
      throw new RuntimeException("澶勭悊Magic鑴氭湰杩斿洖鏁版嵁澶辫触: " + e.getMessage(), e);
    }

    return sqlList;
  }

  // 浣跨敤姝ｅ垯琛ㄨ揪寮忓尮閰嶆墍鏈?#{...} 鍗犱綅绗︼紝鏀寔宓屽灞炴€?  // 鏅鸿兘澶勭悊寮曞彿锛屽吋瀹筂ySQL鍜孭ostgreSQL
  protected String processTemplate(String template, Map<String, Object> variables) {
    if (template == null || template.trim().isEmpty()) {
      log.warn("妯℃澘涓虹┖锛屾棤娉曞鐞?);
      return "";
    }
    String result = template;
    java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("#\\{([a-zA-Z0-9_.]+)\\}");
    java.util.regex.Matcher matcher = pattern.matcher(template);
    StringBuffer sb = new StringBuffer();
    while (matcher.find()) {
      String paramPath = matcher.group(1); // 鑾峰彇鍙橀噺璺緞锛屽 "properties.csq"
      Object value = getNestedValue(variables, paramPath);
      
      // 妫€娴嬪崰浣嶇鍦ㄦā鏉夸腑鐨勪笂涓嬫枃锛屽垽鏂槸鍚﹀凡缁忓湪寮曞彿鍐?      int start = matcher.start();
      int end = matcher.end();
      boolean inSingleQuotes = isInQuotes(template, start, end, '\'');
      boolean inDoubleQuotes = isInQuotes(template, start, end, '"');
      
      String sqlValue;
      if (inSingleQuotes) {
        // 濡傛灉宸茬粡鍦ㄥ崟寮曞彿鍐咃紝鍙浛鎹㈠€硷紝涓嶆坊鍔犲紩鍙凤紝浣嗛渶瑕佽浆涔夊崟寮曞彿
        sqlValue = convertValueForQuotedContext(value, true);
      } else if (inDoubleQuotes) {
        // 濡傛灉宸茬粡鍦ㄥ弻寮曞彿鍐咃紝鍙浛鎹㈠€硷紝涓嶆坊鍔犲紩鍙凤紝浣嗛渶瑕佽浆涔夊弻寮曞彿
        sqlValue = convertValueForQuotedContext(value, false);
      } else {
        // 濡傛灉涓嶅湪寮曞彿鍐咃紝浣跨敤鏍囧噯鐨凷QL鍊艰浆鎹紙娣诲姞寮曞彿锛?        sqlValue = SqlValueConverter.convertToSqlValue(value);
      }
      
      matcher.appendReplacement(sb, java.util.regex.Matcher.quoteReplacement(sqlValue));
    }
    matcher.appendTail(sb);
    result = sb.toString();

    return result;
  }

  /**
   * 妫€娴嬪崰浣嶇鏄惁鍦ㄥ紩鍙峰唴
   * @param template 妯℃澘瀛楃涓?   * @param start 鍗犱綅绗﹀紑濮嬩綅缃?   * @param end 鍗犱綅绗︾粨鏉熶綅缃?   * @param quoteChar 寮曞彿瀛楃锛? 鎴?"锛?   * @return 鏄惁鍦ㄥ紩鍙峰唴
   */
  private boolean isInQuotes(String template, int start, int end, char quoteChar) {
    // 鍚戝墠鏌ユ壘鏈€杩戠殑鏈浆涔夊紩鍙?    int quoteBefore = -1;
    for (int i = start - 1; i >= 0; i--) {
      if (template.charAt(i) == quoteChar) {
        // 妫€鏌ユ槸鍚﹁杞箟锛堣€冭檻杩炵画鐨勫弽鏂滄潬锛?        int backslashCount = 0;
        for (int j = i - 1; j >= 0 && template.charAt(j) == '\\'; j--) {
          backslashCount++;
        }
        // 濡傛灉鍙嶆枩鏉犳暟閲忔槸鍋舵暟锛岃鏄庡紩鍙锋湭琚浆涔?        if (backslashCount % 2 == 0) {
          quoteBefore = i;
          break;
        }
      }
    }
    
    if (quoteBefore == -1) {
      return false;
    }
    
    // 鍚戝悗鏌ユ壘鍖归厤鐨勬湭杞箟寮曞彿
    int quoteAfter = -1;
    for (int i = end; i < template.length(); i++) {
      if (template.charAt(i) == quoteChar) {
        // 妫€鏌ユ槸鍚﹁杞箟
        int backslashCount = 0;
        for (int j = i - 1; j >= 0 && template.charAt(j) == '\\'; j--) {
          backslashCount++;
        }
        // 濡傛灉鍙嶆枩鏉犳暟閲忔槸鍋舵暟锛岃鏄庡紩鍙锋湭琚浆涔?        if (backslashCount % 2 == 0) {
          quoteAfter = i;
          break;
        }
      }
    }
    
    // 濡傛灉鎵惧埌浜嗗尮閰嶇殑寮曞彿瀵癸紝璇存槑鍦ㄥ紩鍙峰唴
    return quoteAfter != -1 && quoteBefore < start && quoteAfter >= end;
  }

  /**
   * 涓哄凡鍦ㄥ紩鍙峰唴鐨勪笂涓嬫枃杞崲鍊?   * @param value 瑕佽浆鎹㈢殑鍊?   * @param isSingleQuote 鏄惁鏄崟寮曞彿涓婁笅鏂?   * @return 杞崲鍚庣殑鍊硷紙涓嶅寘鍚紩鍙凤紝浣嗗凡杞箟锛?   */
  private String convertValueForQuotedContext(Object value, boolean isSingleQuote) {
    if (value == null) {
      return "NULL";
    }
    
    String quoteChar = isSingleQuote ? "'" : "\"";
    String escapeChar = isSingleQuote ? "''" : "\\\"";
    
    if (value instanceof String) {
      String strValue = (String) value;
      // 杞箟寮曞彿
      return strValue.replace(quoteChar, escapeChar);
    } else if (value instanceof Number || value instanceof Boolean) {
      // 鏁板瓧鍜屽竷灏旂被鍨嬬洿鎺ヨ浆鎹?      return value.toString();
    } else if (value instanceof java.util.Date) {
      // 鏃ユ湡绫诲瀷杞崲涓篠QL鏍囧噯鏍煎紡
      return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(value);
    } else {
      // 鍏朵粬绫诲瀷锛氳浆涓篔SON瀛楃涓插苟杞箟寮曞彿
      String jsonValue = cn.hutool.json.JSONUtil.toJsonStr(value);
      return jsonValue.replace(quoteChar, escapeChar);
    }
  }


}

