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

package cn.universal.admin.system.service.impl;

import cn.universal.admin.system.service.IOAuthClientDetailsService;
import cn.universal.persistence.entity.OAuth2ClientDetails;
import cn.universal.persistence.mapper.OauthClientDetailsMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/** 鐢ㄦ埛 涓氬姟灞傚鐞?@Author ruoyi */
@Slf4j
@Service
public class OAuth2ClientDetailsServiceImpl implements IOAuthClientDetailsService {

  @Resource private OauthClientDetailsMapper oauthClientDetailsMapper;

  @Override
  public int insert(OAuth2ClientDetails OAuth2ClientDetails) {
    return oauthClientDetailsMapper.insert(OAuth2ClientDetails);
  }

  @Override
  public int updateSecret(OAuth2ClientDetails OAuth2ClientDetails) {
    return oauthClientDetailsMapper.updateByPrimaryKeySelective(OAuth2ClientDetails);
  }

  @Override
  public int deleteByClientIds(String[] ids) {
    //    String a=String.join(",",ids);
    return oauthClientDetailsMapper.deleteByClientIds(ids);
  }
}

