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

package cn.universal.security.provider;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.Constants;
import cn.universal.common.constant.IoTConstant;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.security.service.AdminLogService;
import cn.universal.security.service.IoTUserService;
import cn.universal.security.token.SmsAuthenticationToken;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class SmsAuthenticationProvider implements AuthenticationProvider {
  @Autowired private AdminLogService adminLogService;
  @Autowired private IoTUserService ioTUserService;
  @Autowired private StringRedisTemplate stringRedisTemplate;
  @Autowired private UserDetailsService userDetailsService;

  private static final Integer maxRetryCount = 5;
  private static final Integer maxIpRetryCount = 15;

  @Override
  public Authentication authenticate(Authentication authentication) throws AuthenticationException {
    SmsAuthenticationToken token = (SmsAuthenticationToken) authentication;
    String phone = token.getPhone();
    String smsCode = token.getCode();

    // 鑾峰彇IP鍦板潃 - 閬垮厤浣跨敤 ServletUtils.getRequest()
    String ip = "unknown";
    Object details = authentication.getDetails();
    if (details instanceof WebAuthenticationDetails) {
      ip = ((WebAuthenticationDetails) details).getRemoteAddress();
    }

    // 鏍￠獙鐭俊楠岃瘉鐮?    if (!StringUtils.hasText(smsCode)) {
      throw new OAuth2AuthenticationException(new OAuth2Error("invalid_grant", "鐭俊楠岃瘉鐮佷笉鑳戒负绌?, null));
    }
    String code = stringRedisTemplate.opsForValue().get("sms_codes:" + phone);
    if (!StringUtils.hasText(code)) {
      throw new OAuth2AuthenticationException(new OAuth2Error("invalid_grant", "鐭俊楠岃瘉鐮佸凡杩囨湡", null));
    }
    if (!code.equalsIgnoreCase(smsCode)) {
      throw new OAuth2AuthenticationException(new OAuth2Error("invalid_grant", "鐭俊楠岃瘉鐮佽緭鍏ラ敊璇?, null));
    }

    // 鐧诲綍閲嶈瘯娆℃暟/IP 闄愬埗
    String retryKey = "loginCheck:retryCount:" + phone;
    String ipKey = "loginCheck:retryIpCount:" + ip;
    Integer retryCount =
        stringRedisTemplate.opsForValue().get(retryKey) != null
            ? Integer.parseInt(stringRedisTemplate.opsForValue().get(retryKey))
            : 0;
    Integer ipCount =
        stringRedisTemplate.opsForValue().get(ipKey) != null
            ? Integer.parseInt(stringRedisTemplate.opsForValue().get(ipKey))
            : 0;

    if (ipCount > maxIpRetryCount) {
      throw new OAuth2AuthenticationException(
          new OAuth2Error("invalid_grant", "ip宸查攣瀹氾紝璇蜂竴灏忔椂鍚庡啀璇?, null));
    }
    if (retryCount > maxRetryCount) {
      throw new OAuth2AuthenticationException(
          new OAuth2Error("invalid_grant", "璐﹀彿宸查攣瀹氾紝璇?5鍒嗛挓鍚庡啀璇?, null));
    }

    // 鏍规嵁鎵嬫満鍙锋煡鎵剧敤鎴?    IoTUser user = ioTUserService.selectUserByMobile(phone);
    if (ObjectUtil.isEmpty(user)) {
      stringRedisTemplate
          .opsForValue()
          .set(ipKey, String.valueOf(ipCount + 1), 60, TimeUnit.MINUTES);
      throw new OAuth2AuthenticationException(new OAuth2Error("invalid_grant", "鎵嬫満鍙锋湭娉ㄥ唽", null));
    }
    if (IoTConstant.UN_NORMAL.toString().equals(user.getStatus())) {
      throw new OAuth2AuthenticationException(
          new OAuth2Error("invalid_grant", "鐢ㄦ埛宸插喕缁?璇疯仈绯荤鐞嗗憳瑙ｅ喕", null));
    }

    // 鐙崰寮忕櫥褰曞垽鏂?    boolean isExclusive =
        "true".equals(JSONUtil.parseObj(user.getCfg()).getStr(IoTConstant.EXCLUSIVE_FIRST_LOGIN));
    if (isExclusive) {
      String loginedIp =
          stringRedisTemplate
              .opsForValue()
              .get(IoTConstant.EXCLUSIVE_LOGIN + ":" + user.getUsername());
      if (StrUtil.isNotBlank(loginedIp)) {
        throw new OAuth2AuthenticationException(
            new OAuth2Error("invalid_grant", "璐﹀彿宸茬櫥褰曪紝璇峰厛閫€鍑哄凡鐧诲綍鐨勮处鍙?鐧诲綍ip锛? + loginedIp, null));
      }
    }

    UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());

    // 鐧诲綍鎴愬姛
    adminLogService.recordLogininfor(
        user.getUsername(), Constants.LOGIN_SUCCESS, "鐭俊楠岃瘉鐮佺櫥褰曟垚鍔?, null);
    stringRedisTemplate.delete(retryKey);
    stringRedisTemplate.delete(ipKey);

    if (isExclusive) {
      stringRedisTemplate
          .opsForValue()
          .set(IoTConstant.EXCLUSIVE_LOGIN + ":" + user.getUsername(), ip, 1800, TimeUnit.SECONDS);
    }

    UsernamePasswordAuthenticationToken result =
        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
    result.setDetails(token.getDetails());
    return result;
  }

  @Override
  public boolean supports(Class<?> authentication) {
    return SmsAuthenticationToken.class.isAssignableFrom(authentication);
  }
}

