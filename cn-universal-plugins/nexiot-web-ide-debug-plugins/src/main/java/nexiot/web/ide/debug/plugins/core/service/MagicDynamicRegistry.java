package liexiot.web.ide.debug.plugins.core.service;

import liexiot.web.ide.debug.plugins.core.model.MagicEntity;
import java.util.Collections;
import java.util.List;

public interface MagicDynamicRegistry<T extends MagicEntity> {

  /** 娉ㄥ唽 */
  boolean register(T entity);

  /** 鍙栨秷娉ㄥ唽 */
  boolean unregister(T entity);

  T getMapping(String mappingKey);

  /** 璧勬簮瀛樺偍鍣?*/
  MagicResourceStorage<T> getMagicResourceStorage();

  default List<T> defaultMappings() {
    return Collections.emptyList();
  }
}

