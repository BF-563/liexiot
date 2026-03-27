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
import org.apache.rocketmq.client.exception.MQClientException;
import org.apache.rocketmq.tools.admin.DefaultMQAdminExt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Role;

@Configuration
@Slf4j
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
public class RocketMQAdminToolConfig {

  @Value("${rocketmq.name-server}")
  private String nameServer; // RocketMQ鐨凬ameserver鍦板潃

  //
  //  @Value("{rocketmq.producer.group:iot_group}")
  //  private String defaultMQProduct;
  //
  //  @Bean
  //  public RocketMQTemplate rocketMQTemplate() {
  //    RocketMQTemplate template = new RocketMQTemplate();
  //    DefaultMQProducer producer = new DefaultMQProducer(defaultMQProduct);
  //    producer.setNamesrvAddr(nameServer);
  //    template.setProducer(producer);
  //    return template;
  //  }

  @Bean
  @Lazy
  public DefaultMQAdminExt rocketMQAdmin() throws MQClientException {
    DefaultMQAdminExt admin = new DefaultMQAdminExt();
    admin.setNamesrvAddr(nameServer);
    admin.start();
    return admin;
  }
}

