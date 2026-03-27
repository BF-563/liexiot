package liexiot.web.ide.debug.plugins.starter;

import liexiot.web.ide.debug.plugins.core.config.Cache;
import liexiot.web.ide.debug.plugins.core.config.MagicAPIProperties;
import liexiot.web.ide.debug.plugins.core.config.Page;
import liexiot.web.ide.debug.plugins.core.interceptor.DefaultResultProvider;
import liexiot.web.ide.debug.plugins.core.interceptor.ResultProvider;
import liexiot.web.ide.debug.plugins.core.servlet.MagicRequestContextHolder;
import liexiot.web.ide.debug.plugins.datasource.model.MagicDynamicDataSource;
import liexiot.web.ide.debug.plugins.jsr223.JSR223LanguageProvider;
import liexiot.web.ide.debug.plugins.modules.db.ColumnMapperAdapter;
import liexiot.web.ide.debug.plugins.modules.db.SQLModule;
import liexiot.web.ide.debug.plugins.modules.db.cache.DefaultSqlCache;
import liexiot.web.ide.debug.plugins.modules.db.cache.SqlCache;
import liexiot.web.ide.debug.plugins.modules.db.dialect.Dialect;
import liexiot.web.ide.debug.plugins.modules.db.dialect.DialectAdapter;
import liexiot.web.ide.debug.plugins.modules.db.inteceptor.DefaultSqlInterceptor;
import liexiot.web.ide.debug.plugins.modules.db.inteceptor.NamedTableInterceptor;
import liexiot.web.ide.debug.plugins.modules.db.inteceptor.SQLInterceptor;
import liexiot.web.ide.debug.plugins.modules.db.provider.ColumnMapperProvider;
import liexiot.web.ide.debug.plugins.modules.db.provider.DefaultPageProvider;
import liexiot.web.ide.debug.plugins.modules.db.provider.PageProvider;
import liexiot.web.ide.debug.plugins.modules.http.HttpModule;
import liexiot.web.ide.debug.plugins.modules.servlet.RequestModule;
import liexiot.web.ide.debug.plugins.modules.servlet.ResponseModule;
import liexiot.web.ide.debug.plugins.modules.spring.EnvModule;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.http.MediaType;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartResolver;

public class MagicModuleConfiguration {

  private static final Logger logger = LoggerFactory.getLogger(MagicModuleConfiguration.class);

  private final MagicAPIProperties properties;

  /** SQL鎷︽埅鍣?*/
  private final ObjectProvider<List<SQLInterceptor>> sqlInterceptorsProvider;

  /** 鍗曡〃API鎷︽埅鍣?*/
  private final ObjectProvider<List<NamedTableInterceptor>> namedTableInterceptorsProvider;

  /** 鑷畾涔夌殑鏂硅█ */
  private final ObjectProvider<List<Dialect>> dialectsProvider;

  /** 鑷畾涔夌殑鍒楀悕杞崲 */
  private final ObjectProvider<List<ColumnMapperProvider>> columnMapperProvidersProvider;

  private final Environment environment;

  @Autowired(required = false)
  private MultipartResolver multipartResolver;

  public MagicModuleConfiguration(
      MagicAPIProperties properties,
      ObjectProvider<List<SQLInterceptor>> sqlInterceptorsProvider,
      ObjectProvider<List<NamedTableInterceptor>> namedTableInterceptorsProvider,
      ObjectProvider<List<Dialect>> dialectsProvider,
      ObjectProvider<List<ColumnMapperProvider>> columnMapperProvidersProvider,
      Environment environment) {
    this.properties = properties;
    this.sqlInterceptorsProvider = sqlInterceptorsProvider;
    this.namedTableInterceptorsProvider = namedTableInterceptorsProvider;
    this.dialectsProvider = dialectsProvider;
    this.columnMapperProvidersProvider = columnMapperProvidersProvider;
    this.environment = environment;
  }

  /** 娉ㄥ叆鍔ㄦ€佹暟鎹簮 */
  @Bean
  @ConditionalOnMissingBean(MagicDynamicDataSource.class)
  public MagicDynamicDataSource magicDynamicDataSource(
      @Autowired(required = false) DataSource dataSource) {
    MagicDynamicDataSource dynamicDataSource = new MagicDynamicDataSource();
    if (dataSource != null) {
      dynamicDataSource.put(dataSource);
    } else {
      logger.warn("褰撳墠鏁版嵁婧愭湭閰嶇疆");
    }
    return dynamicDataSource;
  }

  @Bean
  @ConditionalOnMissingBean(PageProvider.class)
  public PageProvider pageProvider() {
    Page pageConfig = properties.getPage();
    logger.info(
        "鏈壘鍒板垎椤靛疄鐜?閲囩敤榛樿鍒嗛〉瀹炵幇,鍒嗛〉閰嶇疆:(椤电爜={},椤靛ぇ灏?{},榛樿棣栭〉={},榛樿椤靛ぇ灏?{},鏈€澶ч〉澶у皬={})",
        pageConfig.getPage(),
        pageConfig.getSize(),
        pageConfig.getDefaultPage(),
        pageConfig.getDefaultSize(),
        pageConfig.getMaxPageSize());
    return new DefaultPageProvider(
        pageConfig.getPage(),
        pageConfig.getSize(),
        pageConfig.getDefaultPage(),
        pageConfig.getDefaultSize(),
        pageConfig.getMaxPageSize());
  }

