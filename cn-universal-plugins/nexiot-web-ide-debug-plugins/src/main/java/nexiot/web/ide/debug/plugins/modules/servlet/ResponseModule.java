package liexiot.web.ide.debug.plugins.modules.servlet;

import cn.universal.core.engine.annotation.Comment;
import liexiot.web.ide.debug.plugins.core.annotation.MagicModule;
import liexiot.web.ide.debug.plugins.core.context.RequestContext;
import liexiot.web.ide.debug.plugins.core.interceptor.ResultProvider;
import liexiot.web.ide.debug.plugins.core.servlet.MagicHttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

/**
 * response妯″潡
 *
 * @author mxd
 */
@MagicModule("response")
public class ResponseModule {

  private final ResultProvider resultProvider;

  public ResponseModule(ResultProvider resultProvider) {
    this.resultProvider = resultProvider;
  }

  /**
   * 鏂囦欢涓嬭浇
   *
   * @param value 鏂囦欢鍐呭
   * @param filename 鏂囦欢鍚?   */
  @Comment("鏂囦欢涓嬭浇")
  public static ResponseEntity<?> download(
      @Comment(name = "value", value = "鏂囦欢鍐呭锛屽`byte[]`") Object value,
      @Comment(name = "filename", value = "鏂囦欢鍚?) String filename)
      throws UnsupportedEncodingException {
    return ResponseEntity.ok()
        .contentType(MediaType.APPLICATION_OCTET_STREAM)
        .header(
            HttpHeaders.CONTENT_DISPOSITION,
            "attachment; filename=" + URLEncoder.encode(filename, "UTF-8"))
        .body(value);
  }

  /**
   * 鑷鏋勫缓鍒嗛〉缁撴灉
   *
   * @param total 鏉℃暟
   * @param values 鏁版嵁鍐呭
   */
  @Comment("杩斿洖鑷畾涔夊垎椤电粨鏋?)
  public Object page(
      @Comment(name = "total", value = "鎬绘潯鏁?) long total,
      @Comment(name = "values", value = "褰撳墠缁撴灉闆?) List<Map<String, Object>> values) {
    return resultProvider.buildPageResult(RequestContext.getRequestEntity(), null, total, values);
  }

  /**
   * 鑷畾涔塲son缁撴灉
   *
   * @param value json鍐呭
   */
  @Comment("鑷畾涔夎繑鍥瀓son鍐呭")
  public ResponseEntity<Object> json(@Comment(name = "value", value = "杩斿洖瀵硅薄") Object value) {
    return ResponseEntity.ok(value);
  }

  /** 娣诲姞Header */
  @Comment("娣诲姞response header")
  public ResponseModule addHeader(
      @Comment(name = "key", value = "header鍚?) String key,
      @Comment(name = "value", value = "header鍊?) String value) {
    if (StringUtils.isNotBlank(key)) {
      MagicHttpServletResponse response = getResponse();
      if (response != null) {
        response.addHeader(key, value);
      }
    }
    return this;
  }

  /** 璁剧疆header */
  @Comment("璁剧疆response header")
  public ResponseModule setHeader(
      @Comment(name = "key", value = "header鍚?) String key,
      @Comment(name = "value", value = "header鍊?) String value) {
    if (StringUtils.isNotBlank(key)) {
      MagicHttpServletResponse response = getResponse();
      if (response != null) {
        response.setHeader(key, value);
      }
    }
    return this;
  }

  /**
   * 鑾峰彇OutputStream
   *
   * @since 1.2.3
   */
  @Comment("鑾峰彇OutputStream")
  public OutputStream getOutputStream() throws IOException {
    MagicHttpServletResponse response = getResponse();
    return response.getOutputStream();
  }

  @Comment("缁堟杈撳嚭锛屾墽琛屾鏂规硶鍚庝笉浼氬缁撴灉杩涜浠讳綍杈撳嚭鍙婂鐞?)
  public NullValue end() {
    return NullValue.INSTANCE;
  }

  private MagicHttpServletResponse getResponse() {
    return RequestContext.getHttpServletResponse();
  }

  /**
   * 灞曠ず鍥剧墖
   *
   * @param value 鍥剧墖鍐呭
   * @param mime 鍥剧墖绫诲瀷锛宨mage/png,image/jpeg,image/gif
   */
  @Comment("杈撳嚭鍥剧墖")
  public ResponseEntity image(
      @Comment(name = "value", value = "鍥剧墖鍐呭锛屽`byte[]`") Object value,
      @Comment(name = "mime", value = "鍥剧墖绫诲瀷锛屽`image/png`銆乣image/jpeg`銆乣image/gif`") String mime) {
    return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, mime).body(value);
  }

  /**
   * 杈撳嚭鏂囨湰
   *
   * @param text 鏂囨湰鍐呭
   */
  @Comment("杈撳嚭鏂囨湰")
  public ResponseEntity text(@Comment(name = "text", value = "鏂囨湰鍐呭") String text) {
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_TYPE, MediaType.TEXT_PLAIN_VALUE)
        .body(text);
  }

  /**
   * 閲嶅畾鍚?   *
   * @param url 鐩爣缃戝潃
   */
  @Comment("閲嶅畾鍚?)
  public NullValue redirect(@Comment(name = "url", value = "鐩爣缃戝潃") String url) throws IOException {
    getResponse().sendRedirect(url);
    return NullValue.INSTANCE;
  }

  public static class NullValue {

    static final NullValue INSTANCE = new NullValue();
  }
}

