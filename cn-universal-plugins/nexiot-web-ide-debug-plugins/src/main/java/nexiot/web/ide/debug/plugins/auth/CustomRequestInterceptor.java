package liexiot.web.ide.debug.plugins.auth;

import cn.universal.core.engine.MagicScriptContext;
import liexiot.web.ide.debug.plugins.core.config.Constants;
import liexiot.web.ide.debug.plugins.core.interceptor.RequestInterceptor;
import liexiot.web.ide.debug.plugins.core.model.ApiInfo;
import liexiot.web.ide.debug.plugins.core.model.JsonBean;
import liexiot.web.ide.debug.plugins.core.servlet.MagicHttpServletRequest;
import liexiot.web.ide.debug.plugins.core.servlet.MagicHttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/** 鑷畾涔夋湭鎺堟潈璁块棶 */
@Component
@Slf4j
public class CustomRequestInterceptor implements RequestInterceptor {

  @Override
  public Object preHandle(
      ApiInfo info,
      MagicScriptContext context,
      MagicHttpServletRequest request,
      MagicHttpServletResponse response)
      throws Exception {
    String token = request.getHeader(Constants.MAGIC_TOKEN_HEADER);

    if (token == null || token.isEmpty()) {
      return new JsonBean<>(403, "鏈巿鏉冭闂?);
    }
    String username = SymmetricEncryptionUtil.desDecryptWithBuiltinKey(token);
    if (username == null || username.isEmpty()) {
      return new JsonBean<>(403, "鐢ㄦ埛鏃犳潈闄?);
    }
    if (!username.equals(info.getCreateBy())) {
      return new JsonBean<>(403, "浣犳病鏈夎皟鐢ㄦ潈闄?);
    }
    log.info("info={},context={}", info, context);
    return null;
  }
}

