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

package cn.universal.security;

import cn.universal.common.constant.Constants;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.utils.ServletUtils;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.mapper.IoTUserMapper;
import cn.universal.security.service.AdminLogService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@Slf4j
@Component(value = "kiteUserDetailsService")
public class KiteUserDetailsService implements UserDetailsService {

  @Resource private IoTUserMapper iotUserMapper;

  @Resource private AdminLogService adminLogService;

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    log.info("usernameis:" + username);

    // 棣栧厛灏濊瘯閫氳繃 username 鏌ユ壘鐢ㄦ埛
    IoTUser iotUser =
        IoTUser.builder().username(username).status(IoTConstant.NORMAL.toString()).build();
    try {
      iotUser = iotUserMapper.selectOne(iotUser);

      // 濡傛灉閫氳繃 username 娌℃壘鍒帮紝灏濊瘯閫氳繃 unionId 鏌ユ壘
      if (iotUser == null) {
        iotUser = IoTUser.builder().unionId(username).status(IoTConstant.NORMAL.toString()).build();
        iotUser = iotUserMapper.selectOne(iotUser);
      }

      if (iotUser == null) {
        HttpServletRequest request = ServletUtils.getRequest();
        adminLogService.recordLogininfor(username, Constants.LOGIN_FAIL, "鐢ㄦ埛鍚嶆垨瀵嗙爜閿欒", request);
        throw new UsernameNotFoundException("the user is not found");
      } else if (IoTConstant.UN_NORMAL.toString().equals(iotUser.getStatus())) {
        HttpServletRequest request = ServletUtils.getRequest();
        adminLogService.recordLogininfor(
            iotUser.getUsername(), Constants.LOGIN_FAIL, "鐢ㄦ埛宸插喕缁?璇疯仈绯荤鐞嗗憳瑙ｅ喕", request);
        throw new UsernameNotFoundException("the user is  disabled");
      }
      //      asyncService.recordLogininfor(iotUser.getUsername(), Constants.LOGIN_SUCCESS, "鐧诲綍鎴愬姛");
      // 杩斿洖鑷畾涔夌殑 KiteUserDetails
      List<SimpleGrantedAuthority> Authorities = new ArrayList<>();
      Authorities.add(new SimpleGrantedAuthority("WEB"));

      // 澶勭悊瀵嗙爜缂栫爜鏍煎紡锛岄伩鍏?BCrypt 璀﹀憡
      String password = iotUser.getPassword();
      // 濡傛灉瀵嗙爜涓嶆槸浠?BCrypt 鏍煎紡寮€澶达紝娣诲姞 {noop} 鍓嶇紑
      if (password != null
          && !password.startsWith("$2a$")
          && !password.startsWith("$2b$")
          && !password.startsWith("$2y$")
          && !password.startsWith("{")) {
        password = "{noop}" + password;
      }

      // 浣跨敤 unionId 浣滀负 User 鐨?username锛岃繖鏍峰湪 JWT 鐨?sub 瀛楁涓氨鏄?unionId
      User user = new User(iotUser.getUnionId(), password, Authorities);
      // 鏇存柊鐧诲綍鏃堕棿
      iotUserMapper.updateLoginDate(iotUser.getId());
      return user;
    } catch (Exception e) {
      log.error("鍔犺浇鐢ㄦ埛璇︽儏澶辫触: " + username, e);
      throw new UsernameNotFoundException("the user is not found");
    }
  }
}

