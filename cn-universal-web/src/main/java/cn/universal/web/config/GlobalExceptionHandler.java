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

package cn.universal.web.config;

import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.json.JSONUtil;
import cn.universal.common.domain.R;
import cn.universal.common.exception.IoTException;
import cn.universal.common.utils.DingTalkUtil;
import cn.universal.common.utils.ErrorUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.CannotGetJdbcConnectionException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

/**
 * @Author 鍒樺埄娴? */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  /** 鏈煡寮傚父澶勭悊 */
  @ExceptionHandler(value = Exception.class)
  @ResponseBody
  public R exceptionHandler(Exception e) {
    // 鎶婇敊璇俊鎭緭鍏ュ埌鏃ュ織涓?    log.error("鏈煡寮傚父: {}", e.getMessage(), e);
    return R.error("鏈煡閿欒: " + e.getMessage());
  }

  /**
   * spring-validate澶勭悊
   *
   * @param exception 閿欒
   * @return 杩斿洖淇℃伅
   */
  @ExceptionHandler(value = {BindException.class, MethodArgumentNotValidException.class})
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public Object bindExceptionHandle(Exception exception) {
    List<Map<String, String>> validationResultList = new ArrayList<>();
    Iterator iterator;
    if (exception instanceof BindException) {
      iterator = ((BindException) exception).getBindingResult().getFieldErrors().iterator();
    } else {
      iterator =
          ((MethodArgumentNotValidException) exception)
              .getBindingResult()
              .getFieldErrors()
              .iterator();
    }

    while (iterator.hasNext()) {
      FieldError error = (FieldError) iterator.next();
      Map<String, String> validationResult = new HashMap();
      validationResult.put("message", error.getDefaultMessage());
      validationResult.put("param", error.getField());
      validationResultList.add(validationResult);
    }
    log.error(JSONUtil.toJsonStr(validationResultList));
    return R.error(JSONUtil.toJsonStr(validationResultList));
  }

  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public R handleNoMethodxception(HttpRequestMethodNotSupportedException e) {
    return R.error(e.getMessage());
  }

  @ExceptionHandler(IllegalArgumentException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public R handleIllegalArgumentxception(IllegalArgumentException e) {
    return R.error(e.getMessage());
  }

  @ExceptionHandler(NoHandlerFoundException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public R handlerNoFoundException(Exception e) {
    log.error(e.getMessage(), e);
    return R.error(404, "璺緞涓嶅瓨鍦紝璇锋鏌ヨ矾寰勬槸鍚︽纭?);
  }

  // @ExceptionHandler(DuplicateKeyException.class)
  // public DataRet<String> handleDuplicateKeyException(DuplicateKeyException e) {
  // log.error(e.getMessage(), e);
  // return DataRet.error("鏁版嵁搴撲腑宸插瓨鍦ㄨ璁板綍");
  // }

  @ExceptionHandler(RuntimeException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public R handleException(RuntimeException e) {
    log.error("杩愯寮傚父: {}", e.getMessage(), e);
    return R.error("杩愯寮傚父: " + e.getMessage());
  }

  @ExceptionHandler(IoTException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public R handleException(IoTException e) {
    log.warn("biz寮傚父={}", ExceptionUtil.getSimpleMessage(e));
    return R.error(e.getCode(), e.getMessage());
  }

  @ExceptionHandler(value = {DataAccessException.class, CannotGetJdbcConnectionException.class})
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public R handleMysql(Exception e) {
    log.error("鏁版嵁搴撳紓甯革紝璇峰強鏃跺鐞?{}", ErrorUtil.errorInfoToString(e));
    DingTalkUtil.send("鏁版嵁搴撳紓甯革紝璇峰強鏃跺鐞? + ExceptionUtil.getSimpleMessage(e));
    return R.error("鏁版嵁搴撳紓甯革紝璇疯仈绯荤鐞嗗憳");
  }

  /** 澶勭悊璁よ瘉寮傚父 */
  @ExceptionHandler(AuthenticationException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public void handleAuthenticationException(
      AuthenticationException exception, HttpServletRequest request, HttpServletResponse response)
      throws IOException {
    log.warn("OAuth2 璁よ瘉澶辫触: {}", exception.getMessage());
    // 璁剧疆鍝嶅簲澶?    response.setStatus(HttpStatus.UNAUTHORIZED.value());
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    response.setCharacterEncoding("UTF-8");

    // 鏋勫缓閿欒鍝嶅簲
    Map<String, Object> errorResponse = new HashMap<>();
    errorResponse.put("error", "authentication_failed");
    errorResponse.put("error_description", getErrorMessage(exception));
    errorResponse.put("timestamp", System.currentTimeMillis());
    errorResponse.put("path", request.getRequestURI());

    // 鍐欏叆鍝嶅簲浣?    response.getWriter().write(JSONUtil.toJsonStr(errorResponse));
  }

  /** 澶勭悊 OAuth2 璁よ瘉寮傚父 */
  @ExceptionHandler(OAuth2AuthenticationException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public void handleOAuth2AuthenticationException(
      OAuth2AuthenticationException exception,
      HttpServletRequest request,
      HttpServletResponse response)
      throws IOException {

    log.warn("OAuth2 璁よ瘉寮傚父: {}", exception.getMessage());

    // 璁剧疆鍝嶅簲澶?    response.setStatus(HttpStatus.UNAUTHORIZED.value());
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    response.setCharacterEncoding("UTF-8");

    // 鏋勫缓閿欒鍝嶅簲
    Map<String, Object> errorResponse = new HashMap<>();
    OAuth2Error error = exception.getError();
    errorResponse.put("error", error.getErrorCode());
    errorResponse.put(
        "error_description",
        error.getDescription() != null ? error.getDescription() : error.getErrorCode());
    errorResponse.put("timestamp", System.currentTimeMillis());
    errorResponse.put("path", request.getRequestURI());

    // 鍐欏叆鍝嶅簲浣?    response.getWriter().write(JSONUtil.toJsonStr(errorResponse));
  }

  /** 鑾峰彇閿欒淇℃伅 */
  private String getErrorMessage(AuthenticationException exception) {
    if (exception instanceof BadCredentialsException) {
      return exception.getMessage();
    }

    // 榛樿閿欒淇℃伅
    return "璁よ瘉澶辫触: " + exception.getMessage();
  }
}

