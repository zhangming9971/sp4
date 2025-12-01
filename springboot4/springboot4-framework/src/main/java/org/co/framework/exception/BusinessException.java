package org.co.framework.exception;

import org.co.framework.enums.ErrorCode;

import java.io.Serializable;

/**
 * 业务异常类
 * 
 * 用于抛出业务逻辑相关的异常
 * 支持错误码枚举、国际化消息 key 和参数
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * 错误码
     */
    private Integer code;

    /**
     * 错误码枚举
     */
    private ErrorCode errorCode;

    /**
     * 错误消息（可以是消息 key 或直接消息）
     */
    private String message;

    /**
     * 消息 key（用于国际化）
     */
    private String messageKey;

    /**
     * 消息参数（用于国际化消息格式化）
     */
    private Object[] messageArgs;

    /**
     * 构造方法
     * 
     * @param message 错误消息
     */
    public BusinessException(String message) {
        super(message);
        this.code = 500;
        this.message = message;
    }

    /**
     * 构造方法
     * 
     * @param code    错误码
     * @param message 错误消息
     */
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    /**
     * 构造方法（使用错误码枚举，推荐）
     * 
     * @param errorCode 错误码枚举
     */
    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
        this.code = errorCode.getCode();
        this.messageKey = errorCode.getMessageKey();
        this.message = errorCode.getMessage();
    }

    /**
     * 构造方法（使用错误码枚举和参数，推荐）
     * 
     * @param errorCode   错误码枚举
     * @param messageArgs 消息参数
     */
    public BusinessException(ErrorCode errorCode, Object... messageArgs) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
        this.code = errorCode.getCode();
        this.messageKey = errorCode.getMessageKey();
        this.message = errorCode.getMessage();
        this.messageArgs = messageArgs;
    }

    /**
     * 构造方法（支持国际化消息 key）
     * 
     * @param code       错误码
     * @param messageKey 消息 key（用于国际化）
     */
    public BusinessException(Integer code, String messageKey, Object... messageArgs) {
        super(messageKey);
        this.code = code;
        this.messageKey = messageKey;
        this.message = messageKey;
        this.messageArgs = messageArgs;
    }

    /**
     * 构造方法
     * 
     * @param message 错误消息
     * @param cause    cause
     */
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.code = 500;
        this.message = message;
    }

    /**
     * 构造方法
     * 
     * @param code    错误码
     * @param message 错误消息
     * @param cause   cause
     */
    public BusinessException(Integer code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.message = message;
    }

    /**
     * 构造方法（支持国际化消息 key 和 cause）
     * 
     * @param code       错误码
     * @param messageKey 消息 key（用于国际化）
     * @param cause      cause
     * @param messageArgs 消息参数
     */
    public BusinessException(Integer code, String messageKey, Throwable cause, Object... messageArgs) {
        super(messageKey, cause);
        this.code = code;
        this.messageKey = messageKey;
        this.message = messageKey;
        this.messageArgs = messageArgs;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    @Override
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * 获取消息 key（用于国际化）
     */
    public String getMessageKey() {
        return messageKey;
    }

    /**
     * 设置消息 key（用于国际化）
     */
    public void setMessageKey(String messageKey) {
        this.messageKey = messageKey;
    }

    /**
     * 获取消息参数（用于国际化消息格式化）
     */
    public Object[] getMessageArgs() {
        return messageArgs;
    }

    /**
     * 设置消息参数（用于国际化消息格式化）
     */
    public void setMessageArgs(Object[] messageArgs) {
        this.messageArgs = messageArgs;
    }

    /**
     * 判断是否使用国际化消息 key
     */
    public boolean hasMessageKey() {
        return messageKey != null && !messageKey.isEmpty();
    }

    /**
     * 获取错误码枚举
     */
    public ErrorCode getErrorCode() {
        return errorCode;
    }

    /**
     * 设置错误码枚举
     */
    public void setErrorCode(ErrorCode errorCode) {
        this.errorCode = errorCode;
    }

    /**
     * 判断是否使用错误码枚举
     */
    public boolean hasErrorCode() {
        return errorCode != null;
    }
}
