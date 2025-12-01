package org.co.framework.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * H5用户详情实体类
 * 存储用户的扩展信息
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("h5_user_profile")
public class H5UserProfile extends BaseEntity {
    
    /**
     * 用户ID（关联h5_user表）
     */
    private Long userId;
    
    /**
     * 真实姓名
     */
    private String realName;
    
    /**
     * 身份证号
     */
    private String idCard;
    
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
     * 国家
     */
    private String country;
    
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
     * 邮政编码
     */
    private String zipCode;
    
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
     * 紧急联系人姓名
     */
    private String emergencyContactName;
    
    /**
     * 紧急联系人电话
     */
    private String emergencyContactPhone;
    
    /**
     * 紧急联系人关系
     */
    private String emergencyContactRelation;
    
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
    private java.time.LocalDateTime memberExpireTime;
    
    /**
     * 代理ID（关联agent表）
     */
    private Long agentId;
    
    /**
     * 代理名称（冗余字段）
     */
    private String agentName;
    
    /**
     * 代理编码（冗余字段）
     */
    private String agentCode;
    
    /**
     * 邀请人ID（H5用户ID，用于用户之间的邀请）
     */
    private Long inviterId;
    
    /**
     * 邀请码（用于用户之间的邀请）
     */
    private String inviteCode;
    
    /**
     * 我的邀请码（用于用户之间的邀请）
     */
    private String myInviteCode;
    
    /**
     * 用户来源：0-直接注册，1-邀请注册，2-第三方登录
     */
    private Integer source;
    
    /**
     * 第三方登录类型：wechat, qq, alipay等
     */
    private String thirdPartyType;
    
    /**
     * 第三方登录ID
     */
    private String thirdPartyId;
    
    /**
     * 注册来源：web, app, h5, wechat等
     */
    private String registerSource;
    
    /**
     * 设备类型：pc, mobile, tablet等
     */
    private String deviceType;
    
    /**
     * 设备ID
     */
    private String deviceId;
    
    /**
     * 备注
     */
    private String remark;
}
