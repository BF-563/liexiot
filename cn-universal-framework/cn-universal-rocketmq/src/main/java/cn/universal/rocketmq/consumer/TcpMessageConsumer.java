// package cn.universal.rocketmq.consumer;
//
// import cn.hutool.json.JSONObject;
// import cn.hutool.json.JSONUtil;
// import cn.universal.core.config.InstanceIdProvider;
// import cn.universal.protocol.tcp.util.RocketMQMessageUtil;
// import cn.universal.rocketmq.RocketMQFilterStrategy;
// import lombok.extern.slf4j.Slf4j;
// import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
// import org.apache.rocketmq.spring.annotation.SelectorType;
// import org.apache.rocketmq.spring.core.RocketMQListener;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.stereotype.Component;
//
/// **
// * TCP娑堟伅娑堣垂鑰?鐢ㄤ簬澶勭悊鏉ヨ嚜鍏朵粬瀹炰緥鐨凾CP鐩稿叧娑堟伅
// *
// * @version 1.0
// * @Author gitee.com/LiexIoT
// * @since 2025/1/27
// */
// @Component
// @Slf4j
// @RocketMQMessageListener(
//    topic = "tcp-message-topic",
//    consumerGroup = "tcp-message-consumer-group",
//    selectorType = SelectorType.SQL92,  // 榛樿浣跨敤SQL92
//    selectorExpression = "sourceId != '${instanceIdProvider.instanceId}'"
// )
// public class TcpMessageConsumer implements RocketMQListener<String> {
//
//  @Autowired
//  private InstanceIdProvider instanceIdProvider;
//
//  @Autowired
//  private RocketMQFilterStrategy filterStrategy;
//
//  @Autowired
//  private RocketMQMessageUtil rocketMQMessageUtil;
//
//  @Override
//  public void onMessage(String message) {
//    try {
//      // 璁板綍褰撳墠杩囨护绛栫暐
//      log.debug("褰撳墠杩囨护绛栫暐: {}", filterStrategy.getStrategyInfo());
//
//      // 瑙ｆ瀽娑堟伅
//      JSONObject messageJson = JSONUtil.parseObj(message);
//      String sourceId = messageJson.getStr(IotConstant.CURRENT_INSTANCE_ID);
//      String messageType = messageJson.getStr("messageType");
//      String payload = messageJson.getStr("payload");
//
//      // 搴旂敤灞傝繃婊や綔涓哄厹搴曟柟妗堬紙闃叉SQL92閰嶇疆閿欒锛?//      if (instanceIdProvider.isOwnMessage(sourceId)) {
//        log.debug("璺宠繃鑷繁鍙戝嚭鐨勬秷鎭? sourceId={}, messageType={}, 绛栫暐={}",
//            sourceId, messageType, filterStrategy.getCurrentStrategy().name());
//        return;
//      }
//
//      log.info("鏀跺埌鏉ヨ嚜鍏朵粬瀹炰緥鐨勬秷鎭? sourceId={}, messageType={}, instanceId={}, 绛栫暐={}",
//          sourceId, messageType, instanceIdProvider.getSimpleInstanceId(),
//          filterStrategy.getCurrentStrategy().name());
//
//      // 鏍规嵁娑堟伅绫诲瀷澶勭悊
//      processMessageByType(messageType, payload, sourceId);
//
//    } catch (Exception e) {
//      log.error("澶勭悊娑堟伅澶辫触: message={}, error={}", message, e.getMessage(), e);
//    }
//  }
//
//  /**
//   * 鏍规嵁娑堟伅绫诲瀷澶勭悊娑堟伅
//   *
//   * @param messageType 娑堟伅绫诲瀷
//   * @param payload     娑堟伅鍐呭
//   * @param sourceId    娑堟伅婧怚D
//   */
//  private void processMessageByType(String messageType, String payload, String sourceId) {
//    switch (messageType) {
//      case "DEVICE_CONNECT":
//        handleDeviceConnect(payload, sourceId);
//        break;
//      case "DEVICE_DISCONNECT":
//        handleDeviceDisconnect(payload, sourceId);
//        break;
//      case "DEVICE_MESSAGE":
//        handleDeviceMessage(payload, sourceId);
//        break;
//      case "PRODUCT_CONFIG_UPDATE":
//        handleProductConfigUpdate(payload, sourceId);
//        break;
//      default:
//        log.warn("鏈煡鐨勬秷鎭被鍨? messageType={}", messageType);
//    }
//  }
//
//  /**
//   * 澶勭悊璁惧杩炴帴娑堟伅
//   */
//  private void handleDeviceConnect(String payload, String sourceId) {
//    log.info("澶勭悊璁惧杩炴帴娑堟伅: payload={}, 鏉ヨ嚜瀹炰緥={}", payload, sourceId);
//    // 浣犵殑璁惧杩炴帴澶勭悊閫昏緫
//  }
//
//  /**
//   * 澶勭悊璁惧鏂紑娑堟伅
//   */
//  private void handleDeviceDisconnect(String payload, String sourceId) {
//    log.info("澶勭悊璁惧鏂紑娑堟伅: payload={}, 鏉ヨ嚜瀹炰緥={}", payload, sourceId);
//    // 浣犵殑璁惧鏂紑澶勭悊閫昏緫
//  }
//
//  /**
//   * 澶勭悊璁惧娑堟伅
//   */
//  private void handleDeviceMessage(String payload, String sourceId) {
//    log.info("澶勭悊璁惧娑堟伅: payload={}, 鏉ヨ嚜瀹炰緥={}", payload, sourceId);
//    // 浣犵殑璁惧娑堟伅澶勭悊閫昏緫
//  }
//
//  /**
//   * 澶勭悊浜у搧閰嶇疆鏇存柊娑堟伅
//   */
//  private void handleProductConfigUpdate(String payload, String sourceId) {
//    log.info("澶勭悊浜у搧閰嶇疆鏇存柊娑堟伅: payload={}, 鏉ヨ嚜瀹炰緥={}", payload, sourceId);
//    // 浣犵殑浜у搧閰嶇疆鏇存柊澶勭悊閫昏緫
//  }
// }

