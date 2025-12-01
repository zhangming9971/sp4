package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.SysLoginRiskLog;

/**
 * 登录风险记录服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface SysLoginRiskLogService extends IService<SysLoginRiskLog> {
    
    /**
     * 异步记录风险日志
     * 
     * @param riskLog 风险日志对象
     */
    void recordRiskLog(SysLoginRiskLog riskLog);
}

