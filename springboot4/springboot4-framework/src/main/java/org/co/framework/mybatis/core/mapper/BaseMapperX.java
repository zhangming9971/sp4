package org.co.framework.mybatis.core.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.toolkit.Db;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.framework.mybatis.util.MyBatisUtils;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * 扩展 BaseMapper，提供便捷的查询方法
 * 
 * @param <T> 实体类型
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface BaseMapperX<T> extends BaseMapper<T> {
    
    /**
     * 分页查询
     * 
     * @param pageParam    分页参数
     * @param queryWrapper 查询条件
     * @return 分页结果
     */
    default PageResult<T> selectPage(PageParam pageParam, Wrapper<T> queryWrapper) {
        // 特殊：不分页，直接查询全部
        if (pageParam.isPageSizeNone()) {
            List<T> list = selectList(queryWrapper);
            return new PageResult<>(list, (long) list.size());
        }
        
        // MyBatis Plus 查询
        IPage<T> mpPage = MyBatisUtils.buildPage(pageParam);
        selectPage(mpPage, queryWrapper);
        // 转换返回
        return new PageResult<>(mpPage.getRecords(), mpPage.getTotal());
    }
    
    /**
     * 根据单个字段查询一条记录
     * 
     * @param field 字段名
     * @param value 字段值
     * @return 实体
     */
    default T selectOne(String field, Object value) {
        return selectOne(new QueryWrapper<T>().eq(field, value));
    }
    
    /**
     * 根据单个字段查询一条记录（Lambda）
     * 
     * @param field 字段
     * @param value 字段值
     * @return 实体
     */
    default T selectOne(SFunction<T, ?> field, Object value) {
        return selectOne(new LambdaQueryWrapper<T>().eq(field, value));
    }
    
    /**
     * 根据两个字段查询一条记录
     * 
     * @param field1 字段1
     * @param value1 值1
     * @param field2 字段2
     * @param value2 值2
     * @return 实体
     */
    default T selectOne(String field1, Object value1, String field2, Object value2) {
        return selectOne(new QueryWrapper<T>().eq(field1, value1).eq(field2, value2));
    }
    
    /**
     * 根据两个字段查询一条记录（Lambda）
     * 
     * @param field1 字段1
     * @param value1 值1
     * @param field2 字段2
     * @param value2 值2
     * @return 实体
     */
    default T selectOne(SFunction<T, ?> field1, Object value1, SFunction<T, ?> field2, Object value2) {
        return selectOne(new LambdaQueryWrapper<T>().eq(field1, value1).eq(field2, value2));
    }
    
    /**
     * 根据三个字段查询一条记录（Lambda）
     * 
     * @param field1 字段1
     * @param value1 值1
     * @param field2 字段2
     * @param value2 值2
     * @param field3 字段3
     * @param value3 值3
     * @return 实体
     */
    default T selectOne(SFunction<T, ?> field1, Object value1, SFunction<T, ?> field2, Object value2,
                        SFunction<T, ?> field3, Object value3) {
        return selectOne(new LambdaQueryWrapper<T>().eq(field1, value1).eq(field2, value2)
                .eq(field3, value3));
    }
    
    /**
     * 查询总数
     * 
     * @return 总数
     */
    default Long selectCount() {
        return selectCount(new QueryWrapper<>());
    }
    
    /**
     * 根据字段查询总数
     * 
     * @param field 字段名
     * @param value 字段值
     * @return 总数
     */
    default Long selectCount(String field, Object value) {
        return selectCount(new QueryWrapper<T>().eq(field, value));
    }
    
    /**
     * 根据字段查询总数（Lambda）
     * 
     * @param field 字段
     * @param value 字段值
     * @return 总数
     */
    default Long selectCount(SFunction<T, ?> field, Object value) {
        return selectCount(new LambdaQueryWrapper<T>().eq(field, value));
    }
    
    /**
     * 查询所有记录
     * 
     * @return 记录列表
     */
    default List<T> selectList() {
        return selectList(new QueryWrapper<>());
    }
    
    /**
     * 根据字段查询列表
     * 
     * @param field 字段名
     * @param value 字段值
     * @return 记录列表
     */
    default List<T> selectList(String field, Object value) {
        return selectList(new QueryWrapper<T>().eq(field, value));
    }
    
    /**
     * 根据字段查询列表（Lambda）
     * 
     * @param field 字段
     * @param value 字段值
     * @return 记录列表
     */
    default List<T> selectList(SFunction<T, ?> field, Object value) {
        return selectList(new LambdaQueryWrapper<T>().eq(field, value));
    }
    
    /**
     * 根据字段 IN 查询列表
     * 
     * @param field  字段名
     * @param values 字段值集合
     * @return 记录列表
     */
    default List<T> selectList(String field, Collection<?> values) {
        if (CollectionUtils.isEmpty(values)) {
            return new ArrayList<>();
        }
        return selectList(new QueryWrapper<T>().in(field, values));
    }
    
    /**
     * 根据字段 IN 查询列表（Lambda）
     * 
     * @param field  字段
     * @param values 字段值集合
     * @return 记录列表
     */
    default List<T> selectList(SFunction<T, ?> field, Collection<?> values) {
        if (CollectionUtils.isEmpty(values)) {
            return new ArrayList<>();
        }
        return selectList(new LambdaQueryWrapper<T>().in(field, values));
    }
    
    /**
     * 根据两个字段查询列表（Lambda）
     * 
     * @param field1 字段1
     * @param value1 值1
     * @param field2 字段2
     * @param value2 值2
     * @return 记录列表
     */
    default List<T> selectList(SFunction<T, ?> field1, Object value1, SFunction<T, ?> field2, Object value2) {
        return selectList(new LambdaQueryWrapper<T>().eq(field1, value1).eq(field2, value2));
    }
    
    /**
     * 批量插入
     * 
     * @param entities 实体集合
     * @return 是否成功
     */
    default Boolean insertBatch(Collection<T> entities) {
        return Db.saveBatch(entities);
    }
    
    /**
     * 批量插入（指定批次大小）
     * 
     * @param entities 实体集合
     * @param size     批次大小
     * @return 是否成功
     */
    default Boolean insertBatch(Collection<T> entities, int size) {
        return Db.saveBatch(entities, size);
    }
    
    /**
     * 批量更新
     * 
     * @param entities 实体集合
     * @return 是否成功
     */
    default Boolean updateBatch(Collection<T> entities) {
        return Db.updateBatchById(entities);
    }
    
    /**
     * 批量更新（指定批次大小）
     * 
     * @param entities 实体集合
     * @param size     批次大小
     * @return 是否成功
     */
    default Boolean updateBatch(Collection<T> entities, int size) {
        return Db.updateBatchById(entities, size);
    }
    
    /**
     * 插入或更新
     * 
     * @param entity 实体
     * @return 是否成功
     */
    default boolean insertOrUpdate(T entity) {
        return Db.saveOrUpdate(entity);
    }
    
    /**
     * 批量插入或更新
     * 
     * @param collection 实体集合
     * @return 是否成功
     */
    default Boolean insertOrUpdateBatch(Collection<T> collection) {
        return Db.saveOrUpdateBatch(collection);
    }
    
    /**
     * 根据字段删除
     * 
     * @param field 字段名
     * @param value 字段值
     * @return 删除数量
     */
    default int delete(String field, Object value) {
        return delete(new QueryWrapper<T>().eq(field, value));
    }
    
    /**
     * 根据字段删除（Lambda）
     * 
     * @param field 字段
     * @param value 字段值
     * @return 删除数量
     */
    default int delete(SFunction<T, ?> field, Object value) {
        return delete(new LambdaQueryWrapper<T>().eq(field, value));
    }
}
