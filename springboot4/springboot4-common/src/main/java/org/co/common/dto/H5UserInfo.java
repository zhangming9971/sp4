package org.co.common.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * H5用户信息DTO
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
public class H5UserInfo implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 昵称
     */
    private String nickname;
    
    /**
     * 头像URL
     */
    private String avatar;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 性别：0-未知，1-男，2-女
     */
    private Integer gender;
    
    /**
     * 生日
     */
    private LocalDate birthday;
    
    /**
     * 真实姓名
     */
    private String realName;
    
    /**
     * 实名认证状态：0-未认证，1-已认证
     */
    private Integer idCardVerified;
    
    /**
     * 邮箱验证状态：0-未验证，1-已验证
     */
    private Integer emailVerified;
    
    /**
     * 手机验证状态：0-未验证，1-已验证
     */
    private Integer phoneVerified;
    
    /**
     * 省份
     */
    private String province;
    
    /**
     * 城市
     */
    private String city;
    
    /**
     * 区县
     */
    private String district;
    
    /**
     * 详细地址
     */
    private String address;
    
    /**
     * 职业
     */
    private String occupation;
    
    /**
     * 公司/单位
     */
    private String company;
    
    /**
     * 学历：0-未知，1-小学，2-初中，3-高中，4-大专，5-本科，6-硕士，7-博士
     */
    private Integer education;
    
    /**
     * 个人简介
     */
    private String bio;
    
    /**
     * 兴趣爱好（JSON格式）
     */
    private String interests;
    
    /**
     * 用户等级：0-普通用户，1-VIP，2-SVIP，3-超级VIP
     */
    private Integer userLevel;
    
    /**
     * 用户积分
     */
    private Long points;
    
    /**
     * 会员等级
     */
    private String memberLevel;
    
    /**
     * 会员到期时间
     */
    private LocalDateTime memberExpireTime;
    
    /**
     * 邀请人ID
     */
    private Long inviterId;
    
    /**
     * 我的邀请码
     */
    private String myInviteCode;
    
    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;
    
    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;
    
    /**
     * 注册时间
     */
    private LocalDateTime createTime;
}
