package liexiot.web.ide.debug.plugins.core.config;

import liexiot.web.ide.debug.plugins.core.web.RequestHandler;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;

/**
 * liexiot.ide.debug閰嶇疆淇℃伅
 *
 * @author mxd
 */
@ConfigurationProperties(prefix = "liexiot.ide.debug")
public class MagicAPIProperties {

  /** 鐗堟湰鍙?*/
  private final String version = RequestHandler.class.getPackage().getImplementationVersion();

  /** web椤甸潰鍏ュ彛 */
  private String web;

  /** 鎺ュ彛璺緞鍓嶇紑 */
  private String prefix;

  /** 鎵撳嵃banner */
  private boolean banner = true;

  /** 鏄惁鎶涘嚭寮傚父 */
  private boolean throwException = false;

  /**
   * 鑷姩瀵煎叆鐨勬ā鍧?澶氫釜鐢?,"鍒嗛殧
   *
   * @since 0.3.2
   */
  private String autoImportModule = "db";

  /**
   * 鍙嚜鍔ㄥ鍏ョ殑鍖咃紙鐩墠鍙敮鎸佷互.*缁撳熬鐨勯€氶厤绗︼級锛屽涓敤","鍒嗛殧
   *
   * @since 0.4.0
   */
  private String autoImportPackage;

  /**
   * 鏄惁鍏佽瑕嗙洊搴旂敤鎺ュ彛锛岄粯璁や负false
   *
   * @since 0.4.0
   */
  private boolean allowOverride = false;

  /**
   * SQL鍒楀悕杞崲
   *
   * @since 0.5.0
   */
  private String sqlColumnCase = "default";

  /**
   * 绾跨▼鏍稿績鏁帮紝闇€瑕?0锛?=0鏃堕噰鐢ㄩ粯璁ら厤缃紝鍗矯PU鏍稿績鏁?* 2
   *
   * @since 0.4.5
   */
  private int threadPoolExecutorSize = 0;

  /**
   * 缂栬緫鍣ㄩ厤缃枃浠惰矾寰?js)
   *
   * @since 0.6.1
   */
  private String editorConfig;

  /**
   * 鏄惁鍚敤璺ㄥ煙鏀寔
   *
   * @since 1.0.0
   */
  private boolean supportCrossDomain = true;

  /**
   * JSON鍝嶅簲缁撴瀯琛ㄨ揪寮?   *
   * @since 1.0.0
   */
  private String response;

  /**
   * 杩滅▼鎺ㄩ€佹椂鐨勭閽ワ紝鏈厤缃垯涓嶅紑鍚?   *
   * @since 1.2.1
   */
  private String secretKey;

  /**
   * 杩滅▼鎺ㄩ€佺殑璺緞锛岄粯璁や负/_magic-api-sync
   *
   * @since 1.2.1
   */
  private String pushPath = "/_magic-api-sync";

  /** 鍚姩瀹屾垚涔嬪悗鎵撳嵃鍦板潃 */
  private boolean showUrl = true;

  /**
   * 鏄惁瑕佹墦鍗癝QL
   *
   * @since 1.5.0
   */
  private boolean showSql = true;

  /** 鎻掍欢寮€鍏?- 璁剧疆涓簍rue鏃跺惎鐢ㄦ彃浠?*/
  private boolean enabled = true;

