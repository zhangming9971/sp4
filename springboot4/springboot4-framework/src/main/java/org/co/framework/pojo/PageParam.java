package org.co.framework.pojo;

import lombok.Data;

import java.io.Serializable;

/**
 * 分页参数
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
public class PageParam implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 不分页的页面大小（用于查询全部数据）
     */
    public static final Integer PAGE_SIZE_NONE = -1;
    
    /**
     * 默认页码
     */
    public static final Integer DEFAULT_PAGE_NO = 1;
    
    /**
     * 默认页面大小
     */
    public static final Integer DEFAULT_PAGE_SIZE = 10;
    
    /**
     * 页码（从 1 开始）
     */
    private Integer pageNo = DEFAULT_PAGE_NO;
    
    /**
     * 页面大小
     */
    private Integer pageSize = DEFAULT_PAGE_SIZE;
    
    /**
     * 是否不分页（查询全部数据
     */
    public boolean isPageSizeNone() {
        return PAGE_SIZE_NONE.equals(pageSize);
    }
}


