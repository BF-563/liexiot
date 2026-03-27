package liexiot.web.ide.debug.plugins.starter;

import liexiot.web.ide.debug.plugins.core.resource.Resource;
import cn.universal.core.engine.MagicResourceLoader;
import cn.universal.core.engine.MagicScript;
import cn.universal.core.engine.MagicScriptEngine;
import cn.universal.core.engine.exception.MagicScriptRuntimeException;
import cn.universal.core.engine.functions.DynamicModuleImport;
import cn.universal.core.engine.functions.ExtensionMethod;
import cn.universal.core.engine.parsing.ast.statement.AsyncCall;
import cn.universal.core.engine.reflection.JavaReflection;
import liexiot.web.ide.debug.plugins.backup.service.MagicBackupService;
import liexiot.web.ide.debug.plugins.backup.service.MagicDatabaseBackupService;
import liexiot.web.ide.debug.plugins.backup.web.MagicBackupController;
import liexiot.web.ide.debug.plugins.core.annotation.MagicModule;
import liexiot.web.ide.debug.plugins.core.config.Backup;
import liexiot.web.ide.debug.plugins.core.config.Constants;
import liexiot.web.ide.debug.plugins.core.config.MagicAPIProperties;
import liexiot.web.ide.debug.plugins.core.config.MagicConfiguration;
import liexiot.web.ide.debug.plugins.core.config.MagicFunction;
import liexiot.web.ide.debug.plugins.core.config.MagicPluginConfiguration;
import liexiot.web.ide.debug.plugins.core.config.ResponseCode;
import liexiot.web.ide.debug.plugins.core.config.Security;
import liexiot.web.ide.debug.plugins.core.config.WebSocketSessionManager;
import liexiot.web.ide.debug.plugins.core.exception.MagicAPIException;
import liexiot.web.ide.debug.plugins.core.handler.MagicCoordinationHandler;
import liexiot.web.ide.debug.plugins.core.handler.MagicDebugHandler;
import liexiot.web.ide.debug.plugins.core.handler.MagicWebSocketDispatcher;
import liexiot.web.ide.debug.plugins.core.handler.MagicWorkbenchHandler;
import liexiot.web.ide.debug.plugins.core.interceptor.AuthorizationInterceptor;
import liexiot.web.ide.debug.plugins.core.interceptor.DefaultAuthorizationInterceptor;
import liexiot.web.ide.debug.plugins.core.interceptor.RequestInterceptor;
import liexiot.web.ide.debug.plugins.core.interceptor.ResultProvider;
import liexiot.web.ide.debug.plugins.core.logging.LoggerManager;
import liexiot.web.ide.debug.plugins.core.model.DataType;
import liexiot.web.ide.debug.plugins.core.model.MagicEntity;
import liexiot.web.ide.debug.plugins.core.model.Plugin;
import liexiot.web.ide.debug.plugins.core.resource.DatabaseResource;
import liexiot.web.ide.debug.plugins.core.resource.ResourceAdapter;
import liexiot.web.ide.debug.plugins.core.service.MagicAPIService;
import liexiot.web.ide.debug.plugins.core.service.MagicDynamicRegistry;
import liexiot.web.ide.debug.plugins.core.service.MagicNotifyService;
import liexiot.web.ide.debug.plugins.core.service.MagicResourceService;
import liexiot.web.ide.debug.plugins.core.service.MagicResourceStorage;
import liexiot.web.ide.debug.plugins.core.service.impl.DefaultMagicAPIService;
import liexiot.web.ide.debug.plugins.core.service.impl.DefaultMagicResourceService;
import liexiot.web.ide.debug.plugins.core.service.impl.RequestMagicDynamicRegistry;
import liexiot.web.ide.debug.plugins.core.servlet.MagicRequestContextHolder;
import liexiot.web.ide.debug.plugins.core.web.MagicResourceController;
import liexiot.web.ide.debug.plugins.core.web.MagicWorkbenchController;
import liexiot.web.ide.debug.plugins.core.web.RequestHandler;
import liexiot.web.ide.debug.plugins.datasource.model.MagicDynamicDataSource;
import liexiot.web.ide.debug.plugins.datasource.service.DataSourceEncryptProvider;
import liexiot.web.ide.debug.plugins.datasource.web.MagicDataSourceController;
import liexiot.web.ide.debug.plugins.function.service.FunctionMagicDynamicRegistry;
import liexiot.web.ide.debug.plugins.jsr223.LanguageProvider;
import liexiot.web.ide.debug.plugins.modules.DynamicModule;
import liexiot.web.ide.debug.plugins.utils.Mapping;
import liexiot.web.ide.debug.plugins.utils.WebUtils;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.BiFunction;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistration;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * liexiot.ide.debug鑷姩閰嶇疆绫? *
 * @author mxd
 */
