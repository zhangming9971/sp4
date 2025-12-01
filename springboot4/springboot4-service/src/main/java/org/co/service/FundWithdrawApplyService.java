package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.FundWithdrawApply;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 提现申请服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface FundWithdrawApplyService extends IService<FundWithdrawApply> {
    
    /**
     * 提交提现申请
     * 
     * @param userId 用户ID
     * @param fundTypeId 资金类型ID
     * @param amount 提现金额
     * @param withdrawMethod 提现方式
     * @param withdrawAccount 提现账户
     * @return 提现申请
     */
    FundWithdrawApply applyWithdraw(Long userId, Long fundTypeId, BigDecimal amount, String withdrawMethod, String withdrawAccount);
    
    /**
     * 审核提现申请
     * 
     * @param applyId 申请ID
     * @param auditorId 审核人ID
     * @param approved 是否通过：true-通过，false-拒绝
     * @param auditRemark 审核备注
     */
    void auditWithdraw(Long applyId, Long auditorId, boolean approved, String auditRemark);
    
    /**
     * 通过审核后执行提现
     * 
     * @param applyId 申请ID
     */
    void approveWithdraw(Long applyId);
    
    /**
     * 完成提现（标记为已完成）
     * 
     * @param applyId 申请ID
     */
    void completeWithdraw(Long applyId);
    
    /**
     * 分页查询提现申请
     * 
     * @param pageParam 分页参数
     * @param conditions 查询条件
     * @return 分页结果
     */
    PageResult<FundWithdrawApply> pageWithdrawApply(PageParam pageParam, Map<String, Object> conditions);
    
    /**
     * 获取提现统计信息
     * 
     * @param conditions 查询条件（可包含userId, fundTypeId, startTime, endTime等）
     * @return 统计信息（总金额、总笔数、今日统计、本月统计等）
     */
    Map<String, Object> getWithdrawStatistics(Map<String, Object> conditions);
}

