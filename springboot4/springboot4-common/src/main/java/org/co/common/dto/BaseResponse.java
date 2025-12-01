package org.co.common.dto;

import lombok.Data;
import java.io.Serializable;

/**
 * 统一响应消息类
 * 
 * 全局统一的 API 响应格式
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
public class BaseResponse<T> implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 响应码（错误码）
     * 200: 成功
     * 4xx: 客户端错误
     * 5xx: 服务器错误
     * 1000+: 业务错误码
     */
    private Integer code;
    
    /**
     * 响应消息（已翻译）
     */
    private String message;
    
    /**
     * 响应数据
     */
    private T data;
    
    /**
     * 时间戳（毫秒）
     */
    private Long timestamp;
    
    /**
     * 追踪ID（可选，用于日志追踪）
     */
    private String traceId;
    
    /**
     * 成功响应
     */
    public static <T> BaseResponse<T> success(T data) {
        BaseResponse<T> response = new BaseResponse<>();
        response.setCode(200);
        response.setMessage("操作成功");
        response.setData(data);
        response.setTimestamp(System.currentTimeMillis());
        return response;
    }

    /**
     * 成功响应（自定义消息）
     */
    public static <T> BaseResponse<T> success(T data, String message) {
        BaseResponse<T> response = new BaseResponse<>();
        response.setCode(200);
        response.setMessage(message);
        response.setData(data);
        response.setTimestamp(System.currentTimeMillis());
        return response;
    }

    /**
     * 失败响应
     */
    public static <T> BaseResponse<T> fail(String message) {
        BaseResponse<T> response = new BaseResponse<>();
        response.setCode(500);
        response.setMessage(message);
        response.setTimestamp(System.currentTimeMillis());
        return response;
    }

    /**
     * 错误响应（自定义错误码和消息）
     */
    public static <T> BaseResponse<T> error(Integer code, String message) {
        BaseResponse<T> response = new BaseResponse<>();
        response.setCode(code);
        response.setMessage(message);
        response.setTimestamp(System.currentTimeMillis());
        return response;
    }

    /**
     * 错误响应（自定义错误码、消息和数据）
     */
    public static <T> BaseResponse<T> error(Integer code, String message, T data) {
        BaseResponse<T> response = new BaseResponse<>();
        response.setCode(code);
        response.setMessage(message);
        response.setData(data);
        response.setTimestamp(System.currentTimeMillis());
        return response;
    }

    /**
     * 错误响应（带追踪ID）
     */
    public static <T> BaseResponse<T> error(Integer code, String message, T data, String traceId) {
        BaseResponse<T> response = new BaseResponse<>();
        response.setCode(code);
        response.setMessage(message);
        response.setData(data);
        response.setTraceId(traceId);
        response.setTimestamp(System.currentTimeMillis());
        return response;
    }
    
    /**
     * 错误响应（简化方法）
     */
    public static <T> BaseResponse<T> error(String message) {
        return error(500, message);
    }
}
