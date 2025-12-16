package com.example.studentmanagement.util;

import jakarta.persistence.Table;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class RedisUtil {
    @Autowired
    private RedisTemplate<String,Object> redisTemplate;
    /**
     * 设置缓存
     */
    public void set(String key,Object value){
        try {
            redisTemplate.opsForValue().set(key,value);
        }catch (Exception e) {
            log.error("Redis设置缓存失败，key:{}",key,e);
        }
    }
    /**
     * 设置缓存并指定过期时间
     */
    public void set(String key, Object value, long timeout, TimeUnit unit){
        try {
            redisTemplate.opsForValue().set(key,value,timeout,unit);
        } catch (Exception e){
            log.error("Redis设置缓存失败，key:{}",key,e);
        }

    }
    /**
     * 获取缓存
     */
    public Object get(String key) {
        try {
            return redisTemplate.opsForValue().get(key);
        }catch (Exception e) {
            log.error("Redis获取缓存失败，key:{}",key,e);
            return null;
        }
    }
    /**
     * 删除缓存
     */
    public Boolean delete(String key) {
        try {
            return redisTemplate.delete(key);
        } catch (Exception e) {
            log.error("Redis删除缓存失败，key:{}",key,e);
            return false;
        }
    }
    /**
     * 批量删除缓存
     */
    public Long delete(Collection<String> keys){
        try {
            return redisTemplate.delete(keys);
        } catch (Exception e){
            log.error("Redis批量删除缓存失败",e);
            return 0L;
        }
    }
    /**
     * 设置过期时间
     */
    public Boolean expire(String key,long timeout,TimeUnit unit){
        try {
            return redisTemplate.expire(key,timeout,unit);
        }catch (Exception e){
            log.error("Redis设置过期时间失效，key:{}",key,e);
            return false;
        }
    }
    /**
     * 获取过期时间
     */
    public Long getExpire(String key,TimeUnit unit){
        try{
            return redisTemplate.getExpire(key,unit);
        }catch (Exception e) {
            log.error("Redis获取过期时间失败，key:{}",key,e);
            return -1L;
        }
    }
    /**
     * 判断key是否存在
     */
    public Boolean hasKey(String key){
        try{
            return redisTemplate.hasKey(key);
        }catch (Exception e){
            log.error("Redis判断key是否存在失败，key:{}",key,e);
            return false;
        }
    }
    /**
     * 获取所有匹配的key
     */
    public Set<String> keys (String pattern){
        try{
            return redisTemplate.keys(pattern);
        }catch (Exception e){
            log.error("Redis获取匹配key失败，pattern:{}",pattern,e);
            return Collections.emptySet();//返回一个空盒子
        }
    }
    /**
     * 批量获取缓存
     */
    public List<Object> multiGet(Collection<String> keys) {
        try {
            return redisTemplate.opsForValue().multiGet(keys);
        }catch (Exception e) {
            log.error("Redis批量获取缓存失败",e);
            return Collections.emptyList();
        }
    }
    /**
     * 递增
     */
    public Long increment(String key,long delta){
        try {
            return redisTemplate.opsForValue().increment(key,delta);
        }catch (Exception e) {
            log.error("Redis递增失败，key:{}",key,e);
            return null;
        }
    }
    /**
     * 递减
     */
    public Long decrement(String key,long delta){
        try {
            return redisTemplate.opsForValue().decrement(key,delta);
        }catch (Exception e) {
            log.error("Redis递减失败，key:{}",key,e);
            return null;
        }
    }
    /**
     * 获取缓存统计信息
     */
    public Map<String,Object> getCacheStats() {
        Map<String,Object> stats = new HashMap<>();
        try {
            Set<String> studentKeys = redisTemplate.keys("students：*");
            stats.put("studentCacheCount",studentKeys != null?studentKeys.size():0);
            Set<String> allKeys = redisTemplate.keys("*");
            stats.put("totalCacheCount",allKeys != null ? allKeys.size():0);
            Properties info = redisTemplate.getRequiredConnectionFactory().getConnection().info();
            stats.put("redisVersion",info.getProperty("redisVersion"));
            stats.put("usedMemory",info.getProperty("used_memory_human"));
            stats.put("connectedClients",info.getProperty("connected_clients"));
        } catch (Exception e) {
            log.info("获取Redis统计信息失败",e);
        }
        return stats;
    }




}
