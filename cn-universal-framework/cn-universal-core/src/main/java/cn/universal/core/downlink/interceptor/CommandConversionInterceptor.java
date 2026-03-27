/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 鏈枃浠剁敱 gitee.com/LiexIoT 寮€鍙戝苟鎷ユ湁鐗堟潈,鏈粡鎺堟潈涓ョ鎿呰嚜鍟嗙敤銆佸鍒舵垨浼犳挱銆? * @Author: gitee.com/LiexIoT
 * @Email: wo8335224@gmail.com
 * @Wechat: outlookFil
 *
 *
 */

package cn.universal.core.downlink.interceptor;

import cn.hutool.core.util.StrUtil;
import cn.universal.core.downlink.DownlinkContext;
import cn.universal.core.downlink.DownlinkInterceptor;
import cn.universal.core.downlink.InterceptorPhase;
import cn.universal.core.downlink.converter.DownRequestConverter;
import cn.universal.core.message.DownRequest;
import cn.universal.core.message.UnifiedDownlinkCommand;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 鍛戒护杞崲鎷︽埅鍣? * 璐熻矗灏哢nifiedDownlinkCommand杞崲涓哄崗璁壒瀹氱殑DownRequest瀵硅薄
 *
 * <p>鎵ц鏃舵満锛歁ID闃舵锛堝湪鍙傛暟楠岃瘉涔嬪悗锛屼笟鍔″鐞嗕箣鍓嶏級
 *
 * <p>杞崲娴佺▼锛? * <ol>
 *   <li>妫€鏌ヤ笂涓嬫枃涓槸鍚﹀瓨鍦║nifiedDownlinkCommand</li>
 *   <li>鏍规嵁鍗忚浠ｇ爜鏌ユ壘瀵瑰簲鐨勮浆鎹㈠櫒</li>
 *   <li>鎵ц杞崲鍓嶇殑棰勫鐞嗭紙preConvert锛?/li>
 *   <li>鎵ц杞崲锛坈onvert锛?/li>
 *   <li>鎵ц杞崲鍚庣殑鍚庡鐞嗭紙postConvert锛?/li>
 *   <li>灏嗚浆鎹㈢粨鏋滆缃埌涓婁笅鏂囦腑</li>
 * </ol>
 *
 * @version 1.0
 * @since 2025/10/25
 */
@Slf4j
@Component
@Order(100) // 鍦ㄩ獙璇佹嫤鎴櫒涔嬪悗鎵ц
public class CommandConversionInterceptor implements DownlinkInterceptor {

  /** 杞崲鍣ㄧ紦瀛橈紙鍗忚浠ｇ爜 -> 杞崲鍣級 */
  private final Map<String, DownRequestConverter<?>> converterCache = new ConcurrentHashMap<>();

  /** 鎵€鏈夎浆鎹㈠櫒鍒楄〃 */
  private List<DownRequestConverter<?>> converters;

  /**
   * 鑷姩娉ㄥ叆鎵€鏈夎浆鎹㈠櫒
   *
   * @param converters 鎵€鏈夊疄鐜颁簡DownRequestConverter鎺ュ彛鐨凚ean
   */
  @Autowired(required = false)
  public void setConverters(List<DownRequestConverter<?>> converters) {
    this.converters = converters;
    if (converters != null && !converters.isEmpty()) {
      // 鎸変紭鍏堢骇鎺掑簭
      converters.sort(Comparator.comparingInt(DownRequestConverter::getPriority));

      // 鍒濆鍖栫紦瀛?      for (DownRequestConverter<?> converter : converters) {
        String protocol = converter.supportedProtocol();
        if (StrUtil.isNotBlank(protocol)) {
          // 濡傛灉鏈夊涓浆鎹㈠櫒鏀寔鍚屼竴鍗忚锛屼紭鍏堢骇楂樼殑浼氳鐩栦紭鍏堢骇浣庣殑
          converterCache.put(protocol.toUpperCase(), converter);
        }
      }

      log.info(
          "鍛戒护杞崲鎷︽埅鍣ㄥ垵濮嬪寲瀹屾垚锛屽姞杞借浆鎹㈠櫒鏁伴噺: {}锛屾敮鎸佸崗璁? {}",
          converters.size(),
          converterCache.keySet());
    } else {
      log.warn("鏈壘鍒颁换浣旸ownRequestConverter瀹炵幇锛屽懡浠よ浆鎹㈠姛鑳藉皢涓嶅彲鐢?);
    }
  }

