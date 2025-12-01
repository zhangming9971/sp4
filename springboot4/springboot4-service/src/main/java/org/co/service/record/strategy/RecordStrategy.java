package org.co.service.record.strategy;

import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.service.record.enums.RecordType;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 记录策略接口
 * 定义不同记录类型的处理策略
 * 
 * @param <T> 记录实体类型
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface RecordStrategy<T> {
    
    /**
     * 记录数据（异步执行）
     * 
     * @param record 记录数据
     */
    void record(T record);
    
    /**
     * 获取记录类型
     * 
     * @return 记录类型
     */
    RecordType getRecordType();
    
    /**
     * 验证记录数据完整性
     * 
     * @param record 记录数据
     * @return 验证是否通过
     */
    boolean validate(T record);
    
    /**
     * 清理指定时间之前的记录
     * 
     * @param beforeTime 指定时间
     * @return 删除的记录数
     */
    int cleanBefore(LocalDateTime beforeTime);
    
    /**
     * 查询记录（支持分页和条件查询）
     * 
     * @param pageParam 分页参数
     * @param conditions 查询条件
     * @return 分页结果
     */
    PageResult<T> query(PageParam pageParam, Map<String, Object> conditions);
}

