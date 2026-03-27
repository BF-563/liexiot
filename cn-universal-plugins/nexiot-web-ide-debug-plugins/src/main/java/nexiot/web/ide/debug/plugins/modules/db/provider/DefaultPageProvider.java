package liexiot.web.ide.debug.plugins.modules.db.provider;

import cn.universal.core.engine.runtime.RuntimeContext;
import liexiot.web.ide.debug.plugins.modules.db.model.Page;
import java.util.Objects;
import org.apache.commons.lang3.math.NumberUtils;

/** 鍒嗛〉瀵硅薄榛樿鎻愬彇鎺ュ彛 */
public class DefaultPageProvider implements PageProvider {

  /** page鍙傛暟鍚?*/
  private final String pageName;

  /** pageSize鍙傛暟鍚?*/
  private final String pageSize;

  /** 榛樿鍒嗛〉澶у皬 */
  private final long defaultPageSize;

  /** 榛樿椤垫暟 */
  private final long defaultPage;

  /** 鏈€澶ч〉鏁?*/
  private final long maxPageSize;

  public DefaultPageProvider(
      String pageName, String pageSize, long defaultPage, long defaultPageSize, long maxPageSize) {
    this.pageName = pageName;
    this.pageSize = pageSize;
    this.defaultPageSize = defaultPageSize;
    this.defaultPage = defaultPage;
    this.maxPageSize = maxPageSize;
  }

  @Override
  public Page getPage(RuntimeContext context) {
    // 鏀逛负浠庤剼鏈腑鑾峰彇
    long page =
        NumberUtils.toLong(Objects.toString(context.eval(this.pageName), null), this.defaultPage);
    long pageSize =
        NumberUtils.toLong(
            Objects.toString(context.eval(this.pageSize), null), this.defaultPageSize);
    if (maxPageSize > 0) {
      pageSize = Math.min(pageSize, this.maxPageSize);
    }
    // 璁＄畻limit浠ュ強offset
    return new Page(pageSize, (page - 1) * pageSize);
  }
}

