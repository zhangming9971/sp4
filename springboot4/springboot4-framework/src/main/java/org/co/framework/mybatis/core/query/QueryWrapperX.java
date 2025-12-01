package org.co.framework.mybatis.core.query;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.ArrayUtils;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import org.co.framework.mybatis.enums.SqlConstants;
import org.springframework.util.StringUtils;

import java.util.Collection;

/**
 * 扩展 QueryWrapper，提供 IfPresent 方法
 * 
 * 值存在时才添加查询条件，避免空值查询
 * 
 * @param <T> 实体类型
 * @author SpringBoot4
 * @since 1.0.0
 */
public class QueryWrapperX<T> extends QueryWrapper<T> {
    
    /**
     * 构造方法
     */
    public QueryWrapperX() {
        super();
    }
    
    /**
     * LIKE 查询（值存在时）
     * 
     * @param column 字段名
     * @param val    值
     * @return this
     */
    public QueryWrapperX<T> likeIfPresent(String column, String val) {
        if (StringUtils.hasText(val)) {
            return (QueryWrapperX<T>) super.like(column, val);
        }
        return this;
    }
    
    /**
     * IN 查询（值存在时）
     * 
     * @param column 字段名
     * @param values 值集合
     * @return this
     */
    public QueryWrapperX<T> inIfPresent(String column, Collection<?> values) {
        if (!CollectionUtils.isEmpty(values)) {
            return (QueryWrapperX<T>) super.in(column, values);
        }
        return this;
    }
    
    /**
     * IN 查询（值存在时）
     * 
     * @param column 字段名
     * @param values 值数组
     * @return this
     */
    public QueryWrapperX<T> inIfPresent(String column, Object... values) {
        if (!ArrayUtils.isEmpty(values)) {
            return (QueryWrapperX<T>) super.in(column, values);
        }
        return this;
    }
    
    /**
     * 等于查询（值存在时）
     * 
     * @param column 字段名
     * @param val    值
     * @return this
     */
    public QueryWrapperX<T> eqIfPresent(String column, Object val) {
        if (val != null) {
            return (QueryWrapperX<T>) super.eq(column, val);
        }
        return this;
    }
    
    /**
     * 不等于查询（值存在时）
     * 
     * @param column 字段名
     * @param val    值
     * @return this
     */
    public QueryWrapperX<T> neIfPresent(String column, Object val) {
        if (val != null) {
            return (QueryWrapperX<T>) super.ne(column, val);
        }
        return this;
    }
    
    /**
     * 大于查询（值存在时）
     * 
     * @param column 字段名
     * @param val    值
     * @return this
     */
    public QueryWrapperX<T> gtIfPresent(String column, Object val) {
        if (val != null) {
            return (QueryWrapperX<T>) super.gt(column, val);
        }
        return this;
    }
    
    /**
     * 大于等于查询（值存在时）
     * 
     * @param column 字段名
     * @param val    值
     * @return this
     */
    public QueryWrapperX<T> geIfPresent(String column, Object val) {
        if (val != null) {
            return (QueryWrapperX<T>) super.ge(column, val);
        }
        return this;
    }
    
    /**
     * 小于查询（值存在时）
     * 
     * @param column 字段名
     * @param val    值
     * @return this
     */
    public QueryWrapperX<T> ltIfPresent(String column, Object val) {
        if (val != null) {
            return (QueryWrapperX<T>) super.lt(column, val);
        }
        return this;
    }
    
    /**
     * 小于等于查询（值存在时）
     * 
     * @param column 字段名
     * @param val    值
     * @return this
     */
    public QueryWrapperX<T> leIfPresent(String column, Object val) {
        if (val != null) {
            return (QueryWrapperX<T>) super.le(column, val);
        }
        return this;
    }
    
    /**
     * BETWEEN 查询（值存在时）
     * 
     * @param column 字段名
     * @param val1   值1
     * @param val2   值2
     * @return this
     */
    public QueryWrapperX<T> betweenIfPresent(String column, Object val1, Object val2) {
        if (val1 != null && val2 != null) {
            return (QueryWrapperX<T>) super.between(column, val1, val2);
        }
        if (val1 != null) {
            return (QueryWrapperX<T>) ge(column, val1);
        }
        if (val2 != null) {
            return (QueryWrapperX<T>) le(column, val2);
        }
        return this;
    }
    
    /**
     * BETWEEN 查询（值存在时，数组形式）
     * 
     * @param column 字段名
     * @param values 值数组（长度2）
     * @return this
     */
    public QueryWrapperX<T> betweenIfPresent(String column, Object[] values) {
        if (values != null && values.length >= 2 && values[0] != null && values[1] != null) {
            return (QueryWrapperX<T>) super.between(column, values[0], values[1]);
        }
        if (values != null && values.length >= 1 && values[0] != null) {
            return (QueryWrapperX<T>) ge(column, values[0]);
        }
        if (values != null && values.length >= 2 && values[1] != null) {
            return (QueryWrapperX<T>) le(column, values[1]);
        }
        return this;
    }
    
    // ========== 重写父类方法，方便链式调用 ==========
    
    @Override
    public QueryWrapperX<T> eq(boolean condition, String column, Object val) {
        super.eq(condition, column, val);
        return this;
    }
    
    @Override
    public QueryWrapperX<T> eq(String column, Object val) {
        super.eq(column, val);
        return this;
    }
    
    @Override
    public QueryWrapperX<T> orderByDesc(String column) {
        super.orderByDesc(true, column);
        return this;
    }
    
    @Override
    public QueryWrapperX<T> orderByAsc(String column) {
        super.orderByAsc(true, column);
        return this;
    }
    
    @Override
    public QueryWrapperX<T> last(String lastSql) {
        super.last(lastSql);
        return this;
    }
    
    @Override
    public QueryWrapperX<T> in(String column, Collection<?> coll) {
        super.in(column, coll);
        return this;
    }
    
    /**
     * 限制查询条数（跨数据库兼容）
     * 
     * @param n 条数
     * @return this
     */
    public QueryWrapperX<T> limitN(int n) {
        if (SqlConstants.DB_TYPE != null) {
            switch (SqlConstants.DB_TYPE) {
                case ORACLE:
                case ORACLE_12C:
                    super.eq("ROWNUM", n);
                    break;
                case SQL_SERVER:
                case SQL_SERVER2005:
                    super.select("TOP " + n + " *");
                    break;
                default:
                    super.last("LIMIT " + n);
            }
        } else {
            // 默认使用 MySQL 语法
            super.last("LIMIT " + n);
        }
        return this;
    }
}
