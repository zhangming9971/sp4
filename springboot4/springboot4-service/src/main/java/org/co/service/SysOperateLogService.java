package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.common.service.ISysOperateLogService;
import org.co.framework.entity.SysOperateLog;

/**
 * 系统操作日志服务接口
 * 
 * 继承 MyBatis-Plus 的 IService 和 common 模块的接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface SysOperateLogService extends IService<SysOperateLog>, ISysOperateLogService {
}
