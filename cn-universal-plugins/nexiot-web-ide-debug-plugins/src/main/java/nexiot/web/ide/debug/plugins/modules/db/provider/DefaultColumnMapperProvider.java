package liexiot.web.ide.debug.plugins.modules.db.provider;

/**
 * 榛樿鍛藉悕锛堜繚鎸佸師鏍凤級
 *
 * @author mxd
 */
public class DefaultColumnMapperProvider implements ColumnMapperProvider {

  @Override
  public String name() {
    return "default";
  }

  @Override
  public String mapping(String columnName) {
    return columnName;
  }
}

