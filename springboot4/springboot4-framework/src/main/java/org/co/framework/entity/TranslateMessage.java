package org.co.framework.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 翻译消息实体
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@TableName("sys_translate_message")
public class TranslateMessage {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 错误码（关联 ErrorCode 枚举）
     */
    private Integer errorCode;

    /**
     * 消息 key（用于国际化）
     */
    private String messageKey;

    /**
     * 源文本（通常是中文）
     */
    private String sourceText;

    /**
     * 源语言代码（如：zh_CN）
     */
    private String sourceLanguage;

    /**
     * 目标语言代码（如：en_US）
     */
    private String targetLanguage;

    /**
     * 翻译后的文本
     */
    private String translatedText;

    /**
     * 翻译服务提供商（google, baidu等）
     */
    private String translationProvider;

    /**
     * 是否自动翻译：0-手动，1-自动
     */
    private Integer isAutoTranslated;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
