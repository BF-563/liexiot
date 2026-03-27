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

package cn.universal.http.protocol.service;

import cn.universal.common.exception.CodecException;
import cn.universal.core.message.UPRequest;
import cn.universal.core.protocol.support.ProtocolCodecSupport.CodecMethod;
import cn.universal.core.service.ICodecService;
import cn.universal.http.protocol.enums.HTTPCodecMethod;
import cn.universal.http.protocol.protocol.HTTPProtocolCodecLoader;
import cn.universal.http.protocol.protocol.HTTPProtocolSupportDefinition;
import cn.universal.http.protocol.protocol.HTTPProtocolUniversalCodec;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * HTTP缁熶竴缂栬В鐮佹湇鍔? *
 * <p>涓撻棬澶勭悊HTTP鍗忚鐨勭紪瑙ｇ爜锛岃仛鍚圚TTPProtocolCodecLoader鍔熻兘锛屾敮鎸佺粺涓€鐨凜odecMethod
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/01/20
 */
@Slf4j
@Service
public class HTTPUniversalCodecService implements HTTPProtocolCodecLoader, IHTTPCodecService {

  @Autowired private ICodecService codecService;

  private final HTTPProtocolUniversalCodec httpProtocolUniversalCodec =
      HTTPProtocolUniversalCodec.getInstance();

