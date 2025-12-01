package org.co.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.SysTenant;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.service.SysTenantService;
import org.co.service.mapper.SysTenantMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 系统租户控制（后台管理）
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/system/tenants")
public class SysTenantController {
    
    @Autowired
    private SysTenantService sysTenantService;
    
    @Autowired
    private SysTenantMapper sysTenantMapper;
    
    /**
     * 获取租户列表（分页）
     */
    @GetMapping
    @RequiresPermission("system:tenant:query")
    public BaseResponse<PageResult<SysTenant>> getTenantList(
            PageParam pageParam,
            @RequestParam(required = false) String tenantName,
            @RequestParam(required = false) String tenantCode,
            @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<SysTenant> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(tenantName != null && !tenantName.isEmpty(), SysTenant::getTenantName, tenantName)
               .like(tenantCode != null && !tenantCode.isEmpty(), SysTenant::getTenantCode, tenantCode)
               .eq(status != null, SysTenant::getStatus, status)
               .eq(SysTenant::getDeleted, 0)
               .orderByDesc(SysTenant::getCreateTime);
        
        PageResult<SysTenant> pageResult = sysTenantMapper.selectPage(pageParam, wrapper);
        return BaseResponse.success(pageResult);
    }
    
    /**
     * 根据ID获取租户
     */
    @GetMapping("/{id}")
    @RequiresPermission("system:tenant:query")
    public BaseResponse<SysTenant> getTenantById(@PathVariable Long id) {
        SysTenant tenant = sysTenantService.getById(id);
        return BaseResponse.success(tenant);
    }
    
    /**
     * 创建租户
     */
    @PostMapping
    @RequiresPermission("system:tenant:add")
    public BaseResponse<SysTenant> createTenant(@RequestBody SysTenant tenant) {
        // 检查租户编码是否已存在
        SysTenant existing = sysTenantService.getByTenantCode(tenant.getTenantCode());
        if (existing != null) {
            return BaseResponse.error(400, "租户编码已存在");
        }
        sysTenantService.save(tenant);
        return BaseResponse.success(tenant);
    }
    
    /**
     * 更新租户
     */
    @PutMapping("/{id}")
    @RequiresPermission("system:tenant:edit")
    public BaseResponse<SysTenant> updateTenant(@PathVariable Long id, @RequestBody SysTenant tenant) {
        // 检查租户编码是否已被其他租户使用
        SysTenant existing = sysTenantService.getByTenantCode(tenant.getTenantCode());
        if (existing != null && !existing.getId().equals(id)) {
            return BaseResponse.error(400, "租户编码已被其他租户使用");
        }
        tenant.setId(id);
        sysTenantService.updateById(tenant);
        return BaseResponse.success(tenant);
    }
    
    /**
     * 删除租户
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("system:tenant:delete")
    public BaseResponse<Void> deleteTenant(@PathVariable Long id) {
        SysTenant tenant = sysTenantService.getById(id);
        if (tenant != null && "system".equals(tenant.getTenantCode())) {
            return BaseResponse.error(400, "系统租户不可删除");
        }
        sysTenantService.removeById(id);
        return BaseResponse.success(null);
    }
}

