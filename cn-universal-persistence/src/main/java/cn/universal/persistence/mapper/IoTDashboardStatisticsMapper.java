package cn.universal.persistence.mapper;

import cn.universal.persistence.entity.IoTDashboardStatistics;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import tk.mybatis.mapper.common.BaseMapper;

/**
 * 浠〃鐩樼粺璁apper鎺ュ彛
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
@Mapper
public interface IoTDashboardStatisticsMapper extends BaseMapper<IoTDashboardStatistics> {

  /**
   * 鏍规嵁鏃ユ湡鍜屾寚鏍囩被鍨嬫煡璇㈢粺璁℃暟鎹?   *
   * @param statDate 缁熻鏃ユ湡
   * @param metricType 鎸囨爣绫诲瀷
   * @param productKey 浜у搧Key
   * @param channel 娓犻亾
   * @return 缁熻鏁版嵁鍒楄〃
   */
  List<IoTDashboardStatistics> selectByDateAndMetric(
      @Param("statDate") LocalDate statDate,
      @Param("metricType") String metricType,
      @Param("productKey") String productKey,
      @Param("channel") String channel);

  /**
   * 鏌ヨ鎸囧畾鏃ユ湡鑼冨洿鐨勭粺璁℃暟鎹?   *
   * @param startDate 寮€濮嬫棩鏈?   * @param endDate 缁撴潫鏃ユ湡
   * @param metricType 鎸囨爣绫诲瀷
   * @param productKey 浜у搧Key
   * @param channel 娓犻亾
   * @return 缁熻鏁版嵁鍒楄〃
   */
  List<IoTDashboardStatistics> selectByDateRange(
      @Param("startDate") LocalDate startDate,
      @Param("endDate") LocalDate endDate,
      @Param("metricType") String metricType,
      @Param("productKey") String productKey,
      @Param("channel") String channel);

  /**
   * 鏍规嵁鍞竴閿煡璇㈢粺璁℃暟鎹?   *
   * @param statDate 缁熻鏃ユ湡
   * @param productKey 浜у搧Key
   * @param channel 娓犻亾
   * @param metricType 鎸囨爣绫诲瀷
   * @return 缁熻鏁版嵁锛屽鏋滀笉瀛樺湪杩斿洖null
   */
  IoTDashboardStatistics selectByUniqueKey(
      @Param("statDate") LocalDate statDate,
      @Param("productKey") String productKey,
      @Param("channel") String channel,
      @Param("metricType") String metricType);

  /**
   * 鏍规嵁鍞竴閿洿鏂扮粺璁℃暟鎹?   *
   * @param statDate 缁熻鏃ユ湡
   * @param productKey 浜у搧Key
   * @param channel 娓犻亾
   * @param metricType 鎸囨爣绫诲瀷
   * @param metricValue 鎸囨爣鍊?   * @param updateTime 鏇存柊鏃堕棿
   * @return 褰卞搷琛屾暟
   */
  int updateByUniqueKey(
      @Param("statDate") LocalDate statDate,
      @Param("productKey") String productKey,
      @Param("channel") String channel,
      @Param("metricType") String metricType,
      @Param("metricValue") Long metricValue,
      @Param("updateTime") LocalDateTime updateTime);

  /**
   * 鎻掑叆缁熻鏁版嵁
   *
   * @param statistics 缁熻鏁版嵁
   * @return 褰卞搷琛屾暟
   */
  int insert(IoTDashboardStatistics statistics);

  /**
   * 鍒犻櫎鎸囧畾鏃ユ湡鐨勬墍鏈夌粺璁℃暟鎹?   *
   * @param statDate 缁熻鏃ユ湡
   * @return 鍒犻櫎鐨勮褰曟暟
   */
  int deleteByDate(@Param("statDate") LocalDate statDate);
}

