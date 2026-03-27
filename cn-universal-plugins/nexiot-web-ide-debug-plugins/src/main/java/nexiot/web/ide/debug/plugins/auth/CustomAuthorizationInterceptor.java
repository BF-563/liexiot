package liexiot.web.ide.debug.plugins.auth;

import cn.hutool.core.util.StrUtil;
import liexiot.web.ide.debug.plugins.core.context.MagicUser;
import liexiot.web.ide.debug.plugins.core.exception.MagicLoginException;
import liexiot.web.ide.debug.plugins.core.interceptor.Authorization;
import liexiot.web.ide.debug.plugins.core.interceptor.AuthorizationInterceptor;
import liexiot.web.ide.debug.plugins.core.model.Group;
import liexiot.web.ide.debug.plugins.core.model.MagicEntity;
import liexiot.web.ide.debug.plugins.core.servlet.MagicHttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/** 鑷畾涔夌敤鎴峰悕瀵嗙爜鐧诲綍 */
@Component // 娉ㄥ叆鍒癝pring瀹瑰櫒涓?@Slf4j
public class CustomAuthorizationInterceptor implements AuthorizationInterceptor {

  private Map<String, Object> user = new HashMap<>();
  @Autowired private UserDetailsService userDetailsService;

  /** 閰嶇疆鏄惁闇€瑕佺櫥褰?*/
  @Override
  public boolean requireLogin() {
    return true;
  }

  /** 鏍规嵁Token鑾峰彇User */
  @Override
  public MagicUser getUserByToken(String token) throws MagicLoginException {
    String username = SymmetricEncryptionUtil.desDecryptWithBuiltinKey(token);
    if (user.containsKey(username)) {
      return new MagicUser(
          username, username, SymmetricEncryptionUtil.desEncryptWithBuiltinKey(username));
    }
    throw new MagicLoginException("token鏃犳晥");
  }

  @Override
  public MagicUser login(String username, String password) throws MagicLoginException {
    // 鏍规嵁瀹為檯鎯呭喌杩涜淇敼锛屽鏌ヨ鏁版嵁搴撱€傘€?    if (StrUtil.isBlank(username) || StrUtil.isBlank(password)) {
      throw new MagicLoginException("鐢ㄦ埛鍚嶆垨瀵嗙爜涓嶈兘涓虹┖");
    }
    UserDetails userDetails = userDetailsService.loadUserByUsername(username);
    // 娉ㄩ噴瀵嗙爜楠岃瘉锛屼笓娉ㄨВ鍐崇被鍨嬭浆鎹㈤棶棰?    BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    if (!passwordEncoder.matches(password, userDetails.getPassword())) {
      throw new MagicLoginException("鐢ㄦ埛鍚嶆垨瀵嗙爜閿欒");
    }
    user.put(username, SymmetricEncryptionUtil.desEncryptWithBuiltinKey(username));
    return new MagicUser(
        username, username, SymmetricEncryptionUtil.desEncryptWithBuiltinKey(username));
  }

  @Override
  public boolean allowVisit(
      MagicUser magicUser,
      MagicHttpServletRequest request,
      Authorization authorization,
      MagicEntity entity) {
    if (entity.getCreateBy() == null) {
      return true;
    }
    if (magicUser.getUsername().equalsIgnoreCase(entity.getCreateBy())) {
      return true;
    }
    log.info("magicUser:{}, request:{}, entity:{}", magicUser, request, entity);
    return true;
  }

  @Override
  public boolean allowVisit(
      MagicUser magicUser,
      MagicHttpServletRequest request,
      Authorization authorization,
      Group group) {
    log.info("magicUser:{}, request:{}, group:{}", magicUser, request, group);
    if (group.getCreateBy() == null) {
      return true;
    }
    if (magicUser.getUsername().equalsIgnoreCase(group.getCreateBy())) {
      return true;
    }
    return false;
  }
}

