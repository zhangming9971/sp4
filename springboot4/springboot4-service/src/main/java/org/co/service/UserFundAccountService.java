package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.UserFundAccount;

import java.math.BigDecimal;
import java.util.List;

/**
 * 用户资金账户服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface UserFundAccountService extends IService<UserFundAccount> {
    
    /**
     * 获取用户账户（如果不存在则创建）
     * 
     * @param userId 用户ID
     * @param fundTypeId 资金类型ID
     * @return 用户资金账户
     */
    UserFundAccount getOrCreateAccount(Long userId, Long fundTypeId);
    
    /**
     * 获取用户的所有账户
     * 
     * @param userId 用户ID
     * @return 账户列表
     */
    List<UserFundAccount> listByUserId(Long userId);
    
    /**
     * 充值（增加可用资金）
     * 
     * @param userId 用户ID
     * @param fundTypeId 资金类型ID
     * @param amount 金额
     * @param businessId 业务ID（可选）
     * @param description 描述
     */
    void recharge(Long userId, Long fundTypeId, BigDecimal amount, String businessId, String description);
    
    /**
     * 提现（减少可用资金）
     * 
     * @param userId 用户ID
     * @param fundTypeId 资金类型ID
     * @param amount 金额
     * @param businessId 业务ID（可选）
     * @param description 描述
     */
    void withdraw(Long userId, Long fundTypeId, BigDecimal amount, String businessId, String description);
    
    /**
     * 冻结（可用转冻结）
     * 
     * @param userId 用户ID
     * @param fundTypeId 资金类型ID
     * @param amount 金额
     * @param businessId 业务ID（可选）
     * @param description 描述
     */
    void freeze(Long userId, Long fundTypeId, BigDecimal amount, String businessId, String description);
    
    /**
     * 解冻（冻结转可用）
     * 
     * @param userId 用户ID
     * @param fundTypeId 资金类型ID
     * @param amount 金额
     * @param businessId 业务ID（可选）
     * @param description 描述
     */
    void unfreeze(Long userId, Long fundTypeId, BigDecimal amount, String businessId, String description);
    
    /**
     * 消费（减少可用资金）
     * 
     * @param userId 用户ID
     * @param fundTypeId 资金类型ID
     * @param amount 金额
     * @param businessId 业务ID（可选）
     * @param description 描述
     */
    void consume(Long userId, Long fundTypeId, BigDecimal amount, String businessId, String description);
    
    /**
     * 赠送（管理员给用户）
     * 
     * @param fromUserId 赠送人ID（管理员ID，可为null）
     * @param toUserId 接收人ID
     * @param fundTypeId 资金类型ID
     * @param amount 金额
     * @param description 描述
     */
    void gift(Long fromUserId, Long toUserId, Long fundTypeId, BigDecimal amount, String description);
    
    /**
     * 资金划转（用户在不同资金类型间转换，使用汇率计算）
     * 
     * @param userId 用户ID
     * @param fromFundTypeId 源资金类型ID
     * @param toFundTypeId 目标资金类型ID
     * @param fromAmount 源金额
     * @param requireAudit 是否需要审核
     * @return 划转申请ID（如果需要审核），否则返回null
     */
    Long transfer(Long userId, Long fromFundTypeId, Long toFundTypeId, BigDecimal fromAmount, boolean requireAudit);
}

