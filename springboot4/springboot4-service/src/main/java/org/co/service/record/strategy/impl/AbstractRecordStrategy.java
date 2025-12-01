package org.co.service.record.strategy.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.mybatis.core.mapper.BaseMapperX;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.service.record.strategy.RecordStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 抽象记录策略基类
 * 提供通用的记录、查询、清理功能
 * 
 * @param <T> 记录实体类型
 * @param <M> Mapper类型（必须继承 BaseMapperX）
 * @author SpringBoot4
 * @since 1.0.0
 */
public abstract class AbstractRecordStrategy<T, M extends BaseMapperX<T>> extends ServiceImpl<M, T> implements RecordStrategy<T> {
    
    protected final Logger log = LoggerFactory.getLogger(getClass());
    
    @Override
    @Async
    public void record(T record) {
        try {
            if (record == null) {
                log.warn("记录数据为空，跳过记录: recordType={}", getRecordType());
                return;
            }
            
            // 验证数据
            if (!validate(record)) {
                log.warn("记录数据验证失败，跳过记录: recordType={}, record={}", getRecordType(), record);
                return;
            }
            
            // 保存记录
            this.save(record);
        } catch (Exception e) {
            log.error("记录数据失败: recordType={}, record={}", getRecordType(), record, e);
        }
    }
    
    @Override
    public boolean validate(T record) {
        // 默认验证：记录不为空
        return record != null;
    }
    
    @Override
    public int cleanBefore(LocalDateTime beforeTime) {
        try {
            LambdaQueryWrapper<T> wrapper = new LambdaQueryWrapper<>();
            wrapper.lt(getCreateTimeField(), beforeTime);
            return this.remove(wrapper) ? 1 : 0;
        } catch (Exception e) {
            log.error("清理记录失败: recordType={}, beforeTime={}", getRecordType(), beforeTime, e);
            return 0;
        }
    }
    
    @Override
    public PageResult<T> query(PageParam pageParam, Map<String, Object> conditions) {
        try {
            LambdaQueryWrapper<T> wrapper = buildQueryWrapper(conditions);
            // 使用 Mapper 的 selectPage 方法
            return baseMapper.selectPage(pageParam, wrapper);
        } catch (Exception e) {
            log.error("查询记录失败: recordType={}, conditions={}", getRecordType(), conditions, e);
            throw new RuntimeException("查询记录失败", e);
        }
    }
    
    /**
     * 获取创建时间字段（用于清理和查询）
     * 子类可以重写此方法以指定不同的时间字段
     */
    protected abstract com.baomidou.mybatisplus.core.toolkit.support.SFunction<T, ?> getCreateTimeField();
    
    /**
     * 构建查询条件
     * 子类可以重写此方法以实现自定义查询逻辑
     */
    protected LambdaQueryWrapper<T> buildQueryWrapper(Map<String, Object> conditions) {
        LambdaQueryWrapper<T> wrapper = new LambdaQueryWrapper<>();
        // 默认按创建时间倒序
        wrapper.orderByDesc(getCreateTimeField());
        return wrapper;
    }
}

