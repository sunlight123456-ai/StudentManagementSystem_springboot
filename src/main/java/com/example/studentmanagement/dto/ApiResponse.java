package com.example.studentmanagement.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T>{
    private boolean success;
    private String message;
    private T data;
    private String timestamp;
    private Integer code;

    //成功响应
    public static <T> ApiResponse<T> success(T data) {
        return success(data,"操作成功");
    }
    public static <T> ApiResponse<T> success(T data,String message){
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(true);
        response.setMessage(message);
        response.setData(data);
        response.setTimestamp(LocalDateTime.now().toString());
        response.setCode(200);
        return response;
    }

    //失败响应
    public static <T> ApiResponse<T> error(String message) {
        return error(message,500);
    }
    public static <T> ApiResponse<T> error(String message,Integer code){
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(false);
        response.setMessage(message);
        response.setTimestamp(LocalDateTime.now().toString());
        response.setCode(code);
        return response;
    }

}
