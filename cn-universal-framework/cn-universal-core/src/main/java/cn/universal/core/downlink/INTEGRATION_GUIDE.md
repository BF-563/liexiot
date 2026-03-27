# 鎷︽埅鍣ㄦā寮忛泦鎴愭寚鍗?
## 馃摉 姒傝堪

鏈枃妗ｆ寚瀵煎浣曞皢鐜版湁鐨勫崗璁湇鍔℃敼閫犱负鏀寔鎷︽埅鍣ㄦā寮忕殑鏂版灦鏋勩€?
## 馃攧 鏀归€犳楠?
### 姝ラ1锛氱悊瑙ｆ柊鏋舵瀯

**鏀归€犲墠鐨勬祦绋?*锛?```
IDown.doAction() 鈫?AbstractDownService.convert() 鈫?XxxDownProcessorChain.process()
```

**鏀归€犲悗鐨勬祦绋?*锛?```
IDown.doAction() 
  鈫?createContext()                    // 鍒涘缓涓婁笅鏂?  鈫?doActionWithInterceptors()         // 鎷︽埅鍣ㄦā鏉挎柟娉?    鈫?PRE 鎷︽埅鍣?                       // 鍓嶇疆鎷︽埅鍣?    鈫?doProcess()                       // 鏍稿績澶勭悊锛堝師鏉ョ殑閫昏緫锛?      鈫?convert()                       // 娑堟伅杞崲
      鈫?MID 鎷︽埅鍣?                     // 涓疆鎷︽埅鍣?      鈫?ProcessorChain.process()        // 澶勭悊鍣ㄩ摼
    鈫?POST 鎷︽埅鍣?                      // 鍚庣疆鎷︽埅鍣?    鈫?afterCompletion 鎷︽埅鍣?           // 瀹屾垚鎷︽埅鍣?```

### 姝ラ2锛氭敼閫犲崗璁湇鍔＄被

浠?`MQTTDownService` 涓轰緥锛岄渶瑕佸仛浠ヤ笅鏀归€狅細

#### 2.1 娣诲姞鎷︽埅鍣ㄩ摼渚濊禆

```java
@Service("mqttDownService")
@Slf4j(topic = "mqtt")
public class MQTTDownService extends AbstractDownService<MQTTDownRequest> implements IDown {

  @Resource private MqttModuleInfo mqttModuleInfo;
  @Resource private MQTTDownProcessorChain mqttDownProcessorChain;
  
  // 鉁?鏂板锛氭敞鍏ユ嫤鎴櫒閾?  @Resource private DownlinkInterceptorChain downlinkInterceptorChain;
  
  // ... 鍏朵粬浠ｇ爜
}
```

#### 2.2 瀹炵幇 createContext() 鏂规硶

```java
@Override
public DownlinkContext<?> createContext(Object msg) {
  DownlinkContext<MQTTDownRequest> context = new DownlinkContext<>();
  
  // 璁剧疆鍘熷娑堟伅
  if (msg instanceof String) {
    context.setRawMessage((String) msg);
  } else if (msg instanceof JSONObject) {
    context.setJsonMessage((JSONObject) msg);
    context.setRawMessage(JSONUtil.toJsonStr(msg));
  }
  
  // 璁剧疆鍗忚淇℃伅锛堝凡鍦?doActionWithInterceptors 涓缃紝杩欓噷鍙€夛級
  context.setProtocolCode(code());
  context.setProtocolName(name());
  
  return context;
}
```

#### 2.3 瀹炵幇 doProcess() 鏂规硶

```java
@Override
public R doProcess(DownlinkContext<?> context) {
  try {
    // 1. 娑堟伅杞崲
    MQTTDownRequest downRequest;
    if (context.getRawMessage() != null) {
      downRequest = convert(context.getRawMessage());
    } else if (context.getJsonMessage() != null) {
      downRequest = doConvert(context.getJsonMessage());
    } else {
      return R.error("娑堟伅涓虹┖");
    }
    
    // 璁剧疆鍒颁笂涓嬫枃
    context.setDownRequest(downRequest);
    
    // 鎻愬彇鍏抽敭淇℃伅鍒颁笂涓嬫枃锛堜緵鎷︽埅鍣ㄤ娇鐢級
    if (downRequest != null) {
      context.setProductKey(downRequest.getProductKey());
      context.setDeviceId(downRequest.getDeviceId());
      context.setIotId(downRequest.getIotId());
    }
    
    // 2. 鎵ц澶勭悊鍣ㄩ摼
    R result = mqttDownProcessorChain.process(downRequest);
    
    return result;
    
  } catch (Exception e) {
    log.error("[MQTT涓嬭] 澶勭悊寮傚父", e);
    return R.error("澶勭悊寮傚父: " + e.getMessage());
  }
}
```

