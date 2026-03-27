package liexiot.web.ide.debug.plugins.modules.spring;

import cn.universal.core.engine.annotation.Comment;
import liexiot.web.ide.debug.plugins.core.annotation.MagicModule;
import org.springframework.core.env.Environment;

/**
 * env妯″潡
 *
 * @author mxd
 */
@MagicModule("env")
public class EnvModule {

  private final Environment environment;

  @Comment("鑾峰彇閰嶇疆")
  public String get(@Comment(name = "key", value = "閰嶇疆椤?) String key) {
    return environment.getProperty(key);
  }

  public EnvModule(Environment environment) {
    this.environment = environment;
  }

  @Comment("鑾峰彇閰嶇疆")
  public String get(
      @Comment(name = "key", value = "閰嶇疆椤?) String key,
      @Comment(name = "defaultValue", value = "鏈厤缃椂鐨勯粯璁ゅ€?) String defaultValue) {
    return environment.getProperty(key, defaultValue);
  }
}