@Configuration
@ComponentScan(basePackages = "liexiot.web.ide.debug")
@ConditionalOnClass({RequestMappingHandlerMapping.class})
@ConditionalOnProperty(prefix = "liexiot.ide.debug", name = "enabled", havingValue = "true", matchIfMissing = false)
@EnableConfigurationProperties(MagicAPIProperties.class)
@Import({
  MagicServletConfiguration.class,
  MagicJsonAutoConfiguration.class,
  ApplicationUriPrinter.class,
  MagicModuleConfiguration.class,
  MagicDynamicRegistryConfiguration.class
})
@EnableWebSocket
@AutoConfigureAfter(MagicPluginConfiguration.class)
public class MagicAPIAutoConfiguration implements WebMvcConfigurer, WebSocketConfigurer {

  private static final Logger logger = LoggerFactory.getLogger(MagicAPIAutoConfiguration.class);

  /** 璇锋眰鎷︽埅鍣?*/
  private final ObjectProvider<List<RequestInterceptor>> requestInterceptorsProvider;

  /** 鑷畾涔夌殑绫诲瀷鎵╁睍 */
  private final ObjectProvider<List<ExtensionMethod>> extensionMethodsProvider;

  /** 鍐呯疆鐨勬秷鎭浆鎹?*/
  private final ObjectProvider<List<HttpMessageConverter<?>>> httpMessageConvertersProvider;

  private final ObjectProvider<AuthorizationInterceptor> authorizationInterceptorProvider;

  /** 鑷畾涔夌殑鍑芥暟 */
  private final ObjectProvider<List<MagicFunction>> magicFunctionsProvider;

  private final ObjectProvider<List<MagicPluginConfiguration>> magicPluginsProvider;

  private final ObjectProvider<MagicNotifyService> magicNotifyServiceProvider;

  private final ObjectProvider<List<MagicDynamicRegistry<? extends MagicEntity>>>
      magicDynamicRegistriesProvider;

  private final ObjectProvider<List<MagicResourceStorage<? extends MagicEntity>>>
      magicResourceStoragesProvider;

  private final ObjectProvider<DataSourceEncryptProvider> dataSourceEncryptProvider;

  private final MagicAPIProperties properties;

  private final ApplicationContext applicationContext;

  private boolean registerMapping = false;

  private boolean registerWebsocket = false;

  @Autowired @Lazy private RequestMappingHandlerMapping requestMappingHandlerMapping;

