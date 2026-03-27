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

package cn.universal.persistence.common.inteceptor;

import cn.hutool.extra.spring.SpringUtil;
import cn.universal.persistence.consistent.ITableShardingStrategy;
import cn.universal.persistence.consistent.TableShard;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.util.Map;
import java.util.Properties;
import org.apache.ibatis.binding.MapperMethod;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Plugin;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.reflection.DefaultReflectorFactory;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.ReflectorFactory;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.springframework.stereotype.Component;

@Component
@Intercepts({
  @Signature(
      type = StatementHandler.class,
      method = "prepare",
      args = {Connection.class, Integer.class})
})
public class TableShardInterceptor implements Interceptor {

  private static final ReflectorFactory defaultReflectorFactory = new DefaultReflectorFactory();

  @Override
  public Object intercept(Invocation invocation) throws Throwable {
    MetaObject metaObject = getMetaObject(invocation);
    BoundSql boundSql = (BoundSql) metaObject.getValue("delegate.boundSql");
    MappedStatement mappedStatement =
        (MappedStatement) metaObject.getValue("delegate.mappedStatement");

    // 鑾峰彇鍒嗚〃娉ㄨВ
    TableShard tableShard = getTableShard(mappedStatement);

    // 濡傛灉method涓巆lass閮芥病鏈塗ableShard娉ㄨВ鎴栨墽琛屾柟娉曚笉瀛樺湪锛屾墽琛屼笅涓€涓彃浠堕€昏緫
    if (tableShard == null) {
      return invocation.proceed();
    }

    // 鑾峰彇鍊?    String value = tableShard.value();
    // value鏄惁瀛楁鍚嶏紝濡傛灉鏄紝闇€瑕佽В鏋愯姹傚弬鏁板瓧娈靛悕鐨勫€?    boolean fieldFlag = tableShard.fieldFlag();

    // 濡傛灉value涓虹┖锛岃鏄庝笉闇€瑕佸垎琛紝鐩存帴鎵ц
    if (value == null || value.trim().isEmpty()) {
      return invocation.proceed();
    }

    if (fieldFlag) {
      // 鑾峰彇璇锋眰鍙傛暟
      Object parameterObject = boundSql.getParameterObject();

      if (parameterObject instanceof MapperMethod.ParamMap) { // ParamMap绫诲瀷閫昏緫澶勭悊

        MapperMethod.ParamMap parameterMap = (MapperMethod.ParamMap) parameterObject;
        // 鏍规嵁瀛楁鍚嶈幏鍙栧弬鏁板€?        Object valueObject = parameterMap.get(value);
        if (valueObject == null) {
          // 濡傛灉鎵句笉鍒板弬鏁帮紝鐩存帴鎵ц锛屼笉杩涜鍒嗚〃
          return invocation.proceed();
        }
        // 鏇挎崲sql
        replaceSql(tableShard, valueObject, metaObject, boundSql);

      } else { // 鍗曞弬鏁伴€昏緫

        // 濡傛灉鏄熀纭€绫诲瀷鎶涘嚭寮傚父
        if (isBaseType(parameterObject)) {
          throw new RuntimeException("鍗曞弬鏁伴潪娉曪紝璇蜂娇鐢ˊParam娉ㄨВ");
        }

        if (parameterObject instanceof Map) {
          Map<String, Object> parameterMap = (Map<String, Object>) parameterObject;
          Object valueObject = parameterMap.get(value);
          if (valueObject == null) {
            // 濡傛灉鎵句笉鍒板弬鏁帮紝鐩存帴鎵ц锛屼笉杩涜鍒嗚〃
            return invocation.proceed();
          }
          // 鏇挎崲sql
          replaceSql(tableShard, valueObject, metaObject, boundSql);
        } else {
          // 闈炲熀纭€绫诲瀷瀵硅薄
          try {
            Class<?> parameterObjectClass = parameterObject.getClass();
            Field declaredField = parameterObjectClass.getDeclaredField(value);
            declaredField.setAccessible(true);
            Object valueObject = declaredField.get(parameterObject);
            // 鏇挎崲sql
            replaceSql(tableShard, valueObject, metaObject, boundSql);
          } catch (NoSuchFieldException e) {
            // 濡傛灉鎵句笉鍒板瓧娈碉紝鐩存帴鎵ц锛屼笉杩涜鍒嗚〃
            return invocation.proceed();
          }
        }
      }

    } else { // 鏃犻渶澶勭悊parameterField
      // 鏇挎崲sql
      replaceSql(tableShard, value, metaObject, boundSql);
    }
    // 鎵ц涓嬩竴涓彃浠堕€昏緫
    return invocation.proceed();
  }

