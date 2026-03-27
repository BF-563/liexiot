package liexiot.web.ide.debug.plugins.core.model;

public class Plugin {

  /** 鎻掍欢鍚?*/
  private final String name;

  /** js鍏ㄥ眬鍙橀噺鍚?*/
  private String globalName;

  /** js鏂囦欢鍚?*/
  private String javascriptFilename;

  public Plugin(String name, String globalName, String javascriptFilename) {
    this.name = name;
    this.globalName = globalName;
    this.javascriptFilename = javascriptFilename;
  }

  public Plugin(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  public String getJavascriptFilename() {
    return javascriptFilename;
  }

  public String getGlobalName() {
    return globalName;
  }
}

