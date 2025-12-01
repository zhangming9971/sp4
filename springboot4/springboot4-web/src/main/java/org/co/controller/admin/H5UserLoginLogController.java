package org.co.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.co.common.dto.BaseResponse;
import org.co.framework.entity.H5UserLoginLog;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.service.H5UserLoginLogService;
import org.co.service.mapper.H5UserLoginLogMapper;
import org.co.service.record.RecordService;
import org.co.service.record.enums.RecordType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * H5用户登录日志控制（后台管理）
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/h5/user/login-log")
public class H5UserLoginLogController {
    
    @Autowired
    private H5UserLoginLogService h5UserLoginLogService;
    
    @Autowired
    private H5UserLoginLogMapper h5UserLoginLogMapper;
    
    @Autowired
    private RecordService recordService;
    
    /**
     * 获取登录日志列表（分页）
     * 
     * @param pageParam 分页参数
     * @param userId 用户ID（可选）
     * @param username 用户名（可选）
     * @param account 登录账号（可选）
     * @param loginType 登录方式（可选）
     * @param status 登录状态（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 登录日志列表
     */
    @GetMapping("/list")
    @RequiresPermission("h5:user:login-log:query")
    public BaseResponse<PageResult<H5UserLoginLog>> getLoginLogList(
            PageParam pageParam,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String account,
            @RequestParam(required = false) String loginType,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        
        LambdaQueryWrapper<H5UserLoginLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(userId != null, H5UserLoginLog::getUserId, userId)
               .like(username != null && !username.isEmpty(), H5UserLoginLog::getUsername, username)
               .like(account != null && !account.isEmpty(), H5UserLoginLog::getAccount, account)
               .eq(loginType != null && !loginType.isEmpty(), H5UserLoginLog::getLoginType, loginType)
               .eq(status != null, H5UserLoginLog::getStatus, status)
               .ge(startTime != null, H5UserLoginLog::getLoginTime, startTime)
               .le(endTime != null, H5UserLoginLog::getLoginTime, endTime)
               .orderByDesc(H5UserLoginLog::getLoginTime);
        
        PageResult<H5UserLoginLog> pageResult = h5UserLoginLogMapper.selectPage(pageParam, wrapper);
        return BaseResponse.success(pageResult);
    }
    
    /**
     * 根据ID获取登录日志详情
     * 
     * @param id 日志ID
     * @return 登录日志详情
     */
    @GetMapping("/{id}")
    @RequiresPermission("h5:user:login-log:query")
    public BaseResponse<H5UserLoginLog> getLoginLogById(@PathVariable Long id) {
        H5UserLoginLog log = h5UserLoginLogService.getById(id);
        return BaseResponse.success(log);
    }
    
    /**
     * 删除登录日志
     * 
     * @param id 日志ID
     * @return 响应
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("h5:user:login-log:delete")
    public BaseResponse<Void> deleteLoginLog(@PathVariable Long id) {
        h5UserLoginLogService.removeById(id);
        return BaseResponse.success(null);
    }
    
    /**
     * 批量删除登录日志
     * 
     * @param ids 日志ID列表
     * @return 响应
     */
    @DeleteMapping("/batch")
    @RequiresPermission("h5:user:login-log:delete")
    public BaseResponse<Void> batchDeleteLoginLog(@RequestBody java.util.List<Long> ids) {
        h5UserLoginLogService.removeByIds(ids);
        return BaseResponse.success(null);
    }
    
    /**
     * 清理指定天数之前的日志
     * 
     * @param days 天数
     * @return 删除的记录数
     */
    @DeleteMapping("/clean")
    @RequiresPermission("h5:user:login-log:delete")
    public BaseResponse<java.util.Map<String, Object>> cleanLogs(@RequestParam(defaultValue = "30") int days) {
        java.time.LocalDateTime beforeTime = java.time.LocalDateTime.now().minusDays(days);
        int deletedCount = recordService.clean(RecordType.H5_USER_LOGIN_LOG, beforeTime);
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("deletedCount", deletedCount);
        result.put("days", days);
        return BaseResponse.success(result);
    }
}

