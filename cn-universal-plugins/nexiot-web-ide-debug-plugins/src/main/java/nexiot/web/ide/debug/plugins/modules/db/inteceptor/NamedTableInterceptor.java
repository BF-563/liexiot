package liexiot.web.ide.debug.plugins.modules.db.inteceptor;

import liexiot.web.ide.debug.plugins.modules.db.model.SqlMode;
import liexiot.web.ide.debug.plugins.modules.db.table.NamedTable;

/**
 * 鍗曡〃妯″潡鎷︽埅鍣? *
 * @since 1.5.3
 */
public interface NamedTableInterceptor {

  /** 鎵ц涔嬪墠 */
  void preHandle(SqlMode sqlMode, NamedTable namedTable);
}

