package org.co.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.H5UserProfile;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.service.H5UserProfileService;
import org.co.service.mapper.H5UserProfileMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * H5用户详情控制（后台管理）
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/h5/user-profiles")
public class H5UserProfileController {
    
    @Autowired
    private H5UserProfileService h5UserProfileService;
    
    @Autowired
    private H5UserProfileMapper h5UserProfileMapper;
    
    /**
     * 获取用户详情列表（分页）
     */
    @GetMapping
    @RequiresPermission("h5:user:query")
    public BaseResponse<PageResult<H5UserProfile>> getUserProfileList(
            PageParam pageParam,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) String idCard,
            @RequestParam(required = false) Integer idCardVerified) {
        LambdaQueryWrapper<H5UserProfile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(userId != null, H5UserProfile::getUserId, userId)
               .like(realName != null && !realName.isEmpty(), H5UserProfile::getRealName, realName)
               .like(idCard != null && !idCard.isEmpty(), H5UserProfile::getIdCard, idCard)
               .eq(idCardVerified != null, H5UserProfile::getIdCardVerified, idCardVerified)
               .eq(H5UserProfile::getDeleted, 0)
               .orderByDesc(H5UserProfile::getCreateTime);
        
        PageResult<H5UserProfile> pageResult = h5UserProfileMapper.selectPage(pageParam, wrapper);
        return BaseResponse.success(pageResult);
    }
    
    /**
     * 根据ID获取用户详情
     */
    @GetMapping("/{id}")
    @RequiresPermission("h5:user:query")
    public BaseResponse<H5UserProfile> getUserProfileById(@PathVariable Long id) {
        H5UserProfile profile = h5UserProfileService.getById(id);
        return BaseResponse.success(profile);
    }
    
    /**
     * 根据用户ID获取用户详情
     */
    @GetMapping("/user/{userId}")
    @RequiresPermission("h5:user:query")
    public BaseResponse<H5UserProfile> getUserProfileByUserId(@PathVariable Long userId) {
        H5UserProfile profile = h5UserProfileService.getByUserId(userId);
        return BaseResponse.success(profile);
    }
    
    /**
     * 创建用户详情
     */
    @PostMapping
    @RequiresPermission("h5:user:add")
    public BaseResponse<H5UserProfile> createUserProfile(@RequestBody H5UserProfile profile) {
        h5UserProfileService.save(profile);
        return BaseResponse.success(profile);
    }
    
    /**
     * 更新用户详情
     */
    @PutMapping("/{id}")
    @RequiresPermission("h5:user:edit")
    public BaseResponse<H5UserProfile> updateUserProfile(@PathVariable Long id, @RequestBody H5UserProfile profile) {
        profile.setId(id);
        h5UserProfileService.updateById(profile);
        return BaseResponse.success(profile);
    }
    
    /**
     * 删除用户详情
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("h5:user:delete")
    public BaseResponse<Void> deleteUserProfile(@PathVariable Long id) {
        h5UserProfileService.removeById(id);
        return BaseResponse.success(null);
    }
}

