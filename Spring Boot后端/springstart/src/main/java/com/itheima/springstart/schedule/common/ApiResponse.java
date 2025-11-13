package com.itheima.springstart.schedule.common;

import lombok.Data;

@Data
public class ApiResponse<T> {
    private boolean success; // 是否成功
    private String message;  // 响应消息
    private T data;          // 响应数据

    public ApiResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    // 成功响应
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, "操作成功", data);
    }

    // 失败响应
    public static <T> ApiResponse<T> fail(String message) {
        return new ApiResponse<>(false, message, null);
    }
}