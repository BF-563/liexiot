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

package cn.universal.cache.aspect;

import cn.universal.cache.annotation.MultiLevelCacheable;
import cn.universal.cache.config.MultiLevelCacheProperties;
import cn.universal.cache.impl.MultiLevelCache;
import java.lang.reflect.Method;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.cache.interceptor.SimpleKeyGenerator;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 澶氱骇缂撳瓨鍒囬潰
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j
@Aspect
@Component
public class MultiLevelCacheAspect {

  @Autowired private CacheManager cacheManager;

  @Autowired private MultiLevelCacheProperties properties;

  private final ExpressionParser parser = new SpelExpressionParser();
  private final KeyGenerator keyGenerator = new SimpleKeyGenerator();

  @Around("@annotation(multiLevelCacheable)")
  public Object around(ProceedingJoinPoint joinPoint, MultiLevelCacheable multiLevelCacheable)
      throws Throwable {
    MethodSignature signature = (MethodSignature) joinPoint.getSignature();
    Method method = signature.getMethod();

    // 瑙ｆ瀽缂撳瓨鍚嶇О
    String[] cacheNames = multiLevelCacheable.cacheNames();
    if (cacheNames.length == 0) {
      log.warn("缂撳瓨鍚嶇О鏈厤缃? {}", method.getName());
      return joinPoint.proceed();
    }

    // 瑙ｆ瀽缂撳瓨閿?    String key = resolveKey(multiLevelCacheable, method, joinPoint.getArgs());
    if (key == null) {
      log.warn("缂撳瓨閿В鏋愬け璐? {}", method.getName());
      return joinPoint.proceed();
    }

    // 妫€鏌ユ潯浠?    if (!evaluateCondition(multiLevelCacheable.condition(), method, joinPoint.getArgs())) {
      log.debug("缂撳瓨鏉′欢涓嶆弧瓒筹紝璺宠繃缂撳瓨: {}", method.getName());
      return joinPoint.proceed();
    }

    // 鑾峰彇缂撳瓨
    Cache cache = cacheManager.getCache(cacheNames[0]);
    if (cache == null) {
      log.warn("缂撳瓨鏈壘鍒? {}", cacheNames[0]);
      return joinPoint.proceed();
    }

    // 灏濊瘯浠庣紦瀛樿幏鍙?    Cache.ValueWrapper cachedValue = cache.get(key);
    if (cachedValue != null) {
      log.debug("缂撳瓨鍛戒腑: {} -> {}", key, cacheNames[0]);
      return cachedValue.get();
    }

    // 缂撳瓨鏈懡涓紝鎵ц鏂规硶
    log.debug("缂撳瓨鏈懡涓紝鎵ц鏂规硶: {} -> {}", key, cacheNames[0]);
    Object result = joinPoint.proceed();

    // 妫€鏌ユ帓闄ゆ潯浠?    if (result != null
        && !evaluateUnless(multiLevelCacheable.unless(), method, joinPoint.getArgs(), result)) {
      // 璁剧疆缂撳瓨杩囨湡鏃堕棿锛堝鏋滄敮鎸侊級
      setCacheExpiration(cache, key, multiLevelCacheable);

      // 鍐欏叆缂撳瓨
      cache.put(key, result);
      log.debug("缂撳瓨鍐欏叆: {} -> {}", key, cacheNames[0]);
    }

    return result;
  }

  /** 瑙ｆ瀽缂撳瓨閿?*/
  private String resolveKey(MultiLevelCacheable annotation, Method method, Object[] args) {
    String key = annotation.key();
    String keyGeneratorName = annotation.keyGenerator();

    if (StringUtils.hasText(key)) {
      // 浣跨敤SpEL琛ㄨ揪寮?      return evaluateExpression(key, method, args, String.class);
    } else if (StringUtils.hasText(keyGeneratorName)) {
      // 浣跨敤閿敓鎴愬櫒
      return keyGeneratorName + ":" + keyGenerator.generate(null, method, args);
    } else {
      // 浣跨敤榛樿閿敓鎴愬櫒
      return keyGenerator.generate(null, method, args).toString();
    }
  }

  /** 璇勪及鏉′欢琛ㄨ揪寮?*/
  private boolean evaluateCondition(String condition, Method method, Object[] args) {
    if (!StringUtils.hasText(condition)) {
      return true;
    }

    Boolean result = evaluateExpression(condition, method, args, Boolean.class);
    return result != null && result;
  }

  /** 璇勪及鎺掗櫎鏉′欢琛ㄨ揪寮?*/
  private boolean evaluateUnless(String unless, Method method, Object[] args, Object result) {
    if (!StringUtils.hasText(unless)) {
      return false;
    }

    Boolean resultValue = evaluateExpression(unless, method, args, result, Boolean.class);
    return resultValue != null && resultValue;
  }

  /** 璇勪及SpEL琛ㄨ揪寮?*/
  private <T> T evaluateExpression(
      String expression, Method method, Object[] args, Class<T> expectedType) {
    return evaluateExpression(expression, method, args, null, expectedType);
  }

  /** 璇勪及SpEL琛ㄨ揪寮忥紙甯︾粨鏋滐級 */
  private <T> T evaluateExpression(
      String expression, Method method, Object[] args, Object result, Class<T> expectedType) {
    try {
      Expression exp = parser.parseExpression(expression);
      EvaluationContext context = new StandardEvaluationContext();

      // 璁剧疆鏂规硶鍙傛暟
      String[] paramNames = getParameterNames(method);
      for (int i = 0; i < args.length && i < paramNames.length; i++) {
        context.setVariable(paramNames[i], args[i]);
      }

      // 璁剧疆缁撴灉
      if (result != null) {
        context.setVariable("result", result);
      }

      return exp.getValue(context, expectedType);
    } catch (Exception e) {
      log.error("琛ㄨ揪寮忚瘎浼板け璐? {}", expression, e);
      return null;
    }
  }

  /** 鑾峰彇鏂规硶鍙傛暟鍚?*/
  private String[] getParameterNames(Method method) {
    String[] names = new String[method.getParameterCount()];
    for (int i = 0; i < names.length; i++) {
      names[i] = "p" + i;
    }
    return names;
  }

  /** 璁剧疆缂撳瓨杩囨湡鏃堕棿 */
  private void setCacheExpiration(Cache cache, Object key, MultiLevelCacheable annotation) {
    // 杩欓噷鍙互鏍规嵁鍏蜂綋鐨勭紦瀛樺疄鐜版潵璁剧疆杩囨湡鏃堕棿
    // 鐢变簬Spring Cache鎺ュ彛娌℃湁鐩存帴鎻愪緵璁剧疆杩囨湡鏃堕棿鐨勬柟娉曪紝
    // 闇€瑕佸湪鍏蜂綋鐨勭紦瀛樺疄鐜颁腑澶勭悊
    if (cache instanceof MultiLevelCache) {
      MultiLevelCache multiLevelCache = (MultiLevelCache) cache;

      // 鍙互閫氳繃鍙嶅皠鎴栧叾浠栨柟寮忚缃繃鏈熸椂闂?      // 杩欓噷鏆傛椂璺宠繃锛屽洜涓洪渶瑕佸湪缂撳瓨瀹炵幇涓敮鎸?      log.debug("缂撳瓨杩囨湡鏃堕棿璁剧疆: L1={}s, L2={}s", annotation.l1Expire(), annotation.l2Expire());
    }
  }
}

