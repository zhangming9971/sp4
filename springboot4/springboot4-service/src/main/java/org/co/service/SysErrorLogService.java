package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.SysErrorLog;

import java.time.LocalDateTime;

/**
 * 系统错误日志服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface SysErrorLogService extends IService<SysErrorLog> {
    
    /**
     * 记录错误日志
     * 
     * @param log 错误日志
     */
    void recordLog(SysErrorLog log);
    
    /**
     * 处理错误日志
     * 
     * @param id 错误日志ID
     * @param handler 处理人
     * @param handleRemark 处理备注
     */
    void handleError(Long id, String handler, String handleRemark);
    
    /**
     * 清理指定时间之前的日志
     * 
     * @param beforeTime 指定时间
     * @return 删除的记录数
     */
    int cleanLogsBefore(LocalDateTime beforeTime);
}