  public boolean isEnabled() {
    return enabled;
  }

  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }

  /**
   * 璇锋眰鍙傛暟鏃ユ湡鏍煎紡
   *
   * @since 1.5.2
   */
  private String[] datePattern =
      new String[] {"yyyy-MM-dd", "yyyy-MM-dd HH:mm:ss", "yyyyMMddHHmmss", "yyyyMMdd"};

  /**
   * 缂栬瘧缂撳瓨瀹归噺
   *
   * @since 1.5.3
   */
  private int compileCacheSize = 500;

  /**
   * 鏄惁鎸佷箙鍖栦繚瀛楻esponseBody
   *
   * @since 1.5.3
   */
  private boolean persistenceResponseBody = true;

  /** 瀹炰緥ID锛岄泦缇ょ幆澧冧笅锛岃淇濊瘉姣忓彴鏈哄櫒涓嶅悓銆傞粯璁ゅ惎鍔ㄥ悗闅忔満鐢熸垚uuid */
  private String instanceId = UUID.randomUUID().toString();

  @NestedConfigurationProperty private Security security = new Security();

  @NestedConfigurationProperty private Page page = new Page();

  @NestedConfigurationProperty private Cache cache = new Cache();

  @NestedConfigurationProperty private Debug debug = new Debug();

  @NestedConfigurationProperty private Resource resource = new Resource();

  @NestedConfigurationProperty private ResponseCode responseCode = new ResponseCode();

  @NestedConfigurationProperty private Crud crud = new Crud();

  @NestedConfigurationProperty private Backup backup = new Backup();

  public String getWeb() {
    if (StringUtils.isBlank(web)) {
      return null;
    }
    if (web.endsWith("/**")) {
      return web.substring(0, web.length() - 3);
    }
    if (web.endsWith("/*")) {
      return web.substring(0, web.length() - 2);
    }
    if (web.endsWith("/")) {
      return web.substring(0, web.length() - 1);
    }
    return web;
  }

  public void setWeb(String web) {
    this.web = web;
  }

  public String getSqlColumnCase() {
    return sqlColumnCase;
  }

  public void setSqlColumnCase(String sqlColumnCase) {
    this.sqlColumnCase = sqlColumnCase;
  }

  public boolean isBanner() {
    return banner;
  }

  public void setBanner(boolean banner) {
    this.banner = banner;
  }

  public List<String> getAutoImportModuleList() {
    return Arrays.asList(autoImportModule.replaceAll("\\s", "").split(","));
  }

  public List<String> getAutoImportPackageList() {
    if (autoImportPackage == null) {
      return Collections.emptyList();
    }
    return Arrays.asList(autoImportPackage.replaceAll("\\s", "").split(","));
  }

  public String getVersion() {
    return version;
  }

  public String getPrefix() {
    return prefix;
  }

  public void setPrefix(String prefix) {
    this.prefix = prefix;
  }

  public boolean isThrowException() {
    return throwException;
  }

  public void setThrowException(boolean throwException) {
    this.throwException = throwException;
  }

  public String getAutoImportModule() {
    return autoImportModule;
  }

  public void setAutoImportModule(String autoImportModule) {
    this.autoImportModule = autoImportModule;
  }

  public String getAutoImportPackage() {
    return autoImportPackage;
  }

  public void setAutoImportPackage(String autoImportPackage) {
    this.autoImportPackage = autoImportPackage;
  }

  public boolean isAllowOverride() {
    return allowOverride;
  }

  public void setAllowOverride(boolean allowOverride) {
    this.allowOverride = allowOverride;
  }

  public int getThreadPoolExecutorSize() {
    return threadPoolExecutorSize;
  }

  public void setThreadPoolExecutorSize(int threadPoolExecutorSize) {
    this.threadPoolExecutorSize = threadPoolExecutorSize;
  }

  public String getEditorConfig() {
    return editorConfig;
  }

  public void setEditorConfig(String editorConfig) {
    this.editorConfig = editorConfig;
  }

  public boolean isSupportCrossDomain() {
    return supportCrossDomain;
  }

  public void setSupportCrossDomain(boolean supportCrossDomain) {
    this.supportCrossDomain = supportCrossDomain;
  }

  public String getResponse() {
    return response;
  }

  public void setResponse(String response) {
    this.response = response;
  }

  public String getSecretKey() {
    return secretKey;
  }

  public void setSecretKey(String secretKey) {
    this.secretKey = secretKey;
  }

  public String getPushPath() {
    return pushPath;
  }

  public void setPushPath(String pushPath) {
    this.pushPath = pushPath;
  }

  public boolean isShowUrl() {
    return showUrl;
  }

  public void setShowUrl(boolean showUrl) {
    this.showUrl = showUrl;
  }

  public boolean isShowSql() {
    return showSql;
  }

  public void setShowSql(boolean showSql) {
    this.showSql = showSql;
  }

  public String[] getDatePattern() {
    return datePattern;
  }

  public void setDatePattern(String[] datePattern) {
    this.datePattern = datePattern;
  }

  public int getCompileCacheSize() {
    return compileCacheSize;
  }

  public void setCompileCacheSize(int compileCacheSize) {
    this.compileCacheSize = compileCacheSize;
  }

  public boolean isPersistenceResponseBody() {
    return persistenceResponseBody;
  }

  public void setPersistenceResponseBody(boolean persistenceResponseBody) {
    this.persistenceResponseBody = persistenceResponseBody;
  }

  public String getInstanceId() {
    return instanceId;
  }

  public void setInstanceId(String instanceId) {
    this.instanceId = instanceId;
  }

  public Security getSecurity() {
    return security;
  }

  public void setSecurity(Security security) {
    this.security = security;
  }

  public Page getPage() {
    return page;
  }

  public void setPage(Page page) {
    this.page = page;
  }

  public Cache getCache() {
    return cache;
  }

  public void setCache(Cache cache) {
    this.cache = cache;
  }

  public Debug getDebug() {
    return debug;
  }

  public void setDebug(Debug debug) {
    this.debug = debug;
  }

  public Resource getResource() {
    return resource;
  }

  public void setResource(Resource resource) {
    this.resource = resource;
  }

  public ResponseCode getResponseCode() {
    return responseCode;
  }

  public void setResponseCode(ResponseCode responseCode) {
    this.responseCode = responseCode;
  }

  public Crud getCrud() {
    return crud;
  }

  public void setCrud(Crud crud) {
    this.crud = crud;
  }

  public Backup getBackup() {
    return backup;
  }

  public void setBackup(Backup backup) {
    this.backup = backup;
  }
}

