package liexiot.web.ide.debug.plugins.core.service;

import liexiot.web.ide.debug.plugins.core.model.MagicEntity;
import liexiot.web.ide.debug.plugins.core.resource.Resource;
import liexiot.web.ide.debug.plugins.utils.JsonUtils;
import java.nio.charset.StandardCharsets;

public interface MagicResourceStorage<T extends MagicEntity> {

  String separatorWithCRLF = "\r\n================================\r\n";

  String separatorWithLF = "\n================================\n";

  /** 鏂囦欢澶瑰悕 */
  String folder();

  /** 鍏佽鐨勫悗缂€锛屼负绌哄垯涓嶉檺鍒?*/
  String suffix();

  Class<T> magicClass();

  /** 鏄惁鏀寔path */
  boolean requirePath();

  default boolean requiredScript() {
    return true;
  }

  default boolean allowRoot() {
    return false;
  }

  default T read(byte[] bytes) {
    String content = new String(bytes, StandardCharsets.UTF_8);
    if (requiredScript()) {
      String separator = separatorWithCRLF;
      int index = content.indexOf(separator);
      if (index == -1) {
        separator = separatorWithLF;
        index = content.indexOf(separatorWithLF);
      }
      if (index > -1) {
        T info = JsonUtils.readValue(content.substring(0, index), magicClass());
        info.setScript(content.substring(index + separator.length()));
        return info;
      }
    }
    return JsonUtils.readValue(content, magicClass());
  }

  default byte[] write(MagicEntity entity) {
    entity = entity.copy();
    String script = entity.getScript();
    entity.setScript(null);
    return (JsonUtils.toJsonString(entity) + separatorWithCRLF + script)
        .getBytes(StandardCharsets.UTF_8);
  }

  default T readResource(Resource resource) {
    return read(resource.read());
  }

  String buildMappingKey(T entity);

  default String buildKey(MagicEntity entity) {
    return buildMappingKey((T) entity);
  }

  /** 鏍￠獙鍙傛暟 */
  default void validate(T entity) {}

  void setMagicResourceService(MagicResourceService magicResourceService);
}

