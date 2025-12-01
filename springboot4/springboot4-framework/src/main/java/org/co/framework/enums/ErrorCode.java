package org.co.framework.enums;

/**
 * 错误码枚举
 * 
 * 定义全局统一的错误码，异常信息根据错误码进行关联
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public enum ErrorCode {

    // ========== 成功 ==========
    SUCCESS(200, "操作成功"),

    // ========== 客户端错误 4xx ==========
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),
    CONFLICT(409, "资源冲突"),

    // ========== 业务错误 1000-1999 ==========
    // 用户相关 1000-1099
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_ID_INVALID(1002, "用户ID无效"),
    USER_NAME_EMPTY(1003, "用户名不能为空"),
    USER_NAME_LENGTH_INVALID(1004, "用户名长度必须在{0}到{1}个字符之间"),
    USER_EMAIL_INVALID(1005, "邮箱格式不正确"),
    USER_PHONE_INVALID(1006, "手机号格式不正确"),
    USER_ALREADY_EXISTS(1007, "用户已存在"),
    USER_PASSWORD_INVALID(1008, "密码格式不正确"),
    USER_PASSWORD_ERROR(1009, "密码错误"),

    // 参数校验相关 1100-1199
    PARAMETER_INVALID(1101, "参数无效"),
    PARAMETER_MISSING(1102, "缺少必需的请求参数 {0}"),
    PARAMETER_TYPE_MISMATCH(1103, "参数类型不匹配 {0} 应为 {1}"),
    PARAMETER_VALIDATION_FAILED(1104, "参数校验失败"),
    PARAMETER_BIND_FAILED(1105, "参数绑定失败"),
    CONSTRAINT_VIOLATION(1106, "约束校验异常"),

    // 权限相关 1200-1299
    PERMISSION_DENIED(1201, "权限不足"),
    PERMISSION_REQUIRED(1202, "需要登录"),
    TOKEN_INVALID(1203, "Token无效"),
    TOKEN_EXPIRED(1204, "Token已过期"),

    // 分布式锁相关 1300-1399
    LOCK_ACQUIRE_FAILED(1301, "获取分布式锁失败"),
    LOCK_ACQUIRE_FAILED_WITH_KEY(1302, "获取分布式锁失败: {0}"),
    LOCK_INTERRUPTED(1303, "获取分布式锁被中断 {0}"),

    // 数据库相关 1400-1499
    DATABASE_CONNECTION_FAILED(1401, "数据库连接失败"),
    DATABASE_QUERY_FAILED(1402, "数据库查询失败"),
    DATABASE_INSERT_FAILED(1403, "数据库插入失败"),
    DATABASE_UPDATE_FAILED(1404, "数据库更新失败"),
    DATABASE_DELETE_FAILED(1405, "数据库删除失败"),
    DATABASE_EXCEPTION(1406, "数据库操作异常：{0}"),

    // ========== 服务器错误 5xx ==========
    INTERNAL_SERVER_ERROR(500, "系统内部错误"),
    NULL_POINTER_EXCEPTION(501, "系统内部错误：空指针异常"),
    SYSTEM_EXCEPTION(502, "系统内部错误：{0}"),
    TRANSLATION_FAILED(503, "系统内部错误，请稍后重试"),

    // ========== 操作相关 ==========
    OPERATION_SUCCESS(2000, "操作成功"),
    OPERATION_FAILED(2001, "操作失败");

    /**
     * 错误码
     */
    private final Integer code;

    /**
     * 错误消息（中文，作为默认消息）
     */
    private final String message;

    /**
     * 消息 key（用于国际化，格式：error.xxx）
     */
    private final String messageKey;

    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
        // 自动生成消息 key：将错误码转换为 error.xxx 格式
        this.messageKey = "error." + code;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public String getMessageKey() {
        return messageKey;
    }

    /**
     * 根据错误码获取错误码枚举
     * 
     * @param code 错误码
     * @return 错误码枚举，如果找不到返回 INTERNAL_SERVER_ERROR
     */
    public static ErrorCode getByCode(Integer code) {
        if (code == null) {
            return INTERNAL_SERVER_ERROR;
        }
        for (ErrorCode errorCode : values()) {
            if (errorCode.getCode().equals(code)) {
                return errorCode;
            }
        }
        return INTERNAL_SERVER_ERROR;
    }
}