  public MagicAPIAutoConfiguration(
      MagicAPIProperties properties,
      ObjectProvider<List<RequestInterceptor>> requestInterceptorsProvider,
      ObjectProvider<List<ExtensionMethod>> extensionMethodsProvider,
      ObjectProvider<List<HttpMessageConverter<?>>> httpMessageConvertersProvider,
      ObjectProvider<List<MagicFunction>> magicFunctionsProvider,
      ObjectProvider<List<MagicPluginConfiguration>> magicPluginsProvider,
      ObjectProvider<MagicNotifyService> magicNotifyServiceProvider,
      ObjectProvider<AuthorizationInterceptor> authorizationInterceptorProvider,
      ObjectProvider<DataSourceEncryptProvider> dataSourceEncryptProvider,
      ObjectProvider<List<MagicDynamicRegistry<? extends MagicEntity>>>
          magicDynamicRegistriesProvider,
      ObjectProvider<List<MagicResourceStorage<? extends MagicEntity>>>
          magicResourceStoragesProvider,
      ApplicationContext applicationContext) {
    this.properties = properties;
    this.requestInterceptorsProvider = requestInterceptorsProvider;
    this.extensionMethodsProvider = extensionMethodsProvider;
    this.httpMessageConvertersProvider = httpMessageConvertersProvider;
    this.magicFunctionsProvider = magicFunctionsProvider;
    this.magicPluginsProvider = magicPluginsProvider;
    this.magicNotifyServiceProvider = magicNotifyServiceProvider;
    this.authorizationInterceptorProvider = authorizationInterceptorProvider;
    this.dataSourceEncryptProvider = dataSourceEncryptProvider;
    this.magicDynamicRegistriesProvider = magicDynamicRegistriesProvider;
    this.magicResourceStoragesProvider = magicResourceStoragesProvider;
    this.applicationContext = applicationContext;
  }

  @Bean
  @ConditionalOnMissingBean(Resource.class)
  @ConditionalOnProperty(prefix = "liexiot.ide.debug", name = "resource.type", havingValue = "database")
  public Resource magicDatabaseResource(
      MagicDynamicDataSource magicDynamicDataSource) {
    liexiot.web.ide.debug.plugins.core.config.Resource resourceConfig = properties.getResource();
    if (magicDynamicDataSource.isEmpty()) {
      throw new MagicAPIException("褰撳墠鏈厤缃暟鎹簮锛屽宸查厤缃紝璇峰紩鍏?spring-boot-starter-jdbc 鍚庡湪璇?");
    }
    MagicDynamicDataSource.DataSourceNode dataSourceNode =
        magicDynamicDataSource.getDataSource(resourceConfig.getDatasource());
    return new DatabaseResource(
        new JdbcTemplate(dataSourceNode.getDataSource()),
        resourceConfig.getTableName(),
        resourceConfig.getPrefix(),
        resourceConfig.isReadonly());
  }

  @Bean
  @ConditionalOnMissingBean(Resource.class)
  @ConditionalOnProperty(
      prefix = "liexiot.ide.debug",
      name = "resource.type",
      havingValue = "file",
      matchIfMissing = true)
  public Resource magicResource()
      throws IOException {
    liexiot.web.ide.debug.plugins.core.config.Resource resourceConfig = properties.getResource();
    return ResourceAdapter.getResource(resourceConfig.getLocation(), resourceConfig.isReadonly());
  }

  @Bean
  @ConditionalOnMissingBean(MagicBackupService.class)
  @ConditionalOnProperty(prefix = "liexiot.ide.debug", name = "backup.enable", havingValue = "true")
  public MagicBackupService magicDatabaseBackupService(
      MagicDynamicDataSource magicDynamicDataSource) {
    Backup backupConfig = properties.getBackup();
    MagicDynamicDataSource.DataSourceNode dataSourceNode =
        magicDynamicDataSource.getDataSource(backupConfig.getDatasource());
    return new MagicDatabaseBackupService(
        new JdbcTemplate(dataSourceNode.getDataSource()), backupConfig.getTableName());
  }

  @Override
  public void addResourceHandlers(ResourceHandlerRegistry registry) {
    String web = properties.getWeb();
    if (web != null && !registerMapping) {
      registerMapping = true;
      // 褰撳紑鍚簡UI鐣岄潰鏃讹紝鏀堕泦鏃ュ織
      LoggerManager.createMagicAppender();
      // 閰嶇疆闈欐€佽祫婧愯矾寰?      registry.addResourceHandler(web + "/**").addResourceLocations("classpath:/magic-editor/");
    }
  }

  @Bean
  @ConditionalOnMissingBean
  public MagicResourceService magicResourceService(
      Resource workspace) {
    return new DefaultMagicResourceService(
        workspace, magicResourceStoragesProvider.getObject(), applicationContext);
  }

