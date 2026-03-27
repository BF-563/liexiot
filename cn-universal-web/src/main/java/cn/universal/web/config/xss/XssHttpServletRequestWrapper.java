/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 鏈枃浠剁敱 gitee.com/LiexIoT 寮€鍙戝苟鎷ユ湁鐗堟潈锛屾湭缁忔巿鏉冧弗绂佹搮鑷晢鐢ㄣ€佸鍒舵垨浼犳挱銆? * @Author: gitee.com/LiexIoT
 * @Email: wo8335224@gmail.com
 * @Wechat: outlookFil
 *
 *
 */

package cn.universal.web.config.xss;

import cn.hutool.core.util.StrUtil;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

/** XSS杩囨护 @Author Chill */
public class XssHttpServletRequestWrapper extends HttpServletRequestWrapper {

  /** 娌¤鍖呰杩囩殑HttpServletRequest锛堢壒娈婂満鏅?闇€瑕佽嚜宸辫繃婊わ級 */
  private final HttpServletRequest orgRequest;

  /** 缂撳瓨鎶ユ枃,鏀寔澶氭璇诲彇娴?*/
  private byte[] body;

  /** html杩囨护 */
  private static final XssHtmlFilter HTML_FILTER = new XssHtmlFilter();

  public XssHttpServletRequestWrapper(HttpServletRequest request) {
    super(request);
    orgRequest = request;
  }

  @Override
  public BufferedReader getReader() throws IOException {
    return new BufferedReader(new InputStreamReader(getInputStream()));
  }

  @Override
  public ServletInputStream getInputStream() throws IOException {
    if (super.getHeader(HttpHeaders.CONTENT_TYPE) == null) {
      return super.getInputStream();
    }

    if (super.getHeader(HttpHeaders.CONTENT_TYPE).startsWith(MediaType.MULTIPART_FORM_DATA_VALUE)) {
      return super.getInputStream();
    }

    if (body == null) {
      body = xssEncode(getRequestBody(super.getInputStream())).getBytes();
    }

    final ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(body);

    return new ServletInputStream() {

      @Override
      public int read() {
        return byteArrayInputStream.read();
      }

      @Override
      public boolean isFinished() {
        return false;
      }

      @Override
      public boolean isReady() {
        return false;
      }

      @Override
      public void setReadListener(ReadListener readListener) {}
    };
  }

  @Override
  public String getParameter(String name) {
    String value = super.getParameter(xssEncode(name));
    if (StrUtil.isNotBlank(value)) {
      value = xssEncode(value);
    }
    return value;
  }

  @Override
  public String[] getParameterValues(String name) {
    String[] parameters = super.getParameterValues(name);
    if (parameters == null || parameters.length == 0) {
      return null;
    }

    for (int i = 0; i < parameters.length; i++) {
      parameters[i] = xssEncode(parameters[i]);
    }
    return parameters;
  }

  @Override
  public Map<String, String[]> getParameterMap() {
    Map<String, String[]> map = new LinkedHashMap<>();
    Map<String, String[]> parameters = super.getParameterMap();
    for (String key : parameters.keySet()) {
      String[] values = parameters.get(key);
      for (int i = 0; i < values.length; i++) {
        values[i] = xssEncode(values[i]);
      }
      map.put(key, values);
    }
    return map;
  }

  @Override
  public String getHeader(String name) {
    String value = super.getHeader(xssEncode(name));
    if (StrUtil.isNotBlank(value)) {
      value = xssEncode(value);
    }
    return value;
  }

  private String xssEncode(String input) {
    return HTML_FILTER.filter(input);
  }

  /**
   * 鑾峰彇鍒濆request
   *
   * @return HttpServletRequest
   */
  public HttpServletRequest getOrgRequest() {
    return orgRequest;
  }

  /**
   * 鑾峰彇鍒濆request
   *
   * @param request request
   * @return HttpServletRequest
   */
  public static HttpServletRequest getOrgRequest(HttpServletRequest request) {
    if (request instanceof XssHttpServletRequestWrapper) {
      return ((XssHttpServletRequestWrapper) request).getOrgRequest();
    }
    return request;
  }

  private String getRequestBody(ServletInputStream servletInputStream) {
    StringBuilder sb = new StringBuilder();
    BufferedReader reader = null;
    try {
      reader =
          new BufferedReader(new InputStreamReader(servletInputStream, StandardCharsets.UTF_8));
      String line;
      while ((line = reader.readLine()) != null) {
        sb.append(line);
      }
    } catch (IOException e) {
      e.printStackTrace();
    } finally {
      if (servletInputStream != null) {
        try {
          servletInputStream.close();
        } catch (IOException e) {
          e.printStackTrace();
        }
      }
      if (reader != null) {
        try {
          reader.close();
        } catch (IOException e) {
          e.printStackTrace();
        }
      }
    }
    return sb.toString();
  }
}

