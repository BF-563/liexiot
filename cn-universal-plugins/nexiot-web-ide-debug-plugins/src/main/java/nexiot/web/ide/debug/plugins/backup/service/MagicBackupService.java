package liexiot.web.ide.debug.plugins.backup.service;

import liexiot.web.ide.debug.plugins.backup.model.Backup;
import java.io.IOException;
import java.util.List;

/**
 * 鏁版嵁澶囦唤鎺ュ彛
 *
 * @author mxd
 */
public interface MagicBackupService {

  int FETCH_SIZE = 100;

  /**
   * 鎵ц澶囦唤鍔ㄤ綔
   *
   * @param backup 澶囦唤瀵硅薄
   */
  void doBackup(Backup backup);

  void doBackupAll(String name, String createBy) throws IOException;

  /**
   * 鏍规嵁鏃堕棿鎴虫煡璇㈡渶杩戠殑 FETCH_SIZE 鏉¤褰?   *
   * @param timestamp 鏃堕棿鎴?   * @return 杩斿洖澶囦唤璁板綍
   */
  List<Backup> backupList(long timestamp);

  /**
   * 鏍规嵁瀵硅薄ID鏌ヨ澶囦唤璁板綍
   *
   * @param id 瀵硅薄ID
   * @return 杩斿洖澶囦唤璁板綍
   */
  List<Backup> backupById(String id);

  /** 鏍规嵁瀵硅薄ID鍜屽浠芥椂闂存煡璇?*/
  Backup backupInfo(String id, long timestamp);

  /**
   * 鏍规嵁鏍囩鏌ヨ澶囦唤璁板綍
   *
   * @param tag 鏍囩
   * @return 杩斿洖澶囦唤璁板綍
   */
  List<Backup> backupByTag(String tag);

  /**
   * 鍒犻櫎澶囦唤
   *
   * @param id 瀵硅薄ID
   * @return 杩斿洖鍒犻櫎鐨勮褰曟暟
   */
  long removeBackup(String id);

  /**
   * 鏍规嵁13浣嶆椂闂存埑鍒犻櫎澶囦唤璁板綍锛堟竻闄ゅ皬浜庤鍊肩殑璁板綍锛?   *
   * @param timestamp 鏃堕棿鎴?   * @return 杩斿洖鍒犻櫎鐨勮褰曟暟
   */
  long removeBackupByTimestamp(long timestamp);
}

