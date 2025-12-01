package org.co.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.entity.SysTenant;
import org.co.service.SysTenantService;
import org.co.service.mapper.SysTenantMapper;
import org.springframework.stereotype.Service;

/**
 * 系统租户服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class SysTenantServiceImpl extends ServiceImpl<SysTenantMapper, SysTenant> implements SysTenantService {
    
    @Override
    public SysTenant getByTenantCode(String tenantCode) {
        return this.getOne(
            new LambdaQueryWrapper<SysTenant>()
                .eq(SysTenant::getTenantCode, tenantCode)
                .eq(SysTenant::getDeleted, 0)
        );
    }
}

