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

package cn.universal.rocketmq;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.universal.core.base.monitor.NetMonitor;
import cn.universal.core.config.InstanceIdProvider;
import cn.universal.core.constant.IotConstant;
import cn.universal.persistence.base.IotUPRocketMQAdapter;
import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.remoting.protocol.body.Connection;
import org.apache.rocketmq.remoting.protocol.body.ConsumerConnection;
import org.apache.rocketmq.remoting.protocol.body.GroupList;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.apache.rocketmq.spring.support.RocketMQHeaders;
import org.apache.rocketmq.tools.admin.DefaultMQAdminExt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.Role;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * RocketMQ娑堟伅鏈嶅姟绫? *
 * <p>鎻愪緵IoT骞冲彴涓秷鎭槦鍒楃殑鏍稿績鍔熻兘锛屽寘鎷細 - 鍚屾/寮傛娑堟伅鍙戦€?- 椤哄簭娑堟伅鍙戦€侊紙FIFO锛?- 寤惰繜娑堟伅鍙戦€?- 浜嬪姟娑堟伅鏀寔 - 娑堟伅鐩戞帶鍜屽仴搴锋鏌?- 娑堣垂鑰呰繛鎺ョ姸鎬佺洃鎺? *
 * <p>瀹炵幇浜咺otUPRocketMQAdapter鍜孯ocketMQMonitor鎺ュ彛锛?涓篒oT骞冲彴鎻愪緵缁熶竴鐨勬秷鎭槦鍒楁湇鍔? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2023/6/28
 */
@Service("rocketMQService")
@Slf4j
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
public class RocketMQService implements IotUPRocketMQAdapter, RocketMQMonitor {

  @Resource private RocketMQTemplate rocketMQTemplate;

  @Autowired private InstanceIdProvider instanceIdProvider;

  @Value("${platform.rocketmq.topic}")
  private String defaultTopic;

  @Value("${platform.rocketmq.heartbeat.topic}")
  private String heartTopic;

  @Value("${platform.rocketmq.logConsumerGroup:log}")
  private String logConsumerGroup;

  @Value("${rocketmq.name-server}")
  private String nameServer;

  @Resource private DefaultMQAdminExt rocketMQAdmin;

  /**
   * 妫€鏌ocketMQ杩炴帴鐘舵€?   *
   * <p>閫氳繃鐩戞帶鍣ㄦ鏌ocketMQ鏈嶅姟鍣ㄧ殑杩炴帴鐘舵€?鐢ㄤ簬鍒ゆ柇娑堟伅闃熷垪鏈嶅姟鏄惁鍙敤
   *
   * @return true琛ㄧず杩炴帴姝ｅ父锛宖alse琛ㄧず杩炴帴寮傚父
   */
  public boolean rocketmqNormal() {
    Map<String, Boolean> connectionStatus = NetMonitor.getConnectionStatus();
    if (ObjectUtil.isNotNull(connectionStatus.get(nameServer))
        && !connectionStatus.get(nameServer)) {
      log.warn("rocketmq is not connected");
      return false;
    }
    return true;
  }

  /**
   * 鍚屾鍙戦€佹秷鎭?   *
   * <p>鍚屾鏂瑰紡鍙戦€佹秷鎭埌鎸囧畾涓婚锛屼細绛夊緟鍙戦€佺粨鏋?閫傜敤浜庡娑堟伅鍙戦€佺粨鏋滄湁涓ユ牸瑕佹眰鍦烘櫙
   *
   * @param topic 娑堟伅涓婚锛屽鏋滀负绌哄垯浣跨敤榛樿涓婚
   * @param message 瑕佸彂閫佺殑娑堟伅瀵硅薄
   */
  @Override
  public Object send(String topic, String message) {
    return send(topic, message, instanceIdProvider.getInstanceId());
  }

  @Override
  public Object send(String topic, String message, String tag) {
    String instanceId = instanceIdProvider.getInstanceId();
    String tp = StrUtil.isBlank(topic) ? defaultTopic : topic;
    MessageBuilder<String> builder =
        MessageBuilder.withPayload(message).setHeader(IotConstant.CURRENT_INSTANCE_ID, instanceId);
    if (tag != null) {
      builder.setHeader(RocketMQHeaders.TAGS, tag);
    }
    Message<String> msg = builder.build();
    log.info("鍙戦€佹秷鎭? topic={}, tag={}, sourceId={}, message={}", topic, tag, instanceId, message);
    SendResult result = rocketMQTemplate.syncSend(tp, msg, 8000);
    log.info(
        "鍚屾鍙戦€佹垚鍔? msgId={},status={}",
        result.getMsgId(),
        result == null ? "" : result.getSendStatus().name());
    return result;
  }

