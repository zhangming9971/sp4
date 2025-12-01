package org.co.framework.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 新闻实体类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("h5_news")
public class News extends BaseEntity {
    
    /**
     * 新闻标题
     */
    private String title;
    
    /**
     * 新闻副标题
     */
    private String subtitle;
    
    /**
     * 新闻摘要
     */
    private String summary;
    
    /**
     * 新闻内容（HTML格式）
     */
    private String content;
    
    /**
     * 封面图片URL
     */
    private String coverImage;
    
    /**
     * 新闻分类ID
     */
    private Long categoryId;
    
    /**
     * 新闻分类名称
     */
    private String categoryName;
    
    /**
     * 作者
     */
    private String author;
    
    /**
     * 来源
     */
    private String source;
    
    /**
     * 标签（多个标签用逗号分隔）
     */
    private String tags;
    
    /**
     * 浏览量
     */
    private Integer viewCount;
    
    /**
     * 点赞数
     */
    private Integer likeCount;
    
    /**
     * 评论数
     */
    private Integer commentCount;
    
    /**
     * 是否置顶：0-否，1-是
     */
    private Integer isTop;
    
    /**
     * 是否推荐：0-否，1-是
     */
    private Integer isRecommend;
    
    /**
     * 是否热门：0-否，1-是
     */
    private Integer isHot;
    
    /**
     * 发布状态：0-草稿，1-已发布，2-已下架
     */
    private Integer publishStatus;
    
    /**
     * 发布时间
     */
    private java.time.LocalDateTime publishTime;
    
    /**
     * 排序号（数字越大越靠前）
     */
    private Integer sortOrder;
    
    /**
     * 外部链接（如果有，点击后跳转到外部链接）
     */
    private String externalUrl;
    
    /**
     * SEO关键词
     */
    private String seoKeywords;
    
    /**
     * SEO描述
     */
    private String seoDescription;
}

