package com.example.kira.vendor_service.feign;

import lombok.Data;

@Data
public class ApiResponse<T>{
    private boolean success;
    private String message;
    private T data;
    private String timestamp;
    private String errorCode;

    public boolean isSuccess() {
        return success;
    }
}
