package liexiot.web.ide.debug.plugins.core.config;

import cn.universal.core.engine.MagicScriptDebugContext;
import liexiot.web.ide.debug.plugins.core.context.MagicConsoleSession;
import liexiot.web.ide.debug.plugins.core.event.EventAction;
import liexiot.web.ide.debug.plugins.core.model.MagicNotify;
import liexiot.web.ide.debug.plugins.core.model.Pair;
import liexiot.web.ide.debug.plugins.core.service.MagicNotifyService;
import liexiot.web.ide.debug.plugins.utils.JsonUtils;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.socket.TextMessage;

public class WebSocketSessionManager {

  private static final Logger logger = LoggerFactory.getLogger(WebSocketSessionManager.class);

  private static final Map<String, MagicConsoleSession> SESSIONS = new ConcurrentHashMap<>();

  private static MagicNotifyService magicNotifyService;

  private static final Map<String, MagicScriptDebugContext> CONTEXTS = new ConcurrentHashMap<>();

  private static String instanceId;

  private static final int CHECK_INTERVAL = 20;

  private static final int KEEPALIVE_TIMEOUT = 60 * 1000;

  private static final List<Pair<String, String>> MESSAGE_CACHE = new ArrayList<>(200);

  // 涓烘瘡涓細璇濆垱寤虹嫭绔嬬殑閿侊紝閬垮厤浣跨敤鍙兘涓簄ull鐨刢lientId浣滀负閿佸璞?  private static final Map<String, ReentrantLock> SESSION_LOCKS = new ConcurrentHashMap<>();

  // 瀹氭椂浠诲姟绾跨▼姹狅紝鐢ㄤ簬鍚庡彴浠诲姟鎵ц
  private static final ScheduledThreadPoolExecutor logScheduler =
      new ScheduledThreadPoolExecutor(1, r -> new Thread(r, "magic-api-send-log-task"));
  private static final ScheduledThreadPoolExecutor cleanScheduler =
      new ScheduledThreadPoolExecutor(1, r -> new Thread(r, "magic-api-websocket-clean-task"));

  public static void add(MagicConsoleSession session) {
    String clientId = session.getClientId();
    if (clientId != null) {
      SESSIONS.put(clientId, session);
      // 涓烘瘡涓細璇濆垱寤虹嫭绔嬬殑閿?      SESSION_LOCKS.computeIfAbsent(clientId, k -> new ReentrantLock());
    }
  }

  public static MagicConsoleSession getConsoleSession(String clientId) {
    return SESSIONS.get(clientId);
  }

