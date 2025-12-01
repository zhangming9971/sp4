package org.co.framework.dto.h5;

import lombok.Data;
import java.io.Serializable;

/**
 * H5基础配置DTO
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
public class H5BaseConfig implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 应用名称
     */
    private String appName;
    
    /**
     * Logo URL
     */
    private String logoUrl;
    
    /**
     * Logo宽度（px）
     */
    private Integer logoWidth;
    
    /**
     * Logo高度（px）
     */
    private Integer logoHeight;
    
    /**
     * 主主题色（十六进制，如#1890ff）
     */
    private String primaryColor;
    
    /**
     * 次主题色（十六进制）
     */
    private String secondaryColor;
    
    /**
     * 背景色（十六进制）
     */
    private String backgroundColor;
    
    /**
     * 文字颜色（十六进制）
     */
    private String textColor;
    
    /**
     * 副文字颜色（十六进制）
     */
    private String secondaryTextColor;
    
    /**
     * 是否显示Logo：0-不显示，1-显示
     */
    private Integer showLogo;
    
    /**
     * Logo位置：top-顶部，left-左侧，center-居中
     */
    private String logoPosition;
    
    /**
     * 应用描述
     */
    private String appDescription;
    
    /**
     * 版权信息
     */
    private String copyright;
}

