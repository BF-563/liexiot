package liexiot.web.ide.debug.plugins.core.web;

import static liexiot.web.ide.debug.plugins.core.config.Constants.CONST_STRING_TRUE;
import static liexiot.web.ide.debug.plugins.core.config.Constants.EMPTY_OBJECT_ARRAY;
import static liexiot.web.ide.debug.plugins.core.config.Constants.EXPRESSION_DEFAULT_VAR_NAME;
import static liexiot.web.ide.debug.plugins.core.config.Constants.HEADER_REQUEST_CLIENT_ID;
import static liexiot.web.ide.debug.plugins.core.config.Constants.HEADER_REQUEST_SCRIPT_ID;
import static liexiot.web.ide.debug.plugins.core.config.Constants.RESPONSE_CODE_INVALID;
import static liexiot.web.ide.debug.plugins.core.config.Constants.VALIDATE_TYPE_EXPRESSION;
import static liexiot.web.ide.debug.plugins.core.config.Constants.VALIDATE_TYPE_PATTERN;
import static liexiot.web.ide.debug.plugins.core.config.Constants.VAR_NAME_COOKIE;
import static liexiot.web.ide.debug.plugins.core.config.Constants.VAR_NAME_HEADER;
import static liexiot.web.ide.debug.plugins.core.config.Constants.VAR_NAME_PATH_VARIABLE;
import static liexiot.web.ide.debug.plugins.core.config.Constants.VAR_NAME_REQUEST_BODY;
import static liexiot.web.ide.debug.plugins.core.config.Constants.VAR_NAME_SESSION;
import static liexiot.web.ide.debug.plugins.core.config.MessageType.EXCEPTION;
import static org.springframework.http.HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS;
import static org.springframework.http.HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS;
import static org.springframework.http.HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS;
import static org.springframework.http.HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS;
import static org.springframework.http.HttpHeaders.CONNECTION;
import static org.springframework.http.HttpHeaders.CONTENT_ENCODING;
import static org.springframework.http.HttpHeaders.CONTENT_LENGTH;
import static org.springframework.http.HttpHeaders.CONTENT_TYPE;
import static org.springframework.http.HttpHeaders.DATE;
import static org.springframework.http.HttpHeaders.SERVER;
import static org.springframework.http.HttpHeaders.SET_COOKIE;
import static org.springframework.http.HttpHeaders.TRANSFER_ENCODING;
import static org.springframework.http.HttpHeaders.VARY;

import cn.universal.core.engine.MagicScriptContext;
import cn.universal.core.engine.MagicScriptDebugContext;
import cn.universal.core.engine.exception.MagicScriptAssertException;
import cn.universal.core.engine.exception.MagicScriptException;
import cn.universal.core.engine.functions.ObjectConvertExtension;
import cn.universal.core.engine.parsing.Span;
import cn.universal.core.engine.parsing.ast.literal.BooleanLiteral;
import cn.universal.core.engine.reflection.JavaInvoker;
import liexiot.web.ide.debug.plugins.core.annotation.Valid;
import liexiot.web.ide.debug.plugins.core.config.Constants;
import liexiot.web.ide.debug.plugins.core.config.MagicConfiguration;
import liexiot.web.ide.debug.plugins.core.config.WebSocketSessionManager;
import liexiot.web.ide.debug.plugins.core.context.CookieContext;
import liexiot.web.ide.debug.plugins.core.context.RequestContext;
import liexiot.web.ide.debug.plugins.core.context.RequestEntity;
import liexiot.web.ide.debug.plugins.core.context.SessionContext;
import liexiot.web.ide.debug.plugins.core.exception.ValidateException;
import liexiot.web.ide.debug.plugins.core.interceptor.RequestInterceptor;
import liexiot.web.ide.debug.plugins.core.interceptor.ResultProvider;
import liexiot.web.ide.debug.plugins.core.logging.MagicLoggerContext;
import liexiot.web.ide.debug.plugins.core.model.ApiInfo;
import liexiot.web.ide.debug.plugins.core.model.BaseDefinition;
import liexiot.web.ide.debug.plugins.core.model.DataType;
import liexiot.web.ide.debug.plugins.core.model.DebugRequest;
import liexiot.web.ide.debug.plugins.core.model.JsonCode;
import liexiot.web.ide.debug.plugins.core.model.Options;
import liexiot.web.ide.debug.plugins.core.model.Path;
import liexiot.web.ide.debug.plugins.core.service.impl.RequestMagicDynamicRegistry;
import liexiot.web.ide.debug.plugins.core.servlet.MagicHttpServletRequest;
import liexiot.web.ide.debug.plugins.core.servlet.MagicHttpServletResponse;
import liexiot.web.ide.debug.plugins.modules.servlet.ResponseModule;
import liexiot.web.ide.debug.plugins.utils.PatternUtils;
import liexiot.web.ide.debug.plugins.utils.ScriptManager;
import java.io.IOException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.util.CollectionUtils;
import org.springframework.util.LinkedCaseInsensitiveMap;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 璇锋眰鍏ュ彛澶勭悊
 *
 * @author mxd
 */
