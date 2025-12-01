package org.co.framework.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统字典项实体类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dict_item")
public class SysDictItem extends BaseEntity {
    
    /**
     * 字典类型ID
     */
    private Long dictId;
    
    /**
     * 字典编码（关联字典类型的code）
     */
    private String dictCode;
    
    /**
     * 字典项标签（显示文本）
     */
    private String label;
    
    /**
     * 字典项值
     */
    private String value;
    
    /**
     * 排序
     */
    private Integer sort;
    
    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;
    
    /**
     * 颜色（用于前端显示，如：success, warning, danger等）
     */
    private String color;
    
    /**
     * CSS类名（用于前端显示）
     */
    private String cssClass;
    
    /**
     * 备注
     */
    private String remark;
}