  @Bean
  @ConditionalOnMissingBean(MagicNotifyService.class)
  public MagicNotifyService magicNotifyService() {
    logger.info("鏈厤缃泦缇ら€氱煡鏈嶅姟锛屾湰瀹炰緥涓嶄細鎺ㄩ€侀€氱煡锛岄泦缇ょ幆澧冧笅鍙兘浼氭湁闂锛屽闇€寮€鍚紝璇峰紩鐢╪exiot.ide.debug-plugin-cluster鎻掍欢");
    return magicNotify -> {};
  }

  /** 娉ㄥ叆API璋冪敤Service */
  @Bean
  @ConditionalOnMissingBean
  public MagicAPIService magicAPIService(
      ResultProvider resultProvider,
      MagicResourceService magicResourceService,
      MagicRequestContextHolder magicRequestContextHolder,
      RequestMagicDynamicRegistry requestMagicDynamicRegistry,
      FunctionMagicDynamicRegistry functionMagicDynamicRegistry) {
    WebUtils.magicRequestContextHolder = magicRequestContextHolder;
    return new DefaultMagicAPIService(
        resultProvider,
        properties.getInstanceId(),
        magicResourceService,
        requestMagicDynamicRegistry,
        functionMagicDynamicRegistry,
        properties.isThrowException(),
        properties.getPrefix(),
        magicRequestContextHolder,
        applicationContext);
  }

  /** 娉ㄥ唽妯″潡銆佺被鍨嬫墿灞?*/
  private void setupMagicModules(
      List<ExtensionMethod> extensionMethods, List<LanguageProvider> languageProviders) {
    // 璁剧疆鑴氭湰import鏃?class鍔犺浇绛栫暐
    MagicResourceLoader.setClassLoader(
        (className) -> {
          try {
            return applicationContext.getBean(className);
          } catch (Exception e) {
            Class<?> clazz = null;
            try {
              clazz = Class.forName(className);
              return applicationContext.getBean(clazz);
            } catch (Exception ex) {
              if (clazz == null) {
                throw new MagicScriptRuntimeException(new ClassNotFoundException(className));
              }
              return clazz;
            }
          }
        });
    MagicResourceLoader.addScriptLanguageLoader(
        language ->
            languageProviders.stream()
                .filter(it -> it.support(language))
                .findFirst()
                .<BiFunction<Map<String, Object>, String, Object>>map(
                    languageProvider ->
                        (context, script) -> {
                          try {
                            return languageProvider.execute(language, script, context);
                          } catch (Exception e) {
                            throw new MagicAPIException(e.getMessage(), e);
                          }
                        })
                .orElse(null));
    logger.info("娉ㄥ唽妯″潡:{} -> {}", "log", Logger.class);
    MagicResourceLoader.addModule(
        "log",
        new DynamicModuleImport(
            Logger.class,
            context ->
                LoggerFactory.getLogger(Objects.toString(context.getScriptName(), "Unknown"))));
    List<String> importModules = properties.getAutoImportModuleList();
    applicationContext
        .getBeansWithAnnotation(MagicModule.class)
        .values()
        .forEach(
            module -> {
              String moduleName =
                  AnnotationUtils.findAnnotation(module.getClass(), MagicModule.class).value();
              logger.info("娉ㄥ唽妯″潡:{} -> {}", moduleName, module.getClass());
              if (module instanceof DynamicModule) {
                MagicResourceLoader.addModule(
                    moduleName,
                    new DynamicModuleImport(
                        module.getClass(), ((DynamicModule<?>) module)::getDynamicModule));
              } else {
                MagicResourceLoader.addModule(moduleName, module);
              }
            });
    MagicResourceLoader.getModuleNames().stream()
        .filter(importModules::contains)
        .forEach(
            moduleName -> {
              logger.info("鑷姩瀵煎叆妯″潡锛歿}", moduleName);
              MagicScriptEngine.addDefaultImport(
                  moduleName, MagicResourceLoader.loadModule(moduleName));
            });
    properties
        .getAutoImportPackageList()
        .forEach(
            importPackage -> {
              logger.info("鑷姩瀵煎寘锛歿}", importPackage);
              MagicResourceLoader.addPackage(importPackage);
            });
    extensionMethods.forEach(
        extension ->
            extension
                .supports()
                .forEach(
                    support -> {
                      logger.info("娉ㄥ唽鎵╁睍:{} -> {}", support, extension.getClass());
                      JavaReflection.registerMethodExtension(support, extension);
                    }));
  }

