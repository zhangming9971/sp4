package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.News;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;

import java.util.List;
import java.util.Map;

/**
 * 新闻服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface NewsService extends IService<News> {
    
    /**
     * 分页查询新闻列表
     * 
     * @param pageParam 分页参数
     * @param categoryId 分类ID（可选）
     * @param keyword 关键词（可选，搜索标题和内容）
     * @param isTop 是否置顶（可选）
     * @param isRecommend 是否推荐（可选）
     * @param isHot 是否热门（可选）
     * @return 分页结果
     */
    PageResult<News> getNewsList(PageParam pageParam, Long categoryId, String keyword, 
                                 Integer isTop, Integer isRecommend, Integer isHot);
    
    /**
     * 获取热门新闻列表
     * 
     * @param limit 数量限制
     * @return 新闻列表
     */
    List<News> getHotNewsList(int limit);
    
    /**
     * 获取推荐新闻列表
     * 
     * @param limit 数量限制
     * @return 新闻列表
     */
    List<News> getRecommendNewsList(int limit);
    
    /**
     * 获取置顶新闻列表
     * 
     * @param limit 数量限制
     * @return 新闻列表
     */
    List<News> getTopNewsList(int limit);
    
    /**
     * 获取相关新闻列表
     * 
     * @param newsId 当前新闻ID
     * @param categoryId 分类ID
     * @param limit 数量限制
     * @return 新闻列表
     */
    List<News> getRelatedNewsList(Long newsId, Long categoryId, int limit);
    
    /**
     * 增加浏览量
     * 
     * @param newsId 新闻ID
     */
    void incrementViewCount(Long newsId);
    
    /**
     * 增加点赞数
     * 
     * @param newsId 新闻ID
     */
    void incrementLikeCount(Long newsId);
    
    /**
     * 根据ID获取新闻详情（已发布的）
     * 
     * @param id 新闻ID
     * @return 新闻
     */
    News getPublishedNewsById(Long id);
}