  /**
   * HTTP缂栬В鐮?- 鏀寔缁熶竴鐨凜odecMethod
   *
   * @param productKey 浜у搧Key
   * @param payload 鍘熷鏁版嵁
   * @param codecMethod 缂栬В鐮佹柟娉?   * @return 缂栬В鐮佺粨鏋?   */
  @Override
  public String httpCodec(String productKey, String payload, CodecMethod codecMethod) {
    String result = "";

    if (!httpProtocolUniversalCodec.isLoaded(productKey)) {
      try {
        load(productKey, CodecMethod.decode);
      } catch (CodecException e) {
        log.error("鍔犺浇HTTP缂栬В鐮佸櫒澶辫触: productKey={}", productKey, e);
      }
    }

    long t1 = System.currentTimeMillis();
    try {
      result =
          switch (codecMethod) {
            case decode -> httpProtocolUniversalCodec.decode(productKey, payload);
            case encode -> httpProtocolUniversalCodec.encode(productKey, payload);
            case preDecode ->
                httpProtocolUniversalCodec.decode(productKey, payload); // HTTP娌℃湁preDecode锛屼娇鐢╠ecode
            case codecAdd -> httpProtocolUniversalCodec.add(productKey, payload);
            case codecDelete -> httpProtocolUniversalCodec.delete(productKey, payload);
            case codecUpdate -> httpProtocolUniversalCodec.update(productKey, payload);
            case codecQuery -> httpProtocolUniversalCodec.query(productKey, payload);
            case iotToYour -> httpProtocolUniversalCodec.iotToYour(productKey, payload);
            case yourToIot -> httpProtocolUniversalCodec.yourToIot(productKey, payload);
            case codecFunction ->
                httpProtocolUniversalCodec.iotToYour(productKey, payload); // 鏄犲皠鍒癷otToYour
            case codecOther ->
                httpProtocolUniversalCodec.yourToIot(productKey, payload); // 鏄犲皠鍒皔ourToIot
            default -> {
              log.warn("HTTP涓嶆敮鎸佺殑缂栬В鐮佹柟娉? {}", codecMethod);
              yield payload;
            }
          };
    } catch (Exception e) {
      log.error("productKey={} 鍘熷鎶ユ枃={} HTTP缂栬В鐮佹姤閿?, productKey, payload, e);
      result = "缂栬В鐮佸け璐? " + e.getMessage();
    }

    long t2 = System.currentTimeMillis();
    log.info(
        "HTTP缂栬В鐮?productKey={} 鍘熷鎶ユ枃={} {}={} 鑰楁椂={}ms",
        productKey,
        payload,
        codecMethod,
        result,
        (t2 - t1));
    return result;
  }

  /** 浣跨敤缁熶竴缂栬В鐮佹湇鍔＄殑decode鏂规硶 */
  public <R> List<R> decode(
      String productKey, String payload, Object context, Class<R> elementType) {
    return codecService.decode(productKey, payload, context, elementType);
  }

  /** 浣跨敤缁熶竴缂栬В鐮佹湇鍔＄殑encode鏂规硶 */
  public String encode(String productKey, String payload) {
    return codecService.encode(productKey, payload);
  }

  /** 浣跨敤缁熶竴缂栬В鐮佹湇鍔＄殑preDecode鏂规硶 */
  public UPRequest preDecode(String productKey, String payload) {
    return codecService.preDecode(productKey, payload,null);
  }

  /** 浣跨敤缁熶竴缂栬В鐮佹湇鍔＄殑閫氱敤codec鏂规硶 */
  public String codec(String productKey, String payload, CodecMethod codecMethod) {
    return codecService.codec(productKey, payload, codecMethod);
  }

  @Override
  public void load(String productKey, CodecMethod codecMethod) throws CodecException {
    log.debug("鍔犺浇HTTP缂栬В鐮佸櫒: productKey={}, method={}", productKey, codecMethod);
    // 杩欓噷鍙互娣诲姞HTTP缂栬В鐮佸櫒鐨勫姞杞介€昏緫
  }

  /**
   * 妫€鏌ユ槸鍚︽敮鎸丠TTP缂栬В鐮?   *
   * @param productKey 浜у搧Key
   * @return 鏄惁鏀寔
   */
  @Override
  public boolean support(String productKey) {
    return httpProtocolUniversalCodec.isLoaded(productKey);
  }

  /** 瀹炵幇HTTPProtocolCodecLoader鎺ュ彛鐨勬柟娉?*/
  @Override
  public void load(HTTPProtocolSupportDefinition definition, HTTPCodecMethod codecMethod)
      throws CodecException {
    // 灏咹TTPCodecMethod杞崲涓篊odecMethod
    CodecMethod unifiedMethod = convertToUnifiedMethod(codecMethod);
    load(definition.getProductKey(), unifiedMethod);
  }

  @Override
  public void remove(String protocol) {
    log.debug("绉婚櫎HTTP缂栬В鐮佸櫒: protocol={}", protocol);
  }

  @Override
  public String codecAdd(String productKey, String payload) throws CodecException {
    return httpCodec(productKey, payload, CodecMethod.codecAdd);
  }

  @Override
  public String codecDelete(String productKey, String payload) throws CodecException {
    return httpCodec(productKey, payload, CodecMethod.codecDelete);
  }

  @Override
  public String codecUpdate(String productKey, String payload) throws CodecException {
    return httpCodec(productKey, payload, CodecMethod.codecUpdate);
  }

  @Override
  public String codecQuery(String productKey, String payload) throws CodecException {
    return httpCodec(productKey, payload, CodecMethod.codecQuery);
  }

  @Override
  public boolean isLoaded(String productKey) {
    return httpProtocolUniversalCodec.isLoaded(productKey);
  }

  @Override
  public String execute(String productKey, String payload, CodecMethod codecMethod)
      throws CodecException {
    return httpCodec(productKey, payload, codecMethod);
  }

  /** 灏咹TTPCodecMethod杞崲涓虹粺涓€鐨凜odecMethod */
  private CodecMethod convertToUnifiedMethod(HTTPCodecMethod httpMethod) {
    return switch (httpMethod) {
      case decode -> CodecMethod.decode;
      case encode -> CodecMethod.encode;
      case preDecode -> CodecMethod.preDecode;
      case codecAdd -> CodecMethod.codecAdd;
      case codecDelete -> CodecMethod.codecDelete;
      case codecUpdate -> CodecMethod.codecUpdate;
      case codecQuery -> CodecMethod.codecQuery;
      case iotToYour -> CodecMethod.iotToYour;
      case yourToIot -> CodecMethod.yourToIot;
      case codecFunction -> CodecMethod.codecFunction;
      case codecOther -> CodecMethod.codecOther;
    };
  }
}

