package liexiot.web.ide.debug.plugins.core.config;

import liexiot.web.ide.debug.plugins.backup.service.MagicBackupService;
import liexiot.web.ide.debug.plugins.core.interceptor.AuthorizationInterceptor;
import liexiot.web.ide.debug.plugins.core.interceptor.RequestInterceptor;
import liexiot.web.ide.debug.plugins.core.interceptor.ResultProvider;
import liexiot.web.ide.debug.plugins.core.model.MagicEntity;
import liexiot.web.ide.debug.plugins.core.resource.Resource;
import liexiot.web.ide.debug.plugins.core.service.MagicAPIService;
import liexiot.web.ide.debug.plugins.core.service.MagicDynamicRegistry;
import liexiot.web.ide.debug.plugins.core.service.MagicNotifyService;
import liexiot.web.ide.debug.plugins.core.service.MagicResourceService;
import liexiot.web.ide.debug.plugins.core.web.RequestHandler;
import liexiot.web.ide.debug.plugins.datasource.model.MagicDynamicDataSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.springframework.http.converter.HttpMessageConverter;

public class MagicConfiguration {

  /** 鎷︽埅鍣?*/
  private final List<RequestInterceptor> requestInterceptors = new ArrayList<>();

  /** 缂栬緫鍣ㄩ厤缃枃浠?*/
  private String editorConfig;

  private MagicAPIService magicAPIService;

  private MagicDynamicDataSource magicDynamicDataSource;

  /** 璇锋眰鍑洪敊鏃讹紝鏄惁鎶涘嚭寮傚父 */
  private boolean throwException = false;

  /** 缁撴灉澶勭悊鍣?*/
  private ResultProvider resultProvider;

  private MagicNotifyService magicNotifyService;

  private String instanceId;

  private Resource workspace;

  private List<HttpMessageConverter<?>> httpMessageConverters = new ArrayList<>();

  private AuthorizationInterceptor authorizationInterceptor;

  private MagicBackupService magicBackupService;

  private static MagicResourceService magicResourceService;

  private List<MagicDynamicRegistry<? extends MagicEntity>> magicDynamicRegistries;

  /** debug 瓒呮椂鏃堕棿 */
  private int debugTimeout;

  private boolean enableWeb = false;

  public void addRequestInterceptor(RequestInterceptor requestInterceptor) {
    this.requestInterceptors.add(requestInterceptor);
  }

  public AuthorizationInterceptor getAuthorizationInterceptor() {
    return authorizationInterceptor;
  }

  public void setAuthorizationInterceptor(AuthorizationInterceptor authorizationInterceptor) {
    this.authorizationInterceptor = authorizationInterceptor;
  }

  public List<RequestInterceptor> getRequestInterceptors() {
    return requestInterceptors;
  }

  public boolean isThrowException() {
    return throwException;
  }

  public void setThrowException(boolean throwException) {
    this.throwException = throwException;
  }

  public ResultProvider getResultProvider() {
    return resultProvider;
  }

  public void setResultProvider(ResultProvider resultProvider) {
    this.resultProvider = resultProvider;
  }

  public List<HttpMessageConverter<?>> getHttpMessageConverters() {
    return httpMessageConverters;
  }

  public void setHttpMessageConverters(List<HttpMessageConverter<?>> httpMessageConverters) {
    this.httpMessageConverters = httpMessageConverters;
  }

  public int getDebugTimeout() {
    return debugTimeout;
  }

  public void setDebugTimeout(int debugTimeout) {
    this.debugTimeout = debugTimeout;
  }

  public boolean isEnableWeb() {
    return enableWeb;
  }

  public void setEnableWeb(boolean enableWeb) {
    this.enableWeb = enableWeb;
  }

  public String getEditorConfig() {
    return editorConfig;
  }

  public void setEditorConfig(String editorConfig) {
    this.editorConfig = editorConfig;
  }

  public Resource getWorkspace() {
    return workspace;
  }

  public void setWorkspace(Resource workspace) {
    this.workspace = workspace;
  }

  public MagicAPIService getMagicAPIService() {
    return magicAPIService;
  }

  public void setMagicAPIService(MagicAPIService magicAPIService) {
    this.magicAPIService = magicAPIService;
  }

  public MagicNotifyService getMagicNotifyService() {
    return magicNotifyService;
  }

  public void setMagicNotifyService(MagicNotifyService magicNotifyService) {
    this.magicNotifyService = magicNotifyService;
  }

  public String getInstanceId() {
    return instanceId;
  }

  public void setInstanceId(String instanceId) {
    this.instanceId = instanceId;
  }

  public MagicBackupService getMagicBackupService() {
    return magicBackupService;
  }

  public void setMagicBackupService(MagicBackupService magicBackupService) {
    this.magicBackupService = magicBackupService;
  }

  public MagicDynamicDataSource getMagicDynamicDataSource() {
    return magicDynamicDataSource;
  }

  public void setMagicDynamicDataSource(MagicDynamicDataSource magicDynamicDataSource) {
    this.magicDynamicDataSource = magicDynamicDataSource;
  }

  public static MagicResourceService getMagicResourceService() {
    return MagicConfiguration.magicResourceService;
  }

  public void setMagicResourceService(MagicResourceService magicResourceService) {
    MagicConfiguration.magicResourceService = magicResourceService;
  }

  public List<MagicDynamicRegistry<? extends MagicEntity>> getMagicDynamicRegistries() {
    return magicDynamicRegistries;
  }

  public void setMagicDynamicRegistries(
      List<MagicDynamicRegistry<? extends MagicEntity>> magicDynamicRegistries) {
    this.magicDynamicRegistries = magicDynamicRegistries;
  }

  /** 鎵撳嵃banner */
  public void printBanner(List<String> plugins) {
    System.out.println("  __  __                _           _     ____  ___ ");
    System.out.println(" |  \\/  |  __ _   __ _ (_)  ___    / \\   |  _ \\|_ _|");
    System.out.println(" | |\\/| | / _` | / _` || | / __|  / _ \\  | |_) || | ");
    System.out.println(" | |  | || (_| || (_| || || (__  / ___ \\ |  __/ | | ");
    System.out.println(" |_|  |_| \\__,_| \\__, ||_| \\___|/_/   \\_\\|_|   |___|");
    System.out.println(
        "                  |___/                        "
            + Objects.toString(RequestHandler.class.getPackage().getImplementationVersion(), ""));
    if (!plugins.isEmpty()) {
      System.out.println("闆嗘垚鎻掍欢锛?);
      plugins.stream().peek(it -> System.out.print("- ")).forEach(System.out::println);
    }
  }
}