#### 2.4 瀹炵幇 getInterceptorChain() 鏂规硶

```java
@Override
public DownlinkInterceptorChain getInterceptorChain() {
  return downlinkInterceptorChain;
}
```

#### 2.5 绉婚櫎 doAction() 鏂规硶鐨勯噸鍐欙紙浣跨敤榛樿瀹炵幇锛?
```java
// 鉂?鍒犻櫎浠ヤ笅鏂规硶锛堜娇鐢↖Down鎺ュ彛鐨勯粯璁ゅ疄鐜帮級
// @Override
// public R doAction(JSONObject msg) {
//   return mqttDownProcessorChain.process(doConvert(msg));
// }
//
// @Override
// public R doAction(String msg) {
//   log.info("mqtt down msg={}", msg);
//   return mqttDownProcessorChain.process(convert(msg));
// }
```

### 姝ラ3锛氬畬鏁存敼閫犲悗鐨勪唬鐮?
```java
package cn.universal.mqtt.protocol.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant.DownCmd;
import cn.universal.common.domain.R;
import cn.universal.core.downlink.DownlinkContext;
import cn.universal.core.downlink.DownlinkInterceptorChain;
import cn.universal.core.service.IDown;
import cn.universal.dm.device.service.AbstractDownService;
import cn.universal.mqtt.protocol.config.MqttModuleInfo;
import cn.universal.mqtt.protocol.entity.MQTTDownRequest;
import cn.universal.mqtt.protocol.processor.MQTTDownProcessorChain;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.query.IoTDeviceQuery;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 绯荤粺鍐呯疆MQTT涓嬭澶勭悊绫? *
 * @version 2.0锛堟敮鎸佹嫤鎴櫒妯″紡锛? * @Author gitee.com/LiexIoT
 * @since 2025/07/09 22:19
 */
@Service("mqttDownService")
@Slf4j(topic = "mqtt")
public class MQTTDownService extends AbstractDownService<MQTTDownRequest> implements IDown {

  @Resource private MqttModuleInfo mqttModuleInfo;
  @Resource private MQTTDownProcessorChain mqttDownProcessorChain;
  @Resource private DownlinkInterceptorChain downlinkInterceptorChain;

  @Override
  public String code() {
    return mqttModuleInfo.getCode();
  }

  @Override
  public String name() {
    return mqttModuleInfo.getName();
  }

  @Override
  public DownlinkContext<?> createContext(Object msg) {
    DownlinkContext<MQTTDownRequest> context = new DownlinkContext<>();
    
    // 璁剧疆鍘熷娑堟伅
    if (msg instanceof String) {
      context.setRawMessage((String) msg);
    } else if (msg instanceof JSONObject) {
      context.setJsonMessage((JSONObject) msg);
      context.setRawMessage(JSONUtil.toJsonStr(msg));
    }
    
    return context;
  }

  @Override
  public R doProcess(DownlinkContext<?> context) {
    try {
      // 1. 娑堟伅杞崲
      MQTTDownRequest downRequest;
      if (context.getRawMessage() != null) {
        downRequest = convert(context.getRawMessage());
      } else if (context.getJsonMessage() != null) {
        downRequest = doConvert(context.getJsonMessage());
      } else {
        return R.error("娑堟伅涓虹┖");
      }
      
      // 璁剧疆鍒颁笂涓嬫枃
      context.setDownRequest(downRequest);
      
      // 鎻愬彇鍏抽敭淇℃伅鍒颁笂涓嬫枃
      if (downRequest != null) {
        context.setProductKey(downRequest.getProductKey());
        context.setDeviceId(downRequest.getDeviceId());
        context.setIotId(downRequest.getIotId());
      }
      
      // 2. 鎵ц澶勭悊鍣ㄩ摼
      R result = mqttDownProcessorChain.process(downRequest);
      
      return result;
      
    } catch (Exception e) {
      log.error("[MQTT涓嬭] 澶勭悊寮傚父", e);
      return R.error("澶勭悊寮傚父: " + e.getMessage());
    }
  }

  @Override
  public DownlinkInterceptorChain getInterceptorChain() {
    return downlinkInterceptorChain;
  }

  @Override
  protected MQTTDownRequest convert(String request) {
    return doConvert(request);
  }

  private MQTTDownRequest doConvert(Object request) {
    MQTTDownRequest value = null;
    if (request instanceof JSONObject) {
      value = JSONUtil.toBean((JSONObject) request, MQTTDownRequest.class);
    } else if (request instanceof String) {
      value = JSONUtil.toBean((String) request, MQTTDownRequest.class);
    } else {
      value = JSONUtil.toBean(JSONUtil.toJsonStr(request), MQTTDownRequest.class);
    }
    
    IoTProduct ioTProduct = getProduct(value.getProductKey());
    value.setIoTProduct(ioTProduct);
    
    // 璁剧疆IoTDeviceDTO
    IoTDeviceDTO ioTDeviceDTO =
        getIoTDeviceDTO(
            IoTDeviceQuery.builder()
                .productKey(value.getProductKey())
                .deviceId(value.getDeviceId())
                .build());
    value.setIoTDeviceDTO(ioTDeviceDTO);
    value.getDownCommonData().setConfiguration(parseProductConfigurationSafely(ioTProduct));
    
    // 鍔熻兘涓攆unction瀵硅薄涓嶄负绌猴紝鍒欑紪瑙ｇ爜锛屽苟澶嶅埗缂栬В鐮佸悗鐨勫唴瀹?    if (DownCmd.DEV_FUNCTION.equals(value.getCmd())
        && CollectionUtil.isNotEmpty(value.getFunction())) {
      String deResult =
          encodeWithShadow(
              value.getProductKey(), value.getDeviceId(), JSONUtil.toJsonStr(value.getFunction()));
      value.setPayload(deResult);
    }
    
    return value;
  }

  // 鉁?doAction() 鏂规硶宸茬Щ闄わ紝浣跨敤 IDown 鎺ュ彛鐨勯粯璁ゅ疄鐜?  // 鉁?榛樿瀹炵幇浼氳嚜鍔ㄨ皟鐢細createContext() 鈫?doActionWithInterceptors() 鈫?doProcess()
}
```

