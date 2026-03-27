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

package cn.universal.http.protocol.protocol.codec;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant.MessageType;
import cn.universal.core.message.UPRequest;
import cn.universal.http.protocol.enums.HTTPCodecMethod;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * HTTP缂栬В鐮佸鐞嗗櫒
 *
 * <p>鎻愪緵HTTP鍗忚鐨勭紪瑙ｇ爜鍔熻兘锛屾敮鎸乤dd銆乽pdate銆乨elete銆乻elect銆乫unction銆乷ther绛夋搷浣? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/01/20
 */
@Slf4j
@Component
public class HTTPCodecAction extends HTTPAbstractCodec {

  /**
   * 鎵ц缂栬В鐮佹搷浣?   *
   * @param productKey 浜у搧鏍囪瘑
   * @param payload 鍘熷鏁版嵁
   * @param codecMethod 缂栬В鐮佹柟娉?   * @return 缂栬В鐮佺粨鏋?   */
  public String executeCodec(String productKey, String payload, HTTPCodecMethod codecMethod) {
    if (payload == null || productKey == null) {
      log.warn("[HTTP缂栬В鐮乚 鍙傛暟涓嶅畬鏁? payload={}, productKey={}", payload, productKey);
      return "缂栬В鐮佸弬鏁颁笉瀹屾暣";
    }

    return codec(productKey, payload, codecMethod);
  }

  /**
   * 鎵ц娣诲姞璁惧缂栬В鐮?   *
   * @param productKey 浜у搧鏍囪瘑
   * @param payload 鍘熷鏁版嵁
   * @return 缂栬В鐮佺粨鏋?   */
  public String executeAddCodec(String productKey, String payload) {
    return executeCodec(productKey, payload, HTTPCodecMethod.codecAdd);
  }

  /**
   * 鎵ц鍒犻櫎璁惧缂栬В鐮?   *
   * @param productKey 浜у搧鏍囪瘑
   * @param payload 鍘熷鏁版嵁
   * @return 缂栬В鐮佺粨鏋?   */
  public String executeDeleteCodec(String productKey, String payload) {
    return executeCodec(productKey, payload, HTTPCodecMethod.codecDelete);
  }

  /**
   * 鎵ц鏇存柊璁惧缂栬В鐮?   *
   * @param productKey 浜у搧鏍囪瘑
   * @param payload 鍘熷鏁版嵁
   * @return 缂栬В鐮佺粨鏋?   */
  public String executeUpdateCodec(String productKey, String payload) {
    return executeCodec(productKey, payload, HTTPCodecMethod.codecUpdate);
  }

  /**
   * 鎵ц鏌ヨ璁惧缂栬В鐮?   *
   * @param productKey 浜у搧鏍囪瘑
   * @param payload 鍘熷鏁版嵁
   * @return 缂栬В鐮佺粨鏋?   */
  public String executeSelectCodec(String productKey, String payload) {
    return executeCodec(productKey, payload, HTTPCodecMethod.codecQuery);
  }

  /**
   * 鎵ц鍔熻兘璋冪敤缂栬В鐮?   *
   * @param productKey 浜у搧鏍囪瘑
   * @param payload 鍘熷鏁版嵁
   * @return 缂栬В鐮佺粨鏋?   */
  public String executeFunctionCodec(String productKey, String payload) {
    return executeCodec(productKey, payload, HTTPCodecMethod.codecFunction);
  }

  /**
   * 鎵ц鍏朵粬鎿嶄綔缂栬В鐮?   *
   * @param productKey 浜у搧鏍囪瘑
   * @param payload 鍘熷鏁版嵁
   * @return 缂栬В鐮佺粨鏋?   */
  public String executeOtherCodec(String productKey, String payload) {
    return executeCodec(productKey, payload, HTTPCodecMethod.codecOther);
  }

  /**
   * 鎵ц缂栬В鐮佸姛鑳芥柟娉?   *
   * @param productKey 浜у搧鏍囪瘑
   * @param payload 鍘熷鏁版嵁
   * @return 缂栬В鐮佺粨鏋?   */
  public String executeCodecFunction(String productKey, String payload) {
    return executeCodec(productKey, payload, HTTPCodecMethod.codecFunction);
  }

  /**
   * 鎵ц缂栬В鐮佸叾浠栨柟娉?   *
   * @param productKey 浜у搧鏍囪瘑
   * @param payload 鍘熷鏁版嵁
   * @return 缂栬В鐮佺粨鏋?   */
  public String executeCodecOther(String productKey, String payload) {
    return executeCodec(productKey, payload, HTTPCodecMethod.codecOther);
  }

  public <R> List<R> decode(String productKey, String payload, Class<R> elementType) {
    // 寮€濮嬭В鐮佹搷浣?    List<R> rs = null;
    long t1 = System.currentTimeMillis();
    if (support(productKey)) {
      // 鏍规嵁绫诲瀷閫夋嫨瑙ｇ爜瀹炵幇绫?      try {
        String result = executeCodec(productKey, payload, HTTPCodecMethod.decode);
        if (StrUtil.isNotBlank(result)) {
          if (JSONUtil.isTypeJSONObject(result)) {
            rs = Stream.of(JSONUtil.toBean(result, elementType)).collect(Collectors.toList());
          } else if (JSONUtil.isTypeJSONArray(result)) {
            rs = JSONUtil.toList(result, elementType);
          } else {
            rs = emptyProtocol(result, elementType);
          }
        }
      } catch (Exception e) {
        log.error("浜у搧缂栧彿={} 鍘熷鎶ユ枃={} , 瑙ｇ爜鎶ラ敊", productKey, payload, e);
      }
    } else {
      rs = emptyProtocol(payload, elementType);
    }
    long t2 = System.currentTimeMillis();
    log.info(
        "浜у搧缂栧彿={} 鍘熷鎶ユ枃={} , 瑙ｇ爜={} 鑰楁椂={}ms", productKey, payload, JSONUtil.toJsonStr(rs), (t2 - t1));
    return rs;
  }

  /** 褰撶紪瑙ｇ爜涓虹┖锛屾嫾瑁卲ayload */
  private <R> List<R> emptyProtocol(String content, Class<R> elementType) {
    // 濡傛灉娑堟伅鍐呭涓虹┖锛屽垯褰撲竴涓?绌烘姤鏂?灞炴€т笂鎶?    List<R> list = new ArrayList<>();
    // 濡傛灉娑堟伅鏄函瀛楃涓?    try {
      R upRequest = JSONUtil.toBean(content, elementType);
      // 妫€鏌ユ槸鍚︽槸UPRequest鐨勫瓙绫伙紝濡傛灉鏄垯璁剧疆榛樿鍊?      if (upRequest instanceof UPRequest request) {
        request.setEmptyProtocol(true);
        request.setMessageType(MessageType.PROPERTIES);
        request.setPayload(content);
      }
      list.add(upRequest);
    } catch (Exception e) {
      log.warn("emptyProtocol: ", e);
    }
    return list;
  }
}