  @Override
  public Object plugin(Object o) {
    // 褰撶洰鏍囩被鏄疭tatementHandler绫诲瀷鏃讹紝鎵嶅寘瑁呯洰鏍囩被锛屽惁鑰呯洿鎺ヨ繑鍥炵洰鏍囨湰韬? 鍑忓皯鐩爣琚唬鐞嗙殑娆℃暟
    if (o instanceof StatementHandler) {
      return Plugin.wrap(o, this);
    } else {
      return o;
    }
  }

  @Override
  public void setProperties(Properties properties) {}

  /** 鍩烘湰鏁版嵁绫诲瀷楠岃瘉锛宼rue鏄紝false鍚?*/
  private boolean isBaseType(Object object) {
    if (object.getClass().isPrimitive()
        || object instanceof String
        || object instanceof Integer
        || object instanceof Double
        || object instanceof Float
        || object instanceof Long
        || object instanceof Boolean
        || object instanceof Byte
        || object instanceof Short) {
      return true;
    } else {
      return false;
    }
  }

  /** 鏇挎崲sql */
  private void replaceSql(
      TableShard tableShard, Object value, MetaObject metaObject, BoundSql boundSql) {
    String tableNamePrefix = tableShard.tableNamePrefix();
    // 鑾峰彇绛栫暐class
    Class<? extends ITableShardingStrategy> strategyClazz = tableShard.shardStrategy();
    // 浠巗pring ioc瀹瑰櫒鑾峰彇绛栫暐绫?
    ITableShardingStrategy tableShardStrategy = SpringUtil.getBean(strategyClazz);
    // 鐢熸垚鍒嗚〃鍚?    String shardTableName = tableShardStrategy.generateTableName(tableNamePrefix, value);
    // 鑾峰彇sql
    String sql = boundSql.getSql();
    // 瀹屾垚琛ㄥ悕鏇挎崲
    metaObject.setValue("delegate.boundSql.sql", sql.replaceAll(tableNamePrefix, shardTableName));
  }

  /** 鑾峰彇MetaObject瀵硅薄-mybatis閲岄潰鎻愪緵鐨勪竴涓伐鍏风被锛岀被浼煎弽灏勭殑鏁堟灉 */
  private MetaObject getMetaObject(Invocation invocation) {
    StatementHandler statementHandler = (StatementHandler) invocation.getTarget();
    // MetaObject鏄痬ybatis閲岄潰鎻愪緵鐨勪竴涓伐鍏风被锛岀被浼煎弽灏勭殑鏁堟灉
    MetaObject metaObject =
        MetaObject.forObject(
            statementHandler,
            SystemMetaObject.DEFAULT_OBJECT_FACTORY,
            SystemMetaObject.DEFAULT_OBJECT_WRAPPER_FACTORY,
            defaultReflectorFactory);

    return metaObject;
  }

  /** 鑾峰彇鍒嗚〃娉ㄨВ - 淇鐗堟湰 */
  private TableShard getTableShard(MappedStatement mappedStatement) throws ClassNotFoundException {
    String id = mappedStatement.getId();
    // 鑾峰彇Class
    final String className = id.substring(0, id.lastIndexOf("."));
    // 鑾峰彇鏂规硶鍚?    final String methodName = id.substring(id.lastIndexOf(".") + 1);

    // 鑾峰彇Mapper鎺ュ彛绫?    Class<?> mapperClass = Class.forName(className);

    // 鍒嗚〃娉ㄨВ
    TableShard tableShard = null;

    // 鍏堟煡鎵炬柟娉曚笂鐨勬敞瑙?    try {
      Method[] methods = mapperClass.getMethods();
      for (Method method : methods) {
        if (method.getName().equals(methodName)) {
          tableShard = method.getAnnotation(TableShard.class);
          if (tableShard != null) {
            return tableShard; // 鎵惧埌鏂规硶涓婄殑娉ㄨВ锛岀洿鎺ヨ繑鍥?          }
        }
      }
    } catch (Exception e) {
      // 蹇界暐寮傚父锛岀户缁煡鎵剧被涓婄殑娉ㄨВ
    }

    // 濡傛灉鏂规硶娌℃湁璁剧疆娉ㄨВ锛屼粠Mapper鎺ュ彛涓婇潰鑾峰彇TableShard娉ㄨВ
    tableShard = mapperClass.getAnnotation(TableShard.class);

    return tableShard;
  }
}

