/// *
// *
// * Copyright (c) 2025, LiexIoT. All Rights Reserved.
// *
// * @Description: 鏈枃浠剁敱 gitee.com/LiexIoT 寮€鍙戝苟鎷ユ湁鐗堟潈锛屾湭缁忔巿鏉冧弗绂佹搮鑷晢鐢ㄣ€佸鍒舵垨浼犳挱銆?// * @Author: gitee.com/LiexIoT
// * @Email: wo8335224@gmail.com
// * @Wechat: outlookFil
// *
// *
// */
//
// package cn.universal.protocol.mqtt.v2.processor.topic;
//
// import entity.cn.universal.protocol.mqtt.MQTTUPRequest;
// import processor.cn.universal.protocol.mqtt.MqttMessageProcessor;
// import topic.cn.universal.protocol.mqtt.MQTTTopicManager;
// import topic.cn.universal.protocol.mqtt.MQTTTopicType;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.stereotype.Component;
//
/// **
// * 閫忎紶澶勭悊鍣?// * <p>
// * 涓撻棬澶勭悊閫忎紶绾QTT娑堟伅锛?// * - 閫忎紶鍗忚涓婅 ($thing/up/${productKey}/${deviceId})
// * - 閫忎紶鍗忚涓嬭 ($thing/down/${productKey}/${deviceId})
// * <p>
// * 閫忎紶娑堟伅涓嶅仛涓氬姟閫昏緫瑙ｆ瀽锛岀洿鎺ヨ浆鍙戠粰鐩稿簲鐨勫鐞嗛摼
// *
// * @Author gitee.com/LiexIoT
// * @version 1.0
// * @since 2025/1/20
// */
// @Slf4j(topic = "mqtt")
// @Component
// public class PassthroughProcessor implements MqttMessageProcessor {
//
//    @Autowired
//    private MQTTTopicManager topicManager;
//
//    @Override
//    public String getName() {
//        return "閫忎紶澶勭悊鍣?;
//    }
//
//    @Override
//    public String getDescription() {
//        return "澶勭悊閫忎紶鍗忚涓婅鍜屼笅琛屾秷鎭紝涓嶅仛涓氬姟閫昏緫瑙ｆ瀽";
//    }
//
//    @Override
//    public int getOrder() {
//        return 300; // 閫忎紶澶勭悊浼樺厛绾ц緝浣?//    }
//
//    @Override
//    public boolean supports(MQTTUPRequest request) {
//        MQTTTopicManager.TopicInfo topicInfo = topicManager.extractTopicInfo(request.getTopic());
//        return topicInfo.isValid() && topicInfo.getCategory() ==
// MqttConstant.TopicCategory.PASSTHROUGH;
//    }
//
//    @Override
//    public ProcessorResult process(MQTTUPRequest request) {
//        try {
//            MQTTTopicManager.TopicInfo topicInfo =
// topicManager.extractTopicInfo(request.getTopic());
//
//            log.debug("[{}] 寮€濮嬪鐞嗛€忎紶娑堟伅 - 绫诲瀷: {}, 璁惧: {}",
//                getName(), topicInfo.getTopicType(), topicInfo.getDeviceUniqueId());
//
//            // 鏍规嵁閫忎紶娑堟伅绫诲瀷鍒嗗彂澶勭悊
//            switch (topicInfo.getTopicType()) {
//                case PASSTHROUGH_UP:
//                    return processUpstreamPassthrough(request, topicInfo);
//
//                case PASSTHROUGH_DOWN:
//                    return processDownstreamPassthrough(request, topicInfo);
//
//                default:
//                    log.warn("[{}] 涓嶆敮鎸佺殑閫忎紶绫诲瀷: {}", getName(), topicInfo.getTopicType());
//                    return ProcessorResult.CONTINUE;
//            }
//
//        } catch (Exception e) {
//            log.error("[{}] 閫忎紶娑堟伅澶勭悊寮傚父: ", getName(), e);
//            return ProcessorResult.ERROR;
//        }
//    }
//
//    /**
//     * 澶勭悊涓婅閫忎紶娑堟伅
//     */
//    private ProcessorResult processUpstreamPassthrough(MQTTUPRequest request,
// MQTTTopicManager.TopicInfo topicInfo) {
//        try {
//            byte[] rawData = request.getMessageContentAsBytes();
//            String payload = request.getMessageContentAsString();
//
//            log.info("[{}] 澶勭悊涓婅閫忎紶 - 璁惧: {}, 鏁版嵁闀垮害: {}瀛楄妭",
//                getName(), topicInfo.getDeviceUniqueId(), rawData.length);
//
//            // 璁剧疆涓婁笅鏂囦俊鎭?//            request.setContextValue("messageType", "PASSTHROUGH_UPSTREAM");
//            request.setContextValue("topicType", "PASSTHROUGH_UP");
//            request.setContextValue("dataLength", rawData.length);
//            request.setContextValue("rawData", rawData);
//
//            // 閫忎紶鏁版嵁楠岃瘉
//            if (validatePassthroughData(rawData)) {
//                // 璁板綍鏁版嵁缁熻
//                incrementUpstreamCounter(topicInfo.getProductKey(), rawData.length);
//
//                // 鏍囪涓洪€忎紶鏁版嵁锛屼緵鍚庣画澶勭悊鍣ㄨ瘑鍒?//                request.setContextValue("isPassthrough", true);
//                request.setContextValue("needDecode", true); // 鏍囪闇€瑕佽В鐮?//
//                log.debug("[{}] 涓婅閫忎紶澶勭悊鎴愬姛 - 璁惧: {}, 鏁版嵁: {}",
//                    getName(), topicInfo.getDeviceUniqueId(), payload);
//                return ProcessorResult.CONTINUE;
//            } else {
//                log.warn("[{}] 閫忎紶鏁版嵁楠岃瘉澶辫触 - 璁惧: {}", getName(), topicInfo.getDeviceUniqueId());
//                request.setContextValue("validationError", "閫忎紶鏁版嵁鏍煎紡涓嶆纭?);
//                return ProcessorResult.CONTINUE;
//            }
//
//        } catch (Exception e) {
//            log.error("[{}] 涓婅閫忎紶澶勭悊寮傚父 - 璁惧: {}, 寮傚父: ",
//                getName(), topicInfo.getDeviceUniqueId(), e);
//            return ProcessorResult.ERROR;
//        }
//    }
//
//    /**
//     * 澶勭悊涓嬭閫忎紶娑堟伅
//     */
//    private ProcessorResult processDownstreamPassthrough(MQTTUPRequest request,
// MQTTTopicManager.TopicInfo
//    topicInfo) {
//        try {
//            byte[] rawData = request.getMessageContentAsBytes();
//            String payload = request.getMessageContentAsString();
//
//            log.info("[{}] 澶勭悊涓嬭閫忎紶 - 璁惧: {}, 鏁版嵁闀垮害: {}瀛楄妭",
//                getName(), topicInfo.getDeviceUniqueId(), rawData.length);
//
//            // 璁剧疆涓婁笅鏂囦俊鎭?//            request.setContextValue("messageType", "PASSTHROUGH_DOWNSTREAM");
//            request.setContextValue("topicType", "PASSTHROUGH_DOWN");
//            request.setContextValue("dataLength", rawData.length);
//            request.setContextValue("rawData", rawData);
//
//            // 閫忎紶鏁版嵁楠岃瘉
//            if (validatePassthroughData(rawData)) {
//                // 璁板綍鏁版嵁缁熻
//                incrementDownstreamCounter(topicInfo.getProductKey(), rawData.length);
//
//                // 鏍囪涓洪€忎紶鏁版嵁
//                request.setContextValue("isPassthrough", true);
//                request.setContextValue("needEncode", true); // 鏍囪闇€瑕佺紪鐮?//
//                // 涓嬭閫忎紶鍙兘闇€瑕佸洖澶嶇‘璁?//                if (needAcknowledge(rawData)) {
//                    request.setContextValue("needReply", true);
//                    request.setContextValue("replyTopic", buildAckTopic(topicInfo));
//                }
//
//                log.debug("[{}] 涓嬭閫忎紶澶勭悊鎴愬姛 - 璁惧: {}, 鏁版嵁: {}",
//                    getName(), topicInfo.getDeviceUniqueId(), payload);
//                return ProcessorResult.CONTINUE;
//            } else {
//                log.warn("[{}] 閫忎紶鏁版嵁楠岃瘉澶辫触 - 璁惧: {}", getName(), topicInfo.getDeviceUniqueId());
//                request.setContextValue("validationError", "閫忎紶鏁版嵁鏍煎紡涓嶆纭?);
//                return ProcessorResult.CONTINUE;
//            }
//
//        } catch (Exception e) {
//            log.error("[{}] 涓嬭閫忎紶澶勭悊寮傚父 - 璁惧: {}, 寮傚父: ",
//                getName(), topicInfo.getDeviceUniqueId(), e);
//            return ProcessorResult.ERROR;
//        }
//    }
//
//    /**
//     * 楠岃瘉閫忎紶鏁版嵁
//     */
//    private boolean validatePassthroughData(byte[] data) {
//        // 鍩烘湰楠岃瘉锛氭暟鎹笉鑳戒负绌?//        if (data == null || data.length == 0) {
//            return false;
//        }
//
//        // 鏁版嵁闀垮害闄愬埗锛堜緥濡備笉瓒呰繃64KB锛?//        if (data.length > 64 * 1024) {
//            log.warn("[{}] 閫忎紶鏁版嵁杩囧ぇ: {}瀛楄妭", getName(), data.length);
//            return false;
//        }
//
//        return true;
//    }
//
//    /**
//     * 妫€鏌ユ槸鍚﹂渶瑕佺‘璁ゅ洖澶?//     */
//    private boolean needAcknowledge(byte[] data) {
//        // 閫忎紶鏁版嵁鐨勭‘璁ら€昏緫鍙互鏍规嵁鍗忚瀹氬埗
//        // 杩欓噷绠€鍗曞垽鏂細濡傛灉鏁版嵁浠ョ壒瀹氬瓧鑺傚紑澶达紝鍒欓渶瑕佺‘璁?//        return data.length > 0 && (data[0] & 0x80) != 0; // 鏈€楂樹綅涓?琛ㄧず闇€瑕佺‘璁?//    }
//
//    /**
//     * 鏋勫缓纭鍥炲涓婚
//     */
//    private String buildAckTopic(MQTTTopicManager.TopicInfo topicInfo) {
//        // 閫忎紶纭涓婚锛?thing/up/ack/${productKey}/${deviceId}
//        return "$thing/up/ack/" + topicInfo.getProductKey() + "/" + topicInfo.getDeviceId();
//    }
//
//    /**
//     * 澧炲姞涓婅璁℃暟鍣?//     */
//    private void incrementUpstreamCounter(String productKey, int dataLength) {
//        // TODO: 瀹炵幇涓婅閫忎紶缁熻閫昏緫
//        log.debug("[{}] 涓婅閫忎紶璁℃暟鍣ㄥ鍔?- 浜у搧: {}, 鏁版嵁闀垮害: {}瀛楄妭",
//            getName(), productKey, dataLength);
//    }
//
//    /**
//     * 澧炲姞涓嬭璁℃暟鍣?//     */
//    private void incrementDownstreamCounter(String productKey, int dataLength) {
//        // TODO: 瀹炵幇涓嬭閫忎紶缁熻閫昏緫
//        log.debug("[{}] 涓嬭閫忎紶璁℃暟鍣ㄥ鍔?- 浜у搧: {}, 鏁版嵁闀垮害: {}瀛楄妭",
//            getName(), productKey, dataLength);
//    }
//
//    /**
//     * 灏濊瘯瑙ｆ瀽閫忎紶鏁版嵁鐨勭被鍨?//     */
//    private String parsePassthroughDataType(byte[] data) {
//        if (data == null || data.length == 0) {
//            return "UNKNOWN";
//        }
//
//        // 鏍规嵁鏁版嵁鐗瑰緛鍒ゆ柇绫诲瀷
//        if (data.length >= 2) {
//            int header = ((data[0] & 0xFF) << 8) | (data[1] & 0xFF);
//
//            switch (header & 0xF000) {
//                case 0x1000:
//                    return "SENSOR_DATA";
//                case 0x2000:
//                    return "CONTROL_CMD";
//                case 0x3000:
//                    return "CONFIG_DATA";
//                default:
//                    return "RAW_DATA";
//            }
//        }
//
//        return "RAW_DATA";
//    }
//
//    /**
//     * 鎻愬彇璁惧淇℃伅锛堝鏋滈€忎紶鏁版嵁涓寘鍚級
//     */
//    private void extractDeviceInfo(MQTTUPRequest request, byte[] data) {
//        try {
//            // 灏濊瘯浠庨€忎紶鏁版嵁涓彁鍙栬澶囩浉鍏充俊鎭?//            String dataType = parsePassthroughDataType(data);
//            request.setContextValue("passthroughDataType", dataType);
//
//            // 濡傛灉鏄紶鎰熷櫒鏁版嵁锛屽彲鑳藉寘鍚椂闂存埑绛変俊鎭?//            if ("SENSOR_DATA".equals(dataType) && data.length >= 8) {
//                // 鍋囪鍚?涓瓧鑺傛槸鏃堕棿鎴?//                long timestamp = 0;
//                for (int i = 4; i < 8; i++) {
//                    timestamp = (timestamp << 8) | (data[i] & 0xFF);
//                }
//                request.setContextValue("dataTimestamp", timestamp);
//            }
//
//        } catch (Exception e) {
//            log.debug("[{}] 璁惧淇℃伅鎻愬彇澶辫触: ", getName(), e);
//        }
//    }
//
//    @Override
//    public boolean preCheck(MQTTUPRequest request) {
//        return supports(request);
//    }
//
//    @Override
//    public void postProcess(MQTTUPRequest request, ProcessorResult result) {
//        if (result == ProcessorResult.CONTINUE) {
//            // 閫忎紶澶勭悊瀹屾垚鍚庯紝鎻愬彇棰濆鐨勮澶囦俊鎭?//            byte[] data = (byte[]) request.getContextValue("rawData");
//            if (data != null) {
//                extractDeviceInfo(request, data);
//            }
//
//            log.debug("[{}] 閫忎紶澶勭悊瀹屾垚 - 璁惧: {}", getName(), request.getDeviceUniqueId());
//        } else {
//            log.warn("[{}] 閫忎紶澶勭悊寮傚父 - 璁惧: {}, 缁撴灉: {}",
//                getName(), request.getDeviceUniqueId(), result);
//        }
//    }
//
//    @Override
//    public void onError(MQTTUPRequest request, Exception e) {
//        log.error("[{}] 閫忎紶澶勭悊鍣ㄥ紓甯?- 璁惧: {}, 寮傚父: ",
//            getName(), request.getDeviceUniqueId(), e);
//        request.setError("閫忎紶澶勭悊澶辫触: " + e.getMessage());
//    }
//
//    @Override
//    public int getPriority() {
//        // 閫忎紶澶勭悊浼樺厛绾т腑绛?//        return 5;
//    }
// }