  /** 娉ㄥ叆SQL缂撳瓨瀹炵幇 */
  @Bean
  @ConditionalOnMissingBean(SqlCache.class)
  public SqlCache sqlCache() {
    Cache cacheConfig = properties.getCache();
    logger.info(
        "鏈壘鍒癝QL缂撳瓨瀹炵幇锛岄噰鐢ㄩ粯璁ょ紦瀛樺疄鐜?LRU+TTL)锛岀紦瀛橀厤缃?(瀹归噺={},TTL={})",
        cacheConfig.getCapacity(),
        cacheConfig.getTtl());
    return new DefaultSqlCache(cacheConfig.getCapacity(), cacheConfig.getTtl());
  }

  /** 娉ㄥ叆鏁版嵁搴撴煡璇㈡ā鍧?*/
  @Bean
  @ConditionalOnBean({MagicDynamicDataSource.class})
  public SQLModule magicSqlModule(
      MagicDynamicDataSource dynamicDataSource,
      ResultProvider resultProvider,
      PageProvider pageProvider,
      SqlCache sqlCache) {
    SQLModule sqlModule = new SQLModule(dynamicDataSource);
    if (!dynamicDataSource.isEmpty()) {
      sqlModule.setDataSourceNode(dynamicDataSource.getDataSource());
    }
    sqlModule.setResultProvider(resultProvider);
    sqlModule.setPageProvider(pageProvider);
    List<SQLInterceptor> sqlInterceptors = sqlInterceptorsProvider.getIfAvailable(ArrayList::new);
    if (properties.isShowSql()) {
      sqlInterceptors.add(new DefaultSqlInterceptor());
    }
    sqlModule.setSqlInterceptors(sqlInterceptors);
    sqlModule.setNamedTableInterceptors(
        namedTableInterceptorsProvider.getIfAvailable(Collections::emptyList));
    ColumnMapperAdapter columnMapperAdapter = new ColumnMapperAdapter();
    this.columnMapperProvidersProvider.getIfAvailable(Collections::emptyList).stream()
        .filter(mapperProvider -> !"default".equals(mapperProvider.name()))
        .forEach(columnMapperAdapter::add);
    columnMapperAdapter.setDefault(properties.getSqlColumnCase());
    sqlModule.setColumnMapperProvider(columnMapperAdapter);
    sqlModule.setColumnMapRowMapper(columnMapperAdapter.getDefaultColumnMapRowMapper());
    sqlModule.setRowMapColumnMapper(columnMapperAdapter.getDefaultRowMapColumnMapper());
    sqlModule.setSqlCache(sqlCache);
    DialectAdapter dialectAdapter = new DialectAdapter();
    dialectsProvider.getIfAvailable(Collections::emptyList).forEach(dialectAdapter::add);
    sqlModule.setDialectAdapter(dialectAdapter);
    sqlModule.setLogicDeleteColumn(properties.getCrud().getLogicDeleteColumn());
    sqlModule.setLogicDeleteValue(properties.getCrud().getLogicDeleteValue());
    return sqlModule;
  }

  @Bean
  public JSR223LanguageProvider jsr223LanguageProvider() {
    return new JSR223LanguageProvider();
  }

  @Bean
  @ConditionalOnMissingBean(HttpModule.class)
  public HttpModule magicHttpModule() {
    return new HttpModule(createRestTemplate());
  }

  @Bean
  @ConditionalOnMissingBean
  public EnvModule magicEnvModule() {
    return new EnvModule(environment);
  }

  @Bean
  @ConditionalOnMissingBean
  public RequestModule magicRequestModule(MagicRequestContextHolder magicRequestContextHolder) {
    return new RequestModule(magicRequestContextHolder);
  }

  /** 娉ㄥ叆缁撴灉鏋勫缓鏂规硶 */
  @Bean
  @ConditionalOnMissingBean(ResultProvider.class)
  public ResultProvider resultProvider() {
    return new DefaultResultProvider(properties.getResponse());
  }

  @Bean
  @ConditionalOnMissingBean
  public ResponseModule magicResponseModule(ResultProvider resultProvider) {
    return new ResponseModule(resultProvider);
  }

  private RestTemplate createRestTemplate() {
    RestTemplate restTemplate = new RestTemplate();
    restTemplate
        .getMessageConverters()
        .add(
            new StringHttpMessageConverter(StandardCharsets.UTF_8) {
              {
                setSupportedMediaTypes(Collections.singletonList(MediaType.ALL));
              }

              @Override
              public boolean supports(Class<?> clazz) {
                return true;
              }
            });
    return restTemplate;
  }
}

