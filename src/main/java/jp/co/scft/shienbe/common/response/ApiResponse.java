package jp.co.scft.shienbe.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Standardized API response wrapper for all endpoints
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private String status;
    private int statusCode;
    private String message;
    private T data;

    // Private constructor to force use of static factory methods
    private ApiResponse() {
    }

    // Success response with data
    public static <T> ApiResponse<T> success(T data) {
        return success("Request processed successfully", data);
    }

    // Success response with custom message and data
    public static <T> ApiResponse<T> success(String message, T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.status = "success";
        response.statusCode = 200;
        response.message = message;
        response.data = data;
        return response;
    }

    // Success response with custom status code
    public static <T> ApiResponse<T> success(int statusCode, String message, T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.status = "success";
        response.statusCode = statusCode;
        response.message = message;
        response.data = data;
        return response;
    }

    // Error response
    public static <T> ApiResponse<T> error(int statusCode, String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.status = "error";
        response.statusCode = statusCode;
        response.message = message;
        response.data = null;
        return response;
    }

    // Getters
    public String getStatus() {
        return status;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }
}