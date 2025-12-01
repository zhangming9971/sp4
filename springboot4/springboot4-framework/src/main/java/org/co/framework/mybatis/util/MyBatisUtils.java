package org.co.framework.mybatis.util;

import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.co.framework.pojo.PageParam;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * MyBatis 工具类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public class MyBatisUtils {
    
    /**
     * 构建分页对象
     * 
     * @param <T>       数据类型
     * @param pageParam 分页参数
     * @return 分页对象
     */
    public static <T> Page<T> buildPage(PageParam pageParam) {
        return buildPage(pageParam, null);
    }
    
    /**
     * 构建分页对象（带排序）
     * 
     * @param <T>           数据类型
     * @param pageParam     分页参数
     * @param sortingFields 排序字段列表
     * @return 分页对象
     */
    public static <T> Page<T> buildPage(PageParam pageParam, Collection<SortingField> sortingFields) {
        // 页码 + 数量
        Page<T> page = new Page<>(pageParam.getPageNo(), pageParam.getPageSize());
        
        // 排序字段
        if (!CollectionUtils.isEmpty(sortingFields)) {
            List<OrderItem> orderItems = sortingFields.stream()
                    .map(sortingField -> {
                        if ("ASC".equalsIgnoreCase(sortingField.getOrder())) {
                            return OrderItem.asc(sortingField.getField());
                        } else {
                            return OrderItem.desc(sortingField.getField());
                        }
                    })
                    .collect(Collectors.toList());
            page.addOrder(orderItems);
        }
        
        return page;
    }
    
    /**
     * 排序字段
     */
    public static class SortingField {
        
        /**
         * 排序字段
         */
        private String field;
        
        /**
         * 排序方式：ASC 或 DESC
         */
        private String order;
        
        public SortingField() {
        }
        
        public SortingField(String field, String order) {
            this.field = field;
            this.order = order;
        }
        
        public static SortingField asc(String field) {
            return new SortingField(field, "ASC");
        }
        
        public static SortingField desc(String field) {
            return new SortingField(field, "DESC");
        }
        
        public String getField() {
            return field;
        }
        
        public void setField(String field) {
            this.field = field;
        }
        
        public String getOrder() {
            return order;
        }
        
        public void setOrder(String order) {
            this.order = order;
        }
    }
}
