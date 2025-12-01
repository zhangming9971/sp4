package org.co.framework.pojo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 分页结果
 * 
 * @param <T> 数据类型
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
public class PageResult<T> implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 数据列表
     */
    private List<T> list;
    
    /**
     * 总记录数
     */
    private Long total;
    
    /**
     * 获取记录列表（与 list 字段相同，用于前端兼容）
     */
    public List<T> getRecords() {
        return list;
    }
    
    public PageResult() {
        this.list = new ArrayList<>();
        this.total = 0L;
    }
    
    public PageResult(List<T> list, Long total) {
        this.list = list != null ? list : new ArrayList<>();
        this.total = total != null ? total : 0L;
    }
    
    /**
     * 是否为空
     */
    @JsonIgnore
    public boolean isEmpty() {
        return list == null || list.isEmpty();
    }
    
    /**
     * 是否不为空
     */
    @JsonIgnore
    public boolean isNotEmpty() {
        return !isEmpty();
    }
}