  @Bean
  public MagicConfiguration magicConfiguration(
      List<LanguageProvider> languageProviders,
      Resource magicResource,
      ResultProvider resultProvider,
      MagicResourceService magicResourceService,
      MagicAPIService magicAPIService,
      MagicNotifyService magicNotifyService,
      RequestMagicDynamicRegistry requestMagicDynamicRegistry,
      @Autowired(required = false) MagicBackupService magicBackupService)
      throws NoSuchMethodException {
    logger.info("liexiot.ide.debug宸ヤ綔鐩綍:{}", magicResource);
    AsyncCall.setThreadPoolExecutorSize(properties.getThreadPoolExecutorSize());
    DataType.DATE_PATTERNS = properties.getDatePattern();
    MagicScript.setCompileCache(properties.getCompileCacheSize());
    // 璁剧疆鍝嶅簲缁撴灉鐨刢ode鍊?    ResponseCode responseCodeConfig = properties.getResponseCode();
    Constants.RESPONSE_CODE_SUCCESS = responseCodeConfig.getSuccess();
    Constants.RESPONSE_CODE_INVALID = responseCodeConfig.getInvalid();
    Constants.RESPONSE_CODE_EXCEPTION = responseCodeConfig.getException();
    // 璁剧疆妯″潡鍜屾墿灞曟柟娉?    setupMagicModules(
        extensionMethodsProvider.getIfAvailable(Collections::emptyList), languageProviders);
    MagicConfiguration configuration = new MagicConfiguration();
    configuration.setMagicAPIService(magicAPIService);
    configuration.setMagicNotifyService(magicNotifyService);
    configuration.setInstanceId(properties.getInstanceId());
    configuration.setMagicResourceService(magicResourceService);
    configuration.setMagicDynamicRegistries(magicDynamicRegistriesProvider.getObject());
    configuration.setMagicBackupService(magicBackupService);
    Security security = properties.getSecurity();
    configuration.setDebugTimeout(properties.getDebug().getTimeout());
    configuration.setHttpMessageConverters(
        httpMessageConvertersProvider.getIfAvailable(Collections::emptyList));
    configuration.setResultProvider(resultProvider);
    configuration.setThrowException(properties.isThrowException());
    configuration.setEditorConfig(properties.getEditorConfig());
    configuration.setWorkspace(magicResource);
    configuration.setAuthorizationInterceptor(authorizationInterceptorProvider.getObject());
    // 娉ㄥ唽鍑芥暟
    this.magicFunctionsProvider
        .getIfAvailable(Collections::emptyList)
        .forEach(JavaReflection::registerFunction);
    // 鍚戦〉闈紶閫掗厤缃俊鎭椂涓嶄紶閫掔敤鎴峰悕瀵嗙爜锛屽寮哄畨鍏ㄦ€?    security.setUsername(null);
    security.setPassword(null);
    requestMagicDynamicRegistry.setHandler(
        new RequestHandler(configuration, requestMagicDynamicRegistry));
    List<MagicPluginConfiguration> pluginConfigurations =
        magicPluginsProvider.getIfAvailable(Collections::emptyList);
    List<Plugin> plugins =
        pluginConfigurations.stream()
            .map(MagicPluginConfiguration::plugin)
            .collect(Collectors.toList());
    // 鏋勫缓UI璇锋眰澶勭悊鍣?    String base = properties.getWeb();
    Mapping mapping = Mapping.create(requestMappingHandlerMapping, base);
    MagicWorkbenchController magicWorkbenchController =
        new MagicWorkbenchController(configuration, properties, plugins);
    if (base != null) {
      configuration.setEnableWeb(true);
      mapping
          .registerController(magicWorkbenchController)
          .registerController(new MagicResourceController(configuration))
          .registerController(new MagicDataSourceController(configuration))
          .registerController(new MagicBackupController(configuration));
      pluginConfigurations.forEach(it -> it.controllerRegister().register(mapping, configuration));
    }
    // 娉ㄥ唽鎺ユ敹鎺ㄩ€佺殑鎺ュ彛
    if (StringUtils.isNotBlank(properties.getSecretKey())) {
      mapping.register(
          mapping.paths(properties.getPushPath()).methods(RequestMethod.POST).build(),
          magicWorkbenchController,
          MagicWorkbenchController.class.getDeclaredMethod(
              "receivePush", MultipartFile.class, String.class, Long.class, String.class));
    }
    // 璁剧疆鎷︽埅鍣ㄤ俊鎭?    this.requestInterceptorsProvider
        .getIfAvailable(Collections::emptyList)
        .forEach(
            interceptor -> {
              logger.info("娉ㄥ唽璇锋眰鎷︽埅鍣細{}", interceptor.getClass());
              configuration.addRequestInterceptor(interceptor);
            });
    // 鎵撳嵃banner
    if (this.properties.isBanner()) {
      configuration.printBanner(plugins.stream().map(Plugin::getName).collect(Collectors.toList()));
    }
    if (magicBackupService == null) {
      logger.error("褰撳墠澶囦唤璁剧疆鏈厤缃紝寮虹儓寤鸿閰嶇疆澶囦唤璁剧疆锛屼互鍏嶄唬鐮佷涪澶便€?);
    }
    // 澶囦唤娓呯悊
    if (properties.getBackup().isEnable()
        && properties.getBackup().getMaxHistory() > 0
        && magicBackupService != null) {
      long interval = properties.getBackup().getMaxHistory() * 86400000L;
      // 1灏忔椂鎵ц1娆?      new ScheduledThreadPoolExecutor(1, r -> new Thread(r, "liexiot.ide.debug-clean-task"))
          .scheduleAtFixedRate(
              () -> {
                try {
                  long count =
                      magicBackupService.removeBackupByTimestamp(
                          System.currentTimeMillis() - interval);
                  if (count > 0) {
                    logger.info("宸插垹闄ゅ浠借褰晎}鏉?, count);
                  }
                } catch (Exception e) {
                  logger.error("鍒犻櫎澶囦唤璁板綍鏃跺嚭閿?, e);
                }
              },
              1,
              1,
              TimeUnit.HOURS);
    }
    return configuration;
  }

  @Bean
  @ConditionalOnMissingBean
  public AuthorizationInterceptor authorizationInterceptor(MagicAPIProperties properties) {
    Security security = properties.getSecurity();
    return new DefaultAuthorizationInterceptor(security.getUsername(), security.getPassword());
  }

  @Override
  public void registerWebSocketHandlers(WebSocketHandlerRegistry webSocketHandlerRegistry) {
    String web = properties.getWeb();
    MagicNotifyService magicNotifyService = magicNotifyServiceProvider.getObject();
    WebSocketSessionManager.setMagicNotifyService(magicNotifyService);
    if (web != null && !registerWebsocket) {
      registerWebsocket = true;
      MagicWebSocketDispatcher dispatcher =
          new MagicWebSocketDispatcher(
              properties.getInstanceId(),
              magicNotifyService,
              Arrays.asList(
                  new MagicDebugHandler(),
                  new MagicCoordinationHandler(),
                  new MagicWorkbenchHandler(authorizationInterceptorProvider.getObject())));
      WebSocketHandlerRegistration registration =
          webSocketHandlerRegistry.addHandler(dispatcher, web + "/console");
      if (properties.isSupportCrossDomain()) {
        registration.setAllowedOrigins("*");
      }
    }
  }
}

