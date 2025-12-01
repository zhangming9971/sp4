package org.co.controller.api.h5;

import org.co.common.dto.BaseResponse;
import org.co.framework.entity.News;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.service.NewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 新闻控制器（H5公开API）
 * 提供新闻列表、详情、搜索等公开接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/h5/news")
public class NewsController {
    
    @Autowired
    private NewsService newsService;
    
    /**
     * 获取新闻列表（分页）
     * 
     * @param page 页码（从1开始）
     * @param size 每页数量
     * @param categoryId 分类ID（可选）
     * @param keyword 关键词（可选）
     * @param isTop 是否置顶（可选，0-否，1-是）
     * @param isRecommend 是否推荐（可选，0-否，1-是）
     * @param isHot 是否热门（可选，0-否，1-是）
     * @return 新闻列表
     */
    @GetMapping("/list")
    public BaseResponse<PageResult<News>> getNewsList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer isTop,
            @RequestParam(required = false) Integer isRecommend,
            @RequestParam(required = false) Integer isHot) {
        
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(page);
        pageParam.setPageSize(size);
        PageResult<News> result = newsService.getNewsList(pageParam, categoryId, keyword, 
                                                         isTop, isRecommend, isHot);
        return BaseResponse.success(result);
    }
    
    /**
     * 获取新闻详情
     * 
     * @param id 新闻ID
     * @return 新闻详情
     */
    @GetMapping("/{id}")
    public BaseResponse<News> getNewsDetail(@PathVariable Long id) {
        News news = newsService.getPublishedNewsById(id);
        if (news == null) {
            return BaseResponse.error("新闻不存在或已下架");
        }
        
        // 增加浏览量
        newsService.incrementViewCount(id);
        
        // 重新查询以获取更新后的浏览量
        news = newsService.getPublishedNewsById(id);
        
        return BaseResponse.success(news);
    }
    
    /**
     * 获取热门新闻列表
     * 
     * @param limit 数量限制（默认10条）
     * @return 热门新闻列表
     */
    @GetMapping("/hot")
    public BaseResponse<List<News>> getHotNewsList(
            @RequestParam(defaultValue = "10") Integer limit) {
        List<News> newsList = newsService.getHotNewsList(limit);
        return BaseResponse.success(newsList);
    }
    
    /**
     * 获取推荐新闻列表
     * 
     * @param limit 数量限制（默认10条）
     * @return 推荐新闻列表
     */
    @GetMapping("/recommend")
    public BaseResponse<List<News>> getRecommendNewsList(
            @RequestParam(defaultValue = "10") Integer limit) {
        List<News> newsList = newsService.getRecommendNewsList(limit);
        return BaseResponse.success(newsList);
    }
    
    /**
     * 获取置顶新闻列表
     * 
     * @param limit 数量限制（默认5条）
     * @return 置顶新闻列表
     */
    @GetMapping("/top")
    public BaseResponse<List<News>> getTopNewsList(
            @RequestParam(defaultValue = "5") Integer limit) {
        List<News> newsList = newsService.getTopNewsList(limit);
        return BaseResponse.success(newsList);
    }
    
    /**
     * 获取相关新闻列表
     * 
     * @param id 当前新闻ID
     * @param limit 数量限制（默认5条）
     * @return 相关新闻列表
     */
    @GetMapping("/{id}/related")
    public BaseResponse<List<News>> getRelatedNewsList(
            @PathVariable Long id,
            @RequestParam(defaultValue = "5") Integer limit) {
        News news = newsService.getPublishedNewsById(id);
        if (news == null) {
            return BaseResponse.error("新闻不存在或已下架");
        }
        
        List<News> relatedNews = newsService.getRelatedNewsList(id, news.getCategoryId(), limit);
        return BaseResponse.success(relatedNews);
    }
    
    /**
     * 点赞新闻
     * 
     * @param id 新闻ID
     * @return 响应
     */
    @PostMapping("/{id}/like")
    public BaseResponse<Map<String, Object>> likeNews(@PathVariable Long id) {
        News news = newsService.getPublishedNewsById(id);
        if (news == null) {
            return BaseResponse.error("新闻不存在或已下架");
        }
        
        newsService.incrementLikeCount(id);
        
        // 重新查询以获取更新后的点赞数
        news = newsService.getPublishedNewsById(id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("likeCount", news.getLikeCount());
        
        return BaseResponse.success(result);
    }
    
    /**
     * 搜索新闻
     * 
     * @param keyword 关键词
     * @param page 页码（从1开始）
     * @param size 每页数量
     * @return 搜索结果
     */
    @GetMapping("/search")
    public BaseResponse<PageResult<News>> searchNews(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(page);
        pageParam.setPageSize(size);
        PageResult<News> result = newsService.getNewsList(pageParam, null, keyword, 
                                                         null, null, null);
        return BaseResponse.success(result);
    }
}