## 馃幆 鏀归€犺鐐规€荤粨

### 鉁?蹇呴』瀹炵幇鐨勬柟娉?1. `createContext(Object msg)` - 鍒涘缓涓嬭涓婁笅鏂?2. `doProcess(DownlinkContext<?> context)` - 鏍稿績澶勭悊閫昏緫
3. `getInterceptorChain()` - 鑾峰彇鎷︽埅鍣ㄩ摼

### 鉁?蹇呴』娣诲姞鐨勪緷璧?```java
@Resource private DownlinkInterceptorChain downlinkInterceptorChain;
```

### 鉁?蹇呴』绉婚櫎鐨勬柟娉?- `doAction(String msg)` - 浣跨敤鎺ュ彛榛樿瀹炵幇
- `doAction(JSONObject msg)` - 浣跨敤鎺ュ彛榛樿瀹炵幇

### 鉁?淇濇寔涓嶅彉鐨勬柟娉?- `code()` - 鍗忚浠ｇ爜
- `name()` - 鍗忚鍚嶇О
- `convert()` - 娑堟伅杞崲閫昏緫

## 馃攳 閫愭杩佺Щ绛栫暐

### 鏂规1锛氫竴娆℃€ц縼绉伙紙鎺ㄨ崘鐢ㄤ簬鏂板崗璁級
鐩存帴鎸夌収涓婅堪姝ラ鏀归€狅紝涓€娆℃€у惎鐢ㄦ嫤鎴櫒妯″紡銆?
### 鏂规2锛氭笎杩涘紡杩佺Щ锛堟帹鑽愮敤浜庣幇鏈夊崗璁級

#### 闃舵1锛氬吋瀹规ā寮忥紙鏀寔鏂版棫涓ょ鏂瑰紡锛?```java
@Override
public R doAction(String msg) {
  // 鍒ゆ柇鏄惁鍚敤鎷︽埅鍣ㄦā寮?  if (enableInterceptor()) {
    // 鏂版ā寮忥細浣跨敤鎷︽埅鍣?    return IDown.super.doAction(msg);
  } else {
    // 鏃фā寮忥細淇濇寔鍘熸湁閫昏緫
    log.info("mqtt down msg={}", msg);
    return mqttDownProcessorChain.process(convert(msg));
  }
}

private boolean enableInterceptor() {
  // 閫氳繃閰嶇疆鎺у埗鏄惁鍚敤鎷︽埅鍣?  return Boolean.parseBoolean(
    System.getProperty("downlink.interceptor.enabled", "false")
  );
}
```

#### 闃舵2锛氱伆搴﹀彂甯?```yaml
# application.yml
downlink:
  interceptor:
    enabled: true
    protocols:  # 浠呭鎸囧畾鍗忚鍚敤
      - mqtt
      - tcp
