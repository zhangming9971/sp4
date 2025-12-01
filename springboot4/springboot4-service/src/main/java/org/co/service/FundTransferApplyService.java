package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.FundTransferApply;

/**
 * 资金划转申请服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface FundTransferApplyService extends IService<FundTransferApply> {
    
    /**
     * 审核划转申请
     * 
     * @param applyId 申请ID
     * @param auditorId 审核人ID
     * @param approved 是否通过：true-通过，false-拒绝
     * @param auditRemark 审核备注
     */
    void auditTransfer(Long applyId, Long auditorId, boolean approved, String auditRemark);
    
    /**
     * 通过审核后执行划转
     * 
     * @param applyId 申请ID
     */
    void approveTransfer(Long applyId);
}

