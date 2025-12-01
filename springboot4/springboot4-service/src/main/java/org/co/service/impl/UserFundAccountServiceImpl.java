package org.co.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.entity.FundRecord;
import org.co.framework.entity.FundTypeConfig;
import org.co.framework.entity.UserFundAccount;
import org.co.service.FundTypeConfigService;
import org.co.service.UserFundAccountService;
import org.co.service.fund.config.FundConfigService;
import org.co.service.fund.internal.InternalFundAccountService;
import org.co.service.fund.util.FundFeeCalculator;
import org.co.service.fund.util.FundLimitChecker;
import org.co.service.mapper.UserFundAccountMapper;
import org.co.service.record.RecordService;
import org.co.service.record.enums.RecordType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 用户资金账户服务实现类
 * 实现InternalFundAccountService接口，提供原子操作
 * 同时实现UserFundAccountService接口以保持向后兼容
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class UserFundAccountServiceImpl extends ServiceImpl<UserFundAccountMapper, UserFundAccount> 
    implements UserFundAccountService, InternalFundAccountService {
    
    private static final Logger log = LoggerFactory.getLogger(UserFundAccountServiceImpl.class);
    
    @Autowired
    private UserFundAccountMapper userFundAccountMapper;
    
    @Autowired
    private FundTypeConfigService fundTypeConfigService;
    
    @Autowired
    private FundConfigService fundConfigService;
    
    @Autowired(required = false)
    private RecordService recordService;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserFundAccount getOrCreateAccount(Long userId, Long fundTypeId) {
        // 先尝试查询
        UserFundAccount account = baseMapper.selectOne(
            new LambdaQueryWrapper<UserFundAccount>()
                .eq(UserFundAccount::getUserId, userId)
                .eq(UserFundAccount::getFundTypeId, fundTypeId)
        );
        
        if (account == null) {
            // 不存在则创建
            account = new UserFundAccount();
            account.setUserId(userId);
            account.setFundTypeId(fundTypeId);
            account.setAvailableAmount(BigDecimal.ZERO);
            account.setFrozenAmount(BigDecimal.ZERO);
            baseMapper.insert(account);
        }
        
        return account;
    }
    
    @Override
    public List<UserFundAccount> listByUserId(Long userId) {
        return baseMapper.selectList(
            new LambdaQueryWrapper<UserFundAccount>()
                .eq(UserFundAccount::getUserId, userId)
        );
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recharge(Long userId, Long fundTypeId, BigDecimal amount, String businessId, String description) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("充值金额必须大于0");
        }
        
        // 使用乐观锁更新账户
        UserFundAccount account = getOrCreateAccount(userId, fundTypeId);
        int retryCount = 0;
        int maxRetries = 5;
        
        while (retryCount < maxRetries) {
            BigDecimal balanceBefore = account.getAvailableAmount();
            BigDecimal balanceAfter = balanceBefore.add(amount);
            
            // 尝试更新（使用乐观锁）
            boolean updated = baseMapper.update(null,
                new LambdaUpdateWrapper<UserFundAccount>()
                    .eq(UserFundAccount::getId, account.getId())
                    .eq(UserFundAccount::getVersion, account.getVersion())
                    .set(UserFundAccount::getAvailableAmount, balanceAfter)
            ) > 0;
            
            if (updated) {
                // 更新成功，记录资金流水
                recordFundFlow(userId, fundTypeId, amount, balanceBefore, balanceAfter, 
                    "recharge", businessId, description);
                return;
            }
            
            // 更新失败，重新查询账户
            account = baseMapper.selectById(account.getId());
            retryCount++;
        }
        
        throw new RuntimeException("充值失败，请重试");
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void withdraw(Long userId, Long fundTypeId, BigDecimal amount, String businessId, String description) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("提现金额必须大于0");
        }
        
        UserFundAccount account = getOrCreateAccount(userId, fundTypeId);
        
        // 检查可用资金是否充足
        if (account.getAvailableAmount().compareTo(amount) < 0) {
            throw new RuntimeException("可用资金不足");
        }
        
        int retryCount = 0;
        int maxRetries = 5;
        
        while (retryCount < maxRetries) {
            BigDecimal balanceBefore = account.getAvailableAmount();
            BigDecimal balanceAfter = balanceBefore.subtract(amount);
            
            boolean updated = baseMapper.update(null,
                new LambdaUpdateWrapper<UserFundAccount>()
                    .eq(UserFundAccount::getId, account.getId())
                    .eq(UserFundAccount::getVersion, account.getVersion())
                    .set(UserFundAccount::getAvailableAmount, balanceAfter)
            ) > 0;
            
            if (updated) {
                recordFundFlow(userId, fundTypeId, amount.negate(), balanceBefore, balanceAfter, 
                    "withdraw", businessId, description);
                return;
            }
            
            account = baseMapper.selectById(account.getId());
            if (account.getAvailableAmount().compareTo(amount) < 0) {
                throw new RuntimeException("可用资金不足");
            }
            retryCount++;
        }
        
        throw new RuntimeException("提现失败，请重试");
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void freeze(Long userId, Long fundTypeId, BigDecimal amount, String businessId, String description) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("冻结金额必须大于0");
        }
        
        UserFundAccount account = getOrCreateAccount(userId, fundTypeId);
        
        if (account.getAvailableAmount().compareTo(amount) < 0) {
            throw new RuntimeException("可用资金不足");
        }
        
        int retryCount = 0;
        int maxRetries = 5;
        
        while (retryCount < maxRetries) {
            BigDecimal availableBefore = account.getAvailableAmount();
            BigDecimal frozenBefore = account.getFrozenAmount();
            BigDecimal availableAfter = availableBefore.subtract(amount);
            BigDecimal frozenAfter = frozenBefore.add(amount);
            
            boolean updated = baseMapper.update(null,
                new LambdaUpdateWrapper<UserFundAccount>()
                    .eq(UserFundAccount::getId, account.getId())
                    .eq(UserFundAccount::getVersion, account.getVersion())
                    .set(UserFundAccount::getAvailableAmount, availableAfter)
                    .set(UserFundAccount::getFrozenAmount, frozenAfter)
            ) > 0;
            
            if (updated) {
                recordFundFlow(userId, fundTypeId, amount.negate(), availableBefore, availableAfter, 
                    "freeze", businessId, description);
                return;
            }
            
            account = baseMapper.selectById(account.getId());
            if (account.getAvailableAmount().compareTo(amount) < 0) {
                throw new RuntimeException("可用资金不足");
            }
            retryCount++;
        }
        
        throw new RuntimeException("冻结失败，请重试");
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfreeze(Long userId, Long fundTypeId, BigDecimal amount, String businessId, String description) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("解冻金额必须大于0");
        }
        
        UserFundAccount account = getOrCreateAccount(userId, fundTypeId);
        
        if (account.getFrozenAmount().compareTo(amount) < 0) {
            throw new RuntimeException("冻结资金不足");
        }
        
        int retryCount = 0;
        int maxRetries = 5;
        
        while (retryCount < maxRetries) {
            BigDecimal availableBefore = account.getAvailableAmount();
            BigDecimal frozenBefore = account.getFrozenAmount();
            BigDecimal availableAfter = availableBefore.add(amount);
            BigDecimal frozenAfter = frozenBefore.subtract(amount);
            
            boolean updated = baseMapper.update(null,
                new LambdaUpdateWrapper<UserFundAccount>()
                    .eq(UserFundAccount::getId, account.getId())
                    .eq(UserFundAccount::getVersion, account.getVersion())
                    .set(UserFundAccount::getAvailableAmount, availableAfter)
                    .set(UserFundAccount::getFrozenAmount, frozenAfter)
            ) > 0;
            
            if (updated) {
                recordFundFlow(userId, fundTypeId, amount, availableBefore, availableAfter, 
                    "unfreeze", businessId, description);
                return;
            }
            
            account = baseMapper.selectById(account.getId());
            if (account.getFrozenAmount().compareTo(amount) < 0) {
                throw new RuntimeException("冻结资金不足");
            }
            retryCount++;
        }
        
        throw new RuntimeException("解冻失败，请重试");
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void consume(Long userId, Long fundTypeId, BigDecimal amount, String businessId, String description) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("消费金额必须大于0");
        }
        
        UserFundAccount account = getOrCreateAccount(userId, fundTypeId);
        
        if (account.getAvailableAmount().compareTo(amount) < 0) {
            throw new RuntimeException("可用资金不足");
        }
        
        int retryCount = 0;
        int maxRetries = 5;
        
        while (retryCount < maxRetries) {
            BigDecimal balanceBefore = account.getAvailableAmount();
            BigDecimal balanceAfter = balanceBefore.subtract(amount);
            
            boolean updated = baseMapper.update(null,
                new LambdaUpdateWrapper<UserFundAccount>()
                    .eq(UserFundAccount::getId, account.getId())
                    .eq(UserFundAccount::getVersion, account.getVersion())
                    .set(UserFundAccount::getAvailableAmount, balanceAfter)
            ) > 0;
            
            if (updated) {
                recordFundFlow(userId, fundTypeId, amount.negate(), balanceBefore, balanceAfter, 
                    "consume", businessId, description);
                return;
            }
            
            account = baseMapper.selectById(account.getId());
            if (account.getAvailableAmount().compareTo(amount) < 0) {
                throw new RuntimeException("可用资金不足");
            }
            retryCount++;
        }
        
        throw new RuntimeException("消费失败，请重试");
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void gift(Long fromUserId, Long toUserId, Long fundTypeId, BigDecimal amount, String description) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("赠送金额必须大于0");
        }
        
        // 如果fromUserId为null，表示系统赠送，不需要扣减
        if (fromUserId != null) {
            // 从赠送人账户扣减
            UserFundAccount fromAccount = getOrCreateAccount(fromUserId, fundTypeId);
            if (fromAccount.getAvailableAmount().compareTo(amount) < 0) {
                throw new RuntimeException("可用资金不足");
            }
            
            int retryCount = 0;
            int maxRetries = 5;
            while (retryCount < maxRetries) {
                BigDecimal balanceBefore = fromAccount.getAvailableAmount();
                BigDecimal balanceAfter = balanceBefore.subtract(amount);
                
                boolean updated = baseMapper.update(null,
                    new LambdaUpdateWrapper<UserFundAccount>()
                        .eq(UserFundAccount::getId, fromAccount.getId())
                        .eq(UserFundAccount::getVersion, fromAccount.getVersion())
                        .set(UserFundAccount::getAvailableAmount, balanceAfter)
                ) > 0;
                
                if (updated) {
                    recordFundFlow(fromUserId, fundTypeId, amount.negate(), balanceBefore, balanceAfter, 
                        "gift", null, "赠送给用户ID: " + toUserId + ", " + description);
                    break;
                }
                
                fromAccount = baseMapper.selectById(fromAccount.getId());
                if (fromAccount.getAvailableAmount().compareTo(amount) < 0) {
                    throw new RuntimeException("可用资金不足");
                }
                retryCount++;
            }
            
            if (retryCount >= maxRetries) {
                throw new RuntimeException("赠送失败，请重试");
            }
        }
        
        // 增加到接收人账户
        recharge(toUserId, fundTypeId, amount, null, 
            fromUserId != null ? "来自用户ID: " + fromUserId + "的赠送, " + description : "系统赠送, " + description);
    }
    
    @Autowired
    private org.co.service.FundExchangeRateService fundExchangeRateService;
    
    @Autowired
    private org.co.service.mapper.FundTransferApplyMapper fundTransferApplyMapper;
    
    @Autowired
    private FundLimitChecker fundLimitChecker;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long transfer(Long userId, Long fromFundTypeId, Long toFundTypeId, BigDecimal fromAmount, boolean requireAudit) {
        if (fromAmount == null || fromAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("划转金额必须大于0");
        }
        
        if (fromFundTypeId.equals(toFundTypeId)) {
            throw new IllegalArgumentException("源资金类型和目标资金类型不能相同");
        }
        
        // 检查资金类型配置
        FundTypeConfig fromFundTypeConfig = fundTypeConfigService.getById(fromFundTypeId);
        FundTypeConfig toFundTypeConfig = fundTypeConfigService.getById(toFundTypeId);
        
        if (fromFundTypeConfig == null || toFundTypeConfig == null) {
            throw new IllegalArgumentException("资金类型不存在");
        }
        
        // 从配置服务获取划转配置（如果不存在，会返回默认配置）
        org.co.framework.dto.fund.FundTransferConfig fromConfig = fundConfigService.getTransferConfig(fromFundTypeConfig.getCode(), userId);
        org.co.framework.dto.fund.FundTransferConfig toConfig = fundConfigService.getTransferConfig(toFundTypeConfig.getCode(), userId);
        
        // 检查是否启用
        if (fromConfig.getEnabled() != null && !fromConfig.getEnabled()) {
            throw new RuntimeException("源资金类型不允许划转");
        }
        if (toConfig.getEnabled() != null && !toConfig.getEnabled()) {
            throw new RuntimeException("目标资金类型不允许划转");
        }
        
        // 检查划转限额（包含单笔、每日限额、每日次数）
        String limitError = fundLimitChecker.checkTransferLimit(fromFundTypeConfig, userId, fromAmount);
        if (limitError != null) {
            throw new IllegalArgumentException(limitError);
        }
        
        // 计算手续费
        BigDecimal fee = FundFeeCalculator.calculateTransferFee(fromConfig, fromAmount);
        BigDecimal actualFromAmount = fromAmount.subtract(fee); // 扣除手续费后的实际划转金额
        
        // 获取汇率并计算目标金额（基于扣除手续费后的金额）
        BigDecimal rate = fundExchangeRateService.getRate(fromFundTypeId, toFundTypeId);
        if (rate == null) {
            throw new RuntimeException("汇率不存在，无法进行划转");
        }
        
        BigDecimal toAmount = fundExchangeRateService.calculateAmount(actualFromAmount, fromFundTypeId, toFundTypeId);
        if (toAmount == null) {
            throw new RuntimeException("无法计算目标金额");
        }
        
        // 如果需要审核，创建划转申请
        if (requireAudit) {
            org.co.framework.entity.FundTransferApply apply = new org.co.framework.entity.FundTransferApply();
            apply.setApplyNo("TF" + System.currentTimeMillis() + String.format("%04d", (int)(Math.random() * 10000)));
            apply.setUserId(userId);
            apply.setFromFundTypeId(fromFundTypeId);
            apply.setToFundTypeId(toFundTypeId);
            apply.setFromAmount(fromAmount);
            apply.setToAmount(toAmount);
            apply.setExchangeRate(rate);
            // 注意：申请中记录的是原始金额，手续费在实际执行时扣除
            apply.setStatus(0); // 待审核
            apply.setApplyTime(java.time.LocalDateTime.now());
            
            fundTransferApplyMapper.insert(apply);
            
            return apply.getId();
        }
        
        // 不需要审核，直接执行划转
        // 再次检查可用资金是否充足（防止期间资金变化）
        var account = getOrCreateAccount(userId, fromFundTypeId);
        if (account.getAvailableAmount().compareTo(fromAmount) < 0) {
            throw new RuntimeException("可用资金不足，需要" + fromAmount + "，当前可用：" + account.getAvailableAmount());
        }
        
        // 扣减源账户（扣除手续费）
        withdraw(userId, fromFundTypeId, fromAmount, null, "资金划转，划转金额：" + fromAmount + "，手续费：" + fee + "，实际划转：" + actualFromAmount);
        
        // 增加目标账户（实际到账金额）
        recharge(userId, toFundTypeId, toAmount, null, "资金划转，到账金额：" + toAmount);
        
        return null; // 不需要审核，返回null
    }
    
    /**
     * 记录资金流水
     */
    private void recordFundFlow(Long userId, Long fundTypeId, BigDecimal amount, 
                               BigDecimal balanceBefore, BigDecimal balanceAfter,
                               String operationType, String businessId, String description) {
        if (recordService == null) {
            return;
        }
        
        FundRecord record = new FundRecord();
        record.setUserId(userId);
        record.setFundTypeId(fundTypeId);
        record.setOperationType(operationType);
        record.setAmount(amount);
        record.setBalanceBefore(balanceBefore);
        record.setBalanceAfter(balanceAfter);
        record.setBusinessId(businessId);
        record.setDescription(description);
        record.setStatus(1); // 成功
        record.setRecordTime(LocalDateTime.now());
        record.setRecordNo("FR" + System.currentTimeMillis() + String.format("%04d", (int)(Math.random() * 10000)));
        record.setTraceId(UUID.randomUUID().toString());
        record.setRecordType(RecordType.FUND_FLOW.name());
        record.setAccountType("available"); // 可用资金
        
        recordService.record(RecordType.FUND_FLOW, record);
    }
}

