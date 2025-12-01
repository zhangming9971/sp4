package org.co.common.service;

import java.time.LocalDateTime;

/**
 * 系统操作日志服务接口
 * 
 * 定义在 common 模块，避免循环依赖
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface ISysOperateLogService {
    
    /**
     * 记录操作日志
     * 
     * @param log 操作日志对象（使用 Object 避免依赖 framework 模块）
     */
    void recordLog(Object log);
    
    /**
     * 清理指定时间之前的日志
     * 
     * @param beforeTime 指定时间
     * @return 删除的记录数
     */
    int cleanLogsBefore(LocalDateTime beforeTime);
}