  @Override
  public void sendAsync(String topic, String message, String tag) {
    String tp = StrUtil.isBlank(topic) ? defaultTopic : topic;
    String instanceId = instanceIdProvider.getInstanceId();
    MessageBuilder<String> builder =
        MessageBuilder.withPayload(message).setHeader(IotConstant.CURRENT_INSTANCE_ID, instanceId);
    if (tag != null) {
      builder.setHeader(RocketMQHeaders.TAGS, tag);
    }
    Message<String> msg = builder.build();
    log.info("鍙戦€佹秷鎭? topic={}, tag={}, sourceId={}, message={}", topic, tag, instanceId, message);
    try {
      rocketMQTemplate.asyncSend(
          topic,
          msg,
          new SendCallback() {
            @Override
            public void onSuccess(SendResult sendResult) {
              log.info("sendAsync onSuccess= {}", sendResult);
            }

            @Override
            public void onException(Throwable e) {
              log.error(
                  "rocketmq send sendAsync ={}  message={}",
                  ExceptionUtil.getSimpleMessage(e),
                  JSONUtil.toJsonStr(message));
            }
          });
    } catch (Exception e) {
      log.error(
          "rocketmq send failure ={}  message={}",
          ExceptionUtil.getSimpleMessage(e),
          JSONUtil.toJsonStr(message));
    }
  }

  /**
   * 寮傛鍙戦€佹秷鎭?   *
   * <p>寮傛鏂瑰紡鍙戦€佹秷鎭埌鎸囧畾涓婚锛屼笉绛夊緟鍙戦€佺粨鏋?閫氳繃鍥炶皟鍑芥暟澶勭悊鍙戦€佹垚鍔熸垨澶辫触鐨勬儏鍐?   *
   * @param topic 娑堟伅涓婚锛屽鏋滀负绌哄垯浣跨敤榛樿涓婚
   * @param message 瑕佸彂閫佺殑娑堟伅瀵硅薄
   */
  @Override
  public void sendAsync(String topic, String message) {
    sendAsync(topic, message, null);
  }

  @Override
  public void sendFifo(String topic, String orderKey, String message, String tag) {
    String tp = StrUtil.isBlank(topic) ? defaultTopic : topic;
    try {
      String instanceId = instanceIdProvider.getInstanceId();
      MessageBuilder<String> builder =
          MessageBuilder.withPayload(message)
              .setHeader(IotConstant.CURRENT_INSTANCE_ID, instanceId);
      if (tag != null) {
        builder.setHeader(RocketMQHeaders.TAGS, tag);
      }
      Message<String> msg = builder.build();
      rocketMQTemplate.asyncSendOrderly(
          tp,
          msg,
          orderKey,
          new SendCallback() {
            @Override
            public void onSuccess(SendResult sendResult) {
              log.info("sendFifo onSuccess= {}", sendResult);
            }

            @Override
            public void onException(Throwable e) {
              log.error(
                  "rocketmq sendFifo sendAsync ={}  message={}",
                  ExceptionUtil.getSimpleMessage(e),
                  JSONUtil.toJsonStr(message));
            }
          });
    } catch (Exception e) {
      log.error(
          "rocketmq send sendAsync ={}  message={}",
          ExceptionUtil.getSimpleMessage(e),
          JSONUtil.toJsonStr(message));
    }
  }

  /**
   * 鍙戦€侀『搴忔秷鎭紙FIFO锛?   *
   * <p>鏍规嵁orderKey纭繚鐩稿悓key鐨勬秷鎭寜椤哄簭鍙戦€佸埌鍚屼竴涓槦鍒?閫傜敤浜庨渶瑕佷繚璇佹秷鎭『搴忕殑鍦烘櫙
   *
   * @param topic 娑堟伅涓婚锛屽鏋滀负绌哄垯浣跨敤榛樿涓婚
   * @param orderKey 椤哄簭閿紝鐩稿悓key鐨勬秷鎭細鎸夐『搴忓鐞?   * @param message 瑕佸彂閫佺殑娑堟伅瀵硅薄
   */
  @Override
  public void sendFifo(String topic, String orderKey, String message) {
    sendFifo(topic, orderKey, message, null);
  }

  /**
   * 瀹氭椂妫€娴婻ocketMQ杩炴帴鐘舵€?   *
   * <p>閫氳繃鍙戦€佸績璺虫秷鎭娴婻ocketMQ鏈嶅姟鐨勫彲鐢ㄦ€?闇€瑕佸湪RocketMQ鎺у埗鍙板垱寤篽eartTopic涓婚 浠呭湪鐢熶骇鐜鍚敤锛屼娇鐢ㄩ殢鏈哄垎閽熸暟閬垮厤鍚屾椂鎵ц
   */
  @Profile("prod")
  @Scheduled(
      cron = "0 #{T(java.util.concurrent.ThreadLocalRandom).current().nextInt(1, 11)} * * * ?")
  public void heartbeat() {
    String message = UUID.randomUUID().toString();
    try {
      rocketMQTemplate.asyncSend(
          heartTopic,
          message,
          new SendCallback() {
            @Override
            public void onSuccess(SendResult sendResult) {
              log.info("rocketmq heartbeat onSuccess= {}", sendResult);
              NetMonitor.freshConnectionStatus(nameServer, Boolean.TRUE);
            }

            @Override
            public void onException(Throwable throwable) {
              log.info("rocketmq heartbeat onException= {}", ExceptionUtil.getRootCause(throwable));
              NetMonitor.freshConnectionStatus(nameServer, Boolean.FALSE);
            }
          });
    } catch (Exception e) {
      log.error("rocketmq heartbeat send failure ={}", ExceptionUtil.getRootCause(e));
      NetMonitor.freshConnectionStatus(nameServer, Boolean.FALSE);
    }
    //    NetMonitor.freshConnectionStatus(IOT_ROCKETMQ_EXIST_CONSUMER,
    // checkIotConsumer(defaultTopic));
  }

