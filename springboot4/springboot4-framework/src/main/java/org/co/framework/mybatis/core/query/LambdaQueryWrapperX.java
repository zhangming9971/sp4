package org.co.framework.mybatis.core.query;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Collection;

/**
 * 扩展 LambdaQueryWrapper，提供 IfPresent 方法
 * 
 * 值存在时才添加查询条件，避免空值查询
 * 
 * @param <T> 实体类型
 * @author SpringBoot4
 * @since 1.0.0
 */
public class LambdaQueryWrapperX<T> extends LambdaQueryWrapper<T> {
    
    /**
     * 构造方法
     */
    public LambdaQueryWrapperX() {
        super();
    }
    
    /**
     * LIKE 查询（值存在时）
     * 
     * @param column 字段
     * @param val    值
     * @return this
     */
    public LambdaQueryWrapperX<T> likeIfPresent(SFunction<T, ?> column, String val) {
        if (StringUtils.hasText(val)) {
            return (LambdaQueryWrapperX<T>) super.like(column, val);
        }
        return this;
    }
    
    /**
     * IN 查询（值存在时）
     * 
     * @param column 字段
     * @param values 值集合
     * @return this
     */
    public LambdaQueryWrapperX<T> inIfPresent(SFunction<T, ?> column, Collection<?> values) {
        if (!CollectionUtils.isEmpty(values)) {
            return (LambdaQueryWrapperX<T>) super.in(column, values);
        }
        return this;
    }
    
    /**
     * IN 查询（值存在时）
     * 
     * @param column 字段
     * @param values 值数组
     * @return this
     */
    public LambdaQueryWrapperX<T> inIfPresent(SFunction<T, ?> column, Object... values) {
        if (values != null && values.length > 0) {
            return (LambdaQueryWrapperX<T>) super.in(column, values);
        }
        return this;
    }
    
    /**
     * 等于查询（值存在时）
     * 
     * @param column 字段
     * @param val    值
     * @return this
     */
    public LambdaQueryWrapperX<T> eqIfPresent(SFunction<T, ?> column, Object val) {
        if (val != null) {
            return (LambdaQueryWrapperX<T>) super.eq(column, val);
        }
        return this;
    }
    
    /**
     * 不等于查询（值存在时）
     * 
     * @param column 字段
     * @param val    值
     * @return this
     */
    public LambdaQueryWrapperX<T> neIfPresent(SFunction<T, ?> column, Object val) {
        if (val != null) {
            return (LambdaQueryWrapperX<T>) super.ne(column, val);
        }
        return this;
    }
    
    /**
     * 大于查询（值存在时）
     * 
     * @param column 字段
     * @param val    值
     * @return this
     */
    public LambdaQueryWrapperX<T> gtIfPresent(SFunction<T, ?> column, Object val) {
        if (val != null) {
            return (LambdaQueryWrapperX<T>) super.gt(column, val);
        }
        return this;
    }
    
    /**
     * 大于等于查询（值存在时）
     * 
     * @param column 字段
     * @param val    值
     * @return this
     */
    public LambdaQueryWrapperX<T> geIfPresent(SFunction<T, ?> column, Object val) {
        if (val != null) {
            return (LambdaQueryWrapperX<T>) super.ge(column, val);
        }
        return this;
    }
    
    /**
     * 小于查询（值存在时）
     * 
     * @param column 字段
     * @param val    值
     * @return this
     */
    public LambdaQueryWrapperX<T> ltIfPresent(SFunction<T, ?> column, Object val) {
        if (val != null) {
            return (LambdaQueryWrapperX<T>) super.lt(column, val);
        }
        return this;
    }
    
    /**
     * 小于等于查询（值存在时）
     * 
     * @param column 字段
     * @param val    值
     * @return this
     */
    public LambdaQueryWrapperX<T> leIfPresent(SFunction<T, ?> column, Object val) {
        if (val != null) {
            return (LambdaQueryWrapperX<T>) super.le(column, val);
        }
        return this;
    }
    
    /**
     * BETWEEN 查询（值存在时）
     * 
     * @param column 字段
     * @param val1   值1
     * @param val2   值2
     * @return this
     */
    public LambdaQueryWrapperX<T> betweenIfPresent(SFunction<T, ?> column, Object val1, Object val2) {
        if (val1 != null && val2 != null) {
            return (LambdaQueryWrapperX<T>) super.between(column, val1, val2);
        }
        if (val1 != null) {
            return (LambdaQueryWrapperX<T>) ge(column, val1);
        }
        if (val2 != null) {
            return (LambdaQueryWrapperX<T>) le(column, val2);
        }
        return this;
    }
    
    /**
     * BETWEEN 查询（值存在时，数组形式）
     * 
     * @param column 字段
     * @param values 值数组（长度2）
     * @return this
     */
    public LambdaQueryWrapperX<T> betweenIfPresent(SFunction<T, ?> column, Object[] values) {
        if (values != null && values.length >= 2) {
            return betweenIfPresent(column, values[0], values[1]);
        }
        return this;
    }
    
    // ========== 重写父类方法，方便链式调用 ==========
    
    @Override
    public LambdaQueryWrapperX<T> eq(boolean condition, SFunction<T, ?> column, Object val) {
        super.eq(condition, column, val);
        return this;
    }
    
    @Override
    public LambdaQueryWrapperX<T> eq(SFunction<T, ?> column, Object val) {
        super.eq(column, val);
        return this;
    }
    
    @Override
    public LambdaQueryWrapperX<T> orderByDesc(SFunction<T, ?> column) {
        super.orderByDesc(true, column);
        return this;
    }
    
    @Override
    public LambdaQueryWrapperX<T> orderByAsc(SFunction<T, ?> column) {
        super.orderByAsc(true, column);
        return this;
    }
    
    @Override
    public LambdaQueryWrapperX<T> last(String lastSql) {
        super.last(lastSql);
        return this;
    }
    
    @Override
    public LambdaQueryWrapperX<T> in(SFunction<T, ?> column, Collection<?> coll) {
        super.in(column, coll);
        return this;
    }
}