  static {
    // 1绉?娆″彂閫佹棩蹇?    logScheduler.scheduleAtFixedRate(WebSocketSessionManager::flushLog, 1, 1, TimeUnit.SECONDS);
    // 姣?0绉掓娴嬩竴娆′細璇濈姸鎬?    cleanScheduler.scheduleAtFixedRate(
        WebSocketSessionManager::checkSession, CHECK_INTERVAL, CHECK_INTERVAL, TimeUnit.SECONDS);
  }

  public static Collection<MagicConsoleSession> getSessions() {
    return SESSIONS.values();
  }

  public static void remove(MagicConsoleSession session) {
    if (session.getClientId() != null) {
      remove(session.getClientId());
    }
  }

  public static void remove(String sessionId) {
    SESSIONS.remove(sessionId);
    // 娓呯悊瀵瑰簲鐨勯攣
    SESSION_LOCKS.remove(sessionId);
  }

  public static void sendToAll(MessageType messageType, Object... values) {
    String content = buildMessage(messageType, values);
    sendToAll(content);
  }

  private static void sendToAll(String content) {
    getSessions().stream()
        .filter(MagicConsoleSession::writeable)
        .forEach(session -> sendBySession(session, content));
    sendToMachineByClientId(null, content);
  }

  public static void sendLogs(String sessionId, String message) {
    synchronized (MESSAGE_CACHE) {
      MESSAGE_CACHE.add(Pair.of(sessionId, message));
      if (MESSAGE_CACHE.size() >= 100) {
        flushLog();
      }
    }
  }

  public static void flushLog() {
    try {
      Map<String, List<String>> messages;
      synchronized (MESSAGE_CACHE) {
        messages =
            MESSAGE_CACHE.stream()
                .collect(
                    Collectors.groupingBy(
                        Pair::getFirst, Collectors.mapping(Pair::getSecond, Collectors.toList())));
        MESSAGE_CACHE.clear();
      }
      messages.forEach(
          (clientId, logs) ->
              sendByClientId(clientId, logs.size() > 1 ? MessageType.LOGS : MessageType.LOG, logs));
    } catch (Exception e) {
      logger.warn("鍙戦€佹棩蹇楀け璐?, e);
    }
  }

  public static void sendByClientId(String clientId, MessageType messageType, Object... values) {
    MagicConsoleSession session = findSession(clientId);
    String content = buildMessage(messageType, values);
    if (session != null && session.writeable()) {
      sendBySession(session, content);
    } else {
      sendToMachineByClientId(clientId, content);
    }
  }

  public static void sendToOther(
      String excludeClientId, MessageType messageType, Object... values) {
    String content = buildMessage(messageType, values);
    getSessions().stream()
        .filter(MagicConsoleSession::writeable)
        .filter(it -> !it.getClientId().equals(excludeClientId))
        .forEach(session -> sendBySession(session, content));
    sendToMachineByClientId(null, content);
  }

  public static void sendToMachineByClientId(String clientId, String content) {
    if (magicNotifyService != null) {
      // 閫氱煡鍏朵粬鏈哄櫒鍘诲彂閫佹秷鎭?      magicNotifyService.sendNotify(
          new MagicNotify(instanceId, EventAction.WS_S_C, clientId, content));
    }
  }

  public static void sendToMachine(MessageType messageType, Object... args) {
    if (magicNotifyService != null) {
      // 閫氱煡鍏朵粬鏈哄櫒鍘诲彂閫佹秷鎭?      magicNotifyService.sendNotify(
          new MagicNotify(instanceId, EventAction.WS_S_S, null, buildMessage(messageType, args)));
    }
  }

  public static String buildMessage(MessageType messageType, Object... values) {
    StringBuilder builder = new StringBuilder(messageType.name().toLowerCase());
    if (values != null) {
      for (int i = 0, len = values.length; i < len; i++) {
        builder.append(",");
        Object value = values[i];
        if (i + 1 < len || value instanceof CharSequence || value instanceof Number) {
          builder.append(value);
        } else {
          builder.append(JsonUtils.toJsonString(value));
        }
      }
    }
    return builder.toString();
  }

  public static void sendByClientId(String clientId, String content) {
    if (clientId == null) {
      getSessions().stream()
          .filter(MagicConsoleSession::writeable)
          .forEach(session -> sendBySession(session, content));
    } else {
      MagicConsoleSession session = findSession(clientId);
      if (session != null) {
        sendBySession(session, content);
      }
    }
  }

  public static void sendBySession(MagicConsoleSession session, String content) {
    if (session == null || content == null) {
      return;
    }

    // 妫€鏌ヤ細璇濇槸鍚﹀彲鍐?    if (!session.writeable()) {
      return;
    }

    String clientId = session.getClientId();
    if (clientId == null) {
      // 濡傛灉clientId涓簄ull锛屼娇鐢╯ession瀵硅薄鏈韩浣滀负閿?      synchronized (session) {
        try {
          session.getWebSocketSession().sendMessage(new TextMessage(content));
        } catch (Exception e) {
          logger.debug("鍙戦€乄ebSocket娑堟伅澶辫触 (鏃燾lientId): {}", e.getMessage());
        }
      }
      return;
    }

    // 浣跨敤鐙珛鐨勯攣瀵硅薄锛岄伩鍏嶉樆濉炴椂闂磋繃闀?    ReentrantLock lock = SESSION_LOCKS.computeIfAbsent(clientId, k -> new ReentrantLock());
    if (lock.tryLock()) {
      try {
        // 鍙岄噸妫€鏌ワ紝纭繚浼氳瘽浠嶇劧鍙敤
        if (session.writeable()) {
          session.getWebSocketSession().sendMessage(new TextMessage(content));
        }
      } catch (Exception e) {
        logger.debug("鍙戦€乄ebSocket娑堟伅澶辫触: {}", e.getMessage());
      } finally {
        lock.unlock();
      }
    } else {
      // 濡傛灉鏃犳硶鑾峰彇閿侊紝璁板綍浣嗕笉闃诲锛堥伩鍏嶆閿侊級
      logger.debug("鏃犳硶鑾峰彇浼氳瘽閿侊紝璺宠繃鍙戦€佹秷鎭? {}", clientId);
    }
  }

  public static MagicConsoleSession findSession(String clientId) {
    return getSessions().stream()
        .filter(it -> Objects.equals(clientId, it.getClientId()))
        .findFirst()
        .orElse(null);
  }

  public static void setMagicNotifyService(MagicNotifyService magicNotifyService) {
    WebSocketSessionManager.magicNotifyService = magicNotifyService;
  }

  public static void setInstanceId(String instanceId) {
    WebSocketSessionManager.instanceId = instanceId;
  }

  public static void addMagicScriptContext(
      String sessionAndScriptId, MagicScriptDebugContext context) {
    CONTEXTS.put(sessionAndScriptId, context);
  }

  public static MagicScriptDebugContext findMagicScriptContext(String sessionAndScriptId) {
    return CONTEXTS.get(sessionAndScriptId);
  }

  public static void removeMagicScriptContext(String sessionAndScriptId) {
    CONTEXTS.remove(sessionAndScriptId);
  }

  private static void checkSession() {
    try {
      long currentTime = System.currentTimeMillis();
      long activateTime = currentTime - KEEPALIVE_TIMEOUT;

      // 鏀堕泦闇€瑕佸叧闂殑浼氳瘽锛岄伩鍏嶅湪閬嶅巻鏃朵慨鏀归泦鍚?      List<Map.Entry<String, MagicConsoleSession>> toClose = new ArrayList<>();

      // 閬嶅巻鎵€鏈変細璇濓紝妫€鏌ヨ秴鏃跺苟鍙戦€丳ING
      for (Map.Entry<String, MagicConsoleSession> entry : SESSIONS.entrySet()) {
        MagicConsoleSession session = entry.getValue();
        if (session == null) {
          continue;
        }

        // 妫€鏌ユ槸鍚﹁秴鏃?        if (session.getActivateTime() < activateTime) {
          toClose.add(entry);
          continue;
        }

        // 鍙戦€丳ING娑堟伅锛堥潪闃诲鏂瑰紡锛岄伩鍏嶉樆濉炲畾鏃朵换鍔＄嚎绋嬶級
        try {
          String pingMessage = buildMessage(MessageType.PING);
          sendBySession(session, pingMessage);
        } catch (Exception e) {
          logger.debug("鍙戦€丳ING娑堟伅澶辫触锛屼細璇濆彲鑳藉凡鏂紑: {}", entry.getKey(), e);
          // 濡傛灉鍙戦€佸け璐ワ紝鍙兘杩炴帴宸叉柇寮€锛屾爣璁颁负闇€瑕佸叧闂?          toClose.add(entry);
        }
      }

      // 鍏抽棴瓒呮椂鐨勪細璇?      for (Map.Entry<String, MagicConsoleSession> entry : toClose) {
        try {
          MagicConsoleSession session = entry.getValue();
          if (session != null) {
            SESSIONS.remove(entry.getKey());
            session.close();
            sendToAll(MessageType.USER_LOGOUT, session.getAttributes());
          }
        } catch (Exception e) {
          logger.debug("鍏抽棴浼氳瘽澶辫触: {}", entry.getKey(), e);
        }
      }
    } catch (Exception e) {
      logger.warn("妫€鏌ebSocket浼氳瘽鐘舵€佸け璐?, e);
    }
  }
}

