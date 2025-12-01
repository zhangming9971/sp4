package org.co.service.log;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.SlowSqlLog;

/**
 * 慢SQL日志服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface SlowSqlLogService extends IService<SlowSqlLog> {
    
    /**
     * 异步记录慢SQL日志
     * 
     * @param slowSqlLog 慢SQL日志对象
     */
    void recordSlowSqlLog(SlowSqlLog slowSqlLog);
}

