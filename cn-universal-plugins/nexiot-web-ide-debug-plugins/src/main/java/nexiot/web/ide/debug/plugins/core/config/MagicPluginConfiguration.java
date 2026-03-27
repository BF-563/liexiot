package liexiot.web.ide.debug.plugins.core.config;

import liexiot.web.ide.debug.plugins.core.model.Plugin;
import liexiot.web.ide.debug.plugins.core.web.MagicControllerRegister;

public interface MagicPluginConfiguration {

  Plugin plugin();

  /** 娉ㄥ唽Controller */
  default MagicControllerRegister controllerRegister() {
    return (mapping, configuration) -> {};
  }
}