public class RequestHandler extends MagicController {

  private static final Logger logger = LoggerFactory.getLogger(RequestHandler.class);
  private static final Map<String, Object> EMPTY_MAP = new HashMap<>();
  private static final List<String> DEFAULT_ALLOW_READ_RESPONSE_HEADERS =
      Arrays.asList(
          ACCESS_CONTROL_ALLOW_CREDENTIALS,
          ACCESS_CONTROL_ALLOW_HEADERS,
          ACCESS_CONTROL_ALLOW_METHODS,
          ACCESS_CONTROL_ALLOW_METHODS,
          CONTENT_TYPE,
          DATE,
          SERVER,
          SET_COOKIE,
          CONNECTION,
          CONTENT_LENGTH,
          CONTENT_ENCODING,
          TRANSFER_ENCODING,
          VARY);
  private final ResultProvider resultProvider;

  private final RequestMagicDynamicRegistry requestMagicDynamicRegistry;

  public RequestHandler(
      MagicConfiguration configuration, RequestMagicDynamicRegistry requestMagicDynamicRegistry) {
    super(configuration);
    this.requestMagicDynamicRegistry = requestMagicDynamicRegistry;
    this.resultProvider = configuration.getResultProvider();
  }

  /**
   * 娴嬭瘯鍏ュ彛銆佸疄闄呰姹傚叆鍙?   *
   * @param request HttpServletRequest
   * @param response HttpServletResponse
   * @param pathVariables 璺緞鍙橀噺
   * @param parameters 琛ㄥ崟鍙傛暟&URL鍙傛暟
   * @return 杩斿洖璇锋眰缁撴灉
   * @throws Throwable 澶勭悊澶辫触鎶涘嚭鐨勫紓甯?   */
  @ResponseBody
  @Valid(requireLogin = false)
  public Object invoke(
      MagicHttpServletRequest request,
      MagicHttpServletResponse response,
      @PathVariable(required = false) Map<String, Object> pathVariables,
      @RequestHeader(required = false) Map<String, Object> defaultHeaders,
      @RequestParam(required = false) Map<String, Object> parameters)
      throws Throwable {
    String clientId = null;
    Map<String, Object> headers = new LinkedCaseInsensitiveMap<>();
    headers.putAll(defaultHeaders);
    boolean requestedFromTest =
        configuration.isEnableWeb()
            && (clientId = request.getHeader(HEADER_REQUEST_CLIENT_ID)) != null
            && request.getHeader(HEADER_REQUEST_SCRIPT_ID) != null;
    RequestEntity requestEntity =
        RequestEntity.create()
            .info(requestMagicDynamicRegistry.getApiInfoFromRequest(request))
            .request(request)
            .response(response)
            .requestedFromTest(requestedFromTest)
            // 鍏煎 spring boot 3.0
            .pathVariables(new HashMap<>(pathVariables))
            .parameters(parameters);
    ApiInfo info = requestEntity.getApiInfo();
    if (info == null) {
      logger.error("{}鎵句笉鍒板搴旀帴鍙?, request.getRequestURI());
      return afterCompletion(requestEntity, buildResult(requestEntity, API_NOT_FOUND, "鎺ュ彛涓嶅瓨鍦?));
    }
    requestEntity.setHeaders(headers);
    List<Path> paths = new ArrayList<>(info.getPaths());
    MagicConfiguration.getMagicResourceService().getGroupsByFileId(info.getId()).stream()
        .flatMap(it -> it.getPaths().stream())
        .filter(it -> !paths.contains(it))
        .forEach(paths::add);
    Object bodyValue = readRequestBody(requestEntity.getRequest());
    requestEntity.setRequestBody(bodyValue);
    String scriptName = MagicConfiguration.getMagicResourceService().getScriptName(info);
    MagicScriptContext context = createMagicScriptContext(scriptName, requestEntity);
    requestEntity.setMagicScriptContext(context);
    try {
      boolean disabledUnknownParameter =
          CONST_STRING_TRUE.equalsIgnoreCase(
              info.getOptionValue(Options.DISABLED_UNKNOWN_PARAMETER));
      // 楠岃瘉鍙傛暟
      doValidate(
          scriptName,
          "鍙傛暟",
          info.getParameters(),
          parameters,
          PARAMETER_INVALID,
          disabledUnknownParameter);

      Object wrap =
          requestEntity.getApiInfo().getOptionValue(Options.WRAP_REQUEST_PARAMETERS.getValue());
      if (wrap != null && StringUtils.isNotBlank(wrap.toString())) {
        context.set(wrap.toString(), requestEntity.getParameters());
      }
      String defaultDataSourceValue =
          requestEntity.getApiInfo().getOptionValue(Options.DEFAULT_DATA_SOURCE.getValue());
      if (defaultDataSourceValue != null) {
        context.set(Options.DEFAULT_DATA_SOURCE.getValue(), defaultDataSourceValue);
      }
      context.putMapIntoContext(requestEntity.getParameters());
      // 楠岃瘉 path
      doValidate(
          scriptName,
          "path",
          paths,
          requestEntity.getPathVariables(),
          PATH_VARIABLE_INVALID,
          disabledUnknownParameter);
      context.putMapIntoContext(requestEntity.getPathVariables());
      // 璁剧疆 cookie 鍙橀噺
      context.set(VAR_NAME_COOKIE, new CookieContext(requestEntity.getRequest()));
      // 楠岃瘉 header
      doValidate(
          scriptName,
          "header",
          info.getHeaders(),
          headers,
          HEADER_INVALID,
          disabledUnknownParameter);
      // 璁剧疆 header 鍙橀噺
      context.set(VAR_NAME_HEADER, headers);
      // 璁剧疆 session 鍙橀噺
      context.set(VAR_NAME_SESSION, new SessionContext(requestEntity.getRequest().getSession()));
      // 璁剧疆 path 鍙橀噺
      context.set(VAR_NAME_PATH_VARIABLE, requestEntity.getPathVariables());
      // 璁剧疆 body 鍙橀噺
      if (bodyValue != null) {
        context.set(VAR_NAME_REQUEST_BODY, bodyValue);
      }
      BaseDefinition requestBody = info.getRequestBodyDefinition();
      if (requestBody != null
          && !CONST_STRING_TRUE.equalsIgnoreCase(
              info.getOptionValue(Options.DISABLED_VALIDATE_REQUEST_BODY))
          && !CollectionUtils.isEmpty(requestBody.getChildren())) {
        requestBody.setName(StringUtils.defaultIfBlank(requestBody.getName(), "root"));
        doValidate(
            scriptName,
            VAR_NAME_REQUEST_BODY,
            Collections.singletonList(requestBody),
            new HashMap<String, Object>() {
              {
                put(requestBody.getName(), bodyValue);
              }
            },
            BODY_INVALID,
            disabledUnknownParameter);
      }
    } catch (ValidateException e) {
      return afterCompletion(
          requestEntity,
          resultProvider.buildResult(requestEntity, RESPONSE_CODE_INVALID, e.getMessage()));
    } catch (Throwable root) {
      return processException(requestEntity, root);
    }
    RequestContext.setRequestEntity(requestEntity);
    Object value;
    // 鎵ц鍓嶇疆鎷︽埅鍣?    if ((value = doPreHandle(requestEntity)) != null) {
      return afterCompletion(requestEntity, value);
    }
    if (requestedFromTest) {
      DebugRequest debugRequest = requestEntity.getDebugRequest();
      String sessionAndScriptId =
          debugRequest.getRequestedClientId() + debugRequest.getRequestedScriptId();
      try {
        if (context instanceof MagicScriptDebugContext) {
          WebSocketSessionManager.addMagicScriptContext(
              sessionAndScriptId, (MagicScriptDebugContext) context);
        }
        MagicLoggerContext.SESSION.set(clientId);
        return invokeRequest(requestEntity);
      } finally {
        MagicLoggerContext.remove();
        WebSocketSessionManager.removeMagicScriptContext(sessionAndScriptId);
      }
    } else {
      return invokeRequest(requestEntity);
    }
  }

  private Object buildResult(RequestEntity requestEntity, JsonCode code, Object data) {
    return resultProvider.buildResult(requestEntity, code.getCode(), code.getMessage(), data);
  }

  private void removeUnknownKey(
      Map<String, Object> src, List<? extends BaseDefinition> definitions) {
    if (!src.isEmpty()) {
      Map<String, Object> newMap = new HashMap<>(definitions.size());
      for (BaseDefinition definition : definitions) {
        newMap.put(definition.getName(), src.get(definition.getName()));
      }
      src.clear();
      src.putAll(newMap);
    }
  }

  private boolean doValidateBody(
      String comment,
      BaseDefinition parameter,
      Map<String, Object> parameters,
      JsonCode jsonCode,
      Class<?> target) {
    if (!parameter.isRequired() && parameters.isEmpty()) {
      return true;
    }
    if (parameter.isRequired() && !BooleanLiteral.isTrue(parameters.get(parameter.getName()))) {
      throw new ValidateException(
          jsonCode,
          StringUtils.defaultIfBlank(
              parameter.getError(), String.format("%s[%s]涓哄繀濉」", comment, parameter.getName())));
    }
    Object value = parameters.get(parameter.getName());
    if (value != null && !target.isAssignableFrom(value.getClass())) {
      throw new ValidateException(
          jsonCode,
          StringUtils.defaultIfBlank(
              parameter.getError(), String.format("%s[%s]鏁版嵁绫诲瀷閿欒", comment, parameter.getName())));
    }
    return false;
  }

  private Map<String, Object> doValidate(
      String scriptName,
      String comment,
      List<? extends BaseDefinition> validateParameters,
      Map<String, Object> parameters,
      JsonCode jsonCode,
      boolean disabledUnknownParameter) {
    parameters = parameters != null ? parameters : EMPTY_MAP;
    if (CollectionUtils.isEmpty(validateParameters)) {
      return parameters;
    }
    if (disabledUnknownParameter) {
      removeUnknownKey(parameters, validateParameters);
    }
    for (BaseDefinition parameter : validateParameters) {
      if (parameter.getDataType() == DataType.Any) {
        continue;
      }
      // 閽堝requestBody澶氬眰绾х殑鎯呭喌
      if (DataType.Object == parameter.getDataType()) {
        if (doValidateBody(comment, parameter, parameters, jsonCode, Map.class)) {
          continue;
        }
        doValidate(
            scriptName,
            VAR_NAME_REQUEST_BODY,
            parameter.getChildren(),
            (Map) parameters.get(parameter.getName()),
            jsonCode,
            disabledUnknownParameter);
      } else if (DataType.Array == parameter.getDataType()) {
        if (doValidateBody(comment, parameter, parameters, jsonCode, List.class)) {
          continue;
        }
        List<Object> list = (List) parameters.get(parameter.getName());
        if (list != null) {
          List<Map<String, Object>> newList =
              list.stream()
                  .map(
                      it ->
                          doValidate(
                              scriptName,
                              VAR_NAME_REQUEST_BODY,
                              parameter.getChildren(),
                              new HashMap<String, Object>() {
                                {
                                  put(Constants.EMPTY, it);
                                }
                              },
                              jsonCode,
                              disabledUnknownParameter))
                  .collect(Collectors.toList());
          for (int i = 0, size = newList.size(); i < size; i++) {
            list.set(i, newList.get(i).get(Constants.EMPTY));
          }
        }

      } else if (StringUtils.isNotBlank(parameter.getName())
          || parameters.containsKey(parameter.getName())) {
        boolean isFile =
            parameter.getDataType() == DataType.MultipartFile
                || parameter.getDataType() == DataType.MultipartFiles;
        String requestValue =
            StringUtils.defaultIfBlank(
                Objects.toString(parameters.get(parameter.getName()), Constants.EMPTY),
                Objects.toString(parameter.getDefaultValue(), Constants.EMPTY));
        if (StringUtils.isBlank(requestValue) && !isFile) {
          if (!parameter.isRequired()) {
            continue;
          }
          throw new ValidateException(
              jsonCode,
              StringUtils.defaultIfBlank(
                  parameter.getError(), String.format("%s[%s]涓哄繀濉」", comment, parameter.getName())));
        }
        try {
          Object value = convertValue(parameter.getDataType(), parameter.getName(), requestValue);
          if (isFile && parameter.isRequired()) {
            if (value == null
                || (parameter.getDataType() == DataType.MultipartFiles
                    && ((List<?>) value).isEmpty())) {
              throw new ValidateException(
                  jsonCode,
                  StringUtils.defaultIfBlank(
                      parameter.getError(),
                      String.format("%s[%s]涓哄繀濉」", comment, parameter.getName())));
            }
          }
          // 姝ｅ垯楠岃瘉
          if (VALIDATE_TYPE_PATTERN.equals(parameter.getValidateType())) {
            String expression = parameter.getExpression();
            if (StringUtils.isNotBlank(expression)
                && !PatternUtils.match(Objects.toString(value, Constants.EMPTY), expression)) {
              throw new ValidateException(
                  jsonCode,
                  StringUtils.defaultIfBlank(
                      parameter.getError(),
                      String.format("%s[%s]涓嶆弧瓒虫鍒欒〃杈惧紡", comment, parameter.getName())));
            }
          }
          parameters.put(parameter.getName(), value);
        } catch (ValidateException ve) {
          throw ve;
        } catch (Exception e) {
          throw new ValidateException(
              jsonCode,
              StringUtils.defaultIfBlank(
                  parameter.getError(), String.format("%s[%s]涓嶅悎娉?, comment, parameter.getName())));
        }
      }
    }
    // 鍙栧嚭琛ㄨ揪寮忛獙璇佺殑鍙傛暟
    List<BaseDefinition> validates =
        validateParameters.stream()
            .filter(
                it ->
                    VALIDATE_TYPE_EXPRESSION.equals(it.getValidateType())
                        && StringUtils.isNotBlank(it.getExpression()))
            .collect(Collectors.toList());
    for (BaseDefinition parameter : validates) {
      MagicScriptContext context = new MagicScriptContext();
      // 灏嗗叾浠栧弬鏁颁篃鏀剧疆鑴氭湰涓紝浠ュ疄鐜扳€滀緷璧栤€濈殑鎯呭喌
      context.putMapIntoContext(parameters);
      Object value = parameters.get(parameter.getName());
      if (value != null) {
        context.setScriptName(scriptName);
        // 璁剧疆鑷韩鍙橀噺
        context.set(EXPRESSION_DEFAULT_VAR_NAME, value);
        if (!BooleanLiteral.isTrue(
            ScriptManager.executeExpression(parameter.getExpression(), context))) {
          throw new ValidateException(
              jsonCode,
              StringUtils.defaultIfBlank(
                  parameter.getError(),
                  String.format("%s[%s]涓嶆弧瓒宠〃杈惧紡", comment, parameter.getName())));
        }
      }
    }
    return parameters;
  }

  /** 杞崲鍙傛暟绫诲瀷 */
  private Object convertValue(DataType dataType, String name, String value) {
    if (dataType == null) {
      return value;
    }
    try {
      if (dataType.isNumber()) {
        BigDecimal decimal = ObjectConvertExtension.asDecimal(value, null);
        if (decimal == null) {
          throw new IllegalArgumentException();
        }
        return dataType.getInvoker().invoke0(decimal, null, EMPTY_OBJECT_ARRAY);
      } else {
        JavaInvoker<Method> invoker = dataType.getInvoker();
        if (invoker != null) {
          List<Object> params = new ArrayList<>();
          if (dataType.isNeedName()) {
            params.add(name);
          }
          if (dataType.isNeedValue()) {
            params.add(value);
          }
          return invoker.invoke0(null, null, params.toArray());
        }
      }
      return value;
    } catch (Throwable throwable) {
      throw new IllegalArgumentException(throwable);
    }
  }

  private Object invokeRequest(RequestEntity requestEntity) throws Throwable {
    try {
      MagicScriptContext context = requestEntity.getMagicScriptContext();
      Object result = ScriptManager.executeScript(requestEntity.getApiInfo().getScript(), context);
      Object value = result;
      // 鎵ц鍚庣疆鎷︽埅鍣?      if ((value = doPostHandle(requestEntity, value)) != null) {
        return afterCompletion(requestEntity, value);
      }
      // 瀵硅繑鍥炵粨鏋滃寘瑁呭鐞?      return afterCompletion(requestEntity, response(requestEntity, result));
    } catch (Throwable root) {
      return processException(requestEntity, root);
    } finally {
      RequestContext.remove();
    }
  }

  private Object processException(RequestEntity requestEntity, Throwable root) throws Throwable {
    MagicScriptException se = null;
    Throwable parent = root;
    do {
      if (parent instanceof MagicScriptAssertException) {
        MagicScriptAssertException sae = (MagicScriptAssertException) parent;
        return afterCompletion(
            requestEntity,
            resultProvider.buildResult(requestEntity, sae.getCode(), sae.getMessage()),
            root);
      }
      if (parent instanceof MagicScriptException) {
        se = (MagicScriptException) parent;
      }
    } while ((parent = parent.getCause()) != null);
    if (se != null && requestEntity.isRequestedFromTest()) {
      Span.Line line = se.getLine();
      WebSocketSessionManager.sendByClientId(
          requestEntity.getDebugRequest().getRequestedClientId(),
          EXCEPTION,
          Arrays.asList(
              requestEntity.getDebugRequest().getRequestedScriptId(),
              se.getSimpleMessage(),
              line == null
                  ? null
                  : Arrays.asList(
                      line.getLineNumber(),
                      line.getEndLineNumber(),
                      line.getStartCol(),
                      line.getEndCol())));
    }
    if (configuration.isThrowException()) {
      afterCompletion(requestEntity, null, root);
      throw root;
    }
    logger.error("鎺ュ彛{}璇锋眰鍑洪敊", requestEntity.getRequest().getRequestURI(), root);
    return afterCompletion(requestEntity, resultProvider.buildException(requestEntity, root), root);
  }

  /** 璇诲彇RequestBody */
  private Object readRequestBody(MagicHttpServletRequest request) throws IOException {
    if (configuration.getHttpMessageConverters() != null && request.getContentType() != null) {
      MediaType mediaType = MediaType.valueOf(request.getContentType());
      Class clazz = Object.class;
      try {
        for (HttpMessageConverter<?> converter : configuration.getHttpMessageConverters()) {
          if (converter.canRead(clazz, mediaType)) {
            return converter.read(clazz, request.getHttpInputMessage());
          }
        }
      } catch (HttpMessageNotReadableException ignored) {
        return null;
      }
    }
    return null;
  }

  /** 鏋勫缓 MagicScriptContext */
  private MagicScriptContext createMagicScriptContext(
      String scriptName, RequestEntity requestEntity) {
    DebugRequest debugRequest = requestEntity.getDebugRequest();
    List<Integer> breakpoints = debugRequest.getRequestedBreakpoints();
    // 鏋勫缓鑴氭湰涓婁笅鏂?    MagicScriptContext context;
    // TODO 瀹夊叏鏍￠獙
    if (requestEntity.isRequestedFromDebug() && breakpoints.size() > 0) {
      context = debugRequest.createMagicScriptContext(configuration.getDebugTimeout());
    } else {
      context = new MagicScriptContext();
    }
    context.setScriptName(scriptName);
    return context;
  }

  /** 鍖呰杩斿洖缁撴灉 */
  private Object response(RequestEntity requestEntity, Object value) {
    if (value instanceof ResponseEntity) {
      return value;
    } else if (value instanceof ResponseModule.NullValue) {
      return null;
    }
    return resultProvider.buildResult(requestEntity, value);
  }

  /** 鎵ц鍚庣疆鎷︽埅鍣?*/
  private Object doPostHandle(RequestEntity requestEntity, Object value) throws Exception {
    for (RequestInterceptor requestInterceptor : configuration.getRequestInterceptors()) {
      Object target = requestInterceptor.postHandle(requestEntity, value);
      if (target != null) {
        return afterCompletion(requestEntity, target);
      }
    }
    return null;
  }

  private Object afterCompletion(RequestEntity requestEntity, Object returnValue) {
    return afterCompletion(requestEntity, returnValue, null);
  }

  private Object afterCompletion(
      RequestEntity requestEntity, Object returnValue, Throwable throwable) {
    for (RequestInterceptor requestInterceptor : configuration.getRequestInterceptors()) {
      try {
        requestInterceptor.afterCompletion(requestEntity, returnValue, throwable);
      } catch (Exception e) {
        logger.warn("鎵цafterCompletion鍑虹幇鍑洪敊", e);
      }
    }
    Set<String> exposeHeaders = new HashSet<>(16);
    if (returnValue instanceof ResponseEntity) {
      exposeHeaders.addAll(((ResponseEntity<?>) returnValue).getHeaders().keySet());
    }
    if (requestEntity.isRequestedFromTest()) {
      MagicHttpServletResponse response = requestEntity.getResponse();
      exposeHeaders.addAll(response.getHeaderNames());
      exposeHeaders.addAll(DEFAULT_ALLOW_READ_RESPONSE_HEADERS);
    }
    if (!exposeHeaders.isEmpty()) {
      requestEntity
          .getResponse()
          .setHeader(ACCESS_CONTROL_EXPOSE_HEADERS, String.join(",", exposeHeaders));
    }
    return returnValue;
  }

  /** 鎵ц鍓嶇疆鎷︽埅鍣?*/
  private Object doPreHandle(RequestEntity requestEntity) throws Exception {
    for (RequestInterceptor requestInterceptor : configuration.getRequestInterceptors()) {
      Object value = requestInterceptor.preHandle(requestEntity);
      if (value != null) {
        return value;
      }
    }
    return null;
  }
}

