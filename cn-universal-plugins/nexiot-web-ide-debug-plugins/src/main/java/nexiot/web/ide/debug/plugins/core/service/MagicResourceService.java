package liexiot.web.ide.debug.plugins.core.service;

import liexiot.web.ide.debug.plugins.core.model.Group;
import liexiot.web.ide.debug.plugins.core.model.MagicEntity;
import liexiot.web.ide.debug.plugins.core.model.MagicNotify;
import liexiot.web.ide.debug.plugins.core.model.PathMagicEntity;
import liexiot.web.ide.debug.plugins.core.model.SelectedResource;
import liexiot.web.ide.debug.plugins.core.model.TreeNode;
import liexiot.web.ide.debug.plugins.core.resource.Resource;
import liexiot.web.ide.debug.plugins.utils.PathUtils;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.Map;

/** 璧勬簮瀛樺偍鏈嶅姟 */
public interface MagicResourceService {

  /** 鍒锋柊缂撳瓨 */
  void refresh();

  Resource getResource();

  boolean processNotify(MagicNotify magicNotify);

  /** 淇濆瓨鍒嗙粍 */
  boolean saveGroup(Group group);

  /**
   * 绉诲姩
   *
   * @param src 婧怚D
   * @param groupId 鐩爣鍒嗙粍
   */
  boolean move(String src, String groupId);

  /**
   * 澶嶅埗鍒嗙粍
   *
   * @param src 婧怚D
   * @param target 鐩爣鍒嗙粍
   */
  String copyGroup(String src, String target);

  /** 鍏ㄩ儴鍒嗙粍 */
  TreeNode<Group> tree(String type);

  /** 鍏ㄩ儴鍒嗙粍 */
  Map<String, TreeNode<Group>> tree();

  List<Group> getGroupsByFileId(String id);

  /**
   * 鑾峰彇鍒嗙粍 Resource
   *
   * @param id 鍒嗙粍ID
   */
  Resource getGroupResource(String id);

  /**
   * 淇濆瓨鏂囦欢
   *
   * @param entity 鏂囦欢鍐呭
   */
  <T extends MagicEntity> boolean saveFile(T entity);

  /**
   * 鍒犻櫎鏂囦欢鎴栨枃浠跺す
   *
   * @param id 鏂囦欢鎴栧垎缁処D
   */
  boolean delete(String id);

  /**
   * 鑾峰彇鐩綍涓嬬殑鎵€鏈夋枃浠?   *
   * @param groupId 鍒嗙粍ID
   */
  <T extends MagicEntity> List<T> listFiles(String groupId);

  /**
   * 鑾峰彇鎵€鏈夋枃浠?   *
   * @param type 绫诲瀷
   */
  <T extends MagicEntity> List<T> files(String type);

  /** 鑾峰彇鏂囦欢璇︽儏 */
  <T extends MagicEntity> T file(String id);

  /** 鑾峰彇鍒嗙粍璇︽儏 */
  Group getGroup(String id);

  void export(String groupId, List<SelectedResource> resources, OutputStream os) throws IOException;

  /** 閿佸畾璧勬簮 */
  boolean lock(String id);

  /** 瑙ｉ攣璧勬簮 */
  boolean unlock(String id);

  boolean upload(InputStream inputStream, boolean full) throws IOException;

  /** 鑾峰彇瀹屾暣鍒嗙粍璺緞 */
  String getGroupPath(String groupId);

  /** 鑾峰彇瀹屾暣鍒嗙粍鍚嶇О */
  String getGroupName(String groupId);

  default String getScriptName(MagicEntity entity) {
    String fullName;
    if (entity instanceof PathMagicEntity) {
      PathMagicEntity pme = (PathMagicEntity) entity;
      fullName =
          String.format(
              "/%s/%s(/%s/%s)",
              getGroupName(pme.getGroupId()),
              pme.getName(),
              getGroupPath(pme.getGroupId()),
              pme.getPath());
    } else {
      fullName = String.format("/%s/%s", getGroupName(entity.getGroupId()), entity.getName());
    }
    return PathUtils.replaceSlash(fullName);
  }
}

