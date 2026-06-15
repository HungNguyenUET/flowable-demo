package com.bank.workflow.common;

import java.time.Instant;

/**
 * Wrapper response chuẩn cho toàn bộ API.
 *
 * @param success true nếu thành công
 * @param message thông điệp (lỗi hoặc mô tả)
 * @param data    dữ liệu trả về
 */
public record ApiResponse<T>(boolean success, String message, T data, Instant timestamp) {

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, "OK", data, Instant.now());
    }

    public static <T> ApiResponse<T> ok(T data, String message) {
        return new ApiResponse<>(true, message, data, Instant.now());
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null, Instant.now());
    }
}
