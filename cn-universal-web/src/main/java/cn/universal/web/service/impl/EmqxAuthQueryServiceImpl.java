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
package cn.universal.web.service.impl;

import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.IoTUserApplication;
import cn.universal.persistence.mapper.IoTProductMapper;
import cn.universal.persistence.mapper.IoTUserApplicationMapper;
import cn.universal.persistence.mapper.IoTUserMapper;
import cn.universal.web.service.EmqxAuthQueryService;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

/**
 * EMQX 璁よ瘉鏌ヨ鏈嶅姟瀹炵幇绫? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j
@Service
public class EmqxAuthQueryServiceImpl implements EmqxAuthQueryService {

  @Autowired private IoTProductMapper ioTProductMapper;

  @Autowired private IoTUserApplicationMapper ioTUserApplicationMapper;

  @Autowired private IoTUserMapper ioTUserMapper;

  @Override
  public IoTProduct queryProductByKey(String productKey) {
    try {
      Example example = new Example(IoTProduct.class);
      example
          .createCriteria()
          .andEqualTo("productKey", productKey)
          .andEqualTo("state", 0) // 浜у搧鐘舵€佹甯?          .andEqualTo("isDeleted", 0); // 鏈垹闄?
      return ioTProductMapper.selectOneByExample(example);
    } catch (Exception e) {
      log.error("鏌ヨ浜у搧淇℃伅澶辫触: productKey={}, error={}", productKey, e.getMessage(), e);
      return null;
    }
  }

  @Override
  public IoTUserApplication queryApplicationById(String appId) {
    try {
      Example example = new Example(IoTUserApplication.class);
      example
          .createCriteria()
          .andEqualTo("appId", appId)
          .andEqualTo("appStatus", 0) // 搴旂敤鐘舵€佹甯?          .andEqualTo("deleted", 0); // 鏈垹闄?
      return ioTUserApplicationMapper.selectOneByExample(example);
    } catch (Exception e) {
      log.error("鏌ヨ搴旂敤淇℃伅澶辫触: appId={}, error={}", appId, e.getMessage(), e);
      return null;
    }
  }

  @Override
  public IoTUser queryUserByUsername(String username) {
    try {
      Example example = new Example(IoTUser.class);
      example
          .createCriteria()
          .andEqualTo("username", username)
          .andEqualTo("status", "0") // 鐢ㄦ埛鐘舵€佹甯?          .andEqualTo("deleted", 0); // 鏈垹闄?
      return ioTUserMapper.selectOneByExample(example);
    } catch (Exception e) {
      log.error("鏌ヨ鐢ㄦ埛淇℃伅澶辫触: username={}, error={}", username, e.getMessage(), e);
      return null;
    }
  }

  @Override
  public List<IoTUserApplication> queryApplicationsByUnionId(String unionId) {
    try {
      Example example = new Example(IoTUserApplication.class);
      example
          .createCriteria()
          .andEqualTo("unionId", unionId)
          .andEqualTo("appStatus", 0) // 搴旂敤鐘舵€佹甯?          .andEqualTo("deleted", 0) // 鏈垹闄?          .andEqualTo("mqttEnable", 1); // MQTT鍚敤

      return ioTUserApplicationMapper.selectByExample(example);
    } catch (Exception e) {
      log.error("鏌ヨ鐢ㄦ埛鍏宠仈搴旂敤澶辫触: unionId={}, error={}", unionId, e.getMessage(), e);
      return null;
    }
  }
}

