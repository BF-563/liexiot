package liexiot.web.ide.debug.plugins.core.resource;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 璧勬簮瀵硅薄鎺ュ彛
 *
 * @author mxd
 */
public interface Resource {

  /**
   * 鍒ゆ柇鏄惁鏄彧璇?   *
   * @return 杩斿洖璧勬簮鏄惁鏄彧璇?   */
  default boolean readonly() {
    return false;
  }

  /**
   * 鍒ゆ柇鏄惁瀛樺湪
   *
   * @return 杩斿洖璧勬簮鏄惁瀛樺湪
   */
  default boolean exists() {
    return false;
  }

  /**
   * 鍒ゆ柇鏄惁鏄洰褰?   *
   * @return 杩斿洖璧勬簮鏄惁鏄洰褰?   */
  default boolean isDirectory() {
    return false;
  }

  /**
   * 鍒犻櫎
   *
   * @return 杩斿洖鏄惁鍒犻櫎鎴愬姛
   */
  default boolean delete() {
    return false;
  }

  /**
   * 鍒涘缓鐩綍
   *
   * @return 杩斿洖鏄惁鍒涘缓鎴愬姛
   */
  default boolean mkdir() {
    return false;
  }

  /**
   * 閲嶅懡鍚?   *
   * @param resource 鐩爣璧勬簮
   * @return 鏄惁閲嶅懡鍚嶆垚鍔?   */
  default boolean renameTo(Resource resource) {
    return false;
  }

  /**
   * 鍐欏叆
   *
   * @param content 鍐欏叆鐨勫唴瀹?   * @return 鏄惁鍐欏叆鎴愬姛
   */
  default boolean write(String content) {
    return false;
  }

  /**
   * 鍐欏叆
   *
   * @param bytes 鍐欏叆鐨勫唴瀹?   * @return 鏄惁鍐欏叆鎴愬姛
   */
  default boolean write(byte[] bytes) {
    return false;
  }

  /**
   * 鑾峰彇鍒嗛殧绗?   *
   * @return 杩斿洖鍒嗛殧绗?   */
  default String separator() {
    return null;
  }

  /**
   * 澶勭悊瀵煎嚭
   *
   * @param zos zip 杈撳嚭娴?   * @param path 璺緞
   * @param directory 鐩綍璧勬簮瀵硅薄
   * @param resources 璧勬簮闆嗗悎
   * @param excludes 鎺掗櫎鐨勭洰褰?   * @throws IOException 澶勭悊杩囩▼涓姏鍑虹殑寮傚父
   */
  default void processExport(
      ZipOutputStream zos,
      String path,
      Resource directory,
      List<Resource> resources,
      List<String> excludes)
      throws IOException {
    for (Resource resource : resources) {
      String fullName = directory.getAbsolutePath();
      if (!fullName.endsWith(separator())) {
        fullName += separator();
      }
      fullName += resource.name();
      if (resource.isDirectory()) {
        fullName += separator();
      }
      if (fullName.equals(resource.getAbsolutePath()) && !excludes.contains(resource.name())) {
        if (resource.isDirectory()) {
          String newPath = path + resource.name() + "/";
          zos.putNextEntry(new ZipEntry(newPath));
          zos.closeEntry();
          processExport(zos, newPath, resource, resources, excludes);
        } else {
          zos.putNextEntry(new ZipEntry(path + resource.name()));
          zos.write(resource.read());
          zos.closeEntry();
        }
      }
    }
  }

  /**
   * 澶勭悊瀵煎嚭
   *
   * @param os 杈撳嚭娴?   * @param excludes 鎺掗櫎鐨勭洰褰?   * @throws IOException 澶勭悊杩囩▼涓姏鍑虹殑寮傚父
   */
  default void export(OutputStream os, String... excludes) throws IOException {
    ZipOutputStream zos = new ZipOutputStream(os);
    processExport(
        zos, "", this, resources(), Arrays.asList(excludes == null ? new String[0] : excludes));
    zos.close();
  }

  /**
   * 璇诲彇
   *
   * @return 璇诲彇鐨勮祫婧愬唴瀹?   */
  byte[] read();

  /** 璇诲彇褰撳墠璧勬簮涓嬬殑鎵€鏈夊唴瀹?涓昏鏄紦瀛樹綔鐢ㄣ€?*/
  default void readAll() {}

  /**
   * 鑾峰彇瀛愮洰褰?   *
   * @param name 鐩綍鍚嶇О
   * @return 杩斿洖璧勬簮瀵硅薄
   */
  default Resource getDirectory(String name) {
    return getResource(name);
  }

  /**
   * 鑾峰彇瀛愯祫婧?   *
   * @param name 鏂囦欢鍚嶇О
   * @return 杩斿洖璧勬簮瀵硅薄
   */
  Resource getResource(String name);

  /**
   * 鑾峰彇璧勬簮鍚?   *
   * @return 杩斿洖璧勬簮鍚嶇О
   */
  String name();

  /**
   * 鑾峰彇瀛愯祫婧愰泦鍚?   *
   * @return 杩斿洖璧勬簮闆嗗悎
   */
  List<Resource> resources();

  /**
   * 鐖剁骇璧勬簮
   *
   * @return 杩斿洖鐖剁骇璧勬簮
   */
  Resource parent();

  /**
   * 鐩綍
   *
   * @return 杩斿洖褰撳墠璧勬簮涓嬬殑鐩綍
   */
  List<Resource> dirs();

  /**
   * 閬嶅巻鏂囦欢
   *
   * @param suffix 鏂囦欢鍚嶅悗缂€
   * @return 杩斿洖褰撳墠璧勬簮涓嬬殑鏂囦欢
   */
  List<Resource> files(String suffix);

  /**
   * 鑾峰彇鎵€鍦ㄤ綅缃?   *
   * @return 鑾峰彇缁濆璺緞
   */
  String getAbsolutePath();

  /**
   * 鑾峰彇鏂囦欢璺緞
   *
   * @return 杩斿洖鏂囦欢璺緞
   */
  String getFilePath();
}

