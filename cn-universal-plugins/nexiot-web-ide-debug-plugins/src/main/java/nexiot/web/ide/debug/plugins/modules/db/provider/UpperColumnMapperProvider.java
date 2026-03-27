package liexiot.web.ide.debug.plugins.modules.db.provider;

/**
 * 鍏ㄥぇ鍐欏懡鍚? *
 * @author mxd
 */
public class UpperColumnMapperProvider implements ColumnMapperProvider {

  @Override
  public String name() {
    return "upper";
  }

  @Override
  public String mapping(String columnName) {
    return columnName == null ? null : columnName.toUpperCase();
  }
}

