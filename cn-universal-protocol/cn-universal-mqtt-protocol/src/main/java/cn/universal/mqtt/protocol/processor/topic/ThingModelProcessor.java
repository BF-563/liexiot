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
// import com.fasterxml.jackson.databind.JsonNode;
// import com.fasterxml.jackson.databind.ObjectMapper;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.stereotype.Component;
//
/// **
// * 鐗╂ā鍨嬪鐞嗗櫒
// * <p>
// * 涓撻棬澶勭悊鐗╂ā鍨嬬浉鍏崇殑MQTT娑堟伅锛?// * - 灞炴€т笂鎶?($thing/up/property/${productKey}/${deviceId})
// * - 浜嬩欢涓婃姤 ($thing/up/event/${productKey}/${deviceId})
// * - 涓嬭鎺у埗 ($thing/down/${productKey}/${deviceId})
// *
// * @Author gitee.com/LiexIoT
// * @version 1.0
// * @since 2025/1/20
// */
// @Slf4j(topic = "mqtt")
// @Component
// public class ThingModelProcessor implements MqttMessageProcessor {
//
//    @Autowired
//    private MQTTTopicManager topicManager;
//
//    private final ObjectMapper objectMapper = new ObjectMapper();
//
//    @Override
//    public String getName() {
//        return "鐗╂ā鍨嬪鐞嗗櫒";
//    }
//
//    @Override
//    public String getDescription() {
//        return "澶勭悊璁惧灞炴€т笂鎶ャ€佷簨浠朵笂鎶ュ拰涓嬭鎺у埗娑堟伅";
//    }
//
//    @Override
//    public int getOrder() {
//        return 100; // 鐗╂ā鍨嬪鐞嗕紭鍏堢骇杈冮珮
//    }
//
//    @Override
//    public boolean supports(MQTTUPRequest request) {
//        MQTTTopicManager.TopicInfo topicInfo = topicManager.extractTopicInfo(request.getTopic());
//        return topicInfo.isValid() && topicInfo.getCategory() ==
// MqttConstant.TopicCategory.THING_MODEL;
//    }
//
//    @Override
//    public ProcessorResult process(MQTTUPRequest request) {
//        try {
//            MQTTTopicManager.TopicInfo topicInfo =
// topicManager.extractTopicInfo(request.getTopic());
//
//            log.debug("[{}] 寮€濮嬪鐞嗙墿妯″瀷娑堟伅 - 绫诲瀷: {}, 璁惧: {}",
//                getName(), topicInfo.getTopicType(), topicInfo.getDeviceUniqueId());
//
//            // 鏍规嵁鍏蜂綋鐨勭墿妯″瀷绫诲瀷鍒嗗彂澶勭悊
//            switch (topicInfo.getTopicType()) {
//                case THING_PROPERTY_UP:
//                    return processPropertyReport(request, topicInfo);
//
//                case THING_EVENT_UP:
//                    return processEventReport(request, topicInfo);
//
//                case THING_DOWN:
//                    return processDownstreamControl(request, topicInfo);
//
//                default:
//                    log.warn("[{}] 涓嶆敮鎸佺殑鐗╂ā鍨嬬被鍨? {}", getName(), topicInfo.getTopicType());
//                    return ProcessorResult.CONTINUE;
//            }
//
//        } catch (Exception e) {
//            log.error("[{}] 鐗╂ā鍨嬫秷鎭鐞嗗紓甯? ", getName(), e);
//            return ProcessorResult.ERROR;
//        }
//    }
//
//    /**
//     * 澶勭悊灞炴€т笂鎶?//     */
//    private ProcessorResult processPropertyReport(MQTTUPRequest request,
// MQTTTopicManager.TopicInfo topicInfo) {
//        try {
//            String payload = request.getMessageContentAsString();
//            JsonNode propertyData = objectMapper.readTree(payload);
//
//            log.info("[{}] 澶勭悊灞炴€т笂鎶?- 璁惧: {}, 灞炴€ф暟閲? {}",
//                getName(), topicInfo.getDeviceUniqueId(), propertyData.size());
//
//            // 璁剧疆涓婁笅鏂囦俊鎭?//            request.setContextValue("messageType", "PROPERTY_REPORT");
//            request.setContextValue("topicType", "THING_PROPERTY_UP");
//            request.setContextValue("propertyCount", propertyData.size());
//
//            // 瑙ｆ瀽鍜岄獙璇佸睘鎬ф暟鎹?//            if (validatePropertyData(propertyData)) {
//                // 瀛樺偍灞炴€ф暟鎹埌涓婁笅鏂?//                request.setContextValue("propertyData", propertyData);
//
//                // 璁板綍澶勭悊缁熻
//                incrementPropertyCounter(topicInfo.getProductKey());
//
//                log.debug("[{}] 灞炴€т笂鎶ュ鐞嗘垚鍔?- 璁惧: {}", getName(), topicInfo.getDeviceUniqueId());
//                return ProcessorResult.CONTINUE;
//            } else {
//                log.warn("[{}] 灞炴€ф暟鎹獙璇佸け璐?- 璁惧: {}", getName(), topicInfo.getDeviceUniqueId());
//                request.setContextValue("validationError", "灞炴€ф暟鎹牸寮忎笉姝ｇ‘");
//                return ProcessorResult.CONTINUE;
//            }
//
//        } catch (Exception e) {
//            log.error("[{}] 灞炴€т笂鎶ュ鐞嗗紓甯?- 璁惧: {}, 寮傚父: ",
//                getName(), topicInfo.getDeviceUniqueId(), e);
//            return ProcessorResult.ERROR;
//        }
//    }
//
//    /**
//     * 澶勭悊浜嬩欢涓婃姤
//     */
//    private ProcessorResult processEventReport(MQTTUPRequest request, MQTTTopicManager.TopicInfo
// topicInfo) {
//        try {
//            String payload = request.getMessageContentAsString();
//            JsonNode eventData = objectMapper.readTree(payload);
//
//            log.info("[{}] 澶勭悊浜嬩欢涓婃姤 - 璁惧: {}, 浜嬩欢: {}",
//                getName(), topicInfo.getDeviceUniqueId(),
// eventData.path("eventType").asText("unknown"));
//
//            // 璁剧疆涓婁笅鏂囦俊鎭?//            request.setContextValue("messageType", "EVENT_REPORT");
//            request.setContextValue("topicType", "THING_EVENT_UP");
//            request.setContextValue("eventType", eventData.path("eventType").asText());
//            request.setContextValue("eventLevel", eventData.path("level").asText("INFO"));
//
//            // 瑙ｆ瀽浜嬩欢鏁版嵁
//            if (validateEventData(eventData)) {
//                // 瀛樺偍浜嬩欢鏁版嵁鍒颁笂涓嬫枃
//                request.setContextValue("eventData", eventData);
//
//                // 妫€鏌ユ槸鍚﹂渶瑕佸憡璀?//                String eventLevel = eventData.path("level").asText("INFO");
//                if ("ERROR".equals(eventLevel) || "CRITICAL".equals(eventLevel)) {
//                    request.setContextValue("needAlert", true);
//                    log.warn("[{}] 楂樼骇鍒簨浠朵笂鎶?- 璁惧: {}, 绾у埆: {}",
//                        getName(), topicInfo.getDeviceUniqueId(), eventLevel);
//                }
//
//                // 璁板綍澶勭悊缁熻
//                incrementEventCounter(topicInfo.getProductKey(), eventLevel);
//
//                log.debug("[{}] 浜嬩欢涓婃姤澶勭悊鎴愬姛 - 璁惧: {}", getName(), topicInfo.getDeviceUniqueId());
//                return ProcessorResult.CONTINUE;
//            } else {
//                log.warn("[{}] 浜嬩欢鏁版嵁楠岃瘉澶辫触 - 璁惧: {}", getName(), topicInfo.getDeviceUniqueId());
//                request.setContextValue("validationError", "浜嬩欢鏁版嵁鏍煎紡涓嶆纭?);
//                return ProcessorResult.CONTINUE;
//            }
//
//        } catch (Exception e) {
//            log.error("[{}] 浜嬩欢涓婃姤澶勭悊寮傚父 - 璁惧: {}, 寮傚父: ",
//                getName(), topicInfo.getDeviceUniqueId(), e);
//            return ProcessorResult.ERROR;
//        }
//    }
//
//    /**
//     * 澶勭悊涓嬭鎺у埗
//     */
//    private ProcessorResult processDownstreamControl(MQTTUPRequest request,
// MQTTTopicManager.TopicInfo topicInfo) {
//        try {
//            String payload = request.getMessageContentAsString();
//            JsonNode controlData = objectMapper.readTree(payload);
//
//            log.info("[{}] 澶勭悊涓嬭鎺у埗 - 璁惧: {}, 鍛戒护: {}",
//                getName(), topicInfo.getDeviceUniqueId(),
// controlData.path("command").asText("unknown"));
//
//            // 璁剧疆涓婁笅鏂囦俊鎭?//            request.setContextValue("messageType", "DOWNSTREAM_CONTROL");
//            request.setContextValue("topicType", "THING_DOWN");
//            request.setContextValue("command", controlData.path("command").asText());
//            request.setContextValue("commandId", controlData.path("commandId").asText());
//
//            // 瑙ｆ瀽鎺у埗鎸囦护
//            if (validateControlData(controlData)) {
//                // 瀛樺偍鎺у埗鏁版嵁鍒颁笂涓嬫枃
//                request.setContextValue("controlData", controlData);
//
//                // 璁板綍鎺у埗鎸囦护
//                String command = controlData.path("command").asText();
//                log.info("[{}] 涓嬭鎺у埗鎸囦护 - 璁惧: {}, 鍛戒护: {}",
//                    getName(), topicInfo.getDeviceUniqueId(), command);
//
//                // 璁板綍澶勭悊缁熻
//                incrementControlCounter(topicInfo.getProductKey(), command);
//
//                // 鏍囪闇€瑕佸洖澶嶇‘璁?//                request.setContextValue("needReply", true);
//                request.setContextValue("replyTopic", buildReplyTopic(topicInfo));
//
//                log.debug("[{}] 涓嬭鎺у埗澶勭悊鎴愬姛 - 璁惧: {}", getName(), topicInfo.getDeviceUniqueId());
//                return ProcessorResult.CONTINUE;
//            } else {
//                log.warn("[{}] 鎺у埗鏁版嵁楠岃瘉澶辫触 - 璁惧: {}", getName(), topicInfo.getDeviceUniqueId());
//                request.setContextValue("validationError", "鎺у埗鏁版嵁鏍煎紡涓嶆纭?);
//                return ProcessorResult.CONTINUE;
//            }
//
//        } catch (Exception e) {
//            log.error("[{}] 涓嬭鎺у埗澶勭悊寮傚父 - 璁惧: {}, 寮傚父: ",
//                getName(), topicInfo.getDeviceUniqueId(), e);
//            return ProcessorResult.ERROR;
//        }
//    }
//
//    /**
//     * 楠岃瘉灞炴€ф暟鎹牸寮?//     */
//    private boolean validatePropertyData(JsonNode propertyData) {
//        // 鍩烘湰楠岃瘉锛氬繀椤绘槸瀵硅薄绫诲瀷涓旈潪绌?//        if (!propertyData.isObject() || propertyData.size() == 0) {
//            return false;
//        }
//
//        // 楠岃瘉姣忎釜灞炴€ф槸鍚﹀寘鍚繀瑕佸瓧娈?//        return propertyData.fields().hasNext();
//    }
//
//    /**
//     * 楠岃瘉浜嬩欢鏁版嵁鏍煎紡
//     */
//    private boolean validateEventData(JsonNode eventData) {
//        // 鍩烘湰楠岃瘉锛氬繀椤诲寘鍚玡ventType瀛楁
//        if (!eventData.isObject() || !eventData.has("eventType")) {
//            return false;
//        }
//
//        String eventType = eventData.path("eventType").asText();
//        return eventType != null && !eventType.trim().isEmpty();
//    }
//
//    /**
//     * 楠岃瘉鎺у埗鏁版嵁鏍煎紡
//     */
//    private boolean validateControlData(JsonNode controlData) {
//        // 鍩烘湰楠岃瘉锛氬繀椤诲寘鍚玞ommand瀛楁
//        if (!controlData.isObject() || !controlData.has("command")) {
//            return false;
//        }
//
//        String command = controlData.path("command").asText();
//        return command != null && !command.trim().isEmpty();
//    }
//
//    /**
//     * 鏋勫缓鍥炲涓婚
//     */
//    private String buildReplyTopic(MQTTTopicManager.TopicInfo topicInfo) {
//        // 涓嬭鎺у埗鐨勫洖澶嶄富棰橈細$thing/up/reply/${productKey}/${deviceId}
//        return "$thing/up/reply/" + topicInfo.getProductKey() + "/" + topicInfo.getDeviceId();
//    }
//
//    /**
//     * 澧炲姞灞炴€ц鏁板櫒
//     */
//    private void incrementPropertyCounter(String productKey) {
//        // TODO: 瀹炵幇灞炴€х粺璁￠€昏緫
//        log.debug("[{}] 灞炴€ц鏁板櫒澧炲姞 - 浜у搧: {}", getName(), productKey);
//    }
//
//    /**
//     * 澧炲姞浜嬩欢璁℃暟鍣?//     */
//    private void incrementEventCounter(String productKey, String eventLevel) {
//        // TODO: 瀹炵幇浜嬩欢缁熻閫昏緫
//        log.debug("[{}] 浜嬩欢璁℃暟鍣ㄥ鍔?- 浜у搧: {}, 绾у埆: {}", getName(), productKey, eventLevel);
//    }
//
//    /**
//     * 澧炲姞鎺у埗璁℃暟鍣?//     */
//    private void incrementControlCounter(String productKey, String command) {
//        // TODO: 瀹炵幇鎺у埗缁熻閫昏緫
//        log.debug("[{}] 鎺у埗璁℃暟鍣ㄥ鍔?- 浜у搧: {}, 鍛戒护: {}", getName(), productKey, command);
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
//            log.debug("[{}] 鐗╂ā鍨嬪鐞嗗畬鎴?- 璁惧: {}", getName(), request.getDeviceUniqueId());
//        } else {
//            log.warn("[{}] 鐗╂ā鍨嬪鐞嗗紓甯?- 璁惧: {}, 缁撴灉: {}",
//                getName(), request.getDeviceUniqueId(), result);
//        }
//    }
//
//    @Override
//    public void onError(MQTTUPRequest request, Exception e) {
//        log.error("[{}] 鐗╂ā鍨嬪鐞嗗櫒寮傚父 - 璁惧: {}, 寮傚父: ",
//            getName(), request.getDeviceUniqueId(), e);
//        request.setError("鐗╂ā鍨嬪鐞嗗け璐? " + e.getMessage());
//    }
//
//    @Override
//    public int getPriority() {
//        // 鐗╂ā鍨嬪鐞嗕紭鍏堢骇杈冮珮
//        return 10;
//    }
// }

