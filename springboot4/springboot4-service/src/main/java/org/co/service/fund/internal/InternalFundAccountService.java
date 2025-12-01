package org.co.service.fund.internal;

import org.co.framework.entity.UserFundAccount;

import java.math.BigDecimal;
import java.util.List;

/**
 * 内部资金账户服务接口
 * 只负责账户余额的原子操作，不包含业务逻辑
 * 不对外暴露，仅供系统内部使用
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface InternalFundAccountService {
    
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
     * 原子操作，不包含业务逻辑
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
     * 原子操作，不包含业务逻辑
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
     * 原子操作，不包含业务逻辑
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
     * 原子操作，不包含业务逻辑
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
     * 原子操作，不包含业务逻辑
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
     * 原子操作，不包含业务逻辑
     * 
     * @param fromUserId 赠送人ID（管理员ID，可为null）
     * @param toUserId 接收人ID
     * @param fundTypeId 资金类型ID
     * @param amount 金额
     * @param description 描述
     */
    void gift(Long fromUserId, Long toUserId, Long fundTypeId, BigDecimal amount, String description);
}

