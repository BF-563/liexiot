/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 鏈枃浠剁敱 gitee.com/LiexIoT 寮€鍙戝苟鎷ユ湁鐗堟潈锛屾湭缁忔巿鏉冧弗绂佹搮鑷晢鐢ㄣ€佸鍒舵垨浼犳挱銆? * @Author: gitee.com/LiexIoT
 * @Email: wo8335224@gmail.com
 * @Wechat: outlookFil
 *
 *
 */

package cn.universal.ossm.service;

import cn.universal.ossm.entity.SysOss;
import cn.universal.ossm.entity.bo.SysOssBo;
import java.io.InputStream;
import java.util.Collection;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

/**
 * 鏂囦欢涓婁紶鏈嶅姟鎺ュ彛
 *
 * <p>鎻愪緵IoT骞冲彴涓枃浠跺瓨鍌ㄥ拰绠＄悊鍔熻兘锛屽寘鎷細 - 鏂囦欢涓婁紶锛堟敮鎸丮ultipartFile鍜孖nputStream锛?- 鏂囦欢淇℃伅鏌ヨ鍜屽垎椤?- 鏂囦欢鍒犻櫎鍜屾壒閲忓垹闄?- 瑙嗛鏂囦欢鐗规畩澶勭悊
 *
 * <p>鏀寔澶氱鏂囦欢绫诲瀷锛屽寘鎷櫘閫氭枃浠躲€佽棰戞枃浠剁瓑 @Author Lion Li
 */
public interface ISysOssService {

  /**
   * 鏍规嵁OSS ID鏌ヨ鏂囦欢淇℃伅
   *
   * <p>閫氳繃鏂囦欢鍦∣SS绯荤粺涓殑鍞竴鏍囪瘑鑾峰彇鏂囦欢鐨勮缁嗕俊鎭?   *
   * @param ossId OSS鏂囦欢ID
   * @return 鏂囦欢淇℃伅锛屽鏋滀笉瀛樺湪杩斿洖null
   */
  SysOss getById(Long ossId);

  /**
   * 鍒嗛〉鏌ヨ鏂囦欢鍒楄〃
   *
   * <p>鏍规嵁鏌ヨ鏉′欢鍒嗛〉鑾峰彇鏂囦欢鍒楄〃锛屾敮鎸佸绉嶆煡璇㈡潯浠?   *
   * @param sysOss 鏌ヨ鏉′欢瀵硅薄锛屽寘鍚垎椤靛弬鏁板拰鏌ヨ鏉′欢
   * @return 鏂囦欢鍒楄〃
   */
  List<SysOss> queryPageList(SysOssBo sysOss);

  /**
   * 涓婁紶鏂囦欢锛圡ultipartFile鏂瑰紡锛?   *
   * <p>澶勭悊Web琛ㄥ崟涓婁紶鐨勬枃浠讹紝鑷姩鍏宠仈鍒版寚瀹氱敤鎴?閫傜敤浜嶹eb鐣岄潰鐨勬枃浠朵笂浼犲姛鑳?   *
   * @param file 涓婁紶鐨勬枃浠跺璞?   * @param unionId 鐢ㄦ埛鍞竴鏍囪瘑锛岀敤浜庡叧鑱旀枃浠舵墍鏈夎€?   * @return 涓婁紶鍚庣殑鏂囦欢淇℃伅
   */
  SysOss upload(MultipartFile file, String unionId);

  /**
   * 涓婁紶鏂囦欢锛圛nputStream鏂瑰紡锛?   *
   * <p>澶勭悊娴佸紡鏂囦欢涓婁紶锛岄€傜敤浜庣▼搴忓唴閮ㄧ殑鏂囦欢涓婁紶 鏀寔浠绘剰绫诲瀷鐨勬枃浠朵笂浼?   *
   * @param inputStream 鏂囦欢杈撳叆娴?   * @param fileName 鏂囦欢鍚?   * @return 涓婁紶鍚庣殑鏂囦欢淇℃伅
   */
  SysOss uploadStream(InputStream inputStream, String fileName);

  /**
   * 涓婁紶瑙嗛鏂囦欢锛圛nputStream鏂瑰紡锛?   *
   * <p>涓撻棬澶勭悊瑙嗛鏂囦欢鐨勪笂浼狅紝鍙兘鍖呭惈瑙嗛鐗规湁鐨勫鐞嗛€昏緫 濡傝棰戞牸寮忛獙璇併€佺缉鐣ュ浘鐢熸垚绛?   *
   * @param inputStream 瑙嗛鏂囦欢杈撳叆娴?   * @param fileName 瑙嗛鏂囦欢鍚?   * @return 涓婁紶鍚庣殑瑙嗛鏂囦欢淇℃伅
   */
  SysOss uploadVideoStream(InputStream inputStream, String fileName);

  /**
   * 鎵归噺鍒犻櫎鏂囦欢锛堝甫楠岃瘉锛?   *
   * <p>鏍规嵁鏂囦欢ID鍒楄〃鎵归噺鍒犻櫎鏂囦欢锛屾敮鎸佸垹闄ゅ墠鐨勪笟鍔￠獙璇?楠岃瘉澶辫触鐨勬枃浠朵笉浼氳鍒犻櫎
   *
   * @param ids 瑕佸垹闄ょ殑鏂囦欢ID闆嗗悎
   * @param isValid 鏄惁杩涜涓氬姟楠岃瘉
   * @return 鍒犻櫎鎿嶄綔鏄惁鎴愬姛
   */
  Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

  /**
   * 鏍规嵁URL鎵归噺鍒犻櫎鏂囦欢锛堝甫楠岃瘉锛?   *
   * <p>鏍规嵁鏂囦欢URL鍒楄〃鎵归噺鍒犻櫎鏂囦欢锛屾敮鎸佸垹闄ゅ墠鐨勪笟鍔￠獙璇?閫傜敤浜庨€氳繃鏂囦欢璁块棶鍦板潃杩涜鍒犻櫎鐨勫満鏅?   *
   * @param urls 瑕佸垹闄ょ殑鏂囦欢URL鏁扮粍
   * @param isValid 鏄惁杩涜涓氬姟楠岃瘉
   * @return 鍒犻櫎鎿嶄綔鏄惁鎴愬姛
   */
  Boolean deleteWithValidByUrls(String[] urls, Boolean isValid);
}

