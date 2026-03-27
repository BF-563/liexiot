package liexiot.web.ide.debug.plugins.modules.http;

import cn.universal.core.engine.annotation.Comment;
import liexiot.web.ide.debug.plugins.core.annotation.MagicModule;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

/**
 * http 妯″潡
 *
 * @author mxd
 * @since 1.1.0
 */
@MagicModule("http")
public class HttpModule {

  private final RestTemplate template;
  private final HttpHeaders httpHeaders = new HttpHeaders();
  private Class<?> responseType = Object.class;
  private final MultiValueMap<String, Object> params = new LinkedMultiValueMap<>();
  private final MultiValueMap<String, Object> data = new LinkedMultiValueMap<>();
  private final Map<String, ?> variables = new HashMap<>();
  private String url;
  private HttpMethod method = HttpMethod.GET;
  private HttpEntity<Object> entity = null;
  private Object requestBody;

  public HttpModule(RestTemplate template) {
    this.template = template;
  }

  public HttpModule(RestTemplate template, String url) {
    this.template = template;
    this.url = url;
  }

  @Comment("鍒涘缓杩炴帴")
  public HttpModule connect(@Comment(name = "url", value = "鐩爣URL") String url) {
    return new HttpModule(template, url);
  }

  @Comment("璁剧疆URL鍙傛暟")
  public HttpModule param(
      @Comment(name = "key", value = "鍙傛暟鍚?) String key,
      @Comment(name = "values", value = "鍙傛暟鍊?) Object... values) {
    if (values != null) {
      for (Object value : values) {
        this.params.add(key, value);
      }
    }
    return this;
  }

  @Comment("鎵归噺璁剧疆URL鍙傛暟")
  public HttpModule param(@Comment(name = "values", value = "鍙傛暟鍊?) Map<String, Object> values) {
    values.forEach((key, value) -> param(key, Objects.toString(value, "")));
    return this;
  }

  @Comment("璁剧疆form鍙傛暟")
  public HttpModule data(
      @Comment(name = "key", value = "鍙傛暟鍚?) String key,
      @Comment(name = "values", value = "鍙傛暟鍊?) Object... values) {
    if (values != null) {
      for (Object value : values) {
        this.data.add(key, value);
      }
    }
    return this;
  }

  @Comment("鎵归噺璁剧疆form鍙傛暟")
  public HttpModule data(@Comment(name = "values", value = "鍙傛暟鍊?) Map<String, Object> values) {
    values.forEach((key, value) -> data(key, Objects.toString(value, "")));
    return this;
  }

  @Comment("璁剧疆header")
  public HttpModule header(
      @Comment(name = "key", value = "header鍚?) String key,
      @Comment(name = "value", value = "header鍊?) String value) {
    httpHeaders.add(key, value);
    return this;
  }

  @Comment("鎵归噺璁剧疆header")
  public HttpModule header(
      @Comment(name = "values", value = "header鍊?) Map<String, Object> values) {
    values.entrySet().stream()
        .filter(it -> it.getValue() != null)
        .forEach(entry -> header(entry.getKey(), entry.getValue().toString()));
    return this;
  }

  @Comment("璁剧疆璇锋眰鏂规硶锛岄粯璁ET")
  public HttpModule method(@Comment(name = "method", value = "璇锋眰鏂规硶") HttpMethod method) {
    this.method = method;
    return this;
  }

  @Comment("璁剧疆`RequestBody`")
  public HttpModule body(
      @Comment(name = "requestBody", value = "`RequestBody`") Object requestBody) {
    this.requestBody = requestBody;
    this.contentType(MediaType.APPLICATION_JSON);
    return this;
  }

  @Comment("鑷畾涔塦HttpEntity`")
  public HttpModule entity(
      @Comment(name = "entity", value = "`HttpEntity`") HttpEntity<Object> entity) {
    this.entity = entity;
    return this;
  }

  @Comment("璁剧疆`ContentType`")
  public HttpModule contentType(
      @Comment(name = "contentType", value = "Content-Type鍊?) String contentType) {
    return contentType(MediaType.parseMediaType(contentType));
  }

  @Comment("璁剧疆`ContentType`")
  public HttpModule contentType(
      @Comment(name = "mediaType", value = "Content-Type鍊?) MediaType mediaType) {
    this.httpHeaders.setContentType(mediaType);
    return this;
  }

  @Comment("璁剧疆杩斿洖鍊间负`byte[]`")
  public HttpModule expectBytes() {
    this.responseType = byte[].class;
    return this;
  }

  @Comment("璁剧疆杩斿洖鍊间负`String`")
  public HttpModule expectString() {
    this.responseType = String.class;
    return this;
  }

  @Comment("鍙戦€乣POST`璇锋眰")
  public ResponseEntity<?> post() {
    this.method(HttpMethod.POST);
    return this.execute();
  }

  @Comment("鍙戦€乣GET`璇锋眰")
  public ResponseEntity<?> get() {
    this.method(HttpMethod.GET);
    return this.execute();
  }

  @Comment("鍙戦€乣PUT`璇锋眰")
  public ResponseEntity<?> put() {
    this.method(HttpMethod.PUT);
    return this.execute();
  }

  @Comment("鍙戦€乣DELETE`璇锋眰")
  public ResponseEntity<?> delete() {
    this.method(HttpMethod.DELETE);
    return this.execute();
  }

  @Comment("鍙戦€乣HEAD`璇锋眰")
  public ResponseEntity<?> head() {
    this.method(HttpMethod.HEAD);
    return this.execute();
  }

  @Comment("鍙戦€乣OPTIONS`璇锋眰")
  public ResponseEntity<?> options() {
    this.method(HttpMethod.OPTIONS);
    return this.execute();
  }

  @Comment("鍙戦€乣TRACE`璇锋眰")
  public ResponseEntity<?> trace() {
    this.method(HttpMethod.TRACE);
    return this.execute();
  }

  @Comment("鍙戦€乣PATCH`璇锋眰")
  public ResponseEntity<?> patch() {
    this.method(HttpMethod.PATCH);
    return this.execute();
  }

  @Comment("鎵ц璇锋眰")
  public ResponseEntity<?> execute() {
    if (!this.params.isEmpty()) {
      String queryString =
          this.params.entrySet().stream()
              .map(
                  it ->
                      it.getValue().stream()
                          .map(value -> it.getKey() + "=" + value)
                          .collect(Collectors.joining("&")))
              .collect(Collectors.joining("&"));
      if (StringUtils.isNotBlank(queryString)) {
        this.url += (this.url.contains("?") ? "&" : "?") + queryString;
      }
    }
    if (!this.data.isEmpty()) {
      this.entity = new HttpEntity<>(this.data, this.httpHeaders);
    } else if (this.entity == null && this.requestBody != null) {
      this.entity = new HttpEntity<>(this.requestBody, this.httpHeaders);
    } else {
      this.entity = new HttpEntity<>(null, this.httpHeaders);
    }
    return template.exchange(url, this.method, entity, responseType, variables);
  }
}

