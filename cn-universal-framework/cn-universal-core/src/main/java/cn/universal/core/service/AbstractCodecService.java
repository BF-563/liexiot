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

package cn.universal.core.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant.MessageType;
import cn.universal.common.exception.CodecException;
import cn.universal.core.message.UPRequest;
import cn.universal.core.protocol.jar.ProtocolCodecJar;
import cn.universal.core.protocol.jscrtipt.ProtocolCodecJscript;
import cn.universal.core.protocol.magic.ProtocolCodecMagic;
import cn.universal.core.protocol.request.ProtocolDecodeRequest;
import cn.universal.core.protocol.request.ProtocolEncodeRequest;
import cn.universal.core.protocol.support.ProtocolCodecSupport;
import cn.universal.core.protocol.support.ProtocolCodecSupport.CodecMethod;
import cn.universal.core.protocol.support.ProtocolSupportDefinition;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;

/**
 * 鎶借薄缂栬В鐮佹湇鍔″熀绫? *
 * <p>鎻愪緵鍏叡鐨勭紪瑙ｇ爜瀹炵幇锛屽瓙绫诲彲浠ラ噸鍐欑壒瀹氭柟娉? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/01/20
 */
@Slf4j
public abstract class AbstractCodecService implements ICodecService {

  /**
   * 鑾峰彇鍗忚瀹氫箟锛岀‘淇濊剼鏈凡鍔犺浇
   *
   * @param productKey 浜у搧Key
   * @param codecMethod 缂栬В鐮佹柟娉?   * @return 鍗忚鏀寔瀹氫箟
   */
  protected ProtocolSupportDefinition getProtocolDefinitionWithScriptIfNeeded(
      String productKey, CodecMethod codecMethod) {
    ProtocolSupportDefinition protocolDef = getProtocolDefinitionNoScript(productKey);

    if (protocolDef != null && protocolDef.supportMethod(codecMethod)) {
      ProtocolCodecSupport protocolCodecSupport = getProtocolCodecProvider(protocolDef.getType());
      if (!protocolCodecSupport.isLoaded(protocolDef.getProvider(), codecMethod)) {
        synchronized (this) {
          protocolDef = getProtocolDefinitionWithScript(productKey);
        }
      }
    }

    return protocolDef;
  }

  /** 瑙ｇ爜 - 甯︿笂涓嬫枃 */
  @Override
  public <R> List<R> decode(
      String productKey, String payload, Object context, Class<R> elementType) {
    ProtocolSupportDefinition protocolDef =
        getProtocolDefinitionWithScriptIfNeeded(productKey, CodecMethod.decode);
    List<R> rs = null;
    long t1 = System.currentTimeMillis();

    if (protocolDef != null && protocolDef.supportMethod(CodecMethod.decode)) {
      ProtocolCodecSupport protocolCodecSupport = getProtocolCodecProvider(protocolDef.getType());
      try {
        String result =
            protocolCodecSupport.decode(new ProtocolDecodeRequest(protocolDef, payload, context));
        if (StrUtil.isNotBlank(result)) {
          if (JSONUtil.isTypeJSONObject(result)) {
            rs = Stream.of(JSONUtil.toBean(result, elementType)).collect(Collectors.toList());
          } else if (JSONUtil.isTypeJSONArray(result)) {
            rs = JSONUtil.toList(result, elementType);
          } else {
            rs = emptyProtocol(result, elementType);
          }
        }
        log.debug("浜у搧ProductKey={} 鍘熷鎶ユ枃={} 瑙ｇ爜鎶ユ枃={}", productKey, payload, result);
      } catch (Exception e) {
        log.error("浜у搧缂栧彿={} 鍘熷鎶ユ枃={} 瑙ｇ爜鎶ラ敊", productKey, payload, e);
      }
    } else {
      rs = emptyProtocol(payload, elementType);
    }

    long t2 = System.currentTimeMillis();
    log.info(
        "浜у搧缂栧彿={} 鍘熷鎶ユ枃={} 瑙ｇ爜={} 鑰楁椂={}ms", productKey, payload, JSONUtil.toJsonStr(rs), (t2 - t1));
    return rs;
  }

  /** 瑙ｇ爜 - 绠€鍖栫増鏈?*/
  @Override
  public <R> List<R> decode(String productKey, String payload, Class<R> elementType) {
    return decode(productKey, payload, null, elementType);
  }

  /** 瑙ｇ爜涓篣PRequest鍒楄〃 */
  @Override
  public List<UPRequest> decode(String productKey, String payload) {
    return decode(productKey, payload, null, UPRequest.class);
  }