```

#### 闃舵3锛氬叏闈㈠惎鐢?绉婚櫎鍏煎浠ｇ爜锛屽畬鍏ㄤ娇鐢ㄦ柊妯″紡銆?
## 馃И 娴嬭瘯娓呭崟

### 鍔熻兘娴嬭瘯
- [ ] 涓嬭娑堟伅鑳芥甯稿彂閫?- [ ] 鎷︽埅鍣ㄦ寜椤哄簭鎵ц
- [ ] 鎷︽埅鍣ㄥ彲浠ヤ腑鏂墽琛?- [ ] 涓婁笅鏂囨暟鎹纭紶閫?- [ ] 寮傚父鑳芥纭鐞?
### 鎬ц兘娴嬭瘯
- [ ] 鎷︽埅鍣ㄥ鎬ц兘褰卞搷鍦ㄥ彲鎺ュ彈鑼冨洿鍐咃紙< 5%锛?- [ ] 骞跺彂鍦烘櫙涓嬫甯稿伐浣?- [ ] 鏃犲唴瀛樻硠婕?
### 鍏煎鎬ф祴璇?- [ ] 鐜版湁涓氬姟鍔熻兘涓嶅彈褰卞搷
- [ ] 鍚勫崗璁笅琛屾甯?- [ ] 绗笁鏂瑰钩鍙颁笅琛屾甯?
## 馃搵 鍏朵粬鍗忚鏀归€犵ず渚?
### TCP 鍗忚鏀归€?```java
@Service("tcpDownService")
public class TcpDownService extends AbstractDownService<TcpDownRequest> implements IDown {
  @Resource private DownlinkInterceptorChain downlinkInterceptorChain;
  
  @Override
  public DownlinkContext<?> createContext(Object msg) {
    // 瀹炵幇閫昏緫...
  }
  
  @Override
  public R doProcess(DownlinkContext<?> context) {
    // 瀹炵幇閫昏緫...
  }
  
  @Override
  public DownlinkInterceptorChain getInterceptorChain() {
    return downlinkInterceptorChain;
  }
}
```

### HTTP 鍗忚鏀归€?```java
@Service("httpDownService")
public class HttpDownService extends AbstractDownService<HttpDownRequest> implements IDown {
  @Resource private DownlinkInterceptorChain downlinkInterceptorChain;
  
  @Override
  public DownlinkContext<?> createContext(Object msg) {
    // 瀹炵幇閫昏緫...
  }
  
  @Override
  public R doProcess(DownlinkContext<?> context) {
    // 瀹炵幇閫昏緫...
  }
  
  @Override
  public DownlinkInterceptorChain getInterceptorChain() {
    return downlinkInterceptorChain;
  }
}
```

## 鈿狅笍 甯歌闂

### Q1: 涓轰粈涔堜笉鑳界洿鎺ュ湪 IDown 鎺ュ彛涓敞鍏?DownlinkInterceptorChain锛?A: 鎺ュ彛涓嶈兘鏈夋垚鍛樺彉閲忥紝闇€瑕佺敱瀹炵幇绫婚€氳繃渚濊禆娉ㄥ叆鎻愪緵銆?
### Q2: 鎷︽埅鍣ㄩ摼涓?null 鎬庝箞鍔烇紵
A: `doActionWithInterceptors()` 涓凡缁忓仛浜?null 妫€鏌ワ紝鍗充娇鎷︽埅鍣ㄩ摼涓?null锛屼篃鑳芥甯稿伐浣溿€?
### Q3: 濡備綍绂佺敤鏌愪釜鎷︽埅鍣紵
A: 鍦ㄦ嫤鎴櫒涓疄鐜?`isEnabled()` 鏂规硶锛岃繑鍥?false銆?
### Q4: 鎷︽埅鍣ㄦ墽琛岄『搴忓浣曟帶鍒讹紵
A: 閫氳繃 `getOrder()` 鏂规硶鍜?`@Order` 娉ㄨВ鎺у埗锛屾暟瀛楄秺灏忚秺鍏堟墽琛屻€?
### Q5: 濡備綍鍙鐗瑰畾鍗忚搴旂敤鎷︽埅鍣紵
A: 鍦ㄦ嫤鎴櫒鐨?`supports()` 鏂规硶涓垽鏂崗璁被鍨嬨€?
## 馃摎 鐩稿叧鏂囨。

- [鎷︽埅鍣ㄧ郴缁?README](./README.md)
- [IDown 鎺ュ彛](../../service/IDown.java)
- [DownlinkContext 涓婁笅鏂嘳(./DownlinkContext.java)
- [DownlinkInterceptor 鎷︽埅鍣ㄦ帴鍙(./DownlinkInterceptor.java)

