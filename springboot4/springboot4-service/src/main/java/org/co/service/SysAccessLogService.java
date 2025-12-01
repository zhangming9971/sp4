package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.SysAccessLog;

import java.time.LocalDateTime;

/**
 * 系统访问日志服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface SysAccessLogService extends IService<SysAccessLog> {
    
    /**
     * 记录访问日志
     * 
     * @param log 访问日志
     */
    void recordLog(SysAccessLog log);
    
    /**
     * 清理指定时间之前的日志
     * 
     * @param beforeTime 指定时间
     * @return 删除的记录数
     */
    int cleanLogsBefore(LocalDateTime beforeTime);
}
