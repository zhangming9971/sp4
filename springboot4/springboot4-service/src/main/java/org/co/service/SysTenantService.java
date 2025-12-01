package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.SysTenant;

/**
 * 系统租户服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface SysTenantService extends IService<SysTenant> {
    
    /**
     * 根据租户编码查询租户
     * 
     * @param tenantCode 租户编码
     * @return 租户
     */
    SysTenant getByTenantCode(String tenantCode);
}

