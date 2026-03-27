package liexiot.web.ide.debug.plugins.modules.db.model;

import java.util.List;

/**
 * 鍒嗛〉鎵ц缁撴灉
 *
 * @author mxd
 */
public class PageResult<T> {

  /** 鎬绘潯鏁?*/
  private long total;

  /** 鏁版嵁椤?*/
  private List<T> list;

  public PageResult(long total, List<T> list) {
    this.total = total;
    this.list = list;
  }

  public PageResult() {}

  public long getTotal() {
    return total;
  }

  public void setTotal(long total) {
    this.total = total;
  }

  public List<T> getList() {
    return list;
  }

  public void setList(List<T> list) {
    this.list = list;
  }
}

