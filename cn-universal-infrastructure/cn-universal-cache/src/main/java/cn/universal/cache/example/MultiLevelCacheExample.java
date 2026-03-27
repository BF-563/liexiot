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

package cn.universal.cache.example;

import cn.universal.cache.annotation.MultiLevelCacheable;
import cn.universal.cache.strategy.CacheStrategy;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 澶氱骇缂撳瓨浣跨敤绀轰緥
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j
@Service
public class MultiLevelCacheExample {

  private final Map<String, User> userDatabase = new HashMap<>();
  private final Map<String, Product> productDatabase = new HashMap<>();

  public MultiLevelCacheExample() {
    // 鍒濆鍖栫ず渚嬫暟鎹?    userDatabase.put("user1", new User("user1", "寮犱笁", 25));
    userDatabase.put("user2", new User("user2", "鏉庡洓", 30));
    userDatabase.put("user3", new User("user3", "鐜嬩簲", 28));

    productDatabase.put("prod1", new Product("prod1", "iPhone 15", 5999.0));
    productDatabase.put("prod2", new Product("prod2", "MacBook Pro", 12999.0));
    productDatabase.put("prod3", new Product("prod3", "AirPods Pro", 1999.0));
  }

  /** 鍩烘湰浣跨敤绀轰緥 L1缂撳瓨5鍒嗛挓锛孡2缂撳瓨1灏忔椂 */
  @MultiLevelCacheable(
      cacheNames = "user_info",
      key = "#userId",
      l1Expire = 300,
      l2Expire = 3600,
      strategy = CacheStrategy.WRITE_THROUGH)
  public User getUserById(String userId) {
    log.info("浠庢暟鎹簱鏌ヨ鐢ㄦ埛: {}", userId);
    return userDatabase.get(userId);
  }

  /** 鏉′欢缂撳瓨绀轰緥 鍙湁褰搖serId涓嶄负绌轰笖缁撴灉涓嶄负null鏃舵墠缂撳瓨 */
  @MultiLevelCacheable(
      cacheNames = "user_info",
      key = "#userId",
      condition = "#userId != null",
      unless = "#result == null",
      l1Expire = 600,
      l2Expire = 7200)
  public User getUserByIdWithCondition(String userId) {
    log.info("浠庢暟鎹簱鏌ヨ鐢ㄦ埛锛堟潯浠剁紦瀛橈級: {}", userId);
    return userDatabase.get(userId);
  }

  /** 浜у搧淇℃伅缂撳瓨绀轰緥 浣跨敤WRITE_BEHIND绛栫暐锛屽紓姝ュ啓鍏2缂撳瓨 */
  @MultiLevelCacheable(
      cacheNames = "product_info",
      key = "#productId",
      l1Expire = 1800,
      l2Expire = 86400,
      strategy = CacheStrategy.WRITE_BEHIND)
  public Product getProductById(String productId) {
    log.info("浠庢暟鎹簱鏌ヨ浜у搧: {}", productId);
    return productDatabase.get(productId);
  }

  /** 澶嶆潅閿敓鎴愮ず渚?浣跨敤澶氫釜鍙傛暟鐢熸垚缂撳瓨閿?*/
  @MultiLevelCacheable(
      cacheNames = "user_product",
      key = "#userId + ':' + #productId",
      l1Expire = 900,
      l2Expire = 3600)
  public UserProduct getUserProduct(String userId, String productId) {
    log.info("浠庢暟鎹簱鏌ヨ鐢ㄦ埛浜у搧鍏崇郴: {} - {}", userId, productId);
    User user = userDatabase.get(userId);
    Product product = productDatabase.get(productId);
    if (user != null && product != null) {
      return new UserProduct(user, product);
    }
    return null;
  }

  /** 鍙娇鐢↙2缂撳瓨鐨勭ず渚?閫傚悎鍐呭瓨鍙楅檺鐨勫満鏅?*/
  @MultiLevelCacheable(
      cacheNames = "product_list",
      key = "'all_products'",
      l1Expire = 0, // 绂佺敤L1缂撳瓨
      l2Expire = 1800,
      strategy = CacheStrategy.WRITE_AROUND)
  public Map<String, Product> getAllProducts() {
    log.info("浠庢暟鎹簱鏌ヨ鎵€鏈変骇鍝?);
    return new HashMap<>(productDatabase);
  }

  /** 鐢ㄦ埛瀹炰綋绫?*/
  public static class User {

    private String id;
    private String name;
    private int age;

    public User(String id, String name, int age) {
      this.id = id;
      this.name = name;
      this.age = age;
    }

    // Getters and Setters
    public String getId() {
      return id;
    }

    public void setId(String id) {
      this.id = id;
    }

    public String getName() {
      return name;
    }

    public void setName(String name) {
      this.name = name;
    }

    public int getAge() {
      return age;
    }

    public void setAge(int age) {
      this.age = age;
    }

    @Override
    public String toString() {
      return "User{id='" + id + "', name='" + name + "', age=" + age + "}";
    }
  }

  /** 浜у搧瀹炰綋绫?*/
  public static class Product {

    private String id;
    private String name;
    private double price;

    public Product(String id, String name, double price) {
      this.id = id;
      this.name = name;
      this.price = price;
    }

    // Getters and Setters
    public String getId() {
      return id;
    }

    public void setId(String id) {
      this.id = id;
    }

    public String getName() {
      return name;
    }

    public void setName(String name) {
      this.name = name;
    }

    public double getPrice() {
      return price;
    }

    public void setPrice(double price) {
      this.price = price;
    }

    @Override
    public String toString() {
      return "Product{id='" + id + "', name='" + name + "', price=" + price + "}";
    }
  }

  /** 鐢ㄦ埛浜у搧鍏崇郴瀹炰綋绫?*/
  public static class UserProduct {

    private User user;
    private Product product;

    public UserProduct(User user, Product product) {
      this.user = user;
      this.product = product;
    }

    // Getters and Setters
    public User getUser() {
      return user;
    }

    public void setUser(User user) {
      this.user = user;
    }

    public Product getProduct() {
      return product;
    }

    public void setProduct(Product product) {
      this.product = product;
    }

    @Override
    public String toString() {
      return "UserProduct{user=" + user + ", product=" + product + "}";
    }
  }
}

