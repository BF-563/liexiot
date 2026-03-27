package liexiot.web.ide.debug.plugins.core.handler;

import liexiot.web.ide.debug.plugins.core.annotation.Message;
import liexiot.web.ide.debug.plugins.core.config.Constants;
import liexiot.web.ide.debug.plugins.core.config.MessageType;
import liexiot.web.ide.debug.plugins.core.config.WebSocketSessionManager;
import liexiot.web.ide.debug.plugins.core.context.MagicConsoleSession;

public class MagicCoordinationHandler {

  @Message(MessageType.SET_FILE_ID)
  public void setFileId(MagicConsoleSession session, String fileId) {
    session.setAttribute(Constants.WEBSOCKET_ATTRIBUTE_FILE_ID, fileId);
    WebSocketSessionManager.sendToOther(
        session.getClientId(),
        MessageType.INTO_FILE_ID,
        session.getAttribute(Constants.WEBSOCKET_ATTRIBUTE_CLIENT_ID),
        fileId);
  }
}

