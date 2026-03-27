package liexiot.web.ide.debug.plugins.datasource.service;

import liexiot.web.ide.debug.plugins.datasource.model.DataSourceInfo;

/**
 * 鏁版嵁婧愬姞瑙ｅ瘑
 *
 * @since 1.7.0
 */
public interface DataSourceEncryptProvider {

  /**
   * 鍔犲瘑
   *
   * @param dataSourceInfo 鏁版嵁婧愪俊鎭?   */
  void encrypt(DataSourceInfo dataSourceInfo);

  /**
   * 瑙ｅ瘑
   *
   * @param dataSourceInfo 鏁版嵁婧愪俊鎭?   */
  void decrypt(DataSourceInfo dataSourceInfo);
}

