package liexiot.web.ide.debug.plugins.modules.db;

import cn.universal.core.engine.annotation.Comment;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

/**
 * 浜嬪姟妯″潡
 *
 * @author mxd
 */
public class Transaction {

  private static final TransactionDefinition TRANSACTION_DEFINITION =
      new DefaultTransactionDefinition();
  private final DataSourceTransactionManager dataSourceTransactionManager;
  private final TransactionStatus transactionStatus;

  public Transaction(DataSourceTransactionManager dataSourceTransactionManager) {
    this.dataSourceTransactionManager = dataSourceTransactionManager;
    this.transactionStatus = dataSourceTransactionManager.getTransaction(TRANSACTION_DEFINITION);
  }

  /** 鍥炴粴浜嬪姟 */
  @Comment("鍥炴粴浜嬪姟")
  public void rollback() {
    this.dataSourceTransactionManager.rollback(this.transactionStatus);
  }

  /** 鎻愪氦浜嬪姟 */
  @Comment("鎻愪氦浜嬪姟")
  public void commit() {
    this.dataSourceTransactionManager.commit(this.transactionStatus);
  }
}

