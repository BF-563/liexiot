package liexiot.web.ide.debug.plugins.core.model;

/**
 * 璺緞鍙橀噺淇℃伅
 *
 * @author mxd
 */
public class Path extends BaseDefinition {

  public Path() {}

  public Path(String name, String value) {
    super(name, value);
  }

  @Override
  public boolean isRequired() {
    return true;
  }
}

