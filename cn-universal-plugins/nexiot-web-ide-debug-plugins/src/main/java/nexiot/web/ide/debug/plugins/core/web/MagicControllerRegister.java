package liexiot.web.ide.debug.plugins.core.web;

import liexiot.web.ide.debug.plugins.core.config.MagicConfiguration;
import liexiot.web.ide.debug.plugins.utils.Mapping;

public interface MagicControllerRegister {

  void register(Mapping mapping, MagicConfiguration configuration);
}

