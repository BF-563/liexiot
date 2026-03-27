package liexiot.web.ide.debug.plugins.core.handler;

import cn.universal.core.engine.MagicScriptDebugContext;
import liexiot.web.ide.debug.plugins.core.annotation.Message;
import liexiot.web.ide.debug.plugins.core.config.MessageType;
import liexiot.web.ide.debug.plugins.core.config.WebSocketSessionManager;
import liexiot.web.ide.debug.plugins.core.context.MagicConsoleSession;
import java.util.Collections;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.apache.commons.lang3.StringUtils;

/**
 * WebSocket Debug 澶勭悊鍣? *
 * @author mxd
 */
public class MagicDebugHandler {

  /** 璁剧疆鏂偣 褰撴湰鏈烘病鏈夎Session鏃讹紝閫氱煡鍏朵粬鏈哄櫒澶勭悊 */
  @Message(MessageType.SET_BREAKPOINT)
  public boolean setBreakPoint(MagicConsoleSession session, String scriptId, String breakpoints) {
    MagicScriptDebugContext context =
        WebSocketSessionManager.findMagicScriptContext(session.getClientId() + scriptId);
    if (context != null) {
      context.setBreakpoints(
          Stream.of(breakpoints.split(",")).map(Integer::valueOf).collect(Collectors.toList()));
      return true;
    }
    return false;
  }

  /** 鎭㈠鏂偣 褰撴湰鏈烘病鏈夎Session鏃讹紝閫氱煡鍏朵粬鏈哄櫒澶勭悊 */
  @Message(MessageType.RESUME_BREAKPOINT)
  public boolean resumeBreakpoint(
      MagicConsoleSession session, String scriptId, String stepInto, String breakpoints) {
    MagicScriptDebugContext context =
        WebSocketSessionManager.findMagicScriptContext(session.getClientId() + scriptId);
    if (context != null) {
      context.setStepInto("1".equals(stepInto));
      if (StringUtils.isNotBlank(breakpoints)) {
        context.setBreakpoints(
            Stream.of(breakpoints.split("\\|")).map(Integer::valueOf).collect(Collectors.toList()));
      } else {
        context.setBreakpoints(Collections.emptyList());
      }
      try {
        context.singal();
      } catch (InterruptedException ignored) {
      }
      return true;
    }
    return false;
  }
}

