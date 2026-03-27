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

package cn.universal.core.protocol.jar;

import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.util.StrUtil;
import cn.universal.common.exception.CodecException;
import cn.universal.core.protocol.jar.downloader.JarDownloader;
import cn.universal.core.protocol.jar.resolver.BeanLocationResolver;
import cn.universal.core.protocol.jar.resolver.LocalJarLocationResolver;
import cn.universal.core.protocol.jar.resolver.LocationResolver;
import cn.universal.core.protocol.jar.resolver.RemoteJarLocationResolver;
import cn.universal.core.protocol.request.ProtocolDecodeRequest;
import cn.universal.core.protocol.request.ProtocolEncodeRequest;
import cn.universal.core.protocol.support.ProtocolCodecLoader;
import cn.universal.core.protocol.support.ProtocolCodecSupport;
import cn.universal.core.protocol.support.ProtocolCodecSupportWrapper;
import cn.universal.core.protocol.support.ProtocolCodecWrapper;
import cn.universal.core.protocol.support.ProtocolSupportDefinition;
import cn.universal.core.protocol.jar.JarDriverCodecService;
import java.io.File;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import lombok.extern.slf4j.Slf4j;

/**
 * jar鍔犺В瀵嗘彃浠舵敮鎸侊紝鍔ㄦ€佸姞杞絡ar鍖? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/8/9 19:28
 */
