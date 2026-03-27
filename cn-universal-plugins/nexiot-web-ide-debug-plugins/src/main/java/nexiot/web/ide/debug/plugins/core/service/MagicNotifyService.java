package liexiot.web.ide.debug.plugins.core.service;

import liexiot.web.ide.debug.plugins.core.model.MagicNotify;

/**
 * 鎺ュ彛閫氱煡鍙戦€佸鐞嗘帴鍙? *
 * @author mxd
 */
public interface MagicNotifyService {

  /**
   * 鍙戦€侀€氱煡
   *
   * @param magicNotify 閫氱煡瀵硅薄
   */
  void sendNotify(MagicNotify magicNotify);
}

