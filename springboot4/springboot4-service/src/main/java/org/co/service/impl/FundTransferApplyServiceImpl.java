package org.co.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.dto.FundOperationRequest;
import org.co.framework.entity.FundTransferApply;
import org.co.framework.entity.FundTypeConfig;
import org.co.service.FundOperationService;
import org.co.service.FundTransferApplyService;
import org.co.service.FundExchangeRateService;
import org.co.service.FundTypeConfigService;
import org.co.service.UserFundAccountService;
import org.co.service.fund.util.FundFeeCalculator;
import org.co.service.mapper.FundTransferApplyMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 资金划转申请服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class FundTransferApplyServiceImpl extends ServiceImpl<FundTransferApplyMapper, FundTransferApply> implements FundTransferApplyService {
    
    @Autowired
    private FundTransferApplyMapper fundTransferApplyMapper;
    
    @Autowired
    private FundExchangeRateService fundExchangeRateService;
    
    @Autowired
    private FundTypeConfigService fundTypeConfigService;
    
    @Autowired
    private UserFundAccountService userFundAccountService;
    
    @Autowired
    private FundOperationService fundOperationService;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditTransfer(Long applyId, Long auditorId, boolean approved, String auditRemark) {
        FundTransferApply apply = baseMapper.selectById(applyId);
        if (apply == null) {
            throw new IllegalArgumentException("划转申请不存在");
        }
        
        if (apply.getStatus() != 0) {
            throw new RuntimeException("该申请已审核");
        }
        
        apply.setStatus(approved ? 1 : 2);
        apply.setAuditorId(auditorId);
        apply.setAuditTime(LocalDateTime.now());
        apply.setAuditRemark(auditRemark);
        
        baseMapper.updateById(apply);
        
        // 如果通过审核，执行划转
        if (approved) {
            approveTransfer(applyId);
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveTransfer(Long applyId) {
        FundTransferApply apply = baseMapper.selectById(applyId);
        if (apply == null) {
            throw new IllegalArgumentException("划转申请不存在");
        }
        
        if (apply.getStatus() != 0 && apply.getStatus() != 1) {
            throw new RuntimeException("该申请状态不允许执行划转");
        }
        
        if (apply.getStatus() == 1) {
            // 已经执行过划转，避免重复
            return;
        }
        
        // 使用统一资金操作服务执行划转
        FundOperationRequest request = new FundOperationRequest();
        request.setOperationType("transfer");
        request.setUserId(apply.getUserId());
        request.setFundTypeId(apply.getFromFundTypeId());
        request.setToFundTypeId(apply.getToFundTypeId());
        request.setAmount(apply.getFromAmount());
        request.setBusinessId(apply.getApplyNo());
        request.setApplyId(apply.getId());
        request.setDescription("资金划转申请通过");
        
        fundOperationService.executeOperation(request);
        
        // 更新状态
        apply.setStatus(1);
        baseMapper.updateById(apply);
    }
}

