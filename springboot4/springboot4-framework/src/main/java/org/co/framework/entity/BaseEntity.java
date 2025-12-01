package org.co.framework.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 基础实体类
 * 
 * 包含通用字段：
 * - id: 主键ID
 * - version: 乐观锁版本号
 * - tenantId: 租户ID（多租户支持）
 * - deleted: 逻辑删除标识
 * - createTime: 创建时间
 * - updateTime: 更新时间
 */
@Data
public class BaseEntity implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 乐观锁版本号
     * 使用 @Version 注解，更新时自动递增
     */
    @Version
    private Integer version;
    
    /**
     * 租户ID（多租户支持）
     * 在多租户场景下，此字段会自动填充
     */
    private Long tenantId;
    
    /**
     * 逻辑删除标识
     * 0-未删除, 1-已删除
     */
    @TableLogic
    private Integer deleted;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
