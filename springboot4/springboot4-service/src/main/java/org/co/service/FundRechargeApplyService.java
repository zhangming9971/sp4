package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.FundRechargeApply;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 充值申请服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface FundRechargeApplyService extends IService<FundRechargeApply> {
    
    /**
     * 提交充值申请
     * 
     * @param userId 用户ID
     * @param fundTypeId 资金类型ID
     * @param amount 充值金额
     * @param paymentMethod 支付方式
     * @param paymentProof 支付凭证
     * @return 充值申请
     */
    FundRechargeApply applyRecharge(Long userId, Long fundTypeId, BigDecimal amount, String paymentMethod, String paymentProof);
    
    /**
     * 审核充值申请
     * 
     * @param applyId 申请ID
     * @param auditorId 审核人ID
     * @param approved 是否通过：true-通过，false-拒绝
     * @param auditRemark 审核备注
     */
    void auditRecharge(Long applyId, Long auditorId, boolean approved, String auditRemark);
    
    /**
     * 通过审核后执行充值
     * 
     * @param applyId 申请ID
     */
    void approveRecharge(Long applyId);
    
    /**
     * 分页查询充值申请
     * 
     * @param pageParam 分页参数
     * @param conditions 查询条件
     * @return 分页结果
     */
    PageResult<FundRechargeApply> pageRechargeApply(PageParam pageParam, Map<String, Object> conditions);
    
    /**
     * 获取充值统计信息
     * 
     * @param conditions 查询条件（可包含userId, fundTypeId, startTime, endTime等）
     * @return 统计信息（总金额、总笔数、今日统计、本月统计等）
     */
    Map<String, Object> getRechargeStatistics(Map<String, Object> conditions);
}

