package cn.universal.common.event;

import cn.hutool.core.map.MapUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.universal.common.event.processer.FenceEventProcessor;
import cn.universal.common.event.processer.ProductConfigProcessor;
import cn.universal.common.event.processer.TcpDownProcessor;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 浜嬩欢澶勭悊鍣ㄥ伐鍘傜被 缁熶竴绠＄悊鎵€鏈塕edis浜嬩欢澶勭悊鍣? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
@Slf4j
@Component
public class EventProcessorFactory {

  // 鐢靛瓙鍥存爮浜嬩欢澶勭悊鍣?  @Autowired(required = false)
  private FenceEventProcessor fenceEventProcessor;

  // TCP涓嬭鎸囦护澶勭悊鍣?  @Autowired(required = false)
  private TcpDownProcessor tcpDownProcessor;

  /** 澶勭悊鐢靛瓙鍥存爮浜嬩欢 */
  public void handleFenceEvent(EventMessage message) {
    if (fenceEventProcessor != null) {
      try {
        fenceEventProcessor.handleFenceEvent(message);
      } catch (Exception e) {
        log.error("[浜嬩欢澶勭悊鍣╙ 鐢靛瓙鍥存爮浜嬩欢澶勭悊澶辫触", e);
      }
    } else {
      log.warn("[浜嬩欢澶勭悊鍣╙ FenceEventProcessor鏈壘鍒帮紝璺宠繃鐢靛瓙鍥存爮浜嬩欢澶勭悊");
    }
  }

  /** 澶勭悊TCP涓嬭鎸囦护浜嬩欢 */
  public void handleTcpDown(EventMessage message) {
    if (tcpDownProcessor != null) {
      try {
        tcpDownProcessor.handleTcpDownEvent(message);
      } catch (Exception e) {
        log.error("[浜嬩欢澶勭悊鍣╙ TCP涓嬭鎸囦护澶勭悊澶辫触", e);
      }
    } else {
      log.warn("[浜嬩欢澶勭悊鍣╙ TcpDownProcessor鏈壘鍒帮紝璺宠繃TCP涓嬭鎸囦护澶勭悊");
    }
  }

  /** 澶勭悊浜у搧閰嶇疆鏇存柊浜嬩欢 */
  public void handleProductConfigUpdated(EventMessage message) {
    try {
      Map<String, ProductConfigProcessor> beans =
          SpringUtil.getBeansOfType(ProductConfigProcessor.class);
      if (MapUtil.isNotEmpty(beans)) {
        beans.forEach(
            (k, v) -> {
              v.handleProductConfigUpdated(message);
            });
      }
    } catch (Exception e) {
      log.error("[浜嬩欢澶勭悊鍣╙ 浜у搧閰嶇疆鏇存柊澶勭悊澶辫触", e);
    }
  }

  /** 澶勭悊浜у搧閰嶇疆鏇存柊浜嬩欢 */
  public void handleProtocolUpdated(EventMessage message) {
    try {
      Map<String, ProductConfigProcessor> beans =
          SpringUtil.getBeansOfType(ProductConfigProcessor.class);
      if (MapUtil.isNotEmpty(beans)) {
        beans.forEach(
            (k, v) -> {
              v.handleProductConfigUpdated(message);
            });
      }
    } catch (Exception e) {
      log.error("[浜嬩欢澶勭悊鍣╙ 浜у搧鍗忚鏇存柊澶勭悊澶辫触", e);
    }
  }
}

