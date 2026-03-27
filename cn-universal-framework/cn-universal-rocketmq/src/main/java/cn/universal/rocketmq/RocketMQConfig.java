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

import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.acl.common.AclClientRPCHook;
import org.apache.rocketmq.acl.common.SessionCredentials;
import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.apache.rocketmq.remoting.RPCHook;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Role;

@Slf4j
@Configuration
public class RocketMQConfig {

  @Value("${rocketmq.name-server}")
  private String nameServer;

  @Value("${rocketmq.producer.group}")
  private String producerGroup;

  @Value("${rocketmq.producer.access-key}") // 鏂板锛氫粠閰嶇疆璇诲彇 AccessKey
  private String accessKey;

  @Value("${rocketmq.producer.secret-key}") // 鏂板锛氫粠閰嶇疆璇诲彇 SecretKey
  private String secretKey;

  @Value("${rocketmq.producer.send-message-timeout:10000}")
  private int sendMessageTimeout;

  @Bean
  @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
  public RocketMQTemplate rocketMQTemplate() {
    RocketMQTemplate template = new RocketMQTemplate();

    // 鍏抽敭姝ラ锛氬垱寤?RPCHook 娉ㄥ叆瀵嗛挜
    RPCHook rpcHook =
        new AclClientRPCHook(
            new SessionCredentials(accessKey, secretKey) // 浣跨敤瀵嗛挜鍒濆鍖?            );

    // 浣跨敤甯?RPCHook 鐨勬瀯閫犲嚱鏁?    DefaultMQProducer producer = new DefaultMQProducer(producerGroup, rpcHook); // 淇敼姝よ
    producer.setNamesrvAddr(nameServer);
    producer.setSendMsgTimeout(sendMessageTimeout);

    // 浼樺寲杩炴帴閰嶇疆锛堜繚鎸佸師鏈夐厤缃級
    producer.setRetryTimesWhenSendAsyncFailed(2);
    producer.setRetryTimesWhenSendFailed(3);
    producer.setCompressMsgBodyOverHowmuch(4096);
    producer.setMaxMessageSize(4194304); // 4MB
    producer.setClientCallbackExecutorThreads(4);
    producer.setHeartbeatBrokerInterval(30000);
    producer.setPersistConsumerOffsetInterval(5000);

    template.setProducer(producer);
    log.info(
        "RocketMQ producer configured: nameServer={}, group={}, timeout={}ms",
        nameServer,
        producerGroup,
        sendMessageTimeout);
    return template;
  }
}

