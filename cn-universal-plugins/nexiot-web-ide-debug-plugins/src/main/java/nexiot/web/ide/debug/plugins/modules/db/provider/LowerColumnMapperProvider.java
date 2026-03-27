package liexiot.web.ide.debug.plugins.modules.db.provider;

/**
 * 鍏ㄥ皬鍐欏懡鍚? *
 * @author mxd
 */
public class LowerColumnMapperProvider implements ColumnMapperProvider {

  @Override
  public String name() {
    return "lower";
  }

  @Override
  public String mapping(String columnName) {
    return columnName == null ? null : columnName.toLowerCase();
  }
}

