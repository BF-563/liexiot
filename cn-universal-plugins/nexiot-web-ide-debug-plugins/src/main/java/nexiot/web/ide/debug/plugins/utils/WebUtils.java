package liexiot.web.ide.debug.plugins.utils;

import liexiot.web.ide.debug.plugins.core.config.Constants;
import liexiot.web.ide.debug.plugins.core.context.MagicUser;
import liexiot.web.ide.debug.plugins.core.servlet.MagicHttpServletRequest;
import liexiot.web.ide.debug.plugins.core.servlet.MagicRequestContextHolder;
import java.security.Principal;
import java.util.Optional;

/**
 * Web鐩稿叧宸ュ叿绫? *
 * @author mxd
 */
public class WebUtils {

  public static MagicRequestContextHolder magicRequestContextHolder;

  public static String currentUserName() {
    Optional<MagicHttpServletRequest> request =
        Optional.ofNullable(magicRequestContextHolder.getRequest());
    return request
        .map(r -> (MagicUser) r.getAttribute(Constants.ATTRIBUTE_MAGIC_USER))
        .map(MagicUser::getUsername)
        .orElseGet(
            () ->
                request
                    .map(MagicHttpServletRequest::getUserPrincipal)
                    .map(Principal::getName)
                    .orElse(null));
  }
}

