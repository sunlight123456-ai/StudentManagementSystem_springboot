package com.example.studentmanagement.controller;

import com.example.studentmanagement.dto.ApiResponse;
import com.example.studentmanagement.service.StudentService;
import com.example.studentmanagement.util.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/cache")
@PreAuthorize("hasRole('ADMIN')")
public class CacheController {
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private StudentService studentService;
    /**
     * 获取缓存统计信息
     */
    @GetMapping("/stats")
    public ApiResponse<Map<String,Object>> getCacheStats(){
        Map<String,Object> stats = redisUtil.getCacheStats();
        return ApiResponse.success(stats,"获取缓存统计信息成功");
    }
    /**
     * 清除指定缓存
     */
    @DeleteMapping("/{key}")
    public ApiResponse<String> deleteCache(@PathVariable String key){
        Boolean result = redisUtil.delete(key);
        if(result) {
            return ApiResponse.success(null,"清除缓存成功:"+key);
        } else {
            return ApiResponse.error("清除缓存失败："+key);
        }
    }
    /**
     * 清除所有学生相关缓存
     */
    @DeleteMapping("/students")
    public ApiResponse<String> clearStudentCache() {
        studentService.clearAllCache();
        return ApiResponse.success(null,"清除所有学生缓存成功");
    }
    /**
     * 清楚匹配模式的缓存
     */
    @DeleteMapping("/pattern/{pattern}")
    public ApiResponse<String> deleteByPattern(@PathVariable String pattern){
        try {
            Set<String> keys = redisUtil.keys("*"+pattern+"*");
            if (keys != null && !keys.isEmpty()) {
                Long deletedCount = redisUtil.delete(keys);
                return ApiResponse.success(null,
                        String.format("清除缓存成功，删除%d个key,模式：%s",deletedCount,pattern));
            }
            return ApiResponse.success(null,"没有匹配的缓存");
        } catch (Exception e) {
            return ApiResponse.error("清除缓存失败："+e.getMessage());
        }

    }


}
