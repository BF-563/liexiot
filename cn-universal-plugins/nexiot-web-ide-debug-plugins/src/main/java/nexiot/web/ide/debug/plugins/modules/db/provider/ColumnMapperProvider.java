package liexiot.web.ide.debug.plugins.modules.db.provider;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import org.springframework.jdbc.core.ColumnMapRowMapper;

/**
 * 鍒楀悕杞崲鎺ュ彛
 *
 * @author mxd
 */
public interface ColumnMapperProvider {

  /**
   * 鑾峰彇杞崲鍣ㄥ悕绉?   *
   * @return 杞崲鍣ㄥ悕绉?   */
  String name();

  /**
   * 杞崲鏂规硶
   *
   * @param columnName 鍒楀悕
   * @return 杞崲鍚庣殑鏂规硶
   */
  String mapping(String columnName);

  /**
   * 鍙嶅悜杞崲
   *
   * @param name 杞崲鍚庣殑鍊?   * @return 鍒楀悕
   */
  default String unmapping(String name) {
    return name;
  }

  /**
   * 鑾峰彇 RowMapColumnMapper
   *
   * @return RowMapColumnMapper
   */
  default Function<String, String> getRowMapColumnMapper() {
    return this::unmapping;
  }

  /**
   * 鑾峰彇 ColumnMapRowMapper
   *
   * @return ColumnMapRowMapper
   */
  default ColumnMapRowMapper getColumnMapRowMapper() {
    return new ColumnMapRowMapper() {
      @Override
      protected Map<String, Object> createColumnMap(int columnCount) {
        return new LinkedHashMap<>(columnCount);
      }

      @Override
      protected String getColumnKey(String columnName) {
        return mapping(columnName);
      }
    };
  }
}

