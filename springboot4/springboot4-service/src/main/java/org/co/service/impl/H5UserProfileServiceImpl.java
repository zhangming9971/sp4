package org.co.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.entity.H5UserProfile;
import org.co.service.H5UserProfileService;
import org.co.service.mapper.H5UserProfileMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * H5用户详情服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class H5UserProfileServiceImpl extends ServiceImpl<H5UserProfileMapper, H5UserProfile> implements H5UserProfileService {
    
    @Override
    public H5UserProfile getByUserId(Long userId) {
        if (userId == null) {
            return null;
        }
        LambdaQueryWrapper<H5UserProfile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(H5UserProfile::getUserId, userId);
        return this.getOne(wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public H5UserProfile saveOrUpdateProfile(H5UserProfile profile) {
        if (profile.getUserId() == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        
        // 检查是否已存在
        H5UserProfile existing = getByUserId(profile.getUserId());
        if (existing != null) {
            // 更新
            profile.setId(existing.getId());
            profile.setUpdateTime(LocalDateTime.now());
            this.updateById(profile);
            return profile;
        } else {
            // 创建
            profile.setCreateTime(LocalDateTime.now());
            profile.setUpdateTime(LocalDateTime.now());
            this.save(profile);
            return profile;
        }
    }
    
    @Override
    public H5UserProfile getByInviteCode(String inviteCode) {
        if (inviteCode == null || inviteCode.isEmpty()) {
            return null;
        }
        LambdaQueryWrapper<H5UserProfile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(H5UserProfile::getInviteCode, inviteCode);
        return this.getOne(wrapper);
    }
    
    @Override
    public boolean existsByMyInviteCode(String myInviteCode) {
        if (myInviteCode == null || myInviteCode.isEmpty()) {
            return false;
        }
        LambdaQueryWrapper<H5UserProfile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(H5UserProfile::getMyInviteCode, myInviteCode);
        return this.count(wrapper) > 0;
    }
    
    @Override
    public boolean existsByIdCard(String idCard, Long excludeUserId) {
        if (idCard == null || idCard.isEmpty()) {
            return false;
        }
        LambdaQueryWrapper<H5UserProfile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(H5UserProfile::getIdCard, idCard);
        // 排除指定用户（如果当前用户已经设置了身份证号，允许更新）
        if (excludeUserId != null) {
            wrapper.ne(H5UserProfile::getUserId, excludeUserId);
        }
        return this.count(wrapper) > 0;
    }
}
