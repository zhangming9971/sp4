package org.co.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.entity.News;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.service.NewsService;
import org.co.service.mapper.NewsMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 新闻服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class NewsServiceImpl extends ServiceImpl<NewsMapper, News> implements NewsService {
    
    @Override
    public PageResult<News> getNewsList(PageParam pageParam, Long categoryId, String keyword,
                                       Integer isTop, Integer isRecommend, Integer isHot) {
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        
        // 优先使用有索引的字段：publish_status 有索引
        wrapper.eq(News::getPublishStatus, 1);
        
        // 分类筛选（category_id 有索引）
        if (categoryId != null && categoryId > 0) {
            wrapper.eq(News::getCategoryId, categoryId);
        }
        
        // 置顶筛选（is_top 有索引）
        if (isTop != null) {
            wrapper.eq(News::getIsTop, isTop);
        }
        
        // 推荐筛选（is_recommend 有索引）
        if (isRecommend != null) {
            wrapper.eq(News::getIsRecommend, isRecommend);
        }
        
        // 热门筛选（is_hot 有索引）
        if (isHot != null) {
            wrapper.eq(News::getIsHot, isHot);
        }
        
        // 发布时间筛选（publish_time 有索引）
        wrapper.le(News::getPublishTime, LocalDateTime.now());
        
        // 关键词搜索（标题、摘要、内容）- 放在最后，使用全文索引
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like(News::getTitle, keyword)
                    .or().like(News::getSummary, keyword)
                    .or().like(News::getContent, keyword));
        }
        
        // 排序：置顶 > 排序号 > 发布时间
        wrapper.orderByDesc(News::getIsTop)
               .orderByDesc(News::getSortOrder)
               .orderByDesc(News::getPublishTime);
        
        return baseMapper.selectPage(pageParam, wrapper);
    }
    
    @Override
    public List<News> getHotNewsList(int limit) {
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        // 优先使用有索引的字段
        wrapper.eq(News::getPublishStatus, 1)  // publish_status 有索引
               .eq(News::getIsHot, 1)          // is_hot 有索引
               .le(News::getPublishTime, LocalDateTime.now())  // publish_time 有索引
               .orderByDesc(News::getViewCount)
               .orderByDesc(News::getPublishTime)
               .last("LIMIT " + limit);
        return baseMapper.selectList(wrapper);
    }
    
    @Override
    public List<News> getRecommendNewsList(int limit) {
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        // 优先使用有索引的字段
        wrapper.eq(News::getPublishStatus, 1)      // publish_status 有索引
               .eq(News::getIsRecommend, 1)         // is_recommend 有索引
               .le(News::getPublishTime, LocalDateTime.now())  // publish_time 有索引
               .orderByDesc(News::getSortOrder)
               .orderByDesc(News::getPublishTime)
               .last("LIMIT " + limit);
        return baseMapper.selectList(wrapper);
    }
    
    @Override
    public List<News> getTopNewsList(int limit) {
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        // 优先使用有索引的字段
        wrapper.eq(News::getPublishStatus, 1)      // publish_status 有索引
               .eq(News::getIsTop, 1)              // is_top 有索引
               .le(News::getPublishTime, LocalDateTime.now())  // publish_time 有索引
               .orderByDesc(News::getSortOrder)
               .orderByDesc(News::getPublishTime)
               .last("LIMIT " + limit);
        return baseMapper.selectList(wrapper);
    }
    
    @Override
    public List<News> getRelatedNewsList(Long newsId, Long categoryId, int limit) {
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        // 优先使用有索引的字段
        wrapper.eq(News::getPublishStatus, 1)      // publish_status 有索引
               .ne(News::getId, newsId)            // id 是主键，有索引
               .le(News::getPublishTime, LocalDateTime.now());  // publish_time 有索引
        
        // 分类筛选（category_id 有索引）
        if (categoryId != null && categoryId > 0) {
            wrapper.eq(News::getCategoryId, categoryId);
        }
        
        wrapper.orderByDesc(News::getPublishTime)
               .last("LIMIT " + limit);
        return baseMapper.selectList(wrapper);
    }
    
    @Override
    public void incrementViewCount(Long newsId) {
        News news = baseMapper.selectById(newsId);
        if (news != null) {
            news.setViewCount((news.getViewCount() == null ? 0 : news.getViewCount()) + 1);
            baseMapper.updateById(news);
        }
    }
    
    @Override
    public void incrementLikeCount(Long newsId) {
        News news = baseMapper.selectById(newsId);
        if (news != null) {
            news.setLikeCount((news.getLikeCount() == null ? 0 : news.getLikeCount()) + 1);
            baseMapper.updateById(news);
        }
    }
    
    @Override
    public News getPublishedNewsById(Long id) {
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        // 优先使用有索引的字段：id 是主键，publish_status 有索引
        wrapper.eq(News::getId, id)                // id 是主键，有索引
               .eq(News::getPublishStatus, 1)      // publish_status 有索引
               .le(News::getPublishTime, LocalDateTime.now());  // publish_time 有索引
        return baseMapper.selectOne(wrapper);
    }
}