  /**
   * 鏌ヨ涓婚鐨勬秷璐硅€呬俊鎭?   *
   * <p>鑾峰彇鎸囧畾涓婚鐨勬墍鏈夋秷璐硅€呯粍鍜屽鎴风杩炴帴淇℃伅 鐢ㄤ簬鐩戞帶娑堟伅娑堣垂鐘舵€佸拰杩炴帴鎯呭喌
   *
   * @param defaultTopic 瑕佹煡璇㈢殑涓婚
   * @return 娑堣垂鑰呯粍鍜屽鎴风ID鐨勬槧灏勫叧绯?   */
  @Override
  public HashMap<String, Set<String>> queryDefaultTopicExistConsumer(String defaultTopic) {
    HashMap<String, Set<String>> consumerMap = new HashMap<>();
    try {
      GroupList groupList = rocketMQAdmin.queryTopicConsumeByWho(defaultTopic);
      for (String groupName : groupList.getGroupList()) {
        ConsumerConnection consumerConnection =
            rocketMQAdmin.examineConsumerConnectionInfo(groupName);
        Set<String> set = new HashSet<>();
        for (Connection connection : consumerConnection.getConnectionSet()) {
          String clientId = connection.getClientId();
          set.add(clientId);
          log.info("groupName={},鍏朵粬淇℃伅={}", groupName, clientId);
        }

        consumerMap.put(groupName, set);
      }
      log.info("rocketmq ,涓婚={},娑堣垂缁勪俊鎭?{}", defaultTopic, consumerMap);
    } catch (Exception err) {
      log.info("op=getClientConnection_error" + err);
    }
    return consumerMap;
  }

  /**
   * 妫€鏌ユ秷璐圭粍鏄惁瀛樺湪
   *
   * <p>妫€鏌ユ寚瀹氫富棰樻槸鍚︽湁娲昏穬鐨勬秷璐硅€呯粍 濡傛灉娌℃湁娑堣垂鑰咃紝鍒欎笉鎺ㄩ€佹秷鎭互閬垮厤娑堟伅涓㈠け
   *
   * @param defaultTopic 瑕佹鏌ョ殑涓婚
   * @return true琛ㄧず鏈夋秷璐硅€咃紝false琛ㄧず娌℃湁娑堣垂鑰?   */
  private boolean checkIotConsumer(String defaultTopic) {
    HashMap<String, Set<String>> consumerMap = queryDefaultTopicExistConsumer(defaultTopic);
    return CollectionUtil.isNotEmpty(consumerMap);
  }

  /**
   * 鍒锋柊杩炴帴鐘舵€?   *
   * <p>鏇存柊鎸囧畾鏈嶅姟鍣ㄧ殑杩炴帴鐘舵€佸埌鐩戞帶鍣?   *
   * @param serverURI 鏈嶅姟鍣║RI
   * @param flag 杩炴帴鐘舵€佹爣蹇?   */
  private void freFreshConnectionStatus(String serverURI, Boolean flag) {
    NetMonitor.freshConnectionStatus(serverURI, flag);
  }

  /**
   * 鍙戦€佸欢杩熸秷鎭?   *
   * <p>鍙戦€佸欢杩熸寚瀹氱鏁扮殑娑堟伅 閫傜敤浜庨渶瑕佸欢杩熷鐞嗙殑涓氬姟鍦烘櫙
   *
   * @param topic 娑堟伅涓婚锛屽鏋滀负绌哄垯浣跨敤榛樿涓婚
   * @param message 瑕佸彂閫佺殑娑堟伅瀵硅薄
   * @param secondes 寤惰繜绉掓暟
   */
  @Override
  public void sendDelaySeconds(String topic, Object message, long secondes) {
    String tp = StrUtil.isBlank(topic) ? defaultTopic : topic;
    try {
      String instanceId = instanceIdProvider.getInstanceId();
      MessageBuilder<?> builder =
          MessageBuilder.withPayload(message)
              .setHeader(IotConstant.CURRENT_INSTANCE_ID, instanceId);
      Message<?> msg = builder.build();
      SendResult sendResult = rocketMQTemplate.syncSendDelayTimeSeconds(tp, msg, secondes);
      log.info("rocketmq 鍙戦€佺粨鏋?{}", sendResult);
    } catch (Exception e) {
      log.error(
          "rocketmq send failure ={}  message={}",
          ExceptionUtil.getSimpleMessage(e),
          JSONUtil.toJsonStr(message));
    }
  }
}

