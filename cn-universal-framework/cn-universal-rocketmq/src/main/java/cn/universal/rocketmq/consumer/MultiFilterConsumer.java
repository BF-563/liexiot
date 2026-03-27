// package cn.universal.rocketmq.consumer;
//
// import cn.hutool.json.JSONObject;
// import cn.hutool.json.JSONUtil;
// import cn.universal.protocol.tcp.util.RocketMQMessageUtil;
// import lombok.extern.slf4j.Slf4j;
// import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
// import org.apache.rocketmq.spring.core.RocketMQListener;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.stereotype.Component;
//
/// **
// * 澶氳繃婊ゆ柟妗堟秷璐硅€呯ず渚?// * 灞曠ず涓嶅悓鐨勬秷鎭繃婊ゆ柟妗?// *
// * @version 1.0
// * @Author gitee.com/LiexIoT
// * @since 2025/1/27
// */
// @Component
// @Slf4j
// public class MultiFilterConsumer {
//
//    @Autowired
//    private InstanceIdProvider instanceIdProvider;
//
//    @Autowired
//    private RocketMQMessageUtil rocketMQMessageUtil;
//
//    /**
//     * 鏂规1: Tag杩囨护娑堣垂鑰咃紙鎺ㄨ崘锛?//     * 浣跨敤Tag杩囨护锛屾€ц兘濂斤紝閰嶇疆绠€鍗?//     */
//    @Component
//    @RocketMQMessageListener(
//        topic = "tcp-message-topic",
//        consumerGroup = "tcp-message-consumer-tag",
//        selectorExpression = "!instance-*"  // 鎺掗櫎鎵€鏈塱nstance-寮€澶寸殑Tag
//    )
//    public static class TagFilterConsumer implements RocketMQListener<String> {
//
//        @Autowired
//        private InstanceIdProvider instanceIdProvider;
//
//        @Override
//        public void onMessage(String message) {
//            try {
//                // 搴旂敤灞傝繃婊や綔涓哄厹搴曟柟妗?//                if (message != null && message.contains(IotConstant.CURRENT_INSTANCE_ID)) {
//                    String sourceId = extractSourceId(message);
//                    if (sourceId != null && instanceIdProvider.isOwnMessage(sourceId)) {
//                        log.debug("Tag杩囨护锛氳烦杩囪嚜宸卞彂鍑虹殑娑堟伅: sourceId={}", sourceId);
//                        return;
//                    }
//                }
//
//                log.info("Tag杩囨护娑堣垂鑰呮敹鍒版秷鎭? {}", message);
//                // 澶勭悊娑堟伅
//            } catch (Exception e) {
//                log.error("Tag杩囨护娑堣垂鑰呭鐞嗘秷鎭け璐? message={}, error={}", message, e.getMessage(), e);
//            }
//        }
//
//        private String extractSourceId(String message) {
//            try {
//                int startIndex = message.indexOf("\"sourceId\":\"");
//                if (startIndex != -1) {
//                    startIndex += 12;
//                    int endIndex = message.indexOf("\"", startIndex);
//                    if (endIndex != -1) {
//                        return message.substring(startIndex, endIndex);
//                    }
//                }
//            } catch (Exception e) {
//                log.debug("鎻愬彇sourceId澶辫触: {}", e.getMessage());
//            }
//            return null;
//        }
//    }
//
//    /**
//     * 鏂规2: 搴旂敤灞傝繃婊ゆ秷璐硅€?//     * 鎺ユ敹鎵€鏈夋秷鎭紝鍦ㄥ簲鐢ㄥ眰杩囨护
//     */
//    @Component
//    @RocketMQMessageListener(
//        topic = "tcp-message-topic",
//        consumerGroup = "tcp-message-consumer-app"
//    )
//    public static class AppFilterConsumer implements RocketMQListener<String> {
//
//        @Autowired
//        private InstanceIdProvider instanceIdProvider;
//
//        @Override
//        public void onMessage(String message) {
//            try {
//                // 瑙ｆ瀽娑堟伅
//                JSONObject messageJson = JSONUtil.parseObj(message);
//                String sourceId = messageJson.getStr(IotConstant.CURRENT_INSTANCE_ID);
//
//                // 搴旂敤灞傝繃婊わ細妫€鏌ユ槸鍚︿负鑷繁鐨勬秷鎭?//                if (instanceIdProvider.isOwnMessage(sourceId)) {
//                    log.debug("搴旂敤灞傝繃婊わ細璺宠繃鑷繁鍙戝嚭鐨勬秷鎭? sourceId={}", sourceId);
//                    return;
//                }
//
//                log.info("搴旂敤灞傝繃婊ゆ秷璐硅€呮敹鍒版潵鑷叾浠栧疄渚嬬殑娑堟伅: sourceId={}", sourceId);
//                // 澶勭悊娑堟伅
//
//            } catch (Exception e) {
//                log.error("澶勭悊娑堟伅澶辫触: message={}, error={}", message, e.getMessage(), e);
//            }
//        }
//    }
//
//    /**
//     * 鏂规3: 娣峰悎杩囨护娑堣垂鑰?//     * 浣跨敤Tag棰勮繃婊?+ 搴旂敤灞傜簿纭繃婊?//     */
//    @Component
//    @RocketMQMessageListener(
//        topic = "tcp-message-topic",
//        consumerGroup = "tcp-message-consumer-hybrid",
//        selectorExpression = "business"  // 鍙帴鏀禸usiness鏍囩鐨勬秷鎭?//    )
//    public static class HybridFilterConsumer implements RocketMQListener<String> {
//
//        @Autowired
//        private InstanceIdProvider instanceIdProvider;
//
//        @Override
//        public void onMessage(String message) {
//            try {
//                // 瑙ｆ瀽娑堟伅
//                JSONObject messageJson = JSONUtil.parseObj(message);
//                String sourceId = messageJson.getStr(IotConstant.CURRENT_INSTANCE_ID);
//
//                // 搴旂敤灞傜簿纭繃婊?//                if (instanceIdProvider.isOwnMessage(sourceId)) {
//                    log.debug("娣峰悎杩囨护锛氳烦杩囪嚜宸卞彂鍑虹殑娑堟伅: sourceId={}", sourceId);
//                    return;
//                }
//
//                log.info("娣峰悎杩囨护娑堣垂鑰呮敹鍒颁笟鍔℃秷鎭? sourceId={}", sourceId);
//                // 澶勭悊娑堟伅
//
//            } catch (Exception e) {
//                log.error("澶勭悊娑堟伅澶辫触: message={}, error={}", message, e.getMessage(), e);
//            }
//        }
//    }
//
//    /**
//     * 鏂规4: 骞挎挱娑堣垂鑰?//     * 鎺ユ敹鎵€鏈夋秷鎭紝鍖呮嫭鑷繁鐨勶紙閫傜敤浜庢煇浜涚壒娈婂満鏅級
//     */
//    @Component
//    @RocketMQMessageListener(
//        topic = "tcp-message-topic",
//        consumerGroup = "tcp-message-consumer-broadcast",
//        messageModel = org.apache.rocketmq.spring.annotation.MessageModel.BROADCASTING
//    )
//    public static class BroadcastConsumer implements RocketMQListener<String> {
//
//        @Autowired
//        private InstanceIdProvider instanceIdProvider;
//
//        @Override
//        public void onMessage(String message) {
//            try {
//                JSONObject messageJson = JSONUtil.parseObj(message);
//                String sourceId = messageJson.getStr(IotConstant.CURRENT_INSTANCE_ID);
//
//                log.info("骞挎挱娑堣垂鑰呮敹鍒版秷鎭? sourceId={}, 褰撳墠瀹炰緥={}",
//                    sourceId, instanceIdProvider.getSimpleInstanceId());
//
//                // 骞挎挱妯″紡涓嬪彲鑳介渶瑕佸鐞嗚嚜宸辩殑娑堟伅
//                if (instanceIdProvider.isOwnMessage(sourceId)) {
//                    log.info("骞挎挱妯″紡锛氬鐞嗚嚜宸卞彂鍑虹殑娑堟伅");
//                }
//
//                // 澶勭悊娑堟伅
//
//            } catch (Exception e) {
//                log.error("澶勭悊娑堟伅澶辫触: message={}, error={}", message, e.getMessage(), e);
//            }
//        }
//    }
// }