  /** 缂栫爜 */
  @Override
  public String encode(String productKey, String payload) {
    return encode(productKey, payload, null);
  }

  @Override
  public String encode(String productKey, String payload, Object context) {
    ProtocolSupportDefinition protocolDef =
        getProtocolDefinitionWithScriptIfNeeded(productKey, CodecMethod.encode);
    String result = null;
    long t1 = System.currentTimeMillis();

    if (protocolDef != null && protocolDef.supportMethod(CodecMethod.encode)) {
      ProtocolCodecSupport protocolCodecSupport = getProtocolCodecProvider(protocolDef.getType());
      try {
        result =
            protocolCodecSupport.encode(new ProtocolEncodeRequest(protocolDef, payload, context));
      } catch (CodecException e) {
        log.error("浜у搧缂栧彿={} 鍘熷鎶ユ枃={} 缂栫爜鎶ラ敊", productKey, payload, e);
      }
    }

    long t2 = System.currentTimeMillis();
    log.info("浜у搧缂栧彿={} 鍘熷鎶ユ枃={}  缂栫爜={} 鑰楁椂={}ms", productKey, payload, result, (t2 - t1));
    return result;
  }

  /** 棰勮В鐮?*/
  @Override
  public UPRequest preDecode(String productKey, String payload,Object context) {
    ProtocolSupportDefinition protocolDef =
        getProtocolDefinitionWithScriptIfNeeded(productKey, CodecMethod.preDecode);
    UPRequest result = null;
    long t1 = System.currentTimeMillis();

    if (protocolDef != null && protocolDef.supportMethod(CodecMethod.preDecode)) {
      ProtocolCodecSupport protocolCodecSupport = getProtocolCodecProvider(protocolDef.getType());
      try {
        String preDecodeResult =
            protocolCodecSupport.preDecode(new ProtocolDecodeRequest(protocolDef, payload,context));
        if (StrUtil.isNotBlank(preDecodeResult)) {
          result = JSONUtil.toBean(preDecodeResult, UPRequest.class);
        }
      } catch (Exception e) {
        log.error("浜у搧缂栧彿={} 鍘熷鎶ユ枃={} 棰勮В鐮佹姤閿?, productKey, payload, e);
      }
    }

    long t2 = System.currentTimeMillis();
    log.info("浜у搧缂栧彿={} 鍘熷鎶ユ枃={} 棰勮В鐮?{} 鑰楁椂={}ms", productKey, payload, result, (t2 - t1));
    return result;
  }

  /** 閫氱敤缂栬В鐮佹柟娉?- 鏀寔鎵€鏈塁odecMethod绫诲瀷 */
  @Override
  public String codec(String productKey, String payload, CodecMethod codecMethod) {
    ProtocolSupportDefinition protocolDef =
        getProtocolDefinitionWithScriptIfNeeded(productKey, codecMethod);
    String result = null;
    long t1 = System.currentTimeMillis();

    if (protocolDef != null && protocolDef.supportMethod(codecMethod)) {
      ProtocolCodecSupport protocolCodecSupport = getProtocolCodecProvider(protocolDef.getType());
      try {
        switch (codecMethod) {
          case decode:
            result = protocolCodecSupport.decode(new ProtocolDecodeRequest(protocolDef, payload));
            break;
          case encode:
            result = protocolCodecSupport.encode(new ProtocolEncodeRequest(protocolDef, payload));
            break;
          case preDecode:
            result =
                protocolCodecSupport.preDecode(new ProtocolDecodeRequest(protocolDef, payload));
            break;
          case codecAdd:
            result = protocolCodecSupport.encode(new ProtocolEncodeRequest(protocolDef, payload));
            break;
          case codecDelete:
            result = protocolCodecSupport.encode(new ProtocolEncodeRequest(protocolDef, payload));
            break;
          case codecUpdate:
            result = protocolCodecSupport.encode(new ProtocolEncodeRequest(protocolDef, payload));
            break;
          case codecQuery:
            result = protocolCodecSupport.decode(new ProtocolDecodeRequest(protocolDef, payload));
            break;
          case iotToYour:
            // 浣跨敤鍩虹鎵ц寮曟搸鐨刬otToYour鏂规硶
            result =
                protocolCodecSupport.iotToYour(new ProtocolEncodeRequest(protocolDef, payload));
            break;
          case yourToIot:
            // 浣跨敤鍩虹鎵ц寮曟搸鐨剏ourToIot鏂规硶
            result =
                protocolCodecSupport.yourToIot(new ProtocolDecodeRequest(protocolDef, payload));
            break;
          case codecFunction:
            // 鏄犲皠鍒癷otToYour
            result =
                protocolCodecSupport.iotToYour(new ProtocolEncodeRequest(protocolDef, payload));
            break;
          case codecOther:
            // 鏄犲皠鍒皔ourToIot
            result =
                protocolCodecSupport.yourToIot(new ProtocolDecodeRequest(protocolDef, payload));
            break;
          default:
            log.warn("涓嶆敮鎸佺殑缂栬В鐮佹柟娉? {}", codecMethod);
            break;
        }
      } catch (Exception e) {
        log.error("浜у搧缂栧彿={} 鍘熷鎶ユ枃={} {}鎶ラ敊", productKey, payload, codecMethod, e);
      }
    }

    long t2 = System.currentTimeMillis();
    log.info("浜у搧缂栧彿={} 鍘熷鎶ユ枃={} {}={} 鑰楁椂={}ms", productKey, payload, codecMethod, result, (t2 - t1));
    return result;
  }

  /** 妫€鏌ユ槸鍚︽敮鎸佹寚瀹氱殑缂栬В鐮佹柟娉?*/
  @Override
  public boolean isSupported(String productKey, CodecMethod codecMethod) {
    ProtocolSupportDefinition protocolDef = getProtocolDefinitionNoScript(productKey);
    return protocolDef != null && protocolDef.supportMethod(codecMethod);
  }

  /** IoT鍒扮涓夋柟鏁版嵁杞崲缂栬В鐮?*/
  @Override
  public String iotToYour(String productKey, String payload) {
    return codec(productKey, payload, CodecMethod.iotToYour);
  }

  /** 绗笁鏂瑰埌IoT鏁版嵁杞崲缂栬В鐮?*/
  @Override
  public String yourToIot(String productKey, String payload) {
    return codec(productKey, payload, CodecMethod.yourToIot);
  }

  /**
   * 鑾峰彇鍗忚瀹氫箟 - 闇€瑕佸瓙绫诲疄鐜?   *
   * @param productKey 浜у搧Key
   * @return 鍗忚鏀寔瀹氫箟
   */
  protected abstract ProtocolSupportDefinition getProtocolDefinition(String productKey);

  /**
   * 鑾峰彇鍗忚瀹氫箟锛堜笉鍖呭惈鑴氭湰鍐呭锛? 闇€瑕佸瓙绫诲疄鐜?   *
   * <p>鐢ㄤ簬鎬ц兘浼樺寲锛岄伩鍏嶆瘡娆″姞杞藉寘鍚剼鏈唴瀹圭殑瀹屾暣鍗忚瀹氫箟
   *
   * @param productKey 浜у搧Key
   * @return 鍗忚鏀寔瀹氫箟锛堜笉鍖呭惈鑴氭湰鍐呭锛?   */
  protected abstract ProtocolSupportDefinition getProtocolDefinitionNoScript(String productKey);

  /**
   * 鑾峰彇鍗忚瀹氫箟锛堝甫鑴氭湰鍐呭锛? 闇€瑕佸瓙绫诲疄鐜?   *
   * @param productKey 浜у搧Key
   * @return 鍗忚鏀寔瀹氫箟锛堝寘鍚剼鏈唴瀹癸級
   */
  protected abstract ProtocolSupportDefinition getProtocolDefinitionWithScript(String productKey);

  /**
   * 鑾峰彇缂栬В鐮佹彁渚涜€?   *
   * @param supportType 鏀寔绫诲瀷
   * @return 鍗忚缂栬В鐮佹敮鎸佸疄渚?   */
  protected ProtocolCodecSupport getProtocolCodecProvider(String supportType) {
    if (supportType == null) {
      return null;
    }
    if (supportType.equalsIgnoreCase("jar")) {
      return ProtocolCodecJar.getInstance();
    } else if (supportType.equalsIgnoreCase("jscript")) {
      return ProtocolCodecJscript.getInstance();
    } else if (supportType.equalsIgnoreCase("magic")) {
      return ProtocolCodecMagic.getInstance();
    }
    return null;
  }

  /**
   * 褰撶紪瑙ｇ爜涓虹┖鏃剁殑澶勭悊 - 娉涘瀷鐗堟湰
   *
   * @param payload 鍘熷鏁版嵁
   * @param elementType 鐩爣绫诲瀷
   * @param <R> 娉涘瀷绫诲瀷
   * @return 澶勭悊鍚庣殑瀵硅薄鍒楄〃
   */
  protected <R> List<R> emptyProtocol(String payload, Class<R> elementType) {
    List<R> list = new ArrayList<>();
    try {
      // 1.娑堟伅鏄疛SON
      List<R> list1 = doJson(payload, elementType, list);
      if (list1 != null) return list1;

      // 2.娑堟伅鏄疛SONArray
      List<R> list2 = doJsonArray(payload, elementType, list);
      if (list2 != null) return list2;

      // 3.涓嶆槸JSON涔熶笉鏄疛SONArray锛屽垱寤篣PRequest
      UPRequest upRequest = new UPRequest();
      upRequest.setEmptyProtocol(true);
      upRequest.setMessageType(MessageType.PROPERTIES);
      Map<String, Object> properties = new HashMap<>();
      properties.put("sourcePayload", payload);
      properties.put("noCodec", true);
      upRequest.setPayload(payload);
      upRequest.setProperties(properties);
      // 灏哢PRequest杞崲涓篟绫诲瀷
      R upMsg = JSONUtil.toBean(JSONUtil.toJsonStr(upRequest), elementType);
      list.add(upMsg);
    } catch (Exception e) {
      log.warn("瀛楃涓茶浆鎹㈠け璐? {}", e.getMessage());
    }
    return list;
  }

  /**
   * 澶勭悊JSON鏍煎紡鐨勬暟鎹?   *
   * @param payload 鍘熷鏁版嵁
   * @param elementType 鐩爣绫诲瀷
   * @param list 缁撴灉鍒楄〃
   * @param <R> 娉涘瀷绫诲瀷
   * @return 澶勭悊鍚庣殑瀵硅薄鍒楄〃
   */
  private <R> List<R> doJson(String payload, Class<R> elementType, List<R> list) {
    if (JSONUtil.isTypeJSON(payload)) {
      JSONObject payloadJson = JSONUtil.parseObj(payload);

      // 骞冲彴鐨勬秷鎭粨鏋勭ず渚嬶細
      // {
      //   "messageType": "PROPERTIES",
      //   "properties": {
      //     "battery": "93",
      //     "csq": 26,
      //     "ecl": "87",
      //     "sn": "37532",
      //     "switchStatus": 0
      //   }
      // }
      if (payloadJson != null
              && (MessageType.PROPERTIES
                  .name()
                  .equalsIgnoreCase(payloadJson.getStr("messageType", "")))
          || MessageType.EVENT.name().equalsIgnoreCase(payloadJson.getStr("messageType", ""))) {
        R upMsg = JSONUtil.toBean(payloadJson, elementType);
        list.add(upMsg);
        return list;
      }
      // 鍚﹀垯鍙兘鏄墿妯″瀷缁撴瀯绀轰緥锛?      // {
      //   "battery": "93",
      //   "csq": 26,
      //   "ecl": "87",
      //   "sn": "37532",
      //   "switchStatus": 0
      // }
      else {
        UPRequest things = new UPRequest();
        things.setProperties(payloadJson);
        things.setMessageType(MessageType.PROPERTIES);
        things.setPayload(payload);
        // 灏哢PRequest杞崲涓篟绫诲瀷
        R upMsg = JSONUtil.toBean(JSONUtil.toJsonStr(things), elementType);
        list.add(upMsg);
        return list;
      }
    }
    return null;
  }

  /**
   * 澶勭悊JSONArray鏍煎紡鐨勬暟鎹?   *
   * @param payload 鍘熷鏁版嵁
   * @param elementType 鐩爣绫诲瀷
   * @param list 缁撴灉鍒楄〃
   * @param <R> 娉涘瀷绫诲瀷
   * @return 澶勭悊鍚庣殑瀵硅薄鍒楄〃
   */
  private <R> List<R> doJsonArray(String payload, Class<R> elementType, List<R> list) {
    if (JSONUtil.isTypeJSONArray(payload)) {
      JSONArray payloadArray = JSONUtil.parseArray(payload);

      // JSONArray缁撴瀯绀轰緥锛?      // [
      //   {
      //     "messageType": "PROPERTIES",
      //     "properties": {
      //       "battery": "93",
      //       "csq": 26
      //     }
      //   },
      //   {
      //     "messageType": "EVENT",
      //     "event": "alarm",
      //     "data": {
      //       "level": "high"
      //     }
      //   }
      // ]
      for (int i = 0; i < payloadArray.size(); i++) {
        JSONObject item = payloadArray.getJSONObject(i);
        if (item != null) {
          R upMsg = JSONUtil.toBean(item, elementType);
          list.add(upMsg);
        }
      }
      return list;
    }
    return null;
  }
}