@Slf4j
public class ProtocolCodecJar extends ProtocolCodecSupportWrapper
    implements ProtocolCodecLoader, ProtocolCodecSupport, ProtocolCodecWrapper {

  private final Map<String, ProtocolJarClassLoader> protocolLoaders = new ConcurrentHashMap<>();
  private final Map<String, Object> codecJarProvider = new ConcurrentHashMap<>();
  // 璁板綍姣忎釜 provider 鐨勭被鍨嬶細true 琛ㄧず Bean 绫诲瀷锛宖alse 琛ㄧず JAR 绫诲瀷
  private final Map<String, Boolean> providerTypeCache = new ConcurrentHashMap<>();

  private ProtocolCodecJar() {
    // 宸茬Щ闄?beforeSecurity()锛屽吋瀹?JDK 17+
  }

  private static class ProtocolCodecJarProviderHolder {

    private static ProtocolCodecJar INSTANCE = new ProtocolCodecJar();
  }

  public static ProtocolCodecJar getInstance() {
    return ProtocolCodecJarProviderHolder.INSTANCE;
  }

  @Override
  public String getProviderType() {
    return "jar";
  }

  ProtocolJarClassLoader createClassLoader(URL localtion) {
    return new ProtocolJarClassLoader(new URL[] {localtion}, this.getClass().getClassLoader());
  }

  @Override
  public void load(ProtocolSupportDefinition definition) throws CodecException {
    synchronized (this) {
      try {
        Map<String, Object> config = definition.getConfiguration();
        // 鑾峰彇浣嶇疆
        String location =
            (String)
                Optional.ofNullable(config.get("location"))
                    .map(String::valueOf)
                    .orElseThrow(
                        () -> {
                          return new IllegalArgumentException("location");
                        });
        // 鑾峰彇鎻愪緵鑰?        String provider =
            (String)
                Optional.ofNullable(config.get("provider"))
                    .map(String::valueOf)
                    .map(String::trim)
                    .orElseThrow(
                        () -> {
                          return new IllegalArgumentException("provider");
                        });
        // 鍗歌浇鑰佺殑鍔犺浇鍣?        codecJarProvider.remove(provider);
        protocolLoaders.remove(provider);
        providerTypeCache.remove(provider);

        // 浣跨敤绛栫暐妯″紡瑙ｆ瀽 location
        LocationResolver resolver = findResolver(location);
        if (resolver == null) {
          throw new CodecException("鏃犳硶璇嗗埆 location 绫诲瀷: " + location);
        }

        Object codecInstance = resolver.resolve(location, provider);
        if (codecInstance == null) {
          throw new CodecException("鏃犳硶瑙ｆ瀽 location: " + location);
        }

        // 濡傛灉鏄?JAR 绫诲瀷锛岄渶瑕佷繚瀛?ClassLoader锛圔ean 绫诲瀷涓嶉渶瑕侊級
        if (resolver instanceof LocalJarLocationResolver
            || resolver instanceof RemoteJarLocationResolver) {
          try {
            String actualLocation = location;
            // 濡傛灉鏄繙绋?JAR锛岄渶瑕佸厛涓嬭浇鑾峰彇鏈湴璺緞
            if (resolver instanceof RemoteJarLocationResolver) {
              JarDownloader jarDownloader = new JarDownloader();
              actualLocation = jarDownloader.download(location);
            }
            // 鍒涘缓 ClassLoader
            URL url;
            if (!actualLocation.contains("://")) {
              url = (new File(actualLocation)).toURI().toURL();
            } else {
              url = new java.net.URI("jar:" + actualLocation + "!/").toURL();
            }
            ProtocolJarClassLoader loader = createClassLoader(url);
            protocolLoaders.put(provider, loader);
          } catch (java.net.URISyntaxException | java.net.MalformedURLException e) {
            log.warn("淇濆瓨 ClassLoader 澶辫触锛屼絾涓嶅奖鍝?Bean 绫诲瀷浣跨敤: {}", e.getMessage());
          } catch (Exception e) {
            log.warn("淇濆瓨 ClassLoader 澶辫触锛屼絾涓嶅奖鍝?Bean 绫诲瀷浣跨敤: {}", e.getMessage());
          }
        }

        // 鏍￠獙鍜岃缃?supportMethods
        validateAndSetSupportMethods(definition, codecInstance, resolver);

        // 璁板綍 provider 绫诲瀷锛圔ean 杩樻槸 JAR锛?        boolean isBean = resolver instanceof BeanLocationResolver;
        providerTypeCache.put(provider, isBean);

        // 瀛樺偍缂栬В鐮佸櫒瀹炰緥
        codecJarProvider.put(provider, codecInstance);
        log.info(
            "鎴愬姛鍔犺浇鍗忚缂栬В鐮佸櫒: provider={}, location={}, type={}, isBean={}, supportMethods={}",
            provider,
            location,
            resolver.getClass().getSimpleName(),
            isBean,
            definition.getSupportMethods());
      } catch (Exception e) {
        String error = ExceptionUtil.getRootCauseMessage(e);
        log.error("鍔犺浇jar缂栬В鐮佸嚭閿?{}", e);
        throw new CodecException(error);
      }
    }
  }

  @Override
  public String decode(ProtocolDecodeRequest decodeRequest) throws CodecException {
    try {
      if (!codecJarProvider.containsKey(decodeRequest.getDefinition().getProvider())) {
        load(decodeRequest.getDefinition());
      }
      Object codecInstance = codecJarProvider.get(decodeRequest.getDefinition().getProvider());
      String provider = decodeRequest.getDefinition().getProvider();
      String payload = decodeRequest.getPayload();
      Object context = decodeRequest.getContext();

      // 浼樺厛绾?锛氬鏋滄槸 Bean 绫诲瀷涓斿疄鐜颁簡 JarDriverCodecService 鎺ュ彛锛岀洿鎺ョ被鍨嬭浆鎹㈣皟鐢紙鏈€蹇級
      if (Boolean.TRUE.equals(providerTypeCache.get(provider)) 
          && codecInstance instanceof JarDriverCodecService) {
        try {
          String result = ((JarDriverCodecService) codecInstance).decode(payload, context);
          return str(result);
        } catch (Exception e) {
          log.warn("JarDriverCodecService decode 璋冪敤澶辫触锛屽洖閫€鍒板弽灏? provider={}, error={}", provider, e.getMessage());
        }
      }

      // 浼樺厛绾?锛氫娇鐢ㄥ弽灏勮皟鐢ㄤ袱涓弬鏁扮殑鏂规硶锛堥€傜敤浜?JAR 鍖呭拰鏈疄鐜版帴鍙ｇ殑 Bean锛?      try {
        Method method = codecInstance.getClass()
            .getMethod(CodecMethod.decode.name(), String.class, Object.class);
        Object result = method.invoke(codecInstance, payload, context);
        return str(result);
      } catch (NoSuchMethodException e) {
        // 鏂规硶涓嶅瓨鍦紝杩斿洖鍘熷鏁版嵁
        log.error("缂栬В鐮佸櫒鏈疄鐜?decode 鏂规硶锛堜袱涓弬鏁帮級: provider={}", provider);
        return decodeRequest.getPayload();
      }
    } catch (Exception e) {
      String error = ExceptionUtil.getRootCauseMessage(e);
      log.error(
          "浜у搧鍨嬪彿={} 鎻愪緵鑰?{} 瑙ｇ爜澶辫触={}",
          decodeRequest.getDefinition().getId(),
          decodeRequest.getDefinition().getProvider(),
          e);
      throw new CodecException(error);
    }
  }

  @Override
  public String encode(ProtocolEncodeRequest encodeRequest) throws CodecException {
    try {
      if (!codecJarProvider.containsKey(encodeRequest.getDefinition().getProvider())) {
        load(encodeRequest.getDefinition());
      }
      Object codecInstance = codecJarProvider.get(encodeRequest.getDefinition().getProvider());
      String provider = encodeRequest.getDefinition().getProvider();
      String payload = encodeRequest.getPayload();
      Object context = encodeRequest.getContext();

      // 浼樺厛绾?锛氬鏋滄槸 Bean 绫诲瀷涓斿疄鐜颁簡 JarDriverCodecService 鎺ュ彛锛岀洿鎺ョ被鍨嬭浆鎹㈣皟鐢紙鏈€蹇級
      if (Boolean.TRUE.equals(providerTypeCache.get(provider)) 
          && codecInstance instanceof JarDriverCodecService) {
        try {
          String result = ((JarDriverCodecService) codecInstance).encode(payload, context);
          return str(result);
        } catch (Exception e) {
          log.warn("JarDriverCodecService encode 璋冪敤澶辫触锛屽洖閫€鍒板弽灏? provider={}, error={}", provider, e.getMessage());
        }
      }

      // 浼樺厛绾?锛氫娇鐢ㄥ弽灏勮皟鐢ㄤ袱涓弬鏁扮殑鏂规硶锛堥€傜敤浜?JAR 鍖呭拰鏈疄鐜版帴鍙ｇ殑 Bean锛?      try {
        Method method = codecInstance.getClass()
            .getMethod(CodecMethod.encode.name(), String.class, Object.class);
        Object result = method.invoke(codecInstance, payload, context);
        return str(result);
      } catch (NoSuchMethodException e) {
        // 鏂规硶涓嶅瓨鍦紝杩斿洖鍘熷鏁版嵁
        log.error("缂栬В鐮佸櫒鏈疄鐜?encode 鏂规硶锛堜袱涓弬鏁帮級: provider={}", provider);
        return encodeRequest.getPayload();
      }
    } catch (Exception e) {
      String error = ExceptionUtil.getRootCauseMessage(e);
      log.error(
          "浜у搧鍨嬪彿={} 鎻愪緵鑰?{} 缂栫爜澶辫触={}",
          encodeRequest.getDefinition().getId(),
          encodeRequest.getDefinition().getProvider(),
          error);
      throw new CodecException(error);
    }
  }

  @Override
  public String preDecode(ProtocolDecodeRequest protocolDecodeRequest) throws CodecException {
    try {
      if (!codecJarProvider.containsKey(protocolDecodeRequest.getDefinition().getProvider())) {
        load(protocolDecodeRequest.getDefinition());
      }
      Object codecInstance =
          codecJarProvider.get(protocolDecodeRequest.getDefinition().getProvider());
      String provider = protocolDecodeRequest.getDefinition().getProvider();
      String payload = protocolDecodeRequest.getPayload();
      Object context = protocolDecodeRequest.getContext();

      // 浼樺厛绾?锛氬鏋滄槸 Bean 绫诲瀷涓斿疄鐜颁簡 JarDriverCodecService 鎺ュ彛锛岀洿鎺ョ被鍨嬭浆鎹㈣皟鐢紙鏈€蹇級
      if (Boolean.TRUE.equals(providerTypeCache.get(provider)) 
          && codecInstance instanceof JarDriverCodecService) {
        try {
          String result = ((JarDriverCodecService) codecInstance).preDecode(payload, context);
          return str(result);
        } catch (Exception e) {
          log.warn("JarDriverCodecService preDecode 璋冪敤澶辫触锛屽洖閫€鍒板弽灏? provider={}, error={}", provider, e.getMessage());
        }
      }

      // 浼樺厛绾?锛氫娇鐢ㄥ弽灏勮皟鐢ㄤ袱涓弬鏁扮殑鏂规硶锛堥€傜敤浜?JAR 鍖呭拰鏈疄鐜版帴鍙ｇ殑 Bean锛?      try {
        Method method = codecInstance.getClass()
            .getMethod(CodecMethod.preDecode.name(), String.class, Object.class);
        Object result = method.invoke(codecInstance, payload, context);
        return str(result);
      } catch (NoSuchMethodException e) {
        // 鏂规硶涓嶅瓨鍦紝杩斿洖鍘熷鏁版嵁
        log.error("缂栬В鐮佸櫒鏈疄鐜?preDecode 鏂规硶锛堜袱涓弬鏁帮級: provider={}", provider);
        return protocolDecodeRequest.getPayload();
      }
    } catch (Exception e) {
      String error = ExceptionUtil.getRootCauseMessage(e);
      log.error(
          "浜у搧鍨嬪彿={} 鎻愪緵鑰?{} 棰勭紪鐮佸け璐?{}",
          protocolDecodeRequest.getDefinition().getId(),
          protocolDecodeRequest.getDefinition().getProvider(),
          error);
      throw new CodecException(error);
    }
  }

  @Override
  public void load(String provider, Object providerImpl) {
    if (StrUtil.isNotBlank(provider) && providerImpl != null) {
      codecJarProvider.put(provider, providerImpl);
    }
  }

  @Override
  public void remove(String provider) {
    if (StrUtil.isNotBlank(provider)) {
      codecJarProvider.remove(provider);
      protocolLoaders.remove(provider);
      providerTypeCache.remove(provider);
    }
  }

  // 鍦≒rotocolCodecJar绫讳腑娣诲姞isLoaded鏂规硶
  @Override
  public boolean isLoaded(String provider, CodecMethod codecMethod) {
    // 妫€鏌rovider瀵瑰簲鐨勬槸鍚﹀凡鍔犺浇鍒扮紦瀛樹腑
    if (!codecJarProvider.containsKey(provider)) {
      return false;
    }

    // 妫€鏌ョ紪瑙ｇ爜鍣ㄤ腑鏄惁瀹炵幇浜嗗搴旂殑鏂规硶锛堜袱涓弬鏁帮級
    try {
      Object codecInstance = codecJarProvider.get(provider);
      Class<?> clazz = codecInstance.getClass();
      
      Method method = clazz.getMethod(codecMethod.name(), String.class, Object.class);
      if (method != null && method.getReturnType() == String.class) {
        return true;
      }
      
      return false;
    } catch (NoSuchMethodException e) {
      return false;
    } catch (Exception e) {
      return false;
    }
  }

  @Override
  public String iotToYour(ProtocolEncodeRequest encodeRequest) throws CodecException {
    try {
      if (!codecJarProvider.containsKey(encodeRequest.getDefinition().getProvider())) {
        load(encodeRequest.getDefinition());
      }
      Object codecInstance = codecJarProvider.get(encodeRequest.getDefinition().getProvider());
      String provider = encodeRequest.getDefinition().getProvider();
      String payload = encodeRequest.getPayload();
      Object context = encodeRequest.getContext();

      // 浼樺厛绾?锛氫娇鐢ㄥ弽灏勮皟鐢ㄤ袱涓弬鏁扮殑鏂规硶
      try {
        Method method = codecInstance.getClass()
            .getMethod(CodecMethod.iotToYour.name(), String.class, Object.class);
        Object result = method.invoke(codecInstance, payload, context);
        return str(result);
      } catch (NoSuchMethodException e) {
        // 鏂规硶涓嶅瓨鍦紝鍥為€€鍒?encode 鏂规硶
        log.error("缂栬В鐮佸櫒鏈疄鐜?iotToYour 鏂规硶锛堜袱涓弬鏁帮級锛屽洖閫€鍒?encode: provider={}", provider);
        return encode(encodeRequest);
      }
    } catch (Exception e) {
      String error = ExceptionUtil.getRootCauseMessage(e);
      log.error(
          "浜у搧鍨嬪彿={} 鎻愪緵鑰?{} iotToYour澶辫触={}",
          encodeRequest.getDefinition().getId(),
          encodeRequest.getDefinition().getProvider(),
          e);
      throw new CodecException(error);
    }
  }

  @Override
  public String yourToIot(ProtocolDecodeRequest decodeRequest) throws CodecException {
    try {
      if (!codecJarProvider.containsKey(decodeRequest.getDefinition().getProvider())) {
        load(decodeRequest.getDefinition());
      }
      Object codecInstance = codecJarProvider.get(decodeRequest.getDefinition().getProvider());
      String provider = decodeRequest.getDefinition().getProvider();
      String payload = decodeRequest.getPayload();
      Object context = decodeRequest.getContext();

      // 浼樺厛绾?锛氫娇鐢ㄥ弽灏勮皟鐢ㄤ袱涓弬鏁扮殑鏂规硶
      try {
        Method method = codecInstance.getClass()
            .getMethod(CodecMethod.yourToIot.name(), String.class, Object.class);
        Object result = method.invoke(codecInstance, payload, context);
        return str(result);
      } catch (NoSuchMethodException e) {
        // 鏂规硶涓嶅瓨鍦紝鍥為€€鍒?decode 鏂规硶
        log.error("缂栬В鐮佸櫒鏈疄鐜?yourToIot 鏂规硶锛堜袱涓弬鏁帮級锛屽洖閫€鍒?decode: provider={}", provider);
        return decode(decodeRequest);
      }
    } catch (Exception e) {
      String error = ExceptionUtil.getRootCauseMessage(e);
      log.error(
          "浜у搧鍨嬪彿={} 鎻愪緵鑰?{} yourToIot澶辫触={}",
          decodeRequest.getDefinition().getId(),
          decodeRequest.getDefinition().getProvider(),
          e);
      throw new CodecException(error);
    }
  }

  /**
   * 鏌ユ壘鍚堥€傜殑 LocationResolver
   *
   * @param location location 鍊?   * @return LocationResolver 瀹炰緥
   */
  private LocationResolver findResolver(String location) {
    // 鎸変紭鍏堢骇椤哄簭灏濊瘯
    List<LocationResolver> resolvers =
        Arrays.asList(
            new BeanLocationResolver(), // 浼樺厛妫€鏌?Bean
            new RemoteJarLocationResolver(), // 鍏舵妫€鏌ヨ繙绋?JAR
            new LocalJarLocationResolver() // 鏈€鍚庢鏌ユ湰鍦?JAR
            );

    for (LocationResolver resolver : resolvers) {
      if (resolver.supports(location)) {
        return resolver;
      }
    }
    return null;
  }

  /**
   * 鏍￠獙鍜岃缃?supportMethods 1. 濡傛灉閰嶇疆浜?supportMethods锛岄獙璇佺紪瑙ｇ爜鍣ㄦ槸鍚﹀疄鐜颁簡杩欎簺鏂规硶 2. 濡傛灉鏈厤缃?   * supportMethods锛岄€氳繃鍙嶅皠鑷姩妫€娴嬪苟璁剧疆
   *
   * @param definition 鍗忚鏀寔瀹氫箟
   * @param codecInstance 缂栬В鐮佸櫒瀹炰緥
   * @param resolver LocationResolver 瀹炰緥
   */
  private void validateAndSetSupportMethods(
      ProtocolSupportDefinition definition, Object codecInstance, LocationResolver resolver) {
    Set<String> configuredMethods = definition.getSupportMethods();
    Set<String> detectedMethods = detectSupportMethods(codecInstance, resolver);

    if (configuredMethods != null && !configuredMethods.isEmpty()) {
      // 閰嶇疆浜?supportMethods锛岃繘琛屾牎楠?      Set<String> missingMethods = new HashSet<>(configuredMethods);
      missingMethods.removeAll(detectedMethods);

      if (!missingMethods.isEmpty()) {
        log.warn(
            "缂栬В鐮佸櫒鏈疄鐜伴厤缃殑鏂规硶: provider={}, missingMethods={}, detectedMethods={}",
            definition.getProvider(),
            missingMethods,
            detectedMethods);
        // 鍙互閫夋嫨鎶涘嚭寮傚父鎴栦粎璀﹀憡
        // throw new CodecException("缂栬В鐮佸櫒鏈疄鐜伴厤缃殑鏂规硶: " + missingMethods);
      }

      // 浣跨敤閰嶇疆鐨勬柟娉曪紙鍙栦氦闆嗭紝纭繚鍙娇鐢ㄥ疄闄呭疄鐜扮殑鏂规硶锛?      Set<String> validMethods = new HashSet<>(configuredMethods);
      validMethods.retainAll(detectedMethods);
      definition.setSupportMethods(validMethods);

      log.info(
          "supportMethods 鏍￠獙瀹屾垚: provider={}, configured={}, valid={}",
          definition.getProvider(),
          configuredMethods,
          validMethods);
    } else {
      // 鏈厤缃?supportMethods锛屼娇鐢ㄨ嚜鍔ㄦ娴嬬殑缁撴灉
      definition.setSupportMethods(detectedMethods);
      log.info(
          "鑷姩妫€娴?supportMethods: provider={}, methods={}",
          definition.getProvider(),
          detectedMethods);
    }
  }

  /**
   * 妫€娴嬬紪瑙ｇ爜鍣ㄦ敮鎸佺殑鏂规硶
   * 
   * <p>缁熶竴妫€娴嬩袱涓弬鏁扮殑鏂规硶绛惧悕锛歋tring methodName(String payload, Object context)
   * 
   * <p>娉ㄦ剰锛歱roductKey 涓嶉渶瑕佷綔涓哄弬鏁颁紶閫掞紝瀹冨彧鐢ㄤ簬璺敱閫夋嫨浣跨敤鍝 codec锛坖ar銆乵agic绛夛級
   *
   * @param codecInstance 缂栬В鐮佸櫒瀹炰緥
   * @param resolver LocationResolver 瀹炰緥
   * @return 鏀寔鐨勬柟娉曢泦鍚?   */
  private Set<String> detectSupportMethods(Object codecInstance, LocationResolver resolver) {
    Set<String> supportMethods = new HashSet<>();
    Class<?> clazz = codecInstance.getClass();

    // 鎵€鏈夊彲鑳界殑 CodecMethod
    CodecMethod[] allMethods = CodecMethod.values();

    for (CodecMethod codecMethod : allMethods) {
      try {
        // 妫€娴嬩袱涓弬鏁扮殑鏂规硶绛惧悕锛歋tring methodName(String, Object)
        Method method = clazz.getMethod(codecMethod.name(), String.class, Object.class);
        if (method != null && method.getReturnType() == String.class) {
          supportMethods.add(codecMethod.name());
        }
      } catch (NoSuchMethodException e) {
        // 鏂规硶涓嶅瓨鍦紝璺宠繃
      } catch (Exception e) {
        log.warn("妫€娴嬫柟娉曟椂鍑洪敊: method={}, error={}", codecMethod.name(), e.getMessage());
      }
    }

    return supportMethods;
  }

}



