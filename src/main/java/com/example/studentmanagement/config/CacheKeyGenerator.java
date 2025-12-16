package com.example.studentmanagement.config;

import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

//key键改名器
@Component("cacheKeyGenerator")
public class CacheKeyGenerator implements KeyGenerator {
    @Override
    public Object generate(Object target, Method method,Object... params) {
        String className = target.getClass().getSimpleName();
        String methodName = method.getName();
        StringBuilder key = new StringBuilder();
        key.append(className).append(":").append(methodName);
        if(params.length>0) {
            key.append(":");
            for(Object param : params) {
                if(param != null) {
                    key.append(param.toString()).append(":");
                }
            }
            key.deleteCharAt(key.length()-1);
        }
        return key.toString();
    }
}
