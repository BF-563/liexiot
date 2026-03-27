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

package cn.universal.core.protocol.magic;

import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.util.StrUtil;
import cn.universal.common.exception.CodecException;
import cn.universal.common.exception.IoTException;
import cn.universal.core.engine.MagicScript;
import cn.universal.core.engine.MagicScriptContext;
import cn.universal.core.engine.runtime.MagicScriptRuntime;
import cn.universal.core.protocol.request.ProtocolDecodeRequest;
import cn.universal.core.protocol.request.ProtocolEncodeRequest;
import cn.universal.core.protocol.support.ProtocolCodecLoader;
import cn.universal.core.protocol.support.ProtocolCodecSupport;
import cn.universal.core.protocol.support.ProtocolCodecSupportWrapper;
import cn.universal.core.protocol.support.ProtocolCodecWrapper;
import cn.universal.core.protocol.support.ProtocolSupportDefinition;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;

/**
 * magic 鑴氭湰寮曟搸
 *
 * <p>https://gitee.com/ssssssss-team/magic-script
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2023/05/19 19:28
 */
@Slf4j

public class ProtocolCodecMagic extends ProtocolCodecSupportWrapper
    implements ProtocolCodecLoader, ProtocolCodecSupport, ProtocolCodecWrapper {

  /** 缂栫爜 */
  private final Map<String, MagicScript> magicEncoderProvider = new ConcurrentHashMap<>();

  /** 瑙ｇ爜 */
  private final Map<String, MagicScript> magicDecoderProvider = new ConcurrentHashMap<>();

  /** 瑙ｇ爜鍓嶇疆瑙ｆ瀽 */
  private final Map<String, MagicScript> magicPreDecoderProvider = new ConcurrentHashMap<>();

  /** 鍗忚鏂规硶缂撳瓨 */
  private final Map<String, Set<String>> methodCache = new ConcurrentHashMap<>();

  private ProtocolCodecMagic() {}

  private static class ProtocolCodecJscriptProviderHoler {

    private static ProtocolCodecMagic INSTANCE = new ProtocolCodecMagic();
  }

  public static ProtocolCodecMagic getInstance() {
    return ProtocolCodecJscriptProviderHoler.INSTANCE;
  }

  @Override
  public String getProviderType() {
    return "magic";
  }

  @Override
  public void load(ProtocolSupportDefinition definition) {
    return;
  }

  private void load(ProtocolSupportDefinition definition, CodecMethod codecMethod)
      throws CodecException {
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
                            "magic engine source code not exist, can not do encode or decode ");
                      });
      // 鑾峰彇鎻愪緵鑰?浜у搧鍞竴
      String provider =
          (String)
              Optional.ofNullable(config.get("provider"))
                  .map(String::valueOf)
                  .map(String::trim)
                  .orElseThrow(
                      () -> {
                        return new CodecException("provider 涓嶈兘涓虹┖");
                      });
      // magic 鏂规硶璋冪敤蹇呴』浣跨敤return 鏂规硶鍚?鍙傛暟);
      switch (codecMethod) {
        case decode:
          location = location + "  \n return decode(payload,context);";
          break;
        case encode:
          location = location + "  \n return encode(payload,context);";
          break;
        case preDecode:
          location = location + "  \n return preDecode(payload,context);";
          break;
        case codecAdd:
          location = location + "  \n return codecAdd(payload,context);";
          break;
        case codecDelete:
          location = location + "  \n return codecDelete(payload,context);";
          break;
        case codecUpdate:
          location = location + "  \n return codecUpdate(payload,context);";
          break;
        case codecQuery:
          location = location + "  \n return codecQuery(payload,context);";
          break;
        case iotToYour:
          location = location + "  \n return iotToYour(payload,context);";
          break;
        case yourToIot:
          location = location + "  \n return yourToIot(payload,context);";
          break;
        default:
          location = location + "  \n return encode(payload,context);";
          break;
      }
      // 鍒濆鍖?      long t = System.currentTimeMillis();
      MagicScript script = MagicScript.create(location, null);
      MagicScriptRuntime compile = script.compile();
      // 澶勭悊鍐呴儴瀹炵幇浜嗗摢浜涙柟娉?      evalMethodCache(provider, compile);
      log.info("缂栬瘧鑰楁椂锛歿}", (System.currentTimeMillis() - t) + "ms");
      t = System.currentTimeMillis();
      if (codecMethod.equals(CodecMethod.decode)) {
        magicDecoderProvider.put(provider, script);
      } else if (codecMethod.equals(CodecMethod.preDecode)) {
        magicPreDecoderProvider.put(provider, script);
      } else {
        magicEncoderProvider.put(provider, script);
      }
    } catch (Exception e) {
      String error = ExceptionUtil.getRootCauseMessage(e);
      log.error("鍔犺浇magic缂栬В鐮佸嚭閿?{}", e);
      throw new CodecException(error);
    }
  }

  private void evalMethodCache(String provider, MagicScriptRuntime compile) {
    String[] varNames = compile.getVarNames();
    if (varNames != null && varNames.length > 0) {
      Set<String> methods = new HashSet<>();
      Set<String> collect =
          Stream.of(CodecMethod.values()).map(Enum::name).collect(Collectors.toSet());
      for (String method : varNames) {
        if (collect.contains(method)) {
          methods.add(method);
        }
      }
      methodCache.put(provider, methods);
      log.info("evalMethodCache provider={}, methods={}", provider, methods);
    }
  }

  @Override
  public String decode(ProtocolDecodeRequest decodeRequest) throws CodecException {
    try {
      if (!magicDecoderProvider.containsKey(decodeRequest.getDefinition().getProvider())) {
        // 澧炲姞鍚屾閿侊紝闃叉寮傚父
        synchronized (magicDecoderProvider) {
          log.info(
              "magic decoder not exist,key={}, start reload ",
              decodeRequest.getDefinition().getProvider());
          load(decodeRequest.getDefinition(), CodecMethod.decode);
        }
      }
      // 濡傛灉缂栬В鐮佸唴閮ㄤ笉鍖呭惈decode鏂规硶锛屽垯鐩存帴杩斿洖鍘熶覆
      if (methodCache.get(decodeRequest.getDefinition().getId()) == null
          || !methodCache
              .get(decodeRequest.getDefinition().getId())
              .contains(ProtocolCodecSupport.CodecMethod.decode.name())) {
        return decodeRequest.getPayload();
      }
      MagicScript magicScript =
          magicDecoderProvider.get(decodeRequest.getDefinition().getProvider());
      MagicScriptContext context = new MagicScriptContext();
      context.set("payload", decodeRequest.getPayload());
      context.set("context", decodeRequest.getContext());
      Object result = magicScript.execute(context);
      return str(result);
    } catch (Exception e) {
      String error = ExceptionUtil.getRootCauseMessage(e);
      log.error(
          "浜у搧鍨嬪彿={} 鎻愪緵鑰?{} magic瑙ｇ爜澶辫触",
          decodeRequest.getDefinition().getId(),
          decodeRequest.getDefinition().getProvider(),
          e);
      throw new CodecException(error);
    }
  }

  @Override
  public String encode(ProtocolEncodeRequest encodeRequest) throws CodecException {
    try {
      if (!magicEncoderProvider.containsKey(encodeRequest.getDefinition().getProvider())) {
        log.info(
            "magic encode not exist,key={}, start reload ",
            encodeRequest.getDefinition().getProvider());
        synchronized (magicEncoderProvider) {
          load(encodeRequest.getDefinition(), CodecMethod.encode);
        }
      }
      // 濡傛灉缂栬В鐮佸唴閮ㄤ笉鍖呭惈 encode 鏂规硶锛屽垯鐩存帴杩斿洖鍘熶覆
      if (methodCache.get(encodeRequest.getDefinition().getId()) == null
          || !methodCache
              .get(encodeRequest.getDefinition().getId())
              .contains(ProtocolCodecSupport.CodecMethod.encode.name())) {
        return encodeRequest.getPayload();
      }
      MagicScript magicScript =
          magicEncoderProvider.get(encodeRequest.getDefinition().getProvider());
      MagicScriptContext context = new MagicScriptContext();
      context.set("payload", encodeRequest.getPayload());
      context.set("context", encodeRequest.getContext());
      Object execute = magicScript.execute(context);
      return str(execute);
    } catch (Exception e) {
      String error = ExceptionUtil.getRootCauseMessage(e);
      log.error(
          "浜у搧鍨嬪彿={} 鎻愪緵鑰?{} magic缂栫爜澶辫触",
          encodeRequest.getDefinition().getId(),
          encodeRequest.getDefinition().getProvider(),
          e);
      throw new CodecException(error);
    }
  }

  @Override
  public void remove(String provider) {
    log.info("寮€濮媟emove magic provider={}", provider);
    if (StrUtil.isNotBlank(provider)) {
      MagicScript encodeV = magicEncoderProvider.remove(provider);
      MagicScript decodeV = magicDecoderProvider.remove(provider);
      MagicScript preDecodeV = magicPreDecoderProvider.remove(provider);
      Set<String> methodV = methodCache.remove(provider);
      log.info(
          "remove encodeV={},decodeV={},preDecodeV={},methodV={}",
          encodeV,
          decodeV,
          preDecodeV,
          methodV);
    }
  }

  @Override
  public void load(String provider, Object providerImpl) {}

  @Override
  public String preDecode(ProtocolDecodeRequest protocolDecodeRequest) throws CodecException {
    try {
      if (!magicPreDecoderProvider.containsKey(
          protocolDecodeRequest.getDefinition().getProvider())) {
        log.info(
            "magic preDecode not exist,key={}, start reload ",
            protocolDecodeRequest.getDefinition().getProvider());
        synchronized (magicPreDecoderProvider) {
          load(protocolDecodeRequest.getDefinition(), CodecMethod.preDecode);
        }
      }
      // 濡傛灉缂栬В鐮佸唴閮ㄤ笉鍖呭惈 preDecode 鏂规硶锛屽垯鐩存帴杩斿洖鍘熶覆
      if (methodCache.get(protocolDecodeRequest.getDefinition().getId()) == null
          || !methodCache
              .get(protocolDecodeRequest.getDefinition().getId())
              .contains(ProtocolCodecSupport.CodecMethod.preDecode.name())) {
        return protocolDecodeRequest.getPayload();
      }
      MagicScript magicScript =
          magicPreDecoderProvider.get(protocolDecodeRequest.getDefinition().getProvider());
      MagicScriptContext context = new MagicScriptContext();
      context.set("payload", protocolDecodeRequest.getPayload());
      context.set("context", protocolDecodeRequest.getContext());
      Object result = magicScript.execute(context);
      return str(result);
    } catch (Exception e) {
      String error = ExceptionUtil.getRootCauseMessage(e);
      log.error(
          "浜у搧鍨嬪彿={} 鎻愪緵鑰?{} magic鍓嶇疆瑙ｇ爜澶辫触{}",
          protocolDecodeRequest.getDefinition().getId(),
          protocolDecodeRequest.getDefinition().getProvider(),
          error);
      throw new CodecException(error);
    }
  }

  // 鍦≒rotocolCodecMagic绫讳腑淇敼isLoaded鏂规硶

  @Override
  public boolean isLoaded(String provider, CodecMethod codecMethod) {
    switch (codecMethod) {
      case decode:
        return magicDecoderProvider.containsKey(provider);
      case encode:
        return magicEncoderProvider.containsKey(provider);
      case preDecode:
        return magicPreDecoderProvider.containsKey(provider);
      case iotToYour:
        return magicEncoderProvider.containsKey(provider); // 浣跨敤encode鐨刾rovider
      case yourToIot:
        return magicDecoderProvider.containsKey(provider); // 浣跨敤decode鐨刾rovider
      default:
        return false;
    }
  }

  @Override
  public String iotToYour(ProtocolEncodeRequest encodeRequest) throws CodecException {
    try {
      if (!magicEncoderProvider.containsKey(encodeRequest.getDefinition().getProvider())) {
        synchronized (magicEncoderProvider) {
          log.info("magic encoder not exist,key={}", encodeRequest.getDefinition().getProvider());
          load(encodeRequest.getDefinition(), CodecMethod.iotToYour);
        }
      }
      // 濡傛灉缂栬В鐮佸唴閮ㄤ笉鍖呭惈 iotToYour 鏂规硶锛屽垯浣跨敤encode鏂规硶
      if (methodCache.get(encodeRequest.getDefinition().getId()) == null
          || !methodCache
              .get(encodeRequest.getDefinition().getId())
              .contains(CodecMethod.iotToYour.name())) {
        return encode(encodeRequest);
      }
      MagicScript magicScript =
          magicEncoderProvider.get(encodeRequest.getDefinition().getProvider());
      MagicScriptContext context = new MagicScriptContext();
      context.set("payload", encodeRequest.getPayload());
      context.set("context", encodeRequest.getContext());
      Object execute = magicScript.execute(context);
      log.debug("execute={}", execute.getClass());
      return str(execute);
    } catch (Exception e) {
      String error = ExceptionUtil.getRootCauseMessage(e);
      log.error(
          "浜у搧鍨嬪彿={} 鎻愪緵鑰?{} magic iotToYour澶辫触",
          encodeRequest.getDefinition().getId(),
          encodeRequest.getDefinition().getProvider(),
          e);
      throw new CodecException(error);
    }
  }

  @Override
  public String yourToIot(ProtocolDecodeRequest decodeRequest) throws CodecException {
    try {
      if (!magicDecoderProvider.containsKey(decodeRequest.getDefinition().getProvider())) {
        log.info("magic decoder not exist,key={}", decodeRequest.getDefinition().getProvider());
        synchronized (magicDecoderProvider) {
          load(decodeRequest.getDefinition(), CodecMethod.yourToIot);
        }
      }
      // 濡傛灉缂栬В鐮佸唴閮ㄤ笉鍖呭惈 yourToIot 鏂规硶锛屽垯浣跨敤decode鏂规硶
      if (methodCache.get(decodeRequest.getDefinition().getId()) == null
          || !methodCache
              .get(decodeRequest.getDefinition().getId())
              .contains(CodecMethod.yourToIot.name())) {
        return decode(decodeRequest);
      }
      MagicScript magicScript =
          magicDecoderProvider.get(decodeRequest.getDefinition().getProvider());
      MagicScriptContext context = new MagicScriptContext();
      context.set("payload", decodeRequest.getPayload());
      context.set("context", decodeRequest.getContext());
      Object result = magicScript.execute(context);
      return str(result);
    } catch (Exception e) {
      String error = ExceptionUtil.getRootCauseMessage(e);
      log.error(
          "浜у搧鍨嬪彿={} 鎻愪緵鑰?{} magic yourToIot澶辫触",
          decodeRequest.getDefinition().getId(),
          decodeRequest.getDefinition().getProvider(),
          e);
      throw new CodecException(error);
    }
  }
}