  @Override
  public String getName() {
    return "CommandConversionInterceptor";
  }

  @Override
  public int getOrder() {
    return 100; // 鍦ㄩ獙璇佹嫤鎴櫒涔嬪悗鎵ц
  }

  @Override
  public InterceptorPhase getPhase() {
    return InterceptorPhase.MID; // 涓疆闃舵锛氬湪娑堟伅杞崲涔嬪悗锛屽叿浣撳鐞嗗櫒涔嬪墠鎵ц
  }

  @Override
  public boolean preHandle(DownlinkContext<?> context) throws Exception {
    try {
      // 1. 妫€鏌ユ槸鍚﹀瓨鍦║nifiedCommand
      UnifiedDownlinkCommand command = context.getCommand();
      if (command == null) {
        log.debug("涓婁笅鏂囦腑鏈壘鍒癠nifiedDownlinkCommand锛岃烦杩囪浆鎹?);
        return true; // 涓嶉樆鏂祦绋嬶紝鍚戝悗鍏煎鏃т唬鐮?      }

      // 2. 鑾峰彇鍗忚浠ｇ爜
      String protocolCode = context.getProtocolCode();
      if (StrUtil.isBlank(protocolCode)) {
        log.warn("鍗忚浠ｇ爜涓虹┖锛屾棤娉曢€夋嫨杞崲鍣?);
        context.markIntercepted("鍗忚浠ｇ爜涓虹┖");
        return false;
      }

      // 3. 鏌ユ壘杞崲鍣?      DownRequestConverter<?> converter = getConverter(protocolCode);
      if (converter == null) {
        log.warn("鏈壘鍒板崗璁甗{}]瀵瑰簲鐨勮浆鎹㈠櫒", protocolCode);
        context.markIntercepted("鏈壘鍒板崗璁浆鎹㈠櫒: " + protocolCode);
        return false;
      }

      // 4. 妫€鏌ヨ浆鎹㈠櫒鏄惁鏀寔褰撳墠鍛戒护
      if (!converter.supports(command)) {
        log.warn("杞崲鍣╗{}]涓嶆敮鎸佸綋鍓嶅懡浠ょ被鍨? {}", converter.getClass().getSimpleName(), command.getCmd());
        context.markIntercepted("杞崲鍣ㄤ笉鏀寔褰撳墠鍛戒护: " + command.getCmd());
        return false;
      }

      // 5. 鎵ц杞崲鍓嶇殑棰勫鐞?      converter.preConvert(command, context);

      // 6. 鎵ц杞崲锛堜娇鐢ㄧ被鍨嬪畨鍏ㄧ殑鏂瑰紡锛?      @SuppressWarnings("unchecked")
      DownRequestConverter<DownRequest> typedConverter = 
          (DownRequestConverter<DownRequest>) converter;
      DownRequest downRequest = typedConverter.convert(command, context);
      if (downRequest == null) {
        log.error("杞崲鍣╗{}]杩斿洖null", converter.getClass().getSimpleName());
        context.markIntercepted("杞崲澶辫触锛氳浆鎹㈠櫒杩斿洖null");
        return false;
      }

      // 7. 鎵ц杞崲鍚庣殑鍚庡鐞嗭紙浣跨敤绫诲瀷瀹夊叏鐨勬柟寮忥級
      typedConverter.postConvert(command, downRequest, context);

      // 8. 灏嗚浆鎹㈢粨鏋滆缃埌涓婁笅鏂囷紙浣跨敤绫诲瀷瀹夊叏鐨勬柟寮忥級
      @SuppressWarnings("unchecked")
      DownlinkContext<DownRequest> typedContext = (DownlinkContext<DownRequest>) context;
      typedContext.setDownRequest(downRequest);
      context.setAttribute("converter", converter.getClass().getSimpleName());

      log.debug(
          "鍛戒护杞崲鎴愬姛: {} -> {}",
          command.getClass().getSimpleName(),
          downRequest.getClass().getSimpleName());

      return true;

    } catch (IllegalArgumentException e) {
      log.error("鍛戒护杞崲澶辫触锛氬弬鏁伴獙璇佸け璐?- {}", e.getMessage());
      context.markIntercepted("鍙傛暟楠岃瘉澶辫触: " + e.getMessage());
      context.setException(e);
      return false;

    } catch (Exception e) {
      log.error("鍛戒护杞崲澶辫触锛氭湭鐭ュ紓甯?, e);
      context.markIntercepted("杞崲寮傚父: " + e.getMessage());
      context.setException(e);
      return false;
    }
  }

  /**
   * 鑾峰彇杞崲鍣紙浼樺厛浠庣紦瀛樿幏鍙栵級
   *
   * @param protocolCode 鍗忚浠ｇ爜
   * @return 杞崲鍣紝濡傛灉鏈壘鍒拌繑鍥瀗ull
   */
  private DownRequestConverter<?> getConverter(String protocolCode) {
    if (StrUtil.isBlank(protocolCode)) {
      return null;
    }

    // 缁熶竴杞负澶у啓鏌ユ壘
    String key = protocolCode.trim().toUpperCase();
    return converterCache.get(key);
  }

  /**
   * 鑾峰彇鎵€鏈夋敮鎸佺殑鍗忚鍒楄〃
   *
   * @return 鍗忚浠ｇ爜鍒楄〃
   */
  public List<String> getSupportedProtocols() {
    return converters.stream()
        .map(DownRequestConverter::supportedProtocol)
        .filter(StrUtil::isNotBlank)
        .sorted()
        .collect(Collectors.toList());
  }

  /**
   * 鍔ㄦ€佹敞鍐岃浆鎹㈠櫒锛堢敤浜庢墿灞曪級
   *
   * @param converter 杞崲鍣ㄥ疄渚?   */
  public void registerConverter(DownRequestConverter<?> converter) {
    if (converter == null) {
      throw new IllegalArgumentException("杞崲鍣ㄤ笉鑳戒负null");
    }

    String protocol = converter.supportedProtocol();
    if (StrUtil.isBlank(protocol)) {
      throw new IllegalArgumentException("鍗忚浠ｇ爜涓嶈兘涓虹┖");
    }

    String key = protocol.trim().toUpperCase();
    converterCache.put(key, converter);

    log.info("鍔ㄦ€佹敞鍐岃浆鎹㈠櫒鎴愬姛: {} -> {}", protocol, converter.getClass().getSimpleName());
  }

  /**
   * 绉婚櫎杞崲鍣?   *
   * @param protocolCode 鍗忚浠ｇ爜
   */
  public void unregisterConverter(String protocolCode) {
    if (StrUtil.isBlank(protocolCode)) {
      return;
    }

    String key = protocolCode.trim().toUpperCase();
    DownRequestConverter<?> removed = converterCache.remove(key);

    if (removed != null) {
      log.info("绉婚櫎杞崲鍣ㄦ垚鍔? {}", protocolCode);
    }
  }

  @Override
  public void postHandle(DownlinkContext<?> context) throws Exception {
    // 鍛戒护杞崲鍦╬reHandle涓畬鎴愶紝postHandle涓嶉渶瑕侀澶栧鐞?  }
}

