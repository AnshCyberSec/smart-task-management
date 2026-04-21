package com.yourapp.taskmanager.dto.response;

import com.yourapp.taskmanager.enums.ResponseStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponseDto<T> {
    private boolean success;
    private String message;
    private ResponseStatus status;
    private T data;
    private String timestamp;

    public ApiResponseDto(boolean success, String message, ResponseStatus status, T data) {
        this.success = success;
        this.message = message;
        this.status = status;
        this.data = data;
        this.timestamp = java.time.LocalDateTime.now().toString();
    }


    public static <T> ApiResponseDto<T> success(T data, String message) {
        return new ApiResponseDto<>(true, message, ResponseStatus.SUCCESS, data);
    }

    public static <T> ApiResponseDto<T> error(String message) {
        return new ApiResponseDto<>(false, message, ResponseStatus.ERROR, null);
    }

    public static <T> ApiResponseDto<T> warning(String message) {
        return new ApiResponseDto<>(false, message, ResponseStatus.WARNING, null);
    }
}