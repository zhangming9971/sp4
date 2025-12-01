package org.co.framework.constants;

import java.util.HashMap;
import java.util.Map;

/**
 * 公共常量类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public class Constants {
    
    public static final String HELLO_MESSAGE = "Hello, Spring Boot 4!";
    
    /**
     * 系统异常消息（不同语言版本）
     * 当翻译API失败时使用
     */
    public static final Map<String, String> SYSTEM_ERROR_MESSAGES = new HashMap<>();
    
    static {
        // 中文
        SYSTEM_ERROR_MESSAGES.put("zh_CN", "系统内部错误，请稍后重试");
        SYSTEM_ERROR_MESSAGES.put("zh", "系统内部错误，请稍后重试");
        
        // 英文
        SYSTEM_ERROR_MESSAGES.put("en_US", "Internal system error, please try again later");
        SYSTEM_ERROR_MESSAGES.put("en", "Internal system error, please try again later");
        
        // 日文
        SYSTEM_ERROR_MESSAGES.put("ja_JP", "システム内部エラー、後でもう一度お試しください");
        SYSTEM_ERROR_MESSAGES.put("ja", "システム内部エラー、後でもう一度お試しください");
        
        // 韩文
        SYSTEM_ERROR_MESSAGES.put("ko_KR", "시스템 내부 오류, 나중에 다시 시도해주세요");
        SYSTEM_ERROR_MESSAGES.put("ko", "시스템 내부 오류, 나중에 다시 시도해주세요");
        
        // 法文
        SYSTEM_ERROR_MESSAGES.put("fr_FR", "Erreur interne du système, veuillez réessayer plus tard");
        SYSTEM_ERROR_MESSAGES.put("fr", "Erreur interne du système, veuillez réessayer plus tard");
        
        // 德文
        SYSTEM_ERROR_MESSAGES.put("de_DE", "Interner Systemfehler, bitte versuchen Sie es später erneut");
        SYSTEM_ERROR_MESSAGES.put("de", "Interner Systemfehler, bitte versuchen Sie es später erneut");
        
        // 西班牙文
        SYSTEM_ERROR_MESSAGES.put("es_ES", "Error interno del sistema, por favor intente más tarde");
        SYSTEM_ERROR_MESSAGES.put("es", "Error interno del sistema, por favor intente más tarde");
        
        // 俄文
        SYSTEM_ERROR_MESSAGES.put("ru_RU", "Внутренняя ошибка системы, пожалуйста, попробуйте позже");
        SYSTEM_ERROR_MESSAGES.put("ru", "Внутренняя ошибка системы, пожалуйста, попробуйте позже");
    }
    
    /**
     * 获取系统异常消息
     * 
     * @param languageCode 语言代码（如：zh_CN, en_US）
     * @return 系统异常消息，如果找不到则返回英文版本
     */
    public static String getSystemErrorMessage(String languageCode) {
        String message = SYSTEM_ERROR_MESSAGES.get(languageCode);
        if (message == null) {
            // 尝试只使用语言代码（不带国家代码）
            String lang = languageCode.split("_")[0];
            message = SYSTEM_ERROR_MESSAGES.get(lang);
        }
        // 如果还是找不到，返回英文版本
        return message != null ? message : SYSTEM_ERROR_MESSAGES.get("en");
    }
    
    private Constants() {
        // 工具类，禁止实例化
    }
}
