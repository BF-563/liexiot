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

package cn.universal.core.protocol.jscrtipt;

import cn.hutool.core.codec.Base64Decoder;
import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.HexUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import cn.universal.common.exception.CodecException;
import cn.universal.common.exception.IoTException;
import cn.universal.core.protocol.request.ProtocolDecodeRequest;
import cn.universal.core.protocol.request.ProtocolEncodeRequest;
import cn.universal.core.protocol.support.ProtocolCodecLoader;
import cn.universal.core.protocol.support.ProtocolCodecSupport;
import cn.universal.core.protocol.support.ProtocolCodecSupportWrapper;
import cn.universal.core.protocol.support.ProtocolCodecWrapper;
import cn.universal.core.protocol.support.ProtocolSupportDefinition;
import java.nio.charset.Charset;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.script.Bindings;
import javax.script.Invocable;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.SimpleScriptContext;
import lombok.extern.slf4j.Slf4j;

/**
 * jar鍔犺В瀵嗘彃浠舵敮鎸侊紝鍔ㄦ€佸姞杞絡ar鍖? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/8/9 19:28
 */
@Slf4j
public class ProtocolCodecJscript extends ProtocolCodecSupportWrapper
    implements ProtocolCodecLoader, ProtocolCodecSupport, ProtocolCodecWrapper {

  private final Map<String, Invocable> codecJscriptProvider = new ConcurrentHashMap();

  private final Map<String, Set<String>> methodCache = new ConcurrentHashMap<>();

  private final ScriptEngineManager factory = new ScriptEngineManager();

  private ProtocolCodecJscript() {}

  private static class ProtocolCodecJscriptProviderHoler {

    private static ProtocolCodecJscript INSTANCE = new ProtocolCodecJscript();
  }

  public static ProtocolCodecJscript getInstance() {
    return ProtocolCodecJscriptProviderHoler.INSTANCE;
  }

  @Override
  public String getProviderType() {
    return "jscript";
  }

  @Override
  public void load(ProtocolSupportDefinition definition) throws CodecException {
    try {
      Map<String, Object> config = definition.getConfiguration();
      // JS鍘熷浠ｇ爜
      String location =
          (String)
              Optional.ofNullable(config.get("location"))
                  .map(String::valueOf)
                  .orElseThrow(
                      () -> {
                        return new IoTException(
                            "javascript source code not exist, can not do encode or decode ");
                      });
      // 鑾峰彇鎻愪緵鑰?浜у搧鍞竴
      String provider =
          (String)
              Optional.ofNullable(config.get("provider"))
                  .map(String::valueOf)
                  .map(String::trim)
                  .orElseThrow(
                      () -> {
                        return new IllegalArgumentException("provider");
                      });
      // 鍒濆鍖?- 浣跨敤 GraalJS 鏇夸唬 Nashorn
      ScriptEngine engine = factory.getEngineByName("graal.js");
      if (engine == null) {
        // 濡傛灉 GraalJS 涓嶅彲鐢紝灏濊瘯浣跨敤 JavaScript 寮曟搸
        engine = factory.getEngineByName("JavaScript");
      }
      if (engine == null) {
        throw new CodecException(
            "No JavaScript engine available. Please ensure GraalJS is in classpath.");
      }
      // 鍔犺浇javascript es5鐨勮娉?      if (location.startsWith("http://") || location.startsWith("https://")) {
        engine.eval(HttpUtil.downloadString(location, Charset.defaultCharset()));
      } else {
        engine.eval(location);
      }
      // 澶勭悊鍐呴儴瀹炵幇浜嗗摢浜涙柟娉?      evalMethodCache(definition, engine);
      Invocable invocable = (Invocable) engine;
      codecJscriptProvider.put(provider, invocable);
    } catch (Exception e) {
      String error = ExceptionUtil.getMessage(e);
      log.error("鍔犺浇jscript缂栬В鐮佸嚭閿?{}", error);
      throw new CodecException(error);
    }
  }

  private void evalMethodCache(ProtocolSupportDefinition definition, ScriptEngine engine) {
    SimpleScriptContext scriptContext = (SimpleScriptContext) engine.getContext();
    List<Integer> scopes = scriptContext.getScopes();
    Set<String> methods = new HashSet<>();
    for (Integer ints : scopes) {
      Bindings bindings = scriptContext.getBindings(ints);
      if (MapUtil.isNotEmpty(bindings)) {
        bindings.forEach(
            (k, v) -> {
              methods.add(k);
            });
      }
    }
    methodCache.put(definition.getId(), methods);
  }

  @Override
  public String decode(ProtocolDecodeRequest decodeRequest) throws CodecException {
    if (!codecJscriptProvider.containsKey(decodeRequest.getDefinition().getProvider())) {
      load(decodeRequest.getDefinition());
    }
    // 濡傛灉缂栬В鐮佸唴閮ㄤ笉鍖呭惈decode鏂规硶锛屽垯鐩存帴杩斿洖鍘熶覆
    if (methodCache.get(decodeRequest.getDefinition().getId()) == null
        || !methodCache
            .get(decodeRequest.getDefinition().getId())
            .contains(CodecMethod.decode.name())) {
      return decodeRequest.getPayload();
    }
    Invocable invocable = codecJscriptProvider.get(decodeRequest.getDefinition().getProvider());
    try {
      Boolean needBs4Decode =
          (Boolean)
              decodeRequest.getDefinition().getConfiguration().getOrDefault("needBs4Decode", false);
      String payload = decodeRequest.getPayload();
      // 鍙戠幇鏄疊se64锛岃繘琛岃В鐮佷笖鍋?6杩涘埗杞崲
      // 杩欏潡鐨勫瓨鍦ㄦ槸鏈変簤璁紝鐞嗚鏄湁缂栬В鐮佸疄鐜?      if (needBs4Decode) {
        payload = HexUtil.encodeHexStr(Base64Decoder.decode(payload));
      }
      Object result =
          invocable.invokeFunction(CodecMethod.decode.name(), payload, decodeRequest.getContext());
      return str(result);
    } catch (Exception e) {
      String error = ExceptionUtil.getMessage(e);
      log.info("璁惧 js 瑙ｇ爜 payload = {}", decodeRequest.getPayload());
      log.error(
          "浜у搧鍨嬪彿={} 鎻愪緵鑰?{} Jscript瑙ｇ爜澶辫触={}",
          decodeRequest.getDefinition().getId(),
          decodeRequest.getDefinition().getProvider(),
          e);
      throw new CodecException(error);
    }
  }

  @Override
  public String encode(ProtocolEncodeRequest encodeRequest) throws CodecException {
    if (!codecJscriptProvider.containsKey(encodeRequest.getDefinition().getProvider())) {
      load(encodeRequest.getDefinition());
    }
    // 濡傛灉缂栬В鐮佸唴閮ㄤ笉鍖呭惈 encode 鏂规硶锛屽垯鐩存帴杩斿洖鍘熶覆
    if (methodCache.get(encodeRequest.getDefinition().getId()) == null
        || !methodCache
            .get(encodeRequest.getDefinition().getId())
            .contains(CodecMethod.encode.name())) {
      return encodeRequest.getPayload();
    }
    Invocable invocable = codecJscriptProvider.get(encodeRequest.getDefinition().getProvider());
    try {
      Object result =
          invocable.invokeFunction(
              CodecMethod.encode.name(), encodeRequest.getPayload(), encodeRequest.getContext());
      return str(result);
    } catch (Exception e) {
      String error = ExceptionUtil.getMessage(e);
      log.error(
          "浜у搧鍨嬪彿={} 鎻愪緵鑰?{} Jscript缂栫爜澶辫触={}",
          encodeRequest.getDefinition().getId(),
          encodeRequest.getDefinition().getProvider(),
          e);
      throw new CodecException(error);
    }
  }

  @Override
  public void remove(String provider) {
    if (StrUtil.isNotBlank(provider)) {
      codecJscriptProvider.remove(provider);
    }
  }

  @Override
  public void load(String provider, Object providerImpl) {}

  @Override
  public String preDecode(ProtocolDecodeRequest protocolDecodeRequest) throws CodecException {
    if (!codecJscriptProvider.containsKey(protocolDecodeRequest.getDefinition().getProvider())) {
      load(protocolDecodeRequest.getDefinition());
    }
    // 濡傛灉缂栬В鐮佸唴閮ㄤ笉鍖呭惈 preDecode 鏂规硶锛屽垯鐩存帴杩斿洖鍘熶覆
    if (methodCache.get(protocolDecodeRequest.getDefinition().getId()) == null
        || !methodCache
            .get(protocolDecodeRequest.getDefinition().getId())
            .contains(CodecMethod.preDecode.name())) {
      return protocolDecodeRequest.getPayload();
    }
    Invocable invocable =
        codecJscriptProvider.get(protocolDecodeRequest.getDefinition().getProvider());
    try {
      Object result =
          invocable.invokeFunction(
              CodecMethod.preDecode.name(), protocolDecodeRequest.getPayload(),protocolDecodeRequest.getContext());
      return str(result);
    } catch (Exception e) {
      String error = ExceptionUtil.getMessage(e);
      log.error(
          "浜у搧鍨嬪彿={} 鎻愪緵鑰?{} Jscript棰勭紪鐮佸け璐?{}",
          protocolDecodeRequest.getDefinition().getId(),
          protocolDecodeRequest.getDefinition().getProvider(),
          e);
      throw new CodecException(error);
    }
  }

  // 鍦≒rotocolCodecJscript绫讳腑瀹炵幇isLoaded鏂规硶
  @Override
  public boolean isLoaded(String provider, CodecMethod codecMethod) {
    // 妫€鏌rovider鏄惁鏄惁宸插姞杞藉埌缂撳瓨涓?    if (!codecJscriptProvider.containsKey(provider)) {
      return false;
    }
    // 妫€鏌ユ槸鍚︽槸鍚﹀寘鍚洰鏍囨柟娉曪紙鍙€夛紝鏍规嵁瀹為檯闇€姹傚喅瀹?    Set<String> methods = methodCache.get(provider);
    if (methods == null) {
      return false;
    }
    return methods.contains(codecMethod.name());
  }

  @Override
  public String iotToYour(ProtocolEncodeRequest encodeRequest) throws CodecException {
    if (!codecJscriptProvider.containsKey(encodeRequest.getDefinition().getProvider())) {
      load(encodeRequest.getDefinition());
    }
    // 濡傛灉缂栬В鐮佸唴閮ㄤ笉鍖呭惈 iotToYour 鏂规硶锛屽垯浣跨敤encode鏂规硶
    if (methodCache.get(encodeRequest.getDefinition().getId()) == null
        || !methodCache
            .get(encodeRequest.getDefinition().getId())
            .contains(CodecMethod.iotToYour.name())) {
      return encode(encodeRequest);
    }
    Invocable invocable = codecJscriptProvider.get(encodeRequest.getDefinition().getProvider());
    try {
      Object result =
          invocable.invokeFunction(
              CodecMethod.iotToYour.name(), encodeRequest.getPayload(), encodeRequest.getContext());
      return str(result);
    } catch (Exception e) {
      String error = ExceptionUtil.getMessage(e);
      log.error(
          "浜у搧鍨嬪彿={} 鎻愪緵鑰?{} Jscript iotToYour澶辫触={}",
          encodeRequest.getDefinition().getId(),
          encodeRequest.getDefinition().getProvider(),
          e);
      throw new CodecException(error);
    }
  }

  @Override
  public String yourToIot(ProtocolDecodeRequest decodeRequest) throws CodecException {
    if (!codecJscriptProvider.containsKey(decodeRequest.getDefinition().getProvider())) {
      load(decodeRequest.getDefinition());
    }
    // 濡傛灉缂栬В鐮佸唴閮ㄤ笉鍖呭惈 yourToIot 鏂规硶锛屽垯浣跨敤decode鏂规硶
    if (methodCache.get(decodeRequest.getDefinition().getId()) == null
        || !methodCache
            .get(decodeRequest.getDefinition().getId())
            .contains(CodecMethod.yourToIot.name())) {
      return decode(decodeRequest);
    }
    Invocable invocable = codecJscriptProvider.get(decodeRequest.getDefinition().getProvider());
    try {
      Object result =
          invocable.invokeFunction(
              CodecMethod.yourToIot.name(), decodeRequest.getPayload(), decodeRequest.getContext());
      return str(result);
    } catch (Exception e) {
      String error = ExceptionUtil.getMessage(e);
      log.error(
          "浜у搧鍨嬪彿={} 鎻愪緵鑰?{} Jscript yourToIot澶辫触={}",
          decodeRequest.getDefinition().getId(),
          decodeRequest.getDefinition().getProvider(),
          e);
      throw new CodecException(error);
    }
  }
}

