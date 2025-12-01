package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.H5UserProfile;

/**
 * H5用户详情服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface H5UserProfileService extends IService<H5UserProfile> {
    
    /**
     * 根据用户ID获取用户详情
     * 
     * @param userId 用户ID
     * @return 用户详情
     */
    H5UserProfile getByUserId(Long userId);
    
    /**
     * 创建或更新用户详情
     * 
     * @param profile 用户详情
     * @return 用户详情
     */
    H5UserProfile saveOrUpdateProfile(H5UserProfile profile);
    
    /**
     * 根据邀请码查找用户
     * 
     * @param inviteCode 邀请码
     * @return 用户详情
     */
    H5UserProfile getByInviteCode(String inviteCode);
    
    /**
     * 检查我的邀请码是否存在
     * 
     * @param myInviteCode 我的邀请码
     * @return true表示存在
     */
    boolean existsByMyInviteCode(String myInviteCode);
    
    /**
     * 检查身份证号是否已被使用（排除指定用户）
     * 
     * @param idCard 身份证号
     * @param excludeUserId 排除的用户ID（当前用户）
     * @return 是否存在
     */
    boolean existsByIdCard(String idCard, Long excludeUserId);
}
